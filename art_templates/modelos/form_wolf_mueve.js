// Cómo se mueve el lobo que lleva a alguien: seguro y sin sacudirlo, pero con mal genio. Vigila a un lado y a otro, y de vez en cuando baja la cabeza y gruñe; corre a zancadas largas con el
// lomo casi llano, que para eso lleva a una persona encima. GAIT, los bloques que avanza en cada vuelta: a otro paso se acelera o se frena la animación, y los pies no patinan.
//
// «leap» se queda en su última postura, con las manos por delante: un salto de tres bloques dura más que el gesto, y así cae con ella hasta «land».
// «sniff» es agachado y quieto; «sniff_walk», agachado y andando. Los párpados y las cejas no hace falta ponerlos en todas: de pie ya están en su sitio.
'use strict';
const { wave } = require('./taller');
const { keys, ramp } = require('./gestos');
const WALK = { length: 1.05, part: 0.62, stride: 14 }, RUN = { length: 0.5, part: 0.24, stride: 19 }, TRACK = { length: 1.3, part: 0.66, stride: 9 };
const far = g => Math.round(g.stride / g.part / 16 * 100) / 100, GAIT = { walk: far(WALK), run: far(RUN), sniff_walk: far(TRACK) };

module.exports = m => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'], STILL = () => ({ y: 0, z: 0 });
    const base = require('./cuatro_patas')(m, {
        size: 1, tailUp: -1, toe: 10, flick: 24, nail: 4,
        idle: { length: 6, breath: 1.3, look: 0, tail: 0 },
        walk: { ...WALK, lift: [3.4, 2.8], low: 1.2, bob: 0.35, roll: 1, sway: 1.6, nod: 0.5, tail: 0 },
        run: { ...RUN, lift: [6, 5], bend: 1.3, bob: 1.3, pitch: 3.4, low: 2.2, tail: 0, reach: -1.5 },
    });
    const { legs, add, airborne } = base, { set, face, ears, hackles, sway, tailTo, planted } = require('./gestos4')(base)({ tail: 4, mane: 3 });
    // Los párpados: [t, lo cerrados (0 a 1), curva]. Un parpadeo son dos décimas
    const lids = (...list) => Object.fromEntries(SIDES.map(s => [`${s}_lid`, { position: list.map(([t, k, e]) => [t, [0, -2.4 * k, 0], e]) }]));
    const blink = (...at) => at.flatMap(([t, slow = 1]) => [[t, 0], [t + 0.07 * slow, 1, 'easeOutQuad'], [t + 0.11 * slow, 1], [t + 0.2 * slow, 0, 'easeInOutSine']]);
    const lock = (L, amp, turns, lean = 0) => ({ forelock: { rotation: wave(L, [amp, 0, amp * 0.6], { turns, phase: 0.3, base: [lean, 0, 0] }) } });
    // La cola de un perro contento: barre de lado a lado, y cada tramo llega después que el de antes
    const wag = (L, turns, amp, up = 0) => Object.fromEntries([1, 2, 3, 4].map(i => [`tail_${i}`, { rotation: wave(L, [amp * 0.08, amp * (0.45 + i * 0.2), 0], { turns, phase: i * 0.11, base: [i === 1 ? -up : up * 0.1, 0, 0] }) }]));

    // ── En reposo: vigila a un lado, se vuelve, baja la cabeza y gruñe con el pelo de punta. La cola, despacio ─
    const growl = [3.45, 3.6, 3.75, 3.9, 4.05, 4.2, 4.35].map((t, i) => [t, -17, -9, 17 + (i % 2 ? 1 : -0.6), 9 + (i % 2 ? 4 : 0), i % 2 ? -7 : -9, 0, 'easeInOutSine']); // le tiembla el labio
    set('idle', {
        ...face([0, 0, 0, 0, 0, 0, 0], [0.7, 1, 1, 0, 0, 0, 0, 'easeInOutSine'], [1.1, -4, -2, 4, 0, 30, 2, 'easeInOutCubic'], [2.1, -4, -2, 5, 0, 33, 3], [2.55, -2, -1, 3, 0, -6, 0, 'easeInOutCubic'], [3, -3, -2, 4, 0, -9, 0, 'easeInOutSine'], ...growl,
            [4.8, -2, -1, 2, 2, -3, 0, 'easeInOutSine'], [5.1, 2, 1, -2, 8, 0, 0, 'easeOutQuad'], [5.5, 0, 0, 1, 0, 0, 0, 'easeInOutSine'], [6, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
        right_ear: { rotation: keys([0, 0, 0, 0], [0.95, 0, 0, 0], [1.05, -14, -18, 0, 'easeOutQuad'], [2.1, -12, -16, 0], [2.5, 0, 0, 0, 'easeInOutSine'], [3.1, 0, 0, 0], [3.4, 40, 0, -10, 'easeOutQuad'], [4.4, 40, 0, -10], [4.9, 0, 0, 0, 'easeInOutSine'], [6, 0, 0, 0]) },
        left_ear: { rotation: keys([0, 0, 0, 0], [0.5, 0, 0, 0], [0.57, 18, 14, 0, 'easeOutQuad'], [0.7, -4, -6, 0, 'easeInOutSine'], [0.82, 0, 0, 0, 'easeInOutSine'], [3.15, 0, 0, 0], [3.45, 40, 0, 10, 'easeOutQuad'], [4.4, 40, 0, 10], [4.85, 0, 0, 0, 'easeInOutSine'], [6, 0, 0, 0]) },
        ...hackles([0, 0], [3, 0], [3.45, 0.9, 'easeOutQuad'], [4.4, 0.8], [5, 0, 'easeInOutSine'], [6, 0]),
        ...lids([0, 0], ...blink([0.3], [2.3]), [3.2, 0], [3.45, 0.38, 'easeOutQuad'], [4.4, 0.38], [4.8, 0, 'easeInOutSine'], [6, 0]), ...wag(6, 2, 9), ...lock(6, 3, 3),
    });
    // ── Andando: los hombros ruedan y la cabeza apenas se mueve ──────────────
    set('walk', {
        ...face([0, -5, -3, 7, 0, 0, 0], [WALK.length / 4, -7, -4, 10, 2, 2, 0, 'easeInOutSine'], [WALK.length / 2, -5, -3, 7, 0, 0, 0, 'easeInOutSine'], [WALK.length * 3 / 4, -7, -4, 10, 2, -2, 0, 'easeInOutSine'], [WALK.length, -5, -3, 7, 0, 0, 0, 'easeInOutSine']),
        ...ears([0, 2], [WALK.length / 4, 9, 'easeInOutSine'], [WALK.length / 2, 2, 'easeInOutSine'], [WALK.length * 3 / 4, 9, 'easeInOutSine'], [WALK.length, 2, 'easeInOutSine']), ...wag(WALK.length, 1, 12, 4), ...lock(WALK.length, 5, 2),
    });
    // ── Corriendo: el cuello tendido, las orejas atrás y la cola de timón ─────
    {
        const L = RUN.length;
        set('run', {
            neck: { rotation: wave(L, [4, 0, 0], { phase: 0.45, base: [-24, 0, 0] }) }, neck_top: { rotation: wave(L, [3, 0, 0], { phase: 0.55, base: [-10, 0, 0] }) }, head: { rotation: wave(L, [-5, 0, 0], { phase: 0.5, base: [30, 0, 0] }) }, jaw: { rotation: wave(L, [3, 0, 0], { base: [-13, 0, 0] }) },
            ...Object.fromEntries(SIDES.map((s, i) => [`${s}_ear`, { rotation: wave(L, [6, 0, 0], { phase: 0.3 + i * 0.05, base: [46, 0, 0] }) }])),
            ...Object.fromEntries([1, 2, 3, 4].map(i => [`tail_${i}`, { rotation: wave(L, [6 + i * 2, 3, 0], { phase: i * 0.14, base: [[34, 16, 8, 2][i - 1], 0, 0] }) }])),
            ...lids([0, 0.3], [L, 0.3]), ...lock(L, 12, 1, 34),
        });
    }
    // ── Olfateando: el pecho abajo, el morro a ras de suelo de un lado a otro y, de pronto, lo encuentra ─
    // nose: la cabeza con el morro a un dedo del suelo, mirando a un lado (en grados)
    const nose = (t, turn, up = 0, e = 'easeInOutSine') => [t, -61 + up, -24 + up * 0.5, 35 + up * 0.4, 0, turn, 0, e];
    const FLAT = -0.9; // con el cuello abajo, la crin se tumba: si no, se abre como un abanico
    const sniffs = (L, n) => ({ jaw: { rotation: Array.from({ length: n * 2 + 1 }, (_, i) => [L * i / (n * 2), [i % 2 ? -5 : 0, 0, 0], i ? 'easeInOutSine' : undefined]) } });
    {
        const L = 3, body = {
            body: { position: wave(L, [0, 0.25, 0], { turns: 3, base: [0, -2.4, 0] }), rotation: [[0, [-9, 0, 0]], [L, [-9, 0, 0]]] },
            chest: { rotation: wave(L, [0, 4, 0], { base: [-5, 0, 0] }) }, hips: { rotation: [[0, [7, 0, 0]], [L, [7, 0, 0]]] },
        };
        add('sniff', L, true, {
            ...body, ...planted(L, body, ...ALL), ...face([0, ...nose(0, 0).slice(1, 7)], nose(0.5, 24), nose(0.66, 22, 4), nose(0.8, 26), nose(1.3, -4, 3), nose(1.8, -26), nose(1.96, -24, 4), nose(2.1, -28), nose(2.5, -12, 2), nose(L, 0)), ...sniffs(L, 12), ...hackles([0, FLAT], [L, FLAT]),
            right_ear: { rotation: keys([0, -6, 8, 0], [0.9, -6, 8, 0], [1, 12, -14, 0, 'easeOutQuad'], [1.2, -6, 8, 0, 'easeInOutSine'], [L, -6, 8, 0]) }, left_ear: { rotation: keys([0, -6, -8, 0], [2.2, -6, -8, 0], [2.3, 12, 14, 0, 'easeOutQuad'], [2.5, -6, -8, 0, 'easeInOutSine'], [L, -6, -8, 0]) },
            ...wag(L, 2, 10, -16), ...lids([0, 0.25], [L, 0.25]), ...lock(L, 4, 2, -16),
        });
    }
    {
        const { length: L, part, stride } = TRACK, W = STEP => t => {
            const u = ((t / L + STEP) % 1 + 1) % 1;
            if (u < part) return { z: stride * (u / part - 0.5), y: 0, toe: 0 };
            const f = (u - part) / (1 - part), e = f * f * (3 - 2 * f); return { z: stride * (0.5 - e), y: 2.6 * Math.sin(Math.PI * f) ** 0.9, toe: -16 * Math.sin(Math.PI * f) };
        };
        const body = {
            body: { position: wave(L, [0, 0.3, 0], { turns: 2, base: [0, -2.6, 0] }), rotation: [[0, [-9, 0, 0]], [L, [-9, 0, 0]]] },
            chest: { rotation: wave(L, [0, 2, 0], { base: [-5, 0, 0] }) }, hips: { rotation: wave(L, [0, -2, 0], { phase: 0.1, base: [7, 0, 0] }) },
        }, off = { back_right: 0, front_right: 0.75, back_left: 0.5, front_left: 0.25 };
        add('sniff_walk', L, true, {
            ...body, ...Object.assign({}, ...ALL.map(a => legs.solve(a, L, L / 32, body, W(off[a])))), ...face([0, ...nose(0, 0).slice(1, 7)], nose(L / 4, 16), nose(L / 2, 0, 2), nose(L * 3 / 4, -16), nose(L, 0)), ...sniffs(L, 5), ...hackles([0, FLAT], [L, FLAT]),
            ...ears([0, -4], [L / 2, 4, 'easeInOutSine'], [L, -4, 'easeInOutSine']), ...wag(L, 1, 10, -16), ...lids([0, 0.25], [L, 0.25]), ...lock(L, 4, 1, -16),
        });
    }
    // ── El salto: se hunde un suspiro, empuja con las de atrás, se estira entero y saca las manos para caer ─
    const FALL = { body: [0, 0.6, 0], tilt: -9, chest: -4, hips: 8, neck: [-6, -4, 14, 4, 0, 0], ears: 22, tail: 46 };
    const DOWN = { front: [[42, 0, 0], [-26, 0, 0], [-6, 0, 0]], back: [[-30, 0, 0], [26, 0, 0], [-22, 0, 0], [-20, 0, 0]] }; // los brazos y las piernas, a punto de pisar
    const limb = (side, leg, ...tracks) => Object.fromEntries((leg === 'front' ? ['leg', 'shin', 'hoof'] : ['leg', 'shin', 'foot', 'hoof']).map((b, i) => [b, tracks[i]]));
    {
        const L = 0.7, UP = 0.14, body = {
            body: { position: keys([0, 0, 0, 0], [0.08, 0, -3.6, 2, 'easeOutQuad'], [UP, 0, -2, 0, 'easeInQuad'], [0.3, 0, 1.6, -1.6, 'easeOutQuad'], [L, ...FALL.body, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.08, 3, 0, 0, 'easeOutQuad'], [0.24, 24, 0, 0, 'easeOutQuad'], [0.44, 6, 0, 0, 'easeInOutSine'], [L, FALL.tilt, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [0.08, -5, 0, 0, 'easeOutQuad'], [0.28, 7, 0, 0, 'easeOutQuad'], [L, FALL.chest, 0, 0, 'easeInOutSine']) }, hips: { rotation: keys([0, 0, 0, 0], [0.08, 9, 0, 0, 'easeOutQuad'], [0.24, -10, 0, 0, 'easeOutQuad'], [0.5, 10, 0, 0, 'easeInOutSine'], [L, FALL.hips, 0, 0, 'easeInOutSine']) },
        }, feet = {};
        for (const [i, s] of SIDES.entries()) {
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, STILL, { weight: t => ramp(t, 0.07, 0.15), bones: limb(s, 'front',
                keys([0, 20, 0, 0], [0.2, 46 - i * 6, 0, 0, 'easeOutQuad'], [0.36, 62 - i * 8, 0, 0, 'easeInOutSine'], [L, DOWN.front[0][0] - i * 5, 0, 0, 'easeInOutSine']),
                keys([0, -60, 0, 0], [0.2, -96 + i * 10, 0, 0, 'easeOutQuad'], [0.4, -76 + i * 10, 0, 0, 'easeInOutSine'], [L, DOWN.front[1][0] - i * 6, 0, 0, 'easeInOutSine']), keys([0, -30, 0, 0], [0.3, -36, 0, 0], [L, ...DOWN.front[2], 'easeInOutSine'])) }));
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, STILL, { weight: t => ramp(t, UP, UP + 0.08), bones: limb(s, 'back',
                keys([0, -56 + i * 6, 0, 0], [0.26, -62 + i * 6, 0, 0], [0.5, 4 - i * 6, 0, 0, 'easeInOutSine'], [L, DOWN.back[0][0] + 20 - i * 6, 0, 0, 'easeInOutSine']), keys([0, 12, 0, 0], [0.26, 10, 0, 0], [0.5, -30, 0, 0, 'easeInOutSine'], [L, -14, 0, 0, 'easeInOutSine']),
                keys([0, -10, 0, 0], [0.26, -14, 0, 0], [0.5, 30, 0, 0, 'easeInOutSine'], [L, 16, 0, 0, 'easeInOutSine']), keys([0, -44, 0, 0], [0.3, -50, 0, 0], [0.5, -16, 0, 0, 'easeInOutSine'], [L, -20, 0, 0, 'easeInOutSine'])) }));
        }
        add('leap', L, 'hold', {
            ...body, ...feet, ...face([0, 0, 0, 0, 0, 0, 0], [0.08, -14, -8, 12, 0, 0, 0, 'easeOutQuad'], [0.24, 4, 2, -8, 12, 0, 0, 'easeOutQuad'], [0.46, -12, -6, 14, 8, 0, 0, 'easeInOutSine'], [L, ...FALL.neck, 'easeInOutSine']),
            ...ears([0, 0], [0.1, 30, 'easeOutQuad'], [0.26, 50, 'easeOutQuad'], [L, FALL.ears, 'easeInOutSine']), ...hackles([0, 0], [0.24, -0.4, 'easeOutQuad'], [0.5, 0.3, 'easeInOutSine'], [L, 0.5, 'easeInOutSine']),
            ...tailTo([0, 0], [0.1, -14, 0, 'easeOutQuad'], [0.28, -40, 0, 'easeOutQuad'], [0.56, 20, 0, 'easeInOutSine'], [L - 0.06, FALL.tail - 20, 0, 'easeInOutSine']), forelock: { rotation: keys([0, 0, 0, 0], [0.24, 30, 0, 0, 'easeOutQuad'], [L, -14, 0, 0, 'easeInOutSine']) },
        });
    }
    // ── Caer: las manos, los pies, el cuerpo se hunde hasta casi sentarse y sube blando: va alguien encima ─
    {
        const L = 0.4, body = {
            body: { position: keys([0, ...FALL.body], [0.05, 0, -2.4, -0.6, 'easeOutQuad'], [0.14, 0, -5, 0.6, 'easeOutQuad'], [0.3, 0, 0.5, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, FALL.tilt, 0, 0], [0.06, -8, 0, 0, 'easeOutQuad'], [0.15, 3, 0, 0, 'easeInOutSine'], [0.3, -1, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, FALL.chest, 0, 0], [0.08, -7, 0, 0, 'easeOutQuad'], [0.3, 1, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, hips: { rotation: keys([0, FALL.hips, 0, 0], [0.15, 9, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, feet = {};
        for (const [i, s] of SIDES.entries()) {
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, t => ({ y: 0, z: -2.4 * (1 - ramp(t, 0.2, 0.36)) }), { weight: t => 1 - ramp(t, 0.01, 0.05), bones: limb(s, 'front', ...DOWN.front.map(([a], k) => keys([0, a - i * [5, 6, 0][k], 0, 0]))) }));
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, STILL, { weight: t => 1 - ramp(t, 0.03, 0.1), bones: limb(s, 'back', keys([0, DOWN.back[0][0] + 20 - i * 6, 0, 0]), keys([0, -14, 0, 0]), keys([0, 16, 0, 0]), keys([0, -20, 0, 0])) }));
        }
        add('land', L, false, {
            ...body, ...feet, ...face([0, ...FALL.neck], [0.07, -20, -10, 24, 2, 0, 0, 'easeOutQuad'], [0.16, -24, -12, 26, 0, 0, 0, 'easeOutQuad'], [0.32, 4, 2, -3, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, FALL.ears], [0.1, -16, 'easeOutQuad'], [0.26, 12, 'easeInOutSine'], [L, 0, 'easeInOutSine']), ...hackles([0, 0.5], [0.12, -0.5, 'easeOutQuad'], [L, 0, 'easeInOutSine']), ...lids([0, 0], [0.08, 0.8, 'easeOutQuad'], [0.2, 0.8], [0.32, 0, 'easeInOutSine'], [L, 0]),
            ...Object.fromEntries([1, 2, 3, 4].map(i => [`tail_${i}`, { rotation: keys([0, i === 1 ? 20 - FALL.tail : (FALL.tail - 20) * 0.08, 0, 0], [0.08 + i * 0.02, i === 1 ? -34 : -8, 0, 0, 'easeOutQuad'], [0.24 + i * 0.02, i === 1 ? 12 : 6, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }])),
            forelock: { rotation: keys([0, -14, 0, 0], [0.12, 22, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }
    // ── Aullar: coge aire con la cabeza baja, la echa atrás hasta mirar al cielo y lo suelta; al final, la baja despacio ─
    {
        const L = 1.5, body = {
            body: { position: keys([0, 0, 0, 0], [0.24, 0, -2, 0.6, 'easeInOutSine'], [0.5, 0, 0.3, 1.2, 'easeOutBack'], [1.05, 0, 0.1, 1.2], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.24, -5, 0, 0, 'easeInOutSine'], [0.5, 8, 0, 0, 'easeOutBack'], [1.05, 8, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [0.24, -4, 0, 0, 'easeInOutSine'], [0.5, 7, 0, 0, 'easeOutBack'], [1.05, 6, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) }, hips: { rotation: keys([0, 0, 0, 0], [0.5, -6, 0, 0, 'easeInOutSine'], [1.05, -6, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const high = [0.56, 0.64, 0.72, 0.8, 0.88, 0.96, 1.04].map((t, i) => [t, 9, 12, 27 + (i % 2 ? 2 : -1), 24 + (i % 2 ? 4 : 0), 0, 0, 'easeInOutSine']); // le tiembla
        add('howl', L, false, {
            ...body, ...planted(L, body, ...ALL), ...face([0, 0, 0, 0, 0, 0, 0], [0.24, -26, -14, 8, 4, 0, 0, 'easeInOutSine'], [0.3, -27, -14, 8, 4, 0, 0], [0.5, 10, 13, 30, 20, 0, 0, 'easeOutBack'], ...high, [1.24, 6, 4, 8, 4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 0], [0.24, 12, 'easeInOutSine'], [0.48, 58, 'easeOutQuad'], [1.05, 56], [1.3, -6, 'easeInOutSine'], [L, 0, 'easeInOutSine']), ...hackles([0, 0], [0.24, 0.3, 'easeInOutSine'], [0.5, -0.7, 'easeOutBack'], [1.05, -0.6], [L, 0, 'easeInOutSine']),
            ...lids([0, 0], [0.26, 0.5, 'easeInOutSine'], [0.5, 1, 'easeOutQuad'], [1.1, 1], [1.34, 0, 'easeInOutSine'], [L, 0]), ...tailTo([0, 0], [0.26, -12, 0, 'easeInOutSine'], [0.52, 16, 8, 'easeOutBack'], [0.8, 18, -8, 'easeInOutSine'], [1.05, 16, 6, 'easeInOutSine'], [L - 0.08, 0, 0, 'easeInOutSine']),
            forelock: { rotation: keys([0, 0, 0, 0], [0.24, -12, 0, 0, 'easeInOutSine'], [0.52, 26, 0, 0, 'easeOutBack'], [1.05, 24, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }
    for (const n of ['attack', 'cast', 'rush_wind', 'rush', 'fuse', 'death']) delete m.animations[n];
};
module.exports.GAIT = GAIT;
