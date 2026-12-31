// Cómo se mueve Uvogin: pesa. Avisa mucho, tarda en subir el brazo y baja de golpe. Los pies no patinan: las piernas se calculan para que el tobillo se quede donde estaba.
// Aquí, +x lleva hacia delante lo que cuelga (brazos, piernas) y −x dobla hacia delante el tronco y la cabeza; +y adelanta el lado derecho.
// Cada ataque tiene dos gestos: wind_<ataque>, que acaba aguantando la postura, y hit_<ataque>.
'use strict';
const h = require('./humano');
const { wave } = require('./taller');
const { keys, both } = require('./gestos');
const { at, EASE } = require('./patas');
const { slim } = require('./curvas');
// Las piernas: cadera, rodilla y tobillo, vistos de lado
const HIP = [42, 0], KNEE = [25, -0.6], ANKLE = [4, 0.8], DEG = 180 / Math.PI;
const len = (a, b) => Math.hypot(a[0] - b[0], a[1] - b[1]), A = len(HIP, KNEE), B = len(KNEE, ANKLE), turn = (a, b) => Math.atan2(-(b[1] - a[1]), a[0] - b[0]); // 0 si cuelga recto, + hacia delante
const T0 = turn(HIP, KNEE), S0 = turn(KNEE, ANKLE);
const leg = (root, foot) => {
    const hip = [HIP[0] + root[1], HIP[1] + root[2]], ankle = [ANKLE[0] + foot[1], ANKLE[1] + foot[2]], D = Math.min(A + B - 0.02, len(hip, ankle)), aim = turn(hip, ankle);
    const t = aim + Math.acos((A * A + D * D - B * B) / (2 * A * D)), s = aim - Math.acos((B * B + D * D - A * A) / (2 * B * D));
    return [(t - T0) * DEG, (s - S0) * DEG - (t - T0) * DEG, -(s - S0) * DEG + (foot[0] || 0)];
};
// Lo que hay que subir el tobillo para que, con la punta levantada o bajada, ni el talón ni la punta entren en el suelo
const TOE = 13.5, HEEL = 5, clear = ([a, up, back]) => [a, Math.max(up, a < 0 ? TOE * Math.sin(-a / DEG) - 4 * (1 - Math.cos(a / DEG)) : HEEL * Math.sin(a / DEG)), back];
const STEP = 0.05, SLACK = 6;
// root: por dónde va la cadera. feet: { right, left }, cada uno [punta del pie arriba o abajo, sube, se va hacia atrás]. Lo demás, tal cual
const act = (m, name, length, loop, { root = [[0, [0, 0, 0]]], right = [[0, [0, 0, 0]]], left = [[0, [0, 0, 0]]], ...bones }) => {
    const out = { ...bones }, times = [];
    for (let t = 0; t < length - 1e-6; t += STEP) times.push(+t.toFixed(3));
    times.push(length);
    out.root = { position: times.map(t => [t, at(root, t)]) };
    for (const [n, foot] of [['right', right], ['left', left]]) {
        const all = times.map(t => leg(at(root, t), clear(at(foot, t)))), side = k => -at(root, 0)[0] * 0 + k;
        out[n + '_leg'] = { rotation: times.map((t, i) => [t, [all[i][0], 0, side(-at(root, t)[0] * 1.4)]]) };
        out[n + '_shin'] = { rotation: times.map((t, i) => [t, [all[i][1], 0, 0]]) };
        out[n + '_foot'] = { rotation: times.map((t, i) => [t, [all[i][2], 0, side(at(root, t)[0] * 1.4)]]) };
    }
    // La melena de atrás: aquí + la echa hacia fuera. Si levanta la cabeza, la espalda la empuja; nunca se le mete por dentro
    const x = (b, t) => out[b] && out[b].rotation ? at(out[b].rotation, t) : [0, 0, 0], back = times.map(t => { const v = x('mane_back', t); return [t, [Math.min(-v[0], SLACK - x('head', t)[0]), v[1], v[2]]]; });
    if (back.some(k => k[1].some(v => Math.abs(v) > 0.01))) out.mane_back = { rotation: back };
    if (out.mane_tail) out.mane_tail = { rotation: times.map(t => { const v = x('mane_tail', t); return [t, [Math.min(-v[0], 8), v[1], v[2]]]; }) };
    m.animations[name] = { length, loop, bones: slim(out) };
};
const rot = (...k) => ({ rotation: keys(...k) }), pos = (...k) => keys(...k);
// Un gesto que empieza en reposo, y otro que sale de donde acabó el aviso y vuelve
const REST = { arm: [4, 0, 7], fore: [16, 0, 0] };

