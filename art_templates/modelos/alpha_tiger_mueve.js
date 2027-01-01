// Cómo se mueve el tigre blanco: pesa, y todo sale de los hombros. Anda despacio y sin mirar a nadie; cuando va a pegar, le crecen las uñas.
'use strict';
const { wave } = require('./taller');
const { keys, ramp } = require('./gestos');
module.exports = m => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'], STILL = () => ({ y: 0, z: 0 });
    const base = require('./cuatro_patas')(m, {
        size: 1.15, tailUp: -1, toe: 8, flick: 22, nail: 5.4, mane: ['mane_1', 'mane_2', 'mane_3'],
        idle: { length: 6, breath: 1.6, look: 0, tail: 8 },
        walk: { length: 1.36, part: 0.66, stride: 16, lift: [3.6, 2.6], low: 1.2, bob: 0.4, roll: 2.4, sway: 4, nod: 0.8, tail: 8 },
        run: { length: 0.56, part: 0.3, stride: 24, lift: [6.5, 5], bend: 2.2, bob: 2.4, pitch: 8, low: 1, tail: 7, reach: -2 },
    });
    const { add, airborne } = base, A = require('./alfa')(m, 'TIGER', base), H = A.hit;
    const { set, face, ears, hackles, sway, tailTo, planted, lie } = A.four({ tail: 6 });
    // Las uñas: [t, lo fuera que están, curva]. 0.5, guardadas; 1, como en la lámina; 1.5, fuera del todo. Las de atrás salen menos.
    const nails = (...list) => Object.fromEntries(ALL.map(p => [`${p}_nails`, { scale: list.map(([t, k, e]) => { const v = p.startsWith('front') ? k : 0.6 + k * 0.3; return [t, [Math.min(1.1, 0.8 + v * 0.2), v, v], e]; }) }]));
    const blink = (L, ...at) => ({ eyes: { scale: keys([0, 1, 1, 1], ...at.flatMap(([t, d]) => [[t, 1, 1, 1], [t + d * 0.4, 1, 0.08, 1, 'easeInOutSine'], [t + d * 0.6, 1, 0.08, 1], [t + d, 1, 1, 1, 'easeInOutSine']]), [L, 1, 1, 1]) } });

    // ── En reposo: mira a los lados sin prisa, cierra los ojos despacio y amasa el suelo con una mano. Le da a la punta de la cola ─
    set('idle', {
        ...face([0, 0, 0, 0, 0, 0, 0], [0.9, 3, 2, -2, 0, 16, 3, 'easeInOutSine'], [2, 3, 3, -3, 0, 18, 4], [2.7, 0, 0, 2, 0, 0, 0, 'easeInOutSine'], [3.4, -7, -6, 10, 0, -4, 0, 'easeInOutSine'], [4.4, -7, -6, 10, 4, -5, 0], [5, 2, 2, -2, 0, -14, -4, 'easeInOutSine'], [5.3, 2, 2, -2, 0, -14, -4], [6, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
        right_ear: { rotation: keys([0, 0, 0, 0], [1.5, 0, 0, 0], [1.56, 10, 26, 0, 'easeOutQuad'], [1.7, 0, 0, 0, 'easeInOutSine'], [1.78, 8, 20, 0, 'easeOutQuad'], [1.95, 0, 0, 0, 'easeInOutSine'], [6, 0, 0, 0]) },
        left_ear: { rotation: keys([0, 0, 0, 0], [4.9, 0, 0, 0], [4.97, 10, -26, 0, 'easeOutQuad'], [5.15, 0, 0, 0, 'easeInOutSine'], [6, 0, 0, 0]) },
        ...blink(6, [2.1, 0.5], [5.1, 0.18]), ...nails([0, 0.5], [3.3, 0.5], [3.5, 1.15, 'easeOutQuad'], [3.72, 0.55, 'easeInOutSine'], [3.95, 1.2, 'easeOutQuad'], [4.3, 0.5, 'easeInOutSine'], [6, 0.5]),
        ...Object.fromEntries([1, 2, 3, 4, 5, 6].map(i => [`tail_${i}`, { rotation: wave(6, [1.6, 2 + i * 2.4, 0], { phase: i * 0.1, turns: i > 4 ? 4 : 2 }) }])),
    });
    // ── Echado: la cabeza alta, los ojos casi cerrados y la punta de la cola, que no para ─
    add('rest', 6, true, {
        ...lie(6, { drop: 10.3, elbow: 42, back: -3.6 }), ...face([0, -14, -4, 16, 0, 0, 0], [1.6, -16, -6, 20, 0, 0, 0, 'easeInOutSine'], [3, -14, -4, 16, 0, 12, 2, 'easeInOutSine'], [4.4, -16, -6, 20, 0, 12, 3, 'easeInOutSine'], [6, -14, -4, 16, 0, 0, 0, 'easeInOutSine']),
        ...ears([0, 8], [6, 8]), ...nails([0, 0.5], [6, 0.5]), eyes: { scale: keys([0, 1, 0.45, 1], [1.4, 1, 0.08, 1, 'easeInOutSine'], [2.5, 1, 0.08, 1], [3, 1, 0.55, 1, 'easeInOutSine'], [6, 1, 0.45, 1, 'easeInOutSine']) },
        ...Object.fromEntries([1, 2, 3, 4, 5, 6].map(i => [`tail_${i}`, { rotation: wave(6, [0.6, 2 + i * 2, 0], { phase: i * 0.1, turns: i > 4 ? 4 : 2, base: [i === 1 ? -28 : 0, 6, 0] }) }])),
    });
    set('walk', { ...face([0, -5, -2, 5, 0, 0, 0], [0.34, -6, -3, 7, 0, 3, 0, 'easeInOutSine'], [0.68, -5, -2, 5, 0, 0, 0, 'easeInOutSine'], [1.02, -6, -3, 7, 0, -3, 0, 'easeInOutSine'], [1.36, -5, -2, 5, 0, 0, 0, 'easeInOutSine']), ...ears([0, 8], [1.36, 8]), ...nails([0, 0.5], [1.36, 0.5]) });
    set('run', {
        neck: { rotation: wave(0.56, [7, 0, 0], { phase: 0.45, base: [4, 0, 0] }) }, neck_top: { rotation: wave(0.56, [4, 0, 0], { phase: 0.55, base: [4, 0, 0] }) }, head: { rotation: wave(0.56, [-9, 0, 0], { phase: 0.5, base: [2, 0, 0] }) }, jaw: { rotation: wave(0.56, [4, 0, 0], { base: [-14, 0, 0] }) },
        ...ears([0, 46], [0.56, 46]), ...nails([0, 0.7], [0.56, 0.7]), ...sway(0.56, 7, 1, 44),
    });
    const arm = (s, L, body, up, leg, shin, hoof) => airborne('front_' + s, L, 0.02, body, STILL, { weight: up, bones: { leg: keys(...leg), shin: keys(...shin), hoof: keys(...hoof) } });

    // ── El zarpazo: se sienta, sube la mano por encima de la cabeza, le salen las uñas y la descarga cruzada ─
    {
        const T = H.sweep, L = T + 0.65, body = {
            body: { position: keys([0, 0, 0, 0], [T - 0.2, 0, -0.6, 4, 'easeInOutSine'], [T - 0.08, 0, -0.4, 4.4], [T, 0, -1.6, -3, 'easeInQuad'], [T + 0.1, 0, -4, -4.4, 'easeOutQuad'], [T + 0.3, 0, -3, -2.6, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [T - 0.2, 21, 0, 0, 'easeInOutSine'], [T - 0.08, 24, 0, 0], [T, 2, 0, 0, 'easeInQuad'], [T + 0.1, -9, 0, 0, 'easeOutQuad'], [T + 0.3, -5, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [T - 0.2, 6, -16, -12, 'easeInOutSine'], [T - 0.08, 7, -19, -15], [T, 0, 16, 10, 'easeInQuad'], [T + 0.1, -4, 25, 12, 'easeOutQuad'], [T + 0.3, -2, 16, 6, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            hips: { rotation: keys([0, 0, 0, 0], [T - 0.08, -19, 0, 0, 'easeInOutSine'], [T, -1, 0, 0, 'easeInQuad'], [T + 0.1, 5, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, up = t => ramp(t, 0.06, 0.22) * (1 - ramp(t, T + 0.26, T + 0.42)), help = t => ramp(t, 0.1, 0.26) * (1 - ramp(t, T - 0.02, T + 0.08));
        add('sweep', L, false, {
            ...body, ...planted(L, body, 'back_right', 'back_left'),
            ...arm('right', L, body, up, [[0, 20, 0, 0], [T - 0.2, 104, -18, 34, 'easeInOutSine'], [T - 0.08, 112, -20, 38], [T, 66, 18, -8, 'easeInQuad'], [T + 0.1, 52, 34, -30, 'easeOutQuad'], [T + 0.3, 46, 24, -18, 'easeInOutSine']], [[0, -50, 0, 0], [T - 0.2, -58, 0, 0, 'easeInOutSine'], [T - 0.08, -50, 0, 0], [T, -8, 0, 0, 'easeInQuad'], [T + 0.1, -30, 0, 0], [T + 0.3, -46, 0, 0]], [[0, 0, 0, 0], [T - 0.08, 40, 0, 0, 'easeInOutSine'], [T, 8, 0, 0, 'easeInQuad'], [T + 0.1, -12, 0, 0]]),
            ...arm('left', L, body, help, [[0, 20, 0, 0], [T - 0.1, 26, 0, -4, 'easeInOutSine'], [T, 14, 0, 0, 'easeInQuad']], [[0, -50, 0, 0], [T - 0.1, -58, 0, 0], [T, -20, 0, 0, 'easeInQuad']], [[0, -20, 0, 0], [T, 0, 0, 0]]),
            ...face([0, 0, 0, 0, 0, 0, 0], [T - 0.2, -6, -8, -2, 12, 8, -8, 'easeInOutSine'], [T - 0.08, -6, -8, -2, 16, 9, -9], [T, 4, -2, 6, 30, -10, 8, 'easeInQuad'], [T + 0.1, 8, 4, 2, 20, -18, 10, 'easeOutQuad'], [T + 0.3, 8, 4, 0, 6, -6, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [T - 0.2, 44, 'easeOutQuad'], [T + 0.3, 40], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [T - 0.1, 0.9, 'easeOutQuad'], [T + 0.1, 0.2, 'easeInQuad'], [L, 0, 'easeInOutSine']),
            ...nails([0, 0.5], [0.16, 0.5], [T - 0.2, 1.55, 'easeOutBack'], [T + 0.34, 1.5], [L - 0.05, 0.5, 'easeInOutSine'], [L, 0.5]), ...tailTo([0, 0], [T - 0.16, 34, -14, 'easeInOutSine'], [T + 0.06, 20, 22, 'easeInQuad'], [L - 0.12, 0, 0, 'easeInOutSine']),
        });
    }

    // ── El salto: se aplasta y menea las caderas, como un gato. Cae con los brazos abiertos y las uñas por delante ─
    {
        const T = H.leap, UP = T - 0.46, L = T + 0.55, wag = [[0.2, -7], [0.28, 7], [0.36, -7], [0.44, 6]], body = {
            body: { position: keys([0, 0, 0, 0], [0.18, 0, -6.6, 3.4, 'easeInOutSine'], [UP - 0.04, 0, -7.4, 5, 'easeInOutSine'], [UP + 0.1, 0, 2.6, -2, 'easeOutQuad'], [T - 0.12, 0, 4, -2], [T, 0, -3, -2, 'easeInQuad'], [T + 0.1, 0, -7, -1, 'easeOutQuad'], [T + 0.24, 0, -5, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.18, -5, 0, 0, 'easeInOutSine'], [UP - 0.04, -6, 0, 0], [UP + 0.1, 24, 0, 0, 'easeOutQuad'], [T - 0.18, 4, 0, 0, 'easeInOutSine'], [T, -9, 0, 0, 'easeInQuad'], [T + 0.12, -4, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            hips: { rotation: keys([0, 0, 0, 0], ...wag.map(([t, a]) => [t, 12, a, a * 0.5, 'easeInOutSine']), [UP - 0.02, 12, 0, 0, 'easeInOutSine'], [UP + 0.12, -10, 0, 0, 'easeOutQuad'], [T - 0.1, 12, 0, 0, 'easeInOutSine'], [T + 0.1, 8, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [UP - 0.04, 0, 0, 0], [UP + 0.12, 8, 0, 0, 'easeOutQuad'], [T, -2, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, air = (late, down) => t => ramp(t, UP - 0.02 + late, UP + 0.06 + late) * (1 - ramp(t, down - 0.05, down)), feet = {};
        for (const [i, s] of SIDES.entries()) {
            const k = i ? -1 : 1;
            Object.assign(feet, arm(s, L, body, air(-0.03, T), [[0, 40, 0, 0], [UP + 0.14, 78, 0, k * 26, 'easeOutQuad'], [T - 0.16, 92, 0, k * 32, 'easeInOutSine'], [T, 44, 0, k * 4, 'easeInQuad']], [[0, -60, 0, 0], [UP + 0.14, -56, 0, 0], [T - 0.14, -30, 0, 0, 'easeInOutSine'], [T, -20, 0, 0]], [[0, -10, 0, 0], [UP + 0.14, 30, 0, 0], [T - 0.12, 38, 0, 0, 'easeInOutSine'], [T, 0, 0, 0, 'easeInQuad']]));
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, STILL, { weight: air(0.05, T + 0.06), bones: { leg: keys([0, -56 + i * 6, 0, 0], [UP + 0.2, -58 + i * 8, 0, 0], [T - 0.06, 12, 0, 0, 'easeInOutSine']), shin: keys([0, 18, 0, 0], [T - 0.06, -14, 0, 0, 'easeInOutSine']), foot: keys([0, -24, 0, 0], [T - 0.06, 8, 0, 0, 'easeInOutSine']), hoof: keys([0, -30, 0, 0], [T - 0.06, -8, 0, 0, 'easeInOutSine']) } }));
        }
        add('leap', L, false, {
            ...body, ...feet,
            ...face([0, 0, 0, 0, 0, 0, 0], [0.18, 2, 2, 2, 0, 0, 0, 'easeInOutSine'], [UP - 0.04, 2, 2, 2, 6, 0, 0], [UP + 0.12, 4, 4, -8, 26, 0, 0, 'easeOutQuad'], [T - 0.1, 4, 4, -6, 36, 0, 0], [T, -2, -4, 6, 32, 0, 0, 'easeInQuad'], [T + 0.12, 8, 4, 0, 12, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [0.18, 12, 'easeOutQuad'], [UP, 20], [UP + 0.1, 48, 'easeOutQuad'], [T + 0.1, 50], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [UP - 0.04, 0.4, 'easeInOutSine'], [UP + 0.14, -0.3, 'easeOutQuad'], [T + 0.08, 0.9, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
            ...nails([0, 0.5], [UP - 0.14, 0.6], [UP + 0.08, 1.6, 'easeOutBack'], [T + 0.2, 1.5], [L - 0.06, 0.5, 'easeInOutSine'], [L, 0.5]), ...tailTo([0, 0], [0.2, 30, 16, 'easeInOutSine'], [0.34, 30, -16, 'easeInOutSine'], [UP - 0.04, 30, 10, 'easeInOutSine'], [UP + 0.16, 56, 0, 'easeOutQuad'], [T, 70, 0, 'easeInOutSine'], [L - 0.12, 0, 0, 'easeInOutSine']),
        });
    }

    // ── El mazazo: se pone de pie como un oso, con las dos manos en alto, y se deja caer con todo el peso ─
    {
        const T = H.slam, L = T + 0.6, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, -3, 1, 'easeInOutSine'], [T - 0.36, 0, 2.6, 7, 'easeInOutSine'], [T - 0.16, 0, 3.4, 7.4], [T, 0, -2.6, -2, 'easeInQuad'], [T + 0.08, 0, -6.4, -2, 'easeOutQuad'], [T + 0.2, 0, -4, -1.4, 'easeInOutSine'], [T + 0.32, 0, -4.6, -1, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.16, -6, 0, 0, 'easeInOutSine'], [T - 0.36, 50, 0, 0, 'easeInOutSine'], [T - 0.16, 55, 0, 0], [T, -4, 0, 0, 'easeInQuad'], [T + 0.08, -8, 0, 0, 'easeOutQuad'], [T + 0.2, -4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            hips: { rotation: keys([0, 0, 0, 0], [0.16, 6, 0, 0, 'easeInOutSine'], [T - 0.36, -36, 0, 0, 'easeInOutSine'], [T - 0.16, -40, 0, 0], [T, 4, 0, 0, 'easeInQuad'], [T + 0.08, 8, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [T - 0.36, 6, 0, 0, 'easeInOutSine'], [T - 0.16, 10, 0, 0], [T, -4, 0, 0, 'easeInQuad'], [T + 0.1, 0, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        }, up = t => ramp(t, 0.12, 0.26) * (1 - ramp(t, T - 0.04, T)), feet = planted(L, body, 'back_right', 'back_left');
        for (const [i, s] of SIDES.entries()) {
            const k = i ? -1 : 1;
            Object.assign(feet, arm(s, L, body, up, [[0, 20, 0, 0], [T - 0.36, 78, 0, k * 14, 'easeInOutSine'], [T - 0.16, 96, 0, k * 20], [T, 34, 0, 0, 'easeInQuad']], [[0, -60, 0, 0], [T - 0.36, -66, 0, 0], [T - 0.16, -46, 0, 0], [T, -8, 0, 0, 'easeInQuad']], [[0, -20, 0, 0], [T - 0.16, 44, 0, 0, 'easeInOutSine'], [T, 0, 0, 0, 'easeInQuad']]));
        }
        add('slam', L, false, {
            ...body, ...feet,
            ...face([0, 0, 0, 0, 0, 0, 0], [0.16, -4, -4, 4, 0, 0, 0, 'easeInOutSine'], [T - 0.36, -16, -18, -10, 20, 0, 0, 'easeInOutSine'], [T - 0.16, -18, -20, -10, 34, 0, 0], [T, 0, -2, 4, 26, 0, 0, 'easeInQuad'], [T + 0.08, -6, -6, 10, 4, 0, 0, 'easeOutQuad'], [T + 0.26, 10, 6, -6, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [T - 0.36, 40, 'easeOutQuad'], [T + 0.2, 44], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [T - 0.16, 1, 'easeInOutSine'], [T, 0, 'easeInQuad'], [T + 0.08, 1.4, 'easeOutQuad'], [T + 0.24, 0.3, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
            ...nails([0, 0.5], [0.24, 0.5], [T - 0.36, 1.5, 'easeOutBack'], [T + 0.24, 1.5], [L - 0.05, 0.5, 'easeInOutSine'], [L, 0.5]), ...tailTo([0, 0], [T - 0.36, -6, 10, 'easeInOutSine'], [T - 0.16, -8, -6], [T + 0.06, 58, 0, 'easeInQuad'], [L - 0.12, 0, 0, 'easeInOutSine']),
        });
    }

    // ── A media vida: ruge hacia delante, pegado al suelo, con las uñas clavadas y el hielo de punta ─
    {
        const P = 0.35, L = 1.2, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, 0.6, 3, 'easeInOutSine'], [P, 0, -4.6, -2.4, 'easeOutBack'], [0.85, 0, -4.2, -2], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.16, 8, 0, 0, 'easeInOutSine'], [P, -5, 0, 0, 'easeOutBack'], [0.5, -5, 0, 1.4], [0.6, -5, 0, -1.4], [0.7, -5, 0, 1.2], [0.85, -4, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        add('rage', L, false, {
            ...body, ...planted(L, body, ...ALL),
            ...face([0, 0, 0, 0, 0, 0, 0], [0.16, 14, 10, 6, 0, 0, 0, 'easeInOutSine'], [P, 12, 12, 6, 44, 0, 0, 'easeOutBack'], [0.48, 12, 12, 6, 46, 9, 6], [0.6, 12, 12, 6, 42, -9, -6], [0.72, 12, 12, 6, 46, 8, 5], [0.85, 10, 10, 6, 40, 0, 0], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [0.16, 10], [P, 58, 'easeOutQuad'], [0.85, 56], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [0.16, -0.2], [P, 1.9, 'easeOutBack'], [0.5, 1.5], [0.6, 1.9], [0.7, 1.5], [0.85, 1.7], [L, 0, 'easeInOutSine']),
            ...nails([0, 0.5], [0.16, 0.7], [P, 1.6, 'easeOutBack'], [0.85, 1.6], [L - 0.05, 0.5, 'easeInOutSine'], [L, 0.5]), ...tailTo([0, 0], [0.16, 10, 0, 'easeInOutSine'], [P, 50, 14, 'easeOutBack'], [0.6, 46, -14, 'easeInOutSine'], [0.85, 44, 10, 'easeInOutSine'], [L - 0.14, 0, 0, 'easeInOutSine']),
        });
    }

    // ── Cae: se le doblan los brazos, intenta levantarse y se vence de lado. Acaba tumbado, que es como se le despieza ─
    {
        const L = 1, DOWN = 0.66, limp = (b, ...v) => ({ [b]: { rotation: keys([0, 0, 0, 0], [0.2, ...v[0], 'easeOutQuad'], [DOWN, ...v[1], 'easeInOutSine'], [DOWN + 0.1, ...v[2], 'easeOutQuad'], [L, ...v[1], 'easeInOutSine']) } });
        add('death', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.2, 0, -3, 0, 'easeOutQuad'], [0.34, 0, -2, 0, 'easeInOutSine'], [DOWN, 7, 6.4, 0, 'easeInQuad'], [DOWN + 0.1, 7.4, 7, 0, 'easeOutQuad'], [DOWN + 0.2, 7.4, 6.4, 0, 'easeInQuad'], [L, 7.4, 6.4, 0]), rotation: keys([0, 0, 0, 0], [0.2, 0, 0, 4, 'easeOutQuad'], [0.34, 0, 0, 2, 'easeInOutSine'], [DOWN, 0, 0, 90, 'easeInQuad'], [DOWN + 0.1, 0, 0, 87, 'easeOutQuad'], [DOWN + 0.2, 0, 0, 90, 'easeInQuad'], [L, 0, 0, 90]) },
            body: { rotation: keys([0, 0, 0, 0], [0.2, -14, 0, 0, 'easeOutQuad'], [0.34, -7, 0, 0, 'easeInOutSine'], [DOWN, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...face([0, 0, 0, 0, 0, 0, 0], [0.16, -8, -10, 8, 26, 0, 8, 'easeOutQuad'], [0.36, 10, 6, -6, 20, 0, 0, 'easeInOutSine'], [DOWN + 0.04, 4, 4, -2, 10, 8, 0, 'easeInQuad'], [L, 4, 4, -4, 8, 4, 0, 'easeOutQuad']),
            ...Object.assign({}, ...SIDES.map((s, i) => ({
                ...limp(`front_${s}_leg`, [26, 0, 0], [22 - i * 28, 0, i * 10], [30 - i * 28, 0, i * 10]), ...limp(`front_${s}_shin`, [-70, 0, 0], [-26 - i * 14, 0, 0], [-18 - i * 14, 0, 0]), ...limp(`front_${s}_hoof`, [34, 0, 0], [-26, 0, 0], [-20, 0, 0]),
                ...limp(`back_${s}_leg`, [8, 0, 0], [20 - i * 26, 0, i * 6], [28 - i * 26, 0, i * 6]), ...limp(`back_${s}_shin`, [-16, 0, 0], [-16, 0, 0], [-10, 0, 0]), ...limp(`back_${s}_hoof`, [16, 0, 0], [-22, 0, 0], [-16, 0, 0]),
            }))),
            ...ears([0, 0], [0.2, 30, 'easeOutQuad'], [L, 24, 'easeInOutSine']), ...hackles([0, 0], [0.2, 0.6, 'easeOutQuad'], [DOWN, 0, 'easeInOutSine'], [L, -0.3, 'easeInOutSine']),
            eyes: { scale: keys([0, 1, 1, 1], [DOWN, 1, 1, 1], [L - 0.06, 1, 0.08, 1, 'easeInQuad'], [L, 1, 0.08, 1]) }, ...nails([0, 0.5], [0.2, 1.3, 'easeOutQuad'], [DOWN, 1], [L, 0.5, 'easeInOutSine']),
            ...tailTo([0, 0], [0.2, 16, 8, 'easeOutQuad'], [DOWN, 20, -6, 'easeInOutSine'], [L - 0.12, 8, 5, 'easeOutQuad']),
        });
    }
    A.done();
};
