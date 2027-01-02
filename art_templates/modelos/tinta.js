// Las criaturas de la Tinta viva: todo son brochazos. Un brochazo es una caja de un punto a otro, con las hebras a lo largo y la punta seca, a cerdas.
//
//     const T = require('./tinta');   m.paint = T.PAINT;   const { S, stroke, blob, dry, eye, drip } = T.of(m);
//     stroke('body', 'spine', [0, 16, -6], [0, 17, 4], 3, 2, { dry: 1 })       ← de un punto a otro; dry: 1, se seca al llegar, y -1, al salir
//     blob('head', 'skull', [0, 20, -3], [8, 7, 6])                             ← una mancha: donde la brocha se apoya
//     eye('head', 'right_eye', [2.4, 20, -6.4], [2, 1, 1])                      ← lo único que brilla
//     drip('body', 1, [1, 8, 0])                                                ← la gota que le cuelga. Se mueve con T.drips(L, n)
//     T.drips(L, 3)                                                             ← se estiran, caen y vuelven a llenarse, cada una a su ritmo, dentro de un bucle
'use strict';
const RAD = Math.PI / 180, R = v => Math.round(v * 1000) / 1000;
const PAINT = {
    ink: ['030305', '07070b', '0d0e14', '15171f', '21242f', '3a4050'],      // la tinta cargada
    wash: ['262b36', '48505f', '6b7586', '8f99a8', 'b0b8c4', 'd3d9e1'],     // la misma tinta con agua
    pale: ['6c7482', '919aa8', 'b6bec9', 'd0d6de', 'e4e8ed', 'f8fafb'],     // casi todo agua
    tooth: ['6c7482', '9aa2ae', 'c2c8d0', 'dfe3e8', 'f2f4f6', 'ffffff'],
    light: ['6a7c86', '9cb4bc', 'cfe2e6', 'f0fafa', 'ffffff'], glow: ['6a7c86', '9cb4bc', 'cfe2e6', 'f0fafa', 'ffffff'],
};
const of = m => {
    const S = (paint, shade = 0, more = {}) => ({ paint, shade, ...more });
    // El giro que lleva el eje z de una caja de a hacia b
    const aim = (a, b) => { const d = b.map((v, i) => v - a[i]), l = Math.hypot(...d); return { l, r: [R(-Math.asin(d[1] / l) / RAD), R(Math.atan2(d[0], d[2]) / RAD), 0] }; };
    const stroke = (bone, name, a, b, w, t, { paint = 'ink', shade = 0, sheet = 'body', i = 0, over = 0, ...more } = {}) => {
        const { l, r } = aim(a, b), n = Math.max(1, Math.round(l + over)), mid = a.map((v, k) => (v + b[k]) / 2), size = [w, t, n];
        return m[w === 1 || t === 1 ? 'plate' : 'box'](bone, name, mid.map((v, k) => R(v - size[k] / 2)), size, 'ink', { r, o: mid.map(R), i, sheet, opt: S(paint, shade, { flow: 'z', ...more }) });
    };
    const blob = (bone, name, mid, size, { paint = 'wash', shade = 0, sheet = 'body', r, o = mid, i = 0, ...more } = {}) => m.box(bone, name, mid.map((v, k) => R(v - size[k] / 2)), size, 'ink', { r, o, i, sheet, opt: S(paint, shade, more) });
    const eye = (bone, name, mid, size, r) => m.flat(bone, name, mid.map((v, k) => R(v - size[k] / 2)), size, 'light', { r, o: mid, sheet: 'small', opt: S('light', 0, { glow: true }) });
    const drip = (bone, n, [x, y, z], k = 1) => {
        m.bone('drip_' + n, bone, [x, y, z]);
        m.flat('drip_' + n, `drip_${n}_thread`, [x - 0.4 * k, y - 2.2 * k, z - 0.4 * k], [0.8 * k, 2.8 * k, 0.8 * k], 'husk', { sheet: 'small', opt: S('ink', -0.1) });
        m.flat('drip_' + n, `drip_${n}_drop`, [x - 0.8 * k, y - 3.6 * k, z - 0.8 * k], [1.6 * k, 1.8 * k, 1.6 * k], 'husk', { sheet: 'small', opt: S('ink', -0.1) });
    };
    return { S, stroke, blob, eye, drip, aim };
};
// Gotas: se llenan despacio, se estiran y caen. fall: lo que hay hasta el suelo, en sus píxeles
const drips = (L, n, fall = 2) => Object.fromEntries(Array.from({ length: n }, (_, i) => {
    const scale = [], position = [], off = (i * 0.37) % 1, N = 24;
    for (let k = 0; k <= N; k++) {
        const u = (k / N + off) % 1, t = R(L * k / N), full = Math.min(1, u / 0.6), drop = Math.max(0, (u - 0.72) / 0.2);
        const s = u > 0.94 ? 0.05 : 0.35 + 0.65 * full, long = u < 0.6 ? 0.4 + 0.5 * full : u < 0.72 ? 0.9 + 0.7 * (u - 0.6) / 0.12 : 1;
        scale.push([t, [R(s), R(s * long), R(s)]]); position.push([t, [0, u > 0.94 ? 0 : R(-fall * Math.min(1, drop) ** 2), 0]]);
    }
    return ['drip_' + (i + 1), { scale, position }];
}));
module.exports = { PAINT, of, drips, R };
