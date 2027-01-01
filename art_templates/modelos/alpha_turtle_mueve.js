// Cómo se mueve la tortuga de guerra: no tiene prisa. Lo que la delata son las placas: se levantan y asoma la luz de dentro antes de que pase nada.
'use strict';
const { wave } = require('./taller');
const { keys, ramp } = require('./gestos');
module.exports = m => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'], STILL = () => ({ y: 0, z: 0 }), NONE = [1, 2, 3, 4, 5];
    const base = require('./cuatro_patas')(m, {
        size: 0.9, tailUp: -1, toe: 2, flick: 12, nail: 5.4, mane: [],
        idle: { length: 6, breath: 1.2, look: 0, tail: 5 },
        walk: { length: 1.8, part: 0.72, stride: 9, lift: [2.6, 2], low: 0.5, bob: 0.3, roll: 1.4, sway: 3, nod: 0.5, tail: 7 },
        run: { length: 0.84, part: 0.5, stride: 13, lift: [3.6, 2.8], off: { back_right: 0, front_left: 0.06, back_left: 0.5, front_right: 0.56 }, bend: 0, bob: 0.7, pitch: 1.5, low: 0.6, tail: 8, reach: 0 },
    });
    const { add, airborne } = base, A = require('./alfa')(m, 'TURTLE', base), H = A.hit;
    const { set, face, sway, tailTo, planted } = A.four({ tail: 4 });
    // Las placas: [t, lo abiertas que están, curva]. 0, cerradas; 1, de par en par. Se abren de delante a detrás, con «late» de retraso entre una y otra.
    const scutes = (list, late = 0.02) => Object.assign({}, ...NONE.map(n => {
        const k = f => list.map(([t, v, e], i) => [Math.round((i && i < list.length - 1 ? t + (n - 1) * late : t) * 1000) / 1000, f(v), e]);
        const side = { rotation: k(v => [-30 * v, 0, 0]), position: k(v => [0, 1.2 * v, 0]) };
        return { [`top_${n}`]: { position: k(v => [0, 2.2 * v, 0]) }, [`right_side_${n}`]: side, [`left_side_${n}`]: side };
    }));
    const light = (...list) => ({ glow: { scale: list.map(([t, v, e]) => [t, [1 + v * 0.1, 1 + v * 0.3, 1 + v * 0.1], e]) } });
    // Lo que cuelga: algas y cuerdas. En bucle, o de un tirón: [t, hacia fuera, curva]
    const hang = (L, amp, turns = 1) => Object.assign({}, ...[1, 2, 3, 4, 5, 6].map(i => ({ [`weed_${i}`]: { rotation: wave(L, [-amp, 0, amp * 0.5], { phase: i * 0.17, turns, base: [-amp * 0.6, 0, 0] }) } })), ...[1, 2, 3].map(i => ({ [`rope_${i}`]: { rotation: wave(L, [amp, 0, amp * 0.7], { phase: i * 0.3, turns }) } })));
    const fling = (...list) => Object.assign({}, ...[1, 2, 3, 4, 5, 6].map(i => ({ [`weed_${i}`]: { rotation: list.map(([t, v, e], n) => [Math.round((n && n < list.length - 1 ? t + (i % 3) * 0.03 : t) * 1000) / 1000, [-v, 0, v * (i % 2 ? 0.2 : -0.2)], e]) } })), ...[1, 2, 3].map(i => ({ [`rope_${i}`]: { rotation: list.map(([t, v, e]) => [t, [v * 0.8, 0, v * 0.3], e]) } })));
    const blink = (L, ...at) => ({ eyes: { scale: keys([0, 1, 1, 1], ...at.flatMap(([t, d]) => [[t, 1, 1, 1], [t + d * 0.4, 1, 0.08, 1, 'easeInOutSine'], [t + d * 0.6, 1, 0.08, 1], [t + d, 1, 1, 1, 'easeInOutSine']]), [L, 1, 1, 1]) } });
    // La cabeza, además, entra y sale del caparazón: [t, lo que entra, curva]
    const reach = (faces, ...list) => ({ ...faces, neck: { ...faces.neck, position: list.map(([t, z, e]) => [t, [0, 0, z], e]) } });

    // ── En reposo: rumia, asoma el cuello para mirar, y las placas respiran ──
    set('idle', {
        ...reach(face([0, 0, 0, 0, 0, 0, 0], [0.5, 0, 0, 0, 7, 0, 0, 'easeInOutSine'], [0.8, 0, 0, 0, 1, 0, 0, 'easeInOutSine'], [1.1, 0, 0, 0, 7, 0, 0, 'easeInOutSine'], [1.4, 0, 0, 0, 0, 0, 0, 'easeInOutSine'], [2.3, 7, 8, -4, 0, 26, 0, 'easeInOutSine'], [3.2, 7, 8, -4, 0, 28, 4], [4.2, 5, 8, -2, 0, -24, -3, 'easeInOutSine'], [4.9, 5, 8, -2, 3, -25, -3], [6, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            [0, 0], [1.4, 0], [2.3, -2.4, 'easeInOutSine'], [4.9, -2.2], [6, 0, 'easeInOutSine']),
        ...scutes([[0, 0], [1.5, 0.1, 'easeInOutSine'], [3, 0, 'easeInOutSine'], [4.5, 0.1, 'easeInOutSine'], [6, 0, 'easeInOutSine']], 0.06), ...hang(6, 4, 2), ...blink(6, [1.9, 0.6], [3.9, 0.3]),
        throat: { scale: wave(6, [0.1, 0.1, 0.16], { turns: 4, base: [1, 1, 1] }) },
    });
    // ── Echada: el caparazón en el suelo, las patas medio metidas y el cuello fuera, con los ojos cerrados. Las placas suben y bajan con cada aliento ─
    {
        const L = 6, D = 6.8, flat = v => [[0, v], [L, v]];
        add('rest', L, true, {
            body: { position: flat([0, -D, 0]) },
            ...Object.assign({}, ...ALL.map(p => ({ [`${p}_leg`]: { position: flat([p.endsWith('right') ? -2.4 : 2.4, D, p.startsWith('front') ? 1.4 : -1.4]) } }))),
            ...reach(face([0, -6, -4, 8, 0, 0, 0], [1.5, -4, -3, 6, 0, 0, 0, 'easeInOutSine'], [3, -6, -4, 8, 0, 8, 2, 'easeInOutSine'], [4.5, -4, -3, 6, 4, 8, 2, 'easeInOutSine'], [6, -6, -4, 8, 0, 0, 0, 'easeInOutSine']), [0, 2], [6, 2]),
            ...scutes([[0, 0.04], [1.5, 0.2, 'easeInOutSine'], [3, 0.04, 'easeInOutSine'], [4.5, 0.2, 'easeInOutSine'], [6, 0.04, 'easeInOutSine']], 0.05),
            eyes: { scale: keys([0, 1, 0.08, 1], [3.4, 1, 0.08, 1], [3.7, 1, 0.7, 1, 'easeInOutSine'], [4.6, 1, 0.7, 1], [5, 1, 0.08, 1, 'easeInOutSine'], [6, 1, 0.08, 1]) },
            ...fling([0, 58], [3, 54, 'easeInOutSine'], [6, 58, 'easeInOutSine']), ...sway(L, 2, 1, 22),
        });
    }
    set('walk', { ...face([0, 3, 0, -2, 0, 4, 0], [0.45, -3, 2, 2, 0, 0, 0, 'easeInOutSine'], [0.9, 3, 0, -2, 0, -4, 0, 'easeInOutSine'], [1.35, -3, 2, 2, 0, 0, 0, 'easeInOutSine'], [1.8, 3, 0, -2, 0, 4, 0, 'easeInOutSine']), ...hang(1.8, 9, 1), ...scutes([[0, 0.02], [0.45, 0.07, 'easeInOutSine'], [0.9, 0.02, 'easeInOutSine'], [1.35, 0.07, 'easeInOutSine'], [1.8, 0.02, 'easeInOutSine']], 0) });
    set('run', { ...reach(face([0, 6, 2, -6, 8, 3, 0], [0.21, 0, 4, -2, 10, 0, 0, 'easeInOutSine'], [0.42, 6, 2, -6, 8, -3, 0, 'easeInOutSine'], [0.63, 0, 4, -2, 10, 0, 0, 'easeInOutSine'], [0.84, 6, 2, -6, 8, 3, 0, 'easeInOutSine']), [0, -2.4], [0.84, -2.4]), ...hang(0.84, 15, 2), ...sway(0.84, 8, 1, 16), ...scutes([[0, 0.05], [0.21, 0.16, 'easeInOutSine'], [0.42, 0.05, 'easeInOutSine'], [0.63, 0.16, 'easeInOutSine'], [0.84, 0.05, 'easeInOutSine']], 0) });
    const arm = (s, L, body, up, leg, shin, hoof) => airborne('front_' + s, L, 0.02, body, STILL, { weight: up, bones: { leg: keys(...leg), shin: keys(...shin), hoof: keys(...hoof) } });

    // ── El mazazo: se empina sobre las patas de atrás, con el caparazón por delante, y se deja caer a plomo ─
    {
        const T = H.slam, L = T + 0.7, body = {
            body: { position: keys([0, 0, 0, 0], [0.18, 0, -2, 1, 'easeInOutSine'], [T - 0.34, 0, 2.2, 4, 'easeInOutSine'], [T - 0.16, 0, 2.8, 4.2], [T, 0, -2.2, -1, 'easeInQuad'], [T + 0.08, 0, -4, -1, 'easeOutQuad'], [T + 0.2, 0, -1.6, -0.6, 'easeInOutSine'], [T + 0.32, 0, -2.6, -0.4, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.18, -5, 0, 0, 'easeInOutSine'], [T - 0.34, 34, 0, 0, 'easeInOutSine'], [T - 0.16, 38, 0, 0], [T, -3, 0, 0, 'easeInQuad'], [T + 0.08, -5, 0, 0, 'easeOutQuad'], [T + 0.2, 2, 0, 0, 'easeInOutSine'], [T + 0.32, -1, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, up = t => ramp(t, 0.16, 0.3) * (1 - ramp(t, T - 0.05, T)), feet = planted(L, body, 'back_right', 'back_left');
        for (const [i, s] of SIDES.entries()) Object.assign(feet, arm(s, L, body, up, [[0, 10, 0, 0], [T - 0.34, 34, 0, (i ? -1 : 1) * 16, 'easeInOutSine'], [T - 0.16, 44, 0, (i ? -1 : 1) * 22], [T, 6, 0, 0, 'easeInQuad']], [[0, -20, 0, 0], [T - 0.34, -34, 0, 0, 'easeInOutSine'], [T, -4, 0, 0, 'easeInQuad']], [[0, 0, 0, 0], [T - 0.16, 26, 0, 0, 'easeInOutSine'], [T, 0, 0, 0, 'easeInQuad']]));
        add('slam', L, false, {
            ...body, ...feet,
            ...reach(face([0, 0, 0, 0, 0, 0, 0], [0.18, -4, -2, 4, 0, 0, 0, 'easeInOutSine'], [T - 0.34, -10, -12, -8, 14, 0, 0, 'easeInOutSine'], [T - 0.16, -12, -14, -10, 22, 0, 0], [T, 4, 2, 2, 4, 0, 0, 'easeInQuad'], [T + 0.1, 10, 6, -2, 0, 0, 0, 'easeOutQuad'], [T + 0.3, 4, 0, 0, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
                [0, 0], [T - 0.34, -1.6, 'easeInOutSine'], [T - 0.16, -1.8], [T, 5, 'easeInQuad'], [T + 0.2, 5.6], [L, 0, 'easeInOutSine']),
            ...scutes([[0, 0], [T - 0.3, 0.3, 'easeInOutSine'], [T - 0.1, 0.34], [T, 0, 'easeInQuad'], [T + 0.08, 0.6, 'easeOutQuad'], [T + 0.24, 0, 'easeInQuad'], [T + 0.32, 0.12, 'easeOutQuad'], [L, 0, 'easeInOutSine']], 0.008), ...light([0, 0], [T - 0.16, 0.4, 'easeInOutSine'], [T + 0.06, 1, 'easeOutQuad'], [L, 0, 'easeInOutSine']),
            ...fling([0, 0], [T - 0.2, 6, 'easeInOutSine'], [T, -10, 'easeInQuad'], [T + 0.12, 58, 'easeOutQuad'], [T + 0.34, 4, 'easeInOutSine'], [L, 0, 'easeInOutSine']), ...tailTo([0, 0], [T - 0.3, 24, 8, 'easeInOutSine'], [T - 0.14, 26, -8], [T + 0.08, 40, 0, 'easeOutQuad'], [T + 0.34, -4, 0, 'easeInOutSine'], [L - 0.1, 0, 0, 'easeInOutSine']),
        });
    }

    // ── La onda: se encierra del todo y se abre como una flor, con la luz creciendo dentro. Las placas se cierran de golpe y todo tiembla ─
    {
        const T = H.ring, L = T + 0.8, IN = 0.3, D = 6.8, sink = [[0, 0], [0.1, 0.4, 'easeOutQuad'], [IN, -D, 'easeInQuad'], [IN + 0.06, -D + 0.5, 'easeOutQuad'], [IN + 0.12, -D, 'easeInQuad'], [T - 0.16, -D], [T - 0.07, -D + 3.4, 'easeOutQuad'], [T, -D, 'easeInQuad'], [T + 0.06, -D + 0.8, 'easeOutQuad'], [T + 0.13, -D, 'easeInQuad'], [T + 0.36, -D], [L, 0, 'easeInOutSine']];
        const pulled = [[0, 0], [0.1, 0], [IN, 1, 'easeInQuad'], [T + 0.36, 1], [L, 0, 'easeInOutSine']];
        // Las patas no se doblan: se meten. Suben por dentro lo mismo que baja el caparazón, y así el pie no se hunde
        const tuck = (p, k) => ({ [`${p}_leg`]: { position: pulled.map(([t, v, e]) => [t, [-k * 4.6 * v, D * v + (v ? 0 : 0), (p.startsWith('front') ? 3.2 : -3.2) * v], e]) } });
        add('ring', L, false, {
            body: { position: sink.map(([t, y, e]) => [t, [0, y, 0], e]), rotation: keys([0, 0, 0, 0], [T - 0.16, 0, 0, 0], [T - 0.07, 0, 5, 0, 'easeOutQuad'], [T, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
            ...Object.assign({}, ...ALL.map(p => tuck(p, p.endsWith('right') ? 1 : -1))),
            ...reach(face([0, 0, 0, 0, 0, 0, 0], [0.1, 4, 4, -4, 8, 0, 0, 'easeOutQuad'], [IN, -2, 8, -6, 0, 0, 0, 'easeInQuad'], [T + 0.4, -2, 8, -6, 0, 0, 0], [L - 0.14, 3, 4, -2, 6, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']), [0, 0], [0.1, -1.4, 'easeOutQuad'], [IN, 10.5, 'easeInQuad'], [T + 0.4, 10.5], [L - 0.14, -1, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
            ...scutes([[0, 0], [0.16, 0], [IN + 0.06, 0.2, 'easeOutQuad'], [T - 0.24, 0.95, 'easeInOutSine'], [T - 0.1, 1.05], [T - 0.02, 0, 'easeInQuad'], [T + 0.06, 0.26, 'easeOutQuad'], [T + 0.14, 0, 'easeInQuad'], [L, 0]], 0.012),
            ...light([0, 0], [IN, 0.2, 'easeInOutSine'], [T - 0.16, 2, 'easeInOutSine'], [T, 0.4, 'easeInQuad'], [L, 0, 'easeInOutSine']),
            ...fling([0, 0], [IN, 30, 'easeInQuad'], [IN + 0.2, 62, 'easeOutQuad'], [T - 0.12, 54], [T + 0.1, 96, 'easeOutQuad'], [T + 0.34, 62, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
            ...tailTo([0, 0], [0.1, 10, 0, 'easeOutQuad'], [IN, 30, 40, 'easeInQuad'], [T + 0.36, 30, 40], [L - 0.1, 0, 0, 'easeInOutSine']),
        });
    }

    // ── El escupitajo: mete la cabeza, se le hincha la garganta, y la saca de golpe con el pico abierto ─
    {
        const T = H.spit, L = T + 0.55, body = {
            body: { position: keys([0, 0, 0, 0], [T - 0.2, 0, -0.8, 2.6, 'easeInOutSine'], [T - 0.08, 0, -1, 3], [T, 0, -0.4, -1.6, 'easeInQuad'], [T + 0.1, 0, -0.8, 1, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [T - 0.2, 7, 0, 0, 'easeInOutSine'], [T - 0.08, 8, 0, 0], [T, -3, 0, 0, 'easeInQuad'], [T + 0.12, 3, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        add('spit', L, false, {
            ...body, ...planted(L, body, ...ALL),
            ...reach(face([0, 0, 0, 0, 0, 0, 0], [T - 0.2, 10, 14, -10, 0, 0, 0, 'easeInOutSine'], [T - 0.08, 12, 16, -12, 3, 0, 0], [T, 4, 4, 2, 40, 0, 0, 'easeInQuad'], [T + 0.14, 4, 2, 4, 36, 0, 0], [T + 0.3, 0, 0, 2, 8, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
                [0, 0], [T - 0.2, 4.4, 'easeInOutSine'], [T - 0.08, 4.8], [T, -4.4, 'easeInQuad'], [T + 0.14, -3.8], [L, 0, 'easeInOutSine']),
            throat: { scale: keys([0, 1, 1, 1], [0.14, 1.1, 1, 1.2, 'easeInOutSine'], [T - 0.2, 1.7, 1.15, 2.1, 'easeInOutSine'], [T - 0.1, 1.85, 1.2, 2.35], [T, 1, 1, 1, 'easeInQuad'], [T + 0.06, 1.3, 1.1, 1.5, 'easeOutQuad'], [T + 0.2, 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]) },
            ...scutes([[0, 0], [T - 0.16, 0.24, 'easeInOutSine'], [T, 0.02, 'easeInQuad'], [T + 0.1, 0.16, 'easeOutQuad'], [L, 0, 'easeInOutSine']], 0.014), ...light([0, 0], [T - 0.12, 0.8, 'easeInOutSine'], [T + 0.06, 0, 'easeInQuad'], [L, 0]),
            ...fling([0, 0], [T - 0.1, -6, 'easeInOutSine'], [T + 0.08, 24, 'easeOutQuad'], [L, 0, 'easeInOutSine']), ...tailTo([0, 0], [T - 0.16, -6, 0, 'easeInOutSine'], [T + 0.06, 24, 0, 'easeOutQuad'], [L - 0.08, 0, 0, 'easeInOutSine']),
        });
    }

    // ── A media vida: se estira sobre las cuatro patas, saca el cuello y se le ponen las placas de punta, repicando ─
    {
        const P = 0.35, L = 1.2, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, -2.6, 1.4, 'easeInOutSine'], [P, 0, 0.6, -0.8, 'easeOutBack'], [0.85, 0, 0.5, -0.6], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.16, -4, 0, 0, 'easeInOutSine'], [P, 7, 0, 0, 'easeOutBack'], [0.48, 7, 0, 2], [0.6, 7, 0, -2], [0.72, 7, 0, 1.6], [0.85, 6, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        add('rage', L, false, {
            ...body, ...planted(L, body, ...ALL),
            ...reach(face([0, 0, 0, 0, 0, 0, 0], [0.16, -6, 4, -2, 0, 0, 0, 'easeInOutSine'], [P, 12, 8, -6, 38, 0, 0, 'easeOutBack'], [0.48, 12, 8, -6, 40, 12, 5], [0.6, 12, 8, -6, 36, -12, -5], [0.72, 12, 8, -6, 40, 9, 4], [0.85, 10, 6, -4, 32, 0, 0], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']), [0, 0], [0.16, 6, 'easeInOutSine'], [P, -4, 'easeOutBack'], [0.85, -3.6], [L, 0, 'easeInOutSine']),
            ...scutes([[0, 0], [0.16, 0], [P, 0.85, 'easeOutBack'], [0.46, 0.4], [0.54, 0.85], [0.62, 0.45], [0.7, 0.85], [0.78, 0.5], [0.88, 0.7], [1.06, 0, 'easeInQuad'], [L, 0]], 0.008), ...light([0, 0], [P, 1.6, 'easeOutBack'], [0.88, 1.2], [L, 0, 'easeInOutSine']),
            ...fling([0, 0], [0.16, -8, 'easeInOutSine'], [P, 50, 'easeOutQuad'], [0.5, 26], [0.62, 44], [0.74, 24], [L, 0, 'easeInOutSine']), ...tailTo([0, 0], [0.16, -6, 0, 'easeInOutSine'], [P, 34, 16, 'easeOutBack'], [0.6, 32, -16, 'easeInOutSine'], [0.84, 30, 10, 'easeInOutSine'], [L - 0.1, 0, 0, 'easeInOutSine']),
        });
    }

    // ── Cae: le fallan las patas de delante, luego todas, y se queda con el cuello estirado en el suelo y las placas entreabiertas ─
    {
        const L = 1, A1 = 0.26, DOWN = 0.56, D = 6.8;
        const splay = (p, k, t) => ({ [`${p}_leg`]: { rotation: keys([0, 0, 0, 0], [t - 0.14, 0, 0, 0], [t, p.startsWith('front') ? 16 : -14, 0, k * 62, 'easeInQuad'], [t + 0.08, p.startsWith('front') ? 16 : -14, 0, k * 56, 'easeOutQuad'], [L, p.startsWith('front') ? 18 : -16, 0, k * 64, 'easeInOutSine']) }, [`${p}_hoof`]: { rotation: keys([0, 0, 0, 0], [t - 0.14, 0, 0, 0], [t, 0, 0, k * 14, 'easeInQuad'], [L, 0, 0, k * 18, 'easeInOutSine']) } });
        add('death', L, 'hold', {
            body: { position: keys([0, 0, 0, 0], [A1 - 0.14, 0, 0.3, 0.6, 'easeOutQuad'], [A1, 0, -3.4, 0, 'easeInQuad'], [A1 + 0.1, 0, -3, 0, 'easeOutQuad'], [DOWN, 0, -D, -0.6, 'easeInQuad'], [DOWN + 0.07, 0, -D + 0.9, -0.6, 'easeOutQuad'], [DOWN + 0.15, 0, -D, -0.6, 'easeInQuad'], [L, 0, -D, -0.6]),
                rotation: keys([0, 0, 0, 0], [A1 - 0.14, 3, 0, 0, 'easeOutQuad'], [A1, -12, 0, 3, 'easeInQuad'], [A1 + 0.1, -11, 0, 2, 'easeOutQuad'], [DOWN, 0, 0, 0, 'easeInQuad'], [DOWN + 0.07, 1.5, 0, -1, 'easeOutQuad'], [DOWN + 0.15, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
            ...splay('front_right', 1, A1), ...splay('front_left', -1, A1 + 0.04), ...splay('back_right', 1, DOWN), ...splay('back_left', -1, DOWN - 0.03),
            ...reach(face([0, 0, 0, 0, 0, 0, 0], [A1 - 0.1, 14, 10, -4, 24, 0, 8, 'easeOutQuad'], [A1 + 0.1, 20, 6, -6, 18, 0, 4, 'easeInOutSine'], [DOWN + 0.08, -12, -10, 20, 14, 4, 0, 'easeInQuad'], [DOWN + 0.16, -10, -9, 18, 8, 4, 0, 'easeOutQuad'], [L, -12, -10, 20, 10, 5, 4, 'easeInOutSine']), [0, 0], [A1, -3, 'easeOutQuad'], [DOWN + 0.08, -4, 'easeInOutSine'], [L, -4]),
            ...scutes([[0, 0], [A1, 0.3, 'easeOutQuad'], [DOWN, 0.1, 'easeInQuad'], [DOWN + 0.07, 0.45, 'easeOutQuad'], [DOWN + 0.2, 0.05, 'easeInQuad'], [L, 0.12, 'easeInOutSine']], 0.01), ...light([0, 0], [A1, 0.6, 'easeOutQuad'], [L, -0.8, 'easeInOutSine']),
            ...fling([0, 0], [A1, 20, 'easeOutQuad'], [DOWN + 0.08, 74, 'easeOutQuad'], [L, 60, 'easeInOutSine']), ...tailTo([0, 0], [A1, 12, 8, 'easeOutQuad'], [DOWN + 0.06, 32, 4, 'easeInQuad'], [L - 0.1, 24, 12, 'easeInOutSine']),
            eyes: { scale: keys([0, 1, 1, 1], [DOWN + 0.1, 1, 1, 1], [L - 0.06, 1, 0.08, 1, 'easeInQuad'], [L, 1, 0.08, 1]) },
        });
    }
    A.done();
};
