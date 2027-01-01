// Milo Lucifer, quien guarda el libro de los Yevia: abrigo negro hasta los pies con el cuello y los puños de piel, y las yemas de los dedos moradas. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('yevia_libro_body', { detail: 2, tex: [128, 128], speed: 0.25, scale: 1, lean: 2, swing: 16, stride: 32, toe: 4.3, heel: 2.9,
    stance: { body: [2, 0, 0], head: [-2, 0, -3], right_arm: [26, 0, 26], left_arm: [26, 0, -26], right_leg: [-2, 0, 3], left_leg: [2, 0, -3] } }), { m, pair, cloth, spike, save } = K, D = require('./detalles')(K);
// El pelo, todo hacia atrás, con la frente al aire
D.casco({ alto: 2, frente: 0, lados: 3, atras: 8, sien: 4, i: 0.02 });
spike('mechon_1', [0, 33.2, -3.6], 7, 3, [80, 0, 0], { deep: 2 });
spike('right_mechon_1', [2.6, 33, -3.6], 8, 3, [84, 0, -12], { deep: 2 });
spike('right_mechon_2', [4.4, 31.4, -3.6], 8, 3, [96, 0, -10], { deep: 2 });
spike('right_mechon_3', [4.2, 29, 0.6], 6, 3, [122, 0, -12], { deep: 2 });
spike('right_mechon_4', [2, 28, 4], 5, 4, [150, 0, -6], { deep: 2 });
pair('head', 'right_oreja', [3.9, 26.2, -1.8], [1, 2, 2], 'piel');
pair('head', 'right_pendiente', [4.3, 24.2, -1.8], [2, 2, 2], 'piel', { i: -0.15 });
// El abrigo, abierto sobre el pecho
pair('body', 'right_abrigo', [2.3, 12, -2.95], [2, 11, 1], 'piel', { i: 0.05 });
D.corona('piel_cuello', 'body', [0, 22.8, 0.4], [5.4, 3.4], 14, [3, 3, 3], { desde: 34, hasta: 326 });
D.falda({ y: 13, largo: [4, 4, 3], abre: 9, abre_lado: 9, hueco: 2, cadera: false, vuelo: 2, pega: 0.35, soft: 0.5 });
D.corona('right_piel', 'right_arm', [6, 14, 0], [2.5, 2.5], 8, [2, 3, 2]);
D.corona('left_piel', 'left_arm', [-6, 14, 0], [2.5, 2.5], 8, [2, 3, 2]);
D.mano('right_arm', { abierta: 26, largo: 3, palma: [4, 2, 3], y: 13 });
D.mano('left_arm', { abierta: 26, largo: 3, palma: [4, 2, 3], y: 13 });
D.cinturon({ y: 11.4, alto: 2, hebilla: false, i: 0.2 });
D.bota({ alto: 5, empeine: 2, vuelta: 1 });
save();
