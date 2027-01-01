// Nobunaga: el moño, el kimono morado con su faja gris y la katana, que no suelta; la vaina, en la cadera. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('nobunaga_body', { tex: [128, 128], over: ['hat'], speed: 0.27, scale: 1, lean: 4, swing: 16, stride: 32, toe: 3.5, heel: 2.9, hold: ['right_arm'],
    stance: { body: [-3, -8, 0], head: [-2, 8, 0], right_arm: [22, 0, 10], left_arm: [14, 0, -10], right_leg: [-9, 0, 5], left_leg: [8, 0, -5] } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
// El moño: la cinta gris, el rulo y las puntas que se le escapan
m.box('head', 'mono_cinta', [-1, 31.6, 1], [2, 2, 2], 'piel', { r: [28, 0, 0], o: [0, 32, 2], i: 0.2 });
m.box('head', 'mono', [-1.5, 33, 0.5], [3, 2, 3], 'piel', { r: [28, 0, 0], o: [0, 32, 2], i: 0.1 });
spike('mono_punta_a', [0, 34.4, 3.4], 3, 3, [66, 0, 0], { deep: 2 });
spike('right_mono_punta', [0.8, 34.4, 3], 3, 2, [44, 0, -30]);
pair('head', 'right_patilla', [3.7, 26.6, -2.2], [1, 4, 2], 'piel');
for (const [s, k] of [['right', 1], ['left', -1]]) cloth(s + '_mechon', 'head', [3.8 * k, 31, -4.15], 1, [3, 3], { i: -0.1, soft: 0.5, wind: 10, hit: false });
D.kimono({ largo: [5, 5], abre: 10, manga: { bolsa: [4, 3], ancho: 6 }, faja: { y: 12.4, alto: 2, cuerda: 0, lazo: false } });
D.sandalia();
D.katana('right_arm', { largo: 15, inclina: 32, y: 12.6 });
D.vaina({ z: -2, y: 13.4 });
save();
