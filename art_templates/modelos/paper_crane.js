// La grulla de Papel doblado. Una hoja, doblada: el lomo en punta, las alas de una pieza con su doblez, el cuello y la cola, que son la misma tira, y el pico, que es el último doblez.
'use strict';
const { Model } = require('./taller'), { wave } = require('./taller'), { keys, both } = require('./gestos'), P = require('./papel'), F = require('./flauta');
const m = new Model('paper_crane', [128, 64]);
m.detail = 1; m.paint = P.PAINT;
const { fold, dot } = P.of(m), TRI = [[0, 0], [1, 0], [0.5, 1]];
m.bone('root', null, [0, 0, 0]); m.bone('body', 'root', [0, 7, 0]);
// El cuerpo: dos paños que hacen quilla por abajo y otros dos que hacen el lomo
fold('body', 'right_keel', [0, 2.6, -6], [1, 7, 12], { r: [0, 0, -24], o: [0, 3, 0], cut: [[0, 0.3], [0, 0.7], [1, 1], [1, 0]], creases: [[0, 0.5, 1, 0.5]] });
fold('body', 'right_back', [0, 11.4, -5], [6, 1, 10], { r: [0, 0, -52], o: [0, 12, 0], cut: [[0, 0.5], [0.15, 0.2], [1, 0], [1, 1], [0.15, 0.8]], creases: [[0, 0.5, 1, 0.5]], paint: 'back', shade: 0.06 });
// Las alas, en dos tramos: el doblez de en medio es por donde baten
m.bone('right_wing', 'body', [2, 8.6, 0], [0, 0, 14]);
fold('right_wing', 'right_wing', [1.4, 8, -7], [9, 1, 13], { cut: [[0, 0.02], [1, 0.24], [1, 0.94], [0, 1]], creases: [[0, 0.5, 1, 0.58], [0, 0.18, 1, 0.34]] });
fold('right_wing', 'right_wing_fold', [1.4, 8.5, -6.6], [8, 1, 6], { cut: [[0, 0], [1, 0.3], [1, 0.6], [0, 1]], paint: 'back', i: -0.2 }); // el doblez que queda encima
m.bone('right_wing_tip', 'right_wing', [10.4, 8.5, 0], [0, 0, -8]);
fold('right_wing_tip', 'right_wing_tip', [10.2, 8, -4.2], [11, 1, 9], { cut: [[0, 0.04], [0.55, 0.42], [1, 0.9], [0, 0.98]], creases: [[0, 0.56, 1, 0.9]] });
// El cuello, el pico y la cola
m.bone('neck', 'body', [0, 7.4, -4], [-32, 0, 0]);
fold('neck', 'neck_a', [0.1, 6, -5.6], [1, 14, 5], { r: [0, 7, 0], o: [0.5, 8, -5.6], cut: [[0, 0], [1, 0.1], [1, 0.62], [0, 1]], creases: [[0, 0.5, 1, 0.36]] });
fold('neck', 'neck_b', [-1.1, 6, -5.6], [1, 14, 5], { r: [0, -7, 0], o: [-0.5, 8, -5.6], cut: [[0, 0], [1, 0.1], [1, 0.62], [0, 1]], paint: 'back' });
m.bone('head', 'neck', [0, 18.8, -4.4], [0, 0, 0]);
fold('head', 'beak', [-0.5, 16.8, -11.4], [1, 4, 8], { r: [8, 0, 0], o: [0, 18.8, -4.4], cut: [[0.5, 0], [0.8, 0.5], [1, 1], [0, 1]], creases: [[0.55, 0.1, 0.5, 1]], i: 0.15 });
m.bone('tail', 'body', [0, 7.4, 4], [46, 0, 0]);
fold('tail', 'tail_a', [0.1, 6, 1.2], [1, 15, 4], { r: [0, -7, 0], o: [0.5, 8, 5], cut: [[0, 0], [1, 0.8], [1, 1], [0, 1]], creases: [[0, 0.5, 1, 0.9]] });
fold('tail', 'tail_b', [-1.1, 6, 1.2], [1, 15, 4], { r: [0, 7, 0], o: [-0.5, 8, 5], cut: [[0, 0], [1, 0.8], [1, 1], [0, 1]], paint: 'back' });
m.mirror(); m.pack([/./]);

const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; }, { sample } = F.moves(m), TAU = 2 * Math.PI, R = F.r3;
// Aletea en seco: el ala baja de golpe, se para y sube. Es papel: no se curva, se dobla por su doblez
const flap = (L, k = 1) => { const f = u => { const v = ((u % 1) + 1) % 1; return v < 0.3 ? Math.cos(Math.PI * v / 0.3) : v < 0.42 ? -1 : -Math.cos(Math.PI * (v - 0.42) / 0.58); };
    return both({ right_wing: { rotation: sample(L, t => [0, 0, k * (6 + 34 * f(t / L))], 0.4) }, right_wing_tip: { rotation: sample(L, t => [0, 0, k * (-2 + 30 * f(t / L - 0.14))], 0.4) } }); };
