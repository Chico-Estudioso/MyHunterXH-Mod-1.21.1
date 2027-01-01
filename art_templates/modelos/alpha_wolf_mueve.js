// Cómo se mueve el lobo hueco: pegado al suelo, sin ruido y con la cabeza por debajo de los hombros. De vez en cuando se queda quieto y tuerce la cabeza, escuchando.
// Con el aviso se encoge y se le apaga la luz; al pegar le vuelve de golpe.
'use strict';
const { wave } = require('./taller');
const { keys, ramp } = require('./gestos');
module.exports = m => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'], STILL = () => ({ y: 0, z: 0 });
    const base = require('./cuatro_patas')(m, {
        size: 0.95, tailUp: -1, toe: 8, flick: 20, nail: 4.4, mane: ['mane_1', 'mane_2', 'mane_3'],
        idle: { length: 6, breath: 1.4, look: 0, tail: 7 },
        walk: { length: 1.1, part: 0.64, stride: 15, lift: [3.2, 2.6], low: 2, bob: 0.25, roll: 1.2, sway: 3, nod: 0.3, tail: 7 },
        run: { length: 0.46, part: 0.28, stride: 23, lift: [6, 5], bend: 2.1, bob: 1.9, pitch: 6, low: 1.6, tail: 6, reach: -2 },
    });
    const { legs, add, airborne } = base, A = require('./alfa')(m, 'WOLF', base), H = A.hit;
    const { set, face, ears, hackles, sway, tailTo, planted, lie } = A.four(), R = v => Math.round(v * 1000) / 1000;
    // Lo de dentro: la luz [t, tamaño] y las costillas [t, grados que se abren]
    const heart = (...list) => ({ heart: { scale: list.map(([t, k, e]) => [R(t), [Math.min(1.08, 0.9 + k * 0.1), k, k], e]) } });
    const ribs = (...list) => Object.fromEntries(SIDES.map((s, i) => [`${s}_ribs`, { rotation: list.map(([t, a, e]) => [t, [0, 0, i ? -a : a], e]) }]));
    const beat = (L, n, big = 1.35) => heart([0, 1], ...Array.from({ length: n }, (_, i) => { const t = L * i / n, d = L / n; return [[t + d * 0.14, big, 'easeOutQuad'], [t + d * 0.26, 1, 'easeInOutSine'], [t + d * 0.36, 1 + (big - 1) * 0.6, 'easeOutQuad'], [t + d * 0.6, 1, 'easeInOutSine'], [t + d, 1]]; }).flat());
    const wisps = (L, amp, turns, lift = 0) => ({ wisp_1: { rotation: wave(L, [amp, amp * 1.3, 0], { turns, base: [lift, 0, 0] }) }, wisp_2: { rotation: wave(L, [amp * 1.4, amp * 1.8, 0], { turns, phase: 0.2, base: [lift, 0, 0] }) } });

    // ── En reposo: olfatea el suelo, se queda quieto de pronto, levanta una oreja y tuerce la cabeza. La luz late ─
    set('idle', {
        ...face([0, 0, 0, 0, 0, 0, 0], [0.9, -7, -8, 6, 0, 10, 0, 'easeInOutSine'], [1.05, -7, -6, 2, 0, 11, 0], [1.2, -7, -8, 6, 0, 12, 0], [1.35, -7, -6, 2, 0, 12, 0], [1.9, -4, -6, 4, 0, 4, 0, 'easeInOutSine'], [2.3, -4, -6, 4, 0, 4, 0],
            [2.46, 15, 12, -14, 0, -14, 0, 'easeOutCubic'], [3, 15, 12, -14, 0, -14, 0], [3.16, 15, 12, -13, 0, -16, 20, 'easeOutCubic'], [4.1, 15, 12, -13, 0, -16, 21], [4.28, 14, 12, -13, 0, 12, -13, 'easeOutCubic'], [4.9, 14, 12, -13, 0, 12, -13], [6, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
        right_ear: { rotation: keys([0, 0, 0, 0], [0.7, 0, 0, 0], [0.8, 18, 0, 0, 'easeOutQuad'], [1, 0, 0, 0, 'easeInOutSine'], [2.4, 0, 0, 0], [2.5, -12, 16, 0, 'easeOutQuad'], [3.5, -12, 16, 0], [3.58, 6, -20, 0, 'easeOutQuad'], [3.9, -12, 16, 0, 'easeInOutSine'], [6, 0, 0, 0, 'easeInOutSine']) },
        left_ear: { rotation: keys([0, 0, 0, 0], [2.42, 0, 0, 0], [2.52, -12, -16, 0, 'easeOutQuad'], [4.3, -12, -16, 0], [4.4, 4, 24, 0, 'easeOutQuad'], [4.8, -12, -10, 0, 'easeInOutSine'], [6, 0, 0, 0, 'easeInOutSine']) },
        ...beat(6, 4), ...ribs(...[0, 1, 2, 3].flatMap(i => [[i * 1.5, 0, 'easeInOutSine'], [i * 1.5 + 0.75, 2.6, 'easeInOutSine']]), [6, 0, 'easeInOutSine']), ...wisps(6, 7, 2),
    });
    // ── Al acecho: la cabeza no sube ni baja, son los hombros los que pasan por encima ─
    // ── Echado: el morro sobre las manos y una oreja que no descansa nunca. La luz, baja, late al doble de despacio ─
    add('rest', 6, true, {
        ...lie(6, { drop: 10.2 }), ...face([0, -26, -8, 30, 0, 0, 0], [3.3, -26, -8, 30, 0, 0, 0], [3.7, -10, -6, 12, 0, 14, 0, 'easeInOutSine'], [4.6, -10, -6, 12, 0, 15, 2], [5.3, -26, -8, 30, 0, 0, 0, 'easeInOutSine'], [6, -26, -8, 30, 0, 0, 0]),
        right_ear: { rotation: [[0, [14, 0, 0]], [1.7, [14, 0, 0]], [1.76, [0, 26, 0], 'easeOutQuad'], [1.94, [14, 0, 0], 'easeInOutSine'], [3.4, [14, 0, 0]], [3.6, [-6, 0, 0], 'easeOutQuad'], [4.8, [-6, 0, 0]], [5.3, [14, 0, 0], 'easeInOutSine'], [6, [14, 0, 0]]] }, left_ear: { rotation: [[0, [16, 0, 0]], [3.4, [16, 0, 0]], [3.64, [-4, 0, 0], 'easeOutQuad'], [4.8, [-4, 0, 0]], [5.3, [16, 0, 0], 'easeInOutSine'], [6, [16, 0, 0]]] },
        ...sway(6, 2.4, 1, 34), ...beat(6, 2, 1.2), ...wisps(6, 3, 1, -6),
    });
    set('walk', { ...face([0, -4, -4, 6, 0, 0, 0], [0.275, -4, -4, 6, 0, 3, 0, 'easeInOutSine'], [0.825, -4, -4, 6, 0, -3, 0, 'easeInOutSine'], [1.1, -4, -4, 6, 0, 0, 0, 'easeInOutSine']), ...ears([0, 14], [1.1, 14]), ...beat(1.1, 1, 1.25), ...wisps(1.1, 9, 1, -4) });
    set('run', {
        neck: { rotation: wave(0.46, [6, 0, 0], { phase: 0.45, base: [2, 0, 0] }) }, neck_top: { rotation: wave(0.46, [4, 0, 0], { phase: 0.55, base: [4, 0, 0] }) }, head: { rotation: wave(0.46, [-7, 0, 0], { phase: 0.5, base: [4, 0, 0] }) }, jaw: { rotation: wave(0.46, [3, 0, 0], { base: [-10, 0, 0] }) },
        ...ears([0, 58], [0.46, 58]), ...beat(0.46, 1, 1.5), ...wisps(0.46, 10, 1, -8), ...sway(0.46, 7, 1, 46),
    });

    // ── El zarpazo: se encoge hacia su derecha con la mano en alto y barre todo lo que tiene delante ─
    {
        const T = H.sweep, L = T + 0.55, body = {
            body: { position: keys([0, 0, 0, 0], [T - 0.18, 0, -3, 4.4, 'easeInOutSine'], [T - 0.1, 0, -3.2, 4.8], [T, 0, -0.6, -4, 'easeInQuad'], [T + 0.12, 0, -2.4, -5, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [T - 0.18, 9, 0, 0, 'easeInOutSine'], [T - 0.1, 11, 0, 0], [T, 6, 0, 0, 'easeInQuad'], [T + 0.12, -7, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [T - 0.18, 8, -30, -8, 'easeInOutSine'], [T - 0.1, 9, -34, -9], [T, 0, 24, 8, 'easeInQuad'], [T + 0.12, -3, 34, 6, 'easeOutQuad'], [T + 0.3, 0, 12, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            hips: { rotation: keys([0, 0, 0, 0], [T - 0.1, -8, 0, 0, 'easeInOutSine'], [T, 2, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const up = t => ramp(t, 0.06, 0.2) * (1 - ramp(t, T + 0.14, T + 0.26));
        const arm = (s, leg, shin, hoof) => airborne('front_' + s, L, 0.02, body, STILL, { weight: up, bones: { leg: keys(...leg), shin: keys(...shin), hoof: keys(...hoof) } });
        const feet = { ...planted(L, body, 'back_right', 'back_left'),
            ...arm('right', [[0, 30, 0, 0], [T - 0.1, 66, -24, 40, 'easeInOutSine'], [T, 78, 16, 0, 'easeInQuad'], [T + 0.12, 48, 34, -26, 'easeOutQuad']], [[0, -40, 0, 0], [T - 0.24, -70, 0, 0, 'easeInOutSine'], [T - 0.1, -26, 0, 0, 'easeInOutSine'], [T, -4, 0, 0, 'easeInQuad'], [T + 0.12, -16, 0, 0]], [[0, 0, 0, 0], [T - 0.1, 34, 0, 0, 'easeInOutSine'], [T, 26, 0, 0], [T + 0.12, -10, 0, 0]]),
            ...arm('left', [[0, 30, 0, 0], [T - 0.1, 40, 0, 0, 'easeInOutSine'], [T, 26, 0, 0, 'easeInQuad'], [T + 0.12, 14, 0, 0]], [[0, -50, 0, 0], [T - 0.1, -84, 0, 0], [T, -52, 0, 0, 'easeInQuad'], [T + 0.12, -20, 0, 0]], [[0, -14, 0, 0], [T, -14, 0, 0], [T + 0.12, 0, 0, 0]]) };
        add('sweep', L, false, {
            ...body, ...feet,
            ...face([0, 0, 0, 0, 0, 0, 0], [T - 0.18, 10, 8, -8, 8, -22, 8, 'easeInOutSine'], [T - 0.1, 11, 8, -8, 12, -26, 9], [T, 0, -4, 8, 34, 16, -10, 'easeInQuad'], [T + 0.1, -8, -6, 8, 2, 30, -14, 'easeOutQuad'], [T + 0.3, -4, -4, 4, 4, 10, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [T - 0.18, 52, 'easeOutQuad'], [T + 0.2, 52], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [T - 0.1, 0.9, 'easeOutQuad'], [T + 0.1, 0.2, 'easeInQuad'], [L, 0, 'easeInOutSine']),
            ...heart([0, 1], [T - 0.1, 0.45, 'easeInOutSine'], [T, 1.9, 'easeInQuad'], [L, 1, 'easeInOutSine']), ...ribs([0, 0], [T - 0.1, -3, 'easeInOutSine'], [T, 6, 'easeInQuad'], [L, 0, 'easeInOutSine']),
            ...tailTo([0, 0], [T - 0.12, 40, 16, 'easeInOutSine'], [T + 0.06, 24, -24, 'easeInQuad'], [L - 0.1, 0, 0, 'easeInOutSine']), ...wisps(L, 10, 1, -4),
        });
    }

    // ── El salto: medio segundo agazapado, medio en el aire, y cae con las dos manos y la boca ─
    {
        const T = H.leap, UP = T - 0.5, L = T + 0.5, body = {
            body: { position: keys([0, 0, 0, 0], [UP - 0.14, 0, -6.4, 4, 'easeInOutSine'], [UP - 0.04, 0, -6.8, 4.6], [UP + 0.1, 0, 2, -2, 'easeOutQuad'], [T - 0.12, 0, 3, -2], [T, 0, -3.4, -2, 'easeInQuad'], [T + 0.1, 0, -6, -1, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [UP - 0.14, -4, 0, 0, 'easeInOutSine'], [UP - 0.04, -5, 0, 0], [UP + 0.1, 28, 0, 0, 'easeOutQuad'], [T - 0.2, -4, 0, 0, 'easeInOutSine'], [T, -11, 0, 0, 'easeInQuad'], [T + 0.12, -5, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            hips: { rotation: keys([0, 0, 0, 0], [UP - 0.04, 14, 0, 0, 'easeInOutSine'], [UP + 0.1, -12, 0, 0, 'easeOutQuad'], [T - 0.1, 14, 0, 0, 'easeInOutSine'], [T + 0.1, 8, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [UP - 0.04, 0, 0, 0], [UP + 0.1, 8, 0, 0, 'easeOutQuad'], [T, -4, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const air = (late, down) => t => ramp(t, UP - 0.02 + late, UP + 0.06 + late) * (1 - ramp(t, down - 0.06, down)), feet = {};
        for (const [i, s] of SIDES.entries()) {
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, STILL, { weight: air(-0.03, T), bones: { leg: keys([0, 40, 0, 0], [UP + 0.12, 64 - i * 8, 0, 0], [T - 0.16, 76 - i * 4, 0, 0, 'easeInOutSine'], [T, 40, 0, 0, 'easeInQuad']), shin: keys([0, -70, 0, 0], [UP + 0.12, -84 + i * 12, 0, 0], [T - 0.14, -18, 0, 0, 'easeInOutSine'], [T, -14, 0, 0]), hoof: keys([0, -10, 0, 0], [T - 0.14, 30, 0, 0, 'easeInOutSine']) } }));
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, STILL, { weight: air(0.05, T + 0.06), bones: { leg: keys([0, -62 + i * 6, 0, 0], [UP + 0.2, -66 + i * 8, 0, 0], [T - 0.06, 10, 0, 0, 'easeInOutSine']), shin: keys([0, 20, 0, 0], [T - 0.06, -14, 0, 0, 'easeInOutSine']), foot: keys([0, -28, 0, 0], [T - 0.06, 8, 0, 0, 'easeInOutSine']), hoof: keys([0, -34, 0, 0], [T - 0.06, -10, 0, 0, 'easeInOutSine']) } }));
        }
        add('leap', L, false, {
            ...body, ...feet,
            ...face([0, 0, 0, 0, 0, 0, 0], [UP - 0.14, 6, 4, -6, 6, 0, 0, 'easeInOutSine'], [UP - 0.04, 6, 4, -6, 10, 0, 0], [UP + 0.1, 8, 6, -10, 14, 0, 0, 'easeOutQuad'], [T - 0.14, 14, 14, -10, 40, 0, 0, 'easeInOutSine'], [T, 2, -4, 8, 38, 0, 0, 'easeInQuad'], [T + 0.05, 2, -6, 8, 0, 0, 0, 'easeInQuad'], [T + 0.16, 4, -4, 6, 0, 18, 12, 'easeInOutSine'], [T + 0.28, 2, -4, 4, 0, -12, -8, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [UP - 0.14, 56, 'easeOutQuad'], [T + 0.1, 58], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [UP - 0.04, 1, 'easeInOutSine'], [UP + 0.14, -0.3, 'easeOutQuad'], [T + 0.08, 0.9, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
            ...heart([0, 1], [UP - 0.04, 0.35, 'easeInOutSine'], [UP + 0.1, 1.5, 'easeOutQuad'], [T - 0.1, 1.2], [T + 0.04, 2, 'easeInQuad'], [L, 1, 'easeInOutSine']), ...ribs([0, 0], [UP - 0.04, -4, 'easeInOutSine'], [T, 2], [T + 0.08, 8, 'easeOutQuad'], [L, 0, 'easeInOutSine']),
            ...tailTo([0, 0], [UP - 0.06, 30, 10, 'easeInOutSine'], [UP + 0.14, 62, 0, 'easeOutQuad'], [T, 78, 0, 'easeInOutSine'], [L - 0.1, 0, 0, 'easeInOutSine']), ...wisps(L, 12, 2, -6),
        });
    }

    // ── La embestida: escarba dos veces, baja la cabeza, cruza de una carrera y frena con las cuatro ─
    {
        const T = H.charge, GO = T - 0.1, END = GO + 0.5, L = END + 0.45, W = t => ramp(t, GO, GO + 0.06) * (1 - ramp(t, END - 0.02, END + 0.06)), N = Math.round(L / 0.02);
        const own = {
            body: { position: keys([0, 0, 0, 0], [0.3, 0, -2.6, 4, 'easeInOutSine'], [GO - 0.06, 0, -4.4, 6, 'easeInOutSine'], [GO + 0.04, 0, -3, -2, 'easeInQuad'], [END, 0, -3, 0], [END + 0.12, 0, -5, 4, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.3, -4, 0, 0, 'easeInOutSine'], [GO - 0.06, -8, 0, 0, 'easeInOutSine'], [GO + 0.06, 0, 0, 0, 'easeOutQuad'], [END, 0, 0, 0], [END + 0.12, 10, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [GO, 0, 0, 0], [END, 0, 0, 0], [END + 0.12, 6, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            hips: { rotation: keys([0, 0, 0, 0], [GO - 0.06, 10, 0, 0, 'easeInOutSine'], [GO + 0.06, 0, 0, 0], [END, 0, 0, 0], [END + 0.12, 10, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const { at } = require('./patas'), blend = (bone, ch, track) => Array.from({ length: N + 1 }, (_, i) => { const t = R(L * i / N), k = W(t), a = at(track, t), b = A.from('run', bone, ch, t - GO); return [t, a.map((v, n) => R(v + (b[n] - v) * k)), 'smooth']; });
        const { thin } = require('./patas'), feet = {}, skid = t => ramp(t, END, END + 0.08) * (1 - ramp(t, L - 0.26, L - 0.06));
        // Escarba con la mano derecha: dos veces, de delante atrás. Al frenar, las manos van por delante y los pies, metidos.
        const scrape = t => { for (const s of [0.16, 0.42]) { const u = (t - s) / 0.24; if (u > 0 && u < 1) return { z: u < 0.45 ? -8 * ramp(u, 0, 0.45) : -8 + 8 * ramp(u, 0.45, 1), y: u < 0.45 ? 4.4 * Math.sin(Math.PI * ramp(u, 0, 0.45)) : 0, toe: u < 0.45 ? -16 * Math.sin(Math.PI * ramp(u, 0, 0.45)) : 0 }; } return STILL(); };
        for (const p of ALL) {
            const front = p.startsWith('front'), solved = legs.solve(p, L, 0.02, own, t => t < GO && p === 'front_right' ? scrape(t) : { y: 0, z: (front ? -6 : -7) * skid(t), toe: front ? 8 * skid(t) : 0 }, false);
            for (const b in solved) feet[b] = { rotation: thin(blend(b, 'rotation', solved[b].rotation)) };
        }
        const body = {};
        for (const b of ['body', 'chest', 'hips']) for (const ch of ['rotation', 'position']) if (own[b][ch]) (body[b] = body[b] || {})[ch] = thin(blend(b, ch, own[b][ch]), ch === 'position' ? 0.08 : 0.25);
        add('charge', L, false, {
            ...body, ...feet,
            ...face([0, 0, 0, 0, 0, 0, 0], [0.3, -6, -6, 6, 0, 0, 0, 'easeInOutSine'], [0.5, -10, -10, 14, 8, 0, 5, 'easeInOutSine'], [GO - 0.06, -10, -10, 16, 12, 0, 0, 'easeInOutSine'], [GO + 0.08, 4, 4, 2, 24, 0, 0, 'easeOutQuad'], [T + 0.06, 4, 2, 4, 36, 0, 0], [END, 2, 0, 6, 30, 0, 0], [END + 0.06, 2, 0, 4, 0, 0, 0, 'easeInQuad'], [END + 0.16, 12, 8, -10, 0, 10, 6, 'easeOutQuad'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [0.3, 30, 'easeInOutSine'], [GO, 60, 'easeInOutSine'], [END, 60], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [GO - 0.06, 1.1, 'easeInOutSine'], [GO + 0.08, -0.5, 'easeOutQuad'], [END, -0.5], [END + 0.14, 0.7, 'easeOutQuad'], [L, 0, 'easeInOutSine']),
            ...heart([0, 1], [0.3, 0.7, 'easeInOutSine'], [GO - 0.06, 0.35, 'easeInOutSine'], [GO + 0.06, 2, 'easeOutQuad'], [END, 1.7], [L, 1, 'easeInOutSine']), ...ribs([0, 0], [GO - 0.06, -4, 'easeInOutSine'], [GO + 0.1, 4, 'easeOutQuad'], [L, 0, 'easeInOutSine']),
            ...tailTo([0, 0], [GO - 0.1, 24, 12, 'easeInOutSine'], [GO + 0.1, 62, 0, 'easeOutQuad'], [END, 60, 0], [END + 0.14, 84, 0, 'easeOutQuad'], [L - 0.1, 0, 0, 'easeInOutSine']), ...wisps(L, 12, 3, -8),
        });
    }

    // ── A media vida: aúlla y se le abren las costillas. La noche se le sale ─
    {
        const P = 0.35, L = 1.2, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, -3, 2, 'easeInOutSine'], [P, 0, 0.4, 1.4, 'easeOutBack'], [0.85, 0, 0.2, 1.6], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.16, -6, 0, 0, 'easeInOutSine'], [P, 10, 0, 0, 'easeOutBack'], [0.85, 9, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        add('rage', L, false, {
            ...body, ...planted(L, body, ...ALL),
            ...face([0, 0, 0, 0, 0, 0, 0], [0.16, -8, -10, -6, 0, 0, 0, 'easeInOutSine'], [P, 40, 34, 2, 30, 0, 0, 'easeOutBack'], [0.5, 42, 36, 4, 34, 3, 0], [0.66, 41, 35, 3, 30, -3, 0], [0.85, 42, 36, 4, 32, 0, 0], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [0.16, 20], [P, 62, 'easeOutQuad'], [0.85, 60], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [0.16, 0.3], [P, 1.5, 'easeOutBack'], [0.85, 1.3], [L, 0, 'easeInOutSine']),
            ...heart([0, 1], [0.16, 0.3, 'easeInOutSine'], [P, 2.3, 'easeOutBack'], [0.5, 1.8], [0.64, 2.3], [0.85, 1.9], [L, 1, 'easeInOutSine']), ...ribs([0, 0], [0.16, -5, 'easeInOutSine'], [P, 20, 'easeOutBack'], [0.85, 17], [L, 0, 'easeInOutSine']),
            ...tailTo([0, 0], [0.16, 10, 0, 'easeInOutSine'], [P, 46, 0, 'easeOutBack'], [0.85, 40, 0], [L - 0.1, 0, 0, 'easeInOutSine']), ...wisps(L, 16, 3, -10),
        });
    }

    // ── Cae: le fallan las manos, se vence de lado y la luz se apaga. Acaba tumbado, que es como se le despieza ─
    {
        const L = 1, DOWN = 0.62, limp = (b, ...v) => ({ [b]: { rotation: keys([0, 0, 0, 0], [0.22, ...v[0], 'easeOutQuad'], [DOWN, ...v[1], 'easeInOutSine'], [DOWN + 0.1, ...v[2], 'easeOutQuad'], [L, ...v[1], 'easeInOutSine']) } });
        add('death', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.22, 0, -1, 0, 'easeOutQuad'], [DOWN, 6, 4.4, 0, 'easeInQuad'], [DOWN + 0.1, 6.6, 5, 0, 'easeOutQuad'], [DOWN + 0.2, 6.6, 4.4, 0, 'easeInQuad'], [L, 6.6, 4.4, 0]), rotation: keys([0, 0, 0, 0], [0.22, 0, 0, 10, 'easeOutQuad'], [DOWN, 0, 0, 90, 'easeInQuad'], [DOWN + 0.1, 0, 0, 86, 'easeOutQuad'], [DOWN + 0.2, 0, 0, 90, 'easeInQuad'], [L, 0, 0, 90]) },
            body: { rotation: keys([0, 0, 0, 0], [0.22, -10, 0, 0, 'easeOutQuad'], [DOWN, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...face([0, 0, 0, 0, 0, 0, 0], [0.18, -10, -14, 10, 26, 0, 10, 'easeOutQuad'], [DOWN - 0.1, 8, 6, -8, 18, 0, 0, 'easeInOutSine'], [DOWN + 0.06, 10, 8, -4, 12, 10, 0, 'easeInQuad'], [L, 10, 8, -6, 10, 6, 0, 'easeOutQuad']),
            ...Object.assign({}, ...SIDES.map((s, i) => ({
                ...limp(`front_${s}_leg`, [-22 - i * 10, 0, 0], [26 - i * 30, 0, 0], [34 - i * 30, 0, 0]), ...limp(`front_${s}_shin`, [-44, 0, 0], [-34 - i * 16, 0, 0], [-26 - i * 16, 0, 0]), ...limp(`front_${s}_hoof`, [20, 0, 0], [-30, 0, 0], [-24, 0, 0]),
                ...limp(`back_${s}_leg`, [10, 0, 0], [22 - i * 26, 0, 0], [30 - i * 26, 0, 0]), ...limp(`back_${s}_shin`, [-16, 0, 0], [-18, 0, 0], [-12, 0, 0]), ...limp(`back_${s}_hoof`, [0, 0, 0], [-26, 0, 0], [-20, 0, 0]),
            }))),
            ...ears([0, 0], [0.2, 30, 'easeOutQuad'], [L, 24, 'easeInOutSine']), ...hackles([0, 0], [0.2, 0.6, 'easeOutQuad'], [DOWN, 0, 'easeInOutSine'], [L, -0.2, 'easeInOutSine']),
            ...heart([0, 1], [0.12, 1.8, 'easeOutQuad'], [0.3, 0.8, 'easeInOutSine'], [0.44, 1.2], [L - 0.1, 0.18, 'easeInOutSine'], [L, 0.18]), eyes: { scale: keys([0, 1, 1, 1], [DOWN, 1, 1, 1], [L - 0.08, 1, 0.05, 0.6, 'easeInQuad'], [L, 1, 0.05, 0.6]) },
            ...ribs([0, 0], [0.2, 6, 'easeOutQuad'], [DOWN, 0, 'easeInOutSine'], [L, -3, 'easeInOutSine']), ...tailTo([0, 0], [0.22, 20, 8, 'easeOutQuad'], [DOWN, 18, -4, 'easeInOutSine'], [L - 0.1, 8, 6, 'easeOutQuad']),
            wisp_1: { scale: keys([0, 1, 1, 1], [DOWN, 1, 1, 1], [L, 0.6, 0.3, 0.4, 'easeInOutSine']) },
        });
    }
    A.done();
};
