// Cómo se mueve la cucaracha de fuego: a tirones, y nunca del todo quieta, que para eso están las antenas. Todo lo que hace lo anuncia abriendo los élitros: debajo lleva el fuego.
'use strict';
const { wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
module.exports = (m, P) => {
    const A = require('./alfa')(m, 'ROACH'), H = A.hit, R = v => Math.round(v * 1000) / 1000;
    const add = (name, length, loop, bones) => { m.animations[name] = { length: R(length), loop, bones }; };
    const late = (list, d) => list.map(([t, ...v], i) => [R(i && i < list.length - 1 ? Math.min(t + d, list.at(-1)[0] - 0.01) : t), ...v]);
    // Una antena: [t, subir, hacia fuera, curva]. Cada tramo llega un poco después que el anterior
    const feel = (s, ...list) => Object.fromEntries([0.46, 0.2, 0.18, 0.16].map((w, i) => [`${s}_antenna_${i + 1}`, { rotation: late(list, i * 0.03).map(([t, up, out = 0, e]) => [t, [up * w, (s === 'right' ? -1 : 1) * out * w, 0], e]) }]));
    const feelers = (...list) => ({ ...feel('right', ...list), ...feel('left', ...list) });
    // El vientre: [t, lo que sube la punta en total, curva]. Con 200 se le pone por encima de la cabeza
    // Cuanto más lo sube, más lo pone la raíz: así primero se yergue y luego se dobla hacia delante, en vez de enroscarse sobre la espalda
    const share = (v, i) => { const k = Math.max(0, Math.min(1, v / 130)); return [0.27, 0.27, 0.25, 0.21][i] * (1 - k) + [0.44, 0.1, 0.19, 0.27][i] * k; };
    const curl = (...list) => Object.fromEntries([0, 1, 2, 3].map(i => [`abdomen_${i + 1}`, { rotation: late(list, i * 0.012).map(([t, v, e]) => [t, [-v * share(v, i), 0, 0], e]) }]));
    // Los élitros y las alas: [t, lo abiertos que están, curva]. buzz: de cuándo a cuándo zumban
    const cases = (...list) => both({ right_elytron: { rotation: list.map(([t, k, e]) => [t, [-20 * k, 56 * k, 16 * k], e]) } });
    const wings = (list, buzz) => {
        const open = { right_wing: { rotation: list.map(([t, k, e]) => [t, [-10 * k, 74 * k, 14 * k], e]) } };
        if (buzz) { const [a, b] = buzz, tr = open.right_wing.rotation, n = Math.round((b - a) / 0.04), keep = tr.filter(([t]) => t <= a || t >= b); open.right_wing.rotation = [...keep.filter(([t]) => t <= a), ...Array.from({ length: n - 1 }, (_, i) => [R(a + (i + 1) * (b - a) / n), [-10, 74, i % 2 ? -16 : 44]]), ...keep.filter(([t]) => t >= b)]; }
        return both(open);
    };
    const jaws = (...list) => both({ right_mandible: { rotation: list.map(([t, k, e]) => [t, [0, -30 * k, 0], e]) }, right_palp: { rotation: list.map(([t, k, e]) => [t, [34 * k, 0, 0], e]) } });
    const light = (...list) => ({ glow: { scale: list.map(([t, v, e]) => [t, [1 + v * 0.06, 1 + v * 0.14, 1 + v * 0.04], e]) } });
    // Los anillos respiran: se separan un poco y asoma la brasa
    const breathe = (L, amp, turns) => Object.fromEntries([1, 2, 3, 4].map(i => [`abdomen_${i}`, { rotation: wave(L, [amp, 0, 0], { phase: i * 0.1, turns, base: [-amp, 0, 0] }), position: wave(L, [0, 0, 0.3], { phase: i * 0.1, turns, base: [0, 0, 0.3] }) }]));
    const planted = (L, tracks, where, step = 0.02) => P.solve(L, step, tracks, where);

    // ── En reposo: una antena explora; la otra se la baja, la pasa por la pata de delante y la suelta ─
    {
        const L = 6, body = { body: { position: wave(L, [0, 0.3, 0], { turns: 3 }), rotation: keys([0, 0, 0, 0], [1.6, 0, 0, 0], [2, 1, 0, -1.5, 'easeInOutSine'], [3.8, 1, 0, -1.5], [4.3, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } };
        const up = t => ramp(t, 1.7, 2.05) * (1 - ramp(t, 3.7, 4.05)), pull = t => ramp(t, 2.2, 2.75) * (1 - ramp(t, 2.8, 2.95)) + ramp(t, 3.05, 3.6);
        add('idle', L, true, {
            ...body, ...planted(L, body, (l, t) => l.n === 1 && l.side > 0 ? { free: up(t), at: [-11 + pull(t) * 6, 6 - pull(t) * 3.4, -1.5 - pull(t) * 3] } : {}, 0.05), ...breathe(L, 1.2, 3),
            ...feel('right', [0, 0, 0], [0.7, -12, 10, 'easeInOutSine'], [1.5, 4, -4, 'easeInOutSine'], [2.1, -74, 2, 'easeInOutSine'], [2.75, -66, 18, 'easeInOutSine'], [2.95, -76, 2, 'easeInOutSine'], [3.6, -64, 20, 'easeInOutSine'], [3.85, 12, 0, 'easeOutBack'], [4.6, -4, 6, 'easeInOutSine'], [5.3, 6, -4, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']),
            ...feel('left', [0, 0, 0], [0.6, 10, 8, 'easeInOutSine'], [1.3, -24, 16, 'easeInOutSine'], [2.2, -30, -6, 'easeInOutSine'], [3, 8, 4, 'easeInOutSine'], [3.9, -20, 20, 'easeInOutSine'], [5, 8, -4, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']),
            head: { rotation: keys([0, 0, 0, 0], [1, 0, 6, 0, 'easeInOutSine'], [1.7, 0, 0, 0, 'easeInOutSine'], [2.1, 4, -12, 6, 'easeInOutSine'], [3.6, 4, -12, 6], [4, 0, 0, 0, 'easeInOutSine'], [5, 2, 10, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            ...jaws([0, 0], [0.5, 0.3, 'easeInOutSine'], [0.9, 0, 'easeInOutSine'], [2.1, 0.5, 'easeInOutSine'], [2.5, 0.1, 'easeInOutSine'], [3, 0.5, 'easeInOutSine'], [3.6, 0, 'easeInOutSine'], [L, 0]),
            ...cases([0, 0], [4.5, 0], [4.62, 0.14, 'easeOutQuad'], [4.74, 0.02], [4.86, 0.14], [5.05, 0, 'easeInOutSine'], [L, 0]),
        });
    }
    // ── Agazapada: la panza en el suelo, una antena echada atrás y la otra de guardia ─
    {
        const L = 6, body = { body: { position: wave(L, [0, 0.2, 0], { turns: 2, base: [0, -2.6, 0] }) } };
        add('rest', L, true, {
            ...body, ...planted(L, body, l => ({ x: 2, z: [-1, 0, 2][l.n - 1] }), 0.1), ...breathe(L, 0.8, 2), head: { rotation: keys([0, 20, 0, 0], [L, 20, 0, 0]) }, ...jaws([0, 0.4], [L, 0.4]),
            ...feel('right', [0, 52, -14], [3, 56, -12, 'easeInOutSine'], [L, 52, -14, 'easeInOutSine']), ...feel('left', [0, -34, 10], [1, -40, 26, 'easeInOutSine'], [2.2, -30, 0, 'easeInOutSine'], [3.6, -42, 20, 'easeInOutSine'], [4.8, -28, 4, 'easeInOutSine'], [L, -34, 10, 'easeInOutSine']),
        });
    }
    // ── Anda de tres en tres, como los insectos, y corre igual pero sin que se le vean las patas ─
    for (const [name, L, turns, gait, bob, low, lean] of [['walk', 0.72, 1, { stride: 9, lift: 3.2, part: 0.6 }, 0.35, 0, 0], ['run', 0.36, 1, { stride: 15, lift: 4, part: 0.5, late: 0.03 }, 0.5, -1.2, -3]]) {
        const body = { body: { position: wave(L, [0.3, bob, 0], { turns: turns * 2, base: [0, low, 0] }), rotation: wave(L, [0.6, 1.6, 1.2], { turns, base: [lean, 0, 0] }) } }, run = name === 'run';
        add(name, L, true, {
            ...body, ...planted(L, body, P.walk(L, gait), L / 24), head: { rotation: wave(L, [1.5, -2, 0], { turns, base: [run ? 8 : 0, 0, 0] }) },
            ...Object.fromEntries([1, 2, 3, 4].map(i => [`abdomen_${i}`, { rotation: wave(L, [0.8, -1.6, 0], { phase: i * 0.1, turns, base: [run ? -3 : -0.8, 0, 0] }) }])),
            ...Object.assign({}, ...['right', 'left'].map((s, k) => Object.fromEntries([1, 2, 3, 4].map(i => [`${s}_antenna_${i}`, { rotation: wave(L, [run ? 4 : 7, run ? 3 : 6, 0], { phase: k * 0.5 + i * 0.12, turns, base: [run ? [-2, 14, 12, 10][i - 1] : [-16, 0, 0, 0][i - 1], 0, 0] }) }])))),
            ...(run ? cases([0, 0.1], [L / 4, 0.16, 'easeInOutSine'], [L / 2, 0.1, 'easeInOutSine'], [L * 0.75, 0.16, 'easeInOutSine'], [L, 0.1, 'easeInOutSine']) : {}), ...jaws([0, run ? 0.5 : 0.1], [L / 2, run ? 0.7 : 0.2, 'easeInOutSine'], [L, run ? 0.5 : 0.1, 'easeInOutSine']),
        });
    }

    // ── La carga: se echa atrás, escarba, abre los élitros, prende las alas y sale como un cohete ─
    {
        const T = H.charge, L = T + 0.8, body = {
            body: { position: keys([0, 0, 0, 0], [0.24, 0, -1.2, 4, 'easeInOutSine'], [T - 0.16, 0, -1.8, 5.4, 'easeInOutSine'], [T, 0, 1, -5, 'easeInQuad'], [T + 0.4, 0, 1.4, -4], [T + 0.52, 0, -1.2, -2, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.24, -2, 0, 0, 'easeInOutSine'], [T - 0.3, -3, 3, 0, 'easeInOutSine'], [T - 0.16, -3, -2, 0], [T, 7, 0, 0, 'easeInQuad'], [T + 0.4, 5, 0, 0], [T + 0.52, -6, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const gait = P.walk(0.18, { stride: 13, lift: 4, part: 0.5, late: 0.03 }), on = t => ramp(t, T - 0.1, T) * (1 - ramp(t, T + 0.4, T + 0.54));
        const dig = (l, t) => { const u = (t - 0.2) / 0.26 + (l.side > 0 ? 0 : 0.5), k = ramp(t, 0.16, 0.24) * (1 - ramp(t, T - 0.2, T - 0.12)), c = u * Math.PI * 2; return { y: Math.max(0, Math.sin(c)) * 3 * k, z: (Math.cos(c) - 1) * -2.4 * k }; }; // las de atrás escarban por turnos
        add('charge', L, false, {
            ...body, ...planted(L, body, (l, t) => { const g = gait(l, t), d = l.n === 3 ? dig(l, t) : { y: 0, z: 0 }, k = on(t); return { y: g.y * k + d.y, z: g.z * k + d.z }; }),
            thorax: { rotation: keys([0, 0, 0, 0], [T - 0.16, -6, 0, 0, 'easeInOutSine'], [T, 2, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) }, head: { rotation: keys([0, 0, 0, 0], [0.3, 10, 0, 0, 'easeInOutSine'], [T - 0.3, 10, 8, 0, 'easeInOutSine'], [T - 0.16, 10, -8, 0, 'easeInOutSine'], [T, 20, 0, 0, 'easeInQuad'], [T + 0.4, 18, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            ...jaws([0, 0], [0.3, 0.6, 'easeInOutSine'], [T - 0.1, 1.2, 'easeInOutSine'], [T + 0.06, 0, 'easeInQuad'], [T + 0.16, 0.9, 'easeOutQuad'], [T + 0.3, 0], [L, 0]),
            ...cases([0, 0], [0.2, 0.1, 'easeInOutSine'], [0.4, 0.9, 'easeOutBack'], [T - 0.1, 1, 'easeInOutSine'], [T + 0.4, 0.85], [T + 0.62, 0, 'easeInQuad'], [L, 0]), ...wings([[0, 0], [0.3, 0], [0.5, 1, 'easeOutBack'], [T + 0.44, 1], [T + 0.58, 0, 'easeInQuad'], [L, 0]], [0.5, T + 0.44]),
            ...curl([0, 0], [0.3, 14, 'easeInOutSine'], [T - 0.14, 34, 'easeInOutSine'], [T, 6, 'easeInQuad'], [T + 0.4, 10], [T + 0.52, 40, 'easeOutQuad'], [L, 0, 'easeInOutSine']), ...light([0, 0], [T - 0.1, 1, 'easeInOutSine'], [T + 0.4, 1], [L, 0, 'easeInOutSine']),
            ...feelers([0, 0], [0.24, -40, 10, 'easeInOutSine'], [T - 0.16, -52, 24, 'easeInOutSine'], [T + 0.04, 70, -10, 'easeOutQuad'], [T + 0.4, 62, -8], [T + 0.56, -50, 14, 'easeOutQuad'], [L, 0, 0, 'easeInOutSine']),
        });
    }

    // ── El escupitajo: se aparta los élitros, sube el vientre por encima de la cabeza y dispara por ahí ─
    {
        const T = H.spit, L = T + 0.75, body = {
            body: { position: keys([0, 0, 0, 0], [T - 0.3, 0, -0.6, 1.4, 'easeInOutSine'], [T - 0.1, 0, -1, 2], [T, 0, -1.4, -1, 'easeInQuad'], [T + 0.1, 0, -0.6, 2.4, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [T - 0.3, -3, 0, 0, 'easeInOutSine'], [T - 0.1, -1, 0, 0], [T, -4, 0, 0, 'easeInQuad'], [T + 0.1, 3, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, fat = (...list) => list.map(([t, v, e]) => [t, [v, v, 1], e]);
        const tail = curl([0, 0], [0.12, -6, 'easeInOutSine'], [T - 0.26, 190, 'easeInOutCubic'], [T - 0.1, 168, 'easeInOutSine'], [T, 212, 'easeInQuad'], [T + 0.1, 178, 'easeOutQuad'], [T + 0.24, 186, 'easeInOutSine'], [L - 0.14, 12, 'easeInOutCubic'], [L, 0, 'easeInOutSine']);
        tail.abdomen_3.scale = fat([0, 1], [T - 0.34, 1], [T - 0.2, 1.16, 'easeInOutSine'], [T - 0.08, 1, 'easeInQuad'], [L, 1]); tail.abdomen_4.scale = fat([0, 1], [T - 0.26, 1], [T - 0.08, 1.24, 'easeInOutSine'], [T, 0.9, 'easeInQuad'], [T + 0.14, 1, 'easeOutQuad'], [L, 1]);
        add('spit', L, false, {
            ...body, ...planted(L, body), ...tail, nozzle: { scale: fat([0, 1], [T - 0.08, 0.8, 'easeInOutSine'], [T, 1.5, 'easeInQuad'], [T + 0.14, 1, 'easeOutQuad'], [L, 1]) },
            ...both({ right_elytron: { rotation: keys([0, 0, 0, 0], [0.2, -6, 62, 4, 'easeOutBack'], [T + 0.3, -6, 62, 4], [L - 0.06, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) } }), ...light([0, 0], [T - 0.1, 1, 'easeInOutSine'], [T + 0.06, 0, 'easeInQuad'], [L, 0]),
            head: { rotation: keys([0, 0, 0, 0], [T - 0.2, 12, 0, 0, 'easeInOutSine'], [T, 6, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) }, ...jaws([0, 0], [T - 0.2, 0.9, 'easeInOutSine'], [T + 0.06, 0.1, 'easeInQuad'], [L, 0]),
            ...feelers([0, 0], [T - 0.3, -46, 34, 'easeInOutSine'], [T - 0.06, -50, 40], [T + 0.08, -30, 52, 'easeOutQuad'], [L, 0, 0, 'easeInOutSine']),
        });
    }

    // ── El golpe: se levanta sobre las dos de atrás con las alas encendidas y se deja caer con el escudo ─
    {
        const T = H.slam, L = T + 0.7, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, -1.6, 1, 'easeInOutSine'], [T - 0.3, 0, 7, 3.4, 'easeInOutSine'], [T - 0.14, 0, 8, 3.6], [T, 0, -1.4, -2, 'easeInQuad'], [T + 0.07, 0, -2.4, -2, 'easeOutQuad'], [T + 0.2, 0, 0.8, -1, 'easeOutQuad'], [T + 0.32, 0, -0.8, -0.6, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.16, -4, 0, 0, 'easeInOutSine'], [T - 0.3, 38, 0, 0, 'easeInOutSine'], [T - 0.14, 42, 0, 0], [T, -2, 0, 0, 'easeInQuad'], [T + 0.07, -3, 0, 0, 'easeOutQuad'], [T + 0.2, 4, 0, 0, 'easeOutQuad'], [T + 0.32, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
        }, up = t => ramp(t, 0.16, 0.34) * (1 - ramp(t, T - 0.07, T));
        add('slam', L, false, {
            ...body, ...planted(L, body, (l, t) => { const s = Math.sin(t * 26 + l.n * 2 + l.side); return l.n === 3 ? {} : { free: up(t), at: l.n === 1 ? [-1 + s, 7 + s, 1] : [1 + s, 3 - s, -4] }; }),
            thorax: { rotation: keys([0, 0, 0, 0], [T - 0.14, 6, 0, 0, 'easeInOutSine'], [T, -3, 0, 0, 'easeInQuad'], [T + 0.2, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) }, head: { rotation: keys([0, 0, 0, 0], [T - 0.3, 16, 0, 0, 'easeInOutSine'], [T - 0.14, 20, 0, 0], [T, 16, 0, 0, 'easeInQuad'], [T + 0.3, 6, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            ...jaws([0, 0], [T - 0.3, 1.1, 'easeInOutSine'], [T - 0.1, 1.3], [T, 0.2, 'easeInQuad'], [L, 0, 'easeInOutSine']), ...curl([0, 0], [0.16, 10, 'easeInOutSine'], [T - 0.3, 66, 'easeInOutSine'], [T - 0.14, 74], [T, 30, 'easeInQuad'], [T + 0.08, 4, 'easeOutQuad'], [T + 0.22, 20, 'easeOutQuad'], [L, 0, 'easeInOutSine']),
            ...cases([0, 0], [0.2, 0.1, 'easeInOutSine'], [0.42, 1, 'easeOutBack'], [T - 0.1, 1.05], [T, 0, 'easeInQuad'], [T + 0.08, 0.4, 'easeOutQuad'], [T + 0.24, 0, 'easeInQuad'], [L, 0]), ...wings([[0, 0], [0.28, 0], [0.46, 1, 'easeOutBack'], [T - 0.1, 1], [T - 0.02, 0, 'easeInQuad'], [L, 0]], [0.46, T - 0.1]),
            ...light([0, 0], [T - 0.1, 0.8, 'easeInOutSine'], [T + 0.06, 1, 'easeOutQuad'], [L, 0, 'easeInOutSine']), ...feelers([0, 0], [0.2, -20, 6, 'easeInOutSine'], [T - 0.2, 30, 30, 'easeInOutSine'], [T, 74, 10, 'easeInQuad'], [T + 0.12, -40, 30, 'easeOutQuad'], [T + 0.34, 12, 0, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']),
        });
    }

    // ── A media vida: se planta alta, lo abre todo y las alas zumban echando fuego ─
    {
        const Q = 0.34, L = 1.2, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, -2.4, 1, 'easeInOutSine'], [Q, 0, 3.4, 0, 'easeOutBack'], [0.88, 0, 3, 0], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.16, -4, 0, 0, 'easeInOutSine'], [Q, 12, 0, 0, 'easeOutBack'], [0.46, 12, 3, 3], [0.58, 12, -3, -3], [0.7, 12, 3, 3], [0.82, 11, -2, -2], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        add('rage', L, false, {
            ...body, ...planted(L, body), head: { rotation: keys([0, 0, 0, 0], [0.16, 2, 0, 0, 'easeInOutSine'], [Q, 14, 0, 0, 'easeOutBack'], [0.52, 14, 12, 0], [0.7, 14, -12, 0], [0.88, 12, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            ...jaws([0, 0], [0.16, 0], [Q, 1.3, 'easeOutBack'], [0.5, 0.5], [0.6, 1.3], [0.7, 0.5], [0.8, 1.3], [L, 0, 'easeInOutSine']), ...curl([0, 0], [0.16, -6, 'easeInOutSine'], [Q, 96, 'easeOutBack'], [0.6, 84, 'easeInOutSine'], [0.88, 94, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
            ...cases([0, 0], [0.16, 0], [Q, 1.1, 'easeOutBack'], [0.9, 1], [1.08, 0, 'easeInQuad'], [L, 0]), ...wings([[0, 0], [0.2, 0], [0.38, 1, 'easeOutBack'], [0.9, 1], [1.04, 0, 'easeInQuad'], [L, 0]], [0.38, 0.9]), ...light([0, 0], [Q, 1, 'easeOutBack'], [0.9, 1], [L, 0, 'easeInOutSine']),
            ...feelers([0, 0], [0.16, -30, 0, 'easeInOutSine'], [Q, 24, 46, 'easeOutBack'], [0.5, 4, 30], [0.64, 30, 50], [0.8, 6, 34], [L, 0, 0, 'easeInOutSine']),
        });
    }

    // ── Cae: pega un salto, se da la vuelta en el aire y se queda panza arriba con las patas encogidas ─
    {
        const L = 1, UP = 0.24, LAND = 0.56, D = 2.4, body = {
            body: { position: keys([0, 0, 0, 0], [0.12, 0, -2.4, 0, 'easeOutQuad'], [UP, 0, 6, 0, 'easeOutQuad'], [0.38, 0, 13, 0, 'easeOutQuad'], [LAND, 0, D, 0, 'easeInQuad'], [LAND + 0.08, 0, D + 1.4, 0, 'easeOutQuad'], [LAND + 0.16, 0, D, 0, 'easeInQuad'], [L, 0, D, 0]),
                rotation: keys([0, 0, 0, 0], [0.12, 3, 0, -5, 'easeOutQuad'], [UP, 6, 0, 30, 'easeInOutSine'], [LAND - 0.04, 0, 0, 176, 'easeInOutSine'], [LAND + 0.08, 0, 0, 186, 'easeOutQuad'], [LAND + 0.2, 0, 0, 176, 'easeInOutSine'], [LAND + 0.32, 0, 0, 181, 'easeInOutSine'], [L, 0, 0, 180, 'easeInOutSine']) },
        };
        add('death', L, 'hold', {
            ...body, ...planted(L, body, (l, t) => { const k = ramp(t, LAND - 0.1, 0.86), tw = Math.sin(t * 40 + l.n * 1.7 + l.side) * ramp(t, LAND, 0.64) * (1 - ramp(t, 0.78, 0.94)); return { free: ramp(t, 0.12, UP), at: [-l.foot[0] * 0.62 * k + tw, 1 - 3 * k + tw, -l.foot[1] * 0.55 * k] }; }),
            head: { rotation: keys([0, 0, 0, 0], [0.12, 10, 0, 0, 'easeOutQuad'], [LAND, -6, 0, 0, 'easeInOutSine'], [L, -10, 4, 0, 'easeInOutSine']) }, ...jaws([0, 0], [0.12, 1.2, 'easeOutQuad'], [LAND + 0.06, 0.3, 'easeInQuad'], [L, 0.7, 'easeInOutSine']),
            ...curl([0, 0], [0.14, 20, 'easeOutQuad'], [0.4, -20, 'easeInOutSine'], [LAND + 0.08, 4, 'easeInQuad'], [0.8, -26, 'easeInOutSine'], [L, -22, 'easeInOutSine']),
            ...cases([0, 0], [0.14, 0.5, 'easeOutQuad'], [LAND - 0.06, 0.3], [LAND + 0.02, 0.05, 'easeInQuad'], [L, 0.05]), ...light([0, 0], [0.2, 0.6, 'easeOutQuad'], [L, -0.8, 'easeInOutSine']),
            ...feelers([0, 0], [0.14, 30, 20, 'easeOutQuad'], [0.4, -60, 20, 'easeInOutSine'], [LAND + 0.04, -96, 24, 'easeInQuad'], [0.74, -112, 30, 'easeInOutSine'], [L, -104, 34, 'easeInOutSine']),
        });
    }
    A.done();
};
