// Papel doblado: la hoja, en ocho paños para poder doblarla de verdad; lo que llevaba escrito, un dibujo por encargo; y los trozos en los que revienta.
'use strict';
const { Model } = require('./taller'), P = require('./papel');
const m = new Model('paper_folding', [64, 48]);
m.paint = { ...P.PAINT, ember: ['4a0f1e', 'a82c20', 'f07830', 'ffc870', 'fff4d0'] };
const { fold, dot } = P.of(m), Y = 16;
m.bone('root', null, [0, 0, 0]);
// La hoja: cuatro columnas y dos filas. Cada paño, con el centro de la hoja en el cero
for (let j = 0; j < 2; j++) for (let i = 0; i < 4; i++) {
    const name = `hoja_${j * 4 + i}`, x = -8 + 4 * i, y = Y - 8 + 8 * j;
    m.bone(name, 'root', [0, Y, 0]);
    fold(name, 'pano_' + (j * 4 + i), [x, y, -0.5], [4, 8, 1], { shade: 0.03 * ((i + j) % 2), fine: 2, text: [i ? 0.12 : 0.3, j ? 0.62 : 0.1, i < 3 ? 1 : 0.8, j ? 0.9 : 0.38], creases: [[0.5, 0, 0.5, 1]] });
}
// Lo escrito: trazos de luz, a un pelo por delante de la hoja. Cada uno, en su sitio del modelo y con el centro en su pivote
const sign = (n, x, list) => { m.bone('sello_' + n, 'root', [x, Y, 0]); list.forEach(([mid, size, roll = 0], k) => dot('sello_' + n, `trazo_${n}_${k}`, [x + mid[0], Y + mid[1], 0], [size[0], size[1], 1], 'glow', { glow: true, shade: -0.06 * (k % 3), r: [0, 0, roll] })); };
sign(0, 40, [[[0, 0], [5, 5], 45], ...[0, 45, 90, 135, 180, 225, 270, 315].map((a, k) => { const r = a * Math.PI / 180, l = k % 2 ? 3 : 5; return [[Math.cos(r) * 7, Math.sin(r) * 7], [l, 1.6], a]; })]); // estalla
sign(1, 64, [[[0, -1.6], [7, 7], 45], [[0, 3.6], [3.6, 3.6], 45], [[0, 6.4], [1.4, 3]], [[-6.4, -4.6], [2, 2], 45], [[6.2, 1.2], [1.6, 1.6], 45]]); // gotea
sign(2, 88, [[[-4.4, 2.4], [7, 1.6], 28], [[4.4, 2.4], [7, 1.6], -28], [[-4.4, -2.4], [7, 1.6], -28], [[4.4, -2.4], [7, 1.6], 28], [[0, 0], [4, 4], 45], [[0, 6.6], [1.4, 2.6]], [[-4.6, 6], [1.4, 2.4], 24], [[4.6, 6], [1.4, 2.4], -24]]); // mira
sign(3, 112, [[[-5.4, 0], [2.6, 2.6], 45], ...[[3.4, 0], [6.4, 0], [9.2, 0]].flatMap(([r], k) => [-36, 0, 36].map(a => { const t = a * Math.PI / 180; return [[-5 + Math.cos(t) * r, Math.sin(t) * r], [1.4, r * 0.62], a]; }))]); // oye
sign(4, 136, [[[0, 0], [14, 1.6]], [[0, 0], [1.6, 14]], [[-2.8, 2.6], [5, 1.6], -38], [[2.8, 2.6], [5, 1.6], 38], [[-3, 5], [4.4, 1.4], 18], [[3, 5], [4.4, 1.4], -18]]); // entrega: un lazo
// Los trozos
[[[6, 5], [[0, 0.2], [0.6, 0], [1, 0.5], [0.7, 1], [0.1, 0.8]]], [[5, 6], [[0.2, 0], [1, 0.3], [0.8, 1], [0, 0.7]]], [[4, 4], [[0, 0], [1, 0.2], [0.5, 1]]]].forEach(([[w, h], cut], k) => {
    m.bone('trozo_' + k, 'root', [-40 - 12 * k, Y, 0]);
    fold('trozo_' + k, 'trozo_' + k, [-40 - 12 * k - w / 2, Y - h / 2, -0.5], [w, h, 1], { cut, creases: [[0, 0.5, 1, 0.6]], fine: 2, text: k < 2 ? [0.2, 0.2, 0.9, 0.9] : undefined, paint: k === 2 ? 'back' : 'paper' });
});
m.pack([/./]);
m.save(process.argv[2]);
