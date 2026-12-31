// Cómo se mueve el Grifo. Del Pegaso solo coge el paso; la mirada, el golpe, la sentencia, la ráfaga y la entrada son suyos.
'use strict';
module.exports = (m, { both, keys, fan, ramp, wave }) => {
    // Plegadas como en un escudo: la muñeca por encima del lomo y las plumas cayendo sobre el costado.
    const WING = [30, -22, 74], MID = [0, 6, -132], TIP = [0, -34, -10], SHUT = 0.12, SIDES = ['right', 'left'], ZERO = [0, 0, 0];
    const { legs, add, airborne } = require('./cuatro_patas')(m, {
        mane: ['ruff', 'right_ruff', 'left_ruff'],
        wings: { arm: WING, mid: MID, tip: TIP, shut: SHUT },
        idle: { look: 0, tail: 11 },
        walk: { length: 1, stride: 10, lift: [5.2, 2.4], bob: 0.35, roll: 1.8, sway: 1.5, tail: 9, low: 1 },
        run: { length: 0.6, stride: 17, lift: [6, 5], pitch: 7, bend: 1.4, bob: 2.2, tail: 10, off: { back_right: 0, back_left: 0.94, front_right: 0.5, front_left: 0.42 } },
        toe: 6, flick: 16,
    });
    // La cresta y la gorguera, de 0 (tumbadas) a 1 (abiertas del todo): con ellas avisa.
    const plume = (crest, ruff = crest) => ({
        crest_1: { rotation: keys(...crest.map(([t, k, e]) => [t, -58 * k, 0, 0, e])) },
        ...both({ right_crest: { rotation: keys(...crest.map(([t, k, e]) => [t, -44 * k, 22 * k, 0, e])) }, right_ruff: { rotation: keys(...ruff.map(([t, k, e]) => [t, 4 * k, 0, 34 * k, e])) } }),
        ruff: { rotation: keys(...ruff.map(([t, k, e]) => [t, 30 * k, 0, 0, e])) },
    });
    const wings = (arm, mid, tip, open) => both({ right_wing: { rotation: keys(...arm) }, right_wing_mid: { rotation: keys(...mid) }, right_wing_tip: { rotation: keys(...tip) }, ...fan(open) });
    // La cabeza de un ave no gira: salta de un sitio a otro y se queda. [segundo, x, y, z]
    const snap = (list, k = [1, 1, 1], late = 0) => {
        const out = [[0, ZERO]];
        let was = ZERO;
        for (const [t, ...v] of list) { const to = v.map((n, i) => n * k[i]); out.push([t + late, was], [t + late + 0.09, to, 'easeOutQuad']); was = to; }
        return out;
    };
    const set = (name, bones) => Object.assign(m.animations[name].bones, bones);

    // ── En reposo: clavado. Mira a un lado, ladea la cabeza, mira al otro ────
    {
        const look = [[0.7, 0, 30, 0], [1.45, -6, 34, 20], [2.05, 0, -26, 0], [2.85, -10, -34, -6], [3.5, 0, 0, 0]];
        set('idle', {
            head: { rotation: [...snap(look, [1, 0.62, 1]), [4, ZERO]] },
            neck_top: { rotation: [...snap(look, [0.4, 0.3, 0.2], 0.03), [4, ZERO]] },
            neck: { rotation: wave(4, [1.2, 0, 0], { turns: 2 }) },
            jaw: { rotation: keys([0, 0, 0, 0], [2.95, 0, 0, 0], [3.02, -12, 0, 0, 'easeOutQuad'], [3.2, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
            right_ear: { rotation: keys([0, 0, 0, 0], [1.42, 0, 0, 0], [1.52, -14, 0, 6, 'easeOutQuad'], [2.1, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
            left_ear: { rotation: keys([0, 0, 0, 0], [2.82, 0, 0, 0], [2.92, -14, 0, -6, 'easeOutQuad'], [3.5, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
            ...plume([[0, 0], [1.44, 0], [1.56, 0.4, 'easeOutQuad'], [2.1, 0, 'easeInOutSine'], [2.84, 0], [2.96, 0.55, 'easeOutQuad'], [3.55, 0, 'easeInOutSine'], [4, 0]],
                [[0, 0.06], [1, 0.16, 'easeInOutSine'], [2, 0.06, 'easeInOutSine'], [2.96, 0.3, 'easeOutQuad'], [4, 0.06, 'easeInOutSine']]),
        });
    }

    // ── Al paso: la cabeza se queda en su sitio mientras el cuerpo avanza, y luego lo alcanza de golpe ─
    const thrust = (back, front) => [[0, [front, 0, 0]], [0.36, [back, 0, 0]], [0.5, [front, 0, 0], 'easeInOutSine'], [0.86, [back, 0, 0]], [1, [front, 0, 0], 'easeInOutSine']];
    set('walk', { neck: { rotation: thrust(7, -9) }, neck_top: { rotation: thrust(2, -3) }, head: { rotation: thrust(-9, 12) }, ...plume([[0, 0], [1, 0]], [[0, 0.05], [0.25, 0.14, 'easeInOutSine'], [0.5, 0.05, 'easeInOutSine'], [0.75, 0.14, 'easeInOutSine'], [1, 0.05, 'easeInOutSine']]) });
    set('run', { ...both({ right_ear: { rotation: keys([0, 26, 0, 0], [0.6, 26, 0, 0]) } }), ...plume([[0, -0.12], [0.6, -0.12]], [[0, 0], [0.6, 0]]) });

    // ── Atacar: se agacha, salta, agarra con las dos y tapa con las alas mientras pica ─
    {
        const L = 1, HIT = 0.42, body = {
            body: {
                position: keys([0, 0, 0, 0], [0.12, 0, -2.8, 2.4, 'easeOutQuad'], [0.18, 0, -3, 2.6], [0.31, 0, 9.5, -3, 'easeOutQuad'], [HIT, 0, -2, -9, 'easeInQuad'], [0.49, 0, -3.2, -9.2, 'easeOutQuad'], [0.66, 0, -2.4, -8.6, 'easeInOutSine'], [0.88, 0, 0.4, -1, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.12, -8, 0, 0, 'easeOutQuad'], [0.18, -8.5, 0, 0], [0.31, 30, 0, 0, 'easeOutQuad'], [HIT, -9, 0, 0, 'easeInQuad'], [0.49, -13, 0, 0, 'easeOutQuad'], [0.66, -10, 0, 0, 'easeInOutSine'], [0.88, 1.5, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            },
            hips: { rotation: keys([0, 0, 0, 0], [0.31, -14, 0, 0, 'easeInOutSine'], [HIT, 6, 0, 0, 'easeInQuad'], [0.88, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            chest: { rotation: keys([0, 0, 0, 0], [0.31, 8, 0, 0, 'easeInOutSine'], [HIT, -4, 0, 0, 'easeInQuad'], [0.88, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        };
        const feet = {}, home = (a, b, reach, from) => t => { const k = ramp(t, a, b); return { y: 2 * Math.sin(Math.PI * k), z: -reach * ramp(t, from, HIT) * (1 - k), toe: 0 }; };
        for (const [i, s] of SIDES.entries()) {
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, home(0.64 + i * 0.07, 0.86 + i * 0.07, 10, 0.2), {
                weight: t => ramp(t, 0.18, 0.25) * (1 - ramp(t, 0.36, HIT)),
                bones: { leg: keys([0, 40, 0, 0], [0.31, 84 - i * 8, 0, 0, 'easeOutQuad'], [HIT, 60, 0, 0]), shin: keys([0, -80, 0, 0], [0.31, -52, 0, 0, 'easeOutQuad'], [HIT, -14, 0, 0]), hoof: keys([0, -20, 0, 0], [0.31, 34, 0, 0, 'easeOutQuad'], [HIT, 16, 0, 0]) },
            }));
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, home(0.68 + i * 0.07, 0.88 + i * 0.07, 7, 0.3), {
                weight: t => ramp(t, 0.21, 0.27) * (1 - ramp(t, 0.36, HIT)),
                bones: { leg: keys([0, -40, 0, 0], [0.36, -10, 0, 0]), shin: keys([0, 26, 0, 0]), foot: keys([0, -26, 0, 0]), hoof: keys([0, -28, 0, 0]) },
            }));
        }
        add('attack', L, false, {
            ...body, ...feet,
            neck: { rotation: keys([0, 0, 0, 0], [0.14, -16, 0, 0, 'easeOutQuad'], [0.31, 12, 0, 0, 'easeInOutSine'], [HIT, -8, 0, 0, 'easeInQuad'], [0.52, -14, 0, 0, 'easeOutQuad'], [0.59, -46, 0, 0, 'easeInQuad'], [0.63, -44, 0, 0], [0.71, -10, 0, 0, 'easeOutBack'], [0.9, 3, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            head: { rotation: keys([0, 0, 0, 0], [0.14, 18, 0, 0, 'easeOutQuad'], [0.31, -34, 0, 0, 'easeInOutSine'], [HIT, 4, 0, 0, 'easeInQuad'], [0.59, -22, 0, 0, 'easeInQuad'], [0.63, -20, 8, 0], [0.71, 8, -10, 6, 'easeOutBack'], [0.9, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            jaw: { rotation: keys([0, 0, 0, 0], [0.24, 0, 0, 0], [0.32, -26, 0, 0, 'easeOutQuad'], [0.56, -24, 0, 0], [0.6, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
            ...wings([[0, ...WING], [0.14, 20, -20, 84, 'easeOutQuad'], [0.31, 6, -10, 62, 'easeOutCubic'], [HIT + 0.02, 18, 34, 20, 'easeInQuad'], [0.54, 18, 38, 26, 'easeOutQuad'], [0.7, 18, 36, 27], [L, ...WING, 'easeInOutSine']],
                [[0, ...MID], [0.14, 0, 0, -116, 'easeOutQuad'], [0.3, 0, 4, 10, 'easeOutCubic'], [HIT + 0.04, 0, 14, -30, 'easeInQuad'], [0.7, 0, 16, -34], [L, ...MID, 'easeInOutSine']],
                [[0, ...TIP], [0.16, ...TIP], [0.32, 0, 4, 12, 'easeOutCubic'], [HIT + 0.07, 0, 10, -26, 'easeInQuad'], [0.72, 0, 8, -26], [L, ...TIP, 'easeInOutSine']],
                [[0, SHUT], [0.16, SHUT], [0.3, 1, 'easeOutCubic'], [0.72, 0.9], [L, SHUT, 'easeInOutSine']]),
            ...plume([[0, 0], [0.14, 0.7, 'easeOutQuad'], [0.31, 1, 'easeOutQuad'], [0.7, 0.8], [L, 0, 'easeInOutSine']]),
            ...both({ right_ear: { rotation: keys([0, 0, 0, 0], [0.31, 24, 0, 0, 'easeOutQuad'], [0.6, 20, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) } }),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.14, 10, 0, 0, 'easeOutQuad'], [0.31, -22, 0, 0, 'easeInOutSine'], [0.48, -46, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_3: { rotation: keys([0, 0, 0, 0], [0.34, 24, 0, 0, 'easeInOutSine'], [0.54, -20, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_5: { rotation: keys([0, 0, 0, 0], [0.38, 30, 0, 0, 'easeInOutSine'], [0.6, -26, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── La sentencia: se yergue con una garra en alto y la baja como un mazo ─
    {
        const L = 1.4, HIT = 0.62, body = {
            body: { position: keys([0, 0, 0, 0], [0.36, 0, 5, 4, 'easeInOutSine'], [0.5, 0, 5.6, 4.4], [HIT, 0, -2.2, -2.4, 'easeInQuad'], [0.7, 0, -1.4, -2, 'easeOutQuad'], [1, 0, -1.2, -1.8], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.36, 32, 0, 0, 'easeInOutSine'], [0.5, 35, 0, 0], [HIT, -7, 0, 0, 'easeInQuad'], [0.7, -4, 0, 0, 'easeOutQuad'], [1, -3.5, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [0.36, 4, 8, 0, 'easeInOutSine'], [0.5, 4, 10, 0], [HIT, -4, -8, 0, 'easeInQuad'], [1, -2, -5, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const feet = {}, down = { y: 0, z: 0 };
        for (const s of SIDES) Object.assign(feet, legs.solve('back_' + s, L, 0.02, body, () => down));
        Object.assign(feet, airborne('front_right', L, 0.02, body, t => ({ y: 0, z: -5 * ramp(t, 0.3, HIT) * (1 - ramp(t, 1.04, 1.3)), toe: 0 }), {
            weight: t => ramp(t, 0.06, 0.18) * (1 - ramp(t, 0.55, HIT)),
            bones: { leg: keys([0, 50, 0, 0], [0.36, 104, 0, 10, 'easeInOutSine'], [0.5, 112, 0, 12], [HIT, 60, 0, 0, 'easeInQuad']), shin: keys([0, -90, 0, 0], [0.36, -58, 0, 0, 'easeInOutSine'], [0.5, -52, 0, 0], [HIT, -8, 0, 0]), hoof: keys([0, -10, 0, 0], [0.36, 44, 0, 0, 'easeInOutSine'], [HIT, 10, 0, 0]) },
        }));
        Object.assign(feet, airborne('front_left', L, 0.02, body, () => down, {
            weight: t => ramp(t, 0.08, 0.22) * (1 - ramp(t, 0.54, HIT)), bones: { leg: keys([0, 12, 0, 0]), shin: keys([0, -66, 0, 0]), hoof: keys([0, -26, 0, 0]) },
        }));
        add('cast', L, false, {
            ...body, ...feet,
            neck: { rotation: keys([0, 0, 0, 0], [0.38, 2, 0, 0, 'easeInOutSine'], [0.5, 3, 0, 0], [HIT + 0.02, -14, 0, 0, 'easeInQuad'], [1, -10, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            head: { rotation: keys([0, 0, 0, 0], [0.38, -44, 0, 0, 'easeInOutSine'], [0.5, -47, 0, 0], [HIT + 0.02, 16, 0, 0, 'easeInQuad'], [1, 14, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            jaw: { rotation: keys([0, 0, 0, 0], [HIT - 0.04, 0, 0, 0], [HIT + 0.05, -30, 0, 0, 'easeOutQuad'], [0.98, -22, 0, 0], [1.16, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...wings([[0, ...WING], [0.38, 20, -16, 82, 'easeInOutSine'], [0.5, 18, -14, 86], [HIT + 0.02, 0, -2, 24, 'easeInQuad'], [0.74, 0, -4, 32, 'easeOutQuad'], [1, 0, -4, 28], [L, ...WING, 'easeInOutSine']],
                [[0, ...MID], [0.38, 0, 0, -92, 'easeInOutSine'], [0.5, 0, 0, -86], [HIT + 0.05, 0, 0, 14, 'easeInQuad'], [1, 0, 0, 10], [L, ...MID, 'easeInOutSine']],
                [[0, ...TIP], [0.5, 0, -20, -16, 'easeInOutSine'], [HIT + 0.08, 0, 8, 12, 'easeInQuad'], [1, 0, 6, 8], [L, ...TIP, 'easeInOutSine']],
                [[0, SHUT], [0.5, 0.3, 'easeInOutSine'], [HIT + 0.05, 1, 'easeOutBack'], [1, 0.95], [L, SHUT, 'easeInOutSine']]),
            ...plume([[0, 0], [0.12, 0], [0.46, 0.8, 'easeInOutSine'], [HIT, 0.8], [HIT + 0.07, 1.2, 'easeOutBack'], [1, 1.05], [L, 0, 'easeInOutSine']]),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.4, -34, 0, 0, 'easeInOutSine'], [0.5, -36, 0, 0], [HIT + 0.08, -52, 0, 0, 'easeOutBack'], [1, -40, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_3: { rotation: keys([0, 0, 0, 0], [0.48, 14, 0, 0, 'easeInOutSine'], [HIT + 0.14, -16, 0, 0, 'easeOutBack'], [1, -8, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── La ráfaga: vuela por delante, tumbado, y araña de arriba abajo con una garra y con la otra ─
    const FLY = 26, hind = both({
        back_right_leg: { rotation: keys([0, -88, 0, -8]) }, back_right_shin: { rotation: keys([0, 26, 0, 0]) }, back_right_foot: { rotation: keys([0, -34, 0, 0]) }, back_right_hoof: { rotation: keys([0, -40, 0, 0]) },
    });
    const HIGH = { leg: [104, 0, 8], shin: [-74, 0, 0], hoof: [40, 0, 0] }, LOW = { leg: [28, -16, -6], shin: [-8, 0, 0], hoof: [-30, 0, 0] };
    {
        const L = 0.5, paw = s => { const y = s === 'left' ? -1 : 1, to = p => [p[0], p[1] * y, p[2] * y]; return {
            [`front_${s}_leg`]: { rotation: keys([0, 0, 0, 0], [0.4, ...to(HIGH.leg), 'easeOutCubic'], [L, ...to(HIGH.leg)]) },
            [`front_${s}_shin`]: { rotation: keys([0, -20, 0, 0], [0.4, ...HIGH.shin, 'easeOutCubic'], [L, ...HIGH.shin]) },
            [`front_${s}_hoof`]: { rotation: keys([0, 0, 0, 0], [0.4, ...HIGH.hoof, 'easeOutCubic']) } }; };
        add('rush_wind', L, 'hold', {
            root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: keys([0, 0, 10, 22], [0.3, 0, 9, 0, 'easeOutCubic'], [L, 0, 9, 4, 'easeInOutSine']) },
            body: { rotation: keys([0, -30, 0, 0], [0.34, FLY + 8, 0, 0, 'easeOutCubic'], [L, FLY + 12, 0, 0]) },
            neck: { rotation: keys([0, -30, 0, 0], [0.4, -14, 0, 0, 'easeOutCubic']) }, head: { rotation: keys([0, 0, 0, 0], [0.4, -14, 0, 0, 'easeOutCubic']) }, jaw: { rotation: keys([0, 0, 0, 0], [0.4, -24, 0, 0, 'easeOutQuad']) },
            ...hind, ...paw('right'), ...paw('left'),
            ...wings([[0, 0, -76, 10], [0.34, -4, -10, 54, 'easeOutBack'], [L, -4, -12, 60]], [[0, 0, 30, 0], [0.4, 0, 6, 16, 'easeOutBack']], [[0, 0, -60, 0], [0.44, 0, 4, 16, 'easeOutBack']], [[0, 0], [0.4, 1, 'easeOutBack']]),
            ...plume([[0, 0], [0.4, 1, 'easeOutBack'], [L, 1]]),
            tail_1: { rotation: keys([0, -30, 0, 0], [L, -44, 0, 0, 'easeInOutSine']) },
        });
    }
    {
        // Un zarpazo cada 0,15 s; el último, con las dos garras y el pico.
        const L = 1.5, BEAT = 0.15, tracks = {}, R = v => Math.round(v * 1000) / 1000;
        for (const [i, s] of SIDES.entries()) {
            const t = { leg: [], shin: [], hoof: [] }, y = i ? -1 : 1;
            const put = (time, pose, e) => { for (const k in t) t[k].push([R(time), [pose[k][0], pose[k][1] * y, pose[k][2] * y], e]); };
            put(0, HIGH);
            for (let b = i; b < 8; b += 2) { // cada uno, algo más cruzado o más alto que el anterior
                const h = b * BEAT, cut = { ...LOW, leg: [LOW.leg[0] + [0, 10, -8, 4][b >> 1], [-16, -4, -24, -12][b >> 1], -6] };
                if (h > 0) put(h, HIGH, 'easeOutQuad');
                put(h + 0.06, cut, 'easeInQuad');
                put(h + 0.09, { ...cut, leg: [cut.leg[0] - 6, cut.leg[1], cut.leg[2]] });
                put(h + 0.2, HIGH, 'easeOutQuad');
            }
            put(1.34, { leg: [126, 0, 14], shin: [-66, 0, 0], hoof: [46, 0, 0] }, 'easeInOutSine');
            put(1.42, { leg: [34, -8, -4], shin: [-4, 0, 0], hoof: [-24, 0, 0] }, 'easeInCubic');
            put(L, { leg: [30, -8, -4], shin: [-6, 0, 0], hoof: [-26, 0, 0] });
            for (const k in t) tracks[`front_${s}_${k}`] = { rotation: t[k].filter((v, n, a) => !n || v[0] > a[n - 1][0]) };
        }
        const twist = [], beak = []; // el pecho rueda con cada garra; el pico, cada dos
        for (let b = 0; b < 8; b++) {
            twist.push([R(b * BEAT), [4, b % 2 ? 9 : -9, b % 2 ? 5 : -5], 'easeInOutSine'], [R(b * BEAT + 0.07), [-6, b % 2 ? -12 : 12, b % 2 ? -7 : 7], 'easeInQuad']);
            beak.push([R(b * BEAT), [b % 2 ? -10 : -18, 0, 0], 'easeInOutSine']);
        }
        twist.push([1.34, [12, 0, 0], 'easeInOutSine'], [1.42, [-12, 0, 0], 'easeInCubic'], [L, [-10, 0, 0]]);
        add('rush', L, 'hold', {
            root: { position: keys([0, 0, 9, 4], [0.06, 0, 8, -3, 'easeInQuad'], [0.6, 0, 9.5, -4, 'easeInOutSine'], [1.2, 0, 8.5, -4, 'easeInOutSine'], [1.34, 0, 15, 5, 'easeInOutSine'], [1.42, 0, 4, -12, 'easeInCubic'], [L, 0, 3.6, -12]) },
            body: { rotation: keys([0, FLY + 12, 0, 0], [0.06, FLY, 0, 0, 'easeInQuad'], [1.2, FLY, 0, 0], [1.34, FLY + 26, 0, 0, 'easeInOutSine'], [1.42, FLY - 40, 0, 0, 'easeInCubic'], [L, FLY - 38, 0, 0]) },
            chest: { rotation: twist },
            neck: { rotation: [...beak, [1.34, [10, 0, 0], 'easeInOutSine'], [1.42, [-34, 0, 0], 'easeInCubic'], [L, [-32, 0, 0]]] },
            head: { rotation: keys([0, -14, 0, 0], [1.2, -12, 0, 0], [1.34, -34, 0, 0, 'easeInOutSine'], [1.42, 4, 0, 0, 'easeInCubic'], [L, 4, 0, 0]) },
            jaw: { rotation: keys([0, -24, 0, 0], [1.34, -30, 0, 0], [1.42, 0, 0, 0, 'easeInCubic'], [L, 0, 0, 0]) },
            ...hind, ...tracks,
            ...both({ // bate a fondo: se sostiene en el aire con ellas
                right_wing: { rotation: wave(1.5, [6, 10, 38], { turns: 5, base: [-4, -8, 18] }) },
                right_wing_mid: { rotation: wave(1.5, [0, 4, 18], { turns: 5, phase: 0.14, base: [0, 6, -2] }) },
                right_wing_tip: { rotation: wave(1.5, [0, 4, 24], { turns: 5, phase: 0.28, base: [0, 0, 0] }) },
                ...fan([[0, 1], [1.5, 1]]),
            }),
            ...plume([[0, 1], [1.2, 0.9], [1.34, 1.2, 'easeInOutSine'], [1.42, 0.3, 'easeInCubic'], [L, 0.4]]),
            ...Object.fromEntries([1, 2, 3, 4, 5, 6].map(i => [`tail_${i}`, { rotation: wave(1.5, [6, 5 + i * 2, 0], { turns: 5, phase: i * 0.13, base: [i === 1 ? -44 : 0, 0, 0] }) }])),
        });
    }

    // ── Fundirse: sube a plomo, se queda un instante arriba y cae en picado sobre tu espalda ─
    // Como en todas, en el segundo 1 está dentro y ya no queda bestia: siguen las piezas de grifo_fusion.
    {
        const L = 2, IN = 1, body = {
            body: { position: keys([0, 0, 0, 0], [0.13, 0, -3.4, 2, 'easeOutQuad'], [0.42, 0, 23, 4, 'easeOutCubic'], [0.58, 0, 24, 4], [0.7, 0, 22, 3, 'easeInOutSine'], [IN, 0, 6, 0, 'easeInQuad'], [L, 0, 6, 0]),
                rotation: keys([0, 0, 0, 0], [0.13, -8, 0, 0, 'easeOutQuad'], [0.36, 40, 0, 0, 'easeOutCubic'], [0.56, 16, 0, 0, 'easeInOutSine'], [0.74, -50, 0, 0, 'easeInOutCubic'], [0.9, -46, 0, 0], [IN, -24, 0, 0, 'easeOutQuad'], [L, -24, 0, 0]) },
        };
        const feet = {}, up = t => ramp(t, 0.14, 0.22);
        for (const [i, s] of SIDES.entries()) {
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: up, bones: { leg: keys([0, -44, 0, 0], [0.5, -20, 0, 0], [0.8, -64, 0, 0]), shin: keys([0, 30, 0, 0]), foot: keys([0, -34, 0, 0]), hoof: keys([0, -36, 0, 0]) } }));
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: up, bones: { leg: keys([0, 30, 0, 0], [0.5, 36 - i * 12, 0, 0], [0.76, 96, 0, 0], [IN, 104, 0, 0]), shin: keys([0, -70, 0, 0], [0.5, -104, 0, 0], [0.76, -44, 0, 0], [IN, -16, 0, 0]), hoof: keys([0, -30, 0, 0], [0.6, -30, 0, 0], [0.76, 36, 0, 0]) } }));
        }
        add('fuse', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.62, 0, 0, 0], [IN, 0, 10, -34, 'easeInQuad'], [L, 0, 10, -34]), scale: keys([0, 1, 1, 1], [0.8, 1, 1, 1], [IN, 0.12, 0.12, 0.12, 'easeInCubic'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) },
            ...body, ...feet,
            neck: { rotation: keys([0, 0, 0, 0], [0.36, 12, 0, 0, 'easeOutCubic'], [0.56, -4, 0, 0, 'easeInOutSine'], [0.76, -18, 0, 0, 'easeInOutSine'], [L, -18, 0, 0]) },
            head: { rotation: keys([0, 0, 0, 0], [0.36, 6, 0, 0, 'easeOutCubic'], [0.5, -34, 0, 0, 'easeOutQuad'], [0.6, -36, 0, 0], [0.76, 10, 0, 0, 'easeInOutSine'], [L, 10, 0, 0]) },
            jaw: { rotation: keys([0, 0, 0, 0], [0.44, 0, 0, 0], [0.54, -28, 0, 0, 'easeOutQuad'], [0.84, -20, 0, 0], [IN, 0, 0, 0], [L, 0, 0, 0]) },
            ...wings([[0, ...WING], [0.12, 16, -14, 88, 'easeOutQuad'], [0.28, 0, 4, -24, 'easeInOutSine'], [0.44, 0, -6, 52, 'easeInOutSine'], [0.58, 0, -4, 30, 'easeInOutSine'], [0.74, 0, -64, 22, 'easeInOutCubic'], [IN, 0, -80, 8, 'easeOutQuad'], [L, 0, -80, 8]],
                [[0, ...MID], [0.14, 0, 0, 0, 'easeOutQuad'], [0.3, 0, 0, -16, 'easeInOutSine'], [0.46, 0, 2, 12, 'easeInOutSine'], [0.6, 0, 0, 8], [0.76, 0, 26, 0, 'easeInOutCubic'], [L, 0, 20, 0]],
                [[0, ...TIP], [0.16, 0, 0, 8, 'easeOutQuad'], [0.32, 0, 0, -22, 'easeInOutSine'], [0.48, 0, 6, 14, 'easeInOutSine'], [0.62, 0, 4, 8], [0.78, 0, -40, 0, 'easeInOutCubic'], [L, 0, -40, 0]],
                [[0, SHUT], [0.14, 0.9, 'easeOutQuad'], [0.6, 1], [0.78, 0.1, 'easeInOutCubic'], [L, 0]]),
            ...plume([[0, 0], [0.36, 0.3, 'easeOutQuad'], [0.52, 1, 'easeOutBack'], [0.62, 1], [0.76, -0.1, 'easeInOutSine'], [L, 0]]),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.13, 4, 0, 0, 'easeOutQuad'], [0.3, -26, 0, 0, 'easeInOutSine'], [0.5, 10, 0, 0, 'easeInOutSine'], [0.76, -50, 0, 0, 'easeInOutSine'], [L, -50, 0, 0]) },
            tail_3: { rotation: keys([0, 0, 0, 0], [0.44, 20, 0, 0, 'easeInOutSine'], [0.8, 14, 0, 0, 'easeInOutSine'], [L, 14, 0, 0]) },
        });
    }
};
