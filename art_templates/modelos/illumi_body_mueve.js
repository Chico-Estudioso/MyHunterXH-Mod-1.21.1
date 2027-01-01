// Cómo se mueve Illumi: como un muñeco. Recto, callado y sin un gesto de más: el cuerpo casi no se entera y lo hacen todo las manos. Lo único que va a su aire es el pelo.
// Cómo se escribe una postura, en jefe.js; las agujas, en abanico.js; el pelo, mane, también en jefe.js.
'use strict';
const { wave } = require('./taller');
const { more, grip, of, mane } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack', NONE = [0, 0, 0];

module.exports = (m, { needles }) => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const flip = ([x, y, z]) => [x, -y, -z], side = (n, v) => n === 'right' ? v : flip(v), other = n => n === 'right' ? 'left' : 'right';
    const arm = (n, a, f = 0, how = 'limp', palm) => ({ [n + '_arm']: side(n, a), [n + '_forearm']: [f, 0, 0], [n + '_hand']: NONE, ...grip(n, how, palm) }), both = (a, f, how, palm) => ({ ...arm('right', a, f, how, palm), ...arm('left', a, f, how, palm) });
    const pins = (n, open, many = 4, size = 1) => ({ [n + '_needles']: [open, size, many] }), none = n => pins(n, 0, 1, 0), BARE = { ...none('right'), ...none('left') }, FULL = (open, size = 1) => ({ ...pins('right', open, 4, size), ...pins('left', open, 4, size) });
    const DOLL = n => arm(n, [2, 0, 9], 10), COLUMNS = ['mane', 'right_mane', 'left_mane'].map(n => [n, n + '_mid', n + '_tip']);
    const REST = { root: [0, -0.6, 0], right: [0, 0, 0.6], left: [0, 0, -0.6], body: [2, 0, 0], head: [-1, 0, 4], ...DOLL('right'), ...DOLL('left') };
    const dress = (out, times, info) => { needles.forEach(f => f.move(out, times)); mane(out, times, info, { columns: COLUMNS }); };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: { ...needles[0].own, ...needles[1].own, hair: NONE }, dress, toe: 10, heel: 5 }), go = (...a) => J.go(m, ...a), once = v => [[0, v]];
    const still = p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, { rotation: once(v) }])), fingers = (n, how) => still(grip(n, how));
    const free = id => [id, { ...none('right'), right_hand: NONE, left_hand: NONE, ...grip('right', 'open'), ...grip('left', 'open') }];
    require('./gestos_jefe')(J, m, { wear: Object.fromEntries(['kneel', 'stagger', 'death', 'hit_leap'].map(free)) });
    const WIDE = { right: [0, 0, 5], left: [0, 0, -6] };

    // ── En reposo: los brazos colgando y la cabeza ladeada. De pronto la ladea al otro lado, y entre los dedos asoman las agujas ──
    const I = 6;
    J.act(m, 'idle', I, true, {
        root: wave(I, [0.2, 0.3, 0], { base: REST.root }), right: once(REST.right), left: once(REST.left), body: { rotation: wave(I, [0.9, 0.6, 0.4], { base: REST.body, turns: 2, phase: 0.1 }) }, hair: wave(I, [2.4, 1.6, 0], { base: [1.5, 1, 0], turns: 2, phase: 0.35 }),
        head: J.rot([0, -1, 0, 4], [2.5, -1, 1, 5, IO], [2.8, 1, -15, -8, OUT], [4.6, 0, -14, -9, IO], [5, -1, 0, 4, IO], [I, -1, 0, 4]), right_arm: { rotation: wave(I, [1, 0, 0.9], { base: [2, 0, 9], phase: 0.15, turns: 2 }) }, left_arm: { rotation: wave(I, [1, 0, -0.9], { base: [2, 0, -9], phase: 0.2, turns: 2 }) },
        right_forearm: J.rot([0, 10, 0, 0], [2.9, 12, 0, 0, IO], [3.3, 30, 0, 0, IO], [4.5, 28, 0, 0, IO], [5.1, 10, 0, 0, IO], [I, 10, 0, 0]), left_forearm: { rotation: wave(I, [1.6, 0, 0], { base: [10, 0, 0], turns: 2, phase: 0.3 }) }, ...fingers('right', 'limp'), ...fingers('left', 'limp'),
        right_needles: J.pos([0, 0, 1, 2], [3.2, 0, 1, 2], [3.24, 0, 1, 4], [3.6, 13, 1, 4, BACK], [4.3, 12, 1, 4], [4.6, 0, 1, 4, IO], [4.64, 0, 1, 2], [I, 0, 1, 2]),
    });
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);
    // ── Andar: se desliza. Ni los hombros ni la cabeza se mueven; el pelo va detrás ──
    const W = 1.1, GLIDE = { lift: 2.6 }, FLOW = wave(W, [2, 1.6, 0], { base: [9, 2, 0], turns: 2, phase: 0.3 });
    const swing = (a, base, f) => ({ right_arm: { rotation: wave(W, [a, 0, 0], { base, phase: 0.25 }) }, left_arm: { rotation: wave(W, [-a, 0, 0], { base: flip(base), phase: 0.25 }) }, right_forearm: { rotation: wave(W, [a * 0.3, 0, 0], { base: [f, 0, 0], phase: 0.3 }) }, left_forearm: { rotation: wave(W, [-a * 0.3, 0, 0], { base: [f, 0, 0], phase: 0.3 }) } });
    J.act(m, 'walk', W, true, { root: wave(W, [0, 0.3, 0], { base: [0, -1.6, 0], turns: 2, phase: 0.15 }), right: J.step(W, 8.5, 0, GLIDE), left: J.step(W, 8.5, 0.5, GLIDE), body: { rotation: wave(W, [0, 2.4, 0], { base: [-2, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0, -2.4, 0], { base: [1, 0, 4], phase: -0.22 }) }, hair: FLOW, ...swing(8, [2, 0, 9], 12), ...fingers('right', 'limp'), ...fingers('left', 'limp') });
    // Escondido en Zetsu: agachado, con los brazos por detrás y las agujas fuera. Solo se ve con En o con Gyo
    J.act(m, 'walk_hidden', W, true, { root: wave(W, [0, 0.3, 0], { base: [0, -12, -1], turns: 2, phase: 0.15 }), right: J.step(W, 9.5, 0, GLIDE), left: J.step(W, 9.5, 0.5, GLIDE), body: { rotation: wave(W, [0, 2, 0], { base: [-38, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0, -2, 0], { base: [33, 0, 8], phase: -0.22 }) }, hair: FLOW, ...swing(4, [-46, 0, 22], 16), ...fingers('right', 'claw'), ...fingers('left', 'claw'), right_needles: once([8, 1, 4]), left_needles: once([8, 1, 4]) });

    // ── Los ataques ──
    // Golpe de mano: el brazo cruzado sobre el pecho, y un revés que barre de lado a lado. Los hombros llegan después que la mano
    const CROSS = { root: [-1, -5, 2], ...WIDE, body: [-2, 36, 0], head: [2, -32, 6], ...arm('right', [119, 15, 88], 62), ...pins('right', 9, 4, 1.1), ...arm('left', [-8, 0, 14], 16) };
    const CUT = { root: [1, -7, -5], right: [0, 0, -11], left: [-20, 1, 10], body: [-6, -30, 0], head: [5, 26, 2], ...arm('right', [60, -7, 48], 0), ...pins('right', 9, 4, 1.1), ...arm('left', [-20, 0, 24], 30) };
    J.attack(m, 'illumi_strike', 13, [[0.55, CROSS, IO], [1, more(CROSS, { root: [-1.4, -6, 3], body: [-3, 42, 0], head: [2, -38, 9] })]], 0.75,
        [[0.05, CUT, IN], [0.13, more(CUT, { body: [-5, -44, 0], head: [4, 40, 0], ...arm('right', [8, -20, 66], 10) }), OUT], [0.34, more(CUT, { body: [-5, -40, 0], head: [4, 36, -4], ...arm('right', [6, -18, 62], 14) }), IO], [0.75, {}, IO]]);

    // Abanico de agujas: las dos manos a los botones del pecho, las saca cruzadas delante de la cara y abre los brazos. Salen en el tic 0
    const PICK = { root: [0, -1.6, 0], body: [1, 0, 0], head: [-9, 0, 0], ...arm('right', [90, 37, 75], 85, 'pinch'), ...arm('left', [78, 37, 75], 92, 'pinch'), ...BARE };
    const FACE = { root: [0, -4, 1], ...WIDE, body: [3, 0, 0], head: [-4, 0, 3], ...arm('right', [111, 18, 64], 63), ...arm('left', [99, 18, 64], 66) };
    const FLING = { root: [0, -6, -4], right: [-16, 1, 8], left: [0, 0, -11], body: [-10, 0, 0], head: [8, 0, 3], ...both([73, -34, 17], 0, 'open') }, TAKE = more(REST, { head: [-8, 6, 2], ...arm('right', [41, 34, 56], 112, 'pinch') }); // vuelve a coger del chaleco
    J.attack(m, 'needle_fan', 18, [[0.32, PICK, IO], [0.4, more(PICK, FULL(0))], [0.72, more(FACE, FULL(15, 1.2)), BACK], [1, more(FACE, { ...FULL(13, 1.2), root: [0, -5, 2], body: [5, 0, 0], head: [-6, 0, 7] }), IO]], 1.15,
        [[0.04, more(FLING, { ...FULL(13, 1.2), ...both([88, -14, 24], 20, 'open') }), IN], [0.06, more(FLING, BARE), OUT], [0.17, more(FLING, { ...BARE, body: [-13, 0, 0], ...both([30, -33, 52], 16, 'open') }), OUT], [0.42, more(FLING, { ...BARE, root: [0, -5.4, -3.4], ...both([24, -30, 50], 20, 'open') }), IO], [0.76, more(TAKE, none('right')), IO], [0.8, more(TAKE, pins('right', 0, 2))], [1.15, {}, IO]]);

    // Agujas a la sombra: una a tus pies en los tics 1, 12 y 23, que es cuando el juego las clava: derecha, izquierda y derecha. El cuerpo ni se inmuta
    const aim = n => ({ root: [0, -2, 1], body: side(n, [2, -12, 0]), head: side(n, [-5, 11, 4]), ...arm(n, [128, -10, 26], 64, 'pinch'), ...pins(n, 0, 1, 1.25), ...arm(other(n), [22, 10, 18], 72, 'pinch') });
    const stab = n => ({ root: [0, -3, -2], body: side(n, [-9, 14, 0]), head: side(n, [-7, -12, 4]), ...arm(n, [56, 6, 2], 0, 'open'), ...none(n), ...arm(other(n), [22, 10, 18], 72, 'pinch') });
    const drop = (t, n, next) => [[t - 0.1, aim(n), OUT], [t - 0.02, more(stab(n), { ...pins(n, 0, 1, 1.25), ...arm(n, [84, 2, 8], 20, 'pinch') }), IN], [t, stab(n), OUT], [t + 0.17, more(stab(n), { body: side(n, [-10, 17, 0]), ...arm(n, [46, 8, 4], 6, 'open') }), OUT], ...(next ? [[t + 0.34, more(aim(next), { ...none(n), ...none(next), ...arm(next, [41, 34, 56], 112, 'pinch') }), IO], [t + 0.37, more(aim(next), { ...none(n), ...arm(next, [44, 30, 54], 110, 'pinch') })]] : [])];
    J.attack(m, 'shadow_needle', 10, [[0.45, more(TAKE, none('right')), IO], [0.52, more(TAKE, pins('right', 0, 1, 1.25))], [1, more(aim('right'), none('left')), OUT]], 1.95,
        [[0.03, more(stab('right'), { ...none('left'), ...pins('right', 0, 1, 1.25), ...arm('right', [84, 2, 8], 20, 'pinch') }), IN], [0.05, more(stab('right'), none('left')), OUT], [0.22, more(stab('right'), { ...none('left'), body: [-10, 17, 0], ...arm('right', [46, 8, 4], 6, 'open') }), OUT], [0.38, more(aim('left'), { ...BARE, ...arm('left', [41, 34, 56], 112, 'pinch') }), IO], [0.42, more(aim('left'), { ...none('right'), ...arm('left', [44, 30, 54], 110, 'pinch') })],
            ...drop(0.6, 'left', 'right').map(([t, p, e]) => [t, more({ ...none('right') }, p), e]), ...drop(1.15, 'right').map(([t, p, e]) => [t, more({ ...none('left') }, p), e]), [1.6, more(REST, none('right')), IO], [1.95, {}, IO]]);

    // Agujas enterradas: hinca la rodilla y las clava hasta la cabeza. Se queda quieto con la mano en el suelo, mirándote, y en el tic 40, que es cuando saltan, cierra el puño
    const KNEE = { root: [0, -17.6, 0], right: [-72, 0, 14.6], left: [0, 0, -11], body: [-30, 10, 0], head: [25, -8, 7], ...arm('left', [-44, 0, 20], 20, 'limp'), ...none('left') }, PRESS = more(KNEE, { root: [0, -18.2, 0], body: [-36, 10, 0], head: [31, -8, 7], ...arm('right', [44, 2, 6], 4, 'open') });
    J.attack(m, 'buried_needles', 12, [[0.3, more(TAKE, { root: [0, -5, 0], ...pins('right', 0, 4) }), OUT], [1, more(KNEE, { ...arm('right', [96, 0, 20], 62), ...pins('right', 8, 4, 1.1) }), IO]], 3,
        [[0.05, more(PRESS, { ...pins('right', 8, 4, 1.1), ...arm('right', [60, 2, 8], 30) }), IN], [0.07, more(PRESS, none('right')), OUT], [0.5, more(PRESS, { ...none('right'), head: [32, -8, 9] }), IO], [1.1, more(PRESS, { ...none('right'), body: [-35, 10, 0], head: [30, -8, -6] }), IO], [1.9, more(PRESS, none('right')), IO], [2, more(KNEE, { root: [0, -16.6, 0], ...none('right'), ...arm('right', [62, 0, 10], 40, 'fist') }), OUT], [2.25, more(KNEE, { root: [0, -16.8, 0], ...none('right'), ...arm('right', [58, 0, 10], 42, 'fist') })], [3, {}, IO]]);

    // Zetsu: deja caer los hombros y la cabeza, como si lo apagaran, y se va hacia atrás
    const OFF = { root: [0, -6, 2], right: [0, 0, 2], left: [0, 0, -3], body: [-20, 0, 0], head: [-26, 0, 10], ...both([24, 0, 5], 4), ...BARE };
    J.attack(m, 'vanish', 12, [[0.5, more(OFF, { root: [0, -2, 0], body: [-6, 0, 0], head: [-14, 0, 6], ...both([8, 0, 6], 6) }), IO], [1, OFF, OUT]], 1, [[0.2, more(OFF, { root: [0, -13, 4], right: [0, 0, 6], left: [0, 0, -7], body: [-34, 0, 0], head: [30, 0, 8], ...both([-40, 0, 22], 20, 'claw') }), IO], [0.5, more(OFF, { root: [0, -13, 3], right: [0, 0, 6], left: [0, 0, -7], body: [-36, 0, 0], head: [32, 0, 8], ...both([-44, 0, 22], 20, 'claw') }), IO], [1, {}, IO]]);
    // Cuando vuelve a salir, ya a tu espalda: los dos brazos cruzados con todas las agujas, y una vuelta entera que corta alrededor
    const COIL = { root: [0, -7, 1], ...WIDE, body: [-8, 30, 0], head: [6, -26, 10], ...arm('right', [119, 15, 88], 62), ...arm('left', [-20, 0, 40], 40), ...FULL(12, 1.15) }, WHIRL = { root: [0, -7, -1], ...WIDE, body: [-4, -10, 0], head: [2, 0, 4], ...both([14, -18, 74], 6), ...FULL(12, 1.15) };
    go('wind_behind', 0.7, 'hold', [0, more(OFF, { root: [0, -13, 3], right: [0, 0, 6], left: [0, 0, -7], body: [-36, 0, 0], head: [32, 0, 8], ...both([-44, 0, 22], 20, 'claw'), ...FULL(0) })], [0.35, COIL, OUT], [0.7, more(COIL, { root: [0, -8, 2], body: [-8, 42, 0], head: [6, -38, 14] }), IO]);
    go('hit_behind', 1, false, [0, more(COIL, { root: [0, -8, 2], body: [-8, 42, 0], head: [6, -38, 14] })], [0.05, more(WHIRL, { spin: [0, -60, 0] }), IN], [0.15, more(WHIRL, { spin: [0, -240, 0] })], [0.25, more(WHIRL, { spin: [0, -350, 0] }), OUT], [0.45, more(WHIRL, { spin: [0, -360, 0], root: [0, -6, 0], ...both([10, -14, 50], 16) }), IO], [0.78, more(REST, { spin: [0, -360, 0], ...none('left'), ...pins('right', 5, 4) }), IO], [1, { spin: [0, -360, 0] }, IO]);

    // Hombres aguja: saca una con cada mano, las clava a los lados, donde salen, y los levanta tirando de unos hilos que no se ven
    const PAIR = { root: [0, -1.6, 0], body: [1, 0, 0], head: [-10, 0, 3], ...both([41, 34, 56], 112, 'pinch'), ...BARE }, SINGLE = { ...pins('right', 0, 1, 1.25), ...pins('left', 0, 1, 1.25) };
    const SHOW = { root: [0, -2, 1], ...WIDE, body: [5, 0, 0], head: [-6, 0, 8], ...both([57, -41, 50], 64, 'pinch'), ...SINGLE }, CAST = { root: [0, -7, -1], ...WIDE, body: [-9, 0, 0], head: [6, 0, 8], ...both([20, -40, 52], 10, 'open'), ...BARE }, PULL = { root: [0, -3, 0], ...WIDE, body: [3, 0, 0], head: [-5, 0, 10], ...both([38, -50, 62], 70, 'claw'), ...BARE };
    const play = (t, k) => [t, more(PULL, { right_fingers: [0, 0, k > 0 ? -58 : -22], right_index: [0, 0, k > 0 ? -16 : -50], left_fingers: [0, 0, k > 0 ? 22 : 58], left_index: [0, 0, k > 0 ? 50 : 16], head: [-5, k * 7, 10 - k * 3] }), IO];
    J.attack(m, 'puppets', 22, [[0.04, more(REST, none('right'))], [0.26, PAIR, IO], [0.34, more(PAIR, SINGLE)], [0.72, SHOW, OUT], [1, more(SHOW, { root: [0, -2.8, 2], body: [7, 0, 0], ...both([66, -44, 50], 70, 'pinch') }), IO]], 1.8,
        [[0.04, more(CAST, { ...SINGLE, ...both([40, -42, 52], 30, 'pinch') }), IN], [0.06, CAST, OUT], [0.25, more(CAST, { ...both([16, -38, 50], 12, 'claw') })], [0.5, PULL, IO], play(0.66, 1), play(0.82, -1), play(0.98, 1), play(1.14, -1), [1.4, more(REST, none('right')), IO], [1.8, {}, IO]]);

    // ── Gestos suyos ──
    // Golpe corto: una aguja, con un golpe de muñeca
    go('attack', 0.6, false, [0, {}], [0.08, more(REST, { body: [2, -8, 0], head: [-1, 8, 4], ...arm('right', [40, 12, 30], 104, 'pinch') }), OUT], [0.14, more(REST, { root: [0, -2, -2], left: [0, 0, -5], body: [-5, 12, 0], head: [3, -11, 4], ...arm('right', [84, 4, 2], 6, 'pinch') }), IN], [0.16, more(REST, { root: [0, -2, -2], left: [0, 0, -5], body: [-5, 13, 0], head: [3, -12, 4], ...arm('right', [84, 2, 2], 4, 'open'), ...none('right') })], [0.3, more(REST, { root: [0, -2, -2], left: [0, 0, -5], body: [-5, 12, 0], head: [3, -11, 6], ...arm('right', [78, 2, 4], 10, 'open'), ...none('right') }), IO], [0.56, more(REST, none('right')), IO], [0.6, {}]);
    // A mitad de combate: se queda sin cuerda, y en el tic 12 levanta la cara. El pelo se le abre en el aire con el aura y las manos se le llenan de agujas
    const DARK = { root: [0, -2, 0], ...WIDE, body: [4, 0, 0], head: [-9, 0, 12], ...both([-8, 0, 34], 30, 'claw'), ...FULL(15, 1.15) }, float = (t, i) => [t, more(DARK, { hair: [88 + (i % 2 ? 9 : -6), 46 + (i % 2 ? -8 : 7), 0], root: [0, -1.6 - (i % 2) * 0.5, 0], head: [-9, 0, 12 + (i % 2 ? 1.5 : -1)] }), IO];
    go('phase2', 2, false, [0, {}], [0.35, more(OFF, { root: [0, -4, 1] }), IO], [0.54, more(OFF, { root: [0, -6, 2], body: [-24, 0, 0], head: [-30, 0, 0], hair: [12, 6, 0] })], [0.62, more(DARK, { hair: [70, 40, 0] }), BACK], ...[0.78, 0.94, 1.1, 1.26, 1.42].map(float), [1.7, more(REST, { hair: [20, 10, 0], ...pins('right', 0, 4), ...pins('left', 0, 4) }), IO], [1.74, more(REST, { hair: [16, 8, 0] })], [2, {}, IO]);
    // Lanzar: la saca del chaleco, estira el brazo y la suelta
    go('cast', 1, false, [0, more(REST, none('right'))], [0.22, more(TAKE, none('right')), IO], [0.26, more(TAKE, pins('right', 0, 3))], [0.44, more(aim('right'), { ...pins('right', 12, 3, 1.15), ...DOLL('left'), ...none('left') }), OUT], [0.5, { root: [0, -3, -2], body: [-6, 16, 0], head: [3, -14, 4], ...arm('right', [85, 6, 1], 2, 'open'), ...none('right') }, IN], [0.68, { root: [0, -3, -2], body: [-6, 14, 0], head: [3, -12, 6], ...arm('right', [80, 6, 2], 6, 'open'), ...none('right') }, IO], [0.96, more(REST, none('right')), IO], [1, {}]);
    // Saludar: levanta la mano, la deja ahí y ladea la cabeza. Ni una sonrisa
    const HEY = more(REST, { ...none('right'), ...arm('right', [50, -49, 24], 77, 'open'), right_hand: [0, 40, 0] });
    go('greet', 1.7, false, [0, more(REST, none('right'))], [0.3, more(HEY, { head: [0, 0, 2] }), OUT], [0.62, more(HEY, { head: [0, 0, 2] })], [0.78, more(HEY, { head: [2, -6, -13] }), OUT], [1.25, more(HEY, { head: [2, -6, -13], right_fingers: [0, 0, -18] }), IO], [1.66, more(REST, none('right')), IO], [1.7, {}]);
    // Hablar: una mano que se abre a la altura de la cintura, y la cabeza que se ladea. Nada más
    const say = (ns, tilt) => { const open = Object.assign({}, ...ns.map(n => arm(n, [14, 4, 14], 74, 'open', 'up'))), P = more(REST, { ...open, ...none('right'), head: [1, 0, tilt] }); return [[0, more(REST, none('right'))], [0.35, P, OUT], [0.7, more(P, { head: [-3, 2, tilt], ...Object.assign({}, ...ns.map(n => ({ [n + '_forearm']: [68, 0, 0] }))) }), IO], [1.1, more(P, { head: [1, -2, tilt * 1.3] }), IO]]; };
    go('talk_right', 1.7, false, ...say(['right'], -9), [1.7, more(REST, none('right')), IO]); go('talk_left', 1.7, false, ...say(['left'], 11), [1.7, more(REST, none('right')), IO]); go('talk_both', 1.9, false, ...say(['right', 'left'], -7), [1.9, more(REST, none('right')), IO]);
    // Sentarse: de rodillas sobre los talones, recto y con las manos en los muslos. Solo gira la cabeza
    const SIT = { root: [0, -26.6, 2], right: [-166, -1.4, 1.6], left: [-166, -1.4, 1.6], body: [1, 0, 0], head: [-3, 0, 3], ...both([41, 30, 36], 46, 'open'), ...BARE };
    go('sit', 6, true, [0, SIT], [1.4, more(SIT, { body: [3, 0, 0] }), IO], [2.6, more(SIT, { head: [-3, 0, 4] }), IO], [2.95, more(SIT, { head: [-2, -24, -6] }), OUT], [4.4, more(SIT, { head: [-2, -25, -7], body: [3, 0, 0] }), IO], [4.8, more(SIT, { head: [-3, 0, 3] }), IO], [6, SIT, IO]);

    // Los nombres comunes, por si el código los pide sin mirar qué ataque es: a cada uno, el suyo que más se parezca
    for (const [pose, own] of [['jab', 'illumi_strike'], ['throw', 'needle_fan'], ['slam', 'behind'], ['crouch', 'buried_needles'], ['gather', 'puppets'], ['aim', 'shadow_needle']]) J.copy(m, 'wind_' + pose, 'wind_' + own);
    for (const [name, own] of [['hit_throw', 'hit_needle_fan'], ['hit_slam', 'hit_behind'], ['hit_release', 'hit_puppets'], ['hit_aim', 'hit_shadow_needle']]) J.copy(m, name, own);
};
