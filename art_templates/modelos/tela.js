// Lo que cuelga con peso de verdad: cintas, faldas, cadenas, bufandas. En vez de decir ángulos, se simula: cada tramo cae, se queda atrás, choca con las piernas y con el suelo. Se pasa al final,
// por todas las animaciones a la vez, también por las que vienen de nen_npc.
//
//     const T = require('./tela').of(m, { solid: T => […] });
//     T.hang(['right_ribbon_1', …], { tip: [8, 2, 0], soft: 1, weight: 160, air: 3, wind: 20 })        ← una cadena de huesos ya hechos, cada uno colgado del anterior. tip: dónde acaba el último
//     T.solid('right_leg', [3, 38, 0], [3, 21, 0], 4.4, 3.6)                                          ← algo que no se atraviesa: de un punto a otro de ese hueso, con lo gordo que es en cada uno
//     J = of(m, { own: { ...T.own }, dress: (out, times, info) => T.take(out, info) });  …  T.all({ kneel: 'death' });     ← después de la última animación. Entre llaves, la que empieza como acabó otra; los hit_ ya salen de su wind_
//
// soft: 0, siempre vuelve a su forma (una falda con vuelo); 1, no tiene forma (una cinta). fold: los grados que se puede doblar de un tramo al siguiente. lie: lo que levanta del suelo cuando se apoya; over: lo que
// sobresale la pieza por detrás del último punto, en tramos; side: [x, y, z], de la mitad a un canto, si es ancha como un paño.
// sewn: ['falda', 1.2], cosida a las que lleven el mismo nombre, en el orden en que se dicen y la última con la primera: entre una y otra nunca hay más de 1,2 veces lo que hay de pie. error: cuánto se puede ir la punta, en píxeles, al quitar
// momentos que sobran. level: cuánto se olvida de lo inclinado que va quien la lleva. Y en una postura:
//     air: [x, y, z]                             ← el aire que le da: al andar hacia delante, [0, 0, 90]
//     <cadena>: [tira, aro, radio]               ← tira, de 0 a 1: recta hacia <cadena>_to, como un látigo. aro, de 0 a 1: dando la vuelta alrededor de <cadena>_to
//     <cadena>_to: [x, y, z]                     ← contado desde el suelo del modelo
'use strict';
const d = require('./donde'), { euler } = require('./serpiente'), { at } = require('./patas');
const NONE = [0, 0, 0], RAD = Math.PI / 180, SUB = 4, sub = (a, b) => [a[0] - b[0], a[1] - b[1], a[2] - b[2]], add = (a, b, k = 1) => [a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k], far = v => Math.hypot(v[0], v[1], v[2]), one = v => { const L = far(v) || 1; return [v[0] / L, v[1] / L, v[2] / L]; };
const mix = (a, b, k) => [a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k], dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], flip = M => M[0].map((_, i) => M.map(r => r[i]));
const arc = (a, b) => { const [x, y, z] = cross(a, b), c = dot(a, b), k = 1 / (1 + Math.max(c, -0.9999)); return [[c + x * x * k, x * y * k - z, x * z * k + y], [y * x * k + z, c + y * y * k, y * z * k - x], [z * x * k - y, z * y * k + x, c + z * z * k]]; };
const mul1 = (v, k) => [v[0] * k, v[1] * k, v[2] * k], about = ([x, y, z], t) => { const c = Math.cos(t), s = Math.sin(t), k = 1 - c; return [[c + x * x * k, x * y * k - z * s, x * z * k + y * s], [y * x * k + z * s, c + y * y * k, y * z * k - x * s], [z * x * k - y * s, z * y * k + x * s, c + z * z * k]]; };
const pure = M => { const cols = flip(M).map(one); return flip(cols); }; // sin lo que se haya agrandado el hueso
const like = (r, was) => [r, [r[0] + 180, 180 - r[1], r[2] + 180]].map(v => v.map((x, i) => x - 360 * Math.round((x - was[i]) / 360))).sort((a, b) => far(sub(a, was)) - far(sub(b, was)))[0]; // de los giros que dan lo mismo, el más cercano al anterior
// Quita los momentos que no hacen falta: los que ya salen, con menos de `most` grados de error, yendo recto de uno a otro
const thin = (list, most) => {
    const keep = new Set([0, list.length - 1]), cut = (a, b) => { let worst = most, at0 = -1; for (let i = a + 1; i < b; i++) { const k = (list[i][0] - list[a][0]) / (list[b][0] - list[a][0]), e = far(sub(list[i][1], mix(list[a][1], list[b][1], k))); if (e > worst) { worst = e; at0 = i; } } if (at0 > 0) { keep.add(at0); cut(a, at0); cut(at0, b); } };
    cut(0, list.length - 1);
    return list.filter((_, i) => keep.has(i));
};

