// Cómo se mueve el acechador: despacio, tanteando, hasta que deja de ir despacio. Casi todo lo que hace empieza por quedarse quieto.
'use strict';
const { wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
module.exports = (m, P) => {
    const A = require('./alfa')(m, 'STALKER'), H = A.hit, R = v => Math.round(v * 1000) / 1000, SIDES = ['right', 'left'];
    const add = (name, length, loop, bones) => { m.animations[name] = { length: R(length), loop, bones }; };
    const legs = (L, tracks, where, step = 0.02) => P.solve(L, step, tracks, where);
    const jaw = (...list) => ({ jaw: { rotation: list.map(([t, v, e]) => [t, [-v, 0, 0], e]) } });
    const glance = (...list) => ({ pupils: { position: list.map(([t, x, y = 0, e]) => [t, [x, y, 0], e]) } }); // hacia dónde miran los ojos grandes: + a su derecha
    const lids = (...list) => ({ eyes: { scale: list.map(([t, v, e]) => [t, [1, v, 1], e]) } });
    const palps = (L, amp, turns) => Object.assign({}, ...SIDES.map((s, i) => ({ [`${s}_palp`]: { rotation: wave(L, [0, amp, amp * 0.6], { phase: i * 0.5, turns }) }, [`${s}_palp_tip`]: { rotation: wave(L, [0, 0, amp * 1.4], { phase: 0.2 + i * 0.5, turns }) } })));
    // Lo que cuelga. En bucle con sway; de un tirón con fling: [t, hacia fuera en grados, curva]. Los capullos van más tarde y se pasan
    const SIDE = [1, 2, 3].flatMap(i => SIDES.map(s => [`${s}_moss_${i}`, s === 'right' ? 1 : -1, i])), BACK = ['moss_back', 'moss_back_2'], FRONT = ['fringe_1', 'fringe_2', 'fringe_3'], KNEE = [2, 3, 4].flatMap(i => SIDES.map(s => [`${s}_leg_${i}_drape`, i]));
    const sway = (L, amp, turns) => ({
        ...Object.fromEntries(SIDE.map(([b, k, i]) => [b, { rotation: wave(L, [0, 0, amp], { phase: i * 0.15, turns, base: [0, 0, k * amp] }) }])), ...Object.fromEntries([...BACK, ...FRONT].map((b, i) => [b, { rotation: wave(L, [amp, 0, 0], { phase: i * 0.13, turns, base: [i < 2 ? -amp : amp, 0, 0] }) }])),
        ...Object.fromEntries(KNEE.map(([b, i]) => [b, { rotation: wave(L, [amp, 0, amp * 0.6], { phase: i * 0.2, turns }) }])), cocoon_1: { rotation: wave(L, [amp * 1.2, 0, amp], { turns }) }, cocoon_2: { rotation: wave(L, [amp, 0, amp * 1.3], { phase: 0.35, turns }) },
        tree: { rotation: wave(L, [amp * 0.16, 0, amp * 0.22], { phase: 0.1, turns }) }, reeds: { rotation: wave(L, [amp * 0.7, 0, amp * 0.7], { phase: 0.3, turns }) }, thread: { rotation: wave(L, [amp * 1.2, 0, amp], { phase: 0.4, turns }) },
    });
    const fling = (...list) => {
        const k = (f, d = 0) => ({ rotation: list.map(([t, v, e], i) => [R(i && i < list.length - 1 ? Math.min(t + d, list.at(-1)[0] - 0.01) : t), f(v), e]) });
        return {
            ...Object.fromEntries(SIDE.map(([b, s, i]) => [b, k(v => [0, 0, s * v], i * 0.02)])), ...Object.fromEntries(BACK.map(b => [b, k(v => [-v, 0, 0], 0.03)])), ...Object.fromEntries(FRONT.map(b => [b, k(v => [v * 0.7, 0, 0], 0.02)])), ...Object.fromEntries(KNEE.map(([b, i]) => [b, k(v => [v * 0.6, 0, 0], i * 0.015)])),
            cocoon_1: k(v => [v * 0.7, 0, -v * 0.5], 0.06), cocoon_2: k(v => [v * 0.6, 0, v * 0.6], 0.08), tree: k(v => [v * 0.12, 0, v * 0.05], 0.03), reeds: k(v => [v * 0.4, 0, 0], 0.04), thread: k(v => [-v, 0, 0], 0.05),
        };
    };
    const cap = (...list) => ({ cap: { rotation: list.map(([t, v, e]) => [t, [-9 * v, 0, 0], e]), position: list.map(([t, v, e]) => [t, [0, 1.6 * v, 0], e]) }, glow: { scale: list.map(([t, v, e]) => [t, [1, 1 + Math.max(0, v) * 1.1, 1], e]) } });
    const pump = (...list) => ({ glands: { scale: list.map(([t, v, e]) => [t, [1 + v * 0.16, 1 + v * 0.3, 1 + v * 0.1], e]) } });

    // ── En reposo: no se mueve casi nada. Los ojos buscan, y de vez en cuando una de las patas largas tantea el suelo ─
    {
        const L = 6, body = { body: { position: wave(L, [0, 0.35, 0], { turns: 2 }), rotation: keys([0, 0, 0, 0], [1.3, 0, 0, -1, 'easeInOutSine'], [2.4, 0, 0, -1], [3.6, 0, 0, 1, 'easeInOutSine'], [4.8, 0, 0, 1], [L, 0, 0, 0, 'easeInOutSine']) } };
        const tap = (t, a) => 7 * ramp(t, a, a + 0.3) * (1 - ramp(t, a + 0.34, a + 0.44)) + 4 * ramp(t, a + 0.5, a + 0.66) * (1 - ramp(t, a + 0.7, a + 0.78)) + 7 * ramp(t, a + 0.9, a + 1.2) * (1 - ramp(t, a + 1.3, a + 1.5)), out = (t, a) => ramp(t, a, a + 0.4) * (1 - ramp(t, a + 0.9, a + 1.3));
        add('idle', L, true, {
            ...body, ...legs(L, body, (l, t) => { const a = l.side > 0 ? 1 : 3.4; return l.n === 1 ? { y: tap(t, a), z: -5 * out(t, a), x: 3 * out(t, a) } : {}; }, 0.05), ...sway(L, 4, 2), ...palps(L, 9, 4), abdomen: { rotation: wave(L, [0.9, 0, 0], { turns: 2, base: [0, 0, 0] }) },
            head: { rotation: keys([0, 0, 0, 0], [0.9, 0, 0, 0], [1.2, 2, -16, -3, 'easeInOutSine'], [2.5, 2, -16, -3], [3.2, 0, 14, 3, 'easeInOutSine'], [4.9, 0, 14, 3], [5.5, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...glance([0, 0], [0.7, 0], [0.8, 1, 0, 'easeOutQuad'], [1.6, 1], [1.7, 0.2, 0, 'easeOutQuad'], [2.7, 0.2], [2.8, -1, 0, 'easeOutQuad'], [4.2, -1], [4.3, 0, 0, 'easeOutQuad'], [L, 0]), ...lids([0, 1], [2.56, 1], [2.64, 0.1, 'easeInQuad'], [2.76, 1, 'easeOutQuad'], [5.2, 1], [5.28, 0.1, 'easeInQuad'], [5.4, 1, 'easeOutQuad'], [L, 1]),
            ...jaw([0, 0], [1.5, 4, 'easeInOutSine'], [2.2, 0, 'easeInOutSine'], [4, 7, 'easeInOutSine'], [4.3, 0, 'easeInQuad'], [L, 0]), ...pump([0, 0], [1.5, 0.25, 'easeInOutSine'], [3, 0, 'easeInOutSine'], [4.5, 0.25, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
        });
    }
    // ── Echado: un islote más del pantano. Las patas, estiradas como raíces; un momento abre los ojos, mira y los vuelve a cerrar ─
    const FLAT = [[5, -7], [9, -4], [9, 2], [7, 8]], flat = (l, k = 1) => ({ x: FLAT[l.n - 1][0] * k, z: FLAT[l.n - 1][1] * k });
    {
        const L = 6, body = { body: { position: wave(L, [0, 0.15, 0], { turns: 2, base: [0, -4.7, 0] }) } };
        add('rest', L, true, {
            ...body, ...legs(L, body, l => flat(l), 0.1), ...sway(L, 2.4, 2), ...palps(L, 2, 2), abdomen: { rotation: keys([0, 4, 0, 0], [L, 4, 0, 0]) },
            ...lids([0, 0.1], [2.9, 0.1], [3.1, 0.8, 'easeInOutSine'], [4.6, 0.8], [4.8, 0.1, 'easeInOutSine'], [L, 0.1]), ...glance([0, 0], [3.3, 0], [3.4, 1, 0, 'easeOutQuad'], [3.9, 1], [4, -1, 0, 'easeOutQuad'], [4.5, -1], [4.9, 0], [L, 0]),
        });
    }
    // ── Al andar las patas van por parejas cruzadas; la cabeza no se mueve del sitio. Al correr, sí ─
    for (const [name, L, gait, bob, low, lean] of [['walk', 1.2, { stride: 11, lift: 5.5, part: 0.66, late: 0.04 }, 0.4, -0.6, 0], ['run', 0.5, { stride: 20, lift: 6, part: 0.5, late: 0.03 }, 0.8, -1.6, -2]]) {
        const body = { body: { position: wave(L, [0.5, bob, 0], { turns: 2, base: [0, low, 0] }), rotation: wave(L, [0.6, 1.4, 1.4], { turns: 1, base: [lean, 0, 0] }) } }, run = name === 'run';
        add(name, L, true, {
            ...body, ...legs(L, body, P.walk(L, gait), L / 24), ...sway(L, run ? 11 : 6, 1), ...palps(L, run ? 6 : 10, run ? 1 : 2), head: { rotation: wave(L, [0.6, -1.4, -1.4], { turns: 1, base: [run ? 6 : 1, 0, 0] }) },
            abdomen: { rotation: wave(L, [1.2, run ? 3 : 1.6, 0], { phase: 0.2, turns: 1, base: [run ? -3 : 0, 0, 0] }) }, ...jaw([0, run ? 8 : 0], [L / 2, run ? 14 : 2, 'easeInOutSine'], [L, run ? 8 : 0, 'easeInOutSine']),
        });
    }

    // ── El salto: se aplasta contra el suelo como si fuera a dormirse, y sale disparado con las ocho patas abiertas ─
    {
        const T = H.leap, UP = T - 0.5, L = T + 0.65, body = {
            body: { position: keys([0, 0, 0, 0], [0.24, 0, -4.4, 3, 'easeInOutSine'], [UP - 0.04, 0, -4.8, 4], [UP + 0.1, 0, 8, -4, 'easeOutQuad'], [T - 0.2, 0, 10, -5, 'easeInOutSine'], [T, 0, -3.4, -5, 'easeInQuad'], [T + 0.07, 0, -4.2, -5, 'easeOutQuad'], [T + 0.24, 0, 1, -3, 'easeOutQuad'], [L - 0.1, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]),
                rotation: keys([0, 0, 0, 0], [0.24, 0, 0, 0], [0.32, 0, 0, 1.4], [0.38, 0, 0, -1.4], [UP - 0.04, 0, 0, 0], [UP + 0.1, 22, 0, 0, 'easeOutQuad'], [T - 0.2, 12, 0, 0, 'easeInOutSine'], [T, -3, 0, 0, 'easeInQuad'], [T + 0.24, 3, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, STAR = [[2, 17, 0], [7, 12, -5], [9, 9, 4], [5, 5, 10]], air = t => ramp(t, UP, UP + 0.08) * (1 - ramp(t, T - 0.1, T));
        add('leap', L, false, {
            ...body, ...legs(L, body, (l, t) => ({ ...flat(l, ramp(t, 0.08, 0.26) * (1 - ramp(t, UP, UP + 0.1)) + 0.5 * ramp(t, T - 0.1, T) * (1 - ramp(t, T + 0.2, L - 0.1))), y: 3 * Math.sin(Math.PI * ramp(t, 0.08, 0.26)) + 2.5 * Math.sin(Math.PI * ramp(t, T + 0.2 + l.n * 0.02, L - 0.1)), free: air(t), at: STAR[l.n - 1] })),
            abdomen: { rotation: keys([0, 0, 0, 0], [0.24, 4, 0, 0, 'easeInOutSine'], [UP - 0.04, 4, 0, 0], [UP + 0.14, 20, 0, 0, 'easeOutQuad'], [T - 0.1, -12, 0, 0, 'easeInOutSine'], [T + 0.08, 5, 0, 0, 'easeInQuad'], [T + 0.26, -8, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            head: { rotation: keys([0, 0, 0, 0], [0.24, 4, 0, 0, 'easeInOutSine'], [UP, 4, 0, 0], [UP + 0.16, -10, 0, 0, 'easeOutQuad'], [T, 10, 0, 0, 'easeInQuad'], [T + 0.3, 2, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) }, ...jaw([0, 0], [UP, 0], [UP + 0.2, 44, 'easeOutQuad'], [T - 0.06, 46], [T + 0.02, -4, 'easeInQuad'], [T + 0.2, 6, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
            ...lids([0, 1], [0.2, 0.3, 'easeInOutSine'], [UP - 0.1, 0.3], [UP, 1.15, 'easeOutQuad'], [T, 1.1], [L, 1]), ...glance([0, 0], [L, 0]), ...palps(L, 6, 3), ...cap([0, 0], [UP, 0], [T, 0], [T + 0.08, 0.7, 'easeOutQuad'], [T + 0.22, 0, 'easeInQuad'], [L, 0]),
            ...fling([0, 0], [0.24, 8, 'easeInOutSine'], [UP, 0, 'easeInOutSine'], [UP + 0.14, -16, 'easeOutQuad'], [T - 0.1, 46, 'easeInOutSine'], [T + 0.1, -10, 'easeInQuad'], [T + 0.26, 16, 'easeOutQuad'], [L, 0, 'easeInOutSine']),
        });
    }

    // ── El barrido: abre de par en par las dos patas de los peines y las cierra como unas tijeras ─
    {
        const T = H.sweep, L = T + 0.6, body = {
            body: { position: keys([0, 0, 0, 0], [T - 0.2, 0, 2.4, 4, 'easeInOutSine'], [T - 0.1, 0, 2.8, 4.6], [T, 0, -1.6, -4, 'easeInQuad'], [T + 0.12, 0, -2, -4.6, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [T - 0.2, 9, 0, 0, 'easeInOutSine'], [T - 0.1, 10, 0, 0], [T, -5, 0, 0, 'easeInQuad'], [T + 0.12, -6, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, OPEN = [15, 15, 9], mix = (a, b, k) => a.map((v, i) => v + (b[i] - v) * k), up = t => ramp(t, 0.02, 0.14) * (1 - ramp(t, L - 0.2, L - 0.06));
        add('sweep', L, false, {
            ...body, ...legs(L, body, (l, t) => {
                if (l.n > 1) return {};
                const shut = l.side > 0 ? [-15, 4, -3] : [-13, 9, 0], k = ramp(t, 0.02, T - 0.2), s = ramp(t, T - 0.1, T + 0.04), b = ramp(t, T + 0.16, L - 0.1), a = mix(mix([0, 5, 0].map(v => v * Math.min(1, k * 3)), OPEN, k * k * (3 - 2 * k)), shut, s);
                return { free: up(t), at: mix(a, [0, 5 * (1 - b), 0], b * b * (3 - 2 * b)) };
            }),
            head: { rotation: keys([0, 0, 0, 0], [T - 0.2, 4, 0, 0, 'easeInOutSine'], [T, 8, 0, 0, 'easeInQuad'], [T + 0.14, 4, 12, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) }, ...jaw([0, 0], [T - 0.14, 34, 'easeInOutSine'], [T, 36], [T + 0.08, 0, 'easeInQuad'], [L, 0]), ...lids([0, 1], [T - 0.2, 1.12, 'easeInOutSine'], [T + 0.1, 1], [L, 1]),
            abdomen: { rotation: keys([0, 0, 0, 0], [T - 0.14, 6, 0, 0, 'easeInOutSine'], [T + 0.04, -9, 0, 0, 'easeInQuad'], [T + 0.24, 2, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) }, ...palps(L, 8, 2), ...fling([0, 0], [T - 0.14, 10, 'easeInOutSine'], [T + 0.04, -14, 'easeInQuad'], [T + 0.2, 22, 'easeOutQuad'], [T + 0.4, -6, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
        });
    }

    // ── El escupitajo: bombea tres veces, cada vez más, se le enciende la garganta y lo suelta todo ─
    {
        const T = H.spit, L = T + 0.6, body = {
            body: { position: keys([0, 0, 0, 0], [T - 0.24, 0, 0.8, 3, 'easeInOutSine'], [T - 0.08, 0, 1, 3.8], [T, 0, -0.6, -3, 'easeInQuad'], [T + 0.1, 0, 0, 0.6, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [T - 0.24, 8, 0, 0, 'easeInOutSine'], [T - 0.08, 9, 0, 0], [T, -4, 0, 0, 'easeInQuad'], [T + 0.12, 4, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        add('spit', L, false, {
            ...body, ...legs(L, body), ...palps(L, 7, 3),
            abdomen: { rotation: keys([0, 0, 0, 0], [0.12, -6, 0, 0, 'easeInOutSine'], [0.22, -3, 0, 0, 'easeInOutSine'], [0.36, -13, 0, 0, 'easeInOutSine'], [0.46, -9, 0, 0, 'easeInOutSine'], [T - 0.1, -22, 0, 0, 'easeInOutSine'], [T, -6, 0, 0, 'easeInQuad'], [T + 0.16, -10, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), scale: keys([0, 1, 1, 1], [T - 0.1, 1.06, 1.05, 1.04, 'easeInOutSine'], [T, 0.95, 0.95, 0.96, 'easeInQuad'], [T + 0.2, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]) },
            ...pump([0, 0], [0.12, 0.7, 'easeOutQuad'], [0.22, 0.1, 'easeInQuad'], [0.36, 1.1, 'easeOutQuad'], [0.46, 0.3, 'easeInQuad'], [T - 0.1, 1.7, 'easeInOutSine'], [T, -0.3, 'easeInQuad'], [T + 0.2, 0.1, 'easeInOutSine'], [L, 0]), ...cap([0, 0], [0.24, 0.1, 'easeInOutSine'], [T - 0.1, 0.8, 'easeInOutSine'], [T, 0, 'easeInQuad'], [L, 0]),
            head: { rotation: keys([0, 0, 0, 0], [T - 0.24, 10, 0, 0, 'easeInOutSine'], [T - 0.08, 13, 0, 0], [T, 2, 0, 0, 'easeInQuad'], [T + 0.14, 8, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) }, throat: { scale: keys([0, 1, 1, 1], [0.3, 1, 1, 1], [T - 0.06, 1.3, 1.5, 1.5, 'easeInOutSine'], [T + 0.08, 0.6, 0.6, 0.6, 'easeInQuad'], [L, 1, 1, 1, 'easeInOutSine']) },
            ...jaw([0, 0], [0.24, 4, 'easeInOutSine'], [T - 0.1, 24, 'easeInOutSine'], [T, 48, 'easeInQuad'], [T + 0.16, 42], [T + 0.3, 2, 'easeInQuad'], [L, 0]), ...lids([0, 1], [T - 0.1, 0.6, 'easeInOutSine'], [T, 1.1, 'easeInQuad'], [L, 1, 'easeInOutSine']),
            ...fling([0, 0], [T - 0.1, 10, 'easeInOutSine'], [T + 0.06, -16, 'easeInQuad'], [T + 0.22, 14, 'easeOutQuad'], [L, 0, 'easeInOutSine']),
        });
    }

    // ── A media vida: se levanta entero, con cuatro patas en alto, y se mece de lado a lado. Se le despega el musgo y se ve el veneno ─
    {
        const Q = 0.34, L = 1.2, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, -3, 2, 'easeInOutSine'], [Q, 0, 7, 5, 'easeOutBack'], [0.9, 0, 6.6, 5], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.16, -3, 0, 0, 'easeInOutSine'], [Q, 24, 0, 0, 'easeOutBack'], [0.48, 24, 0, 5, 'easeInOutSine'], [0.64, 24, 0, -5, 'easeInOutSine'], [0.8, 24, 0, 4, 'easeInOutSine'], [0.9, 23, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, up = t => ramp(t, 0.16, Q) * (1 - ramp(t, 0.94, 1.14));
        add('rage', L, false, {
            ...body, ...legs(L, body, (l, t) => { const s = Math.sin(t * 20 + l.n + l.side); return l.n > 2 ? {} : { free: up(t), at: l.n === 1 ? [5 + s, 32 + s, 14] : [5 + s, 23 - s, 3] }; }), ...palps(L, 12, 4),
            abdomen: { rotation: keys([0, 0, 0, 0], [0.16, 2, 0, 0, 'easeInOutSine'], [Q, -24, 0, 0, 'easeOutBack'], [0.9, -22, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) }, ...pump([0, 0], [Q, 1.2, 'easeOutBack'], [0.5, 0.6], [0.62, 1.2], [0.76, 0.6], [0.9, 1], [L, 0, 'easeInOutSine']), ...cap([0, 0], [0.16, 0], [Q, 1.3, 'easeOutBack'], [0.9, 1.1], [1.1, 0, 'easeInQuad'], [L, 0]),
            head: { rotation: keys([0, 0, 0, 0], [Q, -8, 0, 0, 'easeOutBack'], [0.48, -8, 8, 0], [0.64, -8, -8, 0], [0.8, -8, 6, 0], [L, 0, 0, 0, 'easeInOutSine']) }, ...jaw([0, 0], [0.16, 0], [Q, 46, 'easeOutBack'], [0.5, 36], [0.6, 48], [0.7, 36], [0.82, 46], [L, 0, 'easeInOutSine']), ...lids([0, 1], [Q, 1.2, 'easeOutBack'], [0.9, 1.15], [L, 1]),
            ...fling([0, 0], [0.16, 6, 'easeInOutSine'], [Q, -12, 'easeOutQuad'], [0.5, 26, 'easeInOutSine'], [0.66, 4, 'easeInOutSine'], [0.82, 22, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
        });
    }

    // ── Cae: se le doblan las patas, el islote se viene abajo y las patas se cierran alrededor, como una mano. El árbol se queda torcido ─
    {
        const L = 1, D = 4.7, DOWN = 0.46, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, 2.6, 1, 'easeOutQuad'], [0.28, 0, 2, 1], [DOWN, 0, -D, 0, 'easeInQuad'], [DOWN + 0.07, 0, -D + 1.2, 0, 'easeOutQuad'], [DOWN + 0.15, 0, -D, 0, 'easeInQuad'], [L, 0, -D, 0]), rotation: keys([0, 0, 0, 0], [0.16, 6, 0, 4, 'easeOutQuad'], [0.28, 4, 0, -4, 'easeInOutSine'], [DOWN, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
        };
        add('death', L, 'hold', {
            ...body, ...legs(L, body, (l, t) => { const k = ramp(t, DOWN, 0.94), e = k * k * (3 - 2 * k), tw = Math.sin(t * 44 + l.n * 1.9 + l.side) * ramp(t, DOWN, 0.6) * (1 - ramp(t, 0.76, 0.94)); return { free: ramp(t, DOWN - 0.06, DOWN), at: [(4 - (l.foot[0] * 0.42 + 4) * e) + tw * 0.6, D + 0.3 + Math.sin(Math.PI * k) * 5 + Math.abs(tw) * 0.6, -l.foot[1] * 0.34 * e], x: 4 * ramp(t, 0.28, DOWN) }; }),
            abdomen: { rotation: keys([0, 0, 0, 0], [0.16, -10, 0, 0, 'easeOutQuad'], [DOWN, 4, 0, 0, 'easeInQuad'], [L, 4, 0, 0]) }, head: { rotation: keys([0, 0, 0, 0], [0.16, 14, 0, 6, 'easeOutQuad'], [DOWN + 0.02, 2, 0, 0, 'easeInQuad'], [0.7, 6, 5, 3, 'easeInOutSine'], [L, 5, 5, 3, 'easeInOutSine']) },
            ...jaw([0, 0], [0.16, 36, 'easeOutQuad'], [DOWN, 2, 'easeInQuad'], [0.7, 4, 'easeInOutSine'], [L, 3]), ...lids([0, 1], [0.16, 1.15, 'easeOutQuad'], [0.6, 0.8], [0.9, 0.08, 'easeInOutSine'], [L, 0.08]), ...glance([0, 0], [0.5, 0], [0.8, 0, 0.5, 'easeInOutSine'], [L, 0, 0.5]), ...palps(L, 0, 1),
            ...fling([0, 0], [0.18, 14, 'easeOutQuad'], [DOWN + 0.02, 40, 'easeInOutSine'], [DOWN + 0.14, -6, 'easeInQuad'], [0.76, 6, 'easeInOutSine'], [L, 0, 'easeInOutSine']), tree: { rotation: keys([0, 0, 0, 0], [0.18, -3, 0, 2, 'easeOutQuad'], [DOWN + 0.02, 0, 0, 0, 'easeInQuad'], [0.66, 6, 0, -24, 'easeInQuad'], [0.74, 5, 0, -18, 'easeOutQuad'], [0.84, 6, 0, -23, 'easeInQuad'], [L, 6, 0, -22]) },
            ...cap([0, 0], [0.16, 0.5, 'easeOutQuad'], [DOWN + 0.02, 0, 'easeInQuad'], [DOWN + 0.1, 0.5, 'easeOutQuad'], [DOWN + 0.2, 0, 'easeInQuad'], [L, 0]), ...pump([0, 0], [0.16, 0.8, 'easeOutQuad'], [0.9, -0.5, 'easeInOutSine'], [L, -0.5]),
        });
    }
    A.done();
};
