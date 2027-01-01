// Un cuerpo largo que sigue un recorrido: se dan los puntos por los que pasa y de ahí salen los giros de cada tramo. Es para lo que da vueltas de verdad, sube, baja y
// se enrosca; si solo se tuerce un poco, serpiente.js basta y es más corto.
//
//     const c = require('./curvas');
//     const path = c.follow([[0, 90, 0], [10, 60, -4], …], 12, 8)               → la dirección de 12 tramos de 8 píxeles
//     c.build(m, { name: 'loop', parent: 'body', from, lens, dirs: path, end, draw })   → los huesos, derechos y con su postura de descanso
//     c.poses(names, rest, [[0, postura], [0.4, postura, 'easeInQuad'], …])     → de una postura a otra
//
// Una postura es { dirs, look, twist }: look, hacia dónde mira el último tramo ([subida, lado, ladeo], como en serpiente.js), y twist, entre cuántos tramos se reparte lo que
// haya que torcer para llegar a eso. Cada junta gira por el camino más corto, así que nada se retuerce al pasar por la vertical. Los tramos crecen hacia delante, -z.
'use strict';
const { round } = require('./taller'), { matrix, under, euler } = require('./serpiente');
const RAD = Math.PI / 180, UNIT = [[1, 0, 0], [0, 1, 0], [0, 0, 1]];
const dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
const less = (a, b) => a.map((v, i) => v - b[i]), far = v => Math.hypot(...v), one = v => v.map(x => x / (far(v) || 1));
const mul = (A, B) => A.map(r => [0, 1, 2].map(k => r[0] * B[0][k] + r[1] * B[1][k] + r[2] * B[2][k]));

// La curva suave que pasa por todos los puntos.
const spline = (points, step = 24) => {
    const out = [], at = i => points[Math.max(0, Math.min(points.length - 1, i))];
    for (let i = 0; i < points.length - 1; i++) for (let k = 0; k < step; k++) {
        const [a, b, c, d] = [at(i - 1), at(i), at(i + 1), at(i + 2)], t = k / step;
        out.push([0, 1, 2].map(j => 0.5 * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * t * t + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * t ** 3)));
    }
    return [...out, points[points.length - 1].slice()];
};
const length = line => line.reduce((n, p, i) => i ? n + far(less(p, line[i - 1])) : 0, 0);

// n tramos que van por la curva. len: un número, o uno por tramo. Si la curva se queda corta, siguen rectos.
const follow = (points, n, len) => {
    const line = points.length > 2 ? spline(points) : points, L = i => typeof len === 'function' ? len(i) : len, last = one(less(line[line.length - 1], line[Math.max(0, line.length - 3)]));
    const at = d => { for (let i = 1; i < line.length; i++) { const v = less(line[i], line[i - 1]), k = far(v); if (d <= k) return line[i - 1].map((x, j) => x + v[j] * d / (k || 1)); d -= k; } return line[line.length - 1].map((x, j) => x + last[j] * d); };
    const out = [];
    let pos = line[0], done = 0;
    for (let i = 0; i < n; i++) { done += L(i); const d = one(less(at(done), pos)); out.push(d); pos = pos.map((x, j) => x + d[j] * L(i)); }
    return out;
};
// Ninguna junta se dobla más de lo que puede: lo que pase de ahí se queda en el tope.
const limber = (dirs, most) => dirs.reduce((out, d, i) => {
    if (!i) return [d];
    const a = out[i - 1], w = Math.acos(Math.max(-1, Math.min(1, dot(a, d)))), top = most * RAD;
    if (w <= top) return [...out, d];
    const side = one(less(d, a.map(v => v * dot(a, d))));
    return [...out, a.map((v, j) => v * Math.cos(top) + side[j] * Math.sin(top))];
}, []);
const way = ([rise, side]) => [Math.cos(rise * RAD) * Math.sin(side * RAD), Math.sin(rise * RAD), -Math.cos(rise * RAD) * Math.cos(side * RAD)];
const places = (from, dirs, len) => { let p = from; return [p, ...dirs.map((d, i) => p = p.map((x, j) => x + d[j] * (typeof len === 'function' ? len(i) : len)))]; };

