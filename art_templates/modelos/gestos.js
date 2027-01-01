// Ayudas para escribir animaciones: poner lo mismo en los dos lados, abrir un abanico de plumas, mover una cadena de tramos.
'use strict';
const { wave, mirrorTrack } = require('./taller');

// Pone en los dos lados lo que se diga del derecho.
const both = bones => {
    const out = {};
    for (const name in bones) {
        out[name] = bones[name];
        if (!name.includes('right')) continue;
        const o = out[name.replace('right', 'left')] = {};
        for (const ch in bones[name]) o[ch] = mirrorTrack(bones[name][ch], ch);
    }
    return out;
};

// keys([t, x, y, z, curva], …)
const keys = (...list) => list.map(([t, x, y, z, e]) => [t, [x, y, z], e]);

// Las cinco plumas largas de la punta: k = 0 cerradas, 1 abiertas del todo.
const FAN = [6, 14, 24, 34, 44];
const fan = list => {
    const out = {};
    FAN.forEach((a, i) => { out[`right_quill_${i + 1}`] = { rotation: list.map(([t, k, e]) => [t, [0, -a * (1 - k), 0], e]) }; });
    return out;
};

// Una cola de tramos (<name>_1, _2…): cada uno va un poco después que el anterior y se mueve algo más.
const chain = (name, count, length, amp, turns, lift = 0) => {
    const out = {};
    for (let i = 1; i <= count; i++) out[`${name}_${i}`] = { rotation: wave(length, [amp * 0.35, amp * (0.5 + i * 0.16), 0], { phase: i * 0.13, turns, base: [i === 1 ? lift : lift * 0.25, 0, 0] }) };
    return out;
};

// Mechones o plumas que ondean uno detrás de otro.
const ripple = (names, length, amp, turns, lean = 0) => {
    const out = {};
    names.forEach((b, i) => { out[b] = { rotation: wave(length, [amp, 0, amp * 0.7], { phase: i * 0.14, turns, base: [lean, 0, 0] }) }; });
    return out;
};

// Las alas, de una postura a otra: [[segundo, { arm, mid, tip, open }, curva], …]. El brazo va primero, y la muñeca y los dedos detrás, lag segundos después cada uno.
const wing = (L, list, lag = 0.02) => {
    const late = (t, d) => t === 0 || t === L ? t : Math.round(Math.min(L - 0.01, t + d) * 100) / 100, col = (p, d) => ({ rotation: list.map(([t, w, e]) => [late(t, d), w[p], e]) });
    return both({ right_wing: col('arm', 0), right_wing_mid: col('mid', lag), right_wing_tip: col('tip', lag * 2), ...fan(list.map(([t, w, e]) => [late(t, lag * 2), w.open, e])) });
};

const ramp = (t, a, b) => Math.max(0, Math.min(1, (t - a) / (b - a)));

module.exports = { both, keys, fan, chain, ripple, ramp, wing };
