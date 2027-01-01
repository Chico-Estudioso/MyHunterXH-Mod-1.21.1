// Cómo se mueven varios brazos de tramos a la vez (los de garfio.js): cada uno a su ritmo, sin parar nunca, y cuando hace falta la punta llega justo donde se le diga. Crecen hacia atrás, +z.
//
//     const A = require('./garfios_mueve')(m, { limb_1: { rest, len: 16, tip: [0, -8, 33], wave: { turns: 2, phase: 0.1, up: 7, side: 9 } }, … }, { stand });
//     A.dress(out, times, { length, loop }, { limb_1: [[0, null], [0.25, { to: [-6, 30, -130] }, 'easeInQuad'], [0.6, null]], calm: [[0, 1], …] });
//
// Cada momento de un brazo es null (como de pie), unos rumbos [sube, lado] contados desde el suelo (0 de lado es hacia atrás, 90 a su derecha y 180 hacia delante) o { to, bulge }: la punta, en ese sitio,
// con la barriga del brazo hacia bulge. De un { to } a otro la punta va por el camino recto, o se queda clavada si es el mismo, aunque el cuerpo se mueva. Si no llega, los tramos se separan un poco (give).
// Ninguna garra se mete en el suelo: si fuera a hacerlo, el brazo se levanta lo justo (con air: true en los momentos, no se mira; para trepar o volar).
// stand: la postura de pie, en giros de huesos, con la que se dibujó el descanso. calm: cuánto se retuercen en cada momento (1, lo suyo; 0, quietos). lead: lo que se adelanta la raíz a la punta, en segundos.
// El cuerpo puede dar una vuelta entera (root): los rumbos van con él.
'use strict';
const s = require('./serpiente'), c = require('./curvas'), d = require('./donde'), { at, EASE } = require('./patas'), { round } = require('./taller');
const RAD = Math.PI / 180, UNIT = [[1, 0, 0], [0, 1, 0], [0, 0, 1]], mul = (A, B) => d.mul(A, B), turn = A => [0, 1, 2].map(i => [0, 1, 2].map(j => A[j][i]));
const way = ([up, side]) => [Math.cos(up * RAD) * Math.sin(side * RAD), Math.sin(up * RAD), Math.cos(up * RAD) * Math.cos(side * RAD)];
const heading = v => [Math.asin(Math.max(-1, Math.min(1, v[1] / c.far(v)))) / RAD, Math.atan2(v[0], v[2]) / RAD];

