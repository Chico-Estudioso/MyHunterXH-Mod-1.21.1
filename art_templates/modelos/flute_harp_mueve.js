// Cómo se mueve la que cae desde arriba: anda como una garza, toca sus propias cuerdas con el pico y, al saltar, abre las dos arpas y le suenan todas seguidas. Cae con las garras por delante.
'use strict';
const { wave, mirrorTrack } = require('./taller'), { Legs, at: read, thin } = require('./patas'), { keys, both, ramp } = require('./gestos'), { gait } = require('./cuatro_patas'), F = require('./flauta'), serpiente = require('./serpiente');
module.exports = (m, { NECK }) => {
    const SIDES = ['right', 'left'], LEGS = ['back_right', 'back_left'], NN = serpiente.names('neck', 5), STILL = () => ({ y: 0, z: 0 });
    const legs = new Legs(m), { R, sample, ease, out, shake, clean } = F.moves(m);
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones: clean(bones) }; };
    // ── Las alas, de una postura a otra: arm, el hombro; tip, la muñeca; open, las tres púas (0 juntas, 1 en abanico). La muñeca llega después
    const FOLD = { arm: [0, -64, 80], tip: [0, -18, 0], open: 0 }, UP = { arm: [-6, -8, 46], tip: [0, 10, 14], open: 1 }, DOWN = { arm: [10, 6, -34], tip: [0, 0, -26], open: 0.8 }, WIDE = { arm: [0, 0, 8], tip: [0, 6, 4], open: 1 };
    const SHUT = [-52, -26, 0], side = (s, tracks) => s === 'right' ? tracks : Object.fromEntries(Object.entries(tracks).map(([b, tr]) => [b.replace('right', 'left'), Object.fromEntries(Object.entries(tr).map(([c, k]) => [c, mirrorTrack(k, c)]))]));
    const one = (L, s, list, lag = 0.03) => { const late = (t, d) => t === 0 || t === L ? t : R(Math.min(L - 0.01, t + d)), full = list.map(([t, w, e]) => [t, { ...FOLD, ...w }, e]);
        return side(s, { right_wing: { rotation: full.map(([t, w, e]) => [t, w.arm, e]) }, right_wing_tip: { rotation: full.map(([t, w, e]) => [late(t, lag), w.tip, e]) },
            ...Object.fromEntries(SHUT.map((a, i) => [`right_quill_${i + 1}`, { rotation: full.map(([t, w, e]) => [late(t, lag * 1.6), [0, a * (1 - w.open), 0], e]) }])) }); };
    const wings = (L, list, lag) => ({ ...one(L, 'right', list, lag), ...one(L, 'left', list, lag) });
    const mixed = (a, b, k) => Object.fromEntries(Object.keys(FOLD).map(p => [p, Array.isArray(a[p]) ? a[p].map((v, i) => v + (b[p][i] - v) * k) : a[p] + (b[p] - a[p]) * k]));
    // Las plumas de la caja, que llegan tarde
    const plumes = (L, f) => Object.fromEntries([1, 2, 3, 4, 5, 6].flatMap(i => SIDES.map(s => [`${s}_plume_${i}`, { rotation: sample(L, t => [f(t, i), 0, 0], 0.6, 0.05) }])));
    // ── Las cuerdas. Cada una se enciende al tocarla: [[segundo, cuál], …]; cuál, de 0 (la larga, junto al cuerpo) a 5. Las de la lira van de pie
    const CORDS = s => [1, 2, 3, 4, 5, 6].map(i => `${s}_string_${i}`), LYRE = [1, 2, 3, 4, 5].map(i => `lyre_${i}`);
    const strum = (L, notes, dur = 0.3, sides = SIDES) => Object.assign({}, ...SIDES.map(s => F.tune(L, CORDS(s), sides.includes(s) ? notes : [], dur)));
    const lyre = (L, notes, dur = 0.34) => F.tune(L, LYRE, notes, dur, 1), sweep = (from, gap, order = [0, 1, 2, 3, 4, 5]) => order.map((n, i) => [R(from + i * gap), n]);
    const beat = (L, notes) => F.tune(L, ['heart', 'right_hole', 'left_hole'], notes.map(t => [t, 'all']), 0.3);
    const neckTo = (...list) => serpiente.poses(NN, -1, NECK, list.map(([t, v, e]) => [t, v || NECK, e])), neckFlow = (L, f, turns) => serpiente.flow(NN, -1, NECK, L, t => NECK.map(([r], i) => f(t, r, i)), { turns });
    const stand = (L, body, where = STILL, step = 0.03) => Object.assign({}, ...LEGS.map(p => legs.solve(p, L, step, body, where)));
    // Las patas en el aire (pose) y en el suelo, según weight(t)
    const air = (L, body, weight, pose) => Object.assign({}, ...LEGS.map((p, n) => { const planted = legs.solve(p, L, 0.02, body, STILL, false);
        return Object.fromEntries(Object.entries(planted).map(([b, tr]) => [b, { rotation: thin(tr.rotation.map(([t, v]) => { const k = weight(t), to = read(pose[b.slice(p.length + 1)], t); return [t, v.map((x, i) => R(x + (to[i] + (i ? 0 : n * 4) - x) * k)), 'smooth']; })) }])); }));
    const CLAWS = { leg: keys([0, 52, 0, 0]), shin: keys([0, -40, 0, 0]), foot: keys([0, 46, 0, 0]), hoof: keys([0, 22, 0, 0]) };

    // ── En reposo: se atusa. Abre un poco el ala derecha, vuelve la cabeza y le pasa el pico por las cuerdas; luego la lira le contesta sola ─
    {
        const L = 6, back = [[64, 10], [98, 40], [60, 84], [16, 112], [-34, 124]], far = [[62, 12], [94, 44], [52, 92], [2, 122], [-30, 138]], body = { body: { position: wave(L, [0, 0.35, 0], { turns: 3 }), rotation: keys([0, 0, 0, 0], [1.2, 0, 0, 0], [1.8, 0, -5, 0, 'easeInOutSine'], [3.2, 0, -5, 0], [3.9, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } };
        const half = { arm: [0, -52, 62], tip: [0, 4, 0], open: 0.35 }, breathe = { ...FOLD, arm: [0, -62, 77] };
        add('idle', L, true, {
            ...body, ...stand(L, body, STILL, 0.1),
            ...one(L, 'right', [[0, FOLD], [1, breathe, 'easeInOutSine'], [1.3, FOLD, 'easeInOutSine'], [1.9, half, 'easeInOutSine'], [3.1, half], [3.8, FOLD, 'easeInOutSine'], [5, breathe, 'easeInOutSine'], [L, FOLD, 'easeInOutSine']]),
            ...one(L, 'left', [[0, FOLD], [1, breathe, 'easeInOutSine'], [2, FOLD, 'easeInOutSine'], [3, breathe, 'easeInOutSine'], [4, FOLD, 'easeInOutSine'], [5, breathe, 'easeInOutSine'], [L, FOLD, 'easeInOutSine']]),
            ...neckTo([0], [0.5, [[58, -6], [102, -10], [88, -16], [46, -22], [2, -28]], 'easeOutQuad'], [1.1, [[58, -6], [102, -10], [88, -16], [46, -22], [2, -28]]], [1.9, back, 'easeInOutSine'], [2.15, back], [2.85, far, 'easeInOutSine'], [3.1, far], [3.8, null, 'easeInOutSine'], [4.5, [[58, 4], [102, 6], [88, 8], [46, 12], [6, 16]], 'easeOutQuad'], [5.2, [[58, 4], [102, 6], [88, 8], [46, 12], [6, 16]]], [L, null, 'easeInOutSine']),
            jaw: { rotation: keys([0, 0, 0, 0], [1.9, 0, 0, 0], [2.15, 10, 0, 0, 'easeOutQuad'], [2.85, 10, 0, 0], [3.1, 0, 0, 0, 'easeInOutSine'], [4.56, 0, 0, 0], [4.66, 16, 0, 0, 'easeOutQuad'], [4.84, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...strum(L, sweep(2.2, 0.12), 0.7, ['right']), ...lyre(L, [[4.6, 0], [4.72, 2], [4.84, 4], [4.96, 1], [5.08, 3]], 0.5), ...beat(L, [2.3, 4.66]),
            tail: { rotation: wave(L, [3, 0, 0], { turns: 3, phase: 0.2 }) }, right_horn: { rotation: wave(L, [0, 0, 1.6], { turns: 3, phase: 0.3 }) }, left_horn: { rotation: wave(L, [0, 0, -1.6], { turns: 3, phase: 0.3 }) },
            rump: { rotation: wave(L, [3, 0, 0], { turns: 3, phase: 0.4 }) }, ...plumes(L, (t, i) => 2.4 * Math.sin(2 * Math.PI * (t / 3 - i * 0.12))),
        });
    }
    // ── Al paso: la cabeza se queda quieta en el aire mientras el cuerpo pasa por debajo, y luego se adelanta de un golpe ─
    {
        const L = 0.96, part = 0.64, stride = 8, body = { body: { position: wave(L, [0, 0.5, 0], { turns: 2, base: [0, -0.7, 0] }), rotation: wave(L, [1.2, 0, 2.2], { turns: 1 }) } };
        const nod = t => { const u = (t / (L / 2)) % 1; return u < 0.7 ? 1 - 2 * u / 0.7 : -1 + 2 * ease((u - 0.7) / 0.3); };
        add('walk', L, true, {
            ...body, ...Object.assign({}, ...LEGS.map((p, i) => legs.solve(p, L, L / 32, body, gait(L, part, stride, 3.6, i * 0.5, { cannon: 16, roll: 8, flick: 30, nail: 10 })))),
            ...wings(L, [[0, FOLD], [L / 4, { ...FOLD, arm: [0, -62, 76] }, 'easeInOutSine'], [L / 2, FOLD, 'easeInOutSine'], [L * 3 / 4, { ...FOLD, arm: [0, -62, 76] }, 'easeInOutSine'], [L, FOLD, 'easeInOutSine']]),
            ...neckFlow(L, (t, r, i) => [r - [9, 14, 4, -12, 0][i] * nod(t), 0], 2), ...lyre(L, [[0.04, 1], [0.52, 3]], 0.3), ...strum(L, [[0.04, 0], [0.52, 2]], 0.3), ...beat(L, []),
            tail: { rotation: wave(L, [4, 0, 3], { turns: 2, phase: 0.2 }) }, rump: { rotation: wave(L, [5, 0, 0], { turns: 2, phase: 0.35 }) }, ...plumes(L, (t, i) => 3 * Math.sin(2 * Math.PI * (2 * t / L - i * 0.1))),
        });
    }
    // ── A la carrera: agachada, el cuello por delante y las alas medio abiertas hacia atrás, batiendo ─
    {
        const L = 0.52, body = { body: { position: wave(L, [0, 1.1, 0], { turns: 2, base: [0, -1.4, 0] }), rotation: wave(L, [2.4, 0, 2.6], { turns: 1, base: [-10, 0, 0] }) } }, low = [[30, 0], [58, 0], [44, 0], [20, 0], [2, 0]];
        const a = { arm: [0, -50, 44], tip: [0, -6, 6], open: 0.45 }, b = { arm: [0, -44, 22], tip: [0, -6, -8], open: 0.6 };
        add('run', L, true, {
            ...body, ...Object.assign({}, ...LEGS.map((p, i) => legs.solve(p, L, L / 32, body, gait(L, 0.36, 12, 5.4, i * 0.5, { cannon: 30, roll: 12, flick: 44, nail: 10 })))),
            ...wings(L, [[0, a], [L / 2, b, 'easeInOutSine'], [L, a, 'easeInOutSine']]), ...serpiente.flow(NN, -1, NECK, L, t => low.map(([r], i) => [r + [6, 8, 3, -6, 0][i] * Math.sin(2 * Math.PI * 2 * t / L), 0]), { turns: 2 }),
            ...strum(L, [[0.04, 0], [0.12, 1], [0.2, 2], [0.28, 3], [0.36, 4], [0.44, 5]], 0.16), ...lyre(L, [[0.06, 1], [0.32, 3]], 0.2), ...beat(L, []),
            tail: { rotation: wave(L, [6, 0, 0], { turns: 2, base: [16, 0, 0] }) }, rump: { rotation: wave(L, [8, 0, 0], { turns: 2, phase: 0.3, base: [-10, 0, 0] }) }, ...plumes(L, (t, i) => 6 * Math.sin(2 * Math.PI * (t / L - i * 0.1))),
        });
    }
    // ── El salto: no avisa de otra manera. Da un aletazo, le suenan todas las cuerdas de la larga a la corta y se queda arriba, abierta, con las garras por delante. Aguanta así hasta que cae ─
    const HIGH = { body: [16, 0, 0], neck: [[40, 0], [70, 0], [40, 0], [-4, 0], [-34, 0]] };
    {
        const L = 0.7, body = { body: { position: keys([0, 0, -1.4, 0], [0.16, 0, 1, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, -10, 0, 0], [0.12, -18, 0, 0, 'easeOutQuad'], [0.4, ...HIGH.body, 'easeInOutSine'], [L, ...HIGH.body]) } };
        const tuck = { leg: keys([0, 0, 0, 0], [0.12, -38, 0, 0, 'easeOutQuad'], [0.42, ...CLAWS.leg[0][1], 'easeInOutSine']), shin: keys([0, 0, 0, 0], [0.12, 30, 0, 0, 'easeOutQuad'], [0.42, ...CLAWS.shin[0][1], 'easeInOutSine']), foot: keys([0, 0, 0, 0], [0.12, -46, 0, 0, 'easeOutQuad'], [0.42, ...CLAWS.foot[0][1], 'easeInOutSine']), hoof: keys([0, 0, 0, 0], [0.12, -30, 0, 0, 'easeOutQuad'], [0.42, ...CLAWS.hoof[0][1], 'easeInOutSine']) };
        add('leap', L, 'hold', {
            ...body, ...air(L, body, () => 1, tuck), ...wings(L, [[0, { arm: [0, -30, 44], tip: [0, 0, 10], open: 0.6 }], [0.07, { arm: [-4, -6, 58], tip: [0, 8, 16], open: 1 }, 'easeOutQuad'], [0.2, DOWN, 'easeInOutSine'], [0.42, UP, 'easeInOutSine'], [L, { ...UP, arm: [-6, -10, 52] }, 'easeInOutSine']]),
            ...neckTo([0, [[30, 0], [58, 0], [44, 0], [20, 0], [2, 0]]], [0.14, [[40, 0], [56, 0], [50, 0], [36, 0], [20, 0]], 'easeOutQuad'], [0.42, HIGH.neck, 'easeInOutSine'], [L, HIGH.neck]), jaw: { rotation: keys([0, 0, 0, 0], [0.4, 0, 0, 0], [0.5, 18, 0, 0, 'easeOutQuad'], [L, 18, 0, 0]) },
            ...strum(L, sweep(0.08, 0.055), 0.5), ...lyre(L, sweep(0.2, 0.05, [0, 1, 2, 3, 4]), 0.5), ...beat(L, [0.1, 0.42]), tail: { rotation: keys([0, 16, 0, 0], [0.16, -14, 0, 0, 'easeOutQuad'], [0.46, 22, 0, 0, 'easeInOutSine'], [L, 20, 0, 0]) },
            rump: { rotation: keys([0, -10, 0, 0], [0.2, 20, 0, 0, 'easeInOutSine'], [0.5, -14, 0, 0, 'easeInOutSine'], [L, -12, 0, 0]) }, ...plumes(L, (t, i) => 16 * Math.exp(-t * 3) * Math.sin(t * 16 - i * 0.5)),
        });
    }
    // ── Caer encima: clava las dos garras, da un aletazo que lo levanta del suelo, con todas las cuerdas a la vez, y se posa ─
    {
        const L = 0.95, HIT = 0.08, LAND = 0.56, body = { body: { position: keys([0, 0, 7, 0], [HIT, 0, 3.4, -3, 'easeInQuad'], [0.14, 0, 3, -3], [0.3, 0, 8.5, -1, 'easeOutQuad'], [LAND, 0, -1.8, 0, 'easeInQuad'], [0.68, 0, 0.3, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, ...HIGH.body], [HIT, 26, 0, 0, 'easeInQuad'], [0.3, 8, 0, 0, 'easeInOutSine'], [LAND, -6, 0, 0, 'easeInOutSine'], [0.7, 2, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) } };
        const grab = { leg: keys([0, ...CLAWS.leg[0][1]], [HIT, 70, 0, 0, 'easeInQuad'], [0.3, 34, 0, 0, 'easeInOutSine'], [LAND, 0, 0, 0]), shin: keys([0, ...CLAWS.shin[0][1]], [HIT, -58, 0, 0, 'easeInQuad'], [0.3, -20, 0, 0, 'easeInOutSine'], [LAND, 0, 0, 0]), foot: keys([0, ...CLAWS.foot[0][1]], [HIT, 54, 0, 0, 'easeInQuad'], [0.3, 10, 0, 0, 'easeInOutSine'], [LAND, 0, 0, 0]), hoof: keys([0, 22, 0, 0], [HIT, -30, 0, 0, 'easeInQuad'], [0.3, -44, 0, 0, 'easeInOutSine'], [LAND, 0, 0, 0]) };
        add('attack', L, false, {
            ...body, ...air(L, body, t => 1 - ease(ramp(t, LAND - 0.1, LAND)), grab), ...wings(L, [[0, UP], [HIT, { ...UP, arm: [-10, -12, 62] }, 'easeOutQuad'], [0.26, DOWN, 'easeInCubic'], [0.42, { arm: [0, -6, 26], tip: [0, 4, 12], open: 1 }, 'easeOutQuad'], [LAND, { arm: [0, -14, 4], tip: [0, 0, -4], open: 0.8 }, 'easeInOutSine'], [0.66, { arm: [0, -36, 46], tip: [0, -4, 6], open: 0.4 }, 'easeInOutSine'], [0.84, FOLD, 'easeInOutSine'], [L, FOLD]]),
            ...neckTo([0, HIGH.neck], [HIT, [[50, 0], [84, 0], [60, 0], [0, 0], [-46, 0]], 'easeInQuad'], [0.3, [[56, 0], [96, 0], [70, 0], [20, 0], [-28, 0]], 'easeInOutSine'], [LAND, [[50, 0], [84, 0], [76, 0], [40, 0], [-6, 0]], 'easeInOutSine'], [L, null, 'easeInOutSine']), jaw: { rotation: keys([0, 18, 0, 0], [HIT, 24, 0, 0, 'easeOutQuad'], [0.4, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...strum(L, [[0.05, 'all'], [0.24, 'all'], ...sweep(0.6, 0.04, [5, 4, 3, 2, 1, 0])], 0.18), ...lyre(L, [[0.24, 'all']], 0.5), ...beat(L, [0.08, 0.5]), tail: { rotation: keys([0, 22, 0, 0], [0.24, -18, 0, 0, 'easeInOutSine'], [LAND, 14, 0, 0, 'easeInOutSine'], [0.76, -4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            rump: { rotation: keys([0, -12, 0, 0], [0.26, 18, 0, 0, 'easeInOutSine'], [LAND, -10, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, ...plumes(L, (t, i) => 18 * Math.exp(-Math.abs(t - 0.24) * 5) * Math.sin(t * 18 - i * 0.5) * (1 - ramp(t, 0.8, L))),
        });
    }
    // ── El mordisco corto: un picotazo, y le suena una cuerda ────────────────────
    {
        const L = 0.5, body = { body: { rotation: keys([0, 0, 0, 0], [0.08, 5, 0, 0, 'easeOutQuad'], [0.16, -9, 0, 0, 'easeInQuad'], [0.24, -7, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) } };
        add('nip', L, false, { ...body, ...stand(L, body, STILL, 0.02), ...wings(L, [[0, FOLD], [0.16, { ...FOLD, arm: [0, -58, 66] }, 'easeInQuad'], [L, FOLD, 'easeInOutSine']]), ...neckTo([0], [0.08, [[74, 0], [124, 0], [104, 0], [44, 0], [6, 0]], 'easeOutQuad'], [0.16, [[26, 0], [34, 0], [20, 0], [2, 0], [-16, 0]], 'easeInQuad'], [0.23, [[30, 0], [40, 0], [26, 0], [8, 0], [-12, 0]]], [L, null, 'easeInOutSine']),
            jaw: { rotation: keys([0, 0, 0, 0], [0.1, 18, 0, 0, 'easeOutQuad'], [0.17, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) }, ...strum(L, [[0.17, 3]], 0.24), ...lyre(L, [[0.17, 2]], 0.24), ...beat(L, [0.17]), tail: { rotation: keys([0, 0, 0, 0], [0.18, -12, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) } });
    }
    // ── Aparecer: cae de punta con las dos alas juntas en alto, como un volante; se abre de golpe con un arpegio y se recoge ─
    const WRAP = { arm: [0, -16, 101], tip: [0, -6, 16], open: 0.1 };
    {
        const L = 1.3, LAND = 0.4, sink = shake(L, [[LAND, 1]]), body = { body: { position: sample(L, t => [0, -2.4 * ramp(t, LAND, LAND + 0.02) * Math.max(0, sink(t, 14, 7)) - 1.6 * (1 - ramp(t, 0.5, 0.62)), 0], 0.04), rotation: keys([0, -14, 0, 0], [0.54, -14, 0, 0], [0.7, 14, 0, 0, 'easeOutQuad'], [1, 2, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } }, hid = [[64, 0], [110, 0], [70, 0], [-6, 0], [-60, 0]];
        add('born', L, false, {
            root: { scale: keys([0, 0.06, 0.06, 0.06], [0.2, 0.7, 1.2, 0.7, 'easeOutQuad'], [LAND, 1, 1, 1, 'easeInQuad'], [L, 1, 1, 1]), position: keys([0, 0, 8, 0], [0.18, 0, 14, 0, 'easeOutQuad'], [LAND, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) }, ...body, ...stand(L, body, STILL, 0.02),
            ...wings(L, [[0, WRAP], [0.54, WRAP], [0.68, { ...UP, arm: [0, 0, 34] }, 'easeOutBack'], [0.9, { ...WIDE, arm: [0, -4, 24] }, 'easeInOutSine'], [1.18, FOLD, 'easeInOutSine'], [L, FOLD]]), ...neckTo([0, hid], [0.54, hid], [0.72, [[58, 0], [90, 0], [86, 0], [64, 0], [34, 0]], 'easeOutQuad'], [0.96, [[58, 0], [92, 0], [86, 0], [60, 0], [26, 0]], 'easeInOutSine'], [L, null, 'easeInOutSine']),
            jaw: { rotation: keys([0, 0, 0, 0], [0.62, 0, 0, 0], [0.72, 24, 0, 0, 'easeOutQuad'], [1, 4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) }, ...strum(L, sweep(0.58, 0.05), 0.4), ...lyre(L, sweep(0.7, 0.05, [2, 1, 3, 0, 4]), 0.36), ...beat(L, [0.62]), tail: { rotation: keys([0, -40, 0, 0], [0.54, -40, 0, 0], [0.74, 14, 0, 0, 'easeOutBack'], [L, 0, 0, 0, 'easeInOutSine']) }, ...plumes(L, (t, i) => 12 * ramp(t, 0.56, 0.62) * Math.exp(-Math.max(0, t - 0.6) * 5) * Math.sin(t * 20 - i * 0.5) * (1 - ramp(t, 1.1, L))),
        });
    }
    // ── Irse: el último acorde, junta las alas en alto y se estira hacia arriba, fina como una cuerda ─
    {
        const L = 0.9, body = { body: { position: keys([0, 0, 0, 0], [0.14, 0, 0.3, 0, 'easeOutQuad'], [0.44, 0, -1.6, 0, 'easeInOutSine'], [L, 0, -1.6, 0]), rotation: keys([0, 0, 0, 0], [0.14, 8, 0, 0, 'easeOutQuad'], [0.46, -12, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } };
        add('gone', L, false, {
            root: { scale: keys([0, 1, 1, 1], [0.48, 1, 1, 1], [0.58, 1.1, 0.9, 1.1, 'easeInOutSine'], [0.76, 0.12, 1.7, 0.12, 'easeInQuad'], [L, 0.004, 0.004, 0.004, 'easeInQuad']), position: keys([0, 0, 0, 0], [0.62, 0, 0, 0], [0.76, 0, 4, 0, 'easeInQuad'], [L, 0, 26, 0, 'easeOutQuad']) }, ...body, ...stand(L, body, STILL, 0.02),
            ...wings(L, [[0, FOLD], [0.15, { ...UP, arm: [0, -4, 30] }, 'easeOutBack'], [0.24, { ...UP, arm: [0, -4, 24] }], [0.46, WRAP, 'easeInOutSine'], [L, WRAP]]), ...neckTo([0], [0.15, [[60, 0], [88, 0], [88, 0], [70, 0], [44, 0]], 'easeOutQuad'], [0.46, [[64, 0], [110, 0], [70, 0], [-6, 0], [-60, 0]], 'easeInOutSine'], [L, [[74, 0], [100, 0], [80, 0], [30, 0], [-20, 0]], 'easeInOutSine']),
            jaw: { rotation: keys([0, 0, 0, 0], [0.14, 22, 0, 0, 'easeOutQuad'], [0.36, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) }, ...strum(L, [[0.14, 'all']], 0.5), ...lyre(L, [[0.16, 'all']], 0.5), ...beat(L, [0.14]), tail: { rotation: keys([0, 0, 0, 0], [0.16, 12, 0, 0, 'easeOutQuad'], [0.48, -40, 0, 0, 'easeInOutSine'], [L, -36, 0, 0]) },
        });
    }
};
