// Cómo se mueve Numa: como lo que cuelga debajo del agua, despacio y todo tarde: primero el cuerpo, luego el cuello, luego el ojo y al final el pelo y los espejos.
// Lo que mira es lo que va a hacer. Mete el ojo en el párpado antes de dejarlo caer; lo abre entero, con las ocho hojas, antes de barrer; lo cierra cuando ya no está
// donde la ves; y cuando te busca, lo pasea de lado a lado como un faro. A cada golpe el agua de arriba hace ondas.
// Los golpes caen a los 1,4 s (28 tics), la mirada a los 2 (40 tics) y lo que pide se acaba a los 2,5 (50 tics).
'use strict';
module.exports = (m, { both, keys }, { reach, F0, U0, LINKS, ROPE }) => {
    const R = v => Math.round(v * 1000) / 1000, W = [1.5, 1.25, 1, 0.85, 0.75, 0.65], s = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad';
    const add = (name, length, loop, ...parts) => { const bones = {}; for (const p of parts) for (const b in p) bones[b] = { ...bones[b], ...p[b] }; m.animations[name] = { length, loop, bones }; };
    const join = (...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; return out; };
    const later = (l, d) => l.map(([t, ...v], i) => [i === 0 || i === l.length - 1 ? t : R(Math.min(l[l.length - 1][0] - 0.001, t + d)), ...v]);

    // El cuello, repartido entre las vértebras: [t, adelante, de lado, curva]. Cada una un poco después que la de arriba.
    const neck = (l, lag = 0.03) => Object.fromEntries(Array.from({ length: LINKS }, (_, i) => [`neck_${i + 1}`, { rotation: keys(...later(l, i * lag).map(([t, x, z, e]) => [t, x / LINKS * W[i], 0, z / LINKS * W[i], e])) }]));
    const depth = l => ({ neck_1: { position: keys(...l.map(([t, y, e]) => [t, 0, y, 0, e])) } }); // + lo mete en el párpado, − lo saca
    const head = l => ({ head: { rotation: keys(...l) } });
    // El ojo: [t, abierto (0 cerrado, 1 normal, 1.3 de par en par), a qué lado mira, arriba o abajo, lo grande que tiene la luz, curva]
    const eye = l => ({
        lid_up: { rotation: keys(...l.map(([t, o, , y, , e]) => [t, o * 44 - 44 + y * 0.4, 0, 0, e])) },
        lid_low: { rotation: keys(...l.map(([t, o, , y, , e]) => [t, -(o * 44 - 44) + y * 0.4, 0, 0, e])) },
        eye: { rotation: keys(...l.map(([t, , x, y, , e]) => [t, y, x, 0, e])) },
        iris: { scale: keys(...l.map(([t, , , , k, e]) => [t, k, k, 1, e])) },
        pupil: { scale: keys(...l.map(([t, , , , k, e]) => [t, R(2 - k), R(1.2 - k * 0.2), 1, e])) },
    });
    const fins = l => both({ right_fin: { rotation: keys(...l.map(([t, y, z, e]) => [t, 0, y, z, e])) } });
    // Se iza y se deja caer con los brazos: [t, cuánto sube, curva]. Las manos no se mueven del borde.
    const pull = l => {
        const n = [];
        for (let i = 0; i < l.length; i++) { // entre dos posturas, varios puntos: el codo no va en línea recta
            const [t, y, e] = l[i];
            if (i && l[i - 1][1] !== y) { const [t0, y0] = l[i - 1]; for (let k = 1; k < 6; k++) { const u = k / 6, v = e === IN ? u * u : e === OUT ? u * (2 - u) : u * u * (3 - 2 * u); n.push([R(t0 + (t - t0) * u), y0 + (y - y0) * v]); } }
            n.push([t, y]);
        }
        const turn = n.map(([t, y]) => [t, reach(0, y)]);
        return join({ trunk: { position: n.map(([t, y]) => [t, [0, R(y), 0]]) } }, both({ right_forearm: { rotation: turn.map(([t, [f]]) => [t, [0, 0, R(f - F0)]]) }, right_arm: { rotation: turn.map(([t, [, u]]) => [t, [0, 0, R(u - U0)]]) } }));
    };
    // Las ocho hojas: [t, cuánto se abren, curva]. Las pestañas van detrás y abren algo más.
    const lids = (l, low = 1.1, ripple = 0.02) => {
        const out = {};
        for (const kind of ['lid', 'lash']) for (let k = 1; k <= 8; k++) {
            const list = later(l, ripple * ((k * 3) % 8) + (kind === 'lash' ? 0.03 : 0)), f = kind === 'lash' ? 1.2 : 1;
            out[`${kind}_${k}`] = { rotation: keys(...list.map(([t, a, e]) => [t, a * f, 0, 0, e])) };
            out[`${kind}_${k}_low`] = { rotation: keys(...later(l, ripple * ((k * 3) % 8) + 0.05).map(([t, a, e]) => [t, a * f * low, 0, 0, e])) };
        }
        return out;
    };
    const swing = l => ({ body: { rotation: keys(...l) } });
    const hang = (l, lag = 0.09) => Object.assign( // el pelo y los hilos de perlas
        both({ right_lock: { rotation: keys(...later(l, lag * 0.5).map(([t, x, z, e]) => [t, x * 1.5, 0, z * 1.2, e])) }, right_lock_low: { rotation: keys(...later(l, lag * 1.6).map(([t, x, z, e]) => [t, x * 2, 0, z * 1.7, e])) },
            right_back_lock: { rotation: keys(...later(l, lag).map(([t, x, z, e]) => [t, x * 1.3, 0, z, e])) }, right_back_lock_low: { rotation: keys(...later(l, lag * 2).map(([t, x, z, e]) => [t, x * 1.8, 0, z * 1.5, e])) } }),
        ...['right', 'left'].map((side, k) => Object.fromEntries(Array.from({ length: ROPE }, (_, i) => [`${side}_string_${i + 1}`, { rotation: keys(...later(l, (i + 1) * lag + k * 0.04).map(([t, x, z, e]) => [t, x * (0.5 + i * 0.22), 0, z * (0.5 + i * 0.22), e])) }]))));
    // Ondas en el agua: una sale en cada momento, crece y se pierde al llegar al borde.
    const waves = (L, ...at) => Object.fromEntries([1, 2].map(k => {
        const mine = at.filter((_, i) => i % 2 === k - 1), n = [[0, 0.02]];
        for (const t of mine) n.push([R(t), 0.02], [R(t + 0.04), 0.3, OUT], [R(t + 0.7), 1.08, OUT], [R(t + 0.76), 0.02]);
        if (n[n.length - 1][0] < L) n.push([L, 0.02]);
        return [`ripple_${k}`, { scale: keys(...n.map(([t, v, e]) => [t, v, 1, v, e])) }];
    }));

    // ── En reposo: se mece y te mira. A mitad parpadea, y al abrir ya está mirando a otro lado ─
    add('idle', 6, true, swing([[0, 0, 0, 1.6], [1.5, 1, 2, -1.6, s], [3, 0, 0, 1.4, s], [4.5, -1, -2, -1.6, s], [6, 0, 0, 1.6, s]]), pull([[0, 0], [1.5, 1.4, s], [3, 0, s], [4.5, 1.4, s], [6, 0, s]]),
        neck([[0, 2, -5], [1.5, 7, 6, s], [3, -1, 2, s], [4.5, 5, -7, s], [6, 2, -5, s]], 0.1), depth([[0, 0], [1.5, 2.4, s], [3, -1, s], [4.5, 2, s], [6, 0, s]]),
        head([[0, 0, 0, 3], [1.4, 4, 12, -2, s], [2.6, 4, 12, -2], [3.4, 0, -14, 2, s], [4.8, 2, -14, 3], [6, 0, 0, 3, s]]),
        eye([[0, 1, 0, 0, 1], [1.2, 1, 14, 2, 1, s], [2.6, 1, 14, 2, 1], [2.76, 0, 0, 0, 0.9, IN], [2.86, 0, -14, 0, 0.9], [3.06, 1.1, -16, 0, 1.1, OUT], [4.7, 1, -14, 4, 1, s], [6, 1, 0, 0, 1, s]]),
        fins([[0, 0, 0], [1.5, 8, 4, s], [2.8, -14, -6, s], [3.1, 14, 8, OUT], [4.5, 0, -3, s], [6, 0, 0, s]]), lids([[0, 0], [1.5, 2.6, s], [3, 0.4, s], [4.5, 3, s], [6, 0, s]], 1, 0.06), hang([[0, 0, -4], [1.5, 3, 4, s], [3, 0, -3, s], [4.5, -3, 4, s], [6, 0, -4, s]], 0.14), waves(6, 0.4, 3.4));

    // ── Lo que cae (28 tics): mete el ojo en el párpado, se iza… y se suelta entera hacia abajo. Arriba, el agua salta ─
    add('attack', 2.4, false, swing([[0, 0, 0, 0], [1, 8, 0, 0, s], [1.22, 9, 0, 0], [1.4, -11, 0, 0, IN], [1.66, -6, 0, 0, OUT], [2, 2, 0, 0, s], [2.4, 0, 0, 0, s]]), pull([[0, 0], [1, 7, s], [1.22, 7.6, s], [1.4, -3, IN], [1.6, 0.6, OUT], [2.4, 0, s]]),
        neck([[0, 2, 0], [1, 18, 0, s], [1.22, 20, 0], [1.4, -28, 0, IN], [1.64, -12, 0, OUT], [2, 6, 0, s], [2.4, 2, 0, s]], 0.014), depth([[0, 0], [0.9, 17, s], [1.22, 18.5], [1.4, -9, IN], [1.62, -4, OUT], [2.4, 0, s]]),
        head([[0, 0, 0, 0], [1, -14, 0, 0, s], [1.22, -16, 0, 0], [1.4, 24, 0, 0, IN], [1.66, 10, 0, 0, OUT], [2.4, 0, 0, 0, s]]), eye([[0, 1, 0, 0, 1], [0.8, 0.35, 0, -10, 0.8, s], [1.22, 0.25, 0, -12, 0.8], [1.38, 1.35, 0, 8, 1.24, IN], [1.7, 1.2, 0, 4, 1.1, s], [2.4, 1, 0, 0, 1, s]]),
        fins([[0, 0, 0], [1, -30, -14, s], [1.22, -34, -16, s], [1.4, 24, 22, IN], [1.8, 4, 4, s], [2.4, 0, 0, s]]), lids([[0, 0], [1, -3, s], [1.22, -4], [1.4, 17, IN], [1.54, 6, OUT], [1.7, 11, s], [1.9, 2, s], [2.4, 0, s]]), hang([[0, 0, 0], [1, -8, 0, s], [1.22, -9, 0], [1.46, 18, 3, OUT], [1.86, -9, -2, s], [2.4, 0, 0, s]], 0.07), waves(2.4, 1.4, 1.56));

    // ── La mirada que barre (40 tics): se le abren las ocho hojas y las pestañas, la luz se le junta en un punto… y la suelta de lado a lado ─
    add('cast', 3.2, false, swing([[0, 0, 0, 0], [0.8, 3, 0, 0, s], [1.8, 4, -6, 0, s], [2, -5, -8, 0, IN], [2.6, -4, 9, 0, s], [3.2, 0, 0, 0, s]]), pull([[0, 0], [0.8, 3, s], [1.84, 4, s], [2, -2.4, IN], [2.6, -2], [3.2, 0, s]]),
        neck([[0, 2, 0], [0.8, 12, 0, s], [1.84, 14, 8, s], [2, -12, 12, IN], [2.6, -10, -14, s], [3.2, 2, 0, s]]), depth([[0, 0], [0.8, 5, s], [1.84, 6], [2, -5, IN], [2.6, -5], [3.2, 0, s]]),
        head([[0, 0, 0, 0], [0.8, -6, 0, 0, s], [1.84, -8, 26, 0, s], [2, 6, 32, 0, IN], [2.6, 6, -34, 0, s], [2.8, 4, -30, 0], [3.2, 0, 0, 0, s]]), eye([[0, 1, 0, 0, 1], [0.6, 1.3, 0, 0, 1.15, OUT], [1.5, 1.36, 0, 0, 0.5, s], [1.84, 1.36, 0, 0, 0.42], [2, 1.42, 6, 0, 1.36, OUT], [2.6, 1.42, -6, 0, 1.36], [2.84, 0.9, 0, 0, 1, s], [3.2, 1, 0, 0, 1, s]]),
        fins([[0, 0, 0], [0.8, 16, 14, s], [1.84, 20, 18], [2, 34, 28, OUT], [2.6, 30, 26], [3.2, 0, 0, s]]), lids([[0, 0], [0.8, 20, s], [1.84, 23, s], [2, 34, OUT], [2.2, 29, s], [2.6, 30], [3.2, 0, s]], 0.6), hang([[0, 0, 0], [0.8, -3, 3, s], [1.84, -4, -8, s], [2.16, 10, -14, OUT], [2.7, 3, 14, s], [3.2, 0, 0, s]], 0.06), waves(3.2, 2, 2.2, 2.44));

    // ── Ya no está donde la ves (50 tics): cierra el ojo, recoge la cabeza, se cierran las hojas, y arriba el agua se queda quieta. Al acabar abre de golpe ─
    add('veil', 3.1, false, swing([[0, 0, 0, 0], [0.7, 2, 0, 0, s], [2.4, 2, 0, 0], [2.54, -5, 0, 0, OUT], [3.1, 0, 0, 0, s]]), pull([[0, 0], [0.7, 6, s], [2.4, 6.6, s], [2.54, -1, IN], [3.1, 0, s]]), neck([[0, 2, 0], [0.7, 4, 0, s], [2.4, 4, 0], [2.54, -14, 0, OUT], [3.1, 2, 0, s]]),
        depth([[0, 0], [0.7, 17, s], [2.4, 18.5], [2.54, -4, IN], [3.1, 0, s]]), head([[0, 0, 0, 0], [0.7, -4, 0, 0, s], [2.4, -4, 0, 0], [2.54, 12, 0, 0, OUT], [3.1, 0, 0, 0, s]]), eye([[0, 1, 0, 0, 1], [0.36, 0, 0, 0, 0.8, s], [2.4, 0, 0, 0, 0.6], [2.52, 1.4, 0, 0, 1.3, OUT], [3.1, 1, 0, 0, 1, s]]),
        fins([[0, 0, 0], [0.7, -44, -18, s], [2.4, -46, -20], [2.54, 26, 20, OUT], [3.1, 0, 0, s]]), lids([[0, 0], [0.8, -6, s], [2.4, -7], [2.54, 22, OUT], [2.7, 10, s], [3.1, 0, s]], 0.8), hang([[0, 0, 0], [0.7, 4, 0, s], [1.4, 0, 0, s], [2.4, 0, 0], [2.64, -12, 3, OUT], [3.1, 0, 0, s]]), waves(3.1, 2.5));

    // ── Te busca (50 tics): baja la cabeza y pasea la luz de lado a lado, dos veces, sin prisa. Al acabar se para en ti ─
    add('search', 3.2, false, swing([[0, 0, 0, 0], [0.5, -3, 0, 0, s], [1, -3, 9, 0, s], [1.7, -3, -9, 0, s], [2.3, -3, 6, 0, s], [2.5, -5, 0, 0, OUT], [3.2, 0, 0, 0, s]]), pull([[0, 0], [0.5, -3, s], [2.5, -3.6], [3.2, 0, s]]),
        neck([[0, 2, 0], [0.5, -10, 0, s], [1, -12, 13, s], [1.7, -12, -13, s], [2.3, -12, 8, s], [2.5, -16, 0, OUT], [3.2, 2, 0, s]]), depth([[0, 0], [0.5, -7, s], [2.5, -8], [3.2, 0, s]]),
        head([[0, 0, 0, 0], [0.5, 12, 0, 0, s], [1, 12, 46, 0, s], [1.16, 12, 46, 0], [1.7, 12, -46, 0, s], [1.86, 12, -46, 0], [2.36, 12, 24, 0, s], [2.5, 20, 0, 0, OUT], [2.8, 18, 0, 0], [3.2, 0, 0, 0, s]]),
        eye([[0, 1, 0, 0, 1], [0.5, 1.3, 0, 6, 1.2, s], [1, 1.24, 12, 6, 1.2, s], [1.7, 1.24, -12, 6, 1.2, s], [2.36, 1.24, 8, 6, 1.2, s], [2.5, 1.44, 0, 8, 0.6, OUT], [2.8, 1.4, 0, 8, 0.6], [3.2, 1, 0, 0, 1, s]]),
        fins([[0, 0, 0], [0.5, 20, 12, s], [1, 26, 4, s], [1.7, 14, 18, s], [2.5, 34, 26, OUT], [3.2, 0, 0, s]]), lids([[0, 0], [0.5, 14, s], [2.4, 14], [2.54, 21, OUT], [3.2, 0, s]], 0.7), hang([[0, 0, 0], [0.5, 4, 0, s], [1.1, 0, -9, s], [1.8, 0, 10, s], [2.4, 0, -5, s], [3.2, 0, 0, s]], 0.06), waves(3.2, 0.5, 2.5));

    // ── A mitad de camino: se encoge dentro del párpado y revienta: las hojas del revés, el ojo de par en par y las caras hacia ti ─
    add('phase2', 2.6, false, swing([[0, 0, 0, 0], [0.64, 5, 0, 0, s], [0.84, -5, 0, 0, OUT], [1.8, -4, 0, 0], [2.6, 0, 0, 0, s]]), pull([[0, 0], [0.64, 8, s], [0.84, -4, IN], [1.8, -4], [2.6, 0, s]]),
        neck([[0, 2, 0], [0.64, 14, 0, s], [0.84, -18, 0, IN], [1.14, -15, 7, s], [1.5, -17, -7, s], [1.8, -15, 0, s], [2.6, 2, 0, s]], 0.014), depth([[0, 0], [0.64, 18, s], [0.84, -6, IN], [1.8, -6], [2.6, 0, s]]),
        head([[0, 0, 0, 0], [0.64, 10, 0, 0, s], [0.84, -20, 0, 0, OUT], [1.8, -18, 0, 0], [2.6, 0, 0, 0, s]]), eye([[0, 1, 0, 0, 1], [0.6, 0, 0, 0, 0.8, s], [0.84, 1.5, 0, 0, 1.4, OUT], [1.1, 1.44, 5, 3, 0.5, s], [1.3, 1.44, -6, -3, 1.36, s], [1.5, 1.44, 4, -2, 0.6, s], [1.8, 1.4, 0, 0, 1.3, s], [2.6, 1, 0, 0, 1, s]]),
        fins([[0, 0, 0], [0.64, -40, -16, s], [0.86, 40, 34, OUT], [1.8, 36, 30, s], [2.6, 0, 0, s]]), lids([[0, 0], [0.64, -5, s], [0.86, 50, OUT], [1, 41, s], [1.14, 47, s], [1.8, 43, s], [2.2, -3, s], [2.6, 0, s]], 0.55), hang([[0, 0, 0], [0.64, -5, 0, s], [0.9, 22, 6, OUT], [1.4, 9, -6, s], [2.6, 0, 0, s]], 0.06), waves(2.6, 0.84, 1, 1.4));

    // ── Se vuelve a dormir: parpadea dos veces, cada vez más despacio, guarda el ojo y se cierran las hojas. Arriba queda una onda, y luego nada ─
    add('death', 3.6, 'hold', swing([[0, 0, 0, 0], [0.8, 0, 0, 4, s], [1.6, 0, 0, -3, s], [2.4, 0, 0, 1.4, s], [3, 0, 0, -0.4, s], [3.6, 0, 0, 0, s]]), pull([[0, 0], [1, -2, s], [2.6, 3, s], [3.6, 3]]), neck([[0, 2, 0], [0.8, 0, 16, s], [1.6, 0, -9, s], [2.4, 0, 4, s], [3, 0, 0, s], [3.6, 0, 0]], 0.06),
        depth([[0, 0], [1.2, -2, s], [2.8, 19, s], [3.6, 19]]), head([[0, 0, 0, 0], [0.8, 8, 12, 0, s], [1.8, 6, 0, 0, s], [2.8, -4, 0, 0, s], [3.6, -4, 0, 0]]), eye([[0, 1, 0, 0, 1], [0.4, 0.1, 0, 4, 0.9, s], [0.8, 0.8, 8, 4, 0.9, s], [1.4, 0, 0, 8, 0.8, s], [1.8, 0.5, 0, 8, 0.7, s], [2.4, 0, 0, 10, 0.5, s], [3.6, 0, 0, 10, 0.5]]),
        fins([[0, 0, 0], [0.8, 10, 4, s], [2.6, -46, -22, s], [3.6, -46, -22]]), lids([[0, 0], [1, 5, s], [3, -7, s], [3.6, -7]], 0.8, 0.04), hang([[0, 0, 0], [0.8, 0, -8, s], [1.6, 0, 6, s], [2.4, 0, -3, s], [3.6, 0, 0, s]], 0.1), waves(3.6, 2.6));
};
