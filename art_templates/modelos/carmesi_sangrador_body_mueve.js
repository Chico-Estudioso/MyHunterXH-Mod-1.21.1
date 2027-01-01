// Cómo se mueve El Sangrador: con cuidado, como quien lleva cristal encima. Pega con el pie del portasueros y lanza lo que hay en el frasco. Al perder, los seis tubos se le vacían: cada uno vuelve con su dueño.
// Cómo se escribe una postura, en jefe.js; el portasueros se dice con pole (held). Lo suyo: full: [lo llenos que están los tubos, lo lleno que está el frasco grande], de 0 a 1.
'use strict';
const { wave } = require('./taller'), { at } = require('./patas'), d = require('./donde');
const { more, grip, of, hands, held } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', NONE = [0, 0, 0], FOOT = 43.5;

module.exports = (m, { chains, levels }) => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const base = Object.keys(m.animations), T = require('./tela').of(m, { floor: 0.3 });
    for (const [names, tip, o] of chains) T.hang(names, { tip, ...o });
    for (const [n, k] of [['right', 1], ['left', -1]]) { T.solid(n + '_leg', [3 * k, 41, 0], [3.2 * k, 23.6, -0.6], 4, 3.8); T.solid(n + '_shin', [3.2 * k, 23.6, -0.6], [3.4 * k, 7, 1], 3.6, 3.6); T.solid(n + '_foot', [3.4 * k, 4, 3], [4 * k, 2.4, -7], 2.8, 2.2); }

    const { to, both, floor, still, once } = hands(m), POLE = held(m, 'staff', { rest: [14.4, FOOT, -11], to: [0.55, 0, -1] }), FALL = d.shed(m, 'staff'), OWN = { ...T.own, ...POLE.own, ...FALL.own, full: [1, 1, 0] };
    const dress = (out, times, info) => {
        const full = out.full || [[0, OWN.full]]; delete out.full;
        POLE.dress(out, times); FALL.dress(out, times);
        // Lo que hay dentro se mece, cada tubo a su aire; y si se vacían, uno detrás de otro
        const L = info.length, moves = info.loop === true || L > 0.3, lap = n => 2 * Math.PI * n / L;
        levels.forEach((b, i) => { out[b] = { scale: times.map(t => { const v = at(full, Math.max(0, t - (full.length > 1 ? i * 0.16 * Math.min(1, (L - t) / 0.4) : 0)))[0], sway = moves ? 0.03 * Math.sin(lap(Math.max(1, Math.round(L * 0.6))) * t + i * 1.9) : 0; return [t, [1, Math.max(0.03, v * (1 + sway)), 1]]; }) }; });
        out.lamp_level = { scale: times.map(t => [t, [1, 1, Math.max(0.03, at(full, t)[1] * (0.97 + (moves ? 0.05 * Math.sin(lap(Math.max(1, Math.round(L * 0.9))) * t) : 0)))]]) };
        T.take(out, info);
    };

    // ── En reposo: apoyado en el portasueros y con la otra mano en alto, como quien ya se ha puesto los guantes y no quiere tocar nada ──
    const CLEAN = (x = 0, y = 0, how = 'limp') => to('left', [-10.6 + x, 48.6 + y, -10.4], how, { point: [0.15, 1, -0.3], palm: [0.9, 0, -0.6], pole: [-1, -1, 0.1] });
    const REST = { root: [0.8, -1.4, 0.6], right: [0, 0, 3.4], left: [0, 0, -3.6], body: [-13, 7, 0], head: [7, -9, 5], ...grip('right', 'fist'), ...CLEAN() };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: OWN, dress, toe: 10.6, heel: 4.6 }), go = (...a) => J.go(m, ...a);
    const lib = require('./gestos_jefe')(J, m, {}); delete m.animations.phase2; // no tiene segunda fase
    const pole = (x, y, z, up = [0, 1, 0], face = [0.55, 0, -1]) => ({ pole: [x, y, z], pole_up: up, pole_to: face }), two = (along, face = [1, 0, -0.6]) => ({ pole_two: [1, along, 0], pole_two_to: face, ...grip('left', 'fist') });

    // Respira, mira por encima del hombro si están todos, los cuenta con los dedos y le da un toque al portasueros, que se queda meciéndose
    const COUNT = { body: [-9, 15, 0], head: [10, 38, -8] };
    go('idle', 6, true, [0, {}], [1.1, { root: [0.8, -1, 0.6], body: [-11, 7, 0], ...CLEAN(0.2, 0.7) }, IO], [1.7, { ...COUNT, ...CLEAN(0.4, 1, 'fist') }, IO], [2.1, { ...COUNT, ...CLEAN(0.4, 1.6, 'point') }, OUT], [2.5, { ...COUNT, head: [16, 46, -10], ...CLEAN(0.4, 1, 'point') }, IO], [2.9, { ...COUNT, head: [16, 46, -10], ...CLEAN(0.4, 1.6) }, OUT], [3.5, { body: [-12, 7, 0], head: [8, -9, 5], ...CLEAN() }, IO],
        [3.9, { head: [14, -26, 8], ...CLEAN(0, 0.4) }, IO], [4.1, { head: [14, -26, 8], ...pole(14.4, FOOT, -11, [0.03, 1, -0.05]) }, OUT], [4.25, { head: [14, -26, 8], ...CLEAN(0, 0.4) }, IO], [5.1, { root: [0.8, -1.1, 0.6], body: [-12, 7, 0], head: [12, -24, 8], ...CLEAN(0.1, 0.5) }, IO], [6, {}, IO]);
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);

    // ── Andar: deprisa, echado hacia delante y con el portasueros en el aire, para que el frasco vaya por delante sin dar golpes ──
    const W = 0.6, steps = Array.from({ length: 13 }, (_, i) => i / 12), bob = u => Math.cos(4 * Math.PI * (u - 0.3));
    J.act(m, 'walk', W, true, { root: steps.map(u => [u * W, [0, -3.4 + 0.9 * Math.cos(4 * Math.PI * (u - 0.22)), 0]]), right: J.step(W, 15, 0, { lift: 5, on: 0.46, push: 30 }), left: J.step(W, 15, 0.5, { lift: 5, on: 0.46, push: 30 }), body: { rotation: wave(W, [0, 6, 2], { base: [-24, 3, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0, -5, -1.6], { base: [18, -4, 2], phase: -0.22 }) },
        pole: steps.map(u => [u * W, [12.6, 39 + bob(u) * 0.9, -8.6 - 1.6 * Math.cos(2 * Math.PI * (u + 0.25))]]), pole_up: steps.map(u => [u * W, [0.08, 0.78, -0.62 - 0.02 * bob(u - 0.1)]]), pole_to: once([0.34, -0.6, -0.8]), ...still(grip('right', 'fist')), left_arm: { rotation: wave(W, [26, 0, 0], { base: [4, 0, -12], phase: 0.25 }) }, left_forearm: { rotation: wave(W, [12, 0, 0], { base: [44, 0, 0], phase: 0.3 }) }, left_hand: { rotation: once(NONE) }, ...still(grip('left', 'limp')), air: once([0, 20, 200]) });

    // ── Los golpes ──
    // Con el pie del portasueros, a dos manos y de abajo arriba. Pega en el tic 3
    const JAB = { root: [0, -4, -3], right: [0, 0, 6], left: [0, 0, -9], body: [-14, -22, 0], head: [10, 20, 0], ...pole(6.4, 43, -16.4, [0.16, 0.62, 0.8], [0.6, 0.5, -0.9]), ...two(-15, [1, 0.2, -0.3]) };
    go('attack', 0.6, false, [0, {}], [0.07, { root: [0, -3, 2.4], right: [0, 0, 6], left: [0, 0, -5], body: [-8, 20, 0], head: [5, -18, 2], ...pole(12, 46, -12, [0.06, 0.9, -0.42], [0.6, 0, -1]), ...two(-12) }, OUT], [0.14, JAB, IN], [0.25, { ...JAB, body: [-15, -25, 0], ...pole(6.2, 43.6, -16.8, [0.17, 0.56, 0.84], [0.6, 0.5, -0.9]) }, OUT], [0.4, { root: [0, -2.4, -0.4], right: [0, 0, 4], left: [0, 0, -6], body: [-12, 0, 0], head: [7, -3, 3], ...pole(12, 46, -12.6, [0.05, 1, 0.16]), ...two(-10) }, IO], [0.6, {}, IO]);
    // Lo que hay en el frasco: lo echa atrás, que se llene, y lo lanza con todo el portasueros. Sale a la mitad, en el tic 10
    const BACKW = { root: [0, -3, 4], right: [0, 0, 8], left: [0, 0, -6], body: [3, 26, 0], head: [-3, -24, 4], ...pole(15, 49, 2, [0.16, 0.9, 0.5], [0.4, 0, -1]), ...to('left', [-4, 49, -14], 'open', { point: [0.1, 0.9, -0.6], palm: [0.3, -0.5, -1], pole: [-1, -0.8, 0] }) };
    const THROW = { root: [0, -5, -4], right: [-12, 1, 9], left: [0, 0, -11], body: [-24, -16, 0], head: [18, 12, 2], ...pole(9, 48, -18, [-0.1, 0.62, -0.8], [0.2, -0.6, -0.9]), ...to('left', [-13, 44, 3], 'claw', { point: [-0.5, -0.2, 0.8], palm: [0.3, -1, 0], pole: [-1, 0.2, 0.7] }) };
    go('cast', 1, false, [0, {}], [0.2, { ...BACKW, root: [0, -2.4, 2.6], full: [1, 1.04, 0] }, OUT], [0.4, { ...BACKW, body: [5, 29, 0], full: [1, 1.1, 0] }, IO], [0.5, { ...THROW, full: [1, 0.5, 0] }, IN], [0.66, { ...THROW, body: [-26, -18, 0], full: [1, 0.35, 0] }, OUT], [1, { full: [1, 1, 0] }, IO]);

    // ── Cuando le rompen una máquina: le duele como si fuera suya ──
    const WINCE = { root: [-1, -4.4, 3], right: [0, 0, 5], left: [0, 0, -3], body: [-26, 24, 8], head: [4, 20, -14], ...pole(14, FOOT - 0.4, -10, [0.04, 1, 0.1]), ...to('left', [-3.4, 52, -10], 'claw', { point: [0.7, 0.8, 0.2], palm: [0.2, 0, 1], pole: [-1, -1, 0] }) };
    go('broken', 0.9, false, [0, {}], [0.1, { ...WINCE, full: [1, 0.62, 0] }, OUT], [0.2, more(WINCE, { root: [1, -4.4, 3], body: [-24, 20, 4], full: [1, 0.7, 0] }), IO], [0.3, more(WINCE, { root: [-0.6, -4.2, 2.6], body: [-25, 22, 7], full: [1, 0.66, 0] }), IO], [0.55, { root: [0, -3, 1], body: [-16, -14, 0], head: [6, -26, 6], jaw: [-8, 0, 0], ...CLEAN(3, -2, 'claw'), full: [1, 0.8, 0] }, IO], [0.9, { full: [1, 1, 0] }, IO]);
    // Y la última: el frasco se apaga, lo sacude, y tira de los tubos que lleva a la espalda
    const LOOK = { root: [0.8, -1, 2], body: [0, 4, 0], head: [22, -28, 10], jaw: [-8, 0, 0], ...CLEAN(3, 1, 'open') }, UP = { root: [0, -0.6, 1], body: [2, 4, 0], head: [6, -10, 4], ...pole(11, 54, -12, [0, 1, 0]), ...two(-13) }, SLAM = { root: [0, -7, -1], right: [0, 0, 5], left: [0, 0, -5], body: [-24, 2, 0], head: [20, -4, 2], ...pole(11, FOOT, -13, [0, 1, 0]), ...two(-13) };
    go('alone', 1.9, false, [0, {}], [0.25, { ...LOOK, full: [1, 0.3, 0] }, OUT], [0.5, { ...LOOK, full: [1, 0.06, 0] }, IO], [0.58, { ...LOOK, ...pole(14.4, FOOT + 2, -11, [0.06, 1, 0]), full: [1, 0.06, 0] }, IO], [0.66, { ...LOOK, ...pole(14.4, FOOT + 2, -11, [-0.05, 1, 0]), full: [1, 0.06, 0] }, IO], [0.74, { ...LOOK, ...pole(14.4, FOOT + 2, -11, [0.06, 1, 0]), full: [1, 0.06, 0] }, IO], [1, { ...UP, full: [1, 0.06, 0] }, IO], [1.1, { ...SLAM, full: [1, 0.06, 0] }, IN], [1.35, { ...SLAM, body: [-22, 2, 0], full: [0.5, 1, 0] }, OUT], [1.55, { ...SLAM, root: [0, -5, -0.6], body: [-20, 2, 0], full: [0.6, 1.08, 0] }, IO], [1.9, { full: [1, 1, 0] }, IO]);

    // ── Vencido: se le va el portasueros, cae de rodillas y se lleva la mano a los tubos, que se le vacían uno a uno. «No llegaréis a pujar». No muere ──
    const SEAT = { root: [0, -21.6, 5], right: [-177, -3, 20], left: [-177, -3, 20] }, FACE = [0.1, 0, 1], LIE = [-1, 0.012, -0.12], GROUND = [3, 1.7, -31], EMPTY = { full: [0.03, 0.03, 0] };
    const tip = [[0.16, [14.4, 44, -11], [0, 1, 0], [0.55, 0, -1]], [0.3, [14, 42.6, -15], [-0.16, 1, -0.1], [0.5, 0, -1]], [0.46, [11.4, 34, -21], [-0.62, 0.8, -0.14], [0.45, 0.1, -0.8]], [0.6, [7, 18, -27], [-0.95, 0.36, -0.14], [0.3, 0.6, -0.6]], [0.7, GROUND, LIE, [0.1, 1, 0.3]], [0.78, [3, 4.2, -31], [-1, 0.05, -0.12], [0.1, 0.5, 0.9]], [0.88, GROUND, LIE, FACE]];
    const turns = []; let was = [90, 0, 0]; for (const [t, , U, F] of tip) { was = POLE.turn(U, F, was); turns.push([t, was]); } const LAST = was, GONE = { pole_on: NONE, staff: [1, 0, 0], staff_at: GROUND, staff_turn: LAST };
    const LAPS = { ...to('right', [5.4, 41, -10.6], 'limp', { point: [-0.4, -0.3, -1], palm: [-0.2, -1, 0.2], pole: [1, -0.2, 0.6] }), ...to('left', [-5.4, 41, -10.6], 'limp', { point: [0.4, -0.3, -1], palm: [0.2, -1, 0.2], pole: [-1, -0.2, 0.6] }) };
    const TOUCH = { ...to('left', [-13, 62, 2], 'open', { point: [-0.1, 0.6, 1], palm: [0.6, -0.6, 0.6], pole: [-1, 0.5, -0.6] }) }, DROOP = { ...to('right', [11, 37, -7], 'limp', { point: [0.1, -1, -0.5], palm: [-1, 0, 0], pole: [1, 0, 0.6] }) };
    const DONE = { ...SEAT, body: [-26, 0, 0], head: [-14, 4, 4], ...LAPS, ...GONE, ...EMPTY };
    go('kneel', 5, true, [0, DONE], [1.3, more(DONE, { body: [-23, 0, 0], head: [-13, 4, 4] }), IO], [2.4, more(DONE, { head: [-15, 3, 4] }), IO], [3.2, more(DONE, { body: [-22, 0, 0], head: [14, -6, 6], jaw: [-6, 0, 0] }), IO], [3.9, more(DONE, { body: [-23, 0, 0], head: [12, -5, 6] }), IO], [5, DONE, IO]);
    const HELD = { staff: [1, 0, 0] }, list = [[0, { ...HELD }], [0.16, { root: [0, -2.4, 6], right: [0, 0, 11], left: [0, 0, -1], body: [14, -12, -4], head: [16, 8, 8], jaw: [-18, 0, 0], ...to('left', [-16, 50, -6], 'open', { point: [-0.8, 0.5, -0.3], palm: [0, 0, -1] }), ...HELD }, OUT],
        [0.3, { root: [0, -3, 6], right: [0, 0, 11], left: [0, 0, -1], body: [6, -8, -2], head: [4, 4, 4], jaw: [-10, 0, 0], ...to('left', [-14, 48, -8], 'open', { point: [-0.6, 0.5, -0.6], palm: [0, 0, -1] }), ...to('right', [14, 50, -11], 'open', { point: [0.3, 0.6, -1], palm: [-1, 0, 0] }), ...GONE }, IO], [0.6, { root: [0, -10, 4], right: [0, 0, 9], left: [-8, 0, -4], body: [-16, 4, 0], head: [-4, 0, 0], ...to('left', [-13, 46, -8], 'claw', { point: [-0.3, 0.3, -1], palm: [0, -1, 0] }), ...to('right', [13, 46, -12], 'claw', { point: [0, 0.2, -1], palm: [0, -1, 0] }), ...GONE, full: [1, 0.8, 0] }, IO],
        [0.95, { ...SEAT, root: [0, -22, 5], body: [-30, 0, 0], head: [-8, 0, 0], ...LAPS, ...GONE, full: [1, 0.4, 0] }, IN], [1.1, { ...SEAT, body: [-26, 0, 0], head: [-6, 0, 0], ...LAPS, ...GONE, full: [1, 0.2, 0] }, OUT], [1.5, { ...SEAT, body: [-10, 12, 0], head: [6, 44, -6], jaw: [-8, 0, 0], ...TOUCH, ...DROOP, ...GONE, full: [0.9, 0.03, 0] }, IO], [2.3, { ...SEAT, body: [-9, 13, 0], head: [10, 50, -8], jaw: [-4, 0, 0], ...TOUCH, ...DROOP, ...GONE, ...EMPTY }, IO],
        [2.6, { ...SEAT, body: [-9, -8, 0], head: [10, -40, 8], ...DROOP, ...to('left', [-11, 50, -7], 'claw', { point: [0, 0.8, -0.6], palm: [0.6, 0, 0.6] }), ...GONE, ...EMPTY }, IO], [3.2, { ...SEAT, body: [-12, -6, 0], head: [6, -30, 6], ...DROOP, ...to('left', [-10, 46, -9], 'limp', { point: [0.1, 0.2, -1], palm: [0.5, 0.6, 0] }), ...GONE, ...EMPTY }, IO], [3.8, more(DONE, { body: [-28, 0, 0], head: [-15, 4, 4] }), IO], [4.4, DONE, IO]];
    const fall = J.tracks(list); // el portasueros cae a su ritmo, no al de las posturas
    J.act(m, 'death', 4.4, 'hold', { ...fall, pole_on: [[0, [1, 0, 0]], [0.16, [1, 0, 0]], [0.17, NONE], [4.4, NONE]], staff: [[0, NONE], [0.16, NONE], [0.17, [1, 0, 0]], [4.4, [1, 0, 0]]], staff_at: tip.map(([t, p], i) => [t, p, i && i < 5 ? IN : OUT]), staff_turn: turns.map(([t, r], i) => [t, r, i && i < 5 ? IN : OUT]) });

    // ── Sentarse: en cuclillas, agarrado al portasueros y con el otro brazo encima de la rodilla ──
    const SQUAT = { root: [0, -23, 5], right: [-16, 0, 5], left: [-16, 0, -1], body: [-24, 0, 0], head: [16, 8, 4], ...pole(15, FOOT, -10), ...floor({ root: [0, -23, 5], body: [-24, 0, 0] }, 'left', [-7.6, 23.6, -19], 'limp', { point: [0.3, -0.5, -1], palm: [0.3, -1, 0], pole: [-1, 0, 0.2] }) };
    go('sit', 6, true, [0, SQUAT], [1.5, more(SQUAT, { root: [0, -22.5, 5], body: [-21, 0, 0] }), IO], [2.6, more(SQUAT, { head: [26, -22, 8] }), IO], [3.4, more(SQUAT, { root: [0, -22.5, 5], body: [-21, 0, 0], head: [28, -24, 8] }), IO], [4.6, more(SQUAT, { head: [12, 10, 2] }), IO], [6, SQUAT, IO]);

    // ── Hablar ──
    // Saludar: la mano al peto, donde lleva su propia etiqueta, y una inclinación
    const TAG = y => to('left', [-6.6, 49.6 + y, -9.4], 'point', { point: [0.9, 0.4, 0.2], palm: [0, -0.3, 1], pole: [-1, -0.9, 0] });
    go('greet', 1.6, false, [0, {}], [0.3, { body: [-10, 4, 0], head: [10, -6, 8], ...TAG(0) }, OUT], [0.42, { body: [-10, 4, 0], head: [10, -6, 8], ...TAG(1) }, OUT], [0.52, { body: [-10, 4, 0], head: [10, -6, 8], ...TAG(0) }, IN], [0.9, { root: [0.8, -2.4, 1.6], body: [-28, 4, 0], head: [6, -4, 4], ...TAG(0) }, IO], [1.15, { root: [0.8, -2.4, 1.6], body: [-28, 4, 0], head: [8, -4, 4], ...TAG(0) }, IO], [1.6, {}, IO]);
    // Con la derecha, te enseña el frasco: lo adelanta y lo deja otra vez en el suelo, con un golpe. Con la izquierda, que no: no toques nada
    const SHOW = { root: [0.8, -1.8, -1], body: [-15, 16, 0], head: [10, -18, 6], jaw: [-8, 0, 0], ...pole(12, 48, -17, [0, 1, -0.24]) };
    go('talk_right', 1.8, false, [0, {}], [0.35, SHOW, OUT], [0.75, more(SHOW, { head: [12, -14, 10], ...pole(12, 48.6, -17, [0.04, 1, -0.2]) }), IO], [1.1, { ...SHOW, head: [8, -12, 4], ...pole(12.6, 49, -15, [0.02, 1, -0.06]) }, IO], [1.24, { root: [0.8, -2.4, 0], body: [-16, 8, 0], head: [9, -9, 5], ...pole(14.4, FOOT, -12) }, IN], [1.8, {}, IO]);
    const NO = x => ({ body: [-15, 2, 0], head: [9, -6 - x * 0.8, 3 + x * 0.6], jaw: [-6, 0, 0], ...to('left', [-9 + x * 0.8, 50.4, -14], 'point', { point: [x * 0.13, 1, -0.2], palm: [0.2, 0, -1], pole: [-1, -1, 0.1] }) });
    go('talk_left', 1.6, false, [0, {}], [0.26, NO(-3), OUT], [0.42, NO(3), IO], [0.58, NO(-3), IO], [0.74, NO(3), IO], [0.9, NO(-3), IO], [1.1, { ...NO(0), root: [0.8, -2, -1], body: [-20, 2, 0], ...to('left', [-5, 48.4, -18], 'point', { point: [0, 0.2, -1], palm: [0.3, -1, 0], pole: [-1, -0.9, 0] }) }, IN], [1.6, {}, IO]);
    // Con todo: los tubos que lleva detrás, uno por uno, y se encoge de hombros
    const THEM = { root: [0.8, -1.2, 1], body: [-6, 20, 0], head: [12, 34, -6], jaw: [-8, 0, 0], ...to('left', [-15.6, 57, -2], 'open', { point: [-0.5, 1, 0.5], palm: [0.4, 0.4, 0.8], pole: [-1, -0.3, 0] }) };
    go('talk_both', 1.9, false, [0, {}], [0.4, THEM, OUT], [0.85, more(THEM, { head: [16, 26, -10], ...to('left', [-15, 59, -3], 'open', { point: [-0.2, 1, 0.5], palm: [0.4, 0.4, 0.8], pole: [-1, -0.3, 0] }) }), IO], [1.25, { body: [-10, -2, 0], head: [10, -14, 12], jaw: [-6, 0, 0], ...to('left', [-14.6, 44, -11], 'open', { point: [-0.4, 0.1, -1], palm: [0, 1, 0], pole: [-1, -0.7, 0.3] }) }, IO], [1.9, {}, IO]);

    POLE.all(base.filter(n => /^(wind|hit)_/.test(n) && n !== 'hit_leap'));
    T.all({ kneel: 'death' });
};
