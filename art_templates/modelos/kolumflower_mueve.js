// Cómo se mueve Kolumflower: despacio, como lo que crece, menos dos cosas: los brazos al clavarse y la flor al abrirse. Los pies no se mueven nunca: no persigue.
// Los golpes: 1,3 s el de debajo de ti (26 tics; los brazos se clavan aquí y la raíz sale allí), 1,7 s los radios
// (34 tics) y 2,3 s la sed (46 tics), que es lo que está abierta. Te coge a 1,2 s (24 tics), te tiene en alto a 2 s (40) y se cierra contigo dentro a 1,6 s (32).
'use strict';
const s = require('./serpiente'), d = require('./donde'), { slim } = require('./curvas');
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

    // ── La historia del renacer: dormida, despierta, te coge, te traga y se queda sin fuerzas ─
    // El cuello, tramo a tramo: [t, [lo que se echa atrás cada tramo], hacia dónde mira la flor (0, al frente; -90, al suelo), lo que se ladea, curva]
    const neck = (l, lag = 0) => ({
        ...Object.fromEntries([0, 1, 2].map(i => [`stem_${i + 1}`, { rotation: keys(...(lag ? later(l, i * lag) : l).map(([t, v, , roll = 0, e]) => [t, v[i], 0, roll * 0.3, e])) }])),
        bulb: { rotation: keys(...l.map(([t, v, look, roll = 0, e]) => [t, look + 8 - v[0] - v[1] - v[2], 0, roll, e])) },
    });
    const one = (id, side, l) => Object.fromEntries(Object.entries(arm(id, l)).filter(([k]) => k.includes(side))); // un brazo solo
    const paw = (id, side, l) => Object.fromEntries(Object.entries(hand(l)).filter(([k]) => k.startsWith(`${side}_arm_${id}`)));
    const start = (p, a) => REST.map(([r, y], i) => [r + a * Math.sin(2 * Math.PI * (-p - i * 0.09)) * (0.4 + i * 0.22), y + a * 1.3 * Math.sin(2 * Math.PI * (-p - 0.25 - i * 0.09)) * (0.3 + i * 0.2)]); // donde empieza idle
    const ASLEEP = { stem: [-9, 0], head: [-24, 0, 6], bloom: -0.08, tongue: 0.4, hand: -24 };
    { // Dormida: es la última postura de death, y respira
        const L = 4, sway = (a, p) => t => HUG.map(([r, y], i) => [r + a * (Math.sin(2 * Math.PI * (t / L - p - i * 0.07)) - Math.sin(2 * Math.PI * (-p - i * 0.07))) * (0.3 + i * 0.25), y]);
        const drift = (a, p) => Array.from({ length: 9 }, (_, i) => [R(L * i / 8), sway(a, p)(L * (i % 8) / 8)]);
        add('sleep', L, true, arm('a', drift(1.2, 0), drift(1.2, 0.3)), arm('b', drift(1.1, 0.55), drift(1.1, 0.8)), hand([[0, -24], [2, -20, E], [L, -24, E]]),
            stem([[0, ...ASLEEP.stem], [1.8, -7.8, 0.3, E], [L, ...ASLEEP.stem, E]], 0.1), head([[0, ...ASLEEP.head], [1.9, -21, 0, 5, E], [L, ...ASLEEP.head, E]]),
            bloom([[0, -0.08], [1.9, -0.02, E], [L, -0.08, E]], 0.05), tongues([[0, 0.4], [L, 0.4]]), feeders(L, 3, 1));
    }
    { // Despierta: un latido, levanta la flor hacia quien entra y despliega los brazos, uno detrás de otro
        const L = 2.5, FIRST = { a: { right: start(0, 9), left: start(0.35, 9) }, b: { right: start(0.6, 8), left: start(0.85, 8) } }, OPEN = h(58, 48, 34, 18, 4, -6, -10);
        const unfold = (id, side, t) => ({ ...one(id, side, [[0, HUG], [t, HUG], [t + 0.28, UP, E], [t + 0.46, OPEN, OUT], ...(t + 0.75 < L - 0.1 ? [[R(t + 0.75), REST, E]] : []), [L, FIRST[id][side], E]].map(([x, ...v]) => [R(x), ...v])), ...paw(id, side, [[0, -24], [t, -24], [R(t + 0.4), 40, OUT], [L, 0, E]]) });
        add('wake', L, false, unfold('a', 'right', 0.7), unfold('a', 'left', 0.95), unfold('b', 'right', 1.2), unfold('b', 'left', 1.45),
            stem([[0, ...ASLEEP.stem], [0.25, -12, 0, E], [0.8, 5, 0, E], [1.5, 8, 1, E], [L, 0, -2, E]], 0.06), head([[0, ...ASLEEP.head], [0.25, -30, 0, 5, E], [0.85, 26, 0, -3, E], [1.05, 20, 0, 0, E], [1.7, 24, 0, 3, E], [L, 0, 0, 4, E]]),
            bloom([[0, -0.08], [0.25, -0.12, E], [0.75, 0.26, OUT], [1.05, 0.04, E], [1.7, 0.1, E], [L, 0, E]], 0.03), tongues([[0, 0.4], [0.8, 0.7, E, 8], [L, 0.5, E]]), feeders(L, 8, 2));
    }
    { // Le pegan cerrada y no le hace nada: un temblor que recorre los pétalos. Solo ellos, para ponerlo encima de cualquier otra
        const L = 0.5, out = {}, hit = k => [[0, 0], [0.05, -0.11, OUT], [0.13, 0.08, E], [0.22, -0.05, E], [0.32, 0.03, E], [0.42, -0.01, E]].map(([t, v, e]) => [t ? R(t + 0.012 * (k % 3)) : 0, v, e]);
        for (let k = 1; k <= 6; k++) for (const [b, open, tilt] of [[`petal_${k}`, -46, 26], [`petal_${k}_tip`, -74, 12], [`sepal_${k}`, -70, 34]]) out[b] = { rotation: keys(...hit(k).map(([t, v, e]) => [t, open * v, 0, tilt * v * (k % 2 ? 1 : -1), e]), [L, 0, 0, 0, E]) };
        add('shrug', L, false, out);
    }
    // El brazo que te coge es el de delante, el derecho. GRIP: el hueco entre los tres dedos; la cintura va ahí, y los pies, 7,5 píxeles por debajo
    const wrist = m.bones.find(b => b.name === 'right_arm_a_finger_1').pivot, GRIP = [wrist[0], wrist[1], wrist[2] - 5], WAIST = 7.5, ARM = { name: 'right_arm_a', n: 7, len: 9, root: 'right_arm_a_root', grip: GRIP };
    const grab = (bones, l) => one('a', 'right', l.map(([t, p, e, bulge]) => [t, typeof p[0] === 'number' ? d.reach(m, bones, t, ARM, p, bulge) : p, e]));
    const held = (bones, t) => { const p = d.where(m, bones, t, 'right_arm_a_7', GRIP); return [p[0], p[1] - WAIST, p[2]]; };
    const GROUND = [0, WAIST, -46], ALOFT = [0, 45, -45], REAR = [18, 20, -14]; // dónde te coge, dónde te enseña a la flor y cómo se echa atrás para mirarte
    const BRACE = h(40, 22, -30, -74, -84, -82, -62), PROP = h(46, 30, -14, -70, -84, -80, -52), WIDE = h(52, 40, 22, 2, -18, -34, -46);
    { // Te coge: aviso hasta 1,2 s, ahí cierra la mano (24 tics) y a 2 s te tiene en alto, delante de la flor (40 tics)
        const L = 2.2, H = 1.2, body = neck([[0, [0, 0, 0], -8, 0], [0.6, [9, 8, 2], 4, -6, E], [1.04, [12, 10, 3], 2, -7], [H, [-8, -6, -4], -34, 0, IN], [1.4, [-5, -3, -3], -36, 0, OUT], [2, REAR, -33, 0, E], [L, REAR, -33, 0]], 0.01);
        const rig = { ...body, ...grab(body, [[0, REST], [0.6, [26, 92, 6], E, [0.8, 0.4, 0.5]], [1.04, [28, 98, 14], E, [0.8, 0.3, 0.6]], [1.13, [10, 60, -40], 'linear', [0.3, 1, 0]], [H, GROUND, 'linear', [0.2, 1, 0]], [1.34, [0, 6, -45], E, [0.2, 1, 0]],
            [1.55, [2, 20, -47], E, [0.4, 0.9, 0]], [1.78, [2, 37, -47], 'linear', [0.6, 0.7, 0.2]], [2, ALOFT, OUT, [0.7, 0.3, 0.3]], [L, ALOFT, E, [0.7, 0.3, 0.3]]]) };
        add('catch', L, 'hold', rig, paw('a', 'right', [[0, 0], [0.6, 44, E], [1.1, 52], [H, -20, IN], [1.34, -30, OUT], [L, -30]]), one('a', 'left', [[0, REST], [0.7, UP, E], [1.04, UP], [H, BRACE, IN], [L, BRACE]]), arm('b', [[0, REST], [0.5, UP, E], [0.8, PROP, IN], [L, PROP]]),
            paw('a', 'left', [[0, 0], [0.7, 24, E], [H, -14, IN], [L, -14]]), paw('b', 'right', [[0, 0], [0.8, -14, E], [L, -14]]), paw('b', 'left', [[0, 0], [0.8, -14, E], [L, -14]]),
            bloom([[0, 0], [0.7, -0.08, E], [1.1, -0.08], [1.3, 0.12, OUT], [1.6, 0.02, E], [2, 0.16, E], [L, 0.2, E]], 0.015), tongues([[0, 0.5], [1.6, 0.5], [2, 0.8, E, 8], [L, 0.8, E, 4]]), feeders(L, 9, 2), { hold: { position: [] } });
        const mine = m.animations.catch.bones;
        mine.hold.position = [[0, GROUND.map((v, k) => k === 1 ? 0 : v)], ...d.path(d.every(H, L, 0.05), t => held(mine, t))]; // antes de cogerte espera donde te va a coger
    }
    { // Te traga: se echa atrás abriéndose entera sobre ti, se queda un instante, baja y se cierra contigo dentro (32 tics). Después, late
        const L = 3.2, H = 1.6, EAT = [-22, -10, 12], DROP = [-26, -14, 6], body = neck([[0, REAR, -33, 0], [0.3, [12, 14, -12], -30, 0, E], [0.95, [26, 22, -8], -34, 0, E], [1.3, [28, 23, -8], -31, 0], [H, EAT, -46, 0, IN], [1.78, DROP, -54, 0, OUT], [2.2, EAT, -44, 2, E], [2.7, DROP, -50, -2, E], [L, EAT, -46, 0, E]]);
        const mouth = t => d.where(m, body, t, 'bulb', [0, 92, 0]), INSIDE = mouth(H);
        const rig = { ...body, ...grab(body, [[0, ALOFT, null, [0.7, 0.3, 0.3]], [0.5, [0, 44, -42], E, [0.7, 0.3, 0.3]], [1.3, [0, 45, -40], E, [0.7, 0.2, 0.3]], ...[1.38, 1.46, 1.53].map(t => [t, [0, 1, 2].map(i => [0, 45, -40][i] + (INSIDE[i] - [0, 45, -40][i]) * (t - 1.3) / (H - 1.3)), 'linear', [0.75, 0.1, 0.3]]), [H, INSIDE, 'linear', [0.8, 0, 0.3]], [1.8, [18, 44, -40], OUT, [0.8, 0.2, 0.3]], [2.4, WIDE, E], [L, REST, E]]) };
        add('swallow', L, 'hold', rig, paw('a', 'right', [[0, -30], [1.42, -30], [1.62, 30, OUT], [2.4, 20, E], [L, 0, E]]), one('a', 'left', [[0, BRACE], [0.5, BRACE], [1, WIDE, E], [1.4, UP, E], [H, HUG, IN], [2.1, HUG], [L, REST, E]]), arm('b', [[0, PROP], [1.3, PROP], [H, h(44, 20, -36, -78, -86, -78, -50), IN], [2, PROP, E], [L, REST, E]]),
            paw('a', 'left', [[0, -14], [1, 30, E], [H, -20, IN], [L, 0, E]]), paw('b', 'right', [[0, -14], [2, -14], [L, 0, E]]), paw('b', 'left', [[0, -14], [2, -14], [L, 0, E]]),
            bloom([[0, 0.2], [0.25, 0.05, E], [0.9, 1.1, E], [1.3, 1.18], [1.51, -0.02, IN], [1.72, 0.12, OUT], [1.9, -0.03, E], [2.05, 0.11, OUT], [2.3, -0.03, E], [2.45, 0.11, OUT], [2.7, -0.03, E], [2.85, 0.1, OUT], [L, -0.02, E]], 0.006),
            tongues([[0, 0.8, null, 4], [0.9, 1.4, E, 16], [1.3, 1.3, E, -12], [1.55, 0.35, IN], [L, 0.35]]), gulp(L, [1.8, 2.15, 2.55, 2.9]), feeders(L, 12, 4), { hold: { position: [] } });
        const mine = m.animations.swallow.bones, calm = u => u <= 0 ? 0 : u >= 1 ? 1 : u * u * (3 - 2 * u);
        const from = held(mine, 1.3), feet = t => { const p = d.where(m, mine, t, 'bulb', [0, 92, 0]); return [p[0], p[1] - WAIST, p[2]]; }, into = feet(H); // de la mano a dentro, en línea recta mientras la flor baja
        mine.hold.position = d.path(d.every(0, L, 0.05), t => t <= 1.3 ? held(mine, t) : t >= H ? feet(t) : [0, 1, 2].map(k => from[k] + (into[k] - from[k]) * calm((t - 1.3) / (H - 1.3))));
    }
    { // Agotada: se le cae la flor abierta, con el centro a la vista, y jadea. De 0,5 a 2,4 s (10 a 48 tics) es cuando se le puede hacer daño
        const L = 3, LOW = [-20, -26, -12], limp = (k, open, tip) => { // cada pétalo cuelga según le toque: los de abajo, del todo; los de arriba se vencen hacia atrás
            const beat = [[0, 0, 0], [0.14, -0.1, -0.1, E], [0.5, open + 0.12, tip * 0.6, IN], [0.68, open - 0.08, tip + 0.15, OUT], [1.2, open + 0.04, tip, E], [1.75, open - 0.05, tip + 0.08, E], [2.35, open + 0.02, tip, E], [2.75, -0.05, 0.1, E], [L, 0, 0, E]].map(([t, a, b, e]) => [t && t < L ? R(t + 0.02 * (k % 3)) : t, a, b, e]);
            return { [`petal_${k}`]: { rotation: keys(...beat.map(([t, a, , e]) => [t, -46 * a, 0, 0, e])) }, [`petal_${k}_tip`]: { rotation: keys(...beat.map(([t, , b, e]) => [t, -74 * b, 0, 0, e])) }, [`sepal_${k}`]: { rotation: keys(...beat.map(([t, a, , e]) => [t, -40 * a, 0, 0, e])) } };
        };
        const LIMP = h(30, -10, -62, -80, -64, -34, -8), LIMP2 = h(26, -16, -66, -80, -54, -18, 2), pant = P => [[0, REST], [0.5, P, IN], [0.62, P.map(([r, y], i) => [r + 5 - i, y]), OUT], [1.2, P, E], [1.8, P.map(([r, y]) => [r + 2.5, y]), E], [2.4, P, E], [L, REST, E]];
        add('stagger', L, false, neck([[0, [0, 0, 0], -8, 0], [0.14, [6, 4, 2], 6, 0, E], [0.5, LOW, -34, 5, IN], [0.66, LOW.map(v => v + 3), -20, 5, OUT], [1.2, LOW, -27, 3, E], [1.8, LOW.map(v => v + 2), -20, 6, E], [2.4, LOW, -26, 4, E], [L, [0, 0, 0], -8, 0, E]], 0.02),
            ...[1, 2, 3, 4, 5, 6].map(k => limp(k, [1.35, 1.25, 1.1, 0.98, 1.1, 1.25][k - 1], [0.8, 0.8, 0.5, 0.3, 0.5, 0.8][k - 1])), arm('a', pant(LIMP)), arm('b', pant(LIMP2)), hand([[0, 0], [0.5, 20, E], [2.4, 14], [L, 0, E]]),
            tongues([[0, 0.5], [0.5, 1.1, E, 20], [1.2, 0.8, E, -14], [1.8, 1, E, 12], [2.4, 0.8, E, -6], [L, 0.5, E]]), feeders(L, 4, 2));
    }
    for (const a of ['catch', 'swallow', 'sleep', 'wake', 'stagger']) m.animations[a].bones = slim(m.animations[a].bones);
};