add('go', 0.5, true, { body: { position: sample(0.5, t => [0, 1.1 * Math.cos(TAU * (t / 0.5 - 0.5)), 0], 0.05), rotation: wave(0.5, [3, 0, 0], { turns: 1, phase: 0.2 }) }, ...flap(0.5), neck: { rotation: wave(0.5, [5, 0, 0], { turns: 1, phase: 0.35, base: [10, 0, 0] }) }, head: { rotation: wave(0.5, [-5, 0, 0], { turns: 1, phase: 0.35 }) }, tail: { rotation: wave(0.5, [6, 0, 0], { turns: 1, phase: 0.5, base: [-14, 0, 0] }) } });
add('idle', 3, true, { // posada: recoge las alas, mira a los lados a tirones y se sacude
    body: { position: keys([0, 0, -2, 0]), rotation: wave(3, [1.2, 0, 1.2], { turns: 2 }) },
    ...both({ right_wing: { rotation: keys([0, 0, -18, 34], [2.2, 0, -18, 34], [2.3, 0, -8, 12, 'easeOutQuad'], [2.42, 0, -18, 40, 'easeInOutSine'], [2.54, 0, -10, 18, 'easeInOutSine'], [2.7, 0, -18, 34, 'easeInOutSine'], [3, 0, -18, 34]) }, right_wing_tip: { rotation: keys([0, 0, -20, 22], [2.24, 0, -20, 22], [2.36, 0, -6, -6, 'easeOutQuad'], [2.74, 0, -20, 22, 'easeInOutSine'], [3, 0, -20, 22]) } }),
    neck: { rotation: keys([0, 0, 0, 0], [0.5, 0, 0, 0], [0.56, -4, 26, 0, 'easeOutQuad'], [1.2, -4, 26, 0], [1.26, -2, -22, 0, 'easeOutQuad'], [1.9, -2, -22, 0], [1.96, 0, 0, 0, 'easeOutQuad'], [3, 0, 0, 0]) }, head: { rotation: keys([0, 0, 0, 0], [0.8, 0, 0, 0], [0.84, 14, 0, 0, 'easeOutQuad'], [0.92, 0, 0, 0, 'easeInOutSine'], [1.5, 0, 0, 0], [1.54, 14, 0, 0, 'easeOutQuad'], [1.62, 0, 0, 0, 'easeInOutSine'], [3, 0, 0, 0]) }, tail: { rotation: wave(3, [3, 0, 0], { turns: 2, phase: 0.4 }) },
});
// Salir del último doblez: llega plana y se abre de un tirón. Y al revés, al desdoblarse
add('born', 0.5, false, {
    root: { scale: keys([0, 0.9, 0.9, 0.9], [0.5, 1, 1, 1]) }, body: { rotation: keys([0, 0, 0, 0], [0.14, 10, 0, 0, 'easeOutQuad'], [0.3, -6, 0, 0, 'easeInOutSine'], [0.5, 0, 0, 0, 'easeInOutSine']) },
    ...both({ right_wing: { rotation: keys([0, 0, 0, 74], [0.1, 0, 0, 74], [0.2, 0, 0, -26, 'easeOutQuad'], [0.34, 0, 0, 36, 'easeInOutSine'], [0.5, 0, 0, 40]) }, right_wing_tip: { rotation: keys([0, 0, 0, 8], [0.14, 0, 0, 8], [0.26, 0, 0, -36, 'easeOutQuad'], [0.42, 0, 0, 28, 'easeInOutSine'], [0.5, 0, 0, 16]) } }),
    neck: { rotation: keys([0, -36, 0, 0], [0.06, -36, 0, 0], [0.16, 14, 0, 0, 'easeOutBack'], [0.5, 10, 0, 0]) }, head: { rotation: keys([0, 60, 0, 0], [0.2, 60, 0, 0], [0.27, 0, 0, 0, 'easeOutBack'], [0.5, 0, 0, 0]) }, tail: { rotation: keys([0, 40, 0, 0], [0.04, 40, 0, 0], [0.14, -18, 0, 0, 'easeOutBack'], [0.5, -14, 0, 0]) },
});
add('gone', 0.35, false, {
    root: { scale: keys([0, 1, 1, 1], [0.26, 1.02, 1.02, 1.02], [0.35, 0.02, 0.02, 0.02, 'easeInQuad']) },
    ...both({ right_wing: { rotation: keys([0, 0, 0, 0], [0.12, 0, 0, 74, 'easeOutQuad'], [0.35, 0, 0, 76]) }, right_wing_tip: { rotation: keys([0, 0, 0, 0], [0.14, 0, 0, 8, 'easeOutQuad'], [0.35, 0, 0, 8]) } }),
    neck: { rotation: keys([0, 0, 0, 0], [0.1, 0, 0, 0], [0.2, -36, 0, 0, 'easeOutQuad'], [0.35, -36, 0, 0]) }, head: { rotation: keys([0, 0, 0, 0], [0.1, 60, 0, 0, 'easeOutQuad'], [0.35, 60, 0, 0]) }, tail: { rotation: keys([0, 0, 0, 0], [0.14, 0, 0, 0], [0.24, 40, 0, 0, 'easeOutQuad'], [0.35, 40, 0, 0]) },
});
m.save(process.argv[2]);