module.exports = m => {
    h.animate(m, { k: 2 }); // los avisos y golpes comunes; todo lo demás es suyo
    for (const [name, a] of Object.entries(m.animations)) if (!a.bones.right_forearm) for (const n of ['right', 'left']) a.bones[n + '_forearm'] = { rotation: [[0, [14, 0, 0]]] };
    // ── Los gestos tranquilos y los de caer. Se llaman y duran como los de nen_npc, pero él tiene codos y rodillas ──
    // De una postura a otra: P = { hueso: [x, y, z] }, con root y los pies como en act. Lo que una no diga, en reposo
    const REST_ALL = { root: [0, 0, 0], right: [0, 0, 0], left: [0, 0, 0], right_arm: REST.arm, left_arm: [REST.arm[0], 0, -REST.arm[2]], right_forearm: REST.fore, left_forearm: REST.fore };
    const go2 = (name, length, loop, ...list) => {
        const names = [...new Set(list.flatMap(k => Object.keys(k[1])))], out = {}, spot = ['root', 'right', 'left'];
        for (const b of new Set([...names, ...Object.keys(REST_ALL)])) { const track = keys(...list.map(([t, p, e]) => [t, ...(p[b] || REST_ALL[b] || [0, 0, 0]), e])); out[b] = spot.includes(b) ? track : { rotation: track }; }
        act(m, name, length, loop, out);
    };
    const more = (p, q) => ({ ...p, ...q }), IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack';
    // Rodilla derecha y puño derecho en el suelo, el otro brazo encima de la pierna de delante
    const KNEEL = {
        root: [0, -20.5, 0], right: [-72, 0, 17], left: [0, 0, -13], body: [-36, 8, 0], head: [-8, -4, 0], right_arm: [46, 4, 8], right_forearm: [8, 0, 0], left_arm: [50, 0, -10], left_forearm: [44, 0, 0],
        front_pelt: [44, 0, 0], back_pelt: [-14, 0, 0], left_pelt: [0, 0, -14], right_pelt: [0, 0, 10], mane_back: [-14, 0, 0], mane_tail: [-6, 0, 0], mane_top: [4, 0, 0],
    };
    const HEAVE = more(KNEEL, { root: [0, -20.1, 0.3], body: [-33, 8, 0], head: [-13, -4, 0], right_arm: [43, 4, 9], right_forearm: [9, 0, 0], left_arm: [47, 0, -11] }); // cogiendo aire
    go2('kneel', 4, true, [0, KNEEL], [1.1, HEAVE, IO], [2, KNEEL, IO], [3.1, HEAVE, IO], [4, KNEEL, IO]);

    // Aturdido: el golpe lo echa atrás, hinca la rodilla, sacude la cabeza y se levanta apoyándose en el puño
    go2('stagger', 2.6, false, [0, {}], [0.12, { root: [0, -2, 5], right: [0, 0, 2], left: [0, 0, 0], body: [16, 10, 4], head: [20, 6, 8], jaw: [-22, 0, 0], right_arm: [-20, 0, 34], left_arm: [-10, 0, -40], right_forearm: [50, 0, 0], left_forearm: [44, 0, 0] }, OUT],
        [0.36, more(KNEEL, { root: [0, -21.4, 0], body: [-44, 8, 0], jaw: [-12, 0, 0] }), IN], [0.5, KNEEL, OUT], [0.95, more(HEAVE, { head: [-26, -4, 0], jaw: [-10, 0, 0] }), IO],
        [1.1, more(HEAVE, { head: [-20, 26, 6], mane_tail: [-4, 0, 14] }), IO], [1.26, more(HEAVE, { head: [-20, -30, -6], mane_tail: [-4, 0, -16] }), IO], [1.42, more(HEAVE, { head: [-18, 24, 5], mane_tail: [-4, 0, 12] }), IO], [1.62, more(HEAVE, { head: [10, -2, 0], jaw: [-6, 0, 0] }), IO],
        [2.1, { root: [0, -8, -1], right: [-20, 0, 9], left: [0, 0, -9], body: [-24, 6, 0], head: [18, 0, 0], jaw: [-6, 0, 0], right_arm: [16, 0, 16], right_forearm: [50, 0, 0], left_arm: [40, 0, -14], left_forearm: [50, 0, 0], front_pelt: [16, 0, 0] }, IO], [2.6, {}, IO]);

    // Vencido: recula, quiere volver a por ti, y la rodilla no le aguanta. No muere: se queda respirando, como en kneel
    go2('death', 2.4, 'hold', [0, {}], [0.22, { root: [0, -3, 6], right: [0, 0, 11], left: [0, 0, 0], body: [20, 12, 6], head: [22, 8, 6], jaw: [-26, 0, 0], right_arm: [-26, 0, 40], left_arm: [-14, 0, -44], right_forearm: [40, 0, 0], left_forearm: [36, 0, 0], mane_back: [-8, 0, 0] }, OUT],
        [0.6, { root: [0, -7, 5], right: [0, 0, 11], left: [0, 0, 0], body: [-8, -22, 0], head: [2, 16, 0], jaw: [-10, 0, 0], right_arm: [-20, 0, 26], right_forearm: [84, 0, 0], left_arm: [40, 0, -10], left_forearm: [60, 0, 0] }, IO],
        [0.86, { root: [0, -9, -1], right: [-24, 0, 13], left: [0, 0, -9], body: [-22, 10, 4], head: [16, -4, 0], jaw: [-22, 0, 0], right_arm: [40, 0, 14], right_forearm: [60, 0, 0], left_arm: [10, 0, -26], left_forearm: [50, 0, 0], front_pelt: [18, 0, 0] }, IO],
        [1.15, more(KNEEL, { root: [0, -21.6, 0], body: [-46, 8, 0], jaw: [-14, 0, 0], mane_back: [34, 0, 0] }), IN], [1.3, more(KNEEL, { jaw: [-12, 0, 0], mane_back: [14, 0, 0] }), OUT], [1.8, more(HEAVE, { jaw: [-8, 0, 0] }), IO], [2.4, KNEEL, IO]);

    // A mitad de combate: se encoge apretando los puños y revienta con un rugido, con la melena abierta. Medio segundo para apartarse
    const SPIKE = { mane_top: [-14, 0, 0], mane_right: [0, 12, -14], mane_left: [0, -12, 14], mane_back: [40, 0, 0], mane_tail: [26, 0, 0], back_pelt: [-20, 0, 0], front_pelt: [18, 0, 0] };
    const FLEX = more(SPIKE, { root: [0, -5, 0], right: [0, 0, 3], left: [0, 0, -4], body: [12, 0, 0], head: [16, 0, 0], jaw: [-42, 0, 0], right_arm: [-14, 0, 62], left_arm: [-14, 0, -62], right_forearm: [84, 0, 0], left_forearm: [84, 0, 0] });
    go2('phase2', 1.6, false, [0, {}], [0.4, { root: [0, -11, 1], right: [0, 0, 3], left: [0, 0, -4], body: [-34, 0, 0], head: [-14, 0, 0], jaw: [-3, 0, 0], right_arm: [46, 30, 0], left_arm: [46, -30, 0], right_forearm: [100, 0, 0], left_forearm: [100, 0, 0], front_pelt: [26, 0, 0] }, IO],
        [0.52, { root: [0, -12, 1], right: [0, 0, 3], left: [0, 0, -4], body: [-37, 0, 0], head: [-18, 0, 0], jaw: [-3, 0, 0], right_arm: [48, 32, 0], left_arm: [48, -32, 0], right_forearm: [106, 0, 0], left_forearm: [106, 0, 0], front_pelt: [28, 0, 0] }], [0.62, FLEX, BACK],
        ...[0.7, 0.78, 0.86, 0.94, 1.02, 1.1].map((t, i) => [t, more(FLEX, { head: [16 + (i % 2 ? 2 : -2), i % 2 ? 2 : -2, 0], body: [12 + (i % 2 ? 1.2 : -1.2), 0, 0], jaw: [i % 2 ? -44 : -38, 0, 0], mane_right: [0, 12, i % 2 ? -17 : -12], mane_left: [0, -12, i % 2 ? 17 : 12] })]), [1.6, {}, IO]);

    // Lanzar: choca los puños delante del pecho y los abre
    const CLASH = { root: [0, -3, 0], body: [-10, 0, 0], head: [8, 0, 0], jaw: [-8, 0, 0], right_arm: [44, 26, 22], left_arm: [44, -26, -22], right_forearm: [78, 0, 0], left_forearm: [78, 0, 0] };
    go2('cast', 1, false, [0, {}], [0.3, { root: [0, -1, 1], body: [8, 0, 0], head: [-4, 0, 0], right_arm: [30, -20, 50], left_arm: [30, 20, -50], right_forearm: [80, 0, 0], left_forearm: [80, 0, 0] }, OUT], [0.42, CLASH, IN], [0.5, more(CLASH, { root: [0, -4, 0] }), OUT], [0.66, CLASH], [1, {}, IO]);
    // Golpe corto, con el revés del puño
    go2('attack', 0.6, false, [0, {}], [0.08, { body: [0, 18, 0], head: [0, -14, 0], right_arm: [40, 40, 10], right_forearm: [90, 0, 0], left_arm: [16, 0, -16], left_forearm: [50, 0, 0] }, OUT], [0.15, { root: [0, -3, -3], left: [0, 0, -6], body: [-8, 30, 0], head: [6, -24, 0], jaw: [-14, 0, 0], right_arm: [84, 0, 14], right_forearm: [16, 0, 0], left_arm: [-16, 0, -22], left_forearm: [60, 0, 0], mane_tail: [14, 0, 0] }, IN],
        [0.28, { root: [0, -3, -3], left: [0, 0, -6], body: [-8, 28, 0], head: [6, -22, 0], jaw: [-10, 0, 0], right_arm: [80, 0, 14], right_forearm: [20, 0, 0], left_arm: [-14, 0, -22], left_forearm: [56, 0, 0], mane_tail: [-4, 0, 0] }], [0.6, {}, IO]);

    // Saludar: se da un puñetazo en el pecho y levanta la barbilla
    const THUMP = { root: [0, 0, 0], body: [4, -6, 0], head: [6, 6, 0], jaw: [-6, 0, 0], right_arm: [16, 40, 20], right_forearm: [104, 0, 0] };
    go2('greet', 1.5, false, [0, {}], [0.3, { body: [6, -12, 0], head: [2, 10, 0], right_arm: [40, 8, 44], right_forearm: [92, 0, 0] }, OUT], [0.4, THUMP, IN], [0.48, more(THUMP, { body: [0, -6, 0], right_arm: [18, 34, 23] }), OUT], [0.62, more(THUMP, { body: [6, -10, 0], right_arm: [28, 14, 38], right_forearm: [94, 0, 0] }), OUT], [0.72, THUMP, IN], [0.95, more(THUMP, { head: [16, 4, 4], jaw: [-16, 0, 0] }), OUT], [1.1, more(THUMP, { head: [15, 4, 4], jaw: [-14, 0, 0] })], [1.5, {}, IO]);
    // Hablar: con el antebrazo por delante, dejando caer la mano en cada frase
    const say = side => { const k = side === 'right' ? 1 : -1, o = (a, f, h, b, n) => ({ [side + '_arm']: [a, 0, 16 * k], [side + '_forearm']: [f, 0, 0], [side + '_hand']: [h, 0, 0], body: [b, 6 * k, 0], head: [n, -6 * k, 2 * k], jaw: [-8, 0, 0] }); return [[0, {}], [0.3, o(24, 78, -10, -2, 2), OUT], [0.5, o(26, 60, 12, -5, 0), IN], [0.8, o(24, 82, -8, -1, 4), IO], [1, o(28, 58, 14, -6, -2), IN], [1.25, o(26, 62, 8, -4, 0), OUT], [1.7, {}, IO]]; };
    go2('talk_right', 1.7, false, ...say('right')); go2('talk_left', 1.7, false, ...say('left'));
    // Con los dos: abre los brazos y se encoge de hombros
    go2('talk_both', 1.9, false, [0, {}], [0.4, { body: [4, 0, 0], head: [6, 0, 6], right_arm: [16, -10, 34], left_arm: [16, 10, -34], right_forearm: [70, 0, 0], left_forearm: [70, 0, 0], jaw: [-6, 0, 0] }, OUT], [0.9, { body: [5, 0, 0], head: [8, 0, 8], right_arm: [18, -12, 38], left_arm: [18, 12, -38], right_forearm: [74, 0, 0], left_forearm: [74, 0, 0], jaw: [-8, 0, 0] }, IO],
        [1.2, { body: [-4, 0, 0], head: [0, 0, 0], right_arm: [20, 0, 20], left_arm: [20, 0, -20], right_forearm: [44, 0, 0], left_forearm: [44, 0, 0] }, IN], [1.9, {}, IO]);

    // Sentado en el suelo: una rodilla arriba con el brazo encima, y la otra mano detrás, aguantando el peso
    const SIT = { root: [0, -34, 4], right: [0, 0, -18], left: [0, 0, -27], body: [6, -6, 0], head: [-6, 6, 0], right_arm: [58, 0, 10], right_forearm: [26, 0, 0], right_hand: [20, 0, 0], left_arm: [-38, 0, -18], left_forearm: [4, 0, 0], left_hand: [-20, 0, 0], front_pelt: [84, 0, 0], back_pelt: [-84, 0, 0], right_pelt: [0, 0, 66], left_pelt: [0, 0, -66] };
    const SIGH = more(SIT, { body: [9, -6, 0], head: [-4, 4, 2], right_arm: [56, 0, 11], left_arm: [-41, 0, -18], mane_tail: [3, 0, 2] });
    go2('sit', 6, true, [0, SIT], [1.5, SIGH, IO], [3, more(SIT, { head: [-2, -16, 0] }), IO], [4.5, more(SIGH, { head: [-2, -14, -2] }), IO], [6, SIT, IO]);

    // ── En reposo: respira con los hombros, aprieta los puños y mira a un lado y a otro ──
    const I = 4;
    act(m, 'idle', I, true, {
        root: wave(I, [0.5, 0.5, 0], { base: [0, -1.4, 0], turns: 1 }), right: [[0, [0, 0, -1.5]]], left: [[0, [0, 0, 1.5]]],
        body: { rotation: wave(I, [1.6, 1.4, 0.7], { base: [-4, 0, 0], phase: 0.1, turns: 1 }) }, head: rot([0, 3, -4, 0], [1.2, 2, -9, 2, 'easeInOutSine'], [1.7, 3, 8, -2, 'easeInOutSine'], [2.9, 1, 10, -2, 'easeInOutSine'], [3.4, 4, -2, 0, 'easeInOutSine'], [I, 3, -4, 0, 'easeInOutSine']),
        right_arm: { rotation: wave(I, [2, 0, 2.2], { base: REST.arm, phase: 0.15 }) }, left_arm: { rotation: wave(I, [2, 0, -2.2], { base: [REST.arm[0], 0, -REST.arm[2]], phase: 0.2 }) },
        right_forearm: { rotation: wave(I, [4, 0, 0], { base: [22, 0, 0], phase: 0.25 }) }, left_forearm: { rotation: wave(I, [4, 0, 0], { base: [20, 0, 0], phase: 0.3 }) },
        right_hand: rot([0, 0, 0, 0], [1.8, 0, 0, 0], [2.05, 14, 0, 0, 'easeOutQuad'], [2.7, 12, 0, 0], [3.1, 0, 0, 0, 'easeInOutSine'], [I, 0, 0, 0]),
        jaw: { rotation: wave(I, [-1.5, 0, 0], { base: [-1.5, 0, 0], phase: 0.1 }) }, mane_top: { rotation: wave(I, [1.6, 0, 1], { phase: 0.35 }) }, mane_back: { rotation: wave(I, [2.2, 0, 1.2], { phase: 0.4 }) }, mane_tail: { rotation: wave(I, [3, 0, 1.8], { phase: 0.55 }) },
        mane_right: { rotation: wave(I, [0, 1.6, 1.4], { phase: 0.4 }) }, mane_left: { rotation: wave(I, [0, 1.6, 1.4], { phase: 0.45 }) },
        front_pelt: { rotation: wave(I, [1.4, 0, 0.6], { base: [2, 0, 0], phase: 0.3 }) }, back_pelt: { rotation: wave(I, [1.4, 0, 0.6], { base: [-2, 0, 0], phase: 0.4 }) },
    });

    // ── Andar: zancada larga y el peso cayendo en cada pie ──
    const W = 1.2, stride = 11, foot = shift => { const out = []; for (let i = 0; i <= 24; i++) { const u = (i / 24 + shift) % 1, on = u < 0.6, k = on ? u / 0.6 : (u - 0.6) / 0.4; out.push([+(W * i / 24).toFixed(4), on ? [k < 0.12 ? 14 * (1 - k / 0.12) : k > 0.8 ? -16 * (k - 0.8) / 0.2 : 0, k > 0.8 ? (k - 0.8) * 6 : 0, -stride + 2 * stride * k] : [-16 + 30 * k, 1.2 + Math.sin(Math.PI * k) * 5.4 - 1.2 * k, stride - 2 * stride * EASE.easeInOutSine(k)]]); } return out; };
    act(m, 'walk', W, true, {
        root: wave(W, [0, 1, 0], { base: [0, -3, 0], turns: 2, phase: 0.15 }), right: foot(0), left: foot(0.5),
        body: { rotation: wave(W, [0, 7, 2], { base: [-8, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0, -5, -1.5], { base: [7, 0, 0], phase: -0.22 }) },
        right_arm: { rotation: wave(W, [26, 0, 0], { base: [2, 0, 9], phase: 0.25 }) }, left_arm: { rotation: wave(W, [-26, 0, 0], { base: [2, 0, -9], phase: 0.25 }) },
        right_forearm: { rotation: wave(W, [10, 0, 0], { base: [30, 0, 0], phase: 0.3 }) }, left_forearm: { rotation: wave(W, [-10, 0, 0], { base: [30, 0, 0], phase: 0.3 }) },
        mane_top: { rotation: wave(W, [3, 0, 0], { base: [3, 0, 0], turns: 2, phase: 0.35 }) }, mane_back: { rotation: wave(W, [4, 0, 0], { base: [3, 0, 0], turns: 2, phase: 0.4 }) }, mane_tail: { rotation: wave(W, [6, 0, 2], { base: [4, 0, 0], turns: 2, phase: 0.5 }) },
        front_pelt: { rotation: wave(W, [7, 0, 0], { base: [8, 0, 0], turns: 2, phase: 0.1 }) }, back_pelt: { rotation: wave(W, [7, 0, 0], { base: [-8, 0, 0], turns: 2, phase: 0.35 }) },
        right_pelt: { rotation: wave(W, [6, 0, 0], { base: [0, 0, 3], phase: 0.25 }) }, left_pelt: { rotation: wave(W, [-6, 0, 0], { base: [0, 0, -3], phase: 0.25 }) },
    });

    // Los ataques. aviso: hasta dónde llega y cuándo (en el juego, el aviso dura w tics). golpe: desde ahí
    const pair = (id, w, wind, hit) => {
        const W2 = w / 20, end = {}, from = {};
        act(m, 'wind_' + id, W2, 'hold', wind(W2));
        const a = wind(W2), last = track => track[track.length - 1][1];
        for (const b in a) from[b] = Array.isArray(a[b]) ? last(a[b]) : last(a[b].rotation);
        const g = hit(from);
        // Lo que el aviso movió y el golpe no dice, vuelve solo a su sitio
        for (const b in from) if (!g.moves[b]) g.moves[b] = ['root', 'right', 'left'].includes(b) ? pos([0, ...from[b]], [g.length * 0.6, 0, 0, 0, 'easeInOutSine'], [g.length, 0, 0, 0]) : rot([0, ...from[b]], [g.length * 0.6, 0, 0, 0, 'easeInOutSine'], [g.length, 0, 0, 0]);
        act(m, 'hit_' + id, g.length, false, g.moves);
    };
    const go = (from, ...more) => rot([0, ...from], ...more);

    // Puñetazo: echa el brazo atrás con todo el cuerpo, y lo mete dando un paso
    pair('uvogin_strike', 15, w => ({
        root: pos([0, 0, 0, 0], [w * 0.8, 1, -4, 4, 'easeOutQuad'], [w, 1, -4.4, 4.4]), right: pos([0, 0, 0, 0], [w * 0.5, -6, 1.6, 4, 'easeOutQuad'], [w * 0.8, 0, 0, 7, 'easeInQuad'], [w, 0, 0, 7]), left: pos([0, 0, 0, 0], [w, 0, 0, -3, 'easeInOutSine']),
        body: rot([0, 0, 0, 0], [w * 0.8, 6, -38, 4, 'easeOutQuad'], [w, 7, -41, 4]), head: rot([0, 0, 0, 0], [w * 0.8, -4, 34, 0, 'easeOutQuad'], [w, -4, 36, 0]), jaw: rot([0, 0, 0, 0], [w, -5, 0, 0]),
        right_arm: rot([0, ...REST.arm], [w * 0.8, -52, 0, 26, 'easeOutQuad'], [w, -56, 0, 28]), right_forearm: rot([0, ...REST.fore], [w * 0.8, 104, 0, 0, 'easeOutQuad'], [w, 108, 0, 0]),
        left_arm: rot([0, 4, 0, -7], [w * 0.8, 52, 0, -6, 'easeOutQuad'], [w, 54, 0, -6]), left_forearm: rot([0, 16, 0, 0], [w * 0.8, 62, 0, 0, 'easeOutQuad'], [w, 64, 0, 0]),
        mane_back: rot([0, 0, 0, 0], [w, -4, 4, 0]), mane_tail: rot([0, 0, 0, 0], [w, -6, 8, 0]),
    }), f => ({ length: 0.9, moves: {
        root: pos([0, ...f.root], [0.1, -0.6, -6, -8, 'easeOutQuad'], [0.35, -0.6, -6.4, -8], [0.9, 0, 0, 0, 'easeInOutSine']), right: pos([0, ...f.right], [0.1, -10, 1, -1], [0.35, -10, 1, -1], [0.6, -4, 2, 0, 'easeInOutSine'], [0.9, 0, 0, 0, 'easeInOutSine']), left: pos([0, ...f.left], [0.04, 8, 2, -10], [0.1, 0, 0, -16], [0.45, 0, 0, -16], [0.65, -6, 2, -7, 'easeInOutSine'], [0.9, 0, 0, 0, 'easeInOutSine']),
        body: go(f.body, [0.1, -16, 44, -4, 'easeOutBack'], [0.35, -15, 41, -4], [0.9, 0, 0, 0, 'easeInOutSine']), head: go(f.head, [0.1, 12, -34, 0, 'easeOutQuad'], [0.35, 11, -32, 0], [0.9, 0, 0, 0, 'easeInOutSine']), jaw: go(f.jaw, [0.08, -20, 0, 0], [0.4, -14, 0, 0], [0.9, 0, 0, 0]),
        right_arm: go(f.right_arm, [0.05, 30, 0, 14], [0.1, 98, -8, 4, 'easeOutQuad'], [0.35, 94, -8, 4], [0.9, ...REST.arm, 'easeInOutSine']), right_forearm: go(f.right_forearm, [0.05, 80, 0, 0], [0.1, 4, 0, 0, 'easeOutQuad'], [0.35, 8, 0, 0], [0.9, ...REST.fore, 'easeInOutSine']),
        left_arm: go(f.left_arm, [0.12, -34, 0, -20, 'easeOutQuad'], [0.35, -32, 0, -20], [0.9, 4, 0, -7, 'easeInOutSine']), left_forearm: go(f.left_forearm, [0.12, 80, 0, 0, 'easeOutQuad'], [0.35, 76, 0, 0], [0.9, 16, 0, 0, 'easeInOutSine']),
        mane_back: go(f.mane_back, [0.18, 18, -6, 0, 'easeOutQuad'], [0.45, -6, 0, 0, 'easeInOutSine'], [0.9, 0, 0, 0, 'easeInOutSine']), mane_tail: go(f.mane_tail, [0.22, 30, -10, 0, 'easeOutQuad'], [0.5, -10, 0, 0, 'easeInOutSine'], [0.9, 0, 0, 0, 'easeInOutSine']),
        front_pelt: rot([0, 0, 0, 0], [0.12, 24, 0, 0, 'easeOutQuad'], [0.5, 6, 0, 0, 'easeInOutSine'], [0.9, 0, 0, 0]), back_pelt: rot([0, 0, 0, 0], [0.16, -30, 0, 0, 'easeOutQuad'], [0.5, -4, 0, 0, 'easeInOutSine'], [0.9, 0, 0, 0]),
    } }));

    // Big Bang Impact: el brazo sube despacio, tiembla arriba, y el puño entra en el suelo
    const shake = (t, w, base, k) => { const out = []; for (let i = 0; i <= 8; i++) out.push([t + (w - t) * i / 8, ...base.map((v, j) => v + (i % 2 ? 1 : -1) * k[j] * (i === 8 ? 0 : 1)), 'linear']); return out; };
    pair('big_bang', 32, w => ({
        root: pos([0, 0, 0, 0], [w * 0.25, 0, -7, 1, 'easeInOutSine'], [w * 0.65, 0, 0.4, 4, 'easeInOutSine'], [w, 0, 0.6, 5]), right: pos([0, 0, 0, 0], [w * 0.25, 0, 0, 0], [w * 0.5, -8, 2, 5, 'easeInOutSine'], [w * 0.65, 0, 0, 9, 'easeInQuad'], [w, 0, 0, 9]), left: pos([0, 0, 0, 0], [w, 0, 0, -3, 'easeInOutSine']),
        body: rot([0, 0, 0, 0], [w * 0.25, -20, 16, 0, 'easeInOutSine'], [w * 0.65, 18, -30, -6, 'easeInOutSine'], ...shake(w * 0.68, w, [20, -34, -7], [0.8, 0, 0.5])), head: rot([0, 0, 0, 0], [w * 0.25, 4, -12, 0, 'easeInOutSine'], [w * 0.65, -24, 26, 4, 'easeInOutSine'], [w, -26, 30, 4]),
        jaw: rot([0, 0, 0, 0], [w * 0.65, -4, 0, 0], [w, -24, 0, 0, 'easeInQuad']),
        right_arm: rot([0, ...REST.arm], [w * 0.25, 34, 0, -4, 'easeInOutSine'], [w * 0.65, 168, 0, 20, 'easeInOutSine'], ...shake(w * 0.68, w, [176, 0, 22], [1.6, 0, 1])), right_forearm: rot([0, ...REST.fore], [w * 0.25, 60, 0, 0, 'easeInOutSine'], [w * 0.65, 48, 0, 0, 'easeInOutSine'], [w, 54, 0, 0]),
        left_arm: rot([0, 4, 0, -7], [w * 0.25, 20, 0, -8, 'easeInOutSine'], [w * 0.65, 66, 0, -14, 'easeInOutSine'], [w, 70, 0, -14]), left_forearm: rot([0, 16, 0, 0], [w * 0.65, 34, 0, 0, 'easeInOutSine'], [w, 36, 0, 0]),
        ...Object.fromEntries(['mane_right', 'mane_left'].map((n, i) => [n, rot([0, 0, 0, 0], [w * 0.65, 0, 0, i ? 4 : -4], [w, 0, 0, i ? 12 : -12, 'easeInQuad'])])), mane_back: rot([0, 0, 0, 0], [w * 0.65, 6, 0, 0], [w, 22, 0, 0, 'easeInQuad']), mane_tail: rot([0, 0, 0, 0], [w * 0.65, 8, 0, 0], [w, 34, 0, 0, 'easeInQuad']),
    }), f => ({ length: 1.7, moves: {
        root: pos([0, ...f.root], [0.05, 0, 1, 0], [0.12, 0, -15, -8, 'easeInQuad'], [0.18, 0, -16, -8], [0.8, 0, -15, -8, 'easeInOutSine'], [1.35, 0, -4, -2, 'easeInOutSine'], [1.7, 0, 0, 0, 'easeInOutSine']),
        right: pos([0, ...f.right], [0.12, -20, 2.6, 9], [0.8, -20, 2.6, 9], [1.15, -8, 3, 4, 'easeInOutSine'], [1.35, 0, 0, 0, 'easeInQuad'], [1.7, 0, 0, 0]), left: pos([0, ...f.left], [0.06, 10, 4, -10], [0.12, 0, 0, -16, 'easeInQuad'], [1.2, 0, 0, -16], [1.45, -6, 2.4, -7, 'easeInOutSine'], [1.7, 0, 0, 0, 'easeInQuad']),
        body: go(f.body, [0.12, -54, 26, 0, 'easeInQuad'], [0.18, -60, 28, 0, 'easeOutQuad'], [0.3, -56, 26, 0], [0.8, -54, 26, 0], [1.35, -10, 4, 0, 'easeInOutSine'], [1.7, 0, 0, 0, 'easeInOutSine']), head: go(f.head, [0.12, 30, -14, 0], [0.8, 34, -14, 0], [1.35, 4, 0, 0, 'easeInOutSine'], [1.7, 0, 0, 0]), jaw: go(f.jaw, [0.1, -30, 0, 0], [0.5, -22, 0, 0], [0.9, 0, 0, 0], [1.7, 0, 0, 0]),
        right_arm: go(f.right_arm, [0.06, 150, 0, 10], [0.12, 74, 0, -4, 'easeInQuad'], [0.8, 72, 0, -4], [1.35, 20, 0, 8, 'easeInOutSine'], [1.7, ...REST.arm, 'easeInOutSine']), right_forearm: go(f.right_forearm, [0.12, 6, 0, 0, 'easeInQuad'], [0.8, 8, 0, 0], [1.35, 40, 0, 0, 'easeInOutSine'], [1.7, ...REST.fore, 'easeInOutSine']),
        left_arm: go(f.left_arm, [0.12, -30, 0, -34, 'easeOutQuad'], [0.8, -24, 0, -30], [1.35, 0, 0, -12, 'easeInOutSine'], [1.7, 4, 0, -7]), left_forearm: go(f.left_forearm, [0.12, 40, 0, 0], [0.8, 44, 0, 0], [1.7, 16, 0, 0, 'easeInOutSine']),
        ...Object.fromEntries(['mane_right', 'mane_left'].map((n, i) => [n, go(f[n], [0.16, 0, 0, i ? 26 : -26, 'easeOutQuad'], [0.5, 0, 0, i ? -6 : 6, 'easeInOutSine'], [0.9, 0, 0, 0, 'easeInOutSine'], [1.7, 0, 0, 0])])),
        mane_back: go(f.mane_back, [0.18, 54, 0, 0, 'easeOutQuad'], [0.5, -4, 0, 0, 'easeInOutSine'], [1.7, 0, 0, 0]), mane_tail: go(f.mane_tail, [0.2, 60, 0, 0, 'easeOutQuad'], [0.55, -14, 0, 0, 'easeInOutSine'], [1.7, 0, 0, 0]), mane_top: rot([0, 0, 0, 0], [0.16, 20, 0, 0, 'easeOutQuad'], [0.5, -6, 0, 0, 'easeInOutSine'], [1.7, 0, 0, 0]),
        front_pelt: rot([0, 0, 0, 0], [0.14, 44, 0, 0], [0.8, 40, 0, 0], [1.7, 0, 0, 0, 'easeInOutSine']), back_pelt: rot([0, 0, 0, 0], [0.16, -40, 0, 0, 'easeOutQuad'], [0.5, 10, 0, 0, 'easeInOutSine'], [1.7, 0, 0, 0]),
    } }));

    // Embestida: se agacha, escarba con el pie y sale con el hombro por delante. El golpe es la carrera, que se repite
    const H = pos;
    pair('bull_charge', 22, w => ({
        root: H([0, 0, 0, 0], [w * 0.4, 0, -11, 5, 'easeOutQuad'], [w, 0, -12.6, 7, 'easeInOutSine']), left: H([0, 0, 0, 0], [w * 0.4, 0, 0, -6, 'easeInOutSine'], [w, 0, 0, -6]),
        right: H([0, 0, 0, 0], [w * 0.3, -10, 3, 6], [w * 0.42, -14, 3, 13, 'easeInOutSine'], [w * 0.52, -6, 4, 4, 'easeInOutSine'], [w * 0.64, -14, 2.4, 14, 'easeInQuad'], [w * 0.74, -6, 4, 4, 'easeInOutSine'], [w * 0.88, -16, 2.6, 14, 'easeInQuad'], [w, -18, 2.6, 15]),
        body: rot([0, 0, 0, 0], [w * 0.4, -44, 16, 0, 'easeOutQuad'], [w, -52, 20, 4, 'easeInOutSine']), head: rot([0, 0, 0, 0], [w * 0.4, 40, -12, 0, 'easeOutQuad'], [w, 46, -16, 0]), jaw: rot([0, 0, 0, 0], [w, -12, 0, 0]),
        right_arm: rot([0, ...REST.arm], [w * 0.4, 40, 0, 10, 'easeOutQuad'], [w, 46, 0, 8]), right_forearm: rot([0, ...REST.fore], [w * 0.4, 92, 0, 0, 'easeOutQuad'], [w, 100, 0, 0]),
        left_arm: rot([0, 4, 0, -7], [w * 0.4, 10, 0, -22, 'easeOutQuad'], [w, -6, 0, -24]), left_forearm: rot([0, 16, 0, 0], [w * 0.4, 60, 0, 0, 'easeOutQuad'], [w, 72, 0, 0]),
        front_pelt: rot([0, 0, 0, 0], [w, 34, 0, 0]), back_pelt: rot([0, 0, 0, 0], [w, -6, 0, 0]),
    }), f => ({ length: 0.5, moves: {} }));
    const R = 0.5, dash = shift => { const out = []; for (let i = 0; i <= 10; i++) { const u = (i / 10 + shift) % 1, on = u < 0.42, k = on ? u / 0.42 : (u - 0.42) / 0.58; out.push([+(R * i / 10).toFixed(3), on ? [k > 0.6 ? -26 * (k - 0.6) / 0.4 : 0, k > 0.6 ? (k - 0.6) * 5 : 0, -13 + 28 * k] : [-26 + 26 * k, 2 + Math.sin(Math.PI * k) * 10 - 2 * k, 15 - 28 * EASE.easeInOutSine(k)]]); } return out; };
    // Arranca con el pie derecho detrás, que es donde lo deja el aviso
    const GO = 0.42, step = (amp, o) => wave(R, amp, { ...o, phase: (o.phase || 0) - GO * (o.turns || 1) });
    act(m, 'hit_bull_charge', R, true, {
        root: step([0, 1.6, 0], { base: [0, -8, -2], turns: 2, phase: 0.1 }), right: dash(GO), left: dash(GO + 0.5),
        body: { rotation: step([0, 6, 3], { base: [-46, 26, 6], phase: -0.25 }) }, head: { rotation: step([2, -4, 0], { base: [38, -22, 0], phase: -0.2 }) }, jaw: { rotation: [[0, [-26, 0, 0]]] },
        right_arm: { rotation: step([6, 0, 0], { base: [58, 0, 6], phase: 0.25 }) }, right_forearm: { rotation: [[0, [104, 0, 0]]] }, left_arm: { rotation: step([30, 0, 0], { base: [-14, 0, -20], phase: 0.25 }) }, left_forearm: { rotation: step([10, 0, 0], { base: [76, 0, 0], phase: 0.3 }) },
        mane_top: { rotation: step([4, 0, 0], { base: [22, 0, 0], turns: 2 }) }, mane_back: { rotation: step([6, 0, 3], { base: [44, 0, 0], turns: 2, phase: 0.2 }) }, mane_tail: { rotation: step([9, 0, 4], { base: [30, 0, 0], turns: 2, phase: 0.35 }) },
        mane_right: { rotation: step([0, 4, 0], { base: [0, -16, 0], turns: 2, phase: 0.1 }) }, mane_left: { rotation: step([0, 4, 0], { base: [0, 16, 0], turns: 2, phase: 0.1 }) },
        front_pelt: { rotation: step([10, 0, 0], { base: [34, 0, 0], turns: 2, phase: 0.2 }) }, back_pelt: { rotation: step([10, 0, 0], { base: [-26, 0, 0], turns: 2, phase: 0.3 }) },
    });

    // Pedrada: mete las dos manos en el suelo, tira hacia arriba y la lanza por encima de la cabeza
    const two = (r, l) => l;
    pair('boulder', 22, w => ({
        root: pos([0, 0, 0, 0], [w * 0.3, 0, -16, 3, 'easeInOutSine'], [w * 0.48, 0, -16.6, 3], [w * 0.8, 0, -1, 5, 'easeOutQuad'], [w, 0, -2, 6]), right: pos([0, 0, 0, 0], [w * 0.3, 0, 0, 2, 'easeInOutSine'], [w, 0, 0, 2]), left: pos([0, 0, 0, 0], [w * 0.3, 0, 0, -2, 'easeInOutSine'], [w, 0, 0, -2]),
        body: rot([0, 0, 0, 0], [w * 0.3, -62, 0, 0, 'easeInOutSine'], ...[0.36, 0.42, 0.48].map((u, i) => [w * u, -62 + (i % 2 ? 2 : -2), i % 2 ? 2 : -2, 0]), [w * 0.8, 16, 0, 0, 'easeOutQuad'], [w, 22, 0, 0]), head: rot([0, 0, 0, 0], [w * 0.3, 26, 0, 0, 'easeInOutSine'], [w * 0.48, 30, 0, 0], [w * 0.8, -8, 0, 0, 'easeOutQuad'], [w, -14, 0, 0]), jaw: rot([0, 0, 0, 0], [w * 0.48, -6, 0, 0], [w * 0.8, -20, 0, 0], [w, -10, 0, 0]),
        right_arm: rot([0, ...REST.arm], [w * 0.3, 66, 0, 12, 'easeInOutSine'], [w * 0.48, 66, 0, 10], [w * 0.8, 170, 0, 6, 'easeOutQuad'], [w, 178, 0, 6]), left_arm: rot([0, 4, 0, -7], [w * 0.3, 66, 0, -12, 'easeInOutSine'], [w * 0.48, 66, 0, -10], [w * 0.8, 170, 0, -6, 'easeOutQuad'], [w, 178, 0, -6]),
        right_forearm: rot([0, ...REST.fore], [w * 0.3, 18, 0, 0], [w * 0.48, 26, 0, 0], [w * 0.8, 44, 0, 0, 'easeOutQuad'], [w, 58, 0, 0]), left_forearm: rot([0, 16, 0, 0], [w * 0.3, 18, 0, 0], [w * 0.48, 26, 0, 0], [w * 0.8, 44, 0, 0, 'easeOutQuad'], [w, 58, 0, 0]),
        front_pelt: rot([0, 0, 0, 0], [w * 0.3, 46, 0, 0], [w * 0.8, 0, 0, 0], [w, 0, 0, 0]), mane_back: rot([0, 0, 0, 0], [w * 0.3, 20, 0, 0], [w * 0.9, -8, 0, 0, 'easeInOutSine'], [w, -4, 0, 0]),
    }), f => ({ length: 1.1, moves: {
        root: pos([0, ...f.root], [0.12, 0, -7, -8, 'easeInQuad'], [0.35, 0, -8, -8, 'easeOutQuad'], [1.1, 0, 0, 0, 'easeInOutSine']), right: pos([0, ...f.right], [0.12, -14, 2, 4], [0.4, -14, 2, 4], [0.8, -4, 2, 1, 'easeInOutSine'], [1.1, 0, 0, 0, 'easeInQuad']), left: pos([0, ...f.left], [0.06, 8, 3, -8], [0.12, 0, 0, -13], [0.55, 0, 0, -13], [0.85, -4, 2, -5, 'easeInOutSine'], [1.1, 0, 0, 0, 'easeInQuad']),
        body: go(f.body, [0.12, -40, 0, 0, 'easeInQuad'], [0.22, -50, 0, 0, 'easeOutQuad'], [0.45, -44, 0, 0], [1.1, 0, 0, 0, 'easeInOutSine']), head: go(f.head, [0.12, 24, 0, 0], [0.45, 30, 0, 0], [1.1, 0, 0, 0, 'easeInOutSine']), jaw: go(f.jaw, [0.1, -28, 0, 0], [0.5, -10, 0, 0], [1.1, 0, 0, 0]),
        right_arm: go(f.right_arm, [0.12, 104, 0, 2, 'easeInQuad'], [0.24, 58, 0, 0, 'easeOutQuad'], [0.45, 52, 0, 2], [1.1, ...REST.arm, 'easeInOutSine']), left_arm: go(f.left_arm, [0.12, 104, 0, -2, 'easeInQuad'], [0.24, 58, 0, 0, 'easeOutQuad'], [0.45, 52, 0, -2], [1.1, 4, 0, -7, 'easeInOutSine']),
        right_forearm: go(f.right_forearm, [0.12, 10, 0, 0, 'easeInQuad'], [0.45, 14, 0, 0], [1.1, ...REST.fore, 'easeInOutSine']), left_forearm: go(f.left_forearm, [0.12, 10, 0, 0, 'easeInQuad'], [0.45, 14, 0, 0], [1.1, 16, 0, 0, 'easeInOutSine']),
        mane_back: go(f.mane_back, [0.2, 40, 0, 0, 'easeOutQuad'], [0.5, -6, 0, 0, 'easeInOutSine'], [1.1, 0, 0, 0]), mane_tail: rot([0, 0, 0, 0], [0.24, 40, 0, 0, 'easeOutQuad'], [0.55, -10, 0, 0, 'easeInOutSine'], [1.1, 0, 0, 0]), front_pelt: go(f.front_pelt, [0.14, 34, 0, 0], [0.45, 30, 0, 0], [1.1, 0, 0, 0, 'easeInOutSine']),
    } }));

    // Rugido: coge aire hacia atrás y lo suelta todo; la melena se le abre
    pair('roar', 28, w => ({
        root: pos([0, 0, 0, 0], [w * 0.7, 0, 1.4, 4, 'easeInOutSine'], [w, 0, 1.6, 5]), right: pos([0, 0, 0, 0], [w * 0.3, 0, 2, 3, 'easeInOutSine'], [w * 0.45, 0, 0, 5, 'easeInQuad'], [w, 0, 0, 5]), left: pos([0, 0, 0, 0], [w, 0, 0, -3, 'easeInOutSine']),
        body: rot([0, 0, 0, 0], [w * 0.7, 20, 0, 0, 'easeInOutSine'], [w, 26, 0, 0]), head: rot([0, 0, 0, 0], [w * 0.7, 22, 0, 0, 'easeInOutSine'], [w, 26, 0, 0]), jaw: rot([0, 0, 0, 0], [w * 0.7, -14, 0, 0], [w, -8, 0, 0]),
        right_arm: rot([0, ...REST.arm], [w * 0.7, -34, 0, 30, 'easeInOutSine'], [w, -42, 0, 34]), left_arm: rot([0, 4, 0, -7], [w * 0.7, -34, 0, -30, 'easeInOutSine'], [w, -42, 0, -34]), right_forearm: rot([0, ...REST.fore], [w, 70, 0, 0, 'easeInOutSine']), left_forearm: rot([0, 16, 0, 0], [w, 70, 0, 0, 'easeInOutSine']),
        mane_back: rot([0, 0, 0, 0], [w, -12, 0, 0]), mane_right: rot([0, 0, 0, 0], [w, 0, 0, 8]), mane_left: rot([0, 0, 0, 0], [w, 0, 0, -8]),
    }), f => { const L = 1.2, tremble = (base, k, n = 9) => { const out = []; for (let i = 0; i < n; i++) out.push([0.16 + i * 0.07, ...base.map((v, j) => v + (i % 2 ? 1 : -1) * k[j])]); return out; }; return { length: L, moves: {
        root: pos([0, ...f.root], [0.12, 0, -8, -5, 'easeOutBack'], [0.78, 0, -8.4, -5], [L, 0, 0, 0, 'easeInOutSine']), right: pos([0, ...f.right], [0.78, 0, 0, 5], [1, -4, 2, 2], [L, 0, 0, 0]), left: pos([0, ...f.left], [0.1, 0, 0, -9], [0.78, 0, 0, -9], [1, -4, 2, -4], [L, 0, 0, 0]),
        body: go(f.body, [0.12, -26, 0, 0, 'easeOutBack'], ...tremble([-27, 0, 0], [1.4, 0.8, 0]), [L, 0, 0, 0, 'easeInOutSine']), head: go(f.head, [0.12, 24, 0, 0, 'easeOutBack'], ...tremble([25, 0, 0], [1.6, 1.4, 1]), [L, 0, 0, 0, 'easeInOutSine']), jaw: go(f.jaw, [0.1, -44, 0, 0, 'easeOutQuad'], ...tremble([-42, 0, 0], [3, 0, 0]), [1, -6, 0, 0], [L, 0, 0, 0]),
        right_arm: go(f.right_arm, [0.14, 24, 0, 52, 'easeOutBack'], [0.78, 22, 0, 54], [L, ...REST.arm, 'easeInOutSine']), left_arm: go(f.left_arm, [0.14, 24, 0, -52, 'easeOutBack'], [0.78, 22, 0, -54], [L, 4, 0, -7, 'easeInOutSine']), right_forearm: go(f.right_forearm, [0.14, 62, 0, 0], [0.78, 66, 0, 0], [L, ...REST.fore, 'easeInOutSine']), left_forearm: go(f.left_forearm, [0.14, 62, 0, 0], [0.78, 66, 0, 0], [L, 16, 0, 0, 'easeInOutSine']),
        mane_top: rot([0, 0, 0, 0], [0.14, -16, 0, 0, 'easeOutBack'], ...tremble([-15, 0, 0], [2, 0, 0]), [L, 0, 0, 0, 'easeInOutSine']), mane_right: go(f.mane_right, [0.14, 0, 12, -14, 'easeOutBack'], ...tremble([0, 12, -13], [0, 0, 2]), [L, 0, 0, 0, 'easeInOutSine']), mane_left: go(f.mane_left, [0.14, 0, -12, 14, 'easeOutBack'], ...tremble([0, -12, 13], [0, 0, 2]), [L, 0, 0, 0, 'easeInOutSine']),
        mane_back: go(f.mane_back, [0.16, 44, 0, 0, 'easeOutBack'], ...tremble([42, 0, 0], [3, 0, 0]), [L, 0, 0, 0, 'easeInOutSine']), mane_tail: rot([0, 0, 0, 0], [0.18, 30, 0, 0, 'easeOutBack'], ...tremble([28, 0, 0], [4, 0, 2], 8).map(k => [k[0] + 0.05, ...k.slice(1)]), [L, 0, 0, 0, 'easeInOutSine']),
        back_pelt: rot([0, 0, 0, 0], [0.14, -22, 0, 0], [0.78, -20, 0, 0], [L, 0, 0, 0]), front_pelt: rot([0, 0, 0, 0], [0.14, 20, 0, 0], [0.78, 22, 0, 0], [L, 0, 0, 0]),
    } }; });

    // Doble sacudida: los dos puños a la vez por encima de la cabeza, y al suelo delante de él
    pair('double_ring', 24, w => ({
        root: pos([0, 0, 0, 0], [w * 0.3, 0, -8, 1, 'easeInOutSine'], [w * 0.8, 0, 1.4, 4, 'easeOutQuad'], [w, 0, 1.4, 5]), right: pos([0, 0, 0, 0], [w, 0, 0, 1]), left: pos([0, 0, 0, 0], [w, 0, 0, -1]),
        body: rot([0, 0, 0, 0], [w * 0.3, -24, 0, 0, 'easeInOutSine'], [w * 0.8, 20, 0, 0, 'easeOutQuad'], [w, 25, 0, 0]), head: rot([0, 0, 0, 0], [w * 0.3, 10, 0, 0], [w * 0.8, -22, 0, 0, 'easeOutQuad'], [w, -26, 0, 0]), jaw: rot([0, 0, 0, 0], [w * 0.8, -6, 0, 0], [w, -22, 0, 0]),
        right_arm: rot([0, ...REST.arm], [w * 0.3, 20, 0, 30, 'easeInOutSine'], [w * 0.8, 166, 0, 4, 'easeOutQuad'], [w, 176, 0, 0]), left_arm: rot([0, 4, 0, -7], [w * 0.3, 20, 0, -30, 'easeInOutSine'], [w * 0.8, 166, 0, -4, 'easeOutQuad'], [w, 176, 0, 0]),
        right_forearm: rot([0, ...REST.fore], [w * 0.3, 50, 0, 0], [w * 0.8, 52, 0, -14, 'easeOutQuad'], [w, 62, 0, -18]), left_forearm: rot([0, 16, 0, 0], [w * 0.3, 50, 0, 0], [w * 0.8, 52, 0, 14, 'easeOutQuad'], [w, 62, 0, 18]), mane_back: rot([0, 0, 0, 0], [w, 10, 0, 0]),
    }), f => ({ length: 1.5, moves: {
        root: pos([0, ...f.root], [0.05, 0, 2, 2], [0.12, 0, -18, -3, 'easeInQuad'], [0.18, 0, -19, -3], [0.75, 0, -18, -3], [1.5, 0, 0, 0, 'easeInOutSine']), right: pos([0, ...f.right], [1.5, 0, 0, 0]), left: pos([0, ...f.left], [1.5, 0, 0, 0]),
        body: go(f.body, [0.12, -56, 0, 0, 'easeInQuad'], [0.18, -62, 0, 0, 'easeOutQuad'], [0.3, -57, 0, 0], [0.75, -56, 0, 0], [1.5, 0, 0, 0, 'easeInOutSine']), head: go(f.head, [0.12, 30, 0, 0], [0.75, 36, 0, 0], [1.5, 0, 0, 0, 'easeInOutSine']), jaw: go(f.jaw, [0.1, -30, 0, 0], [0.6, -12, 0, 0], [1.5, 0, 0, 0]),
        right_arm: go(f.right_arm, [0.12, 70, 0, 4, 'easeInQuad'], [0.75, 68, 0, 6], [1.5, ...REST.arm, 'easeInOutSine']), left_arm: go(f.left_arm, [0.12, 70, 0, -4, 'easeInQuad'], [0.75, 68, 0, -6], [1.5, 4, 0, -7, 'easeInOutSine']), right_forearm: go(f.right_forearm, [0.12, 8, 0, 0, 'easeInQuad'], [0.75, 10, 0, 0], [1.5, ...REST.fore, 'easeInOutSine']), left_forearm: go(f.left_forearm, [0.12, 8, 0, 0, 'easeInQuad'], [0.75, 10, 0, 0], [1.5, 16, 0, 0, 'easeInOutSine']),
        mane_top: rot([0, 0, 0, 0], [0.16, 18, 0, 0, 'easeOutQuad'], [0.5, -5, 0, 0, 'easeInOutSine'], [1.5, 0, 0, 0]), mane_back: go(f.mane_back, [0.18, 50, 0, 0, 'easeOutQuad'], [0.5, -4, 0, 0, 'easeInOutSine'], [1.5, 0, 0, 0]), mane_tail: rot([0, 0, 0, 0], [0.2, 56, 0, 0, 'easeOutQuad'], [0.55, -12, 0, 0, 'easeInOutSine'], [1.5, 0, 0, 0]),
        front_pelt: rot([0, 0, 0, 0], [0.14, 48, 0, 0], [0.75, 46, 0, 0], [1.5, 0, 0, 0, 'easeInOutSine']), back_pelt: rot([0, 0, 0, 0], [0.16, -36, 0, 0, 'easeOutQuad'], [0.5, 8, 0, 0, 'easeInOutSine'], [1.5, 0, 0, 0]),
    } }));

    // Los tres últimos tics del aviso ya son la primera zancada: si no, al echar a correr daba un salto
    const warn = m.animations.wind_bull_charge, run = m.animations.hit_bull_charge.bones, L = warn.length, from = L - 0.15;
    for (const b of new Set([...Object.keys(warn.bones), ...Object.keys(run)])) for (const c of ['rotation', 'position']) {
        const w = warn.bones[b] && warn.bones[b][c], r = run[b] && run[b][c];
        if (!w && !r) continue;
        const rest = [0, 0, 0], keep = (w || [[0, rest]]).filter(k => k[0] < from - 1e-3);
        (warn.bones[b] = warn.bones[b] || {})[c] = [...keep, [+from.toFixed(4), w ? at(w, from) : rest], [L, r ? at(r, 0) : rest]];
    }

    // Los nombres comunes de nen_npc (wind_slam, hit_slam…), por si el código los pide sin mirar qué ataque es: los suyos, a la velocidad de siempre
    const copy = (name, from) => {
        const a = m.animations[from], long = m.animations[name].length, k = a.loop === true ? 1 : long / a.length, bones = {};
        for (const [b, tracks] of Object.entries(a.bones)) { bones[b] = {}; for (const [c, l] of Object.entries(tracks)) bones[b][c] = l.map(([t, v, e]) => [+(t * k).toFixed(4), v, e]); }
        m.animations[name] = { length: a.length * k, loop: a.loop, bones };
    };
    for (const [pose, own] of [['jab', 'uvogin_strike'], ['throw', 'boulder'], ['slam', 'big_bang'], ['crouch', 'bull_charge'], ['gather', 'roar'], ['aim', 'uvogin_strike']]) copy('wind_' + pose, 'wind_' + own);
    for (const [pose, own] of [['throw', 'boulder'], ['slam', 'big_bang'], ['release', 'roar'], ['aim', 'uvogin_strike']]) copy('hit_' + pose, 'hit_' + own);
    // Al frenar la embestida: los dos pies delante y el cuerpo que se le va
    go2('hit_leap', 0.65, false, [0, { root: [0, -9, -2], right: [0, 0, 6], left: [0, 0, -12], body: [-46, 22, 0], head: [38, -18, 0], jaw: [-26, 0, 0], right_arm: [58, 0, 8], right_forearm: [104, 0, 0], left_arm: [-14, 0, -20], left_forearm: [76, 0, 0], front_pelt: [34, 0, 0], back_pelt: [-26, 0, 0], mane_back: [44, 0, 0], mane_tail: [30, 0, 0] }],
        [0.14, { root: [0, -11, 4], right: [6, 0, -8], left: [0, 0, -13], body: [10, 10, 0], head: [0, -6, 0], jaw: [-16, 0, 0], right_arm: [20, 0, 40], right_forearm: [56, 0, 0], left_arm: [10, 0, -44], left_forearm: [50, 0, 0], front_pelt: [30, 0, 0], back_pelt: [-10, 0, 0], mane_back: [-10, 0, 0], mane_tail: [-6, 0, 0] }, OUT], [0.3, { root: [0, -9, 2], right: [0, 0, -7], left: [0, 0, -12], body: [-4, 6, 0], jaw: [-8, 0, 0], right_arm: [16, 0, 26], right_forearm: [40, 0, 0], left_arm: [12, 0, -28], left_forearm: [40, 0, 0], front_pelt: [14, 0, 0] }, IO], [0.65, {}, IO]);
};
