// Cómo se mueve la Arteria Carmesí: sin prisa y sin gastar un gesto. Las que trabajan son las cintas, que van a su aire (tela.js): con una te alcanza y con las dos te hace un torniquete.
// Cómo se escribe una postura, en jefe.js; las manos van a su sitio con reach.
'use strict';
const { wave } = require('./taller'), { at } = require('./patas'), d = require('./donde');
const { more, grip, of, reach } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack', NONE = [0, 0, 0];

module.exports = (m, { chains }) => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const T = require('./tela').of(m, { floor: 0.3 });
    for (const [names, tip, o] of chains) T.hang(names, { tip, ...o });
    for (const [n, k] of [['right', 1], ['left', -1]]) { T.solid(n + '_leg', [2.9 * k, 38, 0], [3.1 * k, 22, -0.4], 4, 4); T.solid(n + '_shin', [3.1 * k, 22, -0.4], [3.3 * k, 6.6, 1.2], 4, 2.8); T.solid(n + '_foot', [3.3 * k, 5.4, 2.4], [4 * k, 1.4, -8], 2.4, 1.6); }
    T.solid('chest', [0, 51, 0], [0, 43, 0], 6, 4.4);

    const to = (n, spot, how, o) => ({ ...reach(m, n, spot, o), ...grip(n, how) }), still = p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, { rotation: [[0, v]] }])), once = v => [[0, v]];
    // hat: [0 en la cabeza, 1 donde diga hat_at]. hat_turn: cómo queda allí
    const OWN = { ...T.own, hat: NONE, hat_at: [0, 0, 0], hat_turn: NONE };
    const dress = (out, times, info) => {
        const hat = out.hat, spot = out.hat_at, turn = out.hat_turn; delete out.hat; delete out.hat_at; delete out.hat_turn;
        if (hat && hat.some(k => k[1][0])) { const all = times.map(t => { const w = at(hat, t)[0], p = d.put(m, out, t, 'hat', at(spot, t), at(turn, t)); return [t, p.position.map(v => v * w), p.rotation.map(v => v * w)]; }); out.hat = { position: all.map(([t, p]) => [t, p]), rotation: all.map(([t, , r]) => [t, r]) }; }
        T.take(out, info);
    };

    // ── En reposo: un codo apoyado en la otra mano, y en los dedos, la punta de una cinta ──
    const CUP = to('left', [1.4, 41.6, -7.4], 'limp', { point: [1, 0.15, -0.1], palm: [0, 0.8, 0.6], pole: [-1, -0.9, 0.2] }), CHIN = (x = 0, y = 0) => to('right', [12 + x, 47.4 + y, -10], 'pinch', { point: [-0.1, 1, -0.25], palm: [-0.9, 0, 0.5], pole: [0.7, -1, 0.1] });
    const REST = { root: [-0.9, -0.5, 0], right: [0, 0, 1], left: [0, 0, -2.4], body: [3, 6, -2], head: [-2, -8, 5], ...CUP, ...CHIN() };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: OWN, dress, toe: 10, heel: 4 }), go = (...a) => J.go(m, ...a);
    const lib = require('./gestos_jefe')(J, m, {}); delete m.animations.phase2; // no tiene segunda fase

    // Gira la mano, mira a un lado, y vuelve a ti por debajo del ala
    const look = [[0, {}], [1.2, { body: [4.2, 6, -2], ...CHIN(0.6, 0.5) }, IO], [1.9, { head: [-3, -24, 2], body: [3, 3, -2], ...CHIN(0.2, 0.2) }, IO], [2.9, { head: [-2, -26, 2], body: [4.2, 3, -2], ...CHIN(-0.4, 0.6) }, IO], [3.5, { head: [-7, -4, 8], body: [3, 6, -2], ...CHIN(0, 0) }, IO], [4.3, { head: [-6, -5, 8], body: [4, 6, -2], ...CHIN(0.5, 0.4) }, IO], [5, {}, IO]];
    go('idle', 5, true, ...look);
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);

    // ── Andar: un pie delante del otro, la cadera de lado a lado y una mano en la cintura ──
    const W = 1.1, HIP = to('left', [-8.6, 41.2, -2.6], 'fist', { point: [1, -0.3, -0.5], palm: [0.3, 0, 1], pole: [-1, 0, 0.7] });
    J.act(m, 'walk', W, true, { root: wave(W, [1.3, 0, 0], { base: [0, -1, 0], phase: 0.02 }).map(([t, v]) => [t, [v[0], v[1] + 0.5 * Math.cos(4 * Math.PI * t / W), v[2]]]), right: J.step(W, 8.4, 0, { lift: 3 }), left: J.step(W, 8.4, 0.5, { lift: 3 }), body: { rotation: wave(W, [0, 5, 2.4], { base: [3, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0, -4.4, -2], { base: [-5, 0, 2], phase: -0.22 }) },
        right_arm: { rotation: wave(W, [17, 0, 0], { base: [0, 0, 11], phase: 0.25 }) }, right_forearm: { rotation: wave(W, [6, 0, 0], { base: [14, 0, 0], phase: 0.3 }) }, right_hand: { rotation: once(NONE) }, ...still(grip('right', 'limp')), ...still(HIP), air: once([0, 20, 110]) });

    // ── Los golpes ──
    // Un latigazo con la cinta derecha: por encima del hombro y recta a ti. Pega en el tic 3
    const COCK = to('right', [13, 55, 2], 'fist', { point: [0.2, 1, 0.4], palm: [-0.6, 0, -1], pole: [1, 0, 0.6] }), THROW = to('right', [5, 47.6, -16.6], 'point', { point: [-0.1, -0.1, -1], palm: [-0.2, -1, 0.1], pole: [1, -0.7, 0] }), PULL = to('right', [11, 44, -6], 'fist', { point: [0, 0.2, -1], palm: [-1, 0, 0], pole: [1, -0.4, 0.8] });
    const SWEEP = to('left', [-11.6, 40, 4], 'open', { point: [-0.6, -0.7, 0.5], palm: [0.4, -0.3, 0.6], pole: [-1, 0, 0.6] }), AIM = { right_ribbon_to: [1, 42, -80] };
    go('attack', 0.6, false, [0, AIM], [0.08, { root: [0, -1, 1.4], right: [0, 0, 3], left: [0, 0, -4], body: [7, -24, 0], head: [-4, 20, 2], ...COCK, ...SWEEP, ...AIM }, OUT], [0.115, { root: [0, -1.9, -1], right: [0, 0, 4], left: [0, 0, -5], body: [-2, 4, 0], head: [1, -2, 2], ...to('right', [11, 54, -12], 'fist', { point: [0, 0.6, -1], palm: [-0.5, -0.6, 0], pole: [1, 0, 0.3] }), ...SWEEP, ...AIM, right_ribbon: [0.7, 0, 0] }, IN], [0.14, { root: [0, -1.6, -2.6], right: [0, 0, 4], left: [0, 0, -6], body: [-10, 24, 0], head: [5, -20, 2], ...THROW, ...SWEEP, ...AIM, right_ribbon: [1, 0, 0] }, IN],
        [0.25, { root: [0, -1.6, -2.6], right: [0, 0, 4], left: [0, 0, -6], body: [-11, 27, 0], head: [5, -22, 2], ...THROW, ...SWEEP, ...AIM, right_ribbon: [1, 0, 0] }], [0.37, { root: [0, -1.4, -0.6], right: [0, 0, 2], left: [0, 0, -4], body: [3, -8, 0], head: [-3, 4, 4], ...PULL, ...SWEEP, ...AIM, right_ribbon: [0, 0, 0] }, OUT], [0.6, AIM, IO]);
    // El torniquete: echa las dos cintas, que te rodean, y da un tirón con las dos manos. Se cierra a la mitad, en el tic 10
    const LOOP = { right_ribbon_to: [0, 45, -32], left_ribbon_to: [0, 45, -32] }, ring = (k, r) => ({ right_ribbon: [0, k, r], left_ribbon: [0, k, r] });
    const both = (x, y, z, how, o = {}) => ({ ...to('right', [x, y, z], how, { point: o.point, palm: o.palm, pole: o.pole || [1, -0.7, 0.3] }), ...to('left', [-x, y, z], how, { point: o.point && [-o.point[0], ...o.point.slice(1)], palm: o.palm && [-o.palm[0], ...o.palm.slice(1)], pole: o.pole ? [-o.pole[0], ...o.pole.slice(1)] : [-1, -0.7, 0.3] }) });
    const CAST = { body: [-5, 0, 0], root: [0, -1.4, -1], right: [0, 0, 2], left: [0, 0, -4], head: [2, 0, 4] }, OFFER = both(4.6, 48, -14.6, 'open', { point: [-0.1, 0.3, -1], palm: [-0.4, -1, 0] }), YANK = both(13.4, 46, -6, 'fist', { point: [0.2, 0.1, -1], palm: [-0.2, -1, 0], pole: [1, -0.2, 0.9] });
    go('cast', 1, false, [0, { ...LOOP, ...ring(0, 8) }], [0.14, { root: [0, -0.4, 1], body: [6, 0, 0], head: [-5, 0, 2], ...both(6, 44, -5, 'fist', { point: [-0.6, 0.8, -0.3], palm: [-0.4, 0, 1] }), ...LOOP, ...ring(0, 8) }, OUT], [0.28, { ...CAST, ...OFFER, ...LOOP, ...ring(1, 10) }, IN], [0.42, { ...CAST, ...OFFER, ...LOOP, ...ring(1, 9.4) }, IO],
        [0.5, { ...CAST, root: [0, -2.6, 1.4], body: [8, 0, 0], head: [-6, 0, 4], ...YANK, ...LOOP, ...ring(1, 3.4) }, IN], [0.66, { ...CAST, root: [0, -2.6, 1.6], body: [9, 0, 0], head: [-8, 0, 6], ...YANK, ...LOOP, ...ring(1, 3) }], [0.78, { root: [0, -1.4, 0.6], body: [5, 0, 0], head: [-6, 0, 6], ...both(10, 42, -6, 'limp', { point: [0, -0.2, -1], palm: [-0.5, -1, 0] }), ...LOOP, ...ring(0, 4) }, OUT], [1, { ...LOOP, ...ring(0, 8) }, IO]);

    // ── El apagón de la subasta: levanta la mano, chasquea los dedos (0,6 s) y se queda con la cara bajo el ala. «Que nadie se mueva» ──
    const SNAP = how => to('right', [14.4, 55.4, -10.4], how, { point: [0.15, 1, -0.2], palm: [-0.5, 0, -0.9], pole: [1, -0.8, 0] });
    go('lights', 2.4, false, [0, {}], [0.4, { root: [0, -0.2, 0], body: [5, -4, 0], head: [2, 2, 4], ...SNAP('pinch'), ...HIP }, OUT], [0.56, { root: [0, -0.2, 0], body: [5, -4, 0], head: [2, 2, 4], ...SNAP('pinch'), ...HIP }], [0.6, { root: [0, -0.8, 0], body: [3, -2, 0], head: [-14, 2, 4], ...SNAP('fist'), ...HIP, air: [0, 900, 0] }, IN], [0.68, { root: [0, -0.8, 0], body: [3, -2, 0], head: [-26, 2, 2], ...SNAP('point'), ...HIP }, OUT],
        [1.3, { root: [0, -0.8, 0], body: [2, -2, 0], head: [-28, 2, 2], ...SNAP('limp'), ...HIP }, IO], [1.7, { root: [0, -0.6, -0.6], body: [-2, 6, 0], head: [-6, -6, 6], jaw: [-8, 0, 0], ...to('right', [8, 43.6, -14], 'open', { point: [0, 0.1, -1], palm: [0, -1, -0.1], pole: [1, -0.4, 0.3] }), ...HIP }, IO], [2, { root: [0, -0.6, -0.6], body: [-2, 6, 0], head: [-6, -6, 6], ...to('right', [8, 41.8, -14], 'open', { point: [0, 0.1, -1], palm: [0, -1, -0.1], pole: [1, -0.4, 0.3] }), ...HIP }, IO], [2.4, {}, IO]);

    // ── Vencida: se le sueltan las cintas, cae de rodillas, con la espalda recta, y se le va el sombrero. Te lo tiende: «solo se lo estás guardando». No muere ──
    const SEAT = { root: [0, -19.4, 0], right: [-164, -2.6, 14.5], left: [-164, -2.6, 14.5] }, FLOOR = { hat: [1, 0, 0], hat_at: [20, 1.9, -25], hat_turn: [3, 34, 0] }, ON = { hat: NONE, hat_at: [3, 50, -12], hat_turn: [-60, 10, -20] };
    const LAPS = { ...to('right', [4, 39.8, -8.8], 'limp', { point: [-0.5, -0.1, -1], palm: [0, -1, 0.2], pole: [1, -0.3, 0.6] }), ...to('left', [-3.4, 41, -8.8], 'limp', { point: [0.5, -0.1, -1], palm: [0, -1, 0.2], pole: [-1, -0.3, 0.6] }) }, HEART = to('left', [-1, 46, -8.4], 'claw', { point: [1, 0.3, 0.1], palm: [0, 0, 1], pole: [-1, -1, 0.2] });
    const DONE = { ...SEAT, body: [-4, 0, 0], head: [-13, 4, 3], ...LAPS, ...FLOOR }, GIVE = { ...SEAT, body: [-5, 4, 0], head: [3, -4, 6], jaw: [-6, 0, 0], ...to('right', [6, 44, -15], 'open', { point: [0, 0, -1], palm: [0, 1, 0], pole: [1, -0.8, 0] }), ...HEART, ...FLOOR };
    go('kneel', 4, true, [0, DONE], [1.3, more(DONE, { body: [-1, 0, 0], head: [-11, 4, 3] }), IO], [2.4, DONE, IO], [3.2, more(DONE, { body: [-2, 0, 0], head: [-8, -6, 4] }), IO], [4, DONE, IO]);
    go('death', 4, 'hold', [0, ON], [0.16, { root: [0, -2, 5], right: [0, 0, 9], left: [0, 0, -2], body: [17, 10, 4], head: [18, -6, 6], jaw: [-16, 0, 0], ...both(15, 50, -3, 'open', { point: [0.7, 0.6, -0.3], palm: [0, 0, -1] }), ...ON, air: [0, 90, 140] }, OUT], [0.5, { root: [0, -9, 2], right: [0, 0, 6], left: [-10, 1, -6], body: [-18, 4, 0], head: [-6, 0, 0], ...HEART, ...to('right', [12, 40, -6], 'claw', {}), ...ON }, IO],
        [0.9, { ...SEAT, body: [-22, 0, 0], head: [-12, 0, 0], jaw: [-6, 0, 0], ...HEART, ...to('right', [9.6, 36.6, -11], 'open', { point: [0, 0.3, -1], palm: [0, -1, 0], pole: [1, -0.2, 0.6] }), ...ON }, IN], [1, { ...SEAT, body: [-24, 0, 0], head: [-20, 0, 0], jaw: [-6, 0, 0], ...HEART, ...to('right', [9.6, 36.6, -11], 'open', { point: [0, 0.3, -1], palm: [0, -1, 0], pole: [1, -0.2, 0.6] }), ...ON }, OUT],
        [1.16, { ...SEAT, body: [-21, 0, 0], head: [-20, 0, 0], ...HEART, ...to('right', [9.6, 36.6, -11], 'open', { point: [0, 0.3, -1], palm: [0, -1, 0], pole: [1, -0.2, 0.6] }), hat: [1, 0, 0], hat_at: [10, 27, -21], hat_turn: [-70, 20, -30] }, IN], [1.3, { ...SEAT, body: [-19, 0, 0], head: [-18, 0, 0], ...HEART, ...to('right', [9.6, 36.6, -11], 'open', { point: [0, 0.3, -1], palm: [0, -1, 0], pole: [1, -0.2, 0.6] }), hat: [1, 0, 0], hat_at: [16, 9.6, -24], hat_turn: [-24, 26, 24] }, IN],
        [1.42, { ...SEAT, body: [-17, 0, 0], head: [-16, 0, 0], ...HEART, ...to('right', [9.6, 37, -11], 'open', { point: [0, 0.3, -1], palm: [0, -1, 0], pole: [1, -0.2, 0.6] }), hat: [1, 0, 0], hat_at: [19, 3.4, -25], hat_turn: [10, 32, -5] }, OUT], [1.6, { ...SEAT, body: [-15, 0, 0], head: [-13, 0, 0], ...HEART, ...to('right', [9.6, 37, -11], 'open', { point: [0, 0.3, -1], palm: [0, -1, 0], pole: [1, -0.2, 0.6] }), ...FLOOR }, IO], [2.2, GIVE, IO], [2.9, more(GIVE, { head: [1, -4, 8] }), IO], [3.2, more(GIVE, grip('right', 'fist')), IO], [4, DONE, IO]);

    // Sentada no se sienta nunca: se arrodilla muy derecha, con la falda alrededor
    const SIT = { ...SEAT, body: [-2, 0, 0], head: [-4, 0, 4], ...LAPS };
    go('sit', 6, true, [0, SIT], [1.6, more(SIT, { body: [0.5, 0, 0], head: [-4, 8, 4] }), IO], [3.1, more(SIT, { head: [-6, 10, 5] }), IO], [4.6, more(SIT, { body: [0.5, 0, 0], head: [-3, -6, 3] }), IO], [6, SIT, IO]);

    // ── Con calma ──
    // Saludar: dos dedos al ala y una inclinación. El sombrero baja un poco más que ella
    const BRIM = (y = 0) => to('right', [14, 56.4 + y, -8.6], 'pinch', { point: [-0.05, 1, -0.1], palm: [-0.9, 0, 0.4], pole: [1, -0.8, 0] });
    go('greet', 1.7, false, [0, {}], [0.42, { body: [3, 4, 0], head: [-2, 2, 2], ...BRIM(), ...HIP }, OUT], [0.8, { root: [0, -1.4, 0], body: [-9, 4, 0], head: [-16, 2, 2], ...BRIM(-0.8), ...HIP }, IO], [1.15, { root: [0, -1, 0], body: [-6, 4, 0], head: [-3, -4, 9], ...BRIM(-0.4), ...HIP }, IO], [1.7, {}, IO]);
    // Hablar: la mano cae con cada frase, como quien baja una maza
    for (const [n, k] of [['right', 1], ['left', -1]]) { const say = (y, how) => to(n, [11 * k, y, -11.4], how, { point: [0.1 * k, 0.5, -1], palm: [-0.3 * k, 1, 0.2], pole: [k, -1, 0.2] }), P = (y, how, b, h) => ({ body: [b, 5 * k, 0], head: [h, -6 * k, 5], jaw: [-8, 0, 0], ...say(y, how) });
        go('talk_' + n, 1.7, false, [0, {}], [0.32, P(48, 'open', 4, -4), OUT], [0.5, P(43.6, 'open', 0, -8), IN], [0.8, P(47, 'limp', 3, -3), IO], [0.98, P(43, 'pinch', -1, -8), IN], [1.25, P(43.6, 'limp', 1, -4), IO], [1.7, {}, IO]); }
    const WIDE = { body: [5, 0, 0], head: [3, 0, 8], jaw: [-8, 0, 0], ...both(14.6, 44.6, -8.6, 'open', { point: [0.6, 0.2, -1], palm: [-0.2, 1, 0.2], pole: [1, -1, 0.4] }) };
    go('talk_both', 1.9, false, [0, {}], [0.42, WIDE, OUT], [0.95, more(WIDE, { head: [1, -8, 10], body: [6, 0, 0] }), IO], [1.2, { body: [-3, 0, 0], head: [-8, 0, 3], jaw: [-5, 0, 0], ...both(4.4, 43, -9.4, 'limp', { point: [-0.9, 0.2, -0.3], palm: [0, 0.2, 1] }) }, IN], [1.9, {}, IO]);

    T.all({ kneel: 'death' });

};