// El giro más corto que lleva a a b.
const arc = (a, b) => {
    const v = cross(a, b), c = dot(a, b), k = 1 / (1 + Math.max(c, -0.9999)), [x, y, z] = v;
    return [[c + x * x * k, x * y * k - z, x * z * k + y], [y * x * k + z, c + y * y * k, y * z * k - x], [z * x * k - y, z * y * k + x, c + z * z * k]];
};
const turns = ({ dirs, look, twist = 6 }) => {
    let up = UNIT, d0 = [0, 0, -1];
    const full = dirs.map(d => { up = mul(arc(d0, d), up); d0 = d; return up; });
    if (look) { // el último mira adonde se le dice, derecho; lo que haya que torcer se reparte entre los de antes
        const n = full.length - 1, want = mul(matrix([look[0], -look[1], 0]), matrix([0, 0, look[2] || 0]));
        full[n] = want;
        const flat = mul(arc(d0 = dirs[n - 1], one(way(look))), full[n - 1]), off = Math.atan2(dot(flat.map(r => r[1]), want.map(r => r[0])), dot(flat.map(r => r[0]), want.map(r => r[0]))) / RAD;
        for (let i = Math.max(0, n - twist); i < n; i++) full[i] = mul(full[i], matrix([0, 0, off * (i - (n - twist) + 1) / (twist + 1)]));
    }
    return full.map((M, i) => euler(under(i ? full[i - 1] : UNIT, M)));
};

const build = (m, { name, parent, from, len, rest, draw }) => {
    const turn = turns(rest);
    let at = from.slice(), up = parent;
    const names = turn.map((r, i) => {
        const bone = `${name}_${i + 1}`, L = typeof len === 'function' ? len(i) : len;
        m.bone(bone, up, at.slice(), r.map(v => round(v, 3)));
        draw(i, bone, at.slice(), L);
        at = [at[0], at[1], at[2] - L];
        return up = bone;
    });
    return names;
};
// Un mismo giro se puede escribir de dos maneras, y cada una con sus vueltas de más. De todas se coge el camino más corto que empiece y acabe junto a la postura de descanso:
// si acabara una vuelta más allá, al volver al reposo la daría entera.
const TURN = [-360, 0, 360], WHOLE = TURN.flatMap(x => TURN.flatMap(y => TURN.map(z => [x, y, z])));
const shortest = (list, still) => {
    const near = r => r.map((v, j) => v - 360 * Math.round((v - still[j]) / 360)), gap = (a, b) => (a[0] - b[0]) ** 2 + (a[1] - b[1]) ** 2 + (a[2] - b[2]) ** 2;
    let front = null;
    for (let i = 0; i < list.length; i++) {
        const r = list[i], both = [near(r), near([r[0] + 180, 180 - r[1], r[2] + 180])], end = !i || i === list.length - 1;
        const ways = end ? [both.sort((a, b) => gap(a, still) - gap(b, still))[0]] : both.flatMap(w => WHOLE.map(o => w.map((v, j) => v + o[j])).filter(w => w.every((v, j) => Math.abs(v - still[j]) <= 270)));
        front = ways.map(w => {
            if (!front) return { w, cost: 0 };
            let best = null, cost = Infinity;
            for (const f of front) { const c = f.cost + gap(w, f.w) ** 1.5; if (c < cost) { cost = c; best = f; } }
            return { w, cost, from: best };
        });
    }
    const out = [];
    for (let f = front.sort((a, b) => a.cost - b.cost)[0]; f; f = f.from) out.unshift(f.w);
    return out;
};
const poses = (names, rest, keys) => {
    const still = turns(rest), all = keys.map(k => turns(k[1]));
    return Object.fromEntries(names.map((b, i) => [b, { rotation: shortest(all.map(r => r[i]), still[i]).map((r, k) => [round(keys[k][0], 3), r.map((v, j) => round(v - still[i][j], 2)), keys[k][2]]) }]));
};
// Quita los momentos que no aportan nada: los que caen, casi, en la recta entre los de al lado. Solo toca las pistas sin curvas (las que se calculan momento a momento), que
// son las que abultan. SLACK: lo que se puede apartar, en grados, en píxeles y en tamaño.
const SLACK = { rotation: 0.3, position: 0.05, scale: 0.006 };
const slim = bones => {
    const cut = (l, most) => {
        if (l.length < 3 || l.some(k => k[2])) return l;
        const keep = new Set([0, l.length - 1]), todo = [[0, l.length - 1]];
        while (todo.length) {
            const [a, b] = todo.pop(); let worst = most, who = -1;
            for (let i = a + 1; i < b; i++) { const u = (l[i][0] - l[a][0]) / (l[b][0] - l[a][0] || 1), d = Math.max(...l[i][1].map((v, j) => Math.abs(v - l[a][1][j] - (l[b][1][j] - l[a][1][j]) * u))); if (d > worst) { worst = d; who = i; } }
            if (who > 0) { keep.add(who); todo.push([a, who], [who, b]); }
        }
        return l.filter((_, i) => keep.has(i));
    };
    return Object.fromEntries(Object.entries(bones).map(([b, tracks]) => [b, Object.fromEntries(Object.entries(tracks).map(([c, l]) => [c, cut(l, SLACK[c])]))]));
};
module.exports = { slim, spline, length, follow, limber, way, places, turns, build, poses, one, less, far };
