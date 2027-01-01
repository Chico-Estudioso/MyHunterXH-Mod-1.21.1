// Cómo se mueve Neferpitou: como un gato. Está tranquilo hasta que algo le interesa, y entonces orejas, cola y cabeza van cada una a lo suyo. Ataca desde el suelo, a cuatro patas, y las orejas se
// le van hacia atrás. En la última fase lo mueve Terpsícora: va a tirones, como colgado de unos hilos. Cómo se escribe una postura, en jefe.js.
'use strict';
const T = require('./neferpitou_body_cola');
const { wave } = require('./taller');
const { at } = require('./patas');
const { more, grip, hang, of } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack', NONE = [0, 0, 0];

module.exports = m => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const REST = { right_arm: [3, 0, 5], left_arm: [3, 0, -5], right_forearm: [12, 0, 0], left_forearm: [12, 0, 0], root: [0, -0.8, 0] };
    // La melena y los mechones cuelgan. Los faldones se apartan cuando sube un muslo, y por detrás, cuando se echa atrás
    const dress = (out, times, info) => {
        hang(out, times, info, { bones: ['mane', 'mane_tip'], k: 0.45, min: -8, max: 34 }); for (const n of ['right', 'left']) hang(out, times, info, { bones: [n + '_bang'], k: 0.7, min: -5, max: 60 });
        const x = (b, t) => out[b] && out[b].rotation ? at(out[b].rotation, t)[0] : 0, keep = (v, a, b) => Math.max(a, Math.min(b, v)), up = (n, t) => x(n + '_leg', t) - x('body', t);
        for (const n of ['right', 'left']) out[n + '_skirt'] = { rotation: times.map(t => [t, [keep(up(n, t) - 8, -4, 96), 0, 0]]) };
        out.back_skirt = { rotation: times.map(t => [t, [keep(Math.min(up('right', t), up('left', t)) + 8, -66, 10), 0, 0]]) };
    };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, dress, toe: 12.5, heel: 4.5, tail: { names: T.names, rest: T.rest, lag: 0.022, on: ['body'] } }), go = (...a) => J.go(m, ...a);
    const both = (how, palm) => ({ ...grip('right', how, palm), ...grip('left', how, palm) }), ears = (back, out = 0) => ({ right_ear: [back, 0, -out], left_ear: [back, 0, out] }), flat = ears(34, 26), one = v => [[0, v]];
    const still = p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, { rotation: one(v) }]));
    const sway = (length, base, o) => T.sway(length, base, { up: 5, side: 11, lag: 0.07, grow: 0.12, ...o });
    const { KNEEL } = require('./gestos_jefe')(J, m, { wear: { kneel: { tail: T.floor, ...ears(20, 18) }, death: { tail: T.floor, ...ears(20, 18) }, stagger: { tail: T.floor, ...flat }, hit_leap: { tail: T.high, ...ears(10, 8) }, talk_right: { tail: T.rest }, talk_left: { tail: T.rest }, talk_both: { tail: T.high } } });

    // ── En reposo: el peso en una pierna y la cola a su aire. De pronto oye algo: primero se gira una oreja, luego la cabeza ──
    const I = 4;
    J.act(m, 'idle', I, true, {
        root: wave(I, [0.4, 0.4, 0], { base: [0.6, -1, 0] }), right: one([0, 0, 0.6]), left: one([0, 0, -1.6]),
        body: { rotation: wave(I, [1.2, 1, 0.5], { base: [-1, 5, -1], phase: 0.1 }) }, head: J.rot([0, 2, -6, 2], [1, 3, -6, 4, IO], [1.5, 2, -6, 3], [1.62, 1, 26, -8, OUT], [2.5, 2, 27, -9], [2.64, 0, 8, 6, OUT], [3.3, 1, 6, 6], [I, 2, -6, 2, IO]),
        right_arm: { rotation: wave(I, [1.6, 0, 1.6], { base: [2, 0, 6], phase: 0.15 }) }, left_arm: { rotation: wave(I, [1.6, 0, -1.6], { base: [4, 0, -6], phase: 0.22 }) }, right_forearm: { rotation: wave(I, [3, 0, 0], { base: [14, 0, 0], phase: 0.25 }) }, left_forearm: { rotation: wave(I, [3, 0, 0], { base: [18, 0, 0], phase: 0.3 }) },
        right_ear: J.rot([0, 0, 0, 0], [0.55, 0, 0, 0], [0.62, 16, 0, -14, OUT], [0.74, 0, 0, 0, IO], [2.9, 0, 0, 0], [2.97, 14, 0, -12, OUT], [3.07, 0, 0, 0], [3.14, 14, 0, -12, OUT], [3.26, 0, 0, 0, IO], [I, 0, 0, 0]), left_ear: J.rot([0, 0, 0, 0], [1.3, 0, 0, 0], [1.42, -6, 30, 14, OUT], [2.5, -6, 30, 14], [2.7, 0, 0, 0, IO], [I, 0, 0, 0]),
        ...still({ right_index: [0, 0, -8], right_fingers: [0, 0, -20], left_index: [0, 0, 8], left_fingers: [0, 0, 20] }), tail: sway(I, T.rest),
    });
    // ── Andar: ligero, de puntillas y moviendo la cadera ──
    const W = 0.9;
    J.act(m, 'walk', W, true, {
        root: (() => { const a = wave(W, [0, 1, 0], { base: [0, -2, 0], turns: 2, phase: 0.15 }), b = wave(W, [1.1, 0, 0], { phase: -0.2 }); return a.map(([t, v]) => [t, [at(b, t)[0], v[1], v[2]]]); })(), right: J.step(W, 9, 0, { lift: 4.4, roll: 6, push: 22 }), left: J.step(W, 9, 0.5, { lift: 4.4, roll: 6, push: 22 }),
        body: { rotation: wave(W, [0, 7, 2.4], { base: [-4, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0.8, -6, -2], { base: [5, 0, 0], phase: -0.22 }) },
        right_arm: { rotation: wave(W, [17, 0, 0], { base: [-2, 0, 7], phase: 0.25 }) }, left_arm: { rotation: wave(W, [-17, 0, 0], { base: [-2, 0, -7], phase: 0.25 }) }, right_forearm: { rotation: wave(W, [8, 0, 0], { base: [22, 0, 0], phase: 0.3 }) }, left_forearm: { rotation: wave(W, [-8, 0, 0], { base: [22, 0, 0], phase: 0.3 }) },
        right_ear: { rotation: wave(W, [2.4, 0, 0], { turns: 2 }) }, left_ear: { rotation: wave(W, [2.4, 0, 0], { turns: 2, phase: 0.1 }) }, ...still({ right_fingers: [0, 0, -22], left_fingers: [0, 0, 22] }), tail: sway(W, T.rest, { side: 14, lag: 0.05 }),
    });

    // ── Los ataques ──
    // A cuatro patas, con la cadera arriba y las manos plantadas
    const FOUR = { root: [0, -13, 5], right: [-22, 0, 9], left: [-10, 0, 1], body: [-76, 0, 0], head: [62, 0, 0], right_arm: [78, 0, 10], left_arm: [82, 0, -10], right_forearm: [2, 0, 0], left_forearm: [2, 0, 0], ...both('open', 'front'), ...flat, tail: T.low };

    // Zarpazo: se encoge con la garra detrás de la oreja y la baja cruzada, de arriba abajo
    const RAISE = { root: [0, -5, 3], right: [0, 0, 6], left: [0, 0, -5], body: [-4, -34, 4], head: [2, 30, -4], right_arm: [128, -24, 26], right_forearm: [70, 0, 0], left_arm: [34, 0, -14], left_forearm: [66, 0, 0], ...both('claw'), ...flat, tail: T.high };
    const TEAR = { root: [0, -9, -6], right: [-18, 1.6, 4], left: [0, 0, -13], body: [-26, 40, -6], head: [22, -32, 4], right_arm: [62, 34, -6], right_forearm: [8, 0, 0], left_arm: [-34, 0, -20], left_forearm: [44, 0, 0], ...both('claw'), ...flat, tail: T.back };
    J.attack(m, 'pitou_claw', 11, [[0.68, RAISE, OUT], [1, more(RAISE, { root: [0, -5.6, 3.6], body: [-3, -38, 5], right_arm: [134, -26, 28] })]], 0.55,
        [[0.06, more(TEAR, { root: [0, -7, -4], right_arm: [96, 14, 4], body: [-16, 20, -2] }), IN], [0.12, TEAR, OUT], [0.24, more(TEAR, { body: [-28, 46, -7], right_arm: [48, 46, -10], right_forearm: [22, 0, 0] })], [0.55, {}, IO]]);

    // Salto: a cuatro patas y pegado al suelo; menea la cadera, como un gato, y sale estirado con las dos garras por delante. Cae en el tic 7
    const LOW = more(FOUR, { root: [0, -19, 7], right: [-30, 0, 7], left: [-24, 0, 3], body: [-72, 0, 0], head: [58, 0, 0], right_arm: [80, 0, 14], left_arm: [80, 0, -14], right_forearm: [30, 0, 0], left_forearm: [30, 0, 0] });
    const DIVE = { root: [0, 3, -3], right: [-62, 10, 24], left: [-54, 14, 19], body: [-72, 0, 0], head: [54, 0, 0], right_arm: [150, 0, 14], left_arm: [150, 0, -14], right_forearm: [10, 0, 0], left_forearm: [10, 0, 0], ...both('claw'), ...flat, tail: T.back };
    const PIN = more(FOUR, { root: [0, -18, 1], right: [-26, 0, 5], left: [-16, 0, 0], body: [-82, 0, 0], head: [66, 0, 0], right_arm: [96, 0, 12], left_arm: [96, 0, -12], tail: T.high });
    J.attack(m, 'pounce', 13, [[0.5, LOW, OUT], ...[0.6, 0.7, 0.8, 0.9].map((u, i) => [u, more(LOW, { root: [i % 2 ? -1.4 : 1.4, -19.4, 7.4], body: [-72, i % 2 ? 4 : -4, 0], head: [58, i % 2 ? -4 : 4, 0] }), IO]), [1, more(LOW, { root: [0, -20, 8.6] }), IO]], 1.15,
        [[0.06, more(DIVE, { root: [0, -5, -2], right: [-48, 2, 18], left: [-44, 3, 16] }), OUT], [0.18, DIVE], [0.27, more(DIVE, { root: [0, 0, -2], right: [-20, 9, 9], left: [-14, 10, 4], body: [-80, 0, 0], right_arm: [124, 0, 14], left_arm: [124, 0, -14] })], [0.35, PIN, IN], [0.45, more(PIN, { root: [0, -19.4, 1] }), OUT], [0.62, PIN, IO],
            [0.85, { root: [0, -9, 0], right: [0, 0, 4], left: [0, 0, -3], body: [-30, 0, 0], head: [26, 0, 0], right_arm: [36, 0, 14], left_arm: [36, 0, -14], right_forearm: [40, 0, 0], left_forearm: [40, 0, 0], ...ears(14, 10), tail: T.high }, IO], [1.15, {}, IO]]);

    // Zarpazos en cadena: una garra y luego la otra, sin parar. Se repite cada 18 tics: la derecha llega en el tic 1 y la izquierda en el 10
    const mirror = p => Object.fromEntries(Object.entries(p).map(([b, v]) => b === 'tail' ? [b, T.other(v)] : [b === 'right' ? 'left' : b === 'left' ? 'right' : b.replace(/^(right|left)_/, (_, n) => (n === 'right' ? 'left_' : 'right_')), ['right', 'left'].includes(b) ? v : b === 'root' ? [-v[0], v[1], v[2]] : [v[0], -v[1], -v[2]]]));
    const CUT = { root: [0, -7, -4], right: [-12, 1, 4], left: [0, 0, -9], body: [-22, 34, -4], head: [20, -28, 0], right_arm: [74, 34, -4], right_forearm: [10, 0, 0], left_arm: [104, 20, -30], left_forearm: [84, 0, 0], ...both('claw'), ...flat, tail: T.spread([[0, 0], [10, 20], [30, 44], [50, 50], [70, 40]]) }, CUT2 = mirror(CUT);
    const READY = more(CUT2, { root: [0, -6, 1], body: [-12, -36, 3], head: [10, 30, 0], right_arm: [112, -26, 28], right_forearm: [78, 0, 0], left_arm: [44, 0, -20], left_forearm: [70, 0, 0] });
    J.attack(m, 'flurry', 10, [[0.7, more(READY, { body: [-11, -40, 3], right_arm: [116, -28, 30] }), OUT], [1, more(CUT2, READY)]], 0.9, [], true, { hit: () => {
        const F = 0.9, wind = p => more(p, { root: [p.root[0], -5, -1] });
        go('hit_flurry', F, true, [0, more(CUT2, READY)], [0.06, CUT, IN], [0.18, more(CUT, { body: [-24, 40, -5], right_arm: [62, 46, -8] }), OUT], [0.42, wind(more(CUT, { body: [-14, 38, -3], left_arm: [114, 28, -30] })), IO], [0.51, CUT2, IN], [0.63, more(CUT2, { body: [-24, -40, 5], left_arm: [62, -46, 8] }), OUT], [F, more(CUT2, READY), IO]);
    } });

    // Coletazo: las manos al suelo, la cola recogida alrededor y mirando por encima del hombro; gira pegado al suelo con una pierna estirada, y la cola barre todo
    const COIL = more(FOUR, { root: [0, -19, 3], right: [-20, 0, 7], left: [0, 0, -4], spin: [0, -34, 0], body: [-52, -22, 0], head: [34, 52, 0], right_arm: [58, 0, 22], left_arm: [58, 0, -12], right_forearm: [10, 0, 0], left_forearm: [10, 0, 0], tail: T.round });
    const SWIPE = more(COIL, { root: [0, -19, 0], right: [-20, 0, 3], left: [18, 1, -20], body: [-56, 10, 0], head: [44, 0, 0], tail: T.whip });
    J.attack(m, 'tail', 20, [[0.4, more(COIL, { spin: [0, -16, 0] }), IO], ...[0.6, 0.7, 0.8, 0.9].map((u, i) => [u, more(COIL, { root: [0, -19.4, 3], head: [34, i % 2 ? 48 : 54, 0], tail: T.round.map(([a, b], j) => [a + (j > 8 ? (i % 2 ? 14 : -6) : 0), b]) }), IO]), [1, COIL, IO]], 1,
        [[0.07, more(SWIPE, { spin: [0, 40, 0] }), 'linear'], [0.17, more(SWIPE, { spin: [0, 180, 0] }), 'linear'], [0.28, more(SWIPE, { spin: [0, 320, 0] }), 'linear'], [0.38, more(SWIPE, { spin: [0, 360, 0], left: [0, 0, -8], body: [-50, 0, 0], tail: T.spread([[0, 0], [10, 50], [20, 90], [40, 110], [60, 110]]) }), OUT],
            [0.6, more(SWIPE, { spin: [0, 360, 0], left: [0, 0, -6], root: [0, -17, 0], body: [-46, 0, 0], tail: T.high }), IO], [1, { spin: [0, 360, 0] }, IO]]);

    // Doctor Blythe: cae de rodillas y levanta las manos con los dedos abiertos; luego cose sin parar, con la cabeza baja, hasta que le peguen o acabe
    const BOTH = { root: [0, -20.6, 1], right: [-74, 0, 15], left: [-74, 0, 15], ...ears(6, 10), tail: T.floor }; // las dos rodillas en el suelo
    const CALL = { ...BOTH, body: [10, 0, 0], head: [14, 0, 0], right_arm: [120, -10, 34], left_arm: [120, 10, -34], right_forearm: [44, 0, 0], left_forearm: [44, 0, 0], ...both('claw', 'front') };
    const SEW = { ...BOTH, body: [-14, 0, 0], head: [-22, 0, 0], right_arm: [40, 6, 12], left_arm: [40, -6, -12], right_forearm: [62, 0, 0], left_forearm: [62, 0, 0], ...both('pinch') };
    const up = more(SEW, { right_arm: [58, 2, 26], right_forearm: [92, 0, 0], right_hand: [16, 0, 0], body: [-12, -5, 0], head: [-20, 7, 3] }), down = mirror(up);
    J.attack(m, 'doctor_blythe', 14, [[0.5, more(CALL, { body: [-6, 0, 0], head: [-10, 0, 0], right_arm: [60, 0, 20], left_arm: [60, 0, -20] }), IO], [0.86, CALL, OUT], [1, more(CALL, { body: [12, 0, 0], head: [18, 0, 0] })]], 2.4, [], true, { hit: () => {
        go('hit_doctor_blythe', 2.4, true, [0, SEW], [0.3, up, IO], [0.45, more(up, { right_arm: [62, 2, 30] })], [0.62, SEW, IN], [0.9, down, IO], [1.05, more(down, { left_arm: [62, -2, -30] })], [1.22, SEW, IN], [1.5, up, IO], [1.72, more(SEW, { head: [-26, 0, 0], body: [-18, 0, 0], ...ears(26, 20) }), IN], [2.05, more(SEW, { body: [-9, 0, 0], head: [-14, 0, 0], right_arm: [46, 4, 24], left_arm: [46, -4, -24] }), IO], [2.4, SEW, IO]);
        J.blend(m, 'doctor_blythe');
    } });

    // Los nombres comunes, por si el código los pide sin mirar qué ataque es
    for (const [pose, own] of [['jab', 'pitou_claw'], ['throw', 'pitou_claw'], ['slam', 'pounce'], ['crouch', 'pounce'], ['gather', 'tail'], ['aim', 'pitou_claw']]) J.copy(m, 'wind_' + pose, 'wind_' + own);
    for (const [pose, own] of [['throw', 'pitou_claw'], ['slam', 'pounce'], ['release', 'tail'], ['aim', 'pitou_claw']]) J.copy(m, 'hit_' + pose, 'hit_' + own);

    // ── Terpsícora: a mitad de combate se le aflojan los brazos y la cabeza, y unos hilos lo levantan de un tirón ──
    const SLACK = { root: [0, -9, 1], right: [0, 0, 3], left: [0, 0, -2], body: [-36, 0, 6], head: [-34, 0, 14], right_arm: [36, 0, 4], left_arm: [36, 0, -4], right_forearm: [8, 0, 0], left_forearm: [8, 0, 0], ...both('limp'), ...ears(-14, 30), tail: T.floor };
    const STRUNG = { root: [0, 2.6, 0], right: [-40, 5, 2], left: [-34, 3.4, -1], body: [6, 0, -4], head: [10, 0, -12], right_arm: [20, 0, 118], left_arm: [20, 0, -96], right_forearm: [70, 0, 0], left_forearm: [84, 0, 0], ...both('limp'), ...ears(0, 6), tail: T.bush };
    go('phase2', 1.6, false, [0, {}], [0.36, SLACK, IO], [0.52, more(SLACK, { root: [0, -10, 1], head: [-38, 0, 16] })], [0.6, STRUNG, BACK], [0.78, more(STRUNG, { head: [-6, 0, 16], right_arm: [20, 0, 104], left_arm: [20, 0, -116] }), OUT], [0.84, more(STRUNG, { head: [8, 20, -10], right_arm: [30, 0, 124] }), OUT], [1.02, more(STRUNG, { head: [4, 18, -14], left_arm: [36, 0, -88] }), IO], [1.1, more(STRUNG, { root: [0, 3, 0], head: [12, -14, 6] }), OUT],
        [1.26, { root: [0, -8, -1], right: [0, 0, 5], left: [0, 0, -7], body: [-30, 12, 0], head: [28, -10, 0], right_arm: [30, 0, 34], left_arm: [30, 0, -34], right_forearm: [50, 0, 0], left_forearm: [50, 0, 0], ...both('claw'), ...flat, tail: T.bush }, IN], [1.6, {}, IO]);
    // Y así está quieto desde entonces: medio colgado, y cada poco un hilo tira de algo
    const HUNG = { root: [0, -2, 0], right: [-8, 0, 2], left: [-16, 0, -2], body: [-10, 0, 3], head: [-14, 0, 12], right_arm: [24, 0, 40], left_arm: [16, 0, -26], right_forearm: [76, 0, 0], left_forearm: [50, 0, 0], ...both('limp'), ...ears(4, 14), tail: T.low };
    go('idle_dance', 3, true, [0, HUNG], [0.5, more(HUNG, { root: [0, -2.6, 0], head: [-16, 0, 14] }), IO], [0.56, more(HUNG, { root: [0, -1, 0], right_arm: [40, 0, 74], head: [-8, 12, -10] }), OUT], [1.1, more(HUNG, { right_arm: [32, 0, 58], head: [-10, 10, -8] }), IO], [1.6, more(HUNG, { right_arm: [26, 0, 46], head: [-13, 8, -11] }), IO], [1.66, more(HUNG, { body: [-4, -16, -3], left_arm: [40, 0, -70], left_forearm: [90, 0, 0], head: [6, -20, 4] }), OUT], [2.2, more(HUNG, { body: [-6, -12, -2], left_arm: [30, 0, -52], head: [0, -14, 6] }), IO], [3, HUNG, IO]);

    // ── Lo que es solo suyo de los gestos comunes ──
    // El golpe corto: un zarpazo con la izquierda, sin mover los pies
    const PAW = { root: [0, -3, -3], left: [0, 0, -4], body: [-10, -30, 2], head: [6, 26, 0], left_arm: [78, -26, 4], left_forearm: [10, 0, 0], right_arm: [10, 0, 18], right_forearm: [50, 0, 0], ...both('claw'), ...ears(20, 16), tail: T.high };
    go('attack', 0.6, false, [0, {}], [0.08, more(PAW, { root: [0, -2, 1], body: [0, 20, -2], head: [0, -16, 0], left_arm: [106, 20, -24], left_forearm: [80, 0, 0] }), OUT], [0.15, PAW, IN], [0.27, more(PAW, { body: [-12, -36, 3], left_arm: [64, -38, 6] }), OUT], [0.6, {}, IO]);
    // Lanzar: levanta una mano y mueve los dedos, como quien lleva una marioneta
    const PULL = { root: [0, -1, 0], body: [2, -10, 0], head: [10, 12, 4], right_arm: [112, 0, 20], right_forearm: [52, 0, 0], ...grip('right', 'claw', 'front'), ...ears(0, 8), tail: T.high };
    go('cast', 1, false, [0, {}], [0.26, more(PULL, { right_arm: [70, 0, 20], right_forearm: [90, 0, 0] }), IO], [0.42, PULL, OUT], [0.5, more(PULL, { right_index: [0, 0, 4], right_fingers: [0, 0, -64], right_arm: [118, 0, 20] }), OUT], [0.6, more(PULL, { right_index: [0, 0, -60], right_fingers: [0, 0, -10] }), IO], [0.7, PULL, IO], [1, {}, IO]);
    // Saludar: la mano arriba con la muñeca doblada, como una pata, y ladea la cabeza
    const HI = { root: [0, -1, 0], body: [2, -8, -3], head: [4, 6, -16], right_arm: [74, 0, 22], right_forearm: [84, 0, 0], ...grip('right', 'claw'), right_hand: [-50, 0, 0], ...ears(0, 4), tail: T.high };
    go('greet', 1.5, false, [0, {}], [0.32, HI, OUT], [0.5, more(HI, { right_hand: [-10, 0, 0], right_ear: [14, 0, -14] }), IO], [0.68, HI, IO], [0.86, more(HI, { right_hand: [-10, 0, 0] }), IO], [1.04, HI, IO], [1.5, {}, IO]);
    // Sentado: en cuclillas, con las manos en el suelo entre los pies y la cola alrededor, como un gato
    const SIT = { root: [0, -23.5, 2], right: [-16, 0, 1], left: [-16, 0, 1], body: [-34, 0, 0], head: [32, 0, 0], right_arm: [38, 0, -6], left_arm: [38, 0, 6], right_forearm: [2, 0, 0], left_forearm: [2, 0, 0], ...both('open', 'front'), tail: T.floor };
    go('sit', 6, true, [0, SIT], [1.4, more(SIT, { body: [-32, 0, 0], head: [30, 0, 0] }), IO], [2, SIT, IO], [2.12, more(SIT, { head: [30, 22, -10], right_ear: [-6, -24, -12] }), OUT], [3.4, more(SIT, { head: [31, 24, -12], right_ear: [-6, -24, -12] })], [3.6, more(SIT, { head: [28, -4, 12], left_ear: [18, 0, 16] }), OUT], [3.72, more(SIT, { head: [28, -4, 12] })], [5, more(SIT, { body: [-32, 0, 0], head: [30, -2, 8] }), IO], [6, SIT, IO]);
};
