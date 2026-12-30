// Plantilla: cuerpo por tramos. Un cuello que se levanta en S, una cola que se arrastra y un tentáculo a cada lado. De aquí salen kukulkán (cuello y
// cola), la hidra (varios cuellos sobre cuatro patas) y el kraken (tentáculos en corro).
'use strict';
const { Model } = require('../taller');
const { chain } = require('../tramos');
const m = new Model('cuerpo_tramos', [128, 128]);
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 3, 0]);
m.box('body', 'coil', [-3.5, 0, -4], [7, 6, 8], 'fur', {});
// Hacia delante, luego arriba y por fin atrás: la S de quien va a saltar. Lo que gira la cabeza deja la cara al frente.
const TURN = [-58, 22, 34, 18, -14], neck = chain(m, { name: 'neck', parent: 'body', from: [0, 3.4, -2.6], toward: [0, 1, 0], count: 5, len: 5, thick: [6, 5, 5, 4, 4], turn: TURN.map(v => [v, 0, 0]) });
const [x, y, z] = neck.end;
m.bone('head', neck.last, [x, y, z], [-TURN.reduce((a, b) => a + b, 0), 0, 0]);
m.box('head', 'skull', [-3, y - 1.4, z - 4], [6, 4, 7], 'face', { i: 0.1 });
m.box('head', 'snout', [-2, y - 1.2, z - 8.6], [4, 3, 5], 'face', { i: 0.1 });
m.bone('jaw', 'head', [0, y - 1, z - 1]);
m.box('jaw', 'jaw', [-2, y - 2.4, z - 8.2], [4, 1, 8], 'muzzle', { i: 0.1 });
chain(m, { name: 'tail', parent: 'body', from: [0, 3, 3.6], toward: [0, 0, 1], count: 9, len: 6, thick: [6, 6, 5, 5, 4, 4, 3, 2, 1], floor: true, turn: [0, 14, 18, 8, -14, -24, -20, -4, 10].map(v => [0, v, 0]) });
chain(m, { name: 'right_tentacle', parent: 'body', from: [3, 4, 0], toward: [1, 0, 0], count: 6, len: 4, thick: [3, 3, 2, 2, 1, 1], turn: [[0, 20, 40], [0, 6, 14], [0, 6, -20], [0, 0, -26], [0, 0, -20], [0, 0, 16]] });
m.mirror();
m.pack([/^body$/, /^neck/, /^(head|jaw)$/, /^tail/, /^right_tentacle/, /^left_tentacle/]);
require('../por_tramos')(m, { limbs: ['right_tentacle'] });
m.save(process.argv[2]);
