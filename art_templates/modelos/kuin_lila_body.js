// Kuin Lila: ochenta años y la espalda rectísima. Moño lila con su glicina, kimono hasta los pies y kunais por todas partes. Ver docs/blockbench/GENTE.md.
'use strict';
const K = require('./sencillo')('kuin_lila_body', { detail: 2, tex: [128, 128], over: ['sleeves'], speed: 0.25, scale: 0.95, lean: 0, swing: 12, stride: 24, toe: 3.5, heel: 2.9,
    stance: { body: [0, 0, 0], head: [-3, 0, 0], right_arm: [4, 0, 11], left_arm: [34, -24, 2], right_leg: [-1, 0, 0], left_leg: [1, 0, 0] } }), { m, pair, cloth, save } = K, D = require('./detalles')(K);
// El pelo, escalonado: la frente al aire y más bajo por los lados
m.box('head', 'pelo_alto', [-4.5, 30.2, -4.7], [9, 2, 9], 'piel');
m.box('head', 'pelo_alto_2', [-3.5, 32, -3.4], [7, 1, 7], 'piel');
m.box('head', 'pelo_atras', [-4.5, 25.4, 0], [9, 5, 5], 'piel', { i: 0.1 });
m.box('head', 'pelo_nuca', [-3.5, 24, 1.4], [7, 2, 3], 'piel');
pair('head', 'right_onda', [1.8, 29.2, -5.1], [3, 2, 2], 'piel');
pair('head', 'right_sien', [3.4, 27.4, -4.9], [2, 3, 5], 'piel', { i: -0.1 });
pair('head', 'right_oreja', [3.9, 25.8, -2], [1, 2, 2], 'piel');
// El moño, de cajas cruzadas para que se vea redondo
const bun = { r: [-16, 0, 0], o: [0, 32, 2] };
m.box('head', 'mono_base', [-2.5, 32, -0.4], [5, 1, 5], 'piel', bun);
m.box('head', 'mono', [-3, 32.8, -1], [6, 4, 6], 'piel', bun);
m.box('head', 'mono_ancho', [-3.5, 33.6, -1.5], [7, 2, 7], 'piel', bun);
m.box('head', 'mono_alto', [-2, 36.6, 0], [4, 1, 4], 'piel', bun);
for (const [s, k] of [['right', 1], ['left', -1]]) cloth(s + '_mechon', 'head', [4.5 * k, 28, -4.3], 1, [3, 3], { i: -0.16, soft: 0.5, wind: 11, hit: false });
// La glicina del pelo: tres hojas y el racimo, que se balancea
m.box('head', 'hoja_1', [4.2, 31, -2.6], [1, 2, 3], 'piel', { i: -0.2, r: [30, 0, -8], o: [5, 32, 0.4] });
m.box('head', 'hoja_2', [4.2, 31, 0.4], [1, 2, 3], 'piel', { i: -0.2, r: [-30, 0, -8], o: [5, 32, 0.4] });
m.box('head', 'hoja_3', [4.1, 29.4, 1], [1, 2, 3], 'piel', { i: -0.2, r: [12, 0, 0], o: [5, 30, 1.4] });
cloth('glicina', 'head', [5, 32, 0.4], [3, 2, 1], [3, 2, 2], { turn: true, deep: 2, i: -0.05, soft: 0.7, wind: 7, hit: false });
// El kimono y sus kunais
D.kimono({ largo: [5, 6] });
D.kunais('k_faja', 'body', [0, 18.6, -3.7], 3, { paso: 2.5 });
for (const [s, k] of [['right', 1], ['left', -1]]) D.kunais(s + '_k_manga', s + '_arm', [8.9 * k, 20, 0], 3, { turn: true });
D.kunais('k_falda_a', 'right_frente_1', [3.2, 11.6, -3.5], 2, { r: [11, 0, 0], o: [2.6, 13.4, -2.75] });
D.kunais('k_falda_b', 'left_frente_1', [-4, 11.6, -3.8], 2, { r: [11, 0, 0], o: [-2.6, 13.4, -3] });
D.kunai('k_mano', 'right_arm', [5.6, 12.8, -1.4]);
D.sandalia();
save();
