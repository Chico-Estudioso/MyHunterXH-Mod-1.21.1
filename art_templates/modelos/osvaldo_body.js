// Lance, de joven: el pelo rosa de punta, la casaca azul, la capa granate y su dragoncito al hombro. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('osvaldo_body', { detail: 2, tex: [256, 128], speed: 0.26, scale: 1.03, lean: 4, swing: 22, stride: 35, toe: 4.3, heel: 2.8,
    stance: { body: [0, 5, 0], head: [-3, -6, 2], right_arm: [-6, 0, 13], left_arm: [2, 0, -8], right_leg: [-3, 0, 4], left_leg: [3, 0, -4] },
    // El dragón respira a su aire, bate el ala y mira a los lados; al andar se agarra
    moves: ({ wave, W }) => { const A = K.m.animations; for (const n in A) { const I = n === 'walk' ? W * 2 : A[n].length, t = n === 'walk' ? 1 : Math.max(1, Math.round(I / 2)), L = A[n].length;
        A[n].bones.dragon = { rotation: wave(L, [2.5, 0, 2], { turns: t }) }; A[n].bones.dragon_cara = { rotation: wave(L, [4, 12, 3], { turns: Math.max(1, Math.round(L / 4)), phase: 0.2 }) }; A[n].bones.dragon_ala = { rotation: wave(L, [0, 16, 8], { turns: Math.max(1, Math.round(L * 1.2)) }) }; A[n].bones.dragon_cola = { rotation: wave(L, [6, 0, 9], { turns: t, phase: 0.35 }) }; }
        return {}; } }), { m, pair, spike, save } = K, D = require('./detalles')(K);