const of = (m, { floor = 0.5 } = {}) => {
    const chains = [], solids = [], own = { air: NONE }, said = {}, ends = {}, pivot = n => m.bones.find(b => b.name === n).pivot, sum = a => a.reduce((x, y) => x + y, 0);
    const hang = (names, { tip, soft = 1, weight = 160, air = 3, wind = 0, level = 0.8, thick = 0.6, lie = thick, over = 0, fold = 62, side = null, back = 9, hit = true, sewn = null, error = 1.2, key = null }) => {
        const rest = [...names.map(pivot), tip], id = key || names[0].replace(/_1$/, '');
        chains.push({ id, names, rest, N: names.length, lens: names.map((_, i) => far(sub(rest[i + 1], rest[i]))), dirs: names.map((_, i) => one(sub(rest[i + 1], rest[i]))), up: m.bones.find(b => b.name === names[0]).parent, soft, weight, air, wind, level, thick, lie, over, fold: Math.cos(fold * RAD), side, back, hit, sewn, error });
        own[id] = NONE; own[id + '_to'] = [0, 40, -40];
    };
    const solid = (bone, a, b, ra, rb = ra) => solids.push({ bone, a, b, ra, rb });
    const take = (out, { name }) => { said[name] = {}; for (const k of Object.keys(own)) if (out[k]) { said[name][k] = out[k]; delete out[k]; } };
    const groups = () => { const by = new Map(); for (const c of chains) { const k = c.sewn ? c.sewn[0] : c.id; by.set(k, [...(by.get(k) || []), c]); } return [...by.values()]; };

    const run = (name, from) => {
        const A = m.animations[name], bones = A.bones, L = A.length, loop = A.loop === true, n = Math.max(1, Math.round(L / Math.min(0.05, L / 24))), dt = L / n / SUB, says = said[name] || {}, say = (k, t) => says[k] ? at(says[k], t) : own[k];
        const ups = [...new Set(chains.map(c => c.up))], frames = Array.from({ length: n + 1 }, (_, i) => { const t = L * i / n; return { air: say('air', t), solids: solids.map(s => { const f = d.frame(m, bones, t, s.bone); return [d.out(f, s.a), d.out(f, s.b)]; }), up: Object.fromEntries(ups.map(b => { const f = d.frame(m, bones, t, b); return [b, { m: pure(f.m), raw: f }]; })) }; });
        const near = x => Math.max(0, Math.min(n, Math.round(x)));
        // Un látigo o un aro, si la postura lo pide
        const shape = (c, P, t) => {
            const [pull, ring, r] = say(c.id, t); if (pull < 0.01 && ring < 0.01) return P;
            const to = say(c.id + '_to', t), dir = one(sub(to, P[0])), Q = P.map(p => p.slice()), all = sum(c.lens);
            let u = 0; for (let i = 1; i <= c.N; i++) { u += c.lens[i - 1]; Q[i] = mix(Q[i], add(P[0], dir, u), pull * Math.min(1, pull * 1.2)); }
            if (ring > 0.01) { const a0 = Math.atan2(P[0][1] - to[1], P[0][0] - to[0]), lead = Math.min(far(sub(P[0], to)) / all, 0.6), turn = P[0][0] > to[0] ? 1 : -1; u = 0; for (let i = 1; i <= c.N; i++) { u += c.lens[i - 1] / all; const a = a0 + turn * Math.max(0, (u - lead) / (1 - lead)) * Math.PI * 2, spot = (q, z) => add(to, [Math.cos(q) * r, Math.sin(q) * r, z]); Q[i] = mix(Q[i], u < lead ? mix(P[0], spot(a0, 0), u / lead) : spot(a, Math.sin(a * 2) * 0.6), ring); } }
            return Q;
        };
        // Lo suyo de cada una: que no se estire, que no se doble como un papel, que no atraviese nada y que no entre en el suelo
        const hold = ({ c, P, V, was, sides }, f, x) => {
            for (let i = 1; i <= c.N; i++) { const v = sub(P[i], P[i - 1]), off = (far(v) - c.lens[i - 1]) / (far(v) || 0.001); if (i === 1) P[i] = add(P[i], v, -off); else { P[i] = add(P[i], v, -off * 0.6); P[i - 1] = add(P[i - 1], v, off * 0.4); } }
            for (let i = 2; i <= c.N; i++) { const a = c.lens[i - 1], b = c.lens[i - 2], v = sub(P[i], P[i - 2]), g = far(v) || 0.001, least = Math.sqrt(a * a + b * b + 2 * a * b * c.fold); if (g < least) { const k = (least - g) / g; P[i] = add(P[i], v, k * 0.6); if (i > 2) P[i - 2] = add(P[i - 2], v, -k * 0.4); } }
            if (c.hit) solids.forEach((s, j) => { const [a, b] = f.solids[j], ab = sub(b, a), LL = dot(ab, ab) || 1; for (let i = 1; i <= c.N; i++) for (const u of [0.5, 1]) for (const e of c.side ? [-1, 0, 1] : [0]) { let p = mix(P[i - 1], P[i], u); if (e) p = add(p, sides[near(x)], e); const h = Math.max(0, Math.min(1, dot(sub(p, a), ab) / LL)), v = sub(p, add(a, ab, h)), g = far(v) || 0.001, r = s.ra + (s.rb - s.ra) * h + c.thick; if (g < r) P[i] = add(P[i], v, (r - g) / g * (u === 1 ? 1 : 1.3)); } });
            for (let i = 1; i <= c.N; i++) if (P[i][1] < floor + c.lie) { P[i][1] = floor + c.lie; const w = V[i][0] || V[i][2] ? 0.35 : 0; P[i][0] += (was[i][0] - P[i][0]) * w; P[i][2] += (was[i][2] - P[i][2]) * w; } // y que se agarre a él
        };
        // Y para acabar, lo mismo pero exacto, de arriba abajo
        const settle = ({ c, P }) => { for (let i = 1; i <= c.N; i++) {
            let v = one(sub(P[i], P[i - 1])); const l = c.lens[i - 1], low = floor + c.lie + (i === c.N ? c.over * 0.8 : 0);
            if (i > 1) { const w = one(sub(P[i - 1], P[i - 2])), k = dot(v, w); if (k < c.fold) { const q = one(add(v, w, -k)); v = add([w[0] * c.fold, w[1] * c.fold, w[2] * c.fold], q, Math.sqrt(1 - c.fold * c.fold)); } }
            let y = P[i - 1][1] + v[1] * l; if (y < low && P[i - 1][1] - l < low) { y = Math.min(low, P[i - 1][1] + l); const dy = (y - P[i - 1][1]) / l, flat = Math.hypot(v[0], v[2]) || 0.001, w = Math.sqrt(Math.max(0, 1 - dy * dy)) / flat; v = [v[0] * w, dy, v[2] * w]; }
            P[i] = add(P[i - 1], v, l);
        } };
        for (const group of groups()) {
            const last = ends[from[name] || name.startsWith('hit_') && 'wind_' + name.slice(4)]; // el golpe sale de como acabó el aviso
            const all = group.map(c => { const sides = [], spots = frames.map(f => { // dónde estaría cada punto si no colgase, sino que fuera duro
                const u = f.up[c.up], top = d.out(u.raw, c.rest[0]), fw = d.go(u.m, [0, 0, -1]), yaw = Math.atan2(fw[0], -fw[2]), turn = v => [v[0] * Math.cos(yaw) - v[2] * Math.sin(yaw), v[1], v[0] * Math.sin(yaw) + v[2] * Math.cos(yaw)];
                if (c.side) sides.push(turn(c.side));
                return c.rest.map(p => { const v = sub(p, c.rest[0]); return add(top, mix(d.go(u.m, v), turn(v), c.level)); });
            }), old = last && last[c.id]; return { c, sides, spots, P: (old ? old.P : spots[0]).map(p => p.slice()), V: old ? old.V.map(p => p.slice()) : spots[0].map(() => NONE.slice()), film: [] }; });
            const ties = group[0].sewn && group.length > 2 ? group.map((c, k) => { const o = group[(k + 1) % group.length]; return c.rest.map((p, i) => far(sub(p, o.rest[i]))); }) : null;
            const tick = (x, calm, lift = 0) => {
                const t = x / n * L, up = p => [p[0], p[1] + lift, p[2]], f0 = frames[near(x)], f = lift ? { ...f0, solids: f0.solids.map(s => s.map(up)) } : f0, i0 = Math.min(n - 1, Math.floor(x)), turns = Math.max(1, Math.round(L * 0.6));
                for (const a of all) {
                    const { c, V } = a, want = a.spots[i0].map((p, j) => up(mix(p, a.spots[i0 + 1][j], x - i0))), k = Math.exp(-c.air * dt), stiff = 1 - Math.exp(-c.back * (1 - c.soft) * dt); a.was = a.P.map(p => p.slice()); a.P[0] = want[0];
                    for (let i = 1; i <= c.N; i++) { const sway = calm ? 0 : c.wind * i / c.N, w = 2 * Math.PI * turns * t / L - i * 0.9; V[i] = add(V[i].map(v => v * k), [f.air[0] + sway * Math.sin(w), f.air[1] - c.weight + sway * 0.3 * Math.sin(2 * w), f.air[2] + sway * 0.8 * Math.cos(w)], dt); a.P[i] = mix(add(a.P[i], V[i], dt), want[i], stiff); }
                    a.P = shape(c, a.P, t);
                }
                for (let it = 0; it < 6; it++) {
                    for (const a of all) hold(a, f, x);
                    if (ties) all.forEach((a, k) => { const b = all[(k + 1) % all.length], most = a.c.sewn[1]; for (let i = 1; i <= a.c.N; i++) { const v = sub(b.P[i], a.P[i]), g = far(v) || 0.001, l = ties[k][i], off = g > l * most ? (g - l * most) / g : g < l * 0.6 ? (g - l * 0.6) / g : 0; if (off) { a.P[i] = add(a.P[i], v, off * 0.45); b.P[i] = add(b.P[i], v, -off * 0.45); } } });
                }
                for (const a of all) { settle(a); a.V = a.P.map((p, i) => i ? sub(p, a.was[i]).map(v => Math.max(-900, Math.min(900, v / dt))) : NONE.slice()); }
            };
            if (!last) { const deep = Math.max(0, floor + 3 - Math.min(...all.flatMap(a => a.spots[0].map(p => p[1])))); for (const a of all) a.P = a.P.map(p => [p[0], p[1] + deep, p[2]]); const calm = Math.round(3.6 / dt); for (let i = 0; i < calm; i++) tick(0, true, deep * Math.max(0, 1 - i / calm * 1.7)); } // si va agachada, se posa desde arriba
            const whole = loop && !last ? 4 : 1, shoot = () => all.forEach(a => a.film.push(a.P.map(p => p.slice())));
            for (let r = 0; r < whole; r++) for (let i = 0; i < n * SUB; i++) { if (r === whole - 1 && i % SUB === 0) shoot(); tick((i + 1) / SUB, false); }
            shoot();
            for (const { c, film } of all) if (loop) { const gap = film[n].map((p, j) => sub(film[0][j], p)), from = Math.floor(n * 0.7); for (let i = from; i <= n; i++) { film[i] = film[i].map((p, j) => add(p, gap[j], (i - from) / (n - from))); if (i < n) settle({ c, P: film[i] }); } } // que acabe como empezó
            all.forEach(({ c, P, V, film }, k) => {
                const prev = ties && all[(k + all.length - 1) % all.length].film, next = ties && all[(k + 1) % all.length].film, wide = c.side && one(c.side);
                (ends[name] = ends[name] || {})[c.id] = { P, V };
                const out = c.names.map(() => []), was = c.names.map(() => NONE);
                film.forEach((Q, i) => { let up = frames[i].up[c.up].m; for (let j = 0; j < c.N; j++) {
                    const now = one(d.go(up, c.dirs[j])); let want = one(sub(Q[j + 1], Q[j])); const bend = dot(now, want); if (j && bend < 0.17) want = one(add(mul1(now, 0.17), one(add(want, now, -bend)), 0.985)); // como mucho, 80 grados de un tramo al siguiente
                    let W = d.mul(arc(now, want), up);
                    if (ties) { // que el ancho del paño mire de un vecino al otro, como una tela
                        const b = next[i], a = prev[i], go = add(sub(b[j], a[j]), sub(b[j + 1], a[j + 1])), w = d.go(W, wide), x = one(add(go, want, -dot(go, want))), y = one(add(w, want, -dot(w, want))), all = Math.max(-0.7, Math.min(0.7, Math.atan2(dot(cross(y, x), want), dot(y, x))));
                        let T = null, low = 1e9; // lo más parecido a eso sin que la esquina entre en el suelo
                        for (let k = 0; k < 13; k++) { const M = d.mul(about(want, all + (k % 2 ? 1 : -1) * Math.ceil(k / 2) * 0.07), W), dip = Math.abs(d.go(M, wide)[1]) * far(c.side) * 2; if (dip < low) { low = dip; T = M; } if (Q[j + 1][1] - dip > floor + c.lie * 0.5) break; }
                        W = T;
                    }
                    const r = like(euler(d.mul(flip(up), W)), was[j]); was[j] = r; out[j].push([+(L * i / n).toFixed(3), r.map(v => +v.toFixed(1))]); up = W;
                } });
                c.names.forEach((b, j) => { if (loop) out[j][n][1] = out[j][0][1].map((v, q) => v + 360 * Math.round((out[j][n][1][q] - v) / 360)); bones[b] = { ...bones[b], rotation: thin(out[j], Math.min(ties ? 2 : 4, c.error / sum(c.lens.slice(j)) / RAD)) }; });
            });
        }
    };
    const all = (o = {}) => { const from = { hit_release: 'wind_gather', ...o }, late = n => n.startsWith('hit_') || from[n], names = Object.keys(m.animations); for (const n of [...names.filter(n => !late(n)), ...names.filter(late)]) run(n, from); };
    return { own, hang, solid, take, all };
};
module.exports = { of };
