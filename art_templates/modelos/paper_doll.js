// El muñeco de Papel doblado: se planta donde lo dejan, con los brazos abiertos, y espera. Cabeza redonda sin cara, solo una marca; el cuello cruzado como un quimono y la falda en cuatro paños, que es en lo que se apoya.
'use strict';
const { Model } = require('./taller'), { wave } = require('./taller'), { keys, both } = require('./gestos'), P = require('./papel');
const m = new Model('paper_doll', [96, 80]);
m.detail = 1; m.paint = P.PAINT;
const { fold, dot } = P.of(m);
m.bone('root', null, [0, 0, 0]); m.bone('skirt', 'root', [0, 0.4, 0]);
// La falda: cuatro paños en campana
const SKIRT = [[0.22, 1], [0.78, 1], [1, 0], [0, 0]];
fold('skirt', 'skirt_front', [-6, 0, -4.4], [12, 9, 1], { r: [16, 0, 0], o: [0, 0.5, -4], cut: SKIRT, creases: [[0.5, 0, 0.5, 1], [0.26, 0, 0.36, 1], [0.74, 0, 0.64, 1]] });
fold('skirt', 'skirt_back', [-6, 0, 3.4], [12, 9, 1], { r: [-16, 0, 0], o: [0, 0.5, 4], cut: SKIRT, creases: [[0.5, 0, 0.5, 1]] });
fold('skirt', 'right_skirt', [4.6, 0, -4], [1, 9, 8], { r: [0, 0, 20], o: [5, 0.5, 0], cut: [[1, 0.3], [1, 0.7], [0, 1], [0, 0]], paint: 'back' });
m.bone('body', 'skirt', [0, 8, 0]);
// El pecho: dos paños cruzados y el cinto
fold('body', 'chest_back', [-4, 7, 0.7], [8, 8, 1], { cut: [[0.1, 0], [0.9, 0], [1, 1], [0, 1]] });
fold('body', 'chest_right', [-3.6, 7, -1.7], [8, 8, 1], { cut: [[0.1, 0], [0.9, 0], [1, 1], [0.66, 1], [0.1, 0.3]], creases: [[0.1, 0.16, 0.8, 1]] });
fold('body', 'chest_left', [-4.4, 7, -2.1], [8, 8, 1], { cut: [[0.1, 0], [0.9, 0], [0.9, 0.2], [0.34, 1], [0, 1]], creases: [[0.9, 0.06, 0.2, 1]], paint: 'back' });
m.flat('body', 'sash', [-3.6, 7.2, -2.5], [7.2, 1.5, 4.4], 'paper', { sheet: 'small', opt: { paint: 'writing', shade: -0.3 } });
dot('body', 'seal', [0, 11.2, -2.1], [2.4, 2.4, 0.9], 'seal', { shade: -0.1 });
// Los brazos: dos mangas en cruz, con la punta caída
m.bone('right_arm', 'body', [3.6, 13.4, -0.4], [0, 0, 6]);
fold('right_arm', 'right_sleeve', [3, 9.6, -1.5], [9, 5, 1], { cut: [[0, 0.5], [0, 1], [1, 1], [1, 0], [0.6, 0.1]], creases: [[0, 0.5, 1, 0.56]] });
fold('right_arm', 'right_sleeve_back', [3, 10.4, 0.1], [9, 4, 1], { cut: [[0, 0.5], [0, 1], [1, 1], [1, 0], [0.6, 0.1]], paint: 'back' });
fold('right_arm', 'right_hand', [11.4, 11, -0.8], [3, 3, 1], { cut: [[0, 0], [1, 0.5], [0, 1]] });
m.bone('head', 'body', [0, 15, -0.4]);
m.flat('head', 'neck', [-1, 14, -1], [2, 2, 1.4], 'paper', { sheet: 'small', opt: { paint: 'back', shade: 0.6 } });
const ROUND = [[0.3, 0], [0.7, 0], [1, 0.3], [1, 0.7], [0.7, 1], [0.3, 1], [0, 0.7], [0, 0.3]];
fold('head', 'face', [-3.5, 15.4, -1.5], [7, 7, 1], { cut: ROUND, creases: [[0.5, 0.72, 0.5, 1]] });
fold('head', 'nape', [-3.5, 15.4, 0], [7, 7, 1], { cut: ROUND, paint: 'back' });
m.bone('mark', 'head', [0, 18.9, -1.6]);
dot('mark', 'mark_a', [0, 18.9, -1.7], [1, 3.6, 0.5], 'light', { glow: true, shade: -0.4 }); dot('mark', 'mark_b', [0, 18.9, -1.75], [3.2, 1, 0.5], 'light', { glow: true, shade: -0.4 });
m.mirror(); m.pack([/./]);
const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
add('idle', 4, true, { // se mece como si hubiera corriente, y la marca de la cara late
    skirt: { rotation: wave(4, [1.4, 0, 2.6], { turns: 2 }) }, body: { rotation: wave(4, [1.6, 2, 2], { turns: 2, phase: 0.12 }) }, head: { rotation: keys([0, 0, 0, 0], [1.4, 0, 0, 0], [1.46, 0, 34, 6, 'easeOutQuad'], [2.2, 0, 34, 6], [2.26, 0, -30, -6, 'easeOutQuad'], [3, 0, -30, -6], [3.06, 0, 0, 0, 'easeOutQuad'], [4, 0, 0, 0]) },
    ...both({ right_arm: { rotation: wave(4, [0, 4, 6], { turns: 2, phase: 0.25 }) } }), mark: { scale: wave(4, [0.18, 0.18, 0], { turns: 4, base: [0.95, 0.95, 1] }) },
});
add('go', 0.5, 'hold', { // alguien ha pasado: salta con los brazos en alto y se cierra encima
    root: { position: keys([0, 0, 0, 0], [0.08, 0, -0.1, 0], [0.22, 0, 10, 0, 'easeOutQuad'], [0.5, 0, 8, 0, 'easeInOutSine']) }, skirt: { rotation: keys([0, 0, 0, 0], [0.08, 10, 0, 0, 'easeOutQuad'], [0.3, -30, 0, 0, 'easeInOutSine'], [0.5, -34, 0, 0]) },
    head: { rotation: keys([0, 0, 0, 0], [0.12, 14, 0, 0, 'easeOutQuad'], [0.5, 10, 0, 0]) }, ...both({ right_arm: { rotation: keys([0, 0, 0, 0], [0.16, 0, 0, 62, 'easeOutQuad'], [0.34, 0, 64, 20, 'easeInQuad'], [0.5, 0, 78, 10]) } }), mark: { scale: keys([0, 1, 1, 1], [0.1, 1.7, 1.7, 1, 'easeOutQuad'], [0.5, 1.4, 1.4, 1]) },
});
add('born', 0.5, false, { root: { scale: keys([0, 0.9, 0.9, 0.9], [0.5, 1, 1, 1]), rotation: keys([0, -70, 0, 0], [0.1, -70, 0, 0], [0.24, 8, 0, 0, 'easeOutQuad'], [0.36, -3, 0, 0, 'easeInOutSine'], [0.5, 0, 0, 0, 'easeInOutSine']) }, ...both({ right_arm: { rotation: keys([0, 0, 0, -84], [0.2, 0, 0, -84], [0.3, 0, 0, 10, 'easeOutBack'], [0.5, 0, 0, 0]) } }), head: { rotation: keys([0, 80, 0, 0], [0.26, 80, 0, 0], [0.34, 0, 0, 0, 'easeOutBack'], [0.5, 0, 0, 0]) }, mark: { scale: keys([0, 0.1, 0.1, 1], [0.36, 0.1, 0.1, 1], [0.42, 1.8, 1.8, 1, 'easeOutQuad'], [0.5, 1, 1, 1]) } });
add('gone', 0.35, false, { root: { scale: keys([0, 1, 1, 1], [0.26, 1.02, 1.02, 1.02], [0.35, 0.02, 0.02, 0.02, 'easeInQuad']) }, ...both({ right_arm: { rotation: keys([0, 0, 0, 0], [0.12, 0, 0, -84, 'easeOutQuad'], [0.35, 0, 0, -84]) } }), head: { rotation: keys([0, 0, 0, 0], [0.08, 0, 0, 0], [0.18, 80, 0, 0, 'easeOutQuad'], [0.35, 80, 0, 0]) }, mark: { scale: keys([0, 1, 1, 1], [0.1, 0.1, 0.1, 1], [0.35, 0.1, 0.1, 1]) } });
m.save(process.argv[2]);
