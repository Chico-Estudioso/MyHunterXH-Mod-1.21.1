// Cómo se mueve Hisoka: como un mago en un escenario. La cadera a un lado, una mano en ella y una carta bailando entre los dedos. Nunca tiene prisa, y con el cuerpo te cuenta mentiras: enseña una
// mano y trabaja con la otra. Cómo se escribe una postura, en jefe.js; las cartas, en abanico.js; la goma, en cuerda.js.
'use strict';
const { wave } = require('./taller');
const { more, grip, of, trail, drape } = require('./jefe'), { at } = require('./patas');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack', NONE = [0, 0, 0];

module.exports = (m, { fans, gum }) => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const flip = ([x, y, z]) => [x, -y, -z], side = (n, v) => n === 'right' ? v : flip(v);
    const arm = (n, a, f = 0, how = 'open') => ({ [n + '_arm']: side(n, a), [n + '_forearm']: [f, 0, 0], [n + '_hand']: NONE, ...grip(n, how) });
    const hold = n => ({ [n + '_index']: side(n, [0, 0, -6]), [n + '_fingers']: side(n, [0, 0, -12]), [n + '_thumb']: side(n, [0, 0, -44]) }); // una carta entre dos dedos
    const hip = n => ({ ...arm(n, [-90, 51, -28], 120), [n + '_hand']: side(n, [0, 0, -30]), [n + '_fingers']: side(n, [0, 0, -30]), [n + '_index']: side(n, [0, 0, -20]) }), show = n => ({ ...arm(n, [14, -6, 17], 115), ...hold(n) });
    const cards = (n, open, size = 1, many = 5) => ({ [n + '_cards']: [open, size, many] }), none = n => cards(n, 0, 0, 1), one = n => cards(n, 0, 1, 1), BARE = { ...none('right'), ...none('left') };
    const REST = { root: [1.3, -1, 0], right: [0, 0, 1], left: [0, 0, -2.6], body: [2, 8, -3], head: [1, -10, 5], ...show('right'), ...hip('left') };
    const dress = (out, times, info) => {
        const tower = out.tower; delete out.tower;
        fans.forEach(f => f.move(out, times)); gum.move(out, times);
        const size = i => tower ? times.map(t => { const v = Math.max(0.01, at(tower, t)[i]); return [t, [v, v, v]]; }) : [[0, [0.01, 0.01, 0.01]]];
        out.tower = { scale: size(0) }; out.tower_top = { scale: size(1) };
        if (out.root && out.root.position) out.tower.position = out.root.position.map(([t, v]) => [t, v.map(n => -n)]); // el castillo está en el suelo: no se mueve con él
        trail(out, times, info, { bones: ['flame'], k: 0.5 }); drape(out, times, info, { front: ['right_tie', 'left_tie'], back: ['scarf_back'] });
    };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: { ...fans[0].own, ...fans[1].own, ...gum.own, tower: NONE }, dress, toe: 14, heel: 6 }), go = (...a) => J.go(m, ...a), once = v => [[0, v]], still = p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, { rotation: once(v) }]));
    const free = id => [id, { ...none('right'), right_hand: NONE, left_hand: NONE, ...grip('right', 'open'), ...grip('left', 'open') }];
    require('./gestos_jefe')(J, m, { wear: Object.fromEntries(['kneel', 'stagger', 'death', 'hit_leap'].map(free)) });
    const LOW = { right: [0, 0, 7], left: [0, 0, -9] };

    // ── En reposo: la cadera a un lado, y con la carta hace lo que quiere: la voltea, la abre en abanico y la vuelve a cerrar ──
    const I = 5;
    J.act(m, 'idle', I, true, {
        root: wave(I, [0.5, 0.35, 0], { base: [1.3, -1, 0] }), right: once([0, 0, 1]), left: once([0, 0, -2.6]), body: { rotation: wave(I, [1, 1.4, 1], { base: [2, 8, -3], phase: 0.1 }) },
        head: J.rot([0, 1, -10, 5], [1.4, 3, -8, 6, IO], [2.4, 0, -14, 2, IO], [3.4, 5, -4, 9, IO], [I, 1, -10, 5, IO]), right_arm: { rotation: wave(I, [2, 0, 1.6], { base: [14, -6, 17], phase: 0.15 }) }, right_forearm: J.rot([0, 115, 0, 0], [1.1, 115, 0, 0], [1.35, 108, 0, 0, OUT], [1.8, 116, 0, 0, IO], [2.7, 114, 0, 0, IO], [3, 106, 0, 0, OUT], [4.2, 110, 0, 0, IO], [I, 115, 0, 0, IO]),
        left_arm: { rotation: wave(I, [1.4, 0, 1.4], { base: [-90, -51, 28], phase: 0.2 }) }, flame: { rotation: wave(I, [2, 0, 1.6], { turns: 2, phase: 0.3 }) }, ...still({ left_forearm: [120, 0, 0], left_hand: [0, 0, 30], left_fingers: [0, 0, 30], left_index: [0, 0, 20], right_index: [0, 0, -6], right_fingers: [0, 0, -12], right_thumb: [0, 0, -44] }),
        right_cards_turn: J.pos([0, ...NONE], [1.2, ...NONE], [1.7, 0, 360, 0, OUT], [I, 0, 360, 0]), right_cards: J.pos([0, 0, 1, 1], [2.85, 0, 1, 1], [2.95, 0, 1, 5], [3.25, 17, 1.08, 5, BACK], [4.05, 17, 1.05, 5], [4.3, 0, 1, 5, IO], [4.36, 0, 1, 1], [I, 0, 1, 1]),
    });
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);
    // ── Andar: contoneándose, con una mano en la cadera y la otra suelta con la carta ──
    const W = 1.15;
    J.act(m, 'walk', W, true, {
        root: J.pos(...[0, 0.25, 0.5, 0.75, 1].map((u, i) => [W * u, [0, 1.6, 0, -1.6, 0][i], [-1.8, -0.9, -1.8, -0.9, -1.8][i], 0, IO])), right: J.step(W, 9.5, 0, { lift: 3.4 }), left: J.step(W, 9.5, 0.5, { lift: 3.4 }), body: { rotation: wave(W, [0, 9, 4], { base: [2, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0.6, -8, -3], { base: [0, 0, 0], phase: -0.22 }) },
        right_arm: { rotation: wave(W, [24, 0, 2], { base: [4, 0, 11], phase: 0.25 }) }, right_forearm: { rotation: wave(W, [12, 0, 0], { base: [34, 0, 0], phase: 0.32 }) }, left_arm: { rotation: wave(W, [3, 0, 3], { base: [-90, -51, 28], phase: 0.2 }) }, flame: { rotation: wave(W, [2.4, 0, 2], { base: [-4, 0, 0], turns: 2, phase: 0.4 }) },
        ...still({ left_forearm: [120, 0, 0], left_hand: [0, 0, 30], left_fingers: [0, 0, 30], left_index: [0, 0, 20], right_index: [0, 0, -6], right_fingers: [0, 0, -12], right_thumb: [0, 0, -44] }),
    });

    // ── Los ataques ──
    // Zarpazo: la carta atrás y en alto, la otra mano midiéndote, y un corte de lado a lado
    const COIL = { root: [2, -5, 3], ...LOW, body: [-6, -38, 0], head: [4, 34, 6], ...arm('right', [84, -92, 0], 62), ...hold('right'), ...arm('left', [84, 6, 6], 12, 'limp') };
    const SLASH = { root: [-1, -7, -5], right: [-20, 1, 10], left: [0, 0, -13], body: [-14, 40, 0], head: [10, -34, 0], ...arm('right', [92, 34, 0], 6), ...hold('right'), ...arm('left', [-20, 0, 40], 60) };
    J.attack(m, 'hisoka_strike', 12, [[0.6, COIL, IO], [1, more(COIL, { root: [2.4, -6, 4], body: [-8, -44, 0], head: [6, 40, 8], ...arm('right', [86, -100, 0], 72), ...hold('right') })]], 0.75,
        [[0.05, SLASH, IN], [0.14, more(SLASH, { body: [-16, 52, 0], head: [12, -44, 0], ...arm('right', [90, 66, 0], 22), ...hold('right') }), OUT], [0.3, more(SLASH, { body: [-14, 48, 0], head: [10, -42, 4], ...arm('right', [84, 62, 0], 40), ...hold('right') })], [0.75, {}, IO]]);

    // Baraja: se tapa la sonrisa con el abanico abierto. Luego, tres tandas en los tics 1, 10 y 19, que es cuando el juego las lanza: derecha, izquierda y derecha
    const VEIL = { root: [1, -3, 2], right: [0, 0, 4], left: [0, 0, -5], body: [2, 26, -2], head: [-6, -24, 6], ...arm('right', [63, 27, 45], 99), ...hold('right'), ...hip('left') };
    const cock = n => ({ root: [0, -4, 2], ...LOW, body: side(n, [6, -30, 0]), head: side(n, [2, 26, 0]), ...arm(n, [134, 0, 30], 92), ...hold(n), ...arm(n === 'right' ? 'left' : 'right', [30, 0, 24], 40) });
    const toss = n => ({ root: [0, -6, -4], right: [-14, 1, 9], left: [0, 0, -12], body: side(n, [-20, 30, 0]), head: side(n, [16, -26, 0]), ...arm(n, [92, 4, 0], 4), ...arm(n === 'right' ? 'left' : 'right', [-34, 0, 30], 30) });
    const gone = p => more(p, BARE), RIGHT = cards('right', 15, 1.1), LEFT = cards('left', 15, 1.1);
    J.attack(m, 'card_fan', 14, [[0.35, more(VEIL, { ...cards('right', 0, 1, 1) }), IO], [0.42, more(VEIL, cards('right', 0, 1, 5))], [0.66, more(VEIL, { ...cards('right', 19, 1.25), right_cards_turn: [0, 50, 0] }), BACK], [1, more(VEIL, { ...cards('right', 17, 1.2), right_cards_turn: [0, 50, 0], root: [1, -4, 3], body: [2, 32, -2], head: [-8, -30, 8] }), IO]], 1.9,
        [[0.03, more(toss('right'), { ...cards('right', 15, 1.1), ...arm('right', [84, 16, 10], 40) }), IN], [0.06, gone(toss('right')), OUT], [0.2, gone(more(toss('right'), { ...arm('right', [80, -30, 0], 8) })), OUT], [0.28, more(cock('left'), { ...none('right'), ...cards('left', 0, 1, 3) }), IO], [0.4, more(cock('left'), { ...none('right'), ...LEFT }), OUT],
            [0.48, more(toss('left'), { ...none('right'), ...LEFT, ...arm('left', [104, 0, 8], 30) }), IN], [0.51, gone(toss('left')), OUT], [0.64, gone(more(toss('left'), { ...arm('left', [80, -30, 0], 8) })), OUT], [0.72, more(cock('right'), { ...none('left'), ...cards('right', 0, 1, 3) }), IO], [0.86, more(cock('right'), { ...none('left'), ...RIGHT }), OUT],
            [0.93, more(toss('right'), { ...RIGHT, ...arm('right', [104, 0, 8], 30) }), IN], [0.96, gone(toss('right')), OUT], [1.2, gone(more(toss('right'), { body: [-22, 36, 0], ...arm('right', [76, -26, 0], 10) })), OUT], [1.55, more(REST, { ...none('right') }), IO], [1.68, more(REST, { ...cards('right', 0, 1.2, 1), right_cards_turn: [0, 200, 0] }), OUT], [1.9, { right_cards_turn: [0, 360, 0] }, IO]]);

    // Bungee Gum: la estira entre las dos manos, para que la veas, y apunta con el dedo. Sale en el tic 0 y tira de ella
    const PLAY = { root: [0, -2, 1], right: [0, 0, 3], left: [0, 0, -4], body: [2, 0, 0], head: [-6, 6, 8], ...arm('right', [40, 35, 44], 93, 'point'), ...arm('left', [40, 35, 44], 93, 'point'), ...none('right'), gum: [1, 0, 1] };
    const WIDE = more(PLAY, { body: [8, 0, 0], head: [2, 6, 10], ...arm('right', [44, -26, 44], 84, 'point'), ...arm('left', [44, -26, 44], 84, 'point'), gum: [1, 5, 1] });
    const POINT = { root: [0, -5, 1], ...LOW, body: [0, 34, 0], head: [2, -32, 8], ...arm('right', [90, -34, 0], 2, 'point'), ...hip('left'), ...none('right'), gum: [1, 0, 1.6], gum_far: [1, 0, 0] };
    const TIP = [5.5, 47.5, -31], shot = (z, sag = 0, fat = 1) => ({ gum: [1, sag, fat], gum_far: [1, 0, 0], gum_to: [4, 44, z] });
    const TUG = { root: [1, -8, 5], right: [0, 0, 9], left: [4, 0, -11], body: [10, -34, 0], head: [2, 32, 0], ...arm('right', [-14, 0, 26], 104, 'fist'), ...arm('left', [70, 0, 10], 20, 'open'), ...none('right') };
    J.attack(m, 'bungee_gum', 17, [[0.22, PLAY, IO], [0.5, WIDE, BACK], [0.62, more(WIDE, { head: [2, 6, 12], gum: [1, 8, 1] }), IO], [0.84, more(POINT, { gum_to: TIP }), OUT], [1, more(POINT, { root: [0, -5, 2], gum_to: [TIP[0], TIP[1], TIP[2] - 3], gum: [1, 0, 2] }), IO]], 1.2,
        [[0.05, more(POINT, { root: [0, -5, -2], body: [-6, 38, 0], ...arm('right', [92, -38, 0], 0, 'point'), ...shot(-200, 0, 1.4) }), IN], [0.1, more(POINT, { root: [0, -5, -2], body: [-6, 38, 0], ...arm('right', [92, -38, 0], 0, 'point'), ...shot(-230, 6, 1.4) })], [0.22, more(TUG, shot(-120)), OUT], [0.35, more(TUG, { root: [1, -9, 6], ...shot(-46, 4) }), IO], [0.45, more(TUG, { ...shot(-20, 0), gum: [0, 0, 1] }), IN],
            [0.8, more(REST, { ...none('right'), head: [4, 4, 12] }), IO], [0.95, more(REST, { ...cards('right', 0, 1.2, 1), right_cards_turn: [0, 200, 0] }), OUT], [1.2, { right_cards_turn: [0, 360, 0] }, IO]]);
    // Si te ha enganchado, el puñetazo que te espera: sale de donde acaba el tirón. Vale para las dos gomas
    const LOAD = { root: [1, -9, 5], right: [0, 0, 9], left: [4, 0, -11], body: [4, 40, 0], head: [2, -36, 6], ...arm('left', [-34, 0, 26], 104, 'fist'), ...arm('right', [62, 10, 8], 40, 'open'), ...none('right') };
    const PUNCH = { root: [0, -7, -7], right: [-26, 2, 13], left: [0, 0, -14], body: [-14, -42, 0], head: [10, 36, 0], ...arm('left', [92, 4, 0], 2, 'fist'), ...arm('right', [-30, 0, 24], 90, 'fist'), ...none('right') };
    go('wind_gum_punch', 0.65, 'hold', [0, TUG], [0.4, LOAD, IO], [0.65, more(LOAD, { root: [1, -10, 6], body: [6, 46, 0], head: [2, -42, 8] })]);
    go('hit_gum_punch', 0.8, false, [0, more(LOAD, { root: [1, -10, 6], body: [6, 46, 0], head: [2, -42, 8] })], [0.05, PUNCH, IN], [0.12, more(PUNCH, { root: [0, -7.5, -8], body: [-16, -48, 0], head: [12, 42, 0] }), OUT], [0.3, more(PUNCH, { root: [0, -7, -7] })], [0.8, {}, IO]);

    // Amago: te enseña una mano en alto, con su carta y su sonrisa, y en la otra, a su espalda, tiene la baraja abierta. Se puede ver, si te pones detrás
    const LIE = { root: [0, -3, 0], right: [0, 0, 5], left: [0, 0, -6], body: [4, 20, 0], head: [0, -18, 6], ...arm('right', [150, 0, 16], 20), ...hold('right'), ...arm('left', [-115, 32, -91], 92), ...hold('left') };
    const LEAN = more(LIE, { root: [0, -6, -3], body: [-10, 26, 0], head: [12, -24, 10], ...arm('right', [138, 0, 24], 60), ...hold('right') });
    J.attack(m, 'feint', 24, [[0.28, more(LIE, cards('left', 0, 1, 1)), OUT], [0.36, more(LIE, { ...cards('left', 0, 1, 5), right_cards_turn: [0, 60, 0] })], [0.5, more(LIE, { ...cards('left', 16), right_cards_turn: [0, 180, 0], head: [0, -18, -4], ...arm('right', [150, 0, 24], 26), ...hold('right') }), IO], [0.68, more(LIE, { ...cards('left', 16), right_cards_turn: [0, 360, 0], head: [2, -18, 8] }), IO], [0.9, more(LEAN, { ...cards('left', 16), right_cards_turn: [0, 360, 0] }), IO], [1, more(LEAN, { root: [0, -7, -4], ...cards('left', 16), right_cards_turn: [0, 360, 0] })]], 1,
        [[0.05, { root: [0, -10, -6], right: [-24, 2, 12], left: [0, 0, -14], body: [-34, 22, 0], head: [26, -18, 0], ...arm('right', [70, 10, 0], 6), ...hold('right'), ...arm('left', [-40, 0, 40], 50), right_cards_turn: [0, 360, 0] }, IN], [0.12, { root: [0, -11, -7], right: [-26, 2, 12], left: [0, 0, -14], body: [-40, 28, 0], head: [30, -22, 0], ...arm('right', [34, 14, 0], 10), ...hold('right'), ...arm('left', [-44, 0, 44], 50), right_cards_turn: [0, 360, 0] }, OUT], [0.4, { root: [0, -10, -6], right: [-24, 2, 12], left: [0, 0, -14], body: [-36, 26, 0], head: [28, -20, 4], ...arm('right', [34, 14, 0], 14), ...hold('right'), ...arm('left', [-36, 0, 40], 50), right_cards_turn: [0, 360, 0] }], [1, { right_cards_turn: [0, 360, 0] }, IO]]);
    // La otra salida, la del engaño: el golpe va hacia atrás, con la baraja escondida, y él da la vuelta entera detrás de ella
    const LAST = more(LEAN, { root: [0, -7, -4], ...cards('left', 16), right_cards_turn: [0, 360, 0] }), BEHIND = { root: [0, -7, 2], right: [0, 0, 4], left: [0, 0, -6], body: [-6, 30, 0], head: [6, 40, 8], ...arm('left', [-134, -13, -128], 14), ...hold('left'), ...arm('right', [60, 0, 40], 40), ...hold('right'), ...cards('left', 18, 1.1), right_cards_turn: [0, 360, 0] };
    go('hit_feint_back', 1.1, false, [0, LAST], [0.05, more(BEHIND, { spin: [0, 70, 0] }), IN], [0.14, more(BEHIND, { spin: [0, 200, 0], body: [-10, 10, 0] }), OUT], [0.3, more(BEHIND, { spin: [0, 290, 0], body: [-6, 0, 0], ...arm('left', [-145, 6, -76], 40), ...hold('left') }), OUT], [0.5, more(BEHIND, { spin: [0, 350, 0], body: [0, 10, 0], head: [2, -10, 8], ...cards('left', 0, 1, 5), ...arm('left', [-110, 40, -50], 80), ...hold('left') }), OUT], [0.56, { spin: [0, 356, 0], head: [2, -10, 8], ...cards('left', 0, 1, 1), ...arm('left', [-100, 46, -40], 100), ...hold('left'), right_cards_turn: [0, 360, 0] }, IO], [1.1, { spin: [0, 360, 0], right_cards_turn: [0, 360, 0] }, IO]);

    // Goma escondida: mira la carta, que la goma va por detrás. La izquierda hace el número; la derecha, a la espalda, deja caer un hilo hasta el suelo
    const DECOY = { root: [-1, -2, 0], right: [0, 0, 3], left: [0, 0, -4], body: [4, -24, 0], head: [8, 18, -8], ...arm('left', [128, 0, 14], 40), ...hold('left'), ...arm('right', [-115, 32, -91], 92, 'point'), ...none('right') };
    const DRIP = [2, 1, 13], CALL = { root: [0, -3, 1], right: [0, 0, 4], left: [0, 0, -6], body: [2, 26, 0], head: [2, -24, 8], ...arm('right', [66, -26, 4], 26, 'point'), right_hand: [0, -90, 0], ...hip('left'), ...none('right') };
    J.attack(m, 'hidden_gum', 12, [[0.45, more(DECOY, { ...cards('left', 0, 1.2, 1), left_cards_turn: [0, 120, 0], gum_far: [1, 0, 0], gum_to: [4, 34, 11] }), OUT], [0.8, more(DECOY, { ...cards('left', 0, 1.1, 1), left_cards_turn: [0, 360, 0], head: [8, 18, -2], gum: [1, 0, 0.8], gum_far: [1, 0, 0], gum_to: [3, 14, 13] }), IO], [1, more(DECOY, { ...one('left'), left_cards_turn: [0, 360, 0], gum: [1, 0, 0.7], gum_far: [1, 0, 0], gum_to: DRIP }), IN]], 2.9,
        [[0.08, more(DECOY, { ...one('left'), left_cards_turn: [0, 360, 0], right_forearm: [84, 0, 0], gum: [0, 0, 0.6], gum_far: [1, 0, 0], gum_to: DRIP }), OUT], [0.2, more(DECOY, { ...cards('left', 0, 1.2, 1), left_cards_turn: [0, 500, 0], head: [6, 14, 4] }), IO], [0.28, more(DECOY, { ...none('left'), left_cards_turn: [0, 720, 0] }), OUT], [0.6, CALL, IO],
            ...[0.95, 1.3, 1.65, 2].flatMap((t, i) => [[t - 0.12, more(CALL, { right_index: [0, 0, -52], head: [2, -24, i % 2 ? 4 : 10] }), IO], [t, more(CALL, { head: [3, -24, i % 2 ? 4 : 10] }), IO]]), [2.4, more(REST, { ...none('right'), head: [4, 4, 12] }), IO], [2.55, more(REST, { ...cards('right', 0, 1.2, 1), right_cards_turn: [0, 200, 0] }), OUT], [2.9, { right_cards_turn: [0, 360, 0] }, IO]]);
    // Cuando la pisas: encoge el dedo y vienes. Acaba donde empieza el puñetazo
    go('hit_snap', 0.3, 'hold', [0, CALL], [0.06, more(CALL, { root: [0, -5, -2], ...arm('right', [86, -26, 0], 6, 'point'), ...shot(-150, 0, 1.2) }), OUT], [0.18, more(TUG, shot(-90)), OUT], [0.3, more(TUG, { ...shot(-30), gum: [0, 0, 1] }), IN]);

    // Sin prisa: por cada golpe, una embestida a ras de suelo y luego el golpe. El segundo acaba con él arreglándose el pelo: es la espera. El último, una patada
    const CROUCH = { root: [0, -13, 1], right: [0, 0, 9], left: [0, 0, -9], body: [-30, 0, 0], head: [28, 0, 10], ...arm('right', [-30, 0, 30], 40, 'claw'), ...arm('left', [-30, 0, 30], 40, 'claw'), ...none('right') };
    const DASH = { root: [0, -13, -4], right: [-30, 5, 19], left: [6, 1, -12], body: [-48, 0, 0], head: [44, 0, 6], ...arm('right', [-56, 0, 24], 14, 'claw'), ...arm('left', [-56, 0, 24], 14, 'claw'), ...none('right') };
    J.attack(m, 'combo', 8, [[1, CROUCH, OUT]], 0.95, [], 'hold', { hit: () => go('hit_combo', 0.95, 'hold', [0, CROUCH], [0.12, DASH, OUT], [0.5, more(DASH, { root: [0, -13.6, -4], body: [-50, 4, 0], head: [46, -4, 8] }), IO], [0.95, more(DASH, { root: [0, -13, -4], body: [-48, -6, 0], head: [44, 6, 4] }), IO]) });
    const RAKE = n => ({ root: [0, -7, -5], right: [-16, 1, 10], left: [0, 0, -13], body: side(n, [-8, 38, 0]), head: side(n, [10, -32, 0]), ...arm(n, [104, 30, 0], 14, 'claw'), ...arm(n === 'right' ? 'left' : 'right', [-36, 0, 30], 40, 'claw'), ...none('right') });
    const UNDER = n => more(RAKE(n), { root: [0, -11, -4], body: side(n, [-34, -20, 0]), head: side(n, [30, 16, 0]), ...arm(n, [10, 0, 24], 16, 'claw') });
    go('hit_combo_1', 0.6, false, [0, UNDER('right')], [0.05, RAKE('right'), IN], [0.14, more(RAKE('right'), { body: [2, 50, 0], ...arm('right', [150, 20, 0], 24, 'claw') }), OUT], [0.3, more(RAKE('right'), { root: [0, -8, -3], body: [0, 44, 0], ...arm('right', [120, 24, 0], 50, 'claw') }), IO], [0.6, {}, IO]);
    const PREEN = { root: [1.3, -1.4, 0], right: [0, 0, 1], left: [0, 0, -2.6], body: [6, 4, -4], head: [8, -14, 8], ...arm('right', [114, -47, 36], 74), ...hip('left'), ...none('right') };
    go('hit_combo_2', 1.1, false, [0, UNDER('left')], [0.05, RAKE('left'), IN], [0.12, more(RAKE('left'), { body: [2, -50, 0], ...arm('left', [150, 20, 0], 24, 'claw') }), OUT], [0.26, more(PREEN, { ...arm('left', [30, 0, 30], 80) }), OUT], [0.42, PREEN, IO], [0.64, more(PREEN, { head: [14, -8, 12], ...arm('right', [124, -44, 30], 62) }), IO], [1.1, {}, IO]);
    const KICK = { root: [0, -1, 3], right: [30, 40, -25], left: [0, 0, -1], body: [26, 16, 0], head: [-20, -12, 6], ...arm('right', [-20, 0, 50], 30), ...arm('left', [40, 0, 40], 50), ...none('right') };
    go('hit_combo_3', 0.95, false, [0, more(KICK, { root: [0, -8, 0], right: [-20, 8, 8], body: [-20, -20, 0], head: [16, 18, 0] })], [0.05, KICK, IN], [0.15, more(KICK, { root: [0, 0, 3], right: [34, 43, -23], body: [30, 20, 0] }), OUT], [0.3, more(KICK, { right: [20, 26, -20], body: [18, 12, 0] }), IO], [0.46, { root: [0, -6, -3], right: [0, 0, -12], left: [-10, 1, 8], body: [-8, 10, 0], head: [8, -8, 6], ...arm('right', [-10, 0, 34], 40), ...arm('left', [30, 0, 30], 50), ...none('right') }, IN], [0.95, {}, IO]);

    // ── Gestos suyos ──
    // Golpe corto: una estocada con la carta
    go('attack', 0.6, false, [0, {}], [0.08, { root: [1, -2, 2], body: [2, -24, 0], head: [0, 20, 4], ...arm('right', [30, -10, 30], 118), ...hold('right') }, OUT], [0.15, { root: [0, -4, -5], left: [0, 0, -10], right: [-12, 1, 8], body: [-10, 34, 0], head: [8, -28, 0], ...arm('right', [92, 4, 0], 4), ...hold('right') }, IN], [0.28, { root: [0, -4, -5], left: [0, 0, -10], right: [-12, 1, 8], body: [-11, 38, 0], head: [8, -32, 4], ...arm('right', [90, 10, 0], 8), ...hold('right') }, OUT], [0.6, {}, IO]);
    // A mitad de combate: se tapa la cara, le tiembla todo de gusto, y en el tic 12 abre los brazos con las dos barajas
    const SHAKE = { root: [0, -6, 2], right: [0, 0, 4], left: [0, 0, -4], body: [-26, 0, 0], head: [-14, 0, 6], ...arm('right', [74, 25, 38], 105, 'claw'), ...arm('left', [89, 51, 84], 101, 'claw'), ...none('right') }, GLEE = { root: [0, -3, 0], right: [0, 0, 5], left: [0, 0, -5], body: [18, 0, 0], head: [20, 0, 8], jaw: [-11, 0, 0], ...arm('right', [25, -56, 60], 79), ...hold('right'), ...arm('left', [25, -56, 60], 79), ...hold('left'), ...cards('right', 17, 1.2), ...cards('left', 17, 1.2), right_cards_turn: [0, 70, 0], left_cards_turn: [0, -70, 0] };
    go('phase2', 1.7, false, [0, {}], [0.3, SHAKE, IO], ...[0.36, 0.42, 0.48, 0.54].map((t, i) => [t, more(SHAKE, { root: [i % 2 ? 0.4 : -0.4, -6.4 - i * 0.5, 2], body: [-27 - i, i % 2 ? 2 : -2, 0], head: [-15, 0, i % 2 ? 9 : 4] })]), [0.6, GLEE, BACK], ...[0.72, 0.84, 0.96, 1.08].map((t, i) => [t, more(GLEE, { body: [18 + (i % 2 ? 2 : -1), 0, 0], head: [20 + (i % 2 ? 3 : -2), 0, i % 2 ? 4 : 10] }), IO]), [1.3, more(REST, { ...cards('right', 0, 1, 5), ...cards('left', 0, 1, 5), body: [6, 4, 0], ...arm('left', [40, -10, 30], 70), ...hold('left') }), IO], [1.36, more(REST, { ...arm('left', [30, -10, 30], 74), ...hold('left') }), IO], [1.7, {}, IO]);
    // Lanzar: la goma entre las manos, que estira y suelta
    go('cast', 1, false, [0, {}], [0.22, PLAY, IO], [0.5, more(WIDE, { gum: [1, 3, 1.2] }), BACK], [0.68, more(WIDE, { head: [2, 6, 14], gum: [1, 8, 1.2] }), IO], [0.76, more(PLAY, { gum: [1, 0, 1.6] }), IN], [0.8, more(PLAY, { gum: [0, 0, 1] }), OUT], [1, {}, IO]);
    // Saludar: la mano vacía, la vuelve, y hay una carta; la abre en cinco y te ofrece una
    const OFFER = { root: [0.6, -2, -1], left: [0, 0, -5], body: [-6, 18, -3], head: [8, -16, 10], ...arm('right', [58, 9, 26], 96), ...hold('right') };
    go('greet', 1.6, false, [0, {}], [0.2, more(REST, { ...none('right'), ...arm('right', [50, -20, 30], 100, 'open'), right_hand: [0, 90, 0] }), IO], [0.38, more(REST, { ...cards('right', 0, 1.2, 1), ...arm('right', [54, -10, 26], 108), ...hold('right'), right_cards_turn: [0, 180, 0] }), BACK], [0.5, more(OFFER, { ...cards('right', 0, 1, 5), right_cards_turn: [0, 360, 0] }), IO], [0.72, more(OFFER, { ...cards('right', 17, 1.1), right_cards_turn: [0, 360, 0] }), BACK], [1.12, more(OFFER, { ...cards('right', 17, 1.1), right_cards_turn: [0, 360, 0], head: [10, -16, 13] })], [1.3, more(REST, { ...cards('right', 0, 1, 5), right_cards_turn: [0, 360, 0] }), IO], [1.34, { right_cards_turn: [0, 360, 0] }], [1.6, { right_cards_turn: [0, 360, 0] }, IO]);
    // Sentarse: en el suelo, haciendo un castillo de naipes. Pone la de arriba, la mira y se la vuelve a llevar
    const SIT = { root: [0, -31, 3], right: [0, 0, -16], left: [0, 0, -23], body: [-4, 14, 0], head: [-14, -30, 4], ...arm('left', [54, 0, 14], 34, 'limp'), tower: [1, 0, 0], scarf_back: [-76, 0, 0], right_tie: [70, 0, 0], left_tie: [70, 0, 0] }, REACH = more(SIT, { ...arm('right', [17, -9, 81], 75), ...hold('right') }), BY = more(SIT, { ...arm('right', [40, 6, 26], 118), ...hold('right'), head: [-6, -16, 8] });
    go('sit', 6, true, [0, BY], [1.3, more(BY, { head: [-12, -28, 4] }), IO], [2.1, REACH, IO], [2.3, more(REACH, { root: [0, -31, 3], right_forearm: [71, 0, 0] }), IO], [2.36, more(REACH, { ...none('right'), tower: [1, 1, 0] })], [2.9, more(BY, { ...none('right'), tower: [1, 1, 0], head: [-14, -30, 12] }), IO], [4.2, more(BY, { ...none('right'), tower: [1, 1, 0], head: [-10, -30, -2], right_forearm: [112, 0, 0] }), IO], [4.8, more(REACH, { ...none('right'), tower: [1, 1, 0] }), IO], [4.86, REACH], [6, BY, IO]);

    // Los nombres comunes, por si el código los pide sin mirar qué ataque es: a cada uno, el suyo que más se parezca
    for (const [pose, own] of [['jab', 'hisoka_strike'], ['throw', 'card_fan'], ['slam', 'feint'], ['crouch', 'combo'], ['gather', 'feint'], ['aim', 'bungee_gum']]) J.copy(m, 'wind_' + pose, 'wind_' + own);
    for (const [name, own] of [['hit_throw', 'attack'], ['hit_slam', 'hit_feint'], ['hit_release', 'hit_feint'], ['hit_aim', 'hit_bungee_gum'], ['hit_jab', 'hit_combo_1']]) if (m.animations[name]) J.copy(m, name, own);
};
