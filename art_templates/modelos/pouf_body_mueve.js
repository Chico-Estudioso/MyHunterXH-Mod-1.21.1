// Cómo se mueve Pouf: como en un teatro. Cada gesto es para el público: la mano en el corazón, la barbilla alta, reverencias. Las alas van plegadas, como una capa, y se abren cuando va en serio:
// el aviso de casi todo lo suyo es que se abren. Solo pega de cerca con el dorso de la mano, como si le diera asco. Cómo se escribe una postura, en jefe.js; las alas, en mariposa.js.
'use strict';
const ALAS = require('./mariposa');
const { wave } = require('./taller');
const { at } = require('./patas');
const { more, grip, hang, of } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack', NONE = [0, 0, 0];

module.exports = m => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    // De donde sale y adonde vuelve todo: la mano en el corazón y la barbilla alta
    const HEART = [40, 63, 50];
    const REST = { root: [-0.4, -1, 0], right: [0, 0, 1.2], left: [0, 0, -1.4], body: [-1, 6, 0], head: [3, -4, 4], right_arm: HEART, right_forearm: [114, 0, 0], left_arm: [-6, 0, -10], left_forearm: [20, 0, 0], right_fingers: [0, 0, -14], left_fingers: [0, 0, 24], left_index: [0, 0, 8] };
    // Las antenas llegan tarde a todo lo que hace la cabeza; el pelo y el lazo cuelgan
    const dress = (out, times, info) => {
        ALAS.move(out, times, info);
        hang(out, times, info, { bones: ['back_hair'], k: 0.5, min: -6, max: 40 });
        for (const n of ['right', 'left']) {
            hang(out, times, info, { bones: [n + '_lock'], k: 0.7, min: -6, max: 60 }); hang(out, times, info, { bones: [n + '_ribbon'], of: ['body', 'chest'], k: 0.9, min: -4, max: 70 });
            const nod = t => ['body', 'chest', 'head'].reduce((sum, b) => out[b] && out[b].rotation ? at(out[b].rotation, t).map((v, j) => v + sum[j]) : sum, NONE), late = (t, d) => info.loop === true ? (t - d + info.length) % info.length : Math.max(0, t - d * Math.min(1, (info.length - t) / 0.3));
            [[n + '_antenna', 0.06, 0.6], [n + '_antenna_tip', 0.12, 0.9]].forEach(([b, d, k]) => { if (!out[b]) out[b] = { rotation: times.map(t => { const a = nod(late(t, d)), c = nod(t); return [t, a.map((v, j) => Math.max(-30, Math.min(30, (v - c[j]) * k)))]; }) }; });
        }
    };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: { wings: NONE }, dress, toe: 13, heel: 4.5 }), go = (...a) => J.go(m, ...a);
    const both = (how, palm) => ({ ...grip('right', how, palm), ...grip('left', how, palm) }), one = v => [[0, v]], still = p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, { rotation: one(v) }]));
    const SKIRT = [0, 0, 42], WIDE = [1, 0, 0]; // plegadas y apartadas del suelo; abiertas del todo
    const { KNEEL } = require('./gestos_jefe')(J, m, { wear: { kneel: { wings: SKIRT }, death: { wings: SKIRT }, stagger: { wings: [0.12, 10, 34] }, hit_leap: { wings: [0.7, 20, 0] }, talk_both: { wings: [0.12, 0, 10] } } });

    // ── En reposo: la mano en el corazón y las alas plegadas. A mitad suspira, y las alas se entreabren con él ──
    const I = 4.6;
    J.act(m, 'idle', I, true, {
        root: wave(I, [0.3, 0.3, 0], { base: [-0.4, -1, 0] }), right: one([0, 0, 1.2]), left: one([0, 0, -1.4]),
        body: { rotation: J.rot([0, -1, 6, 0], [1.6, -2.4, 6, 0.5, IO], [2.3, 5, 8, 0, IO], [3.1, -3, 6, -0.5, IO], [I, -1, 6, 0, IO]).rotation }, head: J.rot([0, 3, -4, 4], [1.6, 1, -5, 5, IO], [2.3, 12, -10, 9, IO], [3.1, -2, -4, 3, IO], [I, 3, -4, 4, IO]),
        right_arm: { rotation: wave(I, [1.2, 0, 0.8], { base: HEART, phase: 0.1 }) }, right_forearm: { rotation: wave(I, [1.6, 0, 0], { base: [114, 0, 0], phase: 0.2 }) }, 
        left_arm: { rotation: wave(I, [2, 0, -1.6], { base: [-6, 0, -10], phase: 0.2 }) }, left_forearm: { rotation: wave(I, [3, 0, 0], { base: [20, 0, 0], phase: 0.28 }) }, ...still({ left_index: [0, 0, 8], left_fingers: [0, 0, 24], right_fingers: [0, 0, -14] }),
        wings: J.pos([0, 0, 0, 0], [1.5, 0.02, 0, 2, IO], [2.3, 0.2, 14, 16, OUT], [2.6, 0.17, -4, 12, IO], [2.9, 0.18, 10, 14, IO], [3.6, 0.02, 0, 2, IO], [I, 0, 0, 0, IO]),
    });
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]); // sin esto, parado en seco se quedaría con las alas abiertas
    // ── Andar: pasos largos y sin prisa, la espalda recta y una mano por delante, como quien entra en escena ──
    const W = 1.1;
    J.act(m, 'walk', W, true, {
        root: wave(W, [0, 0.8, 0], { base: [0, -1.8, 0], turns: 2, phase: 0.15 }), right: J.step(W, 9.5, 0, { lift: 3.4, roll: 18 }), left: J.step(W, 9.5, 0.5, { lift: 3.4, roll: 18 }),
        body: { rotation: wave(W, [0, 5, 1], { base: [3, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0.8, -5, -1], { base: [3, 0, 0], phase: -0.2 }) },
        right_arm: { rotation: wave(W, [5, 3, 0], { base: [46, 30, 14], phase: 0.25 }) }, right_forearm: { rotation: wave(W, [5, 0, 0], { base: [80, 0, 0], phase: 0.3 }) }, left_arm: { rotation: wave(W, [-20, 0, 0], { base: [-2, 0, -9], phase: 0.25 }) }, left_forearm: { rotation: wave(W, [-8, 0, 0], { base: [22, 0, 0], phase: 0.3 }) },
        ...still({ right_fingers: [0, 0, -20], left_fingers: [0, 0, 22] }), wings: wave(W, [0.02, 3, 3], { base: [0.05, 0, 8], turns: 2, phase: 0.2 }),
    });

    // ── Los ataques ──
    // Bofetada: la mano al hombro contrario, y el dorso de vuelta hacia fuera, con la cara apartada
    const COCK = { root: [0, -2, 2], right: [0, 0, 4], left: [0, 0, -3], body: [2, 34, 0], head: [6, -20, 6], right_arm: [58, 60, 38], right_forearm: [101, 0, 0], left_arm: [-14, 0, -16], left_forearm: [30, 0, 0], ...grip('right', 'open'), wings: [0.1, 0, 14] };
    const SLAP = { root: [0, -4, -4], right: [0, 0, 3], left: [0, 0, -9], body: [-6, -38, 0], head: [10, 32, 4], right_arm: [74, -44, 32], right_forearm: [8, 0, 0], left_arm: [10, 0, -22], left_forearm: [44, 0, 0], ...grip('right', 'open'), wings: [0.3, 18, 20] };
    J.attack(m, 'pouf_strike', 13, [[0.7, COCK, IO], [1, more(COCK, { body: [3, 39, 0], head: [8, -24, 8] })]], 0.6, [[0.07, SLAP, IN], [0.18, more(SLAP, { body: [-6, -46, 0], right_arm: [66, -56, 34] }), OUT], [0.3, more(SLAP, { body: [-5, -44, 0], head: [12, 36, 6] })], [0.6, {}, IO]]);

    // Polen: se encoge dentro de la capa, sube en el aire y las alas se abren enteras; tres batidas y una última que lo suelta todo
    const HUG = { root: [0, -7, 0], right: [0, 0, 2], left: [0, 0, -2], body: [-30, 0, 0], head: [-24, 0, 0], right_arm: [50, 44, 6], left_arm: [54, -44, -6], right_forearm: [104, 0, 0], left_forearm: [104, 0, 0], wings: [0, -10, 6] };
    const HOVER = { root: [0, 7, 0], right: [-44, 6, 6], left: [-36, 9, 1], open: [4, 0, 0], body: [8, 0, 0], head: [10, 0, 0], right_arm: [20, 0, 70], left_arm: [20, 0, -70], right_forearm: [20, 0, 0], left_forearm: [20, 0, 0], ...both('open', 'up'), wings: WIDE };
    const beat = (P, list, by = 26) => list.map(([t, up], i) => [t, more(P, { root: [0, P.root[1] + (up ? -1.6 : 1.6), 0], wings: [1, up ? by : -by * 0.8, up ? 12 : -4] }), IO]);
    const RAIN = more(HOVER, { root: [0, 6, -1], body: [-14, 0, 0], head: [-10, 0, 0], right_arm: [58, 0, 50], left_arm: [58, 0, -50], ...both('open', 'front'), wings: [1, -44, -8] });
    J.attack(m, 'pollen', 22, [[0.2, HUG, IO], [0.4, more(HOVER, { wings: [1, -14, 0] }), BACK], ...beat(HOVER, [[0.54, 1], [0.67, 0], [0.8, 1], [0.9, 0]]), [1, more(HOVER, { root: [0, 9, 1], body: [14, 0, 0], head: [16, 0, 0], wings: [1, 40, 14] }), IO]], 1.4,
        [[0.1, RAIN, IN], [0.24, more(RAIN, { wings: [1, -30, -4] }), OUT], [0.46, more(HOVER, { root: [0, 5, 0], wings: [1, 22, 8] }), IO], [0.7, more(HOVER, { root: [0, 2, 0], right: [-24, 2, 3], left: [-20, 3, 0], wings: [0.9, -16, 0] }), IO], [0.92, { root: [0, -5, 0], body: [-12, 0, 0], head: [6, 0, 0], right_arm: [20, 0, 30], left_arm: [20, 0, -30], wings: [0.5, 16, 10] }, IO], [1.4, {}, IO]]);

    // Polen escondido: una reverencia. Mientras saluda, las alas se abren a su espalda y dejan caer lo que no quiere que veas
    const BOW = { root: [0, -4, 2], right: [0, 0, -6], left: [0, 0, 5], body: [-46, 0, 0], head: [-10, 0, 0], right_arm: HEART, right_forearm: [114, 0, 0], left_arm: [-24, 0, -62], left_forearm: [16, 0, 0], ...grip('left', 'open', 'down'), wings: [0.34, 12, 30] };
    J.attack(m, 'hidden_pollen', 14, [[0.7, BOW, IO], [1, more(BOW, { body: [-49, 0, 0], head: [6, 0, 0] }), IO]], 1.2,
        [[0.12, more(BOW, { body: [-49, 0, 0], head: [16, 0, 0], wings: [0.5, -18, 26] }), OUT], [0.3, more(BOW, { head: [14, 0, 0], wings: [0.44, 14, 30] }), IO], [0.5, more(BOW, { head: [12, 0, 0], wings: [0.44, -8, 28] }), IO], [0.85, { root: [0, -1, 0], body: [4, 6, 0], head: [8, -6, 6], right_arm: HEART, right_forearm: [114, 0, 0], left_arm: [0, 0, -20], wings: [0.1, 0, 8] }, IO], [1.2, {}, IO]]);

    // Escamas: abre las alas de golpe y las sacude hacia ti. Una sacudida cada seis tics, que es cuando sale cada una
    const FAN = { root: [0, -2, 2], right: [0, 0, 5], left: [0, 0, -4], body: [10, 0, 0], head: [6, 0, 0], right_arm: [10, 0, 54], left_arm: [10, 0, -54], right_forearm: [30, 0, 0], left_forearm: [30, 0, 0], ...both('open', 'up'), wings: [1, 44, 10] };
    const GUST = more(FAN, { root: [0, -3, -2], left: [0, 0, -7], body: [-16, 0, 0], head: [14, 0, 0], right_arm: [70, 0, 34], left_arm: [70, 0, -34], right_forearm: [14, 0, 0], left_forearm: [14, 0, 0], ...both('open', 'front'), wings: [1, -50, -6] });
    const gusts = n => [...Array(n).keys()].flatMap(i => [[0.06 + i * 0.3, GUST, IN], ...(i < n - 1 ? [[0.2 + i * 0.3, more(GUST, { body: [-6, 0, 0], wings: [1, 30, 8] }), IO]] : [])]).concat([[-0.1, more(GUST, { wings: [1, -34, 0] }), OUT], [0.2, { root: [0, -2, 0], body: [0, 0, 0], head: [6, 0, 0], right_arm: [20, 0, 24], right_forearm: [30, 0, 0], left_arm: [20, 0, -24], wings: [0.6, 14, 10] }, IO], [0.6, {}, IO]].map(([d, ...k]) => [n * 0.3 + d, ...k]));
    J.attack(m, 'scales', 14, [[0.45, more(FAN, { wings: [1, -10, 0] }), BACK], [0.85, FAN, IO], [1, more(FAN, { body: [12, 0, 0], wings: [1, 50, 12] })]], 1.5,
        gusts(3));
    // Desde la segunda fase sacude seis veces: es el mismo golpe, más largo
    const long = gusts(6); go('hit_scales_long', long[long.length - 1][0], false, [0, more(FAN, { body: [12, 0, 0], wings: [1, 50, 12] })], ...long);

    // Te está leyendo: se lleva dos dedos a la sien, cierra el puño contra el pecho y luego te señala: ya lo sabe
    const THINK = { root: [0, -1, 1], right: [0, 0, 2], left: [0, 0, -3], body: [2, -16, 0], head: [-4, 12, 12], right_arm: [84, -27, 39], right_forearm: [103, 0, 0], left_arm: [40, -40, -4], left_forearm: [88, 0, 0], ...grip('right', 'point'), ...grip('left', 'fist'), wings: [0.14, 0, 12] };
    const KNOWS = { root: [0, -2, -2], right: [0, 0, 3], left: [0, 0, -5], body: [-4, 24, 0], head: [8, -22, -6], right_arm: [92, 0, 4], right_forearm: [6, 0, 0], left_arm: [-10, 0, -20], left_forearm: [36, 0, 0], ...grip('right', 'point'), wings: [0.7, 24, 10] };
    J.attack(m, 'read_stance', 18, [[0.4, THINK, IO], [0.6, more(THINK, { head: [-6, 4, 15] }), IO], [0.8, more(THINK, { head: [-2, 16, 9] }), IO], [1, more(THINK, { head: [2, 12, 10], body: [4, -22, 0] }), IO]], 1.1, [[0.1, KNOWS, OUT], [0.2, more(KNOWS, { right_arm: [96, 0, 4], wings: [0.7, 8, 8] }), OUT], [0.6, more(KNOWS, { wings: [0.66, 14, 10] }), IO], [1.1, {}, IO]]);

    // Copias: se envuelve entero en las alas, da una vuelta y las abre: ya no se sabe cuál es
    const WRAP = more(HUG, { root: [0, -5, 0], body: [-20, 0, 0], head: [-26, 0, 0], wings: [0.1, -46, 4] });
    const TADA = { root: [0, 2, 0], right: [-38, 5, 5], left: [-30, 3, 0], spin: [0, 360, 0], body: [14, 0, 0], head: [16, 0, 0], right_arm: [30, 0, 100], left_arm: [30, 0, -100], right_forearm: [16, 0, 0], left_forearm: [16, 0, 0], ...both('open', 'up'), wings: [1, 10, 8] };
    J.attack(m, 'decoys', 14, [[0.4, WRAP, IO], [1, more(WRAP, { root: [0, -7, 0], body: [-24, 0, 0], wings: [0.1, -52, 2] }), IO]], 1.4,
        [[0.12, more(WRAP, { spin: [0, 150, 0], root: [0, -2, 0], wings: [0.5, -20, 4] }), 'linear'], [0.28, TADA, OUT], [0.5, more(TADA, { root: [0, -1, 0], right: [-10, 0, 3], left: [0, 0, -3], wings: [1, -12, 0] }), IO], [0.75, more(TADA, { root: [0, -1, 0], right: [0, 0, 2], left: [0, 0, -3], body: [8, 0, 0], wings: [1, 14, 6] }), IO], [1.4, { spin: [0, 360, 0] }, IO]]);

    // Los nombres comunes, por si el código los pide sin mirar qué ataque es
    for (const [pose, own] of [['jab', 'pouf_strike'], ['throw', 'scales'], ['slam', 'pouf_strike'], ['crouch', 'hidden_pollen'], ['gather', 'pollen'], ['aim', 'read_stance']]) J.copy(m, 'wind_' + pose, 'wind_' + own);
    for (const [pose, own] of [['throw', 'scales'], ['slam', 'pouf_strike'], ['release', 'pollen'], ['aim', 'read_stance']]) J.copy(m, 'hit_' + pose, 'hit_' + own);

    // ── Lo que es solo suyo de los gestos comunes ──
    // A mitad de combate: se tapa la cara, llora, y al levantarla las alas revientan abiertas
    const WEEP = { root: [0, -7, 1], right: [0, 0, 3], left: [0, 0, -3], body: [-34, 0, 0], head: [-26, 0, 0], right_arm: [73, -3, 50], left_arm: [73, 3, -50], right_forearm: [100, 0, 0], left_forearm: [100, 0, 0], wings: [0, 0, 8] };
    const CRY = { root: [0, -1, -1], right: [0, 0, 4], left: [0, 0, -5], body: [18, 0, 0], head: [26, 0, 0], jaw: [-26, 0, 0], right_arm: [10, 0, 92], left_arm: [10, 0, -92], right_forearm: [34, 0, 0], left_forearm: [34, 0, 0], ...both('claw', 'up'), wings: [1, 20, 14] };
    go('phase2', 1.6, false, [0, {}], [0.34, WEEP, IO], [0.52, more(WEEP, { root: [0, -8, 1], body: [-38, 0, 0] })], [0.62, CRY, BACK], ...[0.72, 0.82, 0.92, 1.02, 1.12].map((t, i) => [t, more(CRY, { head: [26, i % 2 ? 3 : -3, 0], wings: [1, i % 2 ? 26 : 8, 14] })]), [1.6, {}, IO]);
    // El golpe corto: aparta con el dorso de la izquierda, sin mirar
    const SHOO = { root: [0, -1, -1], body: [2, 14, 0], head: [8, -30, 6], left_arm: [64, 34, -34], left_forearm: [14, 0, 0], ...grip('left', 'open'), wings: [0.12, 8, 14] };
    go('attack', 0.6, false, [0, {}], [0.08, more(SHOO, { body: [0, -20, 0], head: [4, 12, 0], left_arm: [66, -50, -4], left_forearm: [96, 0, 0] }), OUT], [0.15, SHOO, IN], [0.27, more(SHOO, { body: [2, 18, 0], left_arm: [58, 44, -36] }), OUT], [0.6, {}, IO]);
    // Lanzar: sopla algo de la palma de la mano
    const BLOW = { root: [0, -1, -1], body: [-10, 10, 0], head: [2, -10, 0], jaw: [-8, 0, 0], right_arm: [66, 26, 6], right_forearm: [82, 0, 0], ...grip('right', 'open', 'up'), wings: [0.3, 14, 14] };
    go('cast', 1, false, [0, {}], [0.3, more(BLOW, { body: [6, 10, 0], head: [10, -10, 0], jaw: [-14, 0, 0] }), IO], [0.42, BLOW, IN], [0.5, more(BLOW, { wings: [0.34, -10, 12] }), OUT], [0.72, BLOW, IO], [1, {}, IO]);
    // Saludar: la reverencia entera
    go('greet', 1.5, false, [0, {}], [0.3, { body: [4, 0, 0], head: [10, 0, 0], right_arm: [40, -20, 60], right_forearm: [30, 0, 0], ...grip('right', 'open', 'up'), wings: [0.1, 0, 8] }, OUT], [0.7, more(BOW, { wings: [0.12, 0, 20] }), IO], [0.95, more(BOW, { body: [-49, 0, 0], wings: [0.12, 0, 20] })], [1.5, {}, IO]);
    // Hablar: con las dos manos y mucho sentimiento
    const PLEA = { root: [0, -1, -1], body: [4, 0, 0], head: [10, 0, 6], right_arm: [56, 0, 40], left_arm: [56, 0, -40], right_forearm: [50, 0, 0], left_forearm: [50, 0, 0], ...both('open', 'up'), wings: [0.16, 0, 16] };
    go('talk_both', m.animations.talk_both.length, m.animations.talk_both.loop, [0, {}], [m.animations.talk_both.length * 0.25, PLEA, OUT], [m.animations.talk_both.length * 0.5, more(PLEA, { head: [4, 10, 2], body: [0, 6, 0], right_arm: HEART, right_forearm: [114, 0, 0] }), IO], [m.animations.talk_both.length * 0.72, more(PLEA, { head: [8, -8, 8] }), IO], [m.animations.talk_both.length, {}, IO]);
    // Sentado: las piernas cruzadas a lo alto, la barbilla en el dorso de la mano y las alas caídas a los lados
    const SIT = { root: [0, -21, 5], right: [4, 9, -21], left: [0, 0, -17], body: [-8, -8, 0], head: [2, 10, 10], right_arm: [62, 26, 4], right_forearm: [112, 0, 0], ...grip('right', 'limp'), left_arm: [26, -14, -6], left_forearm: [52, 0, 0], wings: [0.1, 0, 44] };
    go('sit', 6, true, [0, SIT], [1.5, more(SIT, { body: [-6, -8, 0], wings: [0.12, 4, 46] }), IO], [3, more(SIT, { head: [6, -4, 6] }), IO], [4.4, more(SIT, { body: [-10, -8, 0], head: [-4, 8, 12], wings: [0.1, 0, 43] }), IO], [6, SIT, IO]);
};
