// Cómo se mueve Brion: despacio, como lo que crece, menos dos cosas: los brazos al clavarse y la flor al abrirse. Los pies no se mueven nunca: no persigue.
// Los golpes caen cuando los marca BreathEncounter: 1,3 s el de debajo de ti (26 tics; los brazos se clavan aquí y la raíz sale allí), 1,7 s los radios
// (34 tics) y 2,3 s la sed (46 tics), que es lo que está abierta.
'use strict';
const s = require('./serpiente');
const { both, keys, wave } = { ...require('./gestos'), ...require('./taller') };
module.exports = (m, { REST }) => {
    const R = v => Math.round(v * 1000) / 1000, E = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad';
    const add = (name, length, loop, ...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; m.animations[name] = { length, loop, bones: out }; };
    const later = (l, d) => l.map(([t, ...v], i) => [i === 0 || i === l.length - 1 ? t : R(Math.min(l[l.length - 1][0] - 0.001, t + d)), ...v]);
    const h = (...rise) => rise.map((r, i) => [r, REST[i][1]]); // un brazo, dicho solo por lo que sube cada tramo
    const UP = h(66, 62, 52, 36, 14, -14, -40), DOWN = h(44, 24, -40, -78, -86, -88, -88), FLAT = h(10, -44, -80, -76, -48, -10, 4), GIVE = h(20, 8, 0, 6, 16, 26, 34), HUG = h(24, -30, -84, -80, -50, -20, 0), HIGH = h(74, 70, 66, 60, 50, 34, 10);
    // Los brazos: l para el derecho y, si se da, otra lista para el izquierdo
    const arm = (id, l, l2 = l) => {
        const one = (list, side) => { const all = both(s.poses(s.names(`right_arm_${id}`, 7), -1, REST, list)); return Object.fromEntries(Object.entries(all).filter(([k]) => k.includes(side))); };
        return { ...one(l, 'right'), ...one(l2, 'left') };
    };
    const arms = (l, lag = 0) => ({ ...arm('a', l), ...arm('b', lag ? l.map(([t, v, e], i) => [i === 0 || i === l.length - 1 ? t : R(t + lag), v, e]) : l) });
    const hand = l => { const out = {}; for (const id of ['a', 'b']) [-1, 0, 1].forEach((k, j) => { out[`right_arm_${id}_finger_${j + 1}`] = { rotation: keys(...l.map(([t, v, e]) => [t, (j === 1 ? -v : v) * 0.8, k * v * 0.5, 0, e])) }; }); return both(out); }; // + abre la mano
    // La flor: [t, cuánto se abre de 0 a 1, curva]. Los pétalos, uno detrás de otro; las puntas, un poco después.
    const bloom = (l, lag = 0.03) => {
        const out = {};
        for (let k = 1; k <= 6; k++) {
            out[`petal_${k}`] = { rotation: keys(...later(l, lag * (k % 6)).map(([t, v, e]) => [t, -46 * v, 0, 0, e])) };
            out[`petal_${k}_tip`] = { rotation: keys(...later(l, lag * (k % 6) + 0.06).map(([t, v, e]) => [t, -74 * v, 0, 0, e])) };
            out[`sepal_${k}`] = { rotation: keys(...later(l, 0.02 * k).map(([t, v, e]) => [t, -40 * v, 0, 0, e])) };
        }
        return out;
    };
    const tongues = l => { const out = {}; for (let k = 1; k <= 3; k++) { out[`tongue_${k}`] = { scale: keys(...later(l, 0.04 * k).map(([t, v, e]) => [t, 1, v, 1, e])), rotation: keys(...later(l, 0.05 * k).map(([t, v, , a = 0]) => [t, a * [1, -0.7, 0.5][k - 1], 0, a * [0.4, 1, -1][k - 1], E])) }; } return out; };
    const stem = (l, lag = 0.05) => Object.fromEntries([0, 1, 2].map(i => [`stem_${i + 1}`, { rotation: keys(...later(l, i * lag).map(([t, x, z, e]) => [t, x * [0.7, 1, 1.3][i], 0, z * [0.7, 1, 1.3][i], e])) }]));
    const head = l => ({ bulb: { rotation: keys(...l) } });
    // Un trago: un bulto que baja por el tallo
    const gulp = (L, times) => Object.fromEntries([3, 2, 1].map((i, j) => [`stem_${i}`, { scale: keys([0, 1, 1, 1], ...times.flatMap(t => { const u = R(t + j * 0.1); return [[u, 1, 1, 1], [R(u + 0.09), 1.14, 1, 1.14, OUT], [R(u + 0.2), 1, 1, 1, E]]; }), [L, 1, 1, 1]) }]));
    const feeders = (L, a, turns) => Object.fromEntries([1, 2, 3, 4].map(i => [`feeder_${i}`, { rotation: wave(L, [a, 0, a * 0.7], { phase: i * 0.23, turns }) }]));

    { // En reposo: respira por la flor, tantea con los brazos, cada uno a lo suyo, y de vez en cuando levanta la flor hacia ti
        const L = 6, w = (p, a) => t => REST.map(([r, y], i) => [r + a * Math.sin(2 * Math.PI * (t / L - p - i * 0.09)) * (0.4 + i * 0.22), y + a * 1.3 * Math.sin(2 * Math.PI * (t / L - p - 0.25 - i * 0.09)) * (0.3 + i * 0.2)]);
        const flow = (p, a) => Array.from({ length: 13 }, (_, i) => [R(L * i / 12), w(p, a)(L * (i % 12) / 12)]);
        add('idle', L, true, arm('a', flow(0, 9), flow(0.35, 9)), arm('b', flow(0.6, 8), flow(0.85, 8)), hand([[0, 0], [1.5, 14, E], [3, -6, E], [4.5, 14, E], [L, 0, E]]),
            bloom([[0, 0], [1.5, 0.09, E], [3, 0, E], [4.2, 0.12, E], [L, 0, E]], 0.05), stem([[0, 0, -2], [1.5, -2, 2, E], [3, 0, 3, E], [4.3, 5, -1, E], [L, 0, -2, E]], 0.12),
            head([[0, 0, 0, 4], [1.5, -5, 0, -4, E], [3, 0, 0, -5, E], [4.3, 20, 0, 2, E], [5, 18, 0, 3, E], [L, 0, 0, 4, E]]), tongues([[0, 0.5], [L, 0.5]]), feeders(L, 7, 2));
    }
    { // El golpe (26 tics): sube los cuatro brazos… y los clava en el suelo a la vez. La raíz sale debajo de ti
        const L = 2.4, H = 1.3;
        add('attack', L, false, arms([[0, REST], [0.75, UP, E], [1.08, h(72, 70, 62, 44, 18, -16, -46), E], [H, DOWN, IN], [1.75, DOWN], [L, REST, E]]), hand([[0, 0], [0.75, 34, E], [1.1, 38], [H, -16, IN], [1.75, -16], [L, 0, E]]),
            stem([[0, 0, 0], [0.8, 9, 0, E], [1.08, 11, 0], [H, -9, 0, IN], [1.5, -6, 0, OUT], [L, 0, 0, E]], 0.02), head([[0, 0, 0, 0], [0.8, 30, 0, 0, E], [1.08, 34, 0, 0], [H, -8, 0, 0, IN], [1.5, 4, 0, 0, OUT], [L, 0, 0, 0, E]]),
            bloom([[0, 0], [0.9, -0.06, E], [1.08, -0.06], [H, 0.3, OUT], [1.7, 0.1, E], [L, 0, E]], 0.01), tongues([[0, 0.5], [L, 0.5]]), feeders(L, 9, 2));
    }
    { // Los radios (34 tics): recoge los brazos en alto, se retuerce y los estampa hacia fuera
        const L = 2.9, H = 1.7;
        add('cast', L, false, arms([[0, REST], [0.7, HUG, E], [1.3, HIGH, E], [1.5, HIGH], [H, FLAT, IN], [2.2, FLAT], [L, REST, E]], 0.0), hand([[0, 0], [0.7, -10, E], [1.4, 30, E], [H, 36, IN], [2.2, 30], [L, 0, E]]),
            stem([[0, 0, 0], [0.7, -7, 6, E], [1.4, 12, -4, E], [H, -7, 0, IN], [2.2, -4, 0, E], [L, 0, 0, E]], 0.03), head([[0, 0, 0, 0], [0.7, -10, 0, 8, E], [1.4, 38, 0, -6, E], [H, 6, 0, 0, IN], [2.2, 8, 0, 0], [L, 0, 0, 0, E]]),
            bloom([[0, 0], [1.4, -0.05, E], [H, 0.42, OUT], [2.2, 0.16, E], [L, 0, E]], 0.01), tongues([[0, 0.5], [L, 0.5]]), feeders(L, 11, 3));
    }
    { // La sed (46 tics): se yergue, se abre entera hacia ti y tira. Se le ve pasar el trago por el tallo. Después se cierra de golpe
        const L = 3.3, H = 2.3;
        add('drink', L, false, arm('a', [[0, REST], [0.6, GIVE, E], [1.4, h(26, 14, 4, 10, 20, 30, 40), E], [H, GIVE, E], [2.42, HUG, IN], [2.7, HUG], [L, REST, E]]), arm('b', [[0, REST], [0.7, UP, E], [H, UP], [2.5, h(40, 20, -10, -40, -66, -80, -84), IN], [L, REST, E]]),
            hand([[0, 0], [0.6, 30, E], [H, 36, E], [2.42, -20, IN], [2.8, -12], [L, 0, E]]), stem([[0, 0, 0], [0.5, 8, 0, E], [0.9, -2, 0, E], [1.5, -4, 1.5, E], [H, -6, -1.5, E], [2.42, 4, 0, IN], [L, 0, 0, E]]),
            head([[0, 0, 0, 0], [0.4, 16, 0, 0, E], [0.9, 12, 0, 0, E], [1.6, 9, 0, 3, E], [H, 6, 0, -3, E], [2.42, 24, 0, 0, IN], [L, 0, 0, 0, E]]), bloom([[0, 0], [0.4, -0.05, E], [0.85, 1, OUT], [1.5, 0.93, E], [H, 1.04, E], [2.44, -0.04, IN], [2.6, 0.06, OUT], [L, 0, E]], 0.02),
            tongues([[0, 0.5], [0.6, 0.5], [1, 1.25, OUT, 14], [1.5, 1.1, E, -10], [H, 1.35, E, 12], [2.42, 0.45, IN], [L, 0.5]]), gulp(L, [1.1, 1.55, 2, 2.5]), feeders(L, 12, 4));
    }
    { // A mitad de camino: se encoge, revienta abierta con los brazos en alto y tiembla
        const L = 2.6;
        add('phase2', L, false, arms([[0, REST], [0.6, HUG, E], [0.8, HIGH, OUT], [1.1, h(66, 60, 62, 70, 60, 40, 20), E], [1.4, HIGH, E], [1.8, h(68, 64, 58, 50, 40, 26, 6), E], [L, REST, E]], 0.03), hand([[0, 0], [0.6, -18, E], [0.82, 44, OUT], [1.8, 38], [L, 0, E]]),
            stem([[0, 0, 0], [0.6, -12, 0, E], [0.8, 14, 0, OUT], [1.1, 12, 4, E], [1.4, 13, -4, E], [1.8, 11, 0, E], [L, 0, 0, E]], 0.02), head([[0, 0, 0, 0], [0.6, -14, 0, 0, E], [0.82, 46, 0, 0, OUT], [1.8, 42, 0, 0], [L, 0, 0, 0, E]]),
            bloom([[0, 0], [0.6, -0.08, E], [0.82, 1.15, OUT], [1, 0.98, E], [1.2, 1.1, E], [1.8, 1, E], [2.2, -0.04, IN], [L, 0, E]], 0.015), tongues([[0, 0.5], [0.6, 0.5], [0.84, 1.5, OUT, 18], [1.3, 1.3, E, -18], [1.8, 1.3, E, 10], [2.2, 0.5, IN], [L, 0.5]]), gulp(L, [1, 1.4]), feeders(L, 14, 3));
    }
    { // Se vuelve a dormir: cierra la flor, la vence y deja caer los brazos
        const L = 3.2;
        add('death', L, 'hold', arms([[0, REST], [0.8, GIVE, E], [2.4, HUG, E], [L, HUG]], 0.12), hand([[0, 0], [0.8, 20, E], [2.4, -24, E], [L, -24]]), stem([[0, 0, 0], [0.8, 6, 0, E], [2.4, -10, 0, E], [L, -9, 0, E]], 0.08),
            head([[0, 0, 0, 0], [0.8, 20, 0, 0, E], [2.4, -26, 0, 6, E], [L, -24, 0, 6, E]]), bloom([[0, 0], [0.8, 0.3, E], [2, -0.08, E], [L, -0.08]], 0.05), tongues([[0, 0.5], [0.8, 0.7, E, 6], [1.8, 0.4, E], [L, 0.4]]), feeders(L, 5, 1));
    }
};
