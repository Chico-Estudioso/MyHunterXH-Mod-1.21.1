// La rana de Papel doblado: lo que la hace saltar es el fuelle de atrás, tres dobleces que se aprietan y se sueltan. Los ojos son dos esquinas levantadas.
'use strict';
const { Model } = require('./taller'), { wave } = require('./taller'), { keys, both } = require('./gestos'), P = require('./papel'), F = require('./flauta');
const m = new Model('paper_frog', [96, 64]);
m.detail = 1; m.paint = P.PAINT;
const { fold, dot } = P.of(m);
m.bone('root', null, [0, 0, 0]); m.bone('body', 'root', [0, 4, 2], [14, 0, 0]);
// La cabeza y el lomo: una hoja en punta por delante, con sus dos lados caídos
fold('body', 'back', [-6, 5.4, -9], [12, 1, 12], { cut: [[0.5, 0], [1, 0.62], [1, 1], [0, 1], [0, 0.62]], creases: [[0.5, 0, 0.5, 1], [0.5, 0.3, 1, 0.9], [0.5, 0.3, 0, 0.9]], shade: 0.04 });
fold('body', 'right_cheek', [-0.2, 4.6, -9], [7, 1, 9], { r: [0, 0, -30], o: [5.6, 5.6, -4], cut: [[0, 0.1], [1, 0.72], [1, 1], [0.3, 1]], paint: 'back' });
fold('body', 'belly', [-5, 2.6, -6.4], [10, 1, 9], { cut: [[0.5, 0], [1, 0.5], [1, 1], [0, 1], [0, 0.5]], paint: 'back', shade: -0.06 });
fold('body', 'right_side', [4.6, 2.4, -3], [1, 4, 6], { r: [0, 0, 8], o: [5, 4, 0] });
m.bone('right_eye', 'body', [3, 6, -3.4], [0, 0, -12]);
fold('right_eye', 'right_eye', [1, 6, -4], [4, 3, 1], { cut: [[0, 0], [1, 0], [0.8, 1], [0.2, 1]], r: [-10, 0, 0], o: [3, 6, -3.4] });
dot('right_eye', 'right_pupil', [3, 7.5, -4.1], [1.6, 1.6, 0.6], 'writing', { r: [-10, 0, 0], o: [3, 6, -3.4], shade: -0.5 });
// Las manos, en punta hacia fuera
m.bone('right_hand', 'body', [4.4, 3.2, -3], [0, 0, 0]);
fold('right_hand', 'right_hand', [3.4, 2, -7.6], [8, 1, 6], { r: [-14, 14, -20], o: [4.4, 3.2, -3], cut: [[0, 0.5], [1, 0], [0.6, 1], [0, 1]], creases: [[0, 0.75, 1, 0]] });
// El fuelle: tres dobleces, uno detrás de otro
m.bone('pleat_1', 'body', [0, 5.4, 3], [0, 0, 0]);
fold('pleat_1', 'pleat_1', [-5, 5, 2.6], [10, 1, 7], { r: [26, 0, 0], o: [0, 5.4, 3], creases: [[0.5, 0, 0.5, 1]] });
m.bone('pleat_2', 'pleat_1', [0, 2.6, 8.8]);
fold('pleat_2', 'pleat_2', [-5, 2.2, 3], [10, 1, 6], { r: [-8, 0, 0], o: [0, 2.6, 8.8], paint: 'back' });
m.bone('pleat_3', 'pleat_2', [0, 1.7, 3.4]);
fold('pleat_3', 'pleat_3', [-5, 1.2, 3], [10, 1, 8], { r: [-4, 0, 0], o: [0, 1.7, 3.4], creases: [[0.5, 0, 0.5, 1]] });
m.bone('right_foot', 'pleat_3', [4, 1.6, 9.6]);
fold('right_foot', 'right_foot', [2.6, 1.2, 4], [7, 1, 8], { r: [-3, 22, 0], o: [4, 1.6, 9.6], cut: [[0, 0.3], [0.5, 0], [1, 1], [0, 1]], creases: [[0.1, 0.5, 1, 1]] });
m.mirror(); m.pack([/./]);
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
add('idle', 2.4, true, {
    body: { position: keys([0, 0, 0.4, 0], [0.6, 0, 0.8, 0, 'easeInOutSine'], [1.2, 0, 0.4, 0, 'easeInOutSine'], [1.8, 0, 0.8, 0, 'easeInOutSine'], [2.4, 0, 0.4, 0, 'easeInOutSine']), rotation: wave(2.4, [0.5, 0, 0], { turns: 2 }) },
    ...both({ right_eye: { rotation: keys([0, 0, 0, 0], [0.9, 0, 0, 0], [0.94, -60, 0, 0, 'easeOutQuad'], [1.02, 0, 0, 0, 'easeOutQuad'], [2.4, 0, 0, 0]) }, right_hand: { rotation: wave(2.4, [0, 3, 0], { turns: 2 }) } }), pleat_1: { rotation: wave(2.4, [0.4, 0, 0], { turns: 2 }) },
});
{ // Se aprieta, sale, va estirada y cae. El cuerpo de verdad va por el suelo: lo que sube lo pone esto
    const L = 0.6;
    add('go', L, true, {
        root: { position: keys([0, 0, 0, 0], [0.12, 0, 0, 0], [0.34, 0, 9, 0, 'easeOutQuad'], [0.54, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
        body: { position: keys([0, 0, -1, 0], [0.12, 0, -1.3, 1, 'easeOutQuad'], [0.2, 0, 0.6, 0, 'easeOutQuad'], [0.54, 0, 0, 0], [L, 0, -1, 0, 'easeOutQuad']), rotation: keys([0, 0, 0, 0], [0.12, 8, 0, 0, 'easeOutQuad'], [0.22, 16, 0, 0, 'easeOutQuad'], [0.44, -24, 0, 0, 'easeInOutSine'], [0.56, -4, 0, 0], [L, 0, 0, 0]) },
        pleat_1: { rotation: keys([0, 0, 0, 0], [0.12, 4, 0, 0, 'easeOutQuad'], [0.2, 8, 0, 0, 'easeOutQuad'], [0.5, -4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) }, pleat_2: { rotation: keys([0, 0, 0, 0], [0.12, 2, 0, 0], [0.22, -64, 0, 0, 'easeOutQuad'], [0.42, -50, 0, 0], [0.54, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        pleat_3: { rotation: keys([0, 0, 0, 0], [0.12, 0, 0, 0], [0.24, 74, 0, 0, 'easeOutQuad'], [0.42, 60, 0, 0], [0.54, 4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        ...both({ right_hand: { rotation: keys([0, 0, 0, 0], [0.14, 0, 0, 0], [0.26, 0, -34, 14, 'easeOutQuad'], [0.5, 0, 16, -4, 'easeInOutSine'], [L, 0, 0, 0]) }, right_eye: { rotation: keys([0, 0, 0, 0], [0.24, -44, 0, 0, 'easeOutQuad'], [0.5, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } }),
    });
}
add('born', 0.5, false, { root: { scale: keys([0, 0.9, 0.9, 0.9], [0.5, 1, 1, 1]), position: keys([0, 0, 0, 0], [0.2, 0, 0, 0], [0.34, 0, 4, 0, 'easeOutQuad'], [0.48, 0, 0, 0, 'easeInQuad'], [0.5, 0, 0, 0]) }, pleat_1: { rotation: keys([0, -20, 0, 0], [0.1, -20, 0, 0], [0.18, 0, 0, 0, 'easeOutBack'], [0.5, 0, 0, 0]) }, ...both({ right_hand: { rotation: keys([0, 0, 70, 0], [0.06, 0, 70, 0], [0.14, 0, 0, 0, 'easeOutBack'], [0.5, 0, 0, 0]) }, right_foot: { rotation: keys([0, 0, -60, 0], [0.12, 0, -60, 0], [0.2, 0, 0, 0, 'easeOutBack'], [0.5, 0, 0, 0]) }, right_eye: { rotation: keys([0, 86, 0, 0], [0.26, 86, 0, 0], [0.32, 0, 0, 0, 'easeOutBack'], [0.5, 0, 0, 0]) } }) });
add('gone', 0.35, false, { root: { scale: keys([0, 1, 1, 1], [0.26, 1.04, 1, 1.04], [0.35, 0.02, 0.02, 0.02, 'easeInQuad']) }, body: { rotation: keys([0, 0, 0, 0], [0.16, -12, 0, 0, 'easeOutQuad'], [0.35, -12, 0, 0]) }, ...both({ right_eye: { rotation: keys([0, 0, 0, 0], [0.08, 86, 0, 0, 'easeOutQuad'], [0.35, 86, 0, 0]) }, right_hand: { rotation: keys([0, 0, 0, 0], [0.06, 0, 0, 0], [0.16, 0, 70, 0, 'easeOutQuad'], [0.35, 0, 70, 0]) } }) });
m.save(process.argv[2]);
