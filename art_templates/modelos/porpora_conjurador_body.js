// Conjurador de Pórpora: a la espalda, un aro de losas conjuradas que se mece; en la frente, un tercer ojo.
'use strict';
const { wave } = require('./taller');
const { m, T, pair, save, cloth } = require('./guardian')('porpora_conjurador_body', { speed: 0.3, lean: 4,
    stance: { body: [2, 0, 0], head: [-3, 0, 0], right_arm: [32, 26, 4], left_arm: [32, -26, -4], right_leg: [0, -6, 1], left_leg: [0, 6, -1] },
    moves: ({ W }) => { const turn = (L, n) => ({ aro: { rotation: wave(L, [0, 0, n]) } }), A = m.animations; for (const [k, n] of [['idle', 14], ['walk', 6]]) Object.assign(A[k].bones, turn(A[k].length, n)); Object.assign(A.cast.bones, { aro: { rotation: [[0, [0, 0, 0]], [0.42, [0, 0, -40], 'easeInOutSine'], [0.5, [0, 0, 20], 'easeInQuad'], [0.7, [0, 0, 32], 'easeOutQuad'], [1, [0, 0, 0], 'easeInOutSine']], scale: [[0, [1, 1, 1]], [0.42, [0.86, 0.86, 1], 'easeInOutSine'], [0.5, [1.22, 1.22, 1], 'easeInQuad'], [1, [1, 1, 1], 'easeInOutSine']] } }); return {}; } });
m.box('head', 'diadema', [-5, 29, -5], [10, 2, 10], 'piel', { i: 0.1 });
m.box('head', 'tercer_ojo', [-1.5, 28.8, -6], [3, 4, 1], 'piel');
m.box('body', 'soporte', [-1, 19, 1.8], [2, 5, 3], 'piel');
m.bone('aro', 'body', [0, 23, 5]);
m.box('aro', 'aro_centro', [-1.5, 21.5, 4.4], [3, 3, 1], 'piel');
for (let i = 0; i < 8; i++) {
    const r = [0, 0, i * 45], o = [0, 23, 5];
    m.box('aro', 'losa_' + i, [-4, 31, 4.5], [8, 2, 1], 'piel', { r, o, opt: { share: 1 } });
    if (i % 2 === 0) m.box('aro', 'radio_' + i, [-0.5, 24, 4.6], [1, 8, 1], 'piel', { r, o, i: -0.1, opt: { share: 1 } });
    m.box('aro', 'llave_' + i, [-1, 32.6, 4.3], [2, 3, 1], 'piel', { r, o, i: 0.1, opt: { share: 1 } });
}
pair('right_arm', 'right_manga', [3.4, 15.6, -3], [5, 5, 6], 'piel');
cloth('estola', 'body', [0, 12.8, -2.9], 5, [5, 4]);
cloth('cola', 'body', [0, 13, 2.5], 8, [5, 5]);
save();