module.exports = (m, arms, { stand = {}, lead = 0.035, give = 3.6 } = {}) => {
    const bone = n => m.bones.find(b => b.name === n), still = Object.fromEntries(Object.entries(stand).map(([b, r]) => [b, { rotation: [[0, r]] }]));
    for (const [name, a] of Object.entries(arms)) {
        a.n = a.rest.length; a.names = s.names(name, a.n); a.side = bone(name).pivot[0] < 0 ? -1 : 1;
        const F = d.frame(m, still, 0, name).m;
        a.hang = a.rest.map(h => heading(d.go(F, way(h)))); // el descanso, visto desde el suelo
    }
    // El sitio del que cuelga el brazo, sin contar la vuelta entera del cuerpo
    const socket = (bones, t, name) => { const { root, ...rest } = bones, f = d.frame(m, { ...rest, root: { position: root && root.position } }, t, name); return { m: f.m, from: d.out(f, bone(name).pivot) }; };
    // Los rumbos para que la punta llegue a un sitio, y lo que tienen que separarse los tramos
    const reach = (a, F, to, bulge) => {
        const long = c.far(a.tip), whole = (a.n - 1) * a.len + long, line = (goal, h) => [F.from, [0, 1, 2].map(k => (F.from[k] + goal[k]) / 2 + bulge[k] * h), goal];
        const gap = c.far(c.less(to, F.from)), extra = Math.max(0, Math.min(give, (gap - whole + 1) / (a.n - 1))), L = i => i < a.n - 1 ? a.len + extra : long;
        let goal = to.slice(), list;
        for (let pass = 0; pass < 14; pass++) {
            let low = 0, high = whole;
            for (let i = 0; i < 24; i++) { const h = (low + high) / 2; if (c.length(c.spline(line(goal, h), 10)) < (a.n - 1) * (a.len + extra) + long) low = h; else high = h; }
            const dirs = c.follow(line(goal, low), a.n, L);
            list = dirs.map(heading);
            const local = heading(d.go(turn(F.m), dirs[a.n - 1])), last = mul(F.m, s.matrix([-local[0], local[1], 0])), p = c.places(F.from, dirs, L)[a.n - 1], tip = d.go(last, a.tip).map((v, k) => v + p[k]), off = c.less(to, tip);
            if (c.far(off) < 0.15) break;
            goal = goal.map((v, k) => v + off[k] * 0.7);
        }
        return { list, extra };
    };
    const tipOf = (a, F, list, extra) => { const last = a.n - 1, local = heading(d.go(turn(F.m), way(list[last]))), droop = d.go(mul(F.m, s.matrix([-local[0], local[1], 0])), a.tip); return F.from[1] + droop[1] + list.slice(0, last).reduce((y, h) => y + Math.sin(h[0] * RAD) * (a.len + extra), 0); };
    const lift = (a, F, list, extra) => { for (let i = 0; i < 60 && tipOf(a, F, list, extra) < 0.4; i++) list = list.map(([up, side], j) => [up + Math.min(1, (75 - up) / 20) * (j ? 1.2 : 0.5), side]); return list; };
    const near = (v, was) => v - 360 * Math.round((v - was) / 360), isSpot = g => g && g.to, swell = (a, g) => g.bulge || [a.side * 0.6, 1, 0.2];
    const pose = (a, g, F) => !g ? { list: a.hang, extra: 0 } : isSpot(g) ? reach(a, F, g.to, swell(a, g)) : { list: g, extra: 0 };
    const where = (a, track, t, F) => {
        const i = track.findIndex(k => k[0] >= t);
        if (i < 0 || i === 0) return pose(a, track[i < 0 ? track.length - 1 : 0][1], F);
        const [t0, p] = track[i - 1], [t1, q, e] = track[i], k = EASE[e || 'easeInOutSine']((t - t0) / (t1 - t0 || 1)), mix = (u, v) => u.map((x, j) => x + (v[j] - x) * k);
        if (isSpot(p) && isSpot(q)) return reach(a, F, mix(p.to, q.to).map((v, j) => v + (q.arc ? q.arc[j] * Math.sin(Math.PI * k) : 0)), mix(swell(a, p), swell(a, q)));
        const A = pose(a, p, F), B = pose(a, q, F);
        return { list: A.list.map((h, j) => [h[0] + (B.list[j][0] - h[0]) * k, h[1] + (near(B.list[j][1], h[1]) - h[1]) * k]), extra: A.extra + (B.extra - A.extra) * k };
    };
    const dress = (out, times, { length, loop }, tracks = {}) => {
        const calm = tracks.calm ? tracks.calm.map(([t, v, e]) => [t, [v, 0, 0], e]) : [[0, [1, 0, 0]]];
        for (const [name, a] of Object.entries(arms)) {
            const track = typeof tracks[name] === 'function' ? null : tracks[name] || [[0, null]], w = a.wave, rows = [];
            for (const t of times) {
                const F = socket(out, t, name), when = loop === true ? t % length : t, hit = track ? null : tracks[name](when), first = track ? where(a, track, when, F) : pose(a, hit, F), fixed = hit ? isSpot(hit) : spot(track, when);
                const early = !track || fixed || loop === true ? 0 : (tracks.lead || lead) * Math.min(1, t / 0.1, (length - t) / 0.1), quiet = at(tracks.calm ? calm : calm, when)[0] * (fixed ? 0 : 1);
                const list = first.list.map((h, i) => {
                    const g = early ? where(a, track, Math.min(length, t + early * (a.n - 1 - i)), F).list[i] : h, beat = 2 * Math.PI * (w.turns * t / length + w.phase - i * 0.13), size = quiet * (0.35 + 0.28 * i);
                    return [g[0] + Math.sin(beat) * w.up * size, near(g[1], h[1]) + Math.cos(beat * (w.twice ? 2 : 1) + w.phase * 9) * w.side * size];
                });
                const clear = tracks.air || fixed ? list : lift(a, F, list, first.extra);
                rows.push([t, clear.map(h => heading(d.go(turn(F.m), way(h)))), first.extra]);
            }
            Object.assign(out, s.poses(a.names, 1, a.rest, rows.map(([t, list]) => [t, list])));
            if (rows.some(r => r[2] > 0.05)) a.names.slice(1).forEach(b => { out[b].position = rows.map(([t, , extra]) => [t, [0, 0, round(extra, 2)]]); });
        }
    };
    const spot = (track, t) => { const i = track.findIndex(k => k[0] >= t); return i < 0 ? isSpot(track[track.length - 1][1]) : i === 0 ? isSpot(track[0][1]) : isSpot(track[i - 1][1]) && isSpot(track[i][1]); };
    return { dress, reach, arms, mirror: path => path.map(([up, side]) => [up, -side]) };
};