// El pelo: corto por la cara y de punta hacia fuera por arriba y por los lados
D.casco({ alto: 2, frente: 1, lados: 3, atras: 7, sien: 4 });
D.rizos('pelo_b', [[-1.6, 34, -2.6, [5, 2, 4], 12], [1.8, 34.2, 0.4, [5, 2, 5], -10], [-2.8, 31.4, -5, [3, 2, 1], 0], [2.9, 31, -5, [3, 3, 1], 0]]);
// Casi todo, barrido hacia su derecha: al otro lado va el dragón, y tiene que verse
spike('punta_1', [0.4, 33.6, -3.4], 5, 3, [22, 0, -30], { deep: 2 });
spike('punta_2', [-2, 33.8, -1], 3, 3, [-16, 0, 20], { deep: 2 });
for (const [n, at, len, r] of [[3, [3.4, 32.6, -3], 4, [14, 0, -62]], [4, [3.6, 31, -0.2], 4, [-10, 0, -82]], [5, [3.4, 28.8, 2.4], 3, [-20, 0, -104]], [6, [2.6, 33.4, 2.2], 4, [-40, 0, -40]], [7, [-2.6, 33.2, 2.6], 3, [-50, 0, 20]]]) spike('punta_' + n, at, len, 3, r, { deep: 2 });
spike('right_punta_1', [2, 29, 4], 3, 3, [-112, 0, -14], { deep: 2 });
pair('head', 'right_oreja', [3.9, 26, -1.6], [1, 2, 2], 'piel');
m.box('head', 'pendiente', [4.2, 23.6, -1.6], [1, 3, 2], 'piel', { i: -0.15 });
// La casaca
m.box('body', 'cuello', [-3.5, 22.4, -2.7], [7, 3, 5], 'piel', { i: 0.1 });
D.solapas({ alto: 5, ancho: 3, gira: 12, x: 0.8 });
m.box('body', 'bandolera', [-4.6, 18.6, -3.4], [9, 1, 1], 'piel', { r: [0, 0, -24], o: [0, 19, -3], i: 0.05 });
D.cinturon({ y: 12.6, hebilla: [3, 3] });
m.box('body', 'bolsa', [-5.4, 9.8, -4], [4, 4, 2], 'piel', { i: -0.05 });
m.box('body', 'bolsa_tapa', [-5.4, 12, -4.2], [4, 2, 2], 'piel', { i: 0.1 });
D.falda({ y: 12.6, largo: [3, 3], abre: 12, abre_lado: 11, hueco: 0.4, vuelo: 2, pega: 0.45, cadera: false, soft: 0.45 });
// Los brazos: el brazal de escamas en uno y el guante largo en el otro
D.aro('right_arm', 'brazal', 13.2, 5, { solo: true, i: 0.4 });
D.aro('right_arm', 'manga', 18, 2, { i: 0.35 });
D.aro('left_arm', 'puno', 15.4, 2, { solo: true, i: 0.35 });
// La capa, con el broche de oro
D.capa({ ancho: [12, 16, 19], largo: [7, 7, 7], abre: 14, hombros: 3, cuello: false });
m.box('body', 'broche', [3.4, 20, -3.5], [3, 3, 1], 'piel', { i: 0.1 });
m.box('body', 'broche_hocico', [1.6, 20.4, -3.7], [2, 2, 1], 'piel');
m.box('body', 'broche_cuerno', [5, 22.4, -3.5], [2, 2, 1], 'piel', { r: [0, 0, -30], o: [5.4, 22.6, -3], i: -0.1 });
m.box('body', 'broche_cola', [4.6, 17.4, -3.4], [1, 3, 1], 'piel', { r: [0, 0, 12], o: [5, 20, -2.9], i: 0.05 });
D.bota({ alto: 7, empeine: 2, vuelta: 2 });
pair('right_leg', 'right_hebilla', [1, 2.6, -2.9], [2, 2, 1], 'piel', { i: 0.05 });
// El dragoncito
m.bone('dragon', 'body', [-7, 24, 0]);
m.box('dragon', 'dragon_cuerpo', [-8.2, 24, -1.8], [3, 4, 3], 'piel', { i: 0.1 });
for (const [n, x] of [['a', -8.9], ['b', -5.5]]) m.box('dragon', 'dragon_pata_' + n, [x, 23.8, -2.8], [1, 1, 3], 'piel', { i: 0.2 });
for (const [n, x] of [['a', -8.7], ['b', -5.7]]) m.box('dragon', 'dragon_mano_' + n, [x, 25.6, -2.4], [1, 1, 1], 'piel', { i: 0.1 });
m.bone('dragon_cara', 'dragon', [-6.7, 28, -0.4]);
m.box('dragon_cara', 'dragon_cabeza', [-8.7, 27.6, -3], [4, 4, 4], 'piel', { i: 0.05 });
m.box('dragon_cara', 'dragon_hocico', [-8.2, 27.7, -3.9], [3, 2, 1], 'piel');
for (const [n, x, t] of [['a', -8.9, 14], ['b', -5.5, -14]]) { m.box('dragon_cara', 'dragon_cuerno_' + n, [x, 31.2, -1], [1, 2, 1], 'piel', { r: [-16, 0, t], o: [x + 0.5, 31.4, -0.5], i: 0.05 }); m.box('dragon_cara', 'dragon_aleta_' + n, [n === 'a' ? -10.4 : -4.8, 28.8, -0.4], [2, 2, 1], 'piel', { i: -0.1 }); }
m.bone('dragon_ala', 'dragon', [-7.8, 26.6, 1]);
m.box('dragon_ala', 'dragon_ala', [-13.6, 25.2, 0.6], [6, 6, 1], 'piel', { r: [0, 16, 0], o: [-7.8, 26.6, 1], i: -0.2 });
m.bone('dragon_cola', 'dragon', [-7.4, 24.6, 1]);
m.box('dragon_cola', 'dragon_cola_1', [-9.8, 21.6, 0.4], [2, 4, 2], 'piel', { r: [0, 0, -18], o: [-8.6, 25, 1.4] });
m.box('dragon_cola', 'dragon_cola_2', [-11.4, 20.2, 0.5], [3, 2, 2], 'piel', { i: -0.1 });
m.box('dragon_cola', 'dragon_cola_3', [-12.6, 21.2, 0.6], [2, 2, 1], 'piel', { i: 0.05 });
save();
