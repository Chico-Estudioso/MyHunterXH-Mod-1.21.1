// Cómo se mueve el gusano reptante: el cuerpo va siempre por donde ha pasado la cabeza. No ve: escucha el suelo. Cerrado es un taladro y abierto, una boca; lo que va a hacer se sabe por cuál de los dos lleva puesto.
'use strict';
const { wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
module.exports = (m, W) => {
    const A = require('./alfa')(m, 'WORM'), H = A.hit, R = v => Math.round(v * 1000) / 1000, REST = W.rest, LOOK = [-6, 0, 0], N = REST.length, TAU = Math.PI * 2;
    const add = (name, length, loop, bones) => { m.animations[name] = { length: R(length), loop, bones }; };
    const smooth = k => k * k * (3 - 2 * k), on = (t, a, b) => smooth(ramp(t, a, b)), mixin = (a, b, k) => a.map((p, i) => p.map((v, j) => v + (b[i][j] - v) * k));
    // El cuello: cuánto se aparta la cabeza de su sitio; los dos puntos de antes la siguen a medias
    const neck = ([x, y, z], from = REST) => from.map((p, i) => { const k = [0.3, 0.7, 1][i - N + 3] || 0; return [p[0] + x * k, p[1] + y * k, p[2] + z * k]; });
    const look = (...list) => t => { let i = list.findIndex((k, n) => n === list.length - 1 || t < list[n + 1][0]); const [t0, a] = list[i], n = list[i + 1]; if (!n) return a; const k = smooth(Math.max(0, Math.min(1, (t - t0) / (n[0] - t0)))); return [0, 1, 2].map(j => (a[j] || 0) + ((n[1][j] || 0) - (a[j] || 0)) * k); };
    // Los pétalos: 0, cerrados; 1, abiertos del todo
    const bloom = (...list) => both({ petal_top: { rotation: list.map(([t, k, e]) => [t, [80 * k, 0, 0], e]) }, petal_low: { rotation: list.map(([t, k, e]) => [t, [-80 * k, 0, 0], e]) }, right_petal: { rotation: list.map(([t, k, e]) => [t, [0, -80 * k, 0], e]) } });
    const spin = (...list) => ({ drill: { rotation: list.map(([t, v, e]) => [R(t), [0, 0, 360 * v], e]) } });
    const sacs = (...list) => both({ right_sac: { scale: list.map(([t, v, e]) => [t, [1 + v * 0.3, 1 + v * 0.25, 1 + v * 0.25], e]) } });
    const gullet = (...list) => ({ throat: { scale: list.map(([t, v, e]) => [t, [v, v, 1], e]) } });
    const RIBS = [1, 2, 3, 4, 5, 6, 7, 8, 9];
    // Las costillas reman: la ola va de la cola a la cabeza, y las de un lado van al revés que las del otro
    const row = (L, amp, turns) => Object.assign({}, ...RIBS.flatMap(i => [['right', 1, 0], ['left', -1, 0.5]].map(([s, k, d]) => ({ [`${s}_rib_${i}`]: { rotation: wave(L, [0, amp * k, amp * 0.5 * k], { phase: d - i * 0.14, turns, base: [0, 0, amp * 0.5 * k] }) } }))));
    const fold = (...list) => both(Object.fromEntries(RIBS.map(i => [`right_rib_${i}`, { rotation: list.map(([t, v, e], n) => [R(n && n < list.length - 1 ? Math.min(t + i * 0.01, list.at(-1)[0] - 0.01) : t), [0, -v * 0.8, v * 0.5], e]) }]))); // se pegan al cuerpo
    const shake = (L, a, b, amp, each = 0.05) => { const n = Math.round((b - a) / each); return { rattle: { rotation: [[0, [0, 0, 0]], [R(a), [0, 0, 0]], ...Array.from({ length: n - 1 }, (_, i) => [R(a + (i + 1) * (b - a) / n), [-amp * 0.9, i % 2 ? amp : -amp, 0]]), [R(b), [0, 0, 0]], [L, [0, 0, 0]]] } }; };

    // ── En reposo: olfatea a un lado y a otro y, de pronto, pega la cabeza al suelo y escucha ─
    {
        const L = 6, way = W.keys([[0, REST], [1.1, neck([5, 2, 1]), 'easeInOutSine'], [2.1, neck([-5, 1, 0]), 'easeInOutSine'], [2.9, neck([1, -8, -6]), 'easeInOutSine'], [4, neck([1.4, -8.2, -6]), 'linear'], [4.7, neck([0, 4, 2]), 'easeOutCubic'], [L, REST, 'easeInOutSine']]);
        const gaze = look([0, LOOK], [1.1, [2, 22, 6]], [2.1, [0, -24, -6]], [2.9, [-8, 4, 0]], [4, [-8, 6, 0]], [4.7, [8, 0, 0]], [L, LOOK]);
        add('idle', L, true, {
            ...W.move(L, 0.1, t => ({ points: way(t).map(([x, y, z], i) => [x, y + (i > 2 && i < N - 3 ? 0.3 * (1 + Math.sin(TAU * (2 * t / L - i * 0.12))) : 0), z]), look: gaze(t) })), ...row(L, 3, 2),
            ...bloom([0, 0.03], [0.8, 0.16, 'easeInOutSine'], [1.3, 0.06, 'easeInOutSine'], [1.9, 0.2, 'easeInOutSine'], [2.5, 0, 'easeInOutSine'], [4.1, 0], [4.6, 0.34, 'easeOutQuad'], [5.2, 0.03, 'easeInOutSine'], [L, 0.03]), ...sacs([0, 0], [1.5, 0.4, 'easeInOutSine'], [3, 0, 'easeInOutSine'], [4.5, 0.4, 'easeInOutSine'], [L, 0, 'easeInOutSine']), ...shake(L, 4.1, 4.9, 12),
        });
    }
    // ── Echado: la cabeza en el suelo, cerrada; las capas suben y bajan con el aliento ─
    {
        const L = 6, down = REST.map((p, i) => i < N - 3 ? p : [[-2, 7.8, -12], [3, 7.8, -18], [8, 7.8, -23]][i - N + 3]);
        add('rest', L, true, { ...W.move(L, 0.15, t => ({ points: down.map(([x, y, z], i) => [x, y + 0.35 * (1 - Math.cos(TAU * (2 * t / L) - Math.min(i, 6) * 0.2)) * (i > 1 && i < 7 ? 1 : 0), z]), look: [0, 34, 0] })), ...row(L, 2, 2), ...bloom([0, 0], [1.5, 0.05, 'easeInOutSine'], [3, 0, 'easeInOutSine'], [4.5, 0.05, 'easeInOutSine'], [L, 0, 'easeInOutSine']) });
    }
    // ── Repta: el camino no se mueve del suelo, es él quien pasa por encima. Las costillas reman ─
    const crawl = (L, { long, amp, high, turns = 1, back = 50 }) => t => Array.from({ length: 17 }, (_, i) => {
        const z = back - i * 5.8, k = i / 16, r = Math.min(7, 2.9 + i * 0.55), head = Math.max(0, i - 9) / 5; // la cabeza cae hacia el punto 14
        return [amp * Math.min(1, 0.3 + k * 1.4) * (1 - head * 0.75) * Math.sin(TAU * (z / long - turns * t / L)), r + (i < 12 ? 0.7 * (1 + Math.sin(TAU * (z / long * 2 - 2 * turns * t / L))) * Math.min(1, k * 3) : 0.7) + high * head * head, z];
    });
    for (const [name, L, o, gaze] of [['walk', 1.1, { long: 40, amp: 8, high: 8 }, -2], ['run', 0.56, { long: 46, amp: 6, high: 5 }, 0]]) {
        const way = crawl(L, o), run = name === 'run';
        add(name, L, true, { ...W.move(L, L / 24, t => ({ points: way(t), look: [gaze, 5 * Math.sin(TAU * t / L), 0] })), ...row(L, run ? 30 : 22, 1), ...bloom([0, run ? 0.2 : 0.04], [L / 2, run ? 0.32 : 0.1, 'easeInOutSine'], [L, run ? 0.2 : 0.04, 'easeInOutSine']), rattle: { rotation: wave(L, [0, run ? 14 : 9, 0], { turns: 2 }) } });
    }

    // ── La embestida: se encoge como un muelle, cierra los pétalos, que empiezan a girar, y sale recto ─
    {
        const T = H.charge, L = T + 0.85, squeeze = neck([0, 2, 9]).map(([x, y, z], i) => [x * (i && i < N - 2 ? 1.22 : 1), y, i < 5 ? z * 0.86 : z + 2]);
        const bolt = Array.from({ length: N }, (_, i) => [0, [2.2, 3, 4.6, 6.4, 6.8, 7, 7.2, 7.6, 8, 8][i], 34 - i * 10]), wavy = bolt.map(([x, y, z], i) => [Math.sin(i * 1.5) * 2.4, y, z + 4]);
        const way = W.keys([[0, REST], [0.5, squeeze, 'easeInOutSine'], [T - 0.1, neck([0, 0, 2.4], squeeze), 'easeInOutSine'], [T + 0.02, bolt, 'easeInCubic'], [T + 0.4, wavy, 'linear'], [L, REST, 'easeInOutCubic']]), gaze = look([0, LOOK], [0.5, [2, 0, 0]], [T - 0.1, [3, 0, 0]], [T + 0.02, [0, 0, 0]], [T + 0.4, [0, 0, 0]], [L, LOOK]);
        add('charge', L, false, {
            ...W.move(L, 0.025, t => ({ points: way(t), look: gaze(t) })), ...bloom([0, 0.03], [0.22, 0.5, 'easeOutQuad'], [0.38, -0.05, 'easeInQuad'], [T + 0.5, -0.05], [T + 0.66, 0.3, 'easeOutQuad'], [L, 0.03, 'easeInOutSine']),
            ...spin([0, 0], [0.4, 0], [T - 0.1, 1.25, 'easeInQuad'], [T + 0.4, 4.25], [T + 0.62, 5, 'easeOutQuad'], [T + 0.621, 0], [L, 0]), ...fold([0, 0], [0.5, 30, 'easeInOutSine'], [T, 74, 'easeInQuad'], [T + 0.42, 70], [L, 0, 'easeInOutSine']),
            ...shake(L, 0.3, T - 0.05, 16), ...sacs([0, 0], [T - 0.1, 0.9, 'easeInOutSine'], [T, -0.1, 'easeInQuad'], [L, 0]),
        });
    }

    // ── El mazazo: se yergue todo lo que puede, cerrado, y se deja caer; el golpe le recorre el cuerpo ─
    {
        const T = H.slam, L = T + 0.75, tail = REST.slice(0, 5);
        const tall = [...tail, [-8, 7.2, 5], [-3, 11, 0], [0, 23, 0], [0, 36, 2], [0, 48, 1]], back = [...tail, [-8, 7.2, 6], [-3, 11, 3], [0, 23, 5], [0, 36, 8], [0, 47, 9]], flat = [...tail, [-10, 7, 4], [-5, 7.4, -5], [-1, 7.8, -14], [0, 7.9, -23], [0, 7.9, -33]], hump = [...tail, [-10, 9, 4], [-5, 14, -4], [-1, 12, -13], [0, 8, -22], [0, 7.9, -32]];
        const way = W.keys([[0, REST], [0.14, neck([0, -3, 2]), 'easeInOutSine'], [T - 0.3, tall, 'easeInOutSine'], [T - 0.14, back, 'easeInOutSine'], [T, flat, 'easeInCubic'], [T + 0.1, hump, 'easeOutQuad'], [T + 0.22, flat, 'easeInQuad'], [T + 0.32, flat], [L, REST, 'easeInOutSine']]), gaze = look([0, LOOK], [0.14, [-10, 0, 0]], [T - 0.3, [20, 0, 0]], [T - 0.14, [34, 0, 0]], [T, [0, 0, 0]], [T + 0.32, [0, 0, 0]], [L, LOOK]);
        add('slam', L, false, {
            ...W.move(L, 0.025, t => ({ points: way(t), look: gaze(t) })), ...bloom([0, 0.03], [T - 0.3, 0.3, 'easeInOutSine'], [T - 0.14, -0.05, 'easeInQuad'], [T + 0.02, -0.05], [T + 0.1, 0.28, 'easeOutQuad'], [T + 0.24, 0.02, 'easeInQuad'], [L, 0.03]),
            ...fold([0, 0], [T - 0.3, -26, 'easeInOutSine'], [T - 0.1, -34], [T + 0.02, 40, 'easeInQuad'], [T + 0.16, -10, 'easeOutQuad'], [L, 0, 'easeInOutSine']), ...shake(L, 0.2, T - 0.1, 12), ...sacs([0, 0], [T - 0.2, 0.7, 'easeInOutSine'], [T, 0, 'easeInQuad'], [L, 0]),
        });
    }

    // ── Se entierra: abre la boca, la cierra de golpe, se clava girando y desaparece entero. Sale de debajo con la flor abierta ─
    {
        const T = H.burrow, L = T + 1, DIG = 0.34, GONE = 0.94, UP = T - 0.07, OUT = T + 0.16;
        const high = [...REST.slice(0, N - 3), [-1, 15, -6], [0, 26, -11], [0, 29, -19]], hole = [...high, [0, 21, -28], [0, 5, -32], [0, -14, -32], [0, -40, -32], [0, -200, -32]], pipe = [[0, -240, 0], [0, -120, 0], [0, 0, 0], [0, 60, 0], [0, 90, 0]];
        const start = W.slide(REST, 0), raised = W.slide(high, 0), out = W.slide(pipe, 240 + 30 - W.long);
        add('burrow', L, false, {
            ...W.move(L, 0.025, t => {
                if (t < DIG) return { points: mixin(start, raised, on(t, 0, DIG - 0.04)), look: look([0, LOOK], [DIG - 0.04, [-20, 0, 0]])(t) };
                if (t < UP - 0.1) return { points: W.slide(hole, 175 * ramp(t, DIG, GONE) ** 1.7), look: [-20, 0, 0], free: on(t, DIG, DIG + 0.1) };
                if (t < OUT) return { points: W.slide(pipe, 240 - 30 - W.long + 60 * (1 - (1 - ramp(t, UP, OUT)) ** 2)) };
                return { points: mixin(out, start, on(t, OUT + 0.06, L - 0.06)), look: look([OUT, [90, 0, 0]], [OUT + 0.3, [30, 0, 0]], [L - 0.06, LOOK])(t) };
            }),
            ...bloom([0, 0.03], [0.2, 0.7, 'easeOutQuad'], [DIG, -0.05, 'easeInQuad'], [UP - 0.12, -0.05], [UP + 0.02, 1.05, 'easeOutQuad'], [OUT, 1.1], [OUT + 0.1, 0, 'easeInQuad'], [OUT + 0.34, 0.24, 'easeInOutSine'], [L, 0.03, 'easeInOutSine']),
            ...spin([0, 0], [DIG - 0.06, 0], [GONE, 5, 'easeInQuad'], [GONE + 0.001, 0], [L, 0]), ...fold([0, 0], [DIG, 30, 'easeInOutSine'], [0.5, 80, 'easeInOutSine'], [OUT, 80], [L - 0.1, 0, 'easeInOutSine'], [L, 0]), ...gullet([0, 1], [UP, 1], [OUT, 1.5, 'easeOutQuad'], [OUT + 0.14, 1, 'easeInQuad'], [L, 1]),
        });
    }

    // ── A media vida: se yergue, abre la flor del todo y tiembla de la cola a la cabeza ─
    {
        const Q = 0.34, L = 1.2, up = neck([0, 13, 5]), way = W.keys([[0, REST], [0.16, neck([0, -5, 3]), 'easeInOutSine'], [Q, up, 'easeOutBack'], [0.92, up], [L, REST, 'easeInOutSine']]), gaze = look([0, LOOK], [0.16, [-14, 0, 0]], [Q, [6, 0, 0]], [0.52, [6, 14, 0]], [0.7, [6, -14, 0]], [0.9, [4, 0, 0]], [L, LOOK]);
        add('rage', L, false, {
            ...W.move(L, 0.025, t => { const k = on(t, 0.24, Q) * (1 - on(t, 0.84, 1)); return { points: way(t).map(([x, y, z], i) => [x + (i ? k * 0.8 * Math.sin(t * 62 - i * 1.3) : 0), y, z]), look: gaze(t) }; }), ...shake(L, 0.1, 1, 20, 0.04),
            ...bloom([0, 0.03], [0.16, -0.05, 'easeInOutSine'], [Q, 1.2, 'easeOutBack'], [0.5, 1], [0.62, 1.2], [0.76, 1], [0.9, 1.15], [1.08, 0, 'easeInQuad'], [L, 0.03]), ...gullet([0, 1], [Q, 1.6, 'easeOutBack'], [0.9, 1.5], [L, 1, 'easeInOutSine']), ...sacs([0, 0], [Q, 1, 'easeOutBack'], [0.5, 0.4], [0.62, 1], [0.76, 0.4], [0.9, 0.9], [L, 0]),
            ...fold([0, 0], [0.16, 20, 'easeInOutSine'], [Q, -36, 'easeOutBack'], [0.55, -16], [0.72, -36], [0.9, -20], [L, 0, 'easeInOutSine']),
        });
    }

    // ── Cae: se levanta una última vez, se le va la cabeza a un lado y se desploma con la flor medio abierta ─
    {
        const L = 1, up = neck([-3, 12, 3]), lean = neck([4, 11, 1]), fell = REST.map((p, i) => i < N - 3 ? p : [[1, 8, -11], [8, 7.9, -15], [17, 7.9, -17]][i - N + 3]), hop = neck([0, 2.4, 0], fell);
        const way = W.keys([[0, REST], [0.18, up, 'easeOutQuad'], [0.34, lean, 'easeInOutSine'], [0.58, fell, 'easeInCubic'], [0.66, hop, 'easeOutQuad'], [0.75, fell, 'easeInQuad'], [L, fell]]), gaze = look([0, LOOK], [0.18, [12, -10, 0]], [0.34, [10, 20, -10]], [0.58, [0, 78, 0]], [0.8, [0, 82, 0]], [L, [0, 82, 0]]);
        add('death', L, 'hold', {
            ...W.move(L, 0.025, t => ({ points: way(t), look: gaze(t) })), ...bloom([0, 0.03], [0.18, 1, 'easeOutQuad'], [0.4, 0.8], [0.58, 0.1, 'easeInQuad'], [0.66, 0.22, 'easeOutQuad'], [L, 0.14, 'easeInOutSine']), ...gullet([0, 1], [0.3, 1.3, 'easeOutQuad'], [L, 0.2, 'easeInOutSine']),
            ...fold([0, 0], [0.2, -30, 'easeOutQuad'], [0.6, 20, 'easeInQuad'], [0.95, 52, 'easeInOutSine'], [L, 52]), ...shake(L, 0.1, 0.7, 14), ...sacs([0, 0], [0.2, 0.8, 'easeOutQuad'], [L, -0.8, 'easeInOutSine']),
        });
    }
    A.done();
};
