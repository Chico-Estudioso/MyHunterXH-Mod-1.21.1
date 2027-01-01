// Lo que se estira entre dos sitios: la goma de Hisoka, un hilo. Nace en la punta de un dedo y llega a la otra mano o adonde se diga. Se estira, se afina y hace barriga sola.
//
//     const C = require('./cuerda').of(m, { bone: 'gum', long: 12, draw: (bone, [x, y, z], long) => … });     ← después de persona.js. Dibuja cada mitad colgando recta de ese punto
//     J = of(m, { own: { ...C.own }, dress: (out, times) => C.move(out, times) });
//     Y en una postura:   gum: [cuánto se ve, lo que cuelga por el medio, lo gorda que es]       ← sin ella, no hay
//                         gum_to: [x, y, z]                                                         ← el otro extremo cuando va suelta, en píxeles y desde el suelo del modelo
//                         gum_far: [1, 0, 0]                                                        ← 0, a la otra mano; 1, al punto de gum_to
'use strict';
const d = require('./donde'), { euler } = require('./serpiente'), { at } = require('./patas');
const NONE = [0, 0, 0], sub = (a, b) => a.map((v, i) => v - b[i]), far = v => Math.hypot(...v), mix = (a, b, k) => a.map((v, i) => v + (b[i] - v) * k);
const of = (m, { bone = 'gum', from = 'right', long = 12, reach = 6, draw }) => {
    const { index: i } = m.size, tip = [i[0] - 0.8, i[1] - reach, i[2]], mir = (v, k) => [v[0] * k, v[1], v[2]], K = from === 'right' ? 1 : -1, home = mir(tip, K), to = from === 'right' ? 'left' : 'right';
    const HALF = [bone + '_a', bone + '_b'], N = { to: bone + '_to', far: bone + '_far' };
    HALF.forEach(b => { m.bone(b, 'root', home); draw(b, home, long); });
    const own = { [bone]: NONE, [N.to]: home, [N.far]: NONE };
    // El giro que lleva lo que cuelga recto a esa dirección, sin retorcerlo
    const aim = v => { const L = far(v) || 1, q = v.map(x => -x / L), k = 1 / (1 + Math.max(q[1], -0.9999)), [x, , z] = q; return euler([[1 - x * x * k, x, -x * z * k], [-x, q[1], -z], [-x * z * k, z, 1 - z * z * k]]); };
    // De los giros que dan lo mismo, el que menos se aparta del anterior: si no, entre dos momentos daría la vuelta por el otro lado
    const like = (r, was) => [r, [r[0] + 180, 180 - r[1], r[2] + 180]].map(v => v.map((x, i) => x - 360 * Math.round((x - was[i]) / 360))).sort((a, b) => far(sub(a, was)) - far(sub(b, was)))[0];
    const move = (out, times) => {
        const tr = Object.fromEntries([[bone, bone], ...Object.values(N).map(n => [n, n])].map(([n]) => { const v = out[n]; delete out[n]; return [n, t => v ? at(v, t) : own[n]]; }));
        const ends = t => {
            const F = d.frame(m, out, t, 'root'), A = d.where(m, out, t, `${from}_index`, home), B = mix(d.where(m, out, t, `${to}_index`, mir(tip, -K)), tr[N.to](t), tr[N.far](t)[0]), M = mix(A, B, 0.5);
            M[1] -= tr[bone](t)[1];
            return [A, B, M].map(p => d.inside(F, p));
        };
        const fine = times.flatMap((t, i) => i ? [0.25, 0.5, 0.75, 1].map(u => times[i - 1] + (t - times[i - 1]) * u) : [t]); // más momentos que el cuerpo: las dos mitades se tienen que encontrar siempre
        HALF.forEach((b, j) => {
            const seen = fine.find(t => tr[bone](t)[0] > 0.02), dir = t => { const e = ends(t); return aim(sub(e[2], e[j])); }; let last = seen === undefined ? NONE : dir(seen); // mientras no se ve, se queda como estaba
            const all = fine.map(t => { const e = ends(t), v = sub(e[2], e[j]), L = far(v), [show, , fat] = tr[bone](t), w = Math.max(0.01, show * (fat || 1) * Math.max(0.35, Math.min(1.2, Math.sqrt(long / Math.max(L, 1))))); return [t, e[j], last = show > 0.02 ? like(aim(v), last) : last, [w, show > 0.02 ? Math.max(0.01, L / long) : 0.01, w]]; });
            out[b] = { position: all.map(([t, p]) => [t, sub(p, home)]), rotation: all.map(([t, , r]) => [t, r]), scale: all.map(([t, , , s]) => [t, s]) };
        });
    };
    return { own, move, tip: home };
};
module.exports = { of };
