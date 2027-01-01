// Algo que va en la mano, se lanza y vuelve: un balón, una carta. En la postura se dice quién lo lleva; adónde va la mano, se calcula solo.
//
//     const S = require('./suelto').of(m, { bone: 'ball', radius: 5.5 });      ← después de persona.js: lee las manos de m.size. El hueso cuelga de root y nace en la palma (S.home)
//     J = of(m, { own: { ...S.own }, dress: (out, times, info) => S.move(out, times, info) });
//     Y en una postura:   ball_in: [mano derecha, mano izquierda, tamaño]      ← de 0 a 1. Lo que falte hasta 1 entre las dos manos, suelto. Con tamaño 0 no está
//                         ball: [x, y, z]                                      ← dónde está cuando va suelto, en píxeles y contando desde el suelo del modelo
//                         ball_on: [1, 0, 0]                                   ← en la punta del índice en vez de en la palma
//                         ball_lift: [x, y, z]                                 ← lo que se separa de la mano que lo lleva: para botarlo o lanzarlo y volver a cogerlo
//                         ball_roll: [x, y, z]                                 ← lo que ha rodado, en grados
'use strict';
const d = require('./donde'), { at } = require('./patas');
const NONE = [0, 0, 0], mix = (a, b, k) => a.map((v, i) => v + (b[i] - v) * k);

const of = (m, { bone = 'ball', radius = 5, side = 'right', long = 7, shown = true } = {}) => {
    const { wrist: w, index: i } = m.size, mir = (v, k) => [v[0] * k, v[1], v[2]];
    const palm = [w[0] - radius - 1.2, (w[1] + i[1]) / 2 - 2, (w[2] + i[2]) / 2 + 0.6], tip = [i[0] - 0.9, i[1] - long * 0.92 - radius + 0.4, i[2]], k0 = side === 'right' ? 1 : -1, home = mir(palm, k0);
    const N = { free: bone, held: bone + '_in', on: bone + '_on', lift: bone + '_lift', roll: bone + '_roll' };
    const own = { [N.free]: home, [N.held]: [side === 'right' ? 1 : 0, side === 'right' ? 0 : 1, shown ? 1 : 0], [N.on]: NONE, [N.lift]: NONE, [N.roll]: NONE };
    const move = (out, times, { length }) => {
        const track = Object.fromEntries(Object.entries(N).map(([k, n]) => { const v = out[n]; delete out[n]; return [k, t => v ? at(v, t) : own[n]]; }));
        const hand = (t, n, k) => d.where(m, out, t, n + '_hand', mir(mix(palm, tip, track.on(t)[0]), k));
        const spot = t => { const [r, l] = track.held(t), up = track.lift(t), free = 1 - r - l, all = [[r, () => hand(t, 'right', 1)], [l, () => hand(t, 'left', -1)], [free, () => track.free(t)]].filter(v => Math.abs(v[0]) > 1e-4).map(([k, f]) => [k, f()]); return [0, 1, 2].map(j => all.reduce((s, [k, v]) => s + v[j] * k, up[j])); };
        const roll = times.map(t => [t, track.roll(t)]), last = roll[roll.length - 1][1];
        if (last.some(v => Math.abs(v) >= 359)) roll.push([length, last.map(v => v - 360 * Math.round(v / 360))]); // vueltas enteras: acaba como empezó
        out[bone] = { position: times.map(t => [t, d.inside(d.frame(m, out, t, 'root'), spot(t)).map((v, j) => v - home[j])]), rotation: roll, scale: times.map(t => { const s = Math.max(0.01, track.held(t)[2]); return [t, [s, s, s]]; }) };
    };
    return { home, own, move };
};
module.exports = { of };
