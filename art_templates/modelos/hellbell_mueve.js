// Cómo se mueve Hellbell: como lo que cuelga. Todo es péndulo y todo llega tarde: primero el cuerpo, luego el cuello, luego la cabeza y al final las sogas.
// Avisa siempre recogiendo la cabeza dentro de la campana. Los golpes caen cuando los marca BreathEncounter: 1,2 s el de debajo de ti (24 tics) y 0,9 s
// entre un toque y otro del tañido (18 tics). Cuando escucha se queda quieta del todo: es la única vez que nada se balancea.
'use strict';
module.exports = (m, { both, keys, wave }, { reach, F0, U0, LINKS, ROPE, GONE }) => {
    const R = v => Math.round(v * 1000) / 1000, W = [1.5, 1.25, 1, 0.85, 0.75, 0.65];
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
    const join = (...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; return out; };
    const later = (l, d) => l.map(([t, ...v], i) => [i === 0 || i === l.length - 1 ? t : R(Math.min(l[l.length - 1][0] - 0.001, t + d)), ...v]);

    // El cuello, repartido entre las vértebras: [t, adelante, de lado, curva]. Cada una un poco después que la de arriba.
    const neck = (l, lag = 0.02) => Object.fromEntries(Array.from({ length: LINKS }, (_, i) => [`neck_${i + 1}`, { rotation: keys(...later(l, i * lag).map(([t, x, z, e]) => [t, x / LINKS * W[i], 0, z / LINKS * W[i], e])) }]));
    const depth = l => ({ neck_1: { position: keys(...l.map(([t, y, e]) => [t, 0, y, 0, e])) } }); // + la mete en la campana, − la saca
    const head = l => ({ head: { rotation: keys(...l) } });
    const jaw = l => ({ jaw: { rotation: keys(...l.map(([t, a, e]) => [t, -a, 0, 0, e])) } });
    const ears = l => both({ right_ear: { rotation: keys(...l.map(([t, y, z, e]) => [t, 0, y, z, e])) }, right_ear_tip: { scale: keys(...l.map(([t, , , e, k = 1]) => [t, 1, k, k, e])) } });
    // Se iza y se deja caer con los brazos: [t, cuánto sube, curva]. Las manos no se mueven del yugo.
    const pull = l => {
        const n = [];
        for (let i = 0; i < l.length; i++) { // entre dos posturas, varios puntos: el codo no va en línea recta
            const [t, y, e] = l[i];
            if (i && l[i - 1][1] !== y) { const [t0, y0] = l[i - 1]; for (let k = 1; k < 6; k++) { const u = k / 6, v = e === 'easeInQuad' ? u * u : e === 'easeOutQuad' ? u * (2 - u) : u * u * (3 - 2 * u); n.push([R(t0 + (t - t0) * u), y0 + (y - y0) * v]); } }
            n.push([t, y]);
        }
        const turn = n.map(([t, y]) => [t, reach(0, y)]);
        return join({ trunk: { position: n.map(([t, y]) => [t, [0, R(y), 0]]) } }, both({ right_forearm: { rotation: turn.map(([t, [f]]) => [t, [0, 0, R(f - F0)]]) }, right_arm: { rotation: turn.map(([t, [, u]]) => [t, [0, 0, R(u - U0)]]) } }));
    };
    // La falda: [t, cuánto se abre, curva]. Cada chapa con un pelín de retraso, para que tiemble al sonar.
    const skirt = (l, low = 0.8, ripple = 0.012) => {
        const out = {};
        for (const kind of ['plate', 'rib']) for (let k = 1; k <= 8; k++) {
            const list = later(l, ripple * ((k * 3) % 8)), f = kind === 'rib' ? 1.15 : 1;
            out[`${kind}_${k}`] = { rotation: keys(...list.map(([t, a, e]) => [t, a * f, 0, 0, e])) };
            if (kind === 'rib' || GONE[k - 1] === undefined || GONE[k - 1] > 1) out[`${kind}_${k}_low`] = { rotation: keys(...later(l, ripple * ((k * 3) % 8) + 0.03).map(([t, a, e]) => [t, a * f * low, 0, 0, e])) };
        }
        return out;
    };
    const swing = l => ({ body: { rotation: keys(...l) } });
    const ropes = (l, lag = 0.07) => Object.assign(both({ right_tie: { rotation: keys(...later(l, lag * 0.5).map(([t, x, z, e]) => [t, x * 1.6, 0, z * 1.4, e])) } }), ...['right', 'left'].map((side, s) => Object.fromEntries(Array.from({ length: ROPE }, (_, i) => [`${side}_rope_${i + 1}`, { rotation: keys(...later(l, (i + 1) * lag + s * 0.03).map(([t, x, z, e]) => [t, x * (0.6 + i * 0.25), 0, z * (0.6 + i * 0.25), e])) }]))));
    // Un golpe contra la chapa del lado k (1 derecha, −1 izquierda) en t: coge impulso al otro lado, pega y rebota.
    const clang = (t, k, a = 40) => [[R(t - 0.26), 0, a * 0.5 * k, 'easeInOutSine'], [t, 0, -a * k, 'easeInQuad'], [R(t + 0.1), 0, -a * 0.62 * k, 'easeOutQuad']];
    const shiver = t => [[t, 0], [R(t + 0.04), 7, 'easeOutQuad'], [R(t + 0.1), -3, 'easeInOutSine'], [R(t + 0.17), 4, 'easeInOutSine'], [R(t + 0.25), -1.5, 'easeInOutSine'], [R(t + 0.34), 0, 'easeInOutSine']];

    // ── En reposo: se mece, y busca. Una bocina mira a un lado, la otra al otro; a mitad se queda quieta un momento, como si te hubiera oído ─
    {
        const L = 6, s = 'easeInOutSine';
        add('idle', L, true, join(swing([[0, 0, 0, 2.4], [1.5, 1, 1.5, -2.4, s], [3, 0, 0, 2, s], [4.5, -1, -1.5, -2.4, s], [L, 0, 0, 2.4, s]]),
            pull([[0, 0], [1.5, 1.2, s], [3, 0, s], [4.5, 1.2, s], [L, 0, s]]),
            neck([[0, 0, -9], [1.5, 7, 10, s], [2.8, -4, -7, s], [3.2, -4, -7], [3.4, 5, -2, s], [4.1, 5, -2], [5, 3, 9, s], [L, 0, -9, s]], 0.06), depth([[0, 2], [1.5, 0, s], [3.2, 4, s], [3.6, -2, s], [4.1, -2], [L, 2, s]]),
            head([[0, 0, 0, 5], [0.8, 4, 34, 0, s], [1.5, 4, 34, 0], [2.3, 2, -38, 4, s], [3.1, 2, -38, 4], [3.36, 12, 0, 0, 'easeOutQuad'], [4.2, 12, 0, 0], [L, 0, 0, 5, s]]),
            jaw([[0, 2], [1.5, 6, s], [3, 2, s], [3.4, 0, s], [4.2, 0], [5, 7, s], [L, 2, s]]),
            both({ right_ear_tip: { scale: keys([0, 1, 1, 1], [3.2, 1, 1, 1], [3.36, 1, 1.18, 1.18, 'easeOutQuad'], [4.2, 1, 1.18, 1.18], [4.7, 1, 1, 1, s], [L, 1, 1, 1]) } }),
            { right_ear: { rotation: keys([0, 0, 0, 0], [0.5, 0, 26, 8, s], [1.4, 0, 26, 8], [1.9, 0, -14, -4, s], [3.1, 0, -14, -4], [3.3, 0, 24, 12, 'easeOutQuad'], [4.2, 0, 24, 12], [L, 0, 0, 0, s]) }, left_ear: { rotation: keys([0, 0, 0, 0], [1.1, 0, 16, 4, s], [2, 0, -28, -8, s], [3.1, 0, -28, -8], [3.3, 0, -24, -12, 'easeOutQuad'], [4.2, 0, -24, -12], [L, 0, 0, 0, s]) } },
            skirt([[0, 0], [1.5, 2.4, s], [3, 0, s], [4.5, 2.4, s], [L, 0, s]], 0.6, 0.05), ropes([[0, 0, -5], [1.5, 3, 5, s], [3, 0, -4, s], [4.5, -3, 5, s], [L, 0, -5, s]], 0.12)));
    }

    // ── El golpe de debajo de ti (24 tics de aviso): recoge la cabeza, se iza con los brazos… y la suelta entera hacia abajo ─
    {
        const L = 2.2, s = 'easeInOutSine', HIT = 1.2;
        add('attack', L, false, join(swing([[0, 0, 0, 0], [0.8, 9, 0, 0, s], [1.02, 10, 0, 0], [HIT, -13, 0, 0, 'easeInQuad'], [1.44, -7, 0, 0, 'easeOutQuad'], [1.8, 3, 0, 0, s], [L, 0, 0, 0, s]]),
            pull([[0, 0], [0.8, 7, s], [1.02, 7.6, s], [HIT, -3, 'easeInQuad'], [1.4, 1, 'easeOutQuad'], [L, 0, s]]),
            neck([[0, 0, 0], [0.8, 26, 0, s], [1.02, 28, 0], [HIT, -30, 0, 'easeInQuad'], [1.42, -12, 0, 'easeOutQuad'], [1.8, 6, 0, s], [L, 0, 0, s]], 0.014), depth([[0, 2], [0.7, 17, s], [1.02, 18], [HIT, -7, 'easeInQuad'], [1.42, -3, 'easeOutQuad'], [L, 2, s]]),
            head([[0, 0, 0, 0], [0.8, -24, 0, 0, s], [1.02, -28, 0, 0], [HIT, 30, 0, 0, 'easeInQuad'], [1.44, 12, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, s]]), jaw([[0, 2], [0.8, 16, s], [1.08, 40, s], [HIT, 0, 'easeInQuad'], [1.4, 4], [L, 2, s]]),
            ears([[0, 0, 0], [0.8, -30, -10, s, 0.85], [1.02, -34, -12, s, 0.85], [HIT, 26, 14, 'easeInQuad', 1.2], [1.6, 8, 4, s], [L, 0, 0, s]]),
            skirt([[0, 0], [0.8, -7, s], [1.02, -8], [HIT, 15, 'easeInQuad'], [1.32, 4, 'easeOutQuad'], [1.44, 9, s], [1.6, 2, s], [L, 0, s]]), ropes([[0, 0, 0], [0.8, -10, 0, s], [1.02, -11, 0], [1.24, 20, 3, 'easeOutQuad'], [1.6, -10, -2, s], [L, 0, 0, s]], 0.06)));
    }

    // ── Los anillos: la cabeza pega en la chapa de un lado y en la del otro, y a cada golpe tiembla la campana entera ─
    {
        const L = 2.6, s = 'easeInOutSine', H = [0.7, 1.2, 1.7];
        const hits = H.flatMap((t, i) => clang(t, i % 2 ? -1 : 1)), bells = H.flatMap(shiver);
        add('cast', L, false, join(swing([[0, 0, 0, 0], [0.44, 0, 0, -5, s], [H[0], 0, 0, 7, 'easeInQuad'], [0.94, 0, 0, 5, s], [H[1], 0, 0, -7, 'easeInQuad'], [1.44, 0, 0, -5, s], [H[2], 0, 0, 8, 'easeInQuad'], [2.1, 0, 0, -3, s], [L, 0, 0, 0, s]]),
            pull([[0, 0], [0.44, 4, s], [2, 4], [L, 0, s]]), neck([[0, 0, 0], ...hits, [2.2, 0, 10, s], [L, 0, 0, s]], 0.01), depth([[0, 2], [0.44, 13, s], [1.8, 13], [2.3, 0, s], [L, 2, s]]),
            head([[0, 0, 0, 0], ...hits.map(([t, , z, e]) => [t, 0, 0, -z * 0.4, e]), [L, 0, 0, 0, s]]), jaw([[0, 2], ...H.flatMap(t => [[R(t - 0.05), 2], [R(t + 0.08), 30, 'easeOutQuad'], [R(t + 0.3), 4, s]]), [L, 2]]),
            ears([[0, 0, 0], [0.5, -40, -14, s, 0.8], [1.8, -40, -14, s, 0.8], [2.2, 14, 6, s, 1.1], [L, 0, 0, s]]), skirt([[0, 0], ...bells, [L, 0]], 1.1, 0.008), ropes([[0, 0, 0], [0.7, 0, -10, s], [1.2, 0, 12, s], [1.7, 0, -12, s], [2.2, 0, 7, s], [L, 0, 0, s]], 0.05)));
    }

    // ── El tañido (54 tics): tres toques, y después baja la cabeza del todo, abre las bocinas y no se mueve nada ─
    {
        const L = 3.4, s = 'easeInOutSine', H = [0.06, 0.9, 1.8], END = 2.7;
        add('listen', L, false, join(swing([[0, 0, 0, 0], [H[0], 0, 0, 4, 'easeInQuad'], [0.5, 0, 0, -3, s], [H[1], 0, 0, -4, 'easeInQuad'], [1.4, 0, 0, 2, s], [H[2], 0, 0, 2, 'easeInQuad'], [2.1, 0, 0, 0, s], [END, 0, 0, 0], [L, 0, 0, 0]]),
            pull([[0, 0], [1.7, 0], [2.1, -4.4, s], [END, -4.4], [L, 0, s]]),
            neck([[0, 0, 0], [H[0], 0, -34, 'easeInQuad'], [0.18, 0, -18, 'easeOutQuad'], [0.6, 0, 14, s], [H[1], 0, 36, 'easeInQuad'], [1.02, 0, 20, 'easeOutQuad'], [1.5, 0, -12, s], [H[2], 0, -30, 'easeInQuad'], [2.12, 0, 0, s], [END, 0, 0], [2.8, -14, 0, 'easeOutQuad'], [L, 0, 0, s]], 0.006), depth([[0, 2], [H[0], 12, 'easeInQuad'], [1.76, 12], [2.14, -9, s], [END, -9], [L, 2, s]]),
            head([[0, 0, 0, 0], [1.8, 0, 0, 0], [2.1, 14, 0, 0, s], [2.28, 14, 0, 0], [2.44, 14, 24, 0, s], [END, 14, 24, 0], [2.78, 26, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, s]]), jaw([[0, 2], [0.12, 26, 'easeOutQuad'], [0.4, 3, s], [0.94, 26, 'easeOutQuad'], [1.3, 3, s], [1.86, 24, 'easeOutQuad'], [2.1, 0, s], [END, 0], [2.8, 34, 'easeOutQuad'], [L, 2, s]]),
            ears([[0, 0, 0], [0.3, -26, -8, s, 0.9], [1.8, -26, -8, s, 0.9], [2.1, 16, 14, 'easeOutQuad', 1.34], [END, 16, 14, s, 1.34], [2.84, 10, 4, s, 1.1], [L, 0, 0, s]]),
            skirt([[0, 0], ...H.flatMap(shiver).slice(1), [2.3, 6, s], [END, 6], [L, 0, s]], 1, 0.008), ropes([[0, 0, 0], [0.4, 0, -8, s], [1.1, 0, 9, s], [1.9, 0, -5, s], [2.2, 0, 0, s], [END, 0, 0], [L, 0, 0]], 0.03)));
    }

    // ── A mitad de camino: se iza hasta arriba, abre las costillas como una mano y grita ─
    {
        const L = 2.4, s = 'easeInOutSine';
        add('phase2', L, false, join(swing([[0, 0, 0, 0], [0.6, 6, 0, 0, s], [0.8, -4, 0, 0, 'easeOutQuad'], [1.7, -4, 0, 0], [L, 0, 0, 0, s]]), pull([[0, 0], [0.6, 8, s], [0.8, -4, 'easeInQuad'], [1.7, -4], [L, 0, s]]),
            neck([[0, 0, 0], [0.6, 16, 0, s], [0.8, -20, 0, 'easeInQuad'], [1.1, -16, 8, s], [1.4, -18, -8, s], [1.7, -16, 0, s], [L, 0, 0, s]], 0.014), depth([[0, 2], [0.6, 18, s], [0.8, -4, 'easeInQuad'], [1.7, -4], [L, 2, s]]),
            head([[0, 0, 0, 0], [0.6, 20, 0, 0, s], [0.8, -34, 0, 0, 'easeOutQuad'], [1.7, -30, 0, 0], [L, 0, 0, 0, s]]), jaw([[0, 2], [0.6, 0, s], [0.82, 46, 'easeOutQuad'], [1.7, 42], [2, 4, s], [L, 2]]),
            ears([[0, 0, 0], [0.6, -36, -12, s, 0.8], [0.84, 30, 20, 'easeOutQuad', 1.3], [1.7, 26, 16, s, 1.3], [L, 0, 0, s]]), skirt([[0, 0], [0.6, -9, s], [0.82, 30, 'easeOutQuad'], [0.94, 23, s], [1.06, 28, s], [1.7, 25, s], [2.05, -3, s], [L, 0, s]], 0.7), ropes([[0, 0, 0], [0.6, -6, 0, s], [0.86, 24, 6, 'easeOutQuad'], [1.3, 10, -6, s], [L, 0, 0, s]], 0.06)));
    }

    // ── Se vuelve a dormir: no muere. Guarda la cabeza, cierra la campana y se queda colgando ─
    {
        const L = 3, s = 'easeInOutSine';
        add('death', L, 'hold', join(swing([[0, 0, 0, 0], [0.6, 0, 0, 6, s], [1.2, 0, 0, -4, s], [1.8, 0, 0, 2, s], [2.4, 0, 0, -0.8, s], [L, 0, 0, 0, s]]), pull([[0, 0], [0.8, -2, s], [2.2, -5, s], [L, -5]]),
            neck([[0, 0, 0], [0.6, 0, 24, s], [1.2, 0, -14, s], [1.8, 0, 6, s], [2.4, 0, 0, s], [L, 0, 0]], 0.05), depth([[0, 2], [0.8, 6, s], [2.4, 24, s], [L, 24]]), head([[0, 0, 0, 0], [0.7, 10, 20, 0, s], [1.5, 4, 0, 0, s], [L, 0, 0, 0]]), jaw([[0, 2], [0.7, 16, s], [1.6, 0, s], [L, 0]]),
            ears([[0, 0, 0], [0.7, 18, 6, s, 1.1], [2, -44, -20, s, 0.7], [L, -44, -20, s, 0.7]]), skirt([[0, 0], [0.8, 4, s], [2.4, -12, s], [L, -12]], 0.9, 0.03), ropes([[0, 0, 0], [0.7, 0, -9, s], [1.4, 0, 6, s], [2.1, 0, -3, s], [L, 0, 0, s]], 0.1)));
    }
};
