// Cómo se mueve Meruem: casi nada. Está quieto, con la barbilla alta, y de golpe ya te ha dado. Avisa con la cola y con una sola mano; la otra, tranquila. Todo sale de la cadera sin que
// los pies resbalen. Cada ataque tiene dos gestos: wind_<ataque>, que acaba aguantando la postura, y hit_<ataque>. Cómo se escribe una postura, en jefe.js.
'use strict';
const T = require('./meruem_body_cola');
const { wave } = require('./taller');
const { more, grip, hang, of } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack';

module.exports = m => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; todo lo que se ve es suyo
    const REST = { right_arm: [3, 0, 5], left_arm: [3, 0, -5], right_forearm: [12, 0, 0], left_forearm: [12, 0, 0], root: [0, -0.6, 0] };
    const dress = (out, times, info) => { for (const n of ['right', 'left']) hang(out, times, info, { bones: [n + '_feeler', n + '_feeler_tip'], min: -6, max: 70 }); };
    const J = of(m, { rest: REST, split: { chest: 0.55 }, dress, toe: 11.5, heel: 4, tail: { names: T.names, rest: T.rest, lag: 0.018, on: ['body'] } });
    const go = (...a) => J.go(m, ...a), R = how => grip('right', how), L = how => grip('left', how);
    // La cola que no para: cada tramo sigue al de delante. up y side, cuánto; de qué postura sale, base
    const sway = (length, { base = T.rest, up = 4, side = 8, turns = 1, lag = 0.06, grow = 0.08 } = {}) => t => base.map(([a, b], i) => { const u = 2 * Math.PI * (turns * t / length - i * lag), g = 1 + i * grow; return [a + Math.sin(u) * up * g, b + Math.sin(u + 1.1) * side * g]; });

    const { KNEEL, HEAVE } = require('./gestos_jefe')(J, m, { wear: {
        kneel: { tail: T.floor }, death: { tail: T.floor }, stagger: { tail: T.floor }, hit_leap: { tail: T.back }, sit: { tail: T.floor }, phase2: { tail: T.high }, cast: { tail: T.high }, attack: { tail: T.high },
    } });

    // ── En reposo: la espalda recta, la barbilla alta y una mano que se abre y se cierra. La cola va a su aire ──
    const I = 4, one = v => [[0, v]];
    J.act(m, 'idle', I, true, {
        root: wave(I, [0.3, 0.35, 0], { base: [0, -0.9, 0] }), right: one([0, 0, 1.2]), left: one([0, 0, -1.4]),
        body: { rotation: wave(I, [1.1, 0.8, 0.4], { base: [2, 3, 0], phase: 0.1 }) }, head: J.rot([0, 3, -3, 0], [1.3, 2, -12, 2, IO], [1.9, 3, -12, 2], [2.5, 1, 9, -3, IO], [3.2, 2, 9, -3], [I, 3, -3, 0, IO]),
        right_arm: { rotation: wave(I, [1.4, 0, 1.4], { base: [3, 0, 6], phase: 0.15 }) }, left_arm: { rotation: wave(I, [1.4, 0, -1.4], { base: [1, 0, -6], phase: 0.22 }) },
        right_forearm: { rotation: wave(I, [3, 0, 0], { base: [16, 0, 0], phase: 0.25 }) }, left_forearm: { rotation: wave(I, [2, 0, 0], { base: [12, 0, 0], phase: 0.3 }) },
        ...Object.fromEntries([['index', 0], ['fingers', 0.12], ['thumb', 0.2]].map(([d, late]) => ['right_' + d, J.rot([0, 0, 0, -6], [1.7 + late, 0, 0, -6], [2.1 + late, 0, 0, d === 'thumb' ? -30 : -62, IO], [2.7 + late, 0, 0, d === 'thumb' ? -28 : -58], [3.3 + late, 0, 0, -6, IO], [I, 0, 0, -6])])),
        left_index: { rotation: one([0, 0, 10]) }, left_fingers: { rotation: one([0, 0, 16]) }, tail: sway(I),
    });

    // ── Andar: despacio y sin mover casi los brazos, como quien no tiene prisa ──
    const W = 1.1;
    J.act(m, 'walk', W, true, {
        root: wave(W, [0, 0.8, 0], { base: [0, -2.2, 0], turns: 2, phase: 0.15 }), right: J.step(W, 8.5, 0, { lift: 4 }), left: J.step(W, 8.5, 0.5, { lift: 4 }),
        body: { rotation: wave(W, [0, 5, 1], { base: [-2, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0.6, -4, -0.8], { base: [4, 0, 0], phase: -0.22 }) },
        right_arm: { rotation: wave(W, [13, 0, 0], { base: [0, 0, 6], phase: 0.25 }) }, left_arm: { rotation: wave(W, [-13, 0, 0], { base: [0, 0, -6], phase: 0.25 }) },
        right_forearm: { rotation: wave(W, [6, 0, 0], { base: [16, 0, 0], phase: 0.3 }) }, left_forearm: { rotation: wave(W, [-6, 0, 0], { base: [16, 0, 0], phase: 0.3 }) },
        right_fingers: { rotation: one([0, 0, -14]) }, left_fingers: { rotation: one([0, 0, 14]) }, tail: sway(W, { up: 3, side: 10, lag: 0.05 }),
    });

    // ── Los ataques ──
    // Zarpazo: lleva la garra atrás, abierta, y cruza todo lo que tiene delante
    const CLAW = { root: [0, -3, 3], right: [0, 0, 6], left: [0, 0, -4], body: [4, -36, 0], head: [-2, 32, 0], right_arm: [66, -74, 8], right_forearm: [62, 0, 0], left_arm: [-8, 0, -10], left_forearm: [34, 0, 0], ...R('claw'), tail: T.spread([[-20, 0], [-30, -20], [0, -44], [40, -50], [70, -40], [96, -30]]) };
    const RAKE = { root: [0, -6, -6], right: [-14, 1.4, 3], left: [0, 0, -13], body: [-14, 44, -4], head: [10, -36, 0], right_arm: [86, 40, 0], right_forearm: [8, 0, 0], left_arm: [-20, 0, -16], left_forearm: [40, 0, 0], ...R('claw'), tail: T.spread([[-20, 0], [-24, 24], [4, 50], [20, 60], [30, 60], [30, 50]]) };
    J.attack(m, 'meruem_strike', 13, [[0.7, CLAW, OUT], [1, more(CLAW, { body: [5, -40, 0], right_arm: [68, -80, 10] })]], 0.6, [[0.07, RAKE, IN], [0.16, more(RAKE, { body: [-15, 50, -4], right_arm: [74, 72, -4], right_forearm: [22, 0, 0] }), OUT], [0.28, more(RAKE, { body: [-14, 48, -4], right_arm: [70, 70, -4], right_forearm: [26, 0, 0] })], [0.6, {}, IO]]);

    // Barrido: se agacha con la cola enroscada, salta girando sobre sí mismo y la cola barre todo alrededor
    const WOUND = { root: [0, -11, 0], right: [0, 0, 4], left: [0, 0, -5], spin: [0, -28, 0], body: [-22, -40, 0], head: [16, 44, 0], right_arm: [-14, 0, 26], left_arm: [42, 0, -10], right_forearm: [40, 0, 0], left_forearm: [70, 0, 0], ...R('claw'), ...L('claw'), tail: T.coil };
    const AIR = { root: [0, 3, 0], right: [-26, 7, 2], left: [-20, 14, 6], body: [-12, 14, 0], head: [10, 10, 0], right_arm: [6, 0, 66], left_arm: [6, 0, -66], right_forearm: [20, 0, 0], left_forearm: [20, 0, 0], tail: T.flat };
    const LAND = { root: [0, -10, 0], right: [0, 0, 6], left: [0, 0, -7], spin: [0, 360, 0], body: [-24, -10, 0], head: [20, 10, 0], right_arm: [-10, 0, 40], left_arm: [30, 0, -34], right_forearm: [30, 0, 0], left_forearm: [40, 0, 0], tail: T.spread([[-30, 0], [-20, 40], [0, 78], [2, 96], [6, 110], [10, 120]]) };
    J.attack(m, 'tail_sweep', 21, [[0.5, more(WOUND, { root: [0, -7, 0], spin: [0, -14, 0], body: [-14, -26, 0], head: [10, 30, 0] }), IO], [1, WOUND, IO]], 1.1, [[0.08, more(AIR, { spin: [0, 40, 0], root: [0, 1, 0] }), 'linear'], [0.2, more(AIR, { spin: [0, 200, 0] }), 'linear'], [0.32, more(LAND, { spin: [0, 344, 0], tail: T.flat }), 'linear'], [0.42, LAND, OUT], [0.62, more(LAND, { root: [0, -9, 0] })], [1.1, { spin: [0, 360, 0] }, IO]]);

    // Embate: se tira al suelo como quien va a salir corriendo, y sale en un salto rasante con la garra por delante. El golpe es el salto, que se repite
    const LOW = { root: [0, -15, 3], right: [-34, 3, 14], left: [0, 0, -7], body: [-48, 12, 0], head: [42, -10, 0], right_arm: [-44, 0, 20], right_forearm: [54, 0, 0], left_arm: [58, 0, -10], left_forearm: [8, 0, 0], ...R('claw'), tail: T.back };
    J.attack(m, 'royal_dash', 13, [[0.7, LOW, OUT], [1, more(LOW, { root: [0, -16, 5], body: [-52, 14, 0] })]], 0.4, [], true, { hit: () => {
        const D = 0.4;
        J.act(m, 'hit_royal_dash', D, true, {
            root: wave(D, [0, 0.8, 0], { base: [0, -11, -4], turns: 2 }), right: wave(D, [0, 0.8, 0.6], { base: [-46, 11, 20], turns: 2, phase: 0.2 }), left: wave(D, [0, 0.8, 0.6], { base: [-18, 8, -4], turns: 2, phase: 0.4 }),
            body: { rotation: wave(D, [1.2, 1, 1.4], { base: [-60, 18, 0], turns: 1 }) }, head: { rotation: one([52, -14, 0]) }, right_arm: { rotation: wave(D, [2, 0, 2], { base: [142, -8, 4], turns: 2 }) }, right_forearm: { rotation: one([10, 0, 0]) },
            left_arm: { rotation: wave(D, [3, 0, 2], { base: [-38, 0, -16], turns: 2, phase: 0.2 }) }, left_forearm: { rotation: one([24, 0, 0]) }, ...Object.fromEntries(Object.entries({ ...R('claw'), ...L('claw') }).map(([b, v]) => [b, { rotation: one(v) }])), tail: sway(D, { base: T.back, up: 4, side: 5, lag: 0.12, grow: 0.12 }),
        });
        J.blend(m, 'royal_dash');
    } });

    // Rayo: recoge el aura en la palma, a la altura del pecho, y la suelta con el brazo estirado. El otro brazo ni se mueve
    const HOLD = { root: [0, -2, 2], right: [0, 0, 4], left: [0, 0, -3], body: [4, -24, 0], head: [2, 22, 0], right_arm: [34, -10, 20], right_forearm: [98, 0, 0], left_arm: [-6, 0, -8], left_forearm: [20, 0, 0], ...R('claw'), tail: T.high };
    const AIM = { root: [0, -3, -1], right: [0, 0, 5], left: [0, 0, -6], body: [-2, 14, 0], head: [2, -12, 0], right_arm: [88, 6, 0], right_forearm: [6, 0, 0], left_arm: [-8, 0, -10], left_forearm: [26, 0, 0], ...grip('right', 'open', 'front'), tail: T.high };
    const KICK = more(AIM, { root: [0, -5, 3], body: [8, 4, 0], head: [-4, -4, 0], right_arm: [98, 4, 0], right_forearm: [20, 0, 0] });
    J.attack(m, 'aura_beam', 28, [[0.4, HOLD, IO], [0.62, more(HOLD, { body: [5, -28, 0], right_forearm: [104, 0, 0] })], [0.84, AIM, OUT], [1, more(AIM, { right_arm: [89, 6, 0] })]], 1.3,
        [[0.06, KICK, OUT], ...[0.14, 0.22, 0.3, 0.38, 0.46, 0.54].map((t, i) => [t, more(KICK, { right_arm: [97 + (i % 2 ? 1.6 : -1.6), 4, i % 2 ? 1 : -1], body: [7 + (i % 2 ? 1 : -1), 4, 0] })]), [0.8, more(HOLD, { right_arm: [50, 0, 10], right_forearm: [40, 0, 0], body: [0, 0, 0], head: [2, 0, 0], tail: T.rest }), IO], [1.3, {}, IO]]);

    // Absorber: abre los brazos con las palmas arriba y la cola en alto; cierra los puños y se lo lleva todo al pecho
    const OPEN = { root: [0, -0.6, 1], right: [0, 0, 3], left: [0, 0, -3], body: [12, 0, 0], head: [18, 0, 0], right_arm: [16, 0, 74], left_arm: [16, 0, -74], right_forearm: [26, 0, 0], left_forearm: [26, 0, 0], ...grip('right', 'claw', 'up'), ...grip('left', 'claw', 'up'), tail: T.high };
    const TAKE = { root: [0, -6, 0], right: [0, 0, 3], left: [0, 0, -3], body: [-20, 0, 0], head: [10, 0, 0], right_arm: [48, 38, 14], left_arm: [48, -38, -14], right_forearm: [104, 0, 0], left_forearm: [104, 0, 0], ...R('fist'), ...L('fist'), tail: T.stab };
    J.attack(m, 'drain', 30, [[0.5, more(OPEN, { body: [6, 0, 0], head: [8, 0, 0], right_arm: [12, 0, 44], left_arm: [12, 0, -44] }), IO], ...[0.72, 0.8, 0.88, 0.94, 1].map((u, i) => [u, more(OPEN, { head: [18 + i, i % 2 ? 2 : -2, 0], right_arm: [16, 0, 74 + (i % 2) * 3], left_arm: [16, 0, -74 - (i % 2) * 3] }), i ? 'linear' : IO])], 1.1,
        [[0.1, TAKE, IN], [0.18, more(TAKE, { root: [0, -7, 0], body: [-23, 0, 0] }), OUT], [0.36, more(TAKE, { root: [0, -5, 0], body: [-14, 0, 0], head: [12, 0, 0] }), IO], [0.5, more(TAKE, { root: [0, -6, 0] }), IO], [0.72, { root: [0, -1, 0], body: [8, 0, 0], head: [12, 0, 0], right_arm: [6, 0, 24], left_arm: [6, 0, -24], right_forearm: [40, 0, 0], left_forearm: [40, 0, 0], tail: T.high }, IO], [1.1, {}, IO]]);

    // Gungi: coge una pieza con dos dedos, la mira, la levanta y la planta en el tablero con la rodilla en el suelo. A los 19 tics la empuja una casilla: es la segunda tanda
    const LOOK = { root: [0, -1, 1], right: [0, 0, 2], left: [0, 0, -2], body: [-4, -10, 0], head: [-14, 14, 4], right_arm: [36, 26, 16], right_forearm: [104, 0, 0], left_arm: [-6, 0, -8], left_forearm: [20, 0, 0], ...R('pinch') };
    const UP = { root: [0, -1, 3], right: [0, 0, 5], left: [0, 0, -4], body: [12, -26, 0], head: [2, 22, 0], right_arm: [150, 0, 14], right_forearm: [48, 0, 0], left_arm: [16, 0, -14], left_forearm: [36, 0, 0], ...R('pinch'), tail: T.high };
    const PUT = more(KNEEL, { root: [0, -16.6, -3], right: [-64, 0, 13], left: [0, 0, -12], body: [-46, 20, 0], head: [28, -16, 0], right_arm: [74, 0, 2], right_forearm: [4, 0, 0], left_arm: [38, 0, -12], left_forearm: [62, 0, 0], ...R('pinch'), tail: T.high });
    const PUSH = more(PUT, { root: [0, -16.6, -4.5], body: [-52, 26, 0], head: [34, -20, 0], right_arm: [88, 0, 2], ...R('point') });
    J.attack(m, 'gungi', 32, [[0.34, LOOK, IO], [0.5, LOOK], [0.86, UP, IO], [1, more(UP, { body: [14, -28, 0], right_arm: [156, 0, 14], right_forearm: [54, 0, 0] })]], 1.6,
        [[0.1, PUT, IN], [0.2, more(PUT, { root: [0, -17.2, -3] }), OUT], [0.82, PUT], [0.95, PUSH, IN], [1.12, PUSH], [1.6, {}, IO]]);

    // Supernova: se encoge, se levanta del suelo con la cola enroscada alrededor, y se abre entero en el aire
    const BALL = { root: [0, 9, 0], right: [-30, 21, 1], left: [-34, 18, -2], body: [-44, 0, 0], head: [-22, 0, 0], right_arm: [52, 38, 4], left_arm: [56, -38, -4], right_forearm: [112, 0, 0], left_forearm: [112, 0, 0], ...R('fist'), ...L('fist'), tail: T.coil };
    const STAR = { root: [0, 12, 0], right: [-36, 12, 3], left: [-36, 14, 0], open: [22, 0, 0], body: [20, 0, 0], head: [22, 0, 0], jaw: [-24, 0, 0], right_arm: [-6, 0, 104], left_arm: [-6, 0, -104], right_forearm: [8, 0, 0], left_forearm: [8, 0, 0], tail: T.high };
    const shake = (P, list, k) => list.map((t, i) => [t, more(P, { body: P.body.map((v, j) => j ? v + (i % 2 ? k : -k) : v), head: P.head.map((v, j) => j === 1 ? (i % 2 ? -k : k) * 1.5 : v) }), 'linear']);
    J.attack(m, 'supernova', 42, [[0.24, { root: [0, -13, 0], right: [0, 0, 3], left: [0, 0, -3], body: [-40, 0, 0], head: [-16, 0, 0], right_arm: [50, 36, 4], left_arm: [54, -36, -4], right_forearm: [108, 0, 0], left_forearm: [108, 0, 0], ...R('fist'), ...L('fist'), tail: T.coil }, IO], [0.62, BALL, IO], ...shake(BALL, [0.7, 0.75, 0.8, 0.84, 0.88, 0.92, 0.96], 1.6), [1, BALL, 'linear']], 2,
        [[0.09, STAR, BACK], ...shake(STAR, [0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8], 1.2), [0.95, STAR], [1.3, { root: [0, -9, 0], right: [0, 0, 5], left: [0, 0, -6], body: [-24, 0, 0], head: [14, 0, 0], right_arm: [4, 0, 34], left_arm: [4, 0, -34], right_forearm: [30, 0, 0], left_forearm: [30, 0, 0], tail: T.flat }, IN], [1.44, { root: [0, -10, 0], right: [0, 0, 5], left: [0, 0, -6], body: [-26, 0, 0], head: [18, 0, 0], right_arm: [6, 0, 26], left_arm: [6, 0, -26], right_forearm: [34, 0, 0], left_forearm: [34, 0, 0], tail: T.rest }, OUT], [2, {}, IO]]);

    // ── Lo que es solo suyo de los gestos comunes ──
    // A mitad de combate: baja la cabeza y se tapa la cara con la mano; la aparta de un manotazo y levanta la barbilla, con la cola en alto
    const HIDE = { root: [0, -3, 1], right: [0, 0, 3], left: [0, 0, -3], body: [-16, 6, 0], head: [-24, 0, 0], right_arm: [74, 44, 14], right_forearm: [112, 0, 0], left_arm: [-10, 0, -12], left_forearm: [30, 0, 0], ...R('claw'), tail: T.coil };
    const SHOW = { root: [0, -2, -1], right: [0, 0, 4], left: [0, 0, -5], body: [8, -14, 0], head: [14, 10, 0], right_arm: [30, -40, 82], right_forearm: [12, 0, 0], left_arm: [-10, 0, -26], left_forearm: [24, 0, 0], ...L('claw'), tail: T.high };
    go('phase2', 1.6, false, [0, {}], [0.38, HIDE, IO], [0.52, more(HIDE, { root: [0, -3.6, 1], body: [-19, 8, 0], head: [-27, 0, 0] })], [0.62, SHOW, BACK], ...[0.72, 0.82, 0.92, 1.02, 1.12].map((t, i) => [t, more(SHOW, { head: [14, 10 + (i % 2 ? 1 : -1), 0], body: [8 + (i % 2 ? 0.8 : -0.8), -14, 0] })]), [1.6, {}, IO]);
    // El golpe corto: un aguijonazo por encima del hombro, sin mover los brazos
    go('attack', 0.6, false, [0, {}], [0.08, { root: [0, -1.6, 2], body: [8, -10, 0], head: [-6, 8, 0], tail: T.high }, OUT], [0.16, { root: [0, -3.4, -3], right: [0, 0, 1], left: [0, 0, -5], body: [-20, 10, 0], head: [18, -8, 0], tail: T.stab }, IN], [0.28, { root: [0, -3.4, -3], right: [0, 0, 1], left: [0, 0, -5], body: [-18, 9, 0], head: [16, -7, 0], tail: T.stab }], [0.6, {}, IO]);
    // Lanzar: señala con un dedo, con el brazo recto
    const POINT = { root: [0, -1.6, -1], left: [0, 0, -3], body: [0, 22, 0], head: [2, -20, 0], right_arm: [90, 4, 0], right_forearm: [4, 0, 0], ...R('point'), tail: T.high };
    go('cast', 1, false, [0, {}], [0.28, { root: [0, -1, 1], body: [4, -16, 0], head: [0, 14, 0], right_arm: [40, 20, 12], right_forearm: [104, 0, 0], ...R('fist'), tail: T.high }, IO], [0.42, POINT, OUT], [0.5, more(POINT, { right_arm: [94, 4, 0] }), OUT], [0.68, POINT], [1, {}, IO]);
    // Saludar: no se inclina ante nadie. Levanta la barbilla y te llama con un dedo
    const CALL = { body: [4, -8, 0], head: [10, 8, 4], right_arm: [34, 0, 18], right_forearm: [78, 0, 0], ...grip('right', 'open', 'up'), right_fingers: [0, 0, -80] };
    go('greet', 1.5, false, [0, {}], [0.35, CALL, OUT], [0.52, more(CALL, { right_index: [0, 0, -70] }), IO], [0.7, CALL, IO], [0.88, more(CALL, { right_index: [0, 0, -70] }), IO], [1.05, CALL, IO], [1.5, {}, IO]);
    // Sentado: como en la serie, con una rodilla arriba, el codo encima y la mano en la barbilla
    const SIT = { root: [0, -27, 4], right: [0, 0, -14], left: [0, 0, -21], body: [-10, -8, 0], head: [2, 8, 4], right_arm: [70, 14, 6], right_forearm: [96, 0, 0], ...R('fist'), left_arm: [-34, 0, -14], left_forearm: [4, 0, 0], left_hand: [-20, 0, 0], tail: T.floor };
    go('sit', 6, true, [0, SIT], [1.5, more(SIT, { body: [-8, -8, 0], head: [1, 6, 3], left_arm: [-36, 0, -14] }), IO], [3, more(SIT, { head: [4, -8, 2] }), IO], [4.5, more(SIT, { body: [-8, -8, 0], head: [3, -6, 2], left_arm: [-36, 0, -14] }), IO], [6, SIT, IO]);

    // Los nombres comunes, por si el código los pide sin mirar qué ataque es
    for (const [pose, own] of [['jab', 'meruem_strike'], ['throw', 'aura_beam'], ['slam', 'gungi'], ['crouch', 'royal_dash'], ['gather', 'drain'], ['aim', 'aura_beam']]) J.copy(m, 'wind_' + pose, 'wind_' + own);
    for (const [pose, own] of [['throw', 'aura_beam'], ['slam', 'gungi'], ['release', 'drain'], ['aim', 'aura_beam']]) J.copy(m, 'hit_' + pose, 'hit_' + own);
};
