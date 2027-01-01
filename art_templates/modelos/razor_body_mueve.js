// Cómo se mueve Razor: tranquilo y sonriendo, con el balón bailando en la mano. Todo lo hace como en la cancha: pasa, saca, salta y remata. Los ojos van cerrados y solo se abren cuando va a
// pegar: es la señal. El balón está hecho con su aura: se deshace al salir y vuelve a formarse. Cómo se escribe una postura, en jefe.js; lo que va en la mano, en suelto.js.
'use strict';
const { wave } = require('./taller');
const { more, grip, of } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack', NONE = [0, 0, 0];

module.exports = (m, balls) => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    // Llevar el balón: el antebrazo por delante y la palma hacia arriba. De ahí sale y ahí vuelve todo
    const flip = ([x, y, z]) => [x, -y, -z], other = n => n === 'right' ? 'left' : 'right', side = (n, v) => n === 'right' ? v : flip(v);
    const carry = n => ({ [n + '_arm']: side(n, [3, 13, 5]), [n + '_forearm']: [81, 0, 0], ...grip(n, 'open', 'up'), [n + '_fingers']: side(n, [0, 0, -12]), [n + '_index']: side(n, [0, 0, -8]) });
    const hangs = n => ({ [n + '_arm']: side(n, [4, 0, 9]), [n + '_forearm']: [18, 0, 0], [n + '_hand']: NONE, [n + '_fingers']: side(n, [0, 0, -26]), [n + '_index']: side(n, [0, 0, -14]) });
    const REST = { root: [0, -0.8, 0], right: [0, 0, 1.4], left: [0, 0, -1.4], body: [1, 4, 0], head: [2, -4, 0], ...carry('right'), ...hangs('left') };
    const LIT = { eyes: [1, 0, 0] }, GONE = { ball_in: [1, 0, 0] }, BOTH = { ball_in: [0.5, 0.5, 1] };
    const dress = (out, times, info) => {
        const look = out.eyes, { at } = require('./patas'), open = t => look && at(look, t)[0] > 0.5; delete out.eyes;
        for (const [b, on] of [['eyes_open', open], ['eyes_shut', t => !open(t)]]) out[b] = { scale: times.map(t => { const v = on(t) ? 1 : 0.01; return [t, [v, v, v]]; }) };
        balls.forEach(b => b.move(out, times, info));
    };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: { eyes: NONE, ...balls[0].own, ...balls[1].own }, dress, toe: 12, heel: 6 }), go = (...a) => J.go(m, ...a), one = v => [[0, v]], still = p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, { rotation: one(v) }]));
    const { KNEEL } = require('./gestos_jefe')(J, m, { wear: {
        ...Object.fromEntries(['kneel', 'stagger', 'death', 'hit_leap'].map(id => [id, { ...GONE, right_hand: NONE, ...grip('right', 'fist') }])), // se le deshace el balón
        sit: { ball_in: [0, 0, 1], ball: [21, 5.6, -12], ball_roll: [20, 30, 0] }, talk_right: { ...carry('left'), ball_in: [0, 1, 1] }, talk_both: grip('left', 'open', 'up'),
    } });

    // ── En reposo: respira despacio y, de vez en cuando, echa el balón al aire y lo recoge sin mirar ──
    const I = 4.4, dip = (...k) => J.rot([0, 81, 0, 0], ...k, [I, 81, 0, 0, IO]);
    J.act(m, 'idle', I, true, {
        root: wave(I, [0.3, 0.35, 0], { base: [0, -0.8, 0] }), right: one([0, 0, 1.4]), left: one([0, 0, -1.4]), body: { rotation: wave(I, [1.2, 0.8, 0], { base: [1, 4, 0], phase: 0.1 }) },
        head: J.rot([0, 2, -4, 0], [1.7, 3, -5, 1, IO], [2.1, -1, -2, 3, IO], [2.7, 6, -6, 2, IO], [3.3, 2, -4, 0, IO], [I, 2, -4, 0]), right_arm: { rotation: wave(I, [1, 0, 0.8], { base: [3, 13, 5], phase: 0.15 }) }, right_forearm: dip([1.5, 80, 0, 0, IO], [1.75, 70, 0, 0, IO], [1.95, 96, 0, 0, OUT], [2.4, 84, 0, 0, IO], [2.75, 85, 0, 0], [2.95, 73, 0, 0, OUT], [3.4, 81, 0, 0, IO]),
        left_arm: { rotation: wave(I, [2, 0, -1.4], { base: [4, 0, -9], phase: 0.22 }) }, left_forearm: { rotation: wave(I, [3, 0, 0], { base: [18, 0, 0], phase: 0.3 }) },
        ...still({ right_hand: [0, -90, 0], right_fingers: [0, 0, -12], right_index: [0, 0, -8], left_fingers: [0, 0, 26], left_index: [0, 0, 14] }),
        ball_lift: J.pos([0, ...NONE], [1.9, ...NONE], [2.35, 0, 15, 0, OUT], [2.8, 0, 0, 0, IN], [I, ...NONE]), ball_roll: J.pos([0, ...NONE], [1.9, ...NONE], [2.8, 360, 0, 0], [I, 360, 0, 0]),
    });
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);
    // ── Andar: pasos largos de deportista, con el balón saltándole un poco en la palma ──
    const W = 1.05;
    J.act(m, 'walk', W, true, {
        root: wave(W, [0, 0.9, 0], { base: [0, -2, 0], turns: 2, phase: 0.15 }), right: J.step(W, 9.5, 0, { lift: 4 }), left: J.step(W, 9.5, 0.5, { lift: 4 }), body: { rotation: wave(W, [0, 6, 1.4], { base: [-3, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0.6, -5, -1], { base: [5, 0, 0], phase: -0.22 }) },
        right_arm: { rotation: wave(W, [6, 0, 1], { base: [3, 13, 7], phase: 0.25 }) }, right_forearm: { rotation: wave(W, [4, 0, 0], { base: [80, 0, 0], turns: 2, phase: 0.3 }) }, left_arm: { rotation: wave(W, [-24, 0, 0], { base: [2, 0, -9], phase: 0.25 }) }, left_forearm: { rotation: wave(W, [-12, 0, 0], { base: [34, 0, 0], phase: 0.3 }) },
        ...still({ right_hand: [0, -90, 0], right_fingers: [0, 0, -12], right_index: [0, 0, -8], left_fingers: [0, 0, 60], left_index: [0, 0, 56], left_thumb: [0, 0, 20] }), ball_lift: wave(W, [0, 0.7, 0], { base: [0, 0.8, 0], turns: 2, phase: 0.45 }), ball_roll: J.pos([0, ...NONE], [W, 360, 0, 0]),
    });

    // ── Los ataques ──
    // Empujón: un pase de pecho sin soltar el balón. Lo recoge contra el pecho y te lo estampa con las dos manos
    const ARMS = (r, f) => ({ right_arm: r, left_arm: flip(r), right_forearm: [f, 0, 0], left_forearm: [f, 0, 0], ...grip('right', 'open'), ...grip('left', 'open'), right_hand: NONE, left_hand: NONE });
    const LOAD = { root: [0, -4, 4], right: [0, 0, 7], left: [0, 0, -4], body: [8, 0, 0], head: [-6, 0, 0], ...ARMS([16, 38, 22], 84), ...BOTH }, SHOVE = { root: [0, -7, -6], right: [-24, 2, 13], left: [0, 0, -14], body: [-20, 0, 0], head: [16, 0, 0], ...ARMS([106, 20, 15], 6), ...BOTH, ...LIT };
    J.attack(m, 'razor_shove', 14, [[0.6, LOAD, IO], [1, more(LOAD, { root: [0, -5, 5], body: [11, 0, 0], head: [-9, 0, 0], ...LIT })]], 0.8, [[0.07, SHOVE, IN], [0.18, more(SHOVE, { root: [0, -7.5, -7], body: [-23, 0, 0] }), OUT], [0.34, more(SHOVE, { root: [0, -7, -6] })], [0.8, {}, IO]]);

    // Saque: lo lanza hacia arriba, coge impulso con los dos brazos, salta y le pega en lo más alto. El balón sale en el instante del golpe
    const TOP = [9, 96, -13]; // donde le pega
    const DIP = { root: [0, -7, 1], right: [0, 0, 4], left: [0, 0, -4], body: [-14, 4, 0], head: [-4, -4, 0], right_arm: [14, 13, 5], right_forearm: [58, 0, 0], left_arm: [24, 0, -10], left_forearm: [40, 0, 0], ball_in: [1, 0, 1] };
    const TOSS = { root: [0, 1, 0], right: [-14, 1, 6], left: [0, 0, -7], body: [8, 6, 0], head: [22, -4, 0], right_arm: [118, 0, 8], right_forearm: [24, 0, 0], left_arm: [-20, 0, -16], left_forearm: [20, 0, 0], ball_in: [1, 0, 1], ball_lift: [0, 3, 0] };
    const SWING = { root: [0, -11, -1], right: [-10, 1, 8], left: [0, 0, -9], body: [-30, 0, 0], head: [44, 0, 0], right_arm: [-56, 0, 14], right_forearm: [14, 0, 0], right_hand: NONE, left_arm: [-56, 0, -14], left_forearm: [14, 0, 0], ball_in: [0, 0, 1] };
    const COCK = { root: [0, 16, 0], right: [-62, 23, 15], left: [-54, 17, 11], body: [16, -28, 0], head: [10, 26, 0], right_arm: [136, 0, 34], right_forearm: [96, 0, 0], ...grip('right', 'open'), right_hand: NONE, left_arm: [142, 0, -10], left_forearm: [10, 0, 0], ...grip('left', 'open'), ball_in: [0, 0, 1], ball: TOP, ...LIT };
    const HIT = more(COCK, { root: [0, 15, -3], right: [-50, 14, 4], left: [-44, 14, 1], body: [-26, 26, 0], head: [14, -22, 0], right_arm: [132, 0, 12], right_forearm: [6, 0, 0], left_arm: [10, 0, -30], left_forearm: [60, 0, 0] });
    const LAND = more(HIT, { root: [0, -10, -4], right: [0, 0, 7], left: [0, 0, -12], body: [-36, 20, 0], head: [30, -14, 0], right_arm: [16, 0, -4], right_forearm: [20, 0, 0], left_arm: [-20, 0, -30], left_forearm: [40, 0, 0], ...GONE });
    const throwing = (P = {}, at = [5, 88, -10]) => [[0.14, more(DIP, P), IO], [0.32, more(TOSS, P), OUT], [0.4, more(TOSS, { root: [0, -2, 0], ball_in: [0, 0, 1], ball_lift: NONE, ball: at, ball_roll: [-90, 0, 0], ...P }), OUT], [0.6, more(SWING, { ball: [TOP[0] - 1, TOP[1] + 18, TOP[2] + 1], ball_roll: [-220, 0, 0], ...P }), OUT], [0.7, more(SWING, { root: [0, -13, -1], ball: [TOP[0] - 1, TOP[1] + 20, TOP[2] + 1], ball_roll: [-280, 0, 0], ...P }), IO]];
    const SPUN = { ball_roll: [-360, 0, 0] }, away = (P, y, z) => more(P, { ...SPUN, ball: [TOP[0] - 3, y, z], ball_in: [0, 0, 0] });
    J.attack(m, 'serve', 22, [...throwing(), [0.88, more(COCK, { root: [0, 17, 0], ball: [TOP[0], TOP[1] + 9, TOP[2]], ball_roll: [-340, 0, 0] }), OUT], [1, more(COCK, SPUN), IO]], 1.4,
        [[0.05, more(HIT, { ...SPUN, ball: [TOP[0], TOP[1] - 1, TOP[2] - 5] }), IN], [0.1, away(more(HIT, { right_arm: [108, 0, 6], body: [-32, 32, 0] }), 84, -70), OUT], [0.28, more(LAND, { ...GONE }), IN], [0.42, more(LAND, { root: [0, -11, -4], ...GONE }), OUT], [0.85, more(REST, { root: [0, -3, 0], ...GONE }), IO], [1.1, more(REST, { ball_in: [1, 0, 1.15] }), OUT], [1.4, {}, IO]]);

    // Doble saque: el mismo, pero con otro balón en la zurda. En cuanto cae, se gira, lo lanza y saca otra vez, a los dieciocho tics justos
    const SPARE = { ball_2_in: [0, 1, 1] }, hold = carry('left'), THERE = [TOP[0], TOP[1], TOP[2]], second = (P, q) => more(P, { ...GONE, ball_2_in: [0, 0, 1], ...q });
    const TOSS_2 = { root: [0, -4, 0], right: [0, 0, 5], left: [-10, 1, -6], body: [4, -8, 0], head: [22, 6, 0], right_arm: [-30, 0, 18], right_forearm: [30, 0, 0], right_hand: NONE, left_arm: [118, 0, -8], left_forearm: [24, 0, 0], ...grip('left', 'open', 'up') };
    const DUO = more(COCK, { ...hold, left_arm: [46, -13, -14], ...SPARE });
    J.attack(m, 'double_serve', 22, [...throwing({ ...hold, ...SPARE }), [0.88, more(DUO, { root: [0, 17, 0], ball: [TOP[0], TOP[1] + 9, TOP[2]], ball_roll: [-340, 0, 0] }), OUT], [1, more(DUO, SPUN), IO]], 2.2,
        [[0.05, more(HIT, { ...SPUN, ball: [TOP[0], TOP[1] - 1, TOP[2] - 5], ...hold, ...SPARE }), IN], [0.1, away(more(HIT, { right_arm: [108, 0, 6], body: [-32, 32, 0], ...hold, ...SPARE }), 84, -70), OUT], [0.28, more(LAND, { ...GONE, ...hold, left_forearm: [66, 0, 0], ...SPARE }), IN], [0.4, more(TOSS_2, { ...GONE, ...SPARE }), OUT],
            [0.45, second(TOSS_2, { ball_2: [-4, 90, -12] }), OUT], [0.6, second(SWING, { ball_2: [4, 112, -12], ball_2_roll: [-180, 0, 0] }), OUT], [0.8, second(COCK, { root: [0, 17, 0], ball_2: [THERE[0], THERE[1] + 8, THERE[2]], ball_2_roll: [-320, 0, 0] }), OUT], [0.9, second(COCK, { ball_2: THERE, ball_2_roll: [-360, 0, 0] }), IO],
            [0.95, second(HIT, { ball_2: [THERE[0], THERE[1] - 1, THERE[2] - 5], ball_2_roll: [-360, 0, 0] }), IN], [1, second(HIT, { right_arm: [108, 0, 6], body: [-32, 32, 0], ball_2: [6, 84, -70], ball_2_in: [0, 0, 0], ball_2_roll: [-360, 0, 0] }), OUT], [1.18, more(LAND, {}), IN], [1.32, more(LAND, { root: [0, -11, -4] }), OUT], [1.7, more(REST, { root: [0, -3, 0], ...GONE }), IO], [1.92, more(REST, { ball_in: [1, 0, 1.15] }), OUT], [2.2, {}, IO]]);

    // Remate: el salto lo pone el juego (sube, y a los dieciséis tics está en el suelo). Aquí, lo que hace en el aire: lo tira hacia arriba, se arquea y, al caer, lo estrella contra el suelo
    const UP = { root: [0, 1, 0], right: [-46, 6, 2], left: [-46, 6, -1], body: [10, 0, 0], head: [22, 0, 0], right_arm: [150, 0, 8], right_forearm: [14, 0, 0], left_arm: [140, 0, -8], left_forearm: [14, 0, 0], ball_in: [1, 0, 1] };
    const ARCH = { root: [0, 1, 0], right: [-60, 15, 15], left: [-54, 11, 11], body: [22, -26, 0], head: [6, 24, 0], right_arm: [138, 0, 34], right_forearm: [98, 0, 0], ...grip('right', 'open'), right_hand: NONE, left_arm: [138, 0, -10], left_forearm: [10, 0, 0], ...grip('left', 'open'), ball_in: [0, 0, 1], ball: [7, 88, -9], ball_roll: [-200, 0, 0], ...LIT };
    const PLANT = more(ARCH, { root: [0, -7, 0], right: [0, 0, 9], left: [0, 0, -10], body: [18, -30, 0], head: [2, 28, 0], ball: [8, 74, -12], ball_roll: [-360, 0, 0] });
    const SMASH = { root: [0, -14, -4], right: [-26, 2, 12], left: [0, 0, -13], body: [-52, 20, 0], head: [30, -14, 0], right_arm: [58, 0, 4], right_forearm: [6, 0, 0], ...grip('right', 'open'), right_hand: NONE, left_arm: [-36, 0, -34], left_forearm: [40, 0, 0], ball_roll: [-360, 0, 0], ...LIT };
    J.attack(m, 'spike', 18, [[0.2, UP, OUT], [0.34, more(UP, { ball_in: [0, 0, 1], ball: [6, 98, -7], ball_roll: [-100, 0, 0] }), OUT], [0.56, more(ARCH, { ball: [7, 104, -8] }), IO], [0.86, more(ARCH, { root: [0, 0, 0], right: [-10, 1, 8], left: [-10, 1, -6], ball: [8, 86, -11], ball_roll: [-320, 0, 0] }), IO], [0.94, PLANT, OUT], [1, more(PLANT, { ball: [8, 72, -12] })]], 1.3,
        [[0.05, more(SMASH, { body: [-34, 14, 0], right_arm: [110, 0, 8], ball_in: [0, 0, 1], ball: [4, 40, -26] }), IN], [0.1, more(SMASH, { ball_in: [0, 0, 1.2], ball: [2, 6, -30] }), OUT], [0.15, more(SMASH, { root: [0, -15, -4], ball_in: [0, 0, 0], ball: [2, 6, -30] }), OUT], [0.4, more(SMASH, { root: [0, -14.5, -4], ...GONE })], [0.8, more(REST, { root: [0, -3, 0], ...GONE }), IO], [1, more(REST, { ball_in: [1, 0, 1.15] }), OUT], [1.3, {}, IO]]);

    // Lluvia de balones: lo lanza al cielo con las dos manos desde abajo y, sin parar, uno más con cada mano. Sale uno cada cinco tics, que es cuando el juego los manda
    const SCOOP = { root: [0, -13, 1], right: [0, 0, 2], left: [0, 0, -3], body: [-34, 0, 0], head: [10, 0, 0], ...ARMS([26, 30, 12], 34), ...BOTH };
    const FLING = { root: [0, 2, 0], right: [-16, 2, 3], left: [-16, 2, -2], body: [12, 0, 0], head: [30, 0, 0], ...ARMS([158, 8, 6], 8), ...BOTH, ...LIT };
    const ball = n => n === 'right' ? 'ball' : 'ball_2', held = (n, size, up = 0) => ({ [ball(n) + '_in']: [n === 'right' ? 1 : 0, n === 'right' ? 0 : 1, size], [ball(n) + '_lift']: [0, up, 0] });
    const juggle = (n, up, own, mine) => { const k = n === 'right' ? 1 : -1, o = other(n); return { root: [0, -3, 0], right: [0, 0, 3], left: [0, 0, -3], body: [6, 16 * k, 0], head: [28, -10 * k, 0], [n + '_arm']: side(n, [up, 0, 10]), [n + '_forearm']: [16, 0, 0], ...grip(n, 'open', 'up'), [o + '_arm']: side(o, [6, 13, 8]), [o + '_forearm']: [66, 0, 0], ...grip(o, 'open', 'up'), ...own, ...mine, ...LIT }; };
    const rain = [1, 2, 3, 4, 5].flatMap(i => { const n = i % 2 ? 'right' : 'left', o = other(n), T = 0.05 + 0.25 * i; return [[T, juggle(n, 128, held(n, 1, 4), held(o, 0)), IN], [T + 0.1, juggle(n, 146, held(n, 0, 70), held(o, i < 5 ? 0.6 : 0)), OUT], [T + 0.15, juggle(n, 120, held(n, 0), held(o, i < 5 ? 0.9 : 0)), IO]]; });
    J.attack(m, 'ball_rain', 14, [[0.65, SCOOP, IO], [1, more(SCOOP, { root: [0, -15, 1], body: [-38, 0, 0], head: [16, 0, 0], ...LIT }), IO]], 2.1,
        [[0.05, more(FLING, { ball_lift: [0, 8, 0] }), IN], [0.15, more(FLING, { ball_in: [0.5, 0.5, 0], ball_lift: [0, 74, 0] }), OUT], [0.2, more(juggle('left', 100, held('left', 0), held('right', 0.7)), {}), IO], ...rain, [1.7, more(REST, { root: [0, -2, 0], head: [12, -4, 0], ...GONE }), IO], [1.85, more(REST, { ball_in: [1, 0, 1.15] }), OUT], [2.1, {}, IO]]);

    // ── Gestos suyos ──
    // Golpe corto, y el que pide el juego cada vez que devuelve el balón: una palmada con la zurda
    go('attack', 0.6, false, [0, {}], [0.08, { root: [0, -2, 1], body: [4, 30, 0], head: [0, -24, 0], left_arm: [100, 0, -52], left_forearm: [74, 0, 0], left_hand: NONE, ...grip('left', 'open'), ...LIT }, OUT], [0.15, { root: [0, -4, -4], left: [0, 0, -9], right: [-10, 1, 8], body: [-12, -30, 0], head: [8, 26, 0], left_arm: [92, 0, -2], left_forearm: [8, 0, 0], ...grip('left', 'open', 'front'), ...LIT }, IN],
        [0.28, { root: [0, -4, -4], left: [0, 0, -9], right: [-10, 1, 8], body: [-13, -34, 0], head: [8, 30, 0], left_arm: [84, 0, 6], left_forearm: [10, 0, 0], ...grip('left', 'open', 'front'), ...LIT }, OUT], [0.6, {}, IO]);
    // Mientras el balón va y viene: agachado, con los antebrazos juntos, esperándolo. Y la recepción, que se lo devuelve
    const READY = { root: [0, -9, -1], right: [0, 0, 5], left: [0, 0, -5], body: [-22, 0, 0], head: [20, 0, 0], ...ARMS([40, 22, 14], 26), ...GONE, ...LIT };
    go('idle_rally', 1.2, true, [0, READY], [0.3, more(READY, { root: [0.8, -10, -1], body: [-24, 2, 1] }), IO], [0.6, READY, IO], [0.9, more(READY, { root: [-0.8, -10, -1], body: [-24, -2, -1] }), IO], [1.2, READY, IO]);
    const BUMP = more(READY, { ...ARMS([62, 30, 4], 4) });
    go('hit_return', 0.7, false, [0, READY], [0.05, more(BUMP, { root: [0, -13, 0], body: [-28, 0, 0] }), OUT], [0.12, more(BUMP, { root: [0, -2, -3], left: [0, 0, -8], body: [-4, 0, 0], head: [16, 0, 0], ...ARMS([104, 30, 4], 2) }), IN], [0.26, more(BUMP, { root: [0, -2.4, -3], left: [0, 0, -8], body: [-2, 0, 0], head: [16, 0, 0], ...ARMS([110, 28, 6], 4) }), OUT], [0.7, READY, IO]);
    // Saludar: lo hace girar en la punta del dedo
    const SPIN = { root: [0, -0.8, 0], body: [2, 8, 0], head: [12, -10, 6], right_arm: [58, 6, 20], right_forearm: [92, 0, 0], right_hand: NONE, ...grip('right', 'point'), ball_on: [1, 0, 0] };
    go('greet', 1.5, false, [0, {}], [0.15, { right_forearm: [70, 0, 0], ball_roll: [0, 30, 0] }, IO], [0.4, more(SPIN, { ball_roll: [0, 300, 0] }), OUT], [0.75, more(SPIN, { right_forearm: [94, 0, 0], head: [14, -12, 8], ball_roll: [0, 760, 0] })], [1.1, more(SPIN, { ball_roll: [0, 1060, 0] })], [1.5, { ball_roll: [0, 1080, 0] }, IO]);
    // Lanzar: igual, pero en alto y con todo el cuerpo
    const HIGH = more(SPIN, { root: [0, 1, 0], right: [-12, 1, 3], left: [0, 0, -4], body: [10, 10, 0], head: [30, -8, 0], right_arm: [150, 0, 10], right_forearm: [22, 0, 0], left_arm: [-14, 0, -30], left_forearm: [40, 0, 0], ...LIT });
    go('cast', 1, false, [0, {}], [0.25, { root: [0, -6, 0], body: [-12, 4, 0], head: [6, -4, 0], right_forearm: [62, 0, 0] }, IO], [0.45, more(HIGH, { ball_roll: [0, 300, 0], ball_in: [1, 0, 1.1] }), BACK], [0.75, more(HIGH, { ball_roll: [0, 760, 0], ball_in: [1, 0, 1.1] })], [1, { ball_roll: [0, 1080, 0] }, IO]);
    // A mitad de combate: aprieta el balón entre las manos hasta que revienta en dos
    const PRESS = { root: [0, -9, 0], right: [0, 0, 4], left: [0, 0, -4], body: [-24, 0, 0], head: [-10, 0, 0], ...ARMS([22, 38, 18], 78), ...BOTH }, SPLIT = { root: [0, -4, 0], right: [0, 0, 5], left: [0, 0, -5], body: [12, 0, 0], head: [14, 0, 0], jaw: [-14, 0, 0], ...ARMS([22, 0, 44], 60), ...grip('right', 'open', 'up'), ...grip('left', 'open', 'up'), ball_in: [1, 0, 1], ball_2_in: [0, 1, 1], ...LIT };
    go('phase2', 1.6, false, [0, {}], [0.35, PRESS, IO], ...[0.4, 0.45, 0.5, 0.55].map((t, i) => [t, more(PRESS, { root: [i % 2 ? 0.4 : -0.4, -9.5 - i * 0.4, 0], body: [-25 - i, 0, 0], ball_in: [0.5, 0.5, 0.94 - i * 0.07], ...LIT })]), [0.6, more(SPLIT, { ball_in: [1, 0, 1.2], ball_2_in: [0, 1, 1.2] }), BACK],
        ...[0.7, 0.8, 0.9, 1, 1.1].map((t, i) => [t, more(SPLIT, { head: [14 + (i % 2 ? 2 : -2), 0, 0], body: [12 + (i % 2 ? 1 : -1), 0, 0], ball_roll: [0, i * 60, 0], ball_2_roll: [0, -i * 60, 0] }), IO]), [1.35, more(SPLIT, { ball_2_in: [0, 1, 0], body: [2, 4, 0], ball_roll: [0, 330, 0] }), IO], [1.6, { ball_roll: [0, 360, 0] }, IO]);

    // Los nombres comunes, por si el código los pide sin mirar qué ataque es: a cada uno, el suyo que más se parezca
    for (const [pose, own] of [['jab', 'razor_shove'], ['throw', 'serve'], ['slam', 'spike'], ['crouch', 'spike'], ['gather', 'ball_rain'], ['aim', 'serve']]) J.copy(m, 'wind_' + pose, 'wind_' + own);
    for (const [name, own] of [['hit_throw', 'serve'], ['hit_slam', 'spike'], ['hit_release', 'ball_rain'], ['hit_aim', 'serve']]) J.copy(m, name, 'hit_' + own);
};
