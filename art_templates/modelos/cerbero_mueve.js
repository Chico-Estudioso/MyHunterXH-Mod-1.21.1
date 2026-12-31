// Cómo se mueve el Cerbero. Las patas, las de siempre, más bajas y con el lomo suelto. Las cabezas no: cada una va a lo suyo, y muerden una detrás de otra.
'use strict';
const { chain: tail } = require('./gestos');
module.exports = (m, { both, keys, ramp, wave }) => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'], HEADS = ['', '_a', '_b'];
    const { legs, add, airborne } = require('./cuatro_patas')(m, {
        size: 0.78, rear: 50, tailUp: -1, toe: 6, flick: 14, nail: 5.6,
        idle: { length: 4, breath: 1.8, look: 0, tail: 10 },
        walk: { length: 0.96, part: 0.6, stride: 12, lift: [2.8, 2.2], bob: 0.35, roll: 1.4, sway: 2.2, nod: 0, tail: 12 },
        run: { length: 0.5, stride: 19, lift: [5, 4.4], bend: 1.6, bob: 1.4, tail: 8 },
    });
    const set = (name, bones) => Object.assign(m.animations[name].bones, bones), R = v => Math.round(v * 1000) / 1000;
    // Una cabeza entera: [t, cuello, nuca, cabeza, boca, girar, curva]. Girar es hacia los lados; con + mira a su derecha.
    const face = (s, ...list) => {
        const col = (f) => list.map(([t, n, k, h, j, turn = 0, e]) => [R(t), f(n, k, h, j, -turn), e]);
        return {
            ['neck' + s]: { rotation: col((n, k, h, j, y) => [n, y * 0.4, 0]) }, ['neck_top' + s]: { rotation: col((n, k, h, j, y) => [k, y * 0.3, 0]) },
            ['head' + s]: { rotation: col((n, k, h, j, y) => [h, y * 0.3, y * 0.15]) }, ['jaw' + s]: { rotation: col((n, k, h, j) => [-j, 0, 0]) },
        };
    };
    const ears = (s, ...list) => Object.fromEntries([1, 2].map(i => [`ear${s}_${i}`, { rotation: list.map(([t, back, e]) => [t, [back, 0, 0], e]) }]));
    const hackles = (...list) => Object.fromEntries([1, 2, 3].map(i => [`mane_${i}`, { rotation: list.map(([t, k, e]) => [t, [-26 * k, 0, 0], e]) }]));
    const chain = (length, amp, turns, base = 0) => Object.fromEntries([1, 2, 3].map(i => [`chain_${i}`, { rotation: wave(length, [amp, 0, amp * 0.5], { turns, phase: i * 0.14, base: [i === 1 ? base : 0, 0, 0] }) }]));

    // ── En reposo: la a olisquea el suelo, la b le gruñe y amaga un bocado, y la de en medio mira y calla ─
    set('idle', {
        ...face('', [0, 0, 0, 0, 0, 0], [1.2, 2, 2, -3, 0, 10, 'easeInOutSine'], [2.3, 0, 0, 0, 0, 0, 'easeInOutSine'], [2.7, 3, 3, -6, 0, -14, 'easeInOutSine'], [3.4, 3, 3, -6, 0, -14], [4, 0, 0, 0, 0, 0, 'easeInOutSine']),
        ...face('_a', [0, 0, 0, 0, 0, 0], [0.5, -20, -16, 14, 0, 6, 'easeInOutSine'], [0.7, -21, -14, 8, 0, 8], [0.84, -20, -16, 14, 0, 7], [0.98, -21, -14, 8, 0, 10], [1.12, -20, -16, 14, 0, 12], [1.6, -18, -12, 10, 0, 16, 'easeInOutSine'],
            [2.2, 2, 4, 2, 0, -6, 'easeInOutSine'], [2.46, 2, 4, 2, 0, -6], [2.56, 16, 10, -8, 4, 12, 'easeOutQuad'], [3.1, 10, 6, -4, 0, 8, 'easeInOutSine'], [4, 0, 0, 0, 0, 0, 'easeInOutSine']),
        ...face('_b', [0, 0, 0, 0, 5, 0], [0.9, 2, 0, 0, 12, 6, 'easeInOutSine'], [1.1, 2, 0, 0, 9, 7], [1.3, 2, 0, 0, 13, 7], [1.5, 2, 0, 0, 9, 8], [2.1, 6, 8, -6, 8, 14, 'easeInOutSine'], [2.4, 10, 10, -10, 22, 18, 'easeInOutSine'],
            [2.5, -2, -6, 8, 0, 34, 'easeInQuad'], [2.62, 0, -4, 6, 14, 30, 'easeOutQuad'], [3.3, 2, 0, 0, 12, 10, 'easeInOutSine'], [4, 0, 0, 0, 5, 0, 'easeInOutSine']),
        ...ears('', [0, 0], [2.4, 0], [2.52, 20, 'easeOutQuad'], [3.4, 14], [4, 0, 'easeInOutSine']), ...ears('_a', [0, 0], [2.44, 0], [2.54, 40, 'easeOutQuad'], [3.2, 0, 'easeInOutSine'], [4, 0]), ...ears('_b', [0, 0], [2.5, 0], [2.6, -14, 'easeOutQuad'], [4, 0, 'easeInOutSine']),
        ...hackles([0, 0], [2, 0.1, 'easeInOutSine'], [2.5, 0.5, 'easeOutQuad'], [4, 0, 'easeInOutSine']), ...chain(4, 5, 2),
    });
    // ── Al paso: cada una lleva su compás ────────────────────────────────────
    {
        const L = 0.96, go = (s, phase, n, k, h, turns = 1) => ({ ['neck' + s]: { rotation: wave(L, [2.4, 3, 0], { phase, turns, base: [n, 0, 0] }) }, ['neck_top' + s]: { rotation: wave(L, [2, 3, 0], { phase: phase + 0.12, turns, base: [k, 0, 0] }) }, ['head' + s]: { rotation: wave(L, [-3, 2, 1.5], { phase: phase + 0.2, turns, base: [h, 0, 0] }) } });
        set('walk', { ...go('', 0.1, -4, -2, 6, 2), ...go('_a', 0.45, -8, -6, 10), ...go('_b', 0.8, 2, 0, 0), ...chain(L, 12, 2), ...hackles([0, 0], [L, 0]) });
    }
    // ── Corriendo: los tres cuellos por delante, y las bocas abiertas a destiempo ─
    {
        const L = 0.5, go = (s, phase, n, k, h) => ({ ['neck' + s]: { rotation: wave(L, [6, 0, 0], { phase, base: [n, 0, 0] }) }, ['neck_top' + s]: { rotation: wave(L, [4, 0, 0], { phase: phase + 0.1, base: [k, 0, 0] }) }, ['head' + s]: { rotation: wave(L, [-6, 0, 0], { phase: phase + 0.05, base: [h, 0, 0] }) }, ['jaw' + s]: { rotation: wave(L, [-7, 0, 0], { phase, base: [-14, 0, 0] }) } });
        set('run', { ...go('', 0.45, -22, -12, 30), ...go('_a', 0.62, -6, -6, 14), ...go('_b', 0.8, 8, 4, -6), ...chain(L, 14, 1, -40), ...ears('', [0, 34], [L, 34]), ...ears('_a', [0, 62], [L, 62]), ...hackles([0, -0.5], [L, -0.5]), ...tail('tail', 5, L, 7, 1, -10) });
    }

    // Lo que hace una cabeza al morder en el momento t: se echa atrás, se estira de golpe con la boca abierta y cierra. n, k, h: cuánto se estira.
    const bite = (s, start, t, end, L, back, out, turn = 0) => face(s, [0, 0, 0, 0, 0, 0], [start, ...back, 14, 0, 'easeInOutSine'], [t - 0.09, back[0] * 1.1, back[1] * 1.1, back[2] * 1.1, 38, turn * 0.3, 'easeInOutSine'], [t, ...out, 34, turn, 'easeInQuad'], [t + 0.03, ...out, 0, turn, 'easeInQuad'],
        [t + 0.12, out[0] * 0.8, out[1] * 0.8, out[2] * 0.8, 0, turn + 12, 'easeInOutSine'], [t + 0.2, out[0] * 0.7, out[1] * 0.7, out[2] * 0.7, 0, turn - 12, 'easeInOutSine'], [end, 0, 0, 0, 0, 0, 'easeInOutSine'], ...(end < L ? [[L, 0, 0, 0, 0, 0]] : []));

    // ── Atacar: se agacha y las tres se echan atrás (aviso). Muerde la b, la a y, arriba, la de en medio ─
    {
        const L = 1, body = {
            body: { position: keys([0, 0, 0, 0], [0.24, 0, -2.4, 3.4, 'easeInOutSine'], [0.32, 0, -2.6, 3.8], [0.42, 0, -1.6, -4, 'easeInQuad'], [0.54, 0, -0.8, -5, 'easeOutQuad'], [0.7, 0, -1, -4], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.24, -5, 0, 0, 'easeInOutSine'], [0.32, -6, 0, 0], [0.42, 1, 0, 0, 'easeInQuad'], [0.54, 6, 0, 0, 'easeOutQuad'], [0.7, 3, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [0.3, 0, 0, 0], [0.36, 0, -9, 0, 'easeInQuad'], [0.46, 0, 9, 0, 'easeInOutSine'], [0.58, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        };
        add('attack', L, false, {
            ...body, ...Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, body, () => ({ y: 0, z: 0 })))),
            ...bite('_b', 0.2, 0.36, 0.86, L, [22, 24, -26], [-10, -16, 24], 22), ...bite('_a', 0.22, 0.45, 0.92, L, [22, 24, -24], [-16, -18, 30], -20), ...bite('', 0.24, 0.55, L, L, [26, 22, -26], [-30, -24, 46]),
            ...ears('', [0, 0], [0.24, 34, 'easeInOutSine'], [0.6, 40], [L, 0, 'easeInOutSine']), ...ears('_a', [0, 0], [0.24, 60, 'easeInOutSine'], [0.6, 64], [L, 0, 'easeInOutSine']),
            ...hackles([0, 0], [0.24, 1, 'easeOutQuad'], [0.7, 0.9], [L, 0, 'easeInOutSine']), ...chain(L, 14, 2),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.3, -30, 0, 0, 'easeInOutSine'], [0.5, -44, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── Lanzar: hunden las tres la cabeza (aviso) y aúllan, una detrás de otra ─
    {
        const L = 1.4, HIT = 0.62, body = {
            body: { position: keys([0, 0, 0, 0], [0.36, 0, -2.6, 1.6, 'easeInOutSine'], [0.48, 0, -2.9, 1.8], [HIT, 0, 0.6, 1.4, 'easeInQuad'], [0.72, 0, 0.2, 1.6, 'easeOutQuad'], [1.02, 0, 0.3, 1.6], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.36, -9, 0, 0, 'easeInOutSine'], [0.48, -10, 0, 0], [HIT, 14, 0, 0, 'easeInQuad'], [1.02, 13, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const howl = (s, late, down, up) => face(s, [0, 0, 0, 0, 0, 0], [0.34, ...down, 0, 0, 'easeInOutSine'], [0.48, ...down.map(v => v * 1.08), 4, 0], [HIT + late, ...up, 34, 0, 'easeOutBack'], [0.84 + late, up[0] - 2, up[1] - 2, up[2] + 4, 26, 3, 'easeInOutSine'], [1.02, ...up, 32, -3, 'easeInOutSine'], [1.14, up[0] * 0.8, up[1] * 0.8, up[2] * 0.8, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 'easeInOutSine']);
        add('cast', L, false, {
            ...body, ...Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, body, () => ({ y: 0, z: 0 })))),
            ...howl('', 0, [-26, -20, -16], [16, 14, 30]), ...howl('_a', 0.06, [-14, -14, -16], [16, 20, 44]), ...howl('_b', 0.12, [0, -4, -16], [22, 30, 48]),
            ...ears('', [0, 0], [0.48, 20], [HIT, 40, 'easeOutQuad'], [1.02, 40], [L, 0, 'easeInOutSine']), ...ears('_a', [0, 0], [0.48, 20], [HIT + 0.06, 66, 'easeOutQuad'], [1.02, 66], [L, 0, 'easeInOutSine']),
            ...hackles([0, 0], [0.48, 0.3, 'easeInOutSine'], [HIT + 0.04, 1.3, 'easeOutBack'], [1.02, 1.1], [L, 0, 'easeInOutSine']), ...chain(L, 10, 2, 0),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.48, 6, 0, 0, 'easeInOutSine'], [HIT + 0.06, -30, 0, 0, 'easeOutBack'], [1.02, -26, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── La ráfaga: a dos patas en el aire, delante de ti. Una boca cada 0,15 s, por turnos; al final, las tres en el mismo sitio ─
    const LEAN = 22, hang = both({
        back_right_leg: { rotation: keys([0, -64, 0, -6]) }, back_right_shin: { rotation: keys([0, 24, 0, 0]) }, back_right_foot: { rotation: keys([0, -28, 0, 0]) }, back_right_hoof: { rotation: keys([0, -30, 0, 0]) },
        front_right_leg: { rotation: keys([0, 62, 0, 12]) }, front_right_shin: { rotation: keys([0, -50, 0, 0]) }, front_right_hoof: { rotation: keys([0, 20, 0, 0]) },
    });
    const DRAWN = { '': [14, 14, -30], _a: [18, 20, -22], _b: [30, 32, -30] }, OUT = { '': [-32, -30, 40], _a: [-20, -20, 24], _b: [-4, -10, 8] };
    {
        const L = 0.5;
        add('rush_wind', L, 'hold', {
            root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: keys([0, 0, 8, 22], [0.3, 0, 9, 0, 'easeOutCubic'], [L, 0, 9, 4, 'easeInOutSine']) },
            body: { rotation: keys([0, -20, 0, 0], [0.34, LEAN + 6, 0, 0, 'easeOutCubic'], [L, LEAN + 8, 0, 0]) },
            ...Object.assign({}, ...HEADS.map((s, i) => face(s, [0, 0, 0, 0, 0, 0], [0.3 + i * 0.05, ...DRAWN[s], 34, 0, 'easeOutCubic'], [L, ...DRAWN[s], 36, 0]))),
            ...hang, ...hackles([0, 0], [0.36, 1.2, 'easeOutBack'], [L, 1.1]), ...ears('', [0, 0], [0.4, 40, 'easeOutQuad']), ...ears('_a', [0, 0], [0.4, 64, 'easeOutQuad']),
            tail_1: { rotation: keys([0, 0, 0, 0], [L, -34, 0, 0, 'easeInOutSine']) },
        });
    }
    {
        const L = 1.5, BEAT = 0.15, TURNS = ['_b', '_a', '', '_a', '_b', '', '_b', '_a'], side = { '': 0, _a: -16, _b: 18 }, lists = { '': [], _a: [], _b: [] }, twist = [[0, [0, 0, 0]]];
        for (const s of HEADS) lists[s].push([0, ...DRAWN[s], 36, 0]);
        TURNS.forEach((s, i) => {
            const t = i * BEAT, l = lists[s], w = side[s];
            if (t) l.push([t, ...DRAWN[s], 38, w * 0.2, 'easeInOutSine']);
            l.push([t + 0.055, ...OUT[s], 34, w, 'easeInQuad'], [t + 0.075, ...OUT[s], 0, w, 'easeInQuad'], [t + 0.12, OUT[s][0] + 5, OUT[s][1], OUT[s][2], 0, w + 8], [t + 0.24, ...DRAWN[s], 30, 0, 'easeOutQuad']);
            twist.push([R(t + 0.06), [-3, -w * 0.5, w * 0.25], 'easeInQuad'], [R(t + 0.14), [2, -w * 0.15, 0], 'easeInOutSine']);
        });
        for (const s of HEADS) { // las tres, al centro
            const l = lists[s].filter(v => v[0] < 1.27), c = s === '_a' ? 34 : s === '_b' ? -36 : 0, o = OUT[s];
            l.push([1.32, DRAWN[s][0] * 1.3, DRAWN[s][1] * 1.3, DRAWN[s][2], 42, 0, 'easeInOutSine'], [1.42, o[0], o[1] - 4, o[2] + 4, 36, c, 'easeInQuad'], [1.44, o[0], o[1] - 4, o[2] + 4, 0, c, 'easeInQuad'], [L, o[0], o[1] - 4, o[2] + 4, 0, c]);
            lists[s] = l;
        }
        add('rush', L, 'hold', {
            root: { position: keys([0, 0, 9, 4], [0.06, 0, 8, -3, 'easeInQuad'], [0.6, 0, 9.5, -4, 'easeInOutSine'], [1.2, 0, 9, -3, 'easeInOutSine'], [1.32, 0, 14, 5, 'easeInOutSine'], [1.42, 0, 5, -11, 'easeInCubic'], [L, 0, 4.6, -11]) },
            body: { rotation: keys([0, LEAN + 8, 0, 0], [0.06, LEAN, 0, 0, 'easeInQuad'], [1.2, LEAN, 0, 0], [1.32, LEAN + 20, 0, 0, 'easeInOutSine'], [1.42, LEAN - 30, 0, 0, 'easeInCubic'], [L, LEAN - 28, 0, 0]) },
            chest: { rotation: [...twist, [1.32, [6, 0, 0], 'easeInOutSine'], [L, [0, 0, 0], 'easeOutQuad']] },
            ...Object.assign({}, ...HEADS.map(s => face(s, ...lists[s]))),
            ...hang, ...hackles([0, 1.1], [1.2, 1], [1.32, 1.4, 'easeInOutSine'], [1.42, 0.4, 'easeInCubic'], [L, 0.5]), ...ears('', [0, 40], [L, 40]), ...ears('_a', [0, 64], [L, 64]), ...chain(L, 16, 5),
            ...Object.fromEntries([1, 2, 3, 4, 5].map(i => [`tail_${i}`, { rotation: wave(L, [4, 5 + i * 2, 0], { turns: 5, phase: i * 0.13, base: [i === 1 ? -34 : 0, 0, 0] }) }])),
        });
    }

    // ── Fundirse: se agazapa detrás, salta con las tres bocas abiertas y te muerde: la de en medio, la cabeza; las otras dos, los brazos ─
    {
        const L = 2, IN = 1, body = {
            body: { position: keys([0, 0, 0, 0], [0.3, 0, -3.4, 3, 'easeInOutSine'], [0.44, 0, -3.8, 3.4], [0.62, 0, 8, -2, 'easeOutQuad'], [0.82, 0, 12, -2, 'easeOutQuad'], [IN, 0, 10, 0, 'easeInQuad'], [L, 0, 10, 0]),
                rotation: keys([0, 0, 0, 0], [0.3, -6, 0, 0, 'easeInOutSine'], [0.44, -8, 0, 0], [0.62, 26, 0, 0, 'easeOutQuad'], [0.82, 8, 0, 0, 'easeInOutSine'], [IN, -16, 0, 0, 'easeInQuad'], [L, -16, 0, 0]) },
        };
        const feet = {}, up = t => ramp(t, 0.46, 0.54);
        for (const s of SIDES) {
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: up, bones: { leg: keys([0, -58, 0, 0], [0.8, -40, 0, 0]), shin: keys([0, 22, 0, 0]), foot: keys([0, -24, 0, 0]), hoof: keys([0, -28, 0, 0]) } }));
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: up, bones: { leg: keys([0, 70, 0, 10], [0.8, 84, 0, 16]), shin: keys([0, -54, 0, 0], [0.8, -20, 0, 0]), hoof: keys([0, 26, 0, 0]) } }));
        }
        const lunge = (s, out, turn) => face(s, [0, 0, 0, 0, 0, 0], [0.3, ...DRAWN[s], 12, 0, 'easeInOutSine'], [0.44, ...DRAWN[s], 18, 0], [0.7, out[0] * 0.5, out[1] * 0.5, out[2] * 0.4, 42, turn * 0.5, 'easeInOutSine'], [0.88, ...out, 46, turn, 'easeInOutSine'], [IN, ...out, 8, turn, 'easeInQuad'], [L, ...out, 8, turn]);
        add('fuse', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.46, 0, 0, 0], [IN, 0, 8, -34, 'easeInSine'], [L, 0, 8, -34]), scale: keys([0, 1, 1, 1], [0.84, 1, 1, 1], [IN, 0.12, 0.12, 0.12, 'easeInCubic'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) },
            ...body, ...feet,
            ...lunge('', [-18, -22, 26], 0), ...lunge('_a', [-6, -10, 8], 8), ...lunge('_b', [8, 6, -6], -8),
            ...hackles([0, 0], [0.44, 1, 'easeInOutSine'], [0.66, 1.3, 'easeOutQuad'], [L, 0.6]), ...ears('', [0, 0], [0.4, 40, 'easeInOutSine'], [L, 40]), ...ears('_a', [0, 0], [0.4, 64, 'easeInOutSine'], [L, 64]),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.44, -14, 0, 0, 'easeInOutSine'], [0.64, 10, 0, 0, 'easeOutQuad'], [0.84, -40, 0, 0, 'easeInOutSine'], [L, -40, 0, 0]) },
        });
    }
};
