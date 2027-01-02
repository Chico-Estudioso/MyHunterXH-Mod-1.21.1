// Cómo se mueve el tigre de tinta: bajo y de hombros, como quien ya ha elegido. Nace de un solo brochazo que se hincha, y se va como se va la tinta cuando llueve: se ablanda y se corre.
'use strict';
const { wave } = require('./taller'), { keys, ramp } = require('./gestos'), F = require('./flauta'), { drips } = require('./tinta');
module.exports = m => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'], STILL = () => ({ y: 0, z: 0 });
    const base = require('./cuatro_patas')(m, {
        size: 0.9, tailUp: -1, toe: 8, flick: 20, nail: 3.4, mane: [],
        idle: { length: 4, breath: 1.3, look: 0, tail: 0 },
        walk: { length: 0.9, part: 0.64, stride: 11, lift: [2.6, 2.2], low: 1.4, bob: 0.3, roll: 1.8, sway: 3, nod: 0.3, tail: 0 },
        run: { length: 0.44, part: 0.3, stride: 17, lift: [4.6, 4], bend: 2, bob: 1.9, pitch: 7, low: 1.4, tail: 0, reach: -2 },
    });
    F.rest(m);
    const { add, legs, airborne } = base, { sample, ease } = F.moves(m), { set, face, ears, planted } = require('./gestos4')(base)({ tail: 6, mane: 0 });
    const N = [1, 2, 3, 4, 5, 6];
    // La cola: una ola lenta con el golpe de la punta. up: lo que la levanta, en grados, repartido
    const tail = (L, amp, turns, up = 0, flick = 0) => Object.fromEntries(N.map(i => [`tail_${i}`, { rotation: wave(L, [amp * 0.4, amp * (0.3 + i * 0.16) + (i > 4 ? flick : 0), 0], { turns, phase: i * 0.1, base: [-up / 6, 0, 0] }) }]));
    const tailTo = (...list) => Object.fromEntries(N.map(i => [`tail_${i}`, { rotation: list.map(([t, up, side = 0, e]) => [F.r3(t ? Math.min(list[list.length - 1][0], t + (i - 1) * 0.015) : 0), [-up / 6, side * (0.5 + i * 0.15), 0], e]) }]));

    // ── Esperando: respira hondo, baja la cabeza y enseña los dientes un momento ─
    set('idle', {
        ...face([0, 0, 0, 0, 0, 0, 0], [0.8, 2, 1, -1, 0, 0, 0, 'easeInOutSine'], [1.3, -4, -2, 5, 0, 22, 3, 'easeInOutCubic'], [2, -4, -2, 5, 0, 24, 3], [2.4, -12, -6, 14, 0, 0, 0, 'easeInOutSine'], [2.7, -14, -6, 15, -16, 0, 0, 'easeOutQuad'], [3.1, -14, -6, 14, -13, 0, 0], [3.5, -4, -2, 4, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
        ...ears([0, 0], [1.1, 0], [1.2, -14, 'easeOutQuad'], [2, -8], [2.6, 34, 'easeOutQuad'], [3.1, 32], [3.6, 0, 'easeInOutSine'], [4, 0]), ...tail(4, 9, 2, 0, 9), ...drips(4, 3),
    });
    set('walk', { ...face([0, -7, -4, 11, 0, 0, 0], [0.225, -9, -5, 14, 0, 3, 0, 'easeInOutSine'], [0.45, -7, -4, 11, 0, 0, 0, 'easeInOutSine'], [0.675, -9, -5, 14, 0, -3, 0, 'easeInOutSine'], [0.9, -7, -4, 11, 0, 0, 0, 'easeInOutSine']), ...ears([0, 12], [0.9, 12]), ...tail(0.9, 10, 1, -14), ...drips(0.9, 3, 1) });
    set('run', { ...face([0, -10, -6, 16, -6, 0, 0], [0.22, -2, -2, 6, -12, 0, 0, 'easeInOutSine'], [0.44, -10, -6, 16, -6, 0, 0, 'easeInOutSine']), ...ears([0, 44], [0.44, 44]), ...tail(0.44, 12, 1, -40), ...drips(0.44, 3, 1.4) });

    // ── El salto: se estira entero, con las manos por delante y las uñas fuera. Aguanta hasta que cae ─
    const FLY = { front: { leg: [62, 0, 0], shin: [-14, 0, 0], hoof: [26, 0, 0] }, back: { leg: [-58, 0, 0], shin: [44, 0, 0], foot: [-34, 0, 0], hoof: [-30, 0, 0] } };
    const fly = (L, from, to) => Object.assign({}, ...ALL.map((p, n) => Object.fromEntries(Object.entries(FLY[p.split('_')[0]]).map(([b, v]) => [`${p}_${b}`, { rotation: keys([0, 0, 0, 0], [from, 0, 0, 0], [to + n * 0.015, v[0] - (n % 2) * 7, v[1], v[2], 'easeOutQuad'], [L, v[0] - (n % 2) * 7, v[1], v[2]]) }]))));
    {
        const L = 0.5;
        add('leap', L, 'hold', {
            body: { position: keys([0, 0, -1.4, 1], [0.16, 0, 0.6, -1, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 6, 0, 0], [0.14, 20, 0, 0, 'easeOutQuad'], [L, -6, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, -6, 0, 0], [0.2, 9, 0, 0, 'easeOutQuad'], [L, 6, 0, 0]) }, hips: { rotation: keys([0, 12, 0, 0], [0.2, -10, 0, 0, 'easeOutQuad'], [L, -6, 0, 0]) },
            ...fly(L, 0, 0.16), ...face([0, -14, -6, 12, 0, 0, 0], [0.16, 10, 6, -12, -26, 0, 0, 'easeOutQuad'], [L, 4, 2, -4, -30, 0, 0]), ...ears([0, 20], [0.12, 46, 'easeOutQuad'], [L, 46]), ...tailTo([0, 10], [0.2, -70, 0, 'easeOutQuad'], [L, -50, 0, 'easeInOutSine']), ...drips(L, 3, 2),
        });
    }
    // ── El zarpazo: pega en el mismo momento en que llega; lo que se ve después es la mano que sigue de largo y el trazo que deja ─
    {
        const L = 0.7, body = { body: { position: keys([0, 0, 0.6, -1], [0.09, 0, 1.4, -4, 'easeOutQuad'], [0.24, 0, 0.3, -3, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 8, 10, 0], [0.09, 12, -14, 8, 'easeOutQuad'], [0.26, -4, -20, 4, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) } };
        add('attack', L, false, {
            ...body, ...planted(L, body, 'back_right', 'back_left', 'front_left'),
            ...airborne('front_right', L, 0.02, body, STILL, { weight: t => 1 - ease(ramp(t, 0.34, 0.5)), bones: { leg: keys([0, 88, -30, -34], [0.09, 74, 34, 24, 'easeOutQuad'], [0.22, 40, 46, 30, 'easeOutQuad'], [0.5, 0, 0, 0, 'easeInOutSine']), shin: keys([0, -52, 0, 0], [0.09, -8, 0, 0, 'easeOutQuad'], [0.5, 0, 0, 0, 'easeInOutSine']), hoof: keys([0, 34, 0, 0], [0.09, 20, 0, 0, 'easeOutQuad'], [0.5, 0, 0, 0, 'easeInOutSine']) } }),
            ...face([0, 4, 2, -6, -26, 14, 0], [0.09, -6, -4, 4, -32, -10, -6, 'easeOutQuad'], [0.3, -10, -6, 10, -16, -12, -4, 'easeInOutSine'], [0.5, -4, -2, 4, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 46], [0.3, 46], [L, 0, 'easeInOutSine']), ...tailTo([0, 20, 20], [0.14, -30, -26, 'easeOutQuad'], [0.4, 16, 10, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']), ...drips(L, 3, 3),
        });
    }
    // ── Nacer: una raya en el aire, plana y larga; se hincha, cae de pie y se sacude lo que le sobra ─
    {
        const L = 1.1, LAND = 0.5, bob = [[LAND, 1]], body = { body: { position: sample(L, t => [0, t < LAND ? 0 : -2.6 * Math.exp(-(t - LAND) * 9) * Math.cos((t - LAND) * 12), 0], 0.04), rotation: sample(L, t => { const k = ramp(t, 0.66, 0.74) * (1 - ramp(t, 0.9, 1.06)); return [0, 0, 9 * k * Math.sin((t - 0.66) * 52)]; }, 0.3) } };
        const soft = t => ease(ramp(t, 0.16, 0.44));
        add('born', L, false, {
            ...body, ...Object.assign({}, ...ALL.map(p => airborne(p, L, 0.02, body, STILL, { weight: t => 1 - ease(ramp(t, 0.34, LAND)), bones: Object.fromEntries(Object.entries(FLY[p.split('_')[0]]).map(([b, v]) => [b, keys([0, ...v])])) }))),
            root: { scale: keys([0, 0.24, 0.1, 0.3], [0.14, 0.3, 0.14, 1.5, 'easeOutQuad'], [0.34, 1.1, 1.1, 0.96, 'easeInOutSine'], [0.44, 0.97, 1, 1.02, 'easeInOutSine'], [LAND, 1, 1, 1], [L, 1, 1, 1]), position: keys([0, 0, 17, 0], [0.14, 0, 16, 0], [0.34, 0, 8, 0, 'easeInOutSine'], [LAND, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
            ...face([0, 20, 10, -10, 0, 0, 0], [0.3, 20, 10, -14, 0, 0, 0], [LAND, -12, -6, 14, 0, 0, 0, 'easeInQuad'], [0.66, -8, -4, 10, -20, 0, 0, 'easeOutQuad'], [0.72, -4, -2, 2, -24, 30, -16, 'easeInOutSine'], [0.78, -4, -2, 2, -24, -30, 16, 'easeInOutSine'], [0.84, -4, -2, 2, -20, 24, -12, 'easeInOutSine'], [0.9, -4, -2, 2, -10, -14, 8, 'easeInOutSine'], [L, 0, 0, 0, 0, 0, 0, 'easeInOutSine']),
            ...ears([0, 50], [LAND, 50], [0.7, 0, 'easeOutQuad'], [L, 0]), ...tailTo([0, -60], [0.3, -60], [LAND, 40, 0, 'easeInOutSine'], [0.72, 0, 30, 'easeInOutSine'], [0.84, 0, -30, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']), ...drips(L, 3),
        });
    }
    // ── Irse: se le aflojan las patas, la cabeza gotea hacia el suelo y todo él se aplasta hasta quedar en un charco ─
    {
        const L = 1.0, body = { body: { position: sample(L, t => [0, -4 * ease(ramp(t, 0.06, 0.5)), 0], 0.05), rotation: keys([0, 0, 0, 0], [0.5, -5, 0, 5, 'easeInOutSine'], [L, -5, 0, 5]) } };
        add('gone', L, false, {
            ...body, ...Object.assign({}, ...ALL.map((p, n) => legs.solve(p, L, 0.02, body, t => ({ y: 0, z: (n < 2 ? -3 : 3) * ease(ramp(t, 0.06, 0.5)) })))),
            root: { scale: keys([0, 1, 1, 1], [0.2, 1.03, 0.95, 1.03, 'easeInOutSine'], [0.5, 1.12, 0.66, 1.1, 'easeInOutSine'], [0.8, 1.42, 0.1, 1.34, 'easeInQuad'], [0.92, 1.3, 0.02, 1.24], [L, 0.01, 0.01, 0.01, 'easeInQuad']) },
            chest: { scale: keys([0, 1, 1, 1], [0.5, 1.1, 0.9, 1.04, 'easeInOutSine'], [L, 1.1, 0.9, 1.04]) },
            ...face([0, 0, 0, 0, 0, 0, 0], [0.14, 12, 6, -12, -24, 0, 0, 'easeOutQuad'], [0.5, -26, -14, -10, -12, 0, 8, 'easeInOutSine'], [L, -34, -18, -18, 0, 0, 10, 'easeInQuad']), ...ears([0, 0], [0.4, 60, 'easeInOutSine'], [L, 80]),
            ...tailTo([0, 0], [0.16, 24, 0, 'easeOutQuad'], [0.56, -84, 0, 'easeInOutSine'], [L, -96, 0]), ...drips(L, 3, 1),
        });
    }
};
