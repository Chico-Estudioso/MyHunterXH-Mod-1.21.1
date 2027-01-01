// Cómo se mueve la orca: con todo el cuerpo y de arriba abajo, como las ballenas, no de lado como los peces. Cabecea, y la ola baja por el lomo hasta las palas de la cola, que llegan las últimas.
// Donde va quien monta (seat) es lo que menos se mueve. En el agua no hay pisadas que casar: a más velocidad, la misma vuelta más deprisa.
//
// «leap» acaba entrando de cabeza; «stranded» es en tierra, con la panza en el suelo. El chorro (spout y drop_N) está siempre a tamaño casi cero menos en «blow», y por eso va en todas.
'use strict';
const { wave, mirrored } = require('./taller');
const { both, keys, ramp } = require('./gestos');

module.exports = (m, s, { REST, DROPS }) => {
    const TAU = Math.PI * 2, NAMES = s.names('tail', 4), NONE = 0.002, R = v => Math.round(v * 1000) / 1000;
    const shut = L => Object.fromEntries(['spout', 'spout_top', ...DROPS.map((_, i) => `drop_${i + 1}`)].map(b => [b, { scale: [[0, [NONE, NONE, NONE]], [L, [NONE, NONE, NONE]]] }]));
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones: { ...shut(length), ...bones } }; };
    // La cola: una ola que baja, y crece hacia la punta. amp, en grados la punta; lift, lo que la levanta entera; side, de lado
    const beat = (L, turns, amp, { lag = 0.13, lift = 0, side = 0, from = 0 } = {}) => s.flow(NAMES, 1, REST, L, t => REST.map(([x, y], i) => [x + lift * (i + 1) / 4 + amp * (0.28 + i * 0.24) * Math.sin(TAU * (turns * t / L - from - i * lag)), y + side * (0.3 + i * 0.25) * Math.sin(TAU * (t / L - i * 0.1))]), { turns, each: 16 });
    const bend = (...l) => s.poses(NAMES, 1, REST, l.map(([t, a, b = a, e]) => [t, REST.map(([x, y], i) => [x + [a, a, b, b][i] * (i + 1) / 4, y]), e])); // de una postura a otra: lo que sube la primera mitad y lo que sube la punta
    const palm = (L, turns, amp, from) => ({ fluke: { rotation: wave(L, [amp, 0, 0], { turns, phase: from }) } }); // las palas: se quedan atrás y al final dan el latigazo
    const fins = (...l) => both({ right_fin: { rotation: keys(...l.map(([t, x, y, z, , e]) => [t, x, y, z, e])) }, right_fin_tip: { rotation: keys(...l.map(([t, , , , tip, e]) => [R(t ? Math.min(l[l.length - 1][0], t + 0.03) : 0), 0, 0, tip, e])) } });
    const row = (L, turns, [x, y, z], [ax, ay, az], tip = 8) => both({ right_fin: { rotation: wave(L, [ax, ay, az], { turns, base: [x, y, z] }) }, right_fin_tip: { rotation: wave(L, [0, 0, tip], { turns, phase: 0.2 }) } });
    const lids = (...l) => both({ right_lid: { position: keys(...l.map(([t, k, e]) => [t, 0, -2 * k, 0, e])) } });
    const blink = (...at) => at.flatMap(t => [[t, 0], [R(t + 0.08), 1, 'easeOutQuad'], [R(t + 0.14), 1], [R(t + 0.26), 0, 'easeInOutSine']]);
    const jaw = (...l) => ({ jaw: { rotation: keys(...l.map(([t, k, e]) => [t, -k, 0, 0, e])) } });
    const dorsal = (L, turns, amp, lean = 0) => ({ dorsal: { rotation: wave(L, [amp * 0.4, 0, amp], { turns, phase: 0.15, base: [lean, 0, 0] }) } });

    // ── Flotando: sube y baja, rema despacio, mira a los lados y suelta unos chasquidos ─
    {
        const L = 5;
        add('idle', L, true, {
            body: { position: wave(L, [0, 0.9, 0], { turns: 2 }), rotation: wave(L, [1.6, 0, 3], { second: [1.4, 0, 0], phase: 0.1 }) },
            head: { rotation: keys([0, 0, 0, 0], [0.8, 2, -12, 2, 'easeInOutSine'], [1.7, 1, -14, 2], [2.4, 3, 0, 0, 'easeInOutSine'], [2.7, 7, 4, 0, 'easeInOutSine'], [3.3, 7, 5, 0], [3.9, 0, 12, -2, 'easeInOutSine'], [4.4, 0, 12, -2], [L, 0, 0, 0, 'easeInOutSine']) },
            ...jaw([0, 2], [2.5, 2], [2.66, 13, 'easeOutQuad'], [2.76, 4, 'easeInQuad'], [2.88, 15, 'easeOutQuad'], [2.98, 4, 'easeInQuad'], [3.1, 12, 'easeOutQuad'], [3.24, 1, 'easeInQuad'], [L, 2, 'easeInOutSine']),
            ...beat(L, 2, 9, { side: 5 }), ...palm(L, 2, 7, 0.45), ...row(L, 2, [0, 0, 0], [10, 8, 10], 9), ...lids([0, 0], ...blink(0.7, 2.3, 3.85), [L, 0]), ...dorsal(L, 2, 2.4),
        });
    }
    // ── Nadando: el cuerpo entero es una ola. La cabeza va al revés que el lomo, para que quien monta no cabecee ─
    {
        const L = 1;
        add('swim', L, true, {
            body: { position: wave(L, [0, 0.9, 0], { phase: 0.05 }), rotation: wave(L, [4, 0, 1.4], { phase: 0.1 }) }, head: { rotation: wave(L, [-5, 0, 0], { phase: 0.16 }) },
            ...jaw([0, 0], [L, 0]), ...beat(L, 1, 30, { from: 0.14 }), ...palm(L, 1, 24, 0.6), ...row(L, 1, [0, -24, 0], [9, 6, 10], 12), ...lids([0, 0], [L, 0]), ...dorsal(L, 1, 3, 3),
        });
    }
    // ── A toda velocidad: los remos pegados, el morro cerrado y coletazos cortos y muy seguidos ─
    {
        const L = 0.4;
        add('dash', L, true, {
            body: { position: wave(L, [0, 0.5, 0], { phase: 0.05 }), rotation: wave(L, [3, 0, 2.6], { phase: 0.1, base: [-1, 0, 0] }) }, head: { rotation: wave(L, [-3.6, 0, 0], { phase: 0.18, base: [3, 0, 0] }) },
            ...jaw([0, 0], [L, 0]), ...beat(L, 1, 26, { from: 0.14, lag: 0.15 }), ...palm(L, 1, 28, 0.62), ...row(L, 1, [0, -58, -10], [3, 3, 4], 6), ...lids([0, 0.45], [L, 0.45]), ...dorsal(L, 1, 3, 9),
        });
    }
    // ── Varada: la panza en el suelo. Respira hondo, intenta levantarse con los remos, da dos coletazos y se rinde un momento ─
    {
        const L = 3;
        add('stranded', L, true, {
            body: { position: keys([0, 0, -1, 0], [0.45, 0, -0.7, 0, 'easeInOutSine'], [0.9, 0, -1, 0, 'easeInOutSine'], [1.15, 0, 0.1, 0, 'easeOutQuad'], [1.4, 0, -1, 0, 'easeInQuad'], [1.72, 0, -0.1, 0, 'easeOutQuad'], [1.95, 0, -1, 0, 'easeInQuad'], [L, 0, -1, 0]),
                rotation: keys([0, 0, 0, 3, undefined], [0.45, 0, 0, 2, 'easeInOutSine'], [0.9, 0, 0, 3, 'easeInOutSine'], [1.15, 5, 0, -3, 'easeOutQuad'], [1.4, 0, 0, -5, 'easeInQuad'], [1.72, 4, 0, 4, 'easeOutQuad'], [1.95, 0, 0, 5, 'easeInQuad'], [2.4, 0, 0, 3, 'easeInOutSine'], [L, 0, 0, 3]) },
            head: { rotation: keys([0, 0, 0, 0], [0.45, 2, 0, 0, 'easeInOutSine'], [0.9, 0, 0, 0, 'easeInOutSine'], [1.15, 12, -8, 0, 'easeOutQuad'], [1.4, 1, -4, 0, 'easeInQuad'], [1.72, 11, 9, 0, 'easeOutQuad'], [1.97, 0, 5, 0, 'easeInQuad'], [2.5, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...jaw([0, 1], [0.45, 6, 'easeInOutSine'], [0.9, 1, 'easeInOutSine'], [1.15, 15, 'easeOutQuad'], [1.4, 3, 'easeInQuad'], [1.72, 13, 'easeOutQuad'], [1.97, 1, 'easeInQuad'], [2.45, 7, 'easeInOutSine'], [L, 1, 'easeInOutSine']),
            ...bend([0, 2, 4], [0.9, 4, 8, 'easeInOutSine'], [1.15, 26, 52, 'easeOutQuad'], [1.38, 1, 0, 'easeInQuad'], [1.48, 4, 9, 'easeOutQuad'], [1.72, 24, 48, 'easeOutQuad'], [1.95, 1, 0, 'easeInQuad'], [2.06, 3, 6, 'easeOutQuad'], [2.4, 2, 4, 'easeInOutSine'], [L, 2, 4]),
            fluke: { rotation: keys([0, 0, 0, 0], [1.05, -14, 0, 0, 'easeInOutSine'], [1.22, -8, 0, 0], [1.4, 12, 0, 0, 'easeInQuad'], [1.55, 0, 0, 0, 'easeOutQuad'], [1.66, -12, 0, 0, 'easeInOutSine'], [1.97, 10, 0, 0, 'easeInQuad'], [2.2, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...fins([0, 0, 0, 17, 4], [0.9, 0, 0, 19, 6, 'easeInOutSine'], [1.15, 0, 10, 11, -14, 'easeOutQuad'], [1.4, 0, 0, 20, 8, 'easeInQuad'], [1.72, 0, 10, 12, -12, 'easeOutQuad'], [1.95, 0, 0, 20, 8, 'easeInQuad'], [L, 0, 0, 17, 4, 'easeInOutSine']),
            ...lids([0, 0.5], [0.9, 0.5], [1.1, 0, 'easeOutQuad'], [1.9, 0], [2.2, 0.8, 'easeInOutSine'], [2.6, 0.8], [L, 0.5, 'easeInOutSine']), ...dorsal(L, 1, 2, 2),
        });
    }
    // ── El salto: se encoge, da el coletazo, sale con el morro al cielo, se arquea arriba del todo y entra de cabeza ─
    {
        const L = 1.2;
        add('leap', L, false, {
            body: { position: keys([0, 0, 0, 0], [0.12, 0, -1.6, 1.6, 'easeOutQuad'], [0.3, 0, 2, -2, 'easeOutQuad'], [0.62, 0, 3, 0, 'easeInOutSine'], [0.98, 0, 0.6, -1, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.12, -7, 0, 0, 'easeOutQuad'], [0.3, 32, 0, 4, 'easeOutQuad'], [0.46, 26, 0, 7, 'easeInOutSine'], [0.7, -4, 0, 5, 'easeInOutSine'], [0.96, -32, 0, 0, 'easeInOutSine'], [1.06, -30, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            head: { rotation: keys([0, 0, 0, 0], [0.12, -8, 0, 0, 'easeOutQuad'], [0.3, 12, 0, 0, 'easeOutQuad'], [0.5, 8, 0, 0], [0.74, -14, 0, 0, 'easeInOutSine'], [0.98, -10, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            ...jaw([0, 0], [0.24, 0], [0.42, 20, 'easeOutQuad'], [0.66, 17], [0.84, 0, 'easeInOutSine'], [L, 0]),
            ...bend([0, 0], [0.12, 26, 44, 'easeOutQuad'], [0.26, -26, -56, 'easeInQuad'], [0.42, -10, -20, 'easeOutQuad'], [0.62, -26, -40, 'easeInOutSine'], [0.84, -14, -10, 'easeInOutSine'], [1, 18, 34, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']),
            fluke: { rotation: keys([0, 0, 0, 0], [0.12, -18, 0, 0, 'easeOutQuad'], [0.22, 30, 0, 0, 'easeInQuad'], [0.34, -12, 0, 0, 'easeOutQuad'], [0.62, 12, 0, 0, 'easeInOutSine'], [0.96, -16, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            ...fins([0, 0, 0, 0, 0], [0.12, 0, 12, -16, -10, 'easeOutQuad'], [0.3, 0, -40, 6, 8, 'easeOutQuad'], [0.58, 0, 4, 24, 16, 'easeInOutSine'], [0.96, 0, -44, 0, -6, 'easeInOutSine'], [L, 0, 0, 0, 0, 'easeInOutSine']),
            ...lids([0, 0], [0.9, 0], [0.98, 1, 'easeOutQuad'], [1.08, 1], [L, 0, 'easeInOutSine']), dorsal: { rotation: keys([0, 0, 0, 0], [0.3, 12, 0, 0, 'easeOutQuad'], [0.66, -4, 0, 4, 'easeInOutSine'], [0.98, 8, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }
    // ── El soplo: asoma el lomo, aprieta y suelta el chorro, que sube, se abre y cae en gotas ─
    {
        const L = 0.8, IN = 0.2;
        add('blow', L, false, {
            body: { position: keys([0, 0, 0, 0], [0.14, 0, -0.8, 0, 'easeOutQuad'], [0.26, 0, 1.3, 0, 'easeOutBack'], [0.5, 0, 0.8, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']), rotation: keys([0, 0, 0, 0], [0.14, 2, 0, 0, 'easeOutQuad'], [0.26, -5, 0, 0, 'easeOutBack'], [0.5, -3, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            head: { rotation: keys([0, 0, 0, 0], [0.14, 7, 0, 0, 'easeOutQuad'], [0.25, -8, 0, 0, 'easeOutBack'], [0.5, -5, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, ...jaw([0, 0], [0.14, 5, 'easeOutQuad'], [0.24, 0, 'easeInQuad'], [L, 0]),
            spout: { scale: keys([0, NONE, NONE, NONE], [IN - 0.02, NONE, NONE, NONE], [IN, 0.7, 0.2, 0.7], [0.3, 1, 1.15, 1, 'easeOutQuad'], [0.46, 0.8, 0.9, 0.8, 'easeInOutSine'], [0.62, 0.3, 0.1, 0.3, 'easeInQuad'], [0.64, NONE, NONE, NONE], [L, NONE, NONE, NONE]) },
            spout_top: { scale: keys([0, NONE, NONE, NONE], [0.22, NONE, NONE, NONE], [0.24, 0.3, 0.3, 0.3], [0.36, 1, 1.1, 1, 'easeOutQuad'], [0.5, 1.35, 0.7, 1.35, 'easeInOutSine'], [0.6, 1.5, 0.2, 1.5, 'easeInQuad'], [0.62, NONE, NONE, NONE], [L, NONE, NONE, NONE]), rotation: keys([0, 0, 0, 0], [0.24, 0, 0, 0], [0.6, 0, 50, 0]) },
            ...Object.fromEntries(DROPS.map(([x, z], i) => { const t0 = R(0.3 + i * 0.02), end = R(0.68 + i * 0.02); return [`drop_${i + 1}`, {
                position: keys([0, 0, 0, 0], [t0, 0, 0, 0], [R(t0 + 0.12), x * 1.1, 4 + i % 3, z * 1.1, 'easeOutQuad'], [end, x * 2.2, -7 - i % 2 * 2, z * 2.2, 'easeInQuad'], [L, x * 2.2, -7 - i % 2 * 2, z * 2.2]),
                scale: keys([0, NONE, NONE, NONE], [R(t0 - 0.02), NONE, NONE, NONE], [t0, 1, 1, 1], [R(end - 0.04), 0.9, 0.9, 0.9], [end, NONE, NONE, NONE, 'easeInQuad'], [L, NONE, NONE, NONE]) }]; })),
            ...bend([0, 0], [0.14, 8, 14, 'easeOutQuad'], [0.3, -10, -18, 'easeOutQuad'], [0.55, 4, 8, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']), fluke: { rotation: keys([0, 0, 0, 0], [0.18, -8, 0, 0, 'easeInOutSine'], [0.34, 12, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
            ...fins([0, 0, 0, 0, 0], [0.14, 0, 0, 10, 6, 'easeOutQuad'], [0.28, 0, 4, -12, -8, 'easeOutQuad'], [L, 0, 0, 0, 0, 'easeInOutSine']), ...lids([0, 0], [0.18, 0], [0.24, 1, 'easeOutQuad'], [0.42, 1], [0.6, 0, 'easeInOutSine'], [L, 0]), ...dorsal(L, 1, 3),
        });
    }
};
