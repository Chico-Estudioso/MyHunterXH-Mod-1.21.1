// Las figuras de Papel doblado: láminas recortadas en punta y puestas en ángulo, como en una figura de verdad. Hechas al doble: 32 píxeles son un bloque, y se dibujan a la mitad.
//
//     const P = require('./papel');   m.detail = 1; m.paint = P.PAINT;   const { fold, dot } = P.of(m);
//     fold('right_wing', 'right_wing', [3, 8, -5], [14, 1, 12], { cut: [[0, 0], [1, 0.9], [0, 1]], creases: [[0, 0.3, 1, 0.9]], r: [0, 0, 8], o: [3, 8, 0] })
//         ← una lámina: una de las tres medidas es 1. cut y creases, de 0 a 1 en la cara ancha: primero la x (o la y, si va de canto) y luego la z (o la y). Lo cuenta pincel.py
//     dot('head', 'ojo', [0, 9, -6], [1, 1, 1], 'writing', { glow: 1 })     ← un punto de tinta encima del papel: ojos, marcas y sellos
//     P.crackle(…)     ← temblor de papel: seco, a saltitos, no una ola
'use strict';
const { keys } = require('./gestos');
const PAINT = {
    paper: ['8a8698', 'b2aebc', 'd2ced8', 'e8e5ea', 'f6f4f4', 'ffffff'], back: ['7a7490', '9c96b0', 'bcb6cc', 'd4cfe0', 'e6e2ee', 'f6f4fa'], // el revés, un poco más malva: así se ve cada doblez
    writing: ['1c1230', '3a2466', '5e3a9c', '8a5cd0', 'b48cf0'], seal: ['4a0f1e', '8a1c34', 'c03450', 'e06078', 'f8a0ac'], light: ['5a3a9c', '8a5cd0', 'b48cf0', 'dcc4ff', 'ffffff'], glow: ['5a3a9c', '8a5cd0', 'b48cf0', 'dcc4ff', 'ffffff'],
};
const of = m => {
    const fold = (bone, name, from, size, { r, o, paint = 'paper', shade = 0, sheet = 'paper', i = 0, ...more } = {}) => m.plate(bone, name, from, size, 'paper', { r, o: o || from.map((v, k) => v + size[k] / 2), i, sheet, opt: { paint, shade, ...more } });
    const dot = (bone, name, mid, size, paint = 'writing', { r, o = mid, shade = -0.2, glow } = {}) => m.flat(bone, name, mid.map((v, k) => v - size[k] / 2), size, 'paper', { r, o, sheet: 'small', opt: { paint, shade, ...(glow ? { glow } : {}) } });
    return { fold, dot };
};
// Un temblor de papel: pasa de un ángulo a otro de golpe y se queda. n saltos por vuelta
const crackle = (L, n, amp, seed = 0) => { const list = [[0, [0, 0, 0]]]; for (let i = 1; i < n; i++) { const t = L * i / n, f = k => Math.sin((i * 12.9898 + seed * 78.233 + k * 37.7) * 1.7) * amp[k]; list.push([Math.round((t - 0.03) * 1000) / 1000, list[list.length - 1][1]], [Math.round(t * 1000) / 1000, [f(0), f(1), f(2)].map(v => Math.round(v * 100) / 100)]); } list.push([Math.round((L - 0.03) * 1000) / 1000, list[list.length - 1][1]], [L, [0, 0, 0]]); return { rotation: list }; };
module.exports = { PAINT, of, crackle, keys };
