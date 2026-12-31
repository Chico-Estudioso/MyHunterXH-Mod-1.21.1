// Cómo se mueve Uvogin: pesa. Avisa mucho, tarda en subir el brazo y baja de golpe. Los pies no patinan: las piernas se calculan para que el tobillo se quede donde estaba.
// Aquí, +x lleva hacia delante lo que cuelga (brazos, piernas) y −x dobla hacia delante el tronco y la cabeza; +y adelanta el lado derecho.
// Cada ataque tiene dos gestos: wind_<ataque>, que acaba aguantando la postura, y hit_<ataque>.
'use strict';
const h = require('./humano');
const { wave } = require('./taller');
const { keys, both } = require('./gestos');
const EASE = {
    linear: u => u, easeInOutSine: u => (1 - Math.cos(Math.PI * u)) / 2, easeOutQuad: u => 1 - (1 - u) ** 2, easeInQuad: u => u * u, easeInCubic: u => u ** 3, easeOutCubic: u => 1 - (1 - u) ** 3,
    easeOutBack: u => 1 + 2.70158 * (u - 1) ** 3 + 1.70158 * (u - 1) ** 2,
};
const at = (track, t) => { // el valor de una pista en un momento
    if (t <= track[0][0]) return track[0][1];
    for (let i = 1; i < track.length; i++) if (t <= track[i][0]) { const [a, u] = track[i - 1], [b, v, e] = track[i], k = EASE[e || 'linear']((t - a) / (b - a)); return u.map((x, j) => x + (v[j] - x) * k); }
    return track[track.length - 1][1];
};
// Las piernas: cadera, rodilla y tobillo, vistos de lado
const HIP = [42, 0], KNEE = [25, -0.6], ANKLE = [4, 0.8], DEG = 180 / Math.PI;
const len = (a, b) => Math.hypot(a[0] - b[0], a[1] - b[1]), A = len(HIP, KNEE), B = len(KNEE, ANKLE), turn = (a, b) => Math.atan2(-(b[1] - a[1]), a[0] - b[0]); // 0 si cuelga recto, + hacia delante
const T0 = turn(HIP, KNEE), S0 = turn(KNEE, ANKLE);
const leg = (root, foot) => {
    const hip = [HIP[0] + root[1], HIP[1] + root[2]], ankle = [ANKLE[0] + foot[1], ANKLE[1] + foot[2]], D = Math.min(A + B - 0.02, len(hip, ankle)), aim = turn(hip, ankle);
    const t = aim + Math.acos((A * A + D * D - B * B) / (2 * A * D)), s = aim - Math.acos((B * B + D * D - A * A) / (2 * B * D));
    return [(t - T0) * DEG, (s - S0) * DEG - (t - T0) * DEG, -(s - S0) * DEG + (foot[0] || 0)];
};
const STEP = 0.05;
// root: por dónde va la cadera. feet: { right, left }, cada uno [punta del pie arriba o abajo, sube, se va hacia atrás]. Lo demás, tal cual
const act = (m, name, length, loop, { root = [[0, [0, 0, 0]]], right = [[0, [0, 0, 0]]], left = [[0, [0, 0, 0]]], ...bones }) => {
    const out = { ...bones }, times = [];
    for (let t = 0; t < length - 1e-6; t += STEP) times.push(+t.toFixed(3));
    times.push(length);
    out.root = { position: times.map(t => [t, at(root, t)]) };
    for (const [n, foot] of [['right', right], ['left', left]]) {
        const all = times.map(t => leg(at(root, t), at(foot, t))), side = k => -at(root, 0)[0] * 0 + k;
        out[n + '_leg'] = { rotation: times.map((t, i) => [t, [all[i][0], 0, side(-at(root, t)[0] * 1.4)]]) };
        out[n + '_shin'] = { rotation: times.map((t, i) => [t, [all[i][1], 0, 0]]) };
        out[n + '_foot'] = { rotation: times.map((t, i) => [t, [all[i][2], 0, side(at(root, t)[0] * 1.4)]]) };
    }
    m.animations[name] = { length, loop, bones: out };
};
const rot = (...k) => ({ rotation: keys(...k) }), pos = (...k) => keys(...k);
// Un gesto que empieza en reposo, y otro que sale de donde acabó el aviso y vuelve
const REST = { arm: [4, 0, 7], fore: [16, 0, 0] };

module.exports = m => {
    h.animate(m, { k: 2 });
    // Lo que nen_npc no sabe que tiene: antebrazos, rodillas y melena. Que no vaya tieso
    for (const [name, a] of Object.entries(m.animations)) if (!a.bones.right_forearm) for (const n of ['right', 'left']) a.bones[n + '_forearm'] = { rotation: [[0, [name === 'idle' ? 16 : 14, 0, 0]]] };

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
    act(m, 'hit_bull_charge', R, true, {
        root: wave(R, [0, 1.6, 0], { base: [0, -8, -2], turns: 2, phase: 0.1 }), right: dash(0), left: dash(0.5),
        body: { rotation: wave(R, [0, 6, 3], { base: [-46, 26, 6], phase: -0.25 }) }, head: { rotation: wave(R, [2, -4, 0], { base: [38, -22, 0], phase: -0.2 }) }, jaw: { rotation: [[0, [-26, 0, 0]]] },
        right_arm: { rotation: wave(R, [6, 0, 0], { base: [58, 0, 6], phase: 0.25 }) }, right_forearm: { rotation: [[0, [104, 0, 0]]] }, left_arm: { rotation: wave(R, [30, 0, 0], { base: [-14, 0, -20], phase: 0.25 }) }, left_forearm: { rotation: wave(R, [10, 0, 0], { base: [76, 0, 0], phase: 0.3 }) },
        mane_top: { rotation: wave(R, [4, 0, 0], { base: [22, 0, 0], turns: 2 }) }, mane_back: { rotation: wave(R, [6, 0, 3], { base: [44, 0, 0], turns: 2, phase: 0.2 }) }, mane_tail: { rotation: wave(R, [9, 0, 4], { base: [30, 0, 0], turns: 2, phase: 0.35 }) },
        mane_right: { rotation: wave(R, [0, 4, 0], { base: [0, -16, 0], turns: 2, phase: 0.1 }) }, mane_left: { rotation: wave(R, [0, 4, 0], { base: [0, 16, 0], turns: 2, phase: 0.1 }) },
        front_pelt: { rotation: wave(R, [10, 0, 0], { base: [34, 0, 0], turns: 2, phase: 0.2 }) }, back_pelt: { rotation: wave(R, [10, 0, 0], { base: [-26, 0, 0], turns: 2, phase: 0.3 }) },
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
};
