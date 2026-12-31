// Cómo se mueve Brion: casi no se mueve, y por eso da miedo. Los pies están plantados; todo sale de la cintura, despacio, y el golpe es lo único rápido. No pega él: manda, y el
// suelo obedece. Baja una mano y tira, y sale la raíz; se cruza de brazos y los abre, y salen los radios. La bola solo se abre para beber.
// Los golpes caen cuando los marca BreathEncounter: la raíz a los 1,3 s (26 tics), los radios a los 1,7 (34) y el trago se acaba a los 2,3 (46).
'use strict';
module.exports = (m, { both, keys }) => {
    const R = v => Math.round(v * 1000) / 1000, s = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad';
    const add = (name, length, loop, ...parts) => { const bones = {}; for (const p of parts) for (const b in p) bones[b] = { ...bones[b], ...p[b] }; m.animations[name] = { length, loop, bones }; };
    const later = (l, d) => l.map(([t, ...v], i) => [i === 0 || i === l.length - 1 ? t : R(Math.min(l[l.length - 1][0] - 0.001, Math.max(0.001, t + d))), ...v]);
    const turn = (bone, l) => ({ [bone]: { rotation: keys(...l) } });
    // El tronco: [t, adelante (−) o atrás (+), giro, de lado, curva], repartido entre la cintura, el vientre y el pecho
    const trunk = l => Object.fromEntries([['waist', 0.4, 0.6, 0.4], ['belly', 0.3, 0.2, 0.3], ['chest', 0.3, 0.2, 0.3]].map(([b, x, y, z], i) => [b, { rotation: keys(...later(l, i * 0.02).map(([t, a, d, e, c]) => [t, a * x, d * y, e * z, c])) }]));
    // Un brazo: [t, hombro adelante, hacia fuera, giro, codo, muñeca, curva]. La derecha y la izquierda se dicen igual.
    const arm = (side, l) => { const k = side === 'right' ? 1 : -1; return {
        [side + '_arm']: { rotation: keys(...l.map(([t, x, z, y, , , e]) => [t, x, y * k, z * k, e])) }, [side + '_forearm']: { rotation: keys(...l.map(([t, , , , f, , e]) => [t, f, 0, 0, e])) },
        [side + '_hand']: { rotation: keys(...later(l, 0.02).map(([t, , , , , w, e]) => [t, w, 0, 0, e])) } }; };
    const arms = l => ({ ...arm('right', l), ...arm('left', l) });
    // Los dedos: [t, cuánto se cierran (−1 estirados, 1 puño), curva]
    const grip = (side, l) => { const k = side === 'right' ? 1 : -1; return { [side + '_fingers']: { rotation: keys(...l.map(([t, g, e]) => [t, 0, 0, -g * 66 * k, e])) }, [side + '_fingers_low']: { rotation: keys(...l.map(([t, g, e]) => [t, 0, 0, -Math.max(g, -0.2) * 84 * k, e])) }, [side + '_thumb']: { rotation: keys(...l.map(([t, g, e]) => [t, g * 26, 0, -g * 34 * k, e])) } }; };
    const grips = l => ({ ...grip('right', l), ...grip('left', l) });
    const orb = l => turn('orb', l);
    // Los ocho gajos: [t, 0 cerrada, 1 abierta como una copa, curva]. Cada uno a su tiempo.
    const OPEN = [-22, -30, -33, -36];
    const bloom = (l, lag = 0.02) => { const o = {}; for (let k = 1; k <= 8; k++) for (let i = 0; i < 4; i++) o[`gore_${k}_${i + 1}`] = { rotation: keys(...later(l, lag * ((k * 3) % 8) + i * lag).map(([t, v, e]) => [t, R(v * OPEN[i]), 0, 0, e])) }; return o; };
    // Las púas: [t, largo, curva]. A 1 no se notan.
    const bristle = (l, lag = 0.008) => { const o = {}; for (let k = 1; k <= 8; k++) for (let i = 1; i <= 3; i++) o[`spike_${k}_${i}`] = { scale: keys(...later(l, lag * ((k * 5 + i * 3) % 8)).map(([t, v, e]) => [t, R(0.9 + 0.1 * v), R(0.9 + 0.1 * v), v, e])) }; return o; };
    const seed = l => ({ seed: { scale: keys(...l.map(([t, v, e]) => [t, v, v, v, e])) } });
    // Tragos: un bulto con luz que le baja del cuello a la costura
    const gulp = (L, ...at) => { const p = [[0, 0]], k = [[0, 0.1]]; for (const t of at) { p.push([t, 0], [t + 0.34, -11, s], [t + 0.36, 0]); k.push([t, 0.1], [t + 0.08, 1, OUT], [t + 0.24, 0.9], [t + 0.34, 0.1, IN]); } p.push([L, 0]); k.push([L, 0.1]); return { gulp: { position: keys(...p.map(([t, v, e]) => [t, 0, v, v / -6 - (v ? 1.6 : 0), e])), scale: keys(...k.map(([t, v, e]) => [t, v, v, v, e])) } }; };
    const shake = (t0, t1, a) => { const o = []; for (let t = t0, i = 0; t < t1; t += 0.07, i++) o.push([R(t), i % 2 ? a : -a]); return o; };

    // ── En reposo: los brazos caídos. Respira muy despacio; la bola se vuelve hacia un lado, se para, y se vuelve hacia el otro ─
    {
        const L = 6;
        add('idle', L, true, trunk([[0, 0, 0, 0], [1.5, 2.4, 2, 1.4, s], [3, -0.6, 0, 0, s], [4.5, 2.4, -2, -1.4, s], [L, 0, 0, 0, s]]),
            { chest: { rotation: keys([0, 0, 0, 0], [1.5, 1.4, 0.4, 0.4, s], [3, -0.4, 0, 0, s], [4.5, 1.4, -0.4, -0.4, s], [L, 0, 0, 0, s]), position: keys([0, 0, 0, 0], [1.5, 0, 0.5, 0, s], [3, 0, 0, 0, s], [4.5, 0, 0.5, 0, s], [L, 0, 0, 0, s]) } },
            arm('right', [[0, 0, 0, 0, 0, 0], [1.5, -2, 2, 0, 3, 4, s], [3, 1, 0, 0, 0, 0, s], [4.5, -2, 2.4, 0, 5, 6, s], [L, 0, 0, 0, 0, 0, s]]), arm('left', [[0, 0, 0, 0, 0, 0], [1.7, -2, 2.4, 0, 5, 6, s], [3.2, 1, 0, 0, 0, 0, s], [4.7, -2, 2, 0, 3, 4, s], [L, 0, 0, 0, 0, 0, s]]),
            grip('right', [[0, 0.14], [1, 0.14], [1.16, 0.5, OUT], [1.4, 0.1, s], [4, 0.2, s], [L, 0.14, s]]), grip('left', [[0, 0.14], [2.4, 0.2, s], [3.7, 0.12], [3.84, 0.44, OUT], [4.1, 0.1, s], [L, 0.14, s]]),
            orb([[0, 0, 0, 0], [0.7, -2, -26, 3, s], [2.2, -3, -30, 4, s], [3.4, 0, 0, 0, s], [4.1, -2, 24, -4, s], [5.2, -3, 28, -3, s], [L, 0, 0, 0, s]]), bloom([[0, 0], [1.5, 0.05, s], [3, -0.01, s], [4.5, 0.05, s], [L, 0, s]], 0.05), bristle([[0, 1], [1.5, 1.6, s], [3, 1, s], [4.5, 1.6, s], [L, 1, s]], 0.06), seed([[0, 1], [1.5, 1.1, s], [3, 1, s], [4.5, 1.1, s], [L, 1, s]]), gulp(L));
    }

    // ── La raíz (26 tics): baja una mano hasta casi tocar el suelo, con los dedos abiertos; cierra el puño y tira hacia arriba. Lo que arranca sale debajo de ti ─
    {
        const L = 2.4;
        add('attack', L, false, trunk([[0, 0, 0, 0], [0.8, -58, -24, -8, s], [1.12, -64, -26, -9], [1.3, 14, 14, 5, IN], [1.44, 18, 17, 6, OUT], [1.8, 12, 12, 4, s], [L, 0, 0, 0, s]]),
            arm('right', [[0, 0, 0, 0, 0, 0], [0.8, 46, 6, 0, -8, -14, s], [1.12, 50, 6, 0, -10, -18], [1.3, 66, 10, 0, 74, 10, IN], [1.44, 74, 12, 0, 84, 14, OUT], [1.8, 60, 8, 0, 72, 10, s], [L, 0, 0, 0, 0, 0, s]]), arm('left', [[0, 0, 0, 0, 0, 0], [0.8, -14, 20, 0, 24, 10, s], [1.12, -18, 24, 0, 28, 12], [1.34, 10, 12, 0, 10, 0, IN], [L, 0, 0, 0, 0, 0, s]]),
            grip('right', [[0, 0.14], [0.7, -0.24, s], [1.06, -0.26], [1.18, 1, IN], [1.8, 1], [2.1, 0.1, s], [L, 0.14]]), grip('left', [[0, 0.14], [0.8, 0.5, s], [1.3, 0.8, s], [L, 0.14, s]]),
            orb([[0, 0, 0, 0], [0.8, 30, 18, 4, s], [1.12, 34, 20, 4], [1.36, -14, -8, -2, IN], [1.6, -6, -4, 0, OUT], [L, 0, 0, 0, s]]), bloom([[0, 0], [1.12, -0.05, s], [1.32, 0.16, OUT], [1.7, 0.03, s], [L, 0, s]], 0.006), bristle([[0, 1], [1.12, 0.6, s], [1.32, 3, OUT], [1.8, 1.4, s], [L, 1, s]]), gulp(L));
    }

    // ── Los radios (34 tics): se cruza de brazos y se encoge, la bola se aprieta… y se abre entero, en cruz, con las púas fuera ─
    {
        const L = 2.9, cruz = [22, 74, 0, -8, -10];
        add('cast', L, false, trunk([[0, 0, 0, 0], [0.9, -30, 0, 0, s], [1.54, -36, 0, 0, s], [1.7, 15, 0, 0, IN], [1.84, 18, 0, 0, OUT], [2.3, 12, 0, 0, s], [L, 0, 0, 0, s]]),
            arms([[0, 0, 0, 0, 0, 0], [0.9, 48, -14, 34, 82, 10, s], [1.54, 52, -16, 38, 88, 14, s], [1.7, ...cruz, IN], [1.84, 18, 80, 0, -10, -16, OUT], [2.3, 16, 70, 0, 0, -8, s], [L, 0, 0, 0, 0, 0, s]]), grips([[0, 0.14], [0.9, 0.9, s], [1.54, 1], [1.72, -0.26, OUT], [2.3, -0.16], [L, 0.14, s]]),
            orb([[0, 0, 0, 0], [0.9, -20, 0, 0, s], [1.54, -26, 0, 0, s], [1.7, 14, 0, 0, OUT], [2.3, 8, 0, 0, s], [L, 0, 0, 0, s]]), bloom([[0, 0], [0.9, -0.06, s], [1.54, -0.09, s], [1.7, 0.3, OUT], [1.9, 0.12, s], [2.3, 0.1], [L, 0, s]], 0.004), bristle([[0, 1], [1.54, 0.3, s], [1.7, 6.4, OUT], [1.9, 5.2, s], [2.3, 4.8], [2.7, 1, IN], [L, 1]]), seed([[0, 1], [1.54, 0.7, s], [1.7, 1.2, OUT], [L, 1, s]]), gulp(L));
    }

    // ── Bebe (46 tics): te tiende las dos manos, la bola se vence hacia ti y se abre como una copa. Tres tragos, y se cierra de golpe ─
    {
        const L = 3.3;
        add('drink', L, false, trunk([[0, 0, 0, 0], [0.8, -14, 0, 0, s], [2.2, -18, 0, 0, s], [2.32, 10, 0, 0, IN], [2.6, 5, 0, 0, OUT], [L, 0, 0, 0, s]]),
            arms([[0, 0, 0, 0, 0, 0], [0.8, 62, 20, -40, 22, -20, s], [2.2, 70, 24, -46, 16, -26, s], [2.34, 34, 6, -10, 84, 20, IN], [2.6, 30, 6, -8, 76, 14, OUT], [L, 0, 0, 0, 0, 0, s]]), grips([[0, 0.14], [0.8, -0.1, s], [1.2, 0.3, s], [1.5, -0.1, s], [1.8, 0.34, s], [2.2, -0.16, s], [2.32, 1, IN], [2.7, 0.8], [L, 0.14, s]]),
            orb([[0, 0, 0, 0], [0.7, -40, 0, 0, s], [1.1, -46, 0, 5, s], [1.6, -44, 0, -5, s], [2.2, -48, 0, 0, s], [2.32, -8, 0, 0, IN], [2.5, 6, 0, 0, OUT], [L, 0, 0, 0, s]]), bloom([[0, 0], [0.3, -0.05, s], [0.95, 1, OUT], [1.3, 0.9, s], [1.7, 1.02, s], [2.2, 0.94, s], [2.31, -0.08, IN], [2.5, 0.03, OUT], [L, 0, s]], 0.018), bristle([[0, 1], [0.9, 2.2, s], [2.2, 2.6], [2.32, 0.6, IN], [L, 1, s]]),
            seed([[0, 1], [0.95, 1.5, OUT], [1.15, 1.1, s], [1.4, 1.56, s], [1.6, 1.1, s], [1.85, 1.6, s], [2.05, 1.2, s], [2.3, 0.7, IN], [L, 1, s]]), gulp(L, 1.1, 1.55, 2));
    }

    // ── A mitad de camino: se dobla por la cintura y revienta hacia arriba, con la bola entreabierta, erizada y temblando ─
    {
        const L = 2.6, w = shake(0.92, 1.8, 1);
        add('phase2', L, false, trunk([[0, 0, 0, 0], [0.56, -52, 0, 0, s], [0.64, -54, 0, 0], [0.8, 20, 0, 0, OUT], ...w.map(([t, k]) => [t, 17 + k, k * 2, 0]), [1.8, 16, 0, 0], [L, 0, 0, 0, s]]),
            arms([[0, 0, 0, 0, 0, 0], [0.56, 40, -8, 10, 50, 10, s], [0.64, 42, -8, 10, 54, 12], [0.8, -30, 46, 0, 40, 24, OUT], [1.8, -26, 42, 0, 34, 20, s], [L, 0, 0, 0, 0, 0, s]]), grips([[0, 0.14], [0.6, 1, s], [0.8, 0.4, OUT], [1.2, 0.7, s], [1.5, 0.3, s], [1.8, 0.5], [L, 0.14, s]]),
            orb([[0, 0, 0, 0], [0.6, -24, 0, 0, s], [0.8, 20, 0, 0, OUT], ...w.map(([t, k]) => [t, 16, k * 7, k * 4]), [1.8, 14, 0, 0], [L, 0, 0, 0, s]]), bloom([[0, 0], [0.62, -0.09, s], [0.8, 0.62, OUT], [1, 0.42, s], [1.24, 0.56, s], [1.5, 0.42, s], [1.8, 0.5, s], [2.2, -0.04, s], [L, 0]], 0.01), bristle([[0, 1], [0.62, 0.3, s], [0.8, 6, OUT], [1.1, 4.6, s], [1.4, 5.6, s], [1.8, 4.6], [2.2, 1, s], [L, 1]]),
            seed([[0, 1], [0.6, 0.6, s], [0.8, 1.6, OUT], [1.8, 1.4], [L, 1, s]]), gulp(L));
    }

    // ── Se vuelve a dormir: da un último giro con la bola, se le vencen los hombros y se queda como estaba, con los brazos colgando ─
    {
        const L = 3.2;
        add('death', L, 'hold', trunk([[0, 0, 0, 0], [0.6, 5, 0, 0, s], [1.7, -30, 0, 4, s], [2.1, -26, 0, 3, s], [2.6, -29, 0, 3.4, s], [L, -29, 0, 3.4]]),
            arm('right', [[0, 0, 0, 0, 0, 0], [0.6, -4, 4, 0, 8, 4, s], [1.7, 34, -2, 0, -8, -2, s], [2.1, 22, -3, 0, -4, 4, s], [2.6, 27, -3, 0, -6, 0, s], [L, 27, -3, 0, -6, 0]]), arm('left', [[0, 0, 0, 0, 0, 0], [0.6, -4, 4, 0, 8, 4, s], [1.8, 36, 2, 0, -8, -2, s], [2.2, 21, 3, 0, -4, 4, s], [2.7, 27, 3, 0, -6, 0, s], [L, 27, 3, 0, -6, 0]]),
            grips([[0, 0.14], [1, 0.5, s], [2, 0.2, s], [L, 0.24]]), orb([[0, 0, 0, 0], [0.5, 8, 24, 0, s], [1, 4, -14, 0, s], [1.8, -34, 0, 9, s], [2.2, -27, 0, 7, s], [2.7, -31, 0, 8, s], [L, -31, 0, 8]]), bloom([[0, 0], [0.5, 0.1, s], [1.6, -0.06, s], [L, -0.06]], 0.03), bristle([[0, 1], [0.5, 2, s], [1.8, 0.3, s], [L, 0.3]]), seed([[0, 1], [1.8, 0.4, s], [L, 0.4]]), gulp(L));
    }
};
