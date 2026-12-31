// Cómo se mueve Nana: al compás. La cuna rueda de verdad sobre los balancines y todo lo demás va colgado de ese vaivén, hasta que manda callar.
// Los tiempos los pone BreathEncounter: 1,1 s los juguetes que caen (22 tics), 2,4 s el latido en el que nadie se mueve (48), una nota cada 1,1 s (22) y
// hasta 2,8 s escuchando (56).
'use strict';
const s = require('./serpiente');
const { arm, smooth } = require('./brazos');
const { keys, wave } = { ...require('./gestos'), ...require('./taller') };
module.exports = (m, { right, HOLD, R0, THREADS }) => {
    const R3 = v => Math.round(v * 1000) / 1000, E = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad', TAU = Math.PI * 2;
    const left = arm({ name: 'left_arm', at: [-right.at[0], right.at[1], right.at[2]], pivot: [0, 40, 4], len: right.len, hint: [-1, -0.45, 0.35] });
    const flip = v => [-v[0], v[1], v[2]], turn = h => [h[0], -h[1], -(h[2] || 0)];
    const REST = { R: HOLD.R, H: HOLD.H, L: flip(HOLD.R), K: turn(HOLD.H), r: [0, 0, 0], p: [0, 0, 0] };
    const add = (name, length, loop, ...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; m.animations[name] = { length, loop, bones: out }; };
    // Momentos: { t, e, r del cuerpo, R y H (muñeca derecha y hacia dónde va la mano), L y K (la izquierda), w (lo que se balancean los juguetes) }
    const act = list => {
        const full = []; let was = { ...REST, w: 0 };
        for (const k of list) { was = { ...was, e: undefined, ...k }; full.push(was); }
        const out = { sway: { rotation: full.map(k => [k.t, k.r, k.e]) } };
        for (const [a, hand, dir, side] of [[right, 'R', 'H', 1], [left, 'L', 'K', -1]]) {
            const rest = a.aim(REST[hand], REST[dir]), body = k => ({ r: k.r, p: [0, 0, 0] });
            Object.assign(out, a.poses(rest, full.map(k => [k.t, k[hand], k[dir], k.e, body(k)])));
            THREADS.forEach((_, i) => { // cada hilo es un cuarto tramo que siempre mira al suelo
                const b = `${a.name.replace('arm', 'thread')}_${i + 1}`, still = [...rest, [-90, rest[2][1]]], all = smooth(s.poses([...a.names, b], -1, still, full.map(k => [k.t, [...a.aim(k[hand], k[dir], body(k)), [-90 + k.w * [1, -0.7, 0.8][i] * side, k[dir][1]]], k.e]), t => full.find(k => k.t === t).r), s.angles(-1, still));
                out[b] = all[b];
            });
        }
        return out;
    };
    const rock = l => ({ rock: { rotation: l.map(([t, a, e]) => [t, [a, 0, 0], e]), position: l.map(([t, a, e]) => [t, [0, 0, R3(R0 * a * Math.PI / 180)], e]) } });
    const head = l => ({ head: { rotation: keys(...l) } });
    const jaw = l => ({ jaw: { rotation: keys(...l.map(([t, v, e]) => [t, -v, 0, 0, e])) }, tongue: { rotation: keys(...l.map(([t, v, e]) => [t, v * 0.35, 0, 0, e])) } }); // + abre
    const fingers = (side, l) => { // un número para los cuatro, o uno por dedo: + cierra
        const out = {}, k = side === 'right' ? 1 : -1, of = (v, j) => Array.isArray(v) ? v[j] : v;
        for (let j = 0; j < 4; j++) {
            out[`${side}_finger_${j + 1}`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, j), of(v, j) < 0 ? (1.5 - j) * -of(v, j) * 0.35 * k : 0, 0, e])) };
            out[`${side}_finger_${j + 1}_tip`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, j) * 1.15, 0, 0, e])) };
        }
        out[`${side}_thumb`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, 0) * 0.4, -of(v, 0) * 0.4 * k, 0, e])) };
        return out;
    };
    const cap = (L, turns, a = 1) => Object.fromEntries([1, 2, 3].map(i => [`cap_${i}`, { rotation: wave(L, [(2 + i * 3) * a, 0, (3 + i * 3) * a], { phase: i * 0.13, turns }) }]));
    const soft = (L, turns, a = 1) => ({ drape: { rotation: wave(L, [5 * a, 0, 0], { phase: 0.2, turns }) }, chest: { rotation: wave(L, [2 * a, 0, 2.5 * a], { phase: 0.1, turns }) } });

    { // En reposo: se mece y canta. Una mano sube cuando la otra baja
        const L = 4.8, n = 24, list = [], q = t => TAU * 2 * t / L;
        for (let i = 0; i <= n; i++) {
            const t = R3(L * i / n), a = q(i === n ? 0 : t), up = Math.sin(a), dn = Math.sin(a - 0.7);
            list.push({ t, r: [0, 0, 4 * Math.sin(a / 2)], w: 9 * Math.cos(a), R: [25 + 2 * Math.cos(a), 64 + 6 * up, -24], H: [6 + 16 * dn, -12], L: [-25 + 2 * Math.cos(a), 64 - 6 * up, -24], K: [6 - 16 * dn, 12] });
        }
        const beat = p => Array.from({ length: 13 }, (_, i) => [R3(L * i / 12), 8 * Math.sin(q(L * (i % 12) / 12) - p)]);
        add('idle', L, true, act(list), rock(Array.from({ length: 17 }, (_, i) => [R3(L * i / 16), R3(5 * Math.sin(q(L * (i % 16) / 16)))])), head([[0, 0, 0, 0], [1.2, -4, 8, 6, E], [2.4, 2, 0, 0, E], [3.6, -4, -8, -6, E], [L, 0, 0, 0, E]]),
            jaw([[0, 5], [0.35, 24, E], [0.8, 12, E], [1.15, 28, E], [1.9, 4, E], [2.5, 20, E], [2.9, 9, E], [3.4, 30, E], [4.2, 14, E], [L, 5, E]]), fingers('right', beat(0.9)), fingers('left', beat(0.9 + Math.PI)), cap(L, 2), soft(L, 2));
    }
    { // Los juguetes caen (22 tics): sube las dos manos y las sacude hacia abajo
        const L = 2, H = 1.1, up = { R: [24, 92, -14], H: [58, -6], L: [-24, 92, -14], K: [58, 6] }, dn = { R: [23, 50, -32], H: [-34, -4], L: [-23, 50, -32], K: [-34, 4] };
        add('attack', L, false, act([{ t: 0 }, { t: 0.55, e: E, r: [9, 0, 0], w: 16, ...up }, { t: 0.9, e: E, r: [11, 0, 0], w: -10, R: [25, 95, -12], L: [-25, 95, -12] }, { t: H, e: IN, r: [-13, 0, 0], w: 34, ...dn }, { t: 1.28, e: OUT, r: [-11, 0, 0], w: -22, R: [23, 53, -31], L: [-23, 53, -31] }, { t: 1.5, e: E, w: 10 }, { t: L, e: E, ...REST, w: 0 }]),
            rock([[0, 0], [0.55, 7, E], [0.9, 8, E], [H, -7, IN], [1.5, -3, E], [L, 0, E]]), head([[0, 0, 0, 0], [0.6, 14, 0, 0, E], [0.9, 16, 0, 0], [H, -14, 0, 0, IN], [1.4, -8, 0, 0, E], [L, 0, 0, 0, E]]), jaw([[0, 5], [0.6, 2, E], [0.9, 2], [H, 40, IN], [1.35, 34], [L, 5, E]]),
            fingers('right', [[0, 0], [0.6, 40, E], [0.95, 44], [H, -20, IN], [1.4, -16], [L, 0, E]]), fingers('left', [[0, 0], [0.6, 40, E], [0.95, 44], [H, -20, IN], [1.4, -16], [L, 0, E]]), cap(L, 1, 2), soft(L, 1, 2));
    }
    { // Una nota de la serie (22 tics): la señala con una mano, la canta y vuelve. Se repite tantas veces como notas
        const L = 1.1;
        add('cast', L, false, act([{ t: 0 }, { t: 0.2, e: OUT, r: [3, 0, -5], w: 8, R: [22, 78, -26], H: [48, -8], L: [-27, 58, -20], K: [-6, 12] }, { t: 0.42, e: IN, r: [-5, 0, 4], w: 26, R: [14, 58, -36], H: [-14, -4], L: [-26, 66, -22], K: [20, 12] }, { t: 0.62, e: OUT, w: -14, R: [14, 61, -35] }, { t: L, e: E, ...REST, w: 0 }]),
            rock([[0, 0], [0.42, -4, E], [L, 0, E]]), head([[0, 0, 0, 0], [0.2, 6, 0, 6, OUT], [0.42, -8, 0, -4, IN], [L, 0, 0, 0, E]]), jaw([[0, 5], [0.2, 8, OUT], [0.42, 38, IN], [0.75, 30, E], [L, 5, E]]), fingers('right', [[0, 0], [0.2, [10, 6, 20, 34], E], [0.42, [-6, -10, 30, 48], IN], [0.7, [-4, -8, 30, 48]], [L, 0, E]]), fingers('left', [[0, 0], [0.4, 14, E], [L, 0, E]]), cap(L, 1, 1.6), soft(L, 1, 1.4));
    }
    { // El latido (48 tics): un dedo en los labios, la otra mano en alto, y se para todo. La cuna también. No respira nadie
        const L = 3.2, still = { r: [-7, 0, 0], w: 0, R: [6, 52, -20], H: [84, -14, -72], L: [-25, 62, -28], K: [66, 8, 0] };
        add('hush', L, false, act([{ t: 0 }, { t: 0.45, e: OUT, ...still, w: 12 }, { t: 0.7, e: E, w: -5 }, { t: 0.95, e: E, w: 0 }, { t: 2.4, w: 0 }, { t: L, e: E, ...REST }]), rock([[0, 0], [0.3, -2.5, OUT], [0.5, 0, E], [2.4, 0], [2.8, 2, E], [L, 0, E]]), head([[0, 0, 0, 0], [0.45, -7, -8, 0, OUT], [2.4, -7, -8, 0], [L, 0, 0, 0, E]]),
            jaw([[0, 5], [0.35, 0, OUT], [0.5, 5, E], [2.4, 5], [2.7, 26, E], [L, 5, E]]), fingers('right', [[0, 0], [0.4, [-2, 70, 74, 78], OUT], [2.4, [-2, 70, 74, 78]], [L, 0, E]]), fingers('left', [[0, 0], [0.4, -16, OUT], [2.4, -16], [L, 0, E]]), { cap_1: { rotation: keys([0, 0, 0, 0], [0.5, -10, 0, 0, OUT], [0.9, 0, 0, 0, E], [L, 0, 0, 0]) } });
    }
    { // Te toca (hasta 56 tics): la mano detrás de la oreja que no tiene, y la otra, abierta hacia ti
        const L = 2.8, ear = { r: [-9, 0, -8], R: [27, 66, -4], H: [72, -26, 30], L: [-14, 54, -36], K: [4, 6, 176] };
        add('listen', L, true, act([{ t: 0, ...ear, w: 4 }, { t: 0.7, e: E, r: [-10, 0, -9], w: -4, L: [-13, 56, -37] }, { t: 1.4, e: E, r: [-11, 0, -10], w: 4, L: [-14, 54, -36] }, { t: 2.1, e: E, r: [-10, 0, -9], w: -4, L: [-13, 56, -37] }, { t: L, e: E, ...ear, w: 4 }]),
            rock([[0, 0], [0.7, 1.6, E], [1.4, 0, E], [2.1, -1.6, E], [L, 0, E]]), head([[0, -4, -24, -14], [1.4, -6, -26, -18, E], [L, -4, -24, -14, E]]), jaw([[0, 0], [1.4, 3, E], [L, 0, E]]), fingers('right', [[0, 26], [1.4, 32, E], [L, 26, E]]), fingers('left', [[0, 4], [0.7, 14, E], [1.4, 4, E], [2.1, 14, E], [L, 4, E]]), cap(L, 1), soft(L, 1, 0.6));
    }
    { // A mitad de la canción: se agarra a la cuna, echa la cabeza atrás y la boca se le abre hasta donde no debería
        const L = 2.8, grab = { r: [-16, 0, 0], w: 0, R: [21, 54, -18], H: [-30, -8], L: [-21, 54, -18], K: [-30, 8] }, wide = { r: [15, 0, 0], w: 20, R: [36, 92, -10], H: [62, 24], L: [-36, 92, -10], K: [62, -24] };
        add('phase2', L, false, act([{ t: 0 }, { t: 0.6, e: E, ...grab }, { t: 0.85, e: OUT, ...wide }, { t: 1.15, e: E, r: [12, 0, 6], w: -20 }, { t: 1.45, e: E, r: [15, 0, -6], w: 20 }, { t: 1.85, e: E, r: [12, 0, 0], w: -10 }, { t: L, e: E, ...REST, w: 0 }]),
            rock([[0, 0], [0.6, -8, E], [0.9, 11, OUT], [1.3, -9, E], [1.7, 8, E], [2.2, -4, E], [L, 0, E]]), head([[0, 0, 0, 0], [0.6, -20, 0, 0, E], [0.85, 24, 0, 0, OUT], [1.15, 20, 0, 8, E], [1.45, 23, 0, -8, E], [1.85, 18, 0, 0, E], [L, 0, 0, 0, E]]), jaw([[0, 5], [0.6, 0, E], [0.85, 74, OUT], [1.15, 64, E], [1.45, 76, E], [1.85, 60, E], [2.3, 8, IN], [L, 5, E]]),
            fingers('right', [[0, 0], [0.6, 50, E], [0.85, -26, OUT], [1.85, -22], [L, 0, E]]), fingers('left', [[0, 0], [0.6, 50, E], [0.85, -26, OUT], [1.85, -22], [L, 0, E]]), cap(L, 2, 2.4), soft(L, 2, 2.2));
    }
    { // Se duerme: un bostezo con la mano delante, se arropa y la cuna se va parando sola
        const L = 4.4, yawn = { r: [8, 0, 0], w: 6, R: [12, 60, -22], H: [70, -22, -40], L: [-22, 56, -20], K: [-12, 12] }, tuck = { r: [-24, 0, 4], w: 0, R: [15, 47, -22], H: [-26, -30], L: [-15, 47, -22], K: [-26, 30] };
        add('death', L, 'hold', act([{ t: 0 }, { t: 0.7, e: E, ...yawn }, { t: 1.4, e: E, r: [10, 0, 0], w: -4 }, { t: 2.4, e: E, ...tuck }, { t: 3.3, e: E, r: [-27, 0, 5], w: 0 }, { t: L, r: [-27, 0, 5], w: 0 }]), rock([[0, 0], [0.6, 5, E], [1.4, -4, E], [2.2, 3, E], [3, -1.8, E], [3.7, 0.8, E], [L, 0, E]]),
            head([[0, 0, 0, 0], [0.8, 18, 0, 0, E], [1.4, 16, 0, 0], [2.4, -18, 0, 8, E], [3.3, -26, 0, 12, E], [L, -26, 0, 12]]), jaw([[0, 5], [0.8, 48, E], [1.35, 44], [2, 6, E], [2.8, 10, E], [3.4, 0, E], [L, 0]]), fingers('right', [[0, 0], [0.8, -8, E], [1.4, -8], [2.4, 40, E], [L, 44]]), fingers('left', [[0, 0], [2.4, 40, E], [L, 44]]), cap(L, 1, 0.8), soft(L, 1, 0.8));
    }
};
