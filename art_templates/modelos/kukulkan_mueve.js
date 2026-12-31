// Cómo se mueve el Kukulkán: una ola que no para y que va siempre de la cabeza a la cola, así que parece que se desliza. Se enrosca y sale recto.
'use strict';
const { wave } = require('./taller');
const { both, keys } = require('./gestos');
module.exports = (m, s, REST) => {
    const NECK = [...s.names('neck', 6), 'head'], TAIL = s.names('tail', 10), TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), { mix } = s;
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
    const neck = (...k) => s.poses(NECK, -1, REST.neck, k), tail = (...k) => s.poses(TAIL, 1, REST.tail, k);
    const up = (...v) => v.map(a => Array.isArray(a) ? a : [a, 0]);
    // La corona, de -1 (pegada al cuello) a 0 (en reposo) y 1 (abierta del todo, como un sol).
    const crown = (...list) => ({
        crown_1: { rotation: keys(...list.map(([t, k, e]) => [t, -46 * k, 0, 0, e])) },
        ...both({
            right_crown_1: { rotation: keys(...list.map(([t, k, e]) => [t, -36 * k, 29 * k, 0, e])) },
            right_crown_2: { rotation: keys(...list.map(([t, k, e]) => [t, 2 * k, 46 * k, 0, e])) },
        }),
    });
    const fan = (...list) => both({ right_fan: { rotation: keys(...list.map(([t, k, e]) => [t, 0, 26 * k, 0, e])) } });
    const jaw = (...list) => ({ jaw: { rotation: keys(...list.map(([t, a, e]) => [t, -a, 0, 0, e])) } });
    const IN = [0, 0, 5.4]; // la lengua, guardada
    const lick = (L, ...at) => ({ tongue: {
        position: keys([0, ...IN], ...at.flatMap(t => [[t, ...IN], [t + 0.08, 0, 0, 0, 'easeOutQuad'], [t + 0.34, 0, 0, 0], [t + 0.42, ...IN, 'easeInQuad']]), [L, ...IN]),
        rotation: keys([0, 0, 0, 0], ...at.flatMap(t => [[t + 0.06, 0, 0, 0], [t + 0.12, 14, 0, 0], [t + 0.2, -10, 0, 0], [t + 0.28, 12, 0, 0], [t + 0.36, 0, 0, 0]]), [L, 0, 0, 0]),
    } });

    const COIL = REST.tail, NIGH = REST.neck, STRAIGHT = COIL.map((_, i) => [i < 2 ? -8 : -2, 0]);
    // Un escalón suave entre momentos: [[t, valor], …]
    const step = (list, t) => { let i = 0; while (i < list.length - 2 && t > list[i + 1][0]) i++; const [a, b] = [list[i], list[i + 1]], k = Math.max(0, Math.min(1, (t - a[0]) / (b[0] - a[0]))), e = k * k * (3 - 2 * k); return a[1] + (b[1] - a[1]) * e; };

    // ── En reposo: la rosca da vueltas sobre sí misma y la cabeza te mira de lado, como quien va a preguntarte algo ─
    {
        const L = 4, SIDE = [[0, 0], [0.9, 10], [1.5, 12], [1.75, -16], [2.5, -18], [2.7, 14], [3.3, 10], [4, 0]], TILT = [[0, 0], [1.5, 0], [1.75, 24], [2.5, 26], [2.7, -20], [3.3, -10], [4, 0]], LOW = [[0, 0], [1.5, 0], [1.75, -10], [2.5, -12], [2.72, 4], [4, 0]];
        add('idle', L, true, {
            body: { position: wave(L, [0, 0.9, 0], { turns: 2, base: [0, 0.9, 0] }), rotation: wave(L, [1.5, 3, 0], { phase: 0.1 }) },
            ...s.flow(NECK, -1, REST.neck, L, t => NIGH.map(([e, a], i) => i === 6 ? [e + step(LOW, t), step(SIDE, t), step(TILT, t)]
                : [e + 5 * sin(2 * t / L - i * 0.13) + step(LOW, t) * 0.3, a + 7 * sin(t / L - i * 0.1) + step(SIDE, t) * (i / 9)]), { each: 28 }),
            ...s.flow(TAIL, 1, REST.tail, L, t => COIL.map(([e, a], i) => [e + 5 * sin(2 * t / L - i * 0.12), a + (5 + i) * sin(t / L - i * 0.1) - 5 * sin(t / L)]), { each: 28 }),
            ...crown([0, 0], [1.5, 0.05], [1.72, 0.85, 'easeOutBack'], [2.5, 0.8], [2.9, 0, 'easeInOutSine'], [4, 0]), ...fan([0, 0], [1.6, 0], [1.8, 0.7, 'easeOutBack'], [2.6, 0, 'easeInOutSine'], [4, 0]),
            ...lick(L, 0.5, 3.1), ...jaw([0, 0], [0.5, 0], [0.56, 6], [0.9, 6], [0.96, 0], [3.1, 0], [3.16, 6], [3.5, 6], [3.56, 0], [4, 0]),
        });
    }
    // ── Andar y correr. La ola retrocede por el cuerpo a la velocidad a la que él avanza, así que cada tramo pasa por donde pasó el anterior ─
    {
        const swim = (name, L, lag, side, lift, rise, drop, more, each = 12) => {
            const path = (n, t) => sin(t / L - n * lag), base = t => [0, side * path(0, t), 0];
            add(name, L, true, {
                body: { rotation: Array.from({ length: each + 1 }, (_, i) => [Math.round(L * i / each * 1e4) / 1e4, [0, Math.round(side * path(0, L * (i % each) / each) * 100) / 100, 0]]), position: wave(L, [0, 0.8, 0], { phase: 0.2, base: [0, 0.8, 0] }) },
                ...s.flow(NECK, -1, REST.neck, L, t => rise.map((e, i) => i === 6 ? [e, 0] : [e + lift * 0.7 * sin(t / L + (i + 1) * lag + 0.25), -side * (1 - i * 0.12) * path(-(i + 1), t)]), { base, each }),
                ...s.flow(TAIL, 1, REST.tail, L, t => COIL.map((_, i) => [(drop[i] || 0) + lift * sin(t / L - (i + 1) * lag + 0.25), side * (1 + i * 0.05) * path(i + 1, t)]), { base, each }),
                ...more,
            });
        };
        swim('walk', 1.6, 0.16, 30, 8, [6, 34, 66, 68, 36, 6, -4], [-26, -12, -4], { ...crown([0, -0.1], [0.8, 0.1, 'easeInOutSine'], [1.6, -0.1, 'easeInOutSine']), ...lick(1.6, 0.5), ...fan([0, 0], [1.6, 0]) });
        swim('run', 0.52, 0.1, 17, 13, [2, 10, 20, 18, 8, 0, -2], [-6, 0, 2], { ...crown([0, -0.7], [0.26, -0.55, 'easeInOutSine'], [0.52, -0.7, 'easeInOutSine']), ...fan([0, -0.6], [0.52, -0.6]), tongue: { position: keys([0, ...IN]) } });
    }
    // ── Atacar: se aprieta como un muelle y abre la corona (aviso); sale recto como una lanza y vuelve a su rosca ─
    {
        const L = 1, WIND = up(22, 74, 128, 134, 62, -6, -14), MORE = up(18, 76, 138, 144, 66, -8, -16), HIT = up(4, 5, 6, 4, 1, -2, -2);
        const TIGHT = COIL.map(([e, a], i) => [e * 0.6, a + i * 5]);
        add('attack', L, false, {
            body: { position: keys([0, 0, 0, 0], [0.24, 0, -1.4, 5, 'easeInOutSine'], [0.33, 0, -1.8, 6], [0.42, 0, 1.5, 3, 'easeInQuad'], [0.56, 0, 1.5, 4], [L, 0, 0, 0, 'easeInOutSine']) },
            ...neck([0, NIGH], [0.24, WIND, 'easeInOutSine'], [0.33, MORE], [0.42, HIT, 'easeInQuad'], [0.48, HIT.map(([e], i) => [e, i * 3]), 'easeInOutSine'], [0.55, HIT.map(([e], i) => [e, -i * 3]), 'easeInOutSine'], [0.62, HIT.map(([e], i) => [e + i, 0]), 'easeInOutSine'], [L, NIGH, 'easeInOutSine']),
            ...tail([0, COIL], [0.24, TIGHT, 'easeInOutSine'], [0.33, TIGHT], [0.43, mix(COIL, STRAIGHT, 0.8), 'easeInQuad'], [0.6, mix(COIL, STRAIGHT, 0.72), 'easeInOutSine'], [L, COIL, 'easeInOutSine']),
            ...jaw([0, 0], [0.24, 14, 'easeInOutSine'], [0.34, 44, 'easeOutQuad'], [0.41, 40], [0.45, 0, 'easeInQuad'], [L, 0]), tongue: { position: keys([0, ...IN]) },
            ...crown([0, 0], [0.24, 1, 'easeOutBack'], [0.34, 1.05], [0.42, -0.8, 'easeInQuad'], [0.62, -0.5], [L, 0, 'easeInOutSine']), ...fan([0, 0], [0.28, 0.8, 'easeOutQuad'], [0.42, -0.6, 'easeInQuad'], [L, 0, 'easeInOutSine']),
        });
    }
    // ── Lanzar: esconde la cabeza en la rosca (aviso) y sale hacia arriba girando como un remolino ─
    {
        const L = 1.4, HIT = 0.62, BALL = [[-6, 0], [6, 34], [24, 72], [22, 112], [6, 152], [-8, 190], [-14, 220]], TOP = up(62, 84, 90, 88, 66, 30, 22), WIDE = COIL.map(([e, a], i) => [i ? -6 : -34, a * 0.86]);
        add('cast', L, false, {
            body: { position: keys([0, 0, 0, 0], [0.36, 0, -1, 0, 'easeInOutSine'], [0.48, 0, -1.6, 0], [HIT, 0, 7, 0, 'easeOutQuad'], [1.02, 0, 6, 0], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.36, 0, 24, 0, 'easeInOutSine'], [0.48, 0, 30, 0], [HIT, 0, -180, 0, 'easeInQuad'], [0.96, 0, -600, 0], [1.34, 0, -720, 0, 'easeOutQuad'], [1.342, 0, 0, 0], [L, 0, 0, 0]) },
            ...neck([0, NIGH], [0.34, BALL, 'easeInOutSine'], [0.48, BALL], [HIT, TOP, 'easeInQuad'], [1.0, TOP], [L, NIGH, 'easeInOutSine']),
            ...tail([0, COIL], [0.36, COIL.map(([e, a], i) => [e * 0.4, a + i * 6]), 'easeInOutSine'], [0.48, COIL.map(([e, a], i) => [e * 0.4, a + i * 7])], [HIT, WIDE, 'easeInQuad'], [1.0, WIDE], [L, COIL, 'easeInOutSine']),
            ...jaw([0, 0], [0.5, 0], [HIT + 0.03, 34, 'easeOutQuad'], [0.98, 28], [1.2, 0, 'easeInOutSine'], [L, 0]), tongue: { position: keys([0, ...IN]) },
            ...crown([0, 0], [0.34, -0.7, 'easeInOutSine'], [0.48, -0.8], [HIT, 1.15, 'easeOutBack'], [1.02, 1], [L, 0, 'easeInOutSine']), ...fan([0, 0], [0.48, -0.5, 'easeInOutSine'], [HIT, 1, 'easeOutBack'], [1.02, 1], [L, 0, 'easeInOutSine']),
        });
    }
    // ── La ráfaga: cose el aire. Sale recto por un lado y por el otro, cada 0,15 s; al final sube y cae en picado girando ─
    const DRAWN = up(30, 82, 126, 124, 60, 2, -6), stream = (t, L, turns) => COIL.map((_, i) => [-4 + 8 * sin(turns * t / L - i * 0.12 + 0.25), 15 * sin(turns * t / L - i * 0.12)]);
    {
        const L = 0.5;
        add('rush_wind', L, 'hold', {
            root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: keys([0, 0, 6, 24], [0.3, 0, 8, 4, 'easeOutCubic'], [L, 7, 8, 8, 'easeInOutSine']) },
            body: { rotation: keys([0, 0, 0, -360], [0.34, 0, 0, 0, 'easeOutCubic'], [L, 0, 0, 0]) },
            ...neck([0, up(0, 0, 0, 0, 0, 0, 0)], [0.32, DRAWN, 'easeOutCubic'], [L, DRAWN]), ...s.flow(TAIL, 1, REST.tail, L, t => stream(t, L, 1)),
            ...crown([0, -1], [0.36, 1, 'easeOutBack'], [L, 0.9]), ...jaw([0, 0], [0.3, 20, 'easeOutQuad'], [L, 32]), tongue: { position: keys([0, ...IN]) },
        });
    }
    {
        const L = 1.5, BEAT = 0.15, R = v => Math.round(v * 1000) / 1000, n = [[0, DRAWN]], p = [[0, 7, 8, 8]], b = [[0, 0, 0, 0]], j = [[0, 32]], c = [[0, 0.9]];
        for (let i = 0; i < 8; i++) {
            const k = i % 2 ? -1 : 1, t = i * BEAT, out = [[0, -24 * k], [2, -20 * k], [2, -12 * k], [0, -4 * k], [-2, 2 * k], [-2, 6 * k], [-2, 4 * k]];
            n.push([R(t + 0.06), out, 'easeInQuad'], [R(t + 0.08), out], [R(t + BEAT), DRAWN, 'easeOutQuad']);
            p.push([R(t + 0.06), 8 * k, 8, 0, 'easeInQuad'], [R(t + BEAT), i < 7 ? -7 * k : 0, i < 7 ? 8 + (i % 3) * 1.5 : 12, i < 7 ? 8 : 6, 'easeOutQuad']);
            b.push([R(t + 0.06), 0, 0, 40 * k, 'easeInQuad'], [R(t + BEAT), 0, 0, 0, 'easeOutQuad']);
            j.push([R(t + 0.05), 40], [R(t + 0.075), 0, 'easeInQuad'], [R(t + BEAT), 32, 'easeOutQuad']); c.push([R(t + 0.06), -0.7, 'easeInQuad'], [R(t + BEAT), 0.7, 'easeOutQuad']);
        }
        const LINE = up(0, 0, 0, 0, 0, 0, 0);
        n.push([1.3, up(40, 96, 140, 136, 62, 0, -10), 'easeInOutSine'], [1.42, LINE, 'easeInCubic'], [L, LINE]); p.push([1.3, 0, 26, 10, 'easeOutQuad'], [1.42, 0, 26, -10, 'easeInCubic'], [L, 0, 25, -10.4]);
        b.push([1.3, -14, 0, 0, 'easeInOutSine'], [1.42, -62, 0, 360, 'easeInCubic'], [L, -62, 0, 366]); j.push([1.3, 46, 'easeInOutSine'], [1.42, 40], [1.45, 0, 'easeInQuad'], [L, 0]); c.push([1.3, 1.1, 'easeOutBack'], [1.42, -0.8, 'easeInCubic'], [L, -0.8]);
        add('rush', L, 'hold', {
            root: { position: keys(...p) }, body: { rotation: keys(...b) }, ...neck(...n), ...s.flow(TAIL, 1, REST.tail, L, t => stream(t, L, 5), { turns: 5, each: 8 }), ...jaw(...j), ...crown(...c), tongue: { position: keys([0, ...IN]) },
        });
    }
    // ── Fundirse: se aprieta, sale recto hacia ti, te da la vuelta entera con el cuerpo y aprieta ─
    {
        const L = 2, IN1 = 1, FLY = up(4, 6, 6, 4, 2, 0, 0), OVER = up(52, 88, 66, 16, -22, -34, -30), WRAP = COIL.map((_, i) => [i ? -9 : -24, 58 + i * 34]), GRIP = COIL.map((_, i) => [-4, 64 + i * 44]);
        const TIGHT = COIL.map(([e, a], i) => [e * 0.5, a + i * 6]);
        add('fuse', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.3, 0, -1.5, 3, 'easeInOutSine'], [0.42, 0, -2, 4], [0.64, 0, 4, -26, 'easeInOutQuad'], [0.84, 0, 5, -27, 'easeInOutSine'], [IN1, 0, 10, -34, 'easeInQuad'], [L, 0, 10, -34]), scale: keys([0, 1, 1, 1], [0.84, 1, 1, 1], [IN1, 0.12, 0.12, 0.12, 'easeInCubic'], [IN1 + 0.02, 0, 0, 0], [L, 0, 0, 0]) },
            body: { rotation: keys([0, 0, 0, 0], [0.84, 0, 0, 0], [IN1, 0, -200, 0, 'easeInCubic'], [L, 0, -200, 0]) },
            ...neck([0, NIGH], [0.3, up(22, 74, 128, 134, 62, -6, -14), 'easeInOutSine'], [0.42, up(18, 76, 138, 144, 66, -8, -16)], [0.54, FLY, 'easeInOutSine'], [0.76, OVER, 'easeInOutSine'], [IN1, OVER], [L, OVER]),
            ...tail([0, COIL], [0.3, TIGHT, 'easeInOutSine'], [0.42, TIGHT], [0.56, STRAIGHT, 'easeInOutSine'], [0.78, WRAP, 'easeInOutSine'], [0.86, WRAP], [IN1, GRIP, 'easeInQuad'], [L, GRIP]),
            ...jaw([0, 0], [0.4, 30, 'easeInOutSine'], [0.7, 10, 'easeInOutSine'], [0.86, 34, 'easeOutQuad'], [IN1, 0, 'easeInQuad'], [L, 0]), tongue: { position: keys([0, ...IN]) },
            ...crown([0, 0], [0.32, 1, 'easeOutBack'], [0.42, 1], [0.54, -0.8, 'easeInOutSine'], [0.78, 1.1, 'easeOutBack'], [L, 1]), ...fan([0, 0], [0.8, 0.8, 'easeInOutSine'], [L, 0.8]),
        });
    }
};
