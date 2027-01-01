// Alas de mariposa: dos por lado, cada una con la punta suelta, que se abren enteras y se pliegan a la espalda como una capa. La forma está en mariposa.json y se pinta con mariposa.py.
//
//     const W = require('./mariposa');   W.build(m, { at: [2, 45, 4.4], parent: 'chest' });      m.paint = { …, ...W.PAINT }
//     J = of(m, { own: { wings: [0, 0, 0] }, dress: (out, times, info) => W.move(out, times, info) });
//     Y en una postura: wings: [abiertas (0, una capa; 1, del todo), hacia atrás (+) o hacia delante (−), subidas], las dos últimas en grados
'use strict';
const SHAPE = require('./mariposa.json');
const { at } = require('./patas');
const PAINT = {
    wing_ink: ['08070c', '100e16', '1a1722', '272232', '383046', '4c4260'], wing_spot: ['8a86a0', 'b4b0c4', 'd8d4e2', 'eeecf4', 'ffffff'],
    wing_rose: ['7a2850', 'b0406e', 'd8648c', 'f090ac', 'ffc0cc'], wing_gold: ['8a6a20', 'b8963a', 'dcc05c', 'f2de8c', 'fff4c4'], wing_green: ['1e7a50', '34a468', '5ccc84', '94e6a4', 'd0f8c8'],
    wing_cyan: ['146a80', '2496a8', '44c0cc', '80e0e0', 'c4f6f0'], wing_blue: ['203a90', '3458b8', '5080dc', '84aef2', 'c0dcff'], wing_violet: ['42207c', '6434a4', '8c54cc', 'b484e8', 'dcbcfa'],
};
const FOLD = { fore: -116, hind: -26 }, SMALL = { fore: [0.56, 0.5], hind: [0.52, 0.74] }; // plegadas se cierran como un abanico: más a lo ancho que a lo largo

const build = (m, { at: [X, Y, Z], parent = 'chest' }) => {
    for (const [n, k] of [['right', 1], ['left', -1]]) {
        m.bone(n + '_wing', parent, [X * k, Y, Z]);
        m.box(n + '_wing', 'wing_root', [X * k - 1.5, Y - 2.5, Z - 1.2], [3, 5, 3], 'cloth', { sheet: 'wings', opt: { paint: 'wing_ink' } }); // de donde nacen las dos: tapa la unión
        for (const [which, back] of [['fore', 0], ['hind', 1.04]]) {
            const bone = `${n}_${which}`, [inner, tip] = SHAPE[which].plates;
            m.bone(bone, n + '_wing', [X * k, Y, Z + back]);
            m.bone(bone + '_tip', bone, which === 'fore' ? [(X + tip[0]) * k, Y + 12, Z + back] : [(X + 16) * k, Y + tip[1] + tip[3], Z + back]);
            [[bone, inner], [bone + '_tip', tip]].forEach(([b, [u, v, w, h]]) => m.plate(b, b, [k > 0 ? X + u : -X - u - w, Y + v, Z + back], [w, h, 1], 'butterfly', { sheet: 'wings', opt: { paint: 'wing_ink', wing: which, side: k, u, v } }));
        }
    }
};

// De [abiertas, atrás, subidas] a los giros de los diez huesos. La punta y las de abajo llegan un poco tarde. Plegadas caen rectas aunque el cuerpo se doble
const move = (out, times, { length, loop }, { lean = ['body', 'chest'] } = {}) => {
    const track = out.wings || [[0, [0, 0, 0]]], w = t => typeof track === 'function' ? track(t) : at(track, t); delete out.wings;
    const late = (t, d) => loop === true ? (t - d + length) % length : Math.max(0, t - d * Math.min(1, (length - t) / 0.3));
    const bow = t => lean.reduce((sum, b) => sum + (out[b] && out[b].rotation ? at(out[b].rotation, t)[0] : 0), 0), mix = (a, b, k) => a + (b - a) * k;
    for (const [n, k] of [['right', 1], ['left', -1]]) {
        const rot = f => ({ rotation: times.map(t => [t, f(t)]) }), size = which => times.map(t => { const o = w(t)[0]; return [t, [mix(SMALL[which][0], 1, o), mix(SMALL[which][1], 1, o), 1]]; });
        out[n + '_wing'] = rot(t => { const [o, back] = w(t); return [(1 - o) * (Math.max(-6, Math.min(60, -bow(late(t, 0.08)) * 0.75)) - 6), k * ((1 - o) * 15 - back), 0]; });
        out[n + '_fore'] = { ...rot(t => { const [o, , up] = w(t); return [0, 0, k * ((1 - o) * FOLD.fore + up)]; }), scale: size('fore') };
        out[n + '_hind'] = { ...rot(t => { const [o, back, up] = w(t); return [0, k * (back - w(late(t, 0.05))[1]) * 0.8, k * ((1 - o) * FOLD.hind + up * 0.5)]; }), scale: size('hind') };
        out[n + '_fore_tip'] = rot(t => [0, k * Math.max(-40, Math.min(40, (w(t)[1] - w(late(t, 0.08))[1]) * 0.9)), 0]);
        out[n + '_hind_tip'] = rot(t => [Math.max(-24, Math.min(24, (w(t)[1] - w(late(t, 0.12))[1]) * 0.5)), 0, 0]);
    }
};
module.exports = { build, move, PAINT, SHAPE };
