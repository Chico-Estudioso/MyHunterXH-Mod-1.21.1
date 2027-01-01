// Un brazo de placas que acaba en garfio, para lo que sale de una espalda: por dentro, carne oscura con grietas encendidas; por encima, una placa por tramo que monta sobre la siguiente; en cada
// codo, un nudo y una púa. Va de oscuro en la raíz a vivo en la punta. Los tramos son los de serpiente.js, así que se mueve con sus rumbos.
//
//     const hook = require('./garfio');
//     const { end, last } = hook(m, { name: 'limb_1', parent: 'limb_1', from, len: 16, thick: [9, 8, 7, 5, 3], rest: [[20, 60], …], tones: ['limb_1', …], claw: 'claw', spine: 'bone' });
//
// thick, el grosor de cada tramo; tones, el color de cada uno (en m.paint); end, donde empieza la uña: ahí va lo que agarre.
'use strict';
const s = require('./serpiente');
const NAIL = [[3, 6, 7, -0.3], [2, 5, 7, -0.12], [1, 3, 6, 0.14]]; // ancho, alto, largo y tono de cada pieza de la uña
module.exports = (m, { name, parent, from, len, thick, rest, tones, claw = 'claw', spine = null, blade = 1 }) => {
    const n = rest.length, L = typeof len === 'function' ? len : () => len;
    return s.build(m, { name, parent, from, sign: 1, len: L, rest, draw: (i, bone, [x, y, z], long) => {
        const t = thick[i], o = { sheet: 'limb' }, box = (part, mid, size, mat, r, opt) => m.box(bone, `${bone}_${part}`, [mid[0] - size[0] / 2, mid[1] - size[1] / 2, mid[2] - size[2] / 2], size, mat, { r, o: mid, ...o, opt: { paint: tones[i], ...opt } });
        box('meat', [x, y - 0.5, z + long / 2], [t - 1, t - 1, long + 1], 'gash', [0, 0, 0], { along: 2, shade: -0.16, seam: 'crack', open: 0.45, lit: 0.3 });
        box('knot', [x, y, z], [t - 1, t, t - 1], 'gash', [45, 0, 0], { shade: -0.24, share: 2 });
        if (i) { const thin = Math.max(2, Math.round(t * 0.5)); box('tendon', [x, y - 0.3, z - 1.5], [thin, thin, 7], 'gash', [0, 0, 0], { along: 2, shade: -0.3, share: 3 }); } // el tendón: va metido en el tramo de antes, y se ve al estirarse
        const flat = Math.max(2, Math.round(t * 0.45)); // la placa de encima: la punta se levanta y tapa el codo siguiente
        box('plate', [x, y + t / 2 - flat / 2 + 0.6, z + long / 2 + 0.5], [t + 1, flat, long - 1], 'gash', [-4, 0, 0], { along: 2, shade: 0.12, big: 5.4 });
        if (t > 4) box('keel', [x, y + t / 2 + 1.1, z + long / 2], [Math.max(1, t - 6), 2, long - 5], 'gash', [-6, 0, 0], { along: 2, shade: 0.26 });
        if (i) box('thorn', [x, y + t / 2 + 1.4, z + 0.6], [t > 6 ? 2 : 1, t > 5 ? 5 : 4, t > 6 ? 2 : 1], 'bone', [40, 0, 0], { paint: spine || claw, shade: -0.1, share: 3 });
        if (i < n - 1) return;
        // La uña: tres piezas que se curvan hacia abajo y se afilan
        let at = [x, y, z + long - 1], turn = 8;
        NAIL.forEach(([w, h, d, shade], j) => {
            d = Math.round(d * blade);
            m.box(bone, `${bone}_claw_${j + 1}`, [at[0] - w / 2, at[1] - h / 2, at[2] - 1], [w, h, d + 1], 'bone', { r: [turn, 0, 0], o: at.slice(), ...o, opt: { paint: claw, shade } });
            at = [at[0], at[1] - Math.sin(turn * Math.PI / 180) * d, at[2] + Math.cos(turn * Math.PI / 180) * d]; turn += 17;
        });
    } });
};
// Dónde acaba la punta de la uña: [0, lo que baja, lo que se aleja] desde donde empieza
module.exports.nail = (blade = 1) => { let turn = 8, out = [0, 0, 0]; NAIL.forEach(([, , d]) => { d = Math.round(d * blade); out = [0, out[1] + Math.sin(turn * Math.PI / 180) * d, out[2] + Math.cos(turn * Math.PI / 180) * d]; turn += 17; }); return out; };
