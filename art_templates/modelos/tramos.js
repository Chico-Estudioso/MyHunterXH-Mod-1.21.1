// Lo que se dobla por tramos: cuellos, colas, tentáculos y cuerpos de serpiente. Cada tramo es un hueso que cuelga del anterior.
//
//     chain(m, { name: 'neck', parent: 'body', from: [0, 6, -3], toward: [0, 1, 0], count: 5, len: 5, thick: i => 5 - i * 0.5, turn: [[-40, 0, 0], …] });
//     onda(names('neck', 5), 4, [3, 0, 2], { lag: 0.1 })          ← una ola que lo recorre
//     latigo(names('neck', 5), 1, { wind: [0.3, 18], hit: [0.42, -24], hold: 0.5 })    ← se recoge, pega y vuelve
//
// Hacia arriba (toward [0, 1, 0]), +x lo echa atrás y -x adelante. Hacia atrás ([0, 0, 1]), +x lo baja. En los dos, +y y +z van a los lados.
'use strict';
const { wave, round } = require('./taller');

const pick = (v, i) => typeof v === 'function' ? v(i) : Array.isArray(v) ? v[Math.min(i, v.length - 1)] : v;
const names = (name, count) => Array.from({ length: count }, (_, i) => `${name}_${i + 1}`);

// floor: los tramos finos bajan hasta apoyarse donde se apoya el primero. Devuelve dónde acaba, con todo derecho: ahí va la cabeza.
const chain = (m, { name, parent, from, toward, count, len, thick, turn = [], mat = 'fur', opt = {}, floor = false, inflate = 0.1 }) => {
    const axis = toward.findIndex(v => v), sign = toward[axis], T = i => Math.max(1, Math.round(pick(thick, i)));
    let at = from.slice(), up = parent;
    for (let i = 0; i < count; i++) {
        const bone = `${name}_${i + 1}`, L = Math.max(2, Math.round(pick(len, i))), t = T(i), size = [t, t, t], corner = at.map(v => v - t / 2);
        // Un píxel más largo que su sitio: al doblarse no se abre hueco entre uno y otro.
        size[axis] = L + 1;
        corner[axis] = sign > 0 ? at[axis] - 0.5 : at[axis] - L - 0.5;
        if (floor && axis !== 1) corner[1] -= (T(0) - t) / 2;
        m.bone(bone, up, at.slice(), pick(turn, i) && turn[i] ? turn[i] : [0, 0, 0]);
        m.box(bone, bone, corner, size, mat, { i: inflate + (i % 2 ? 0 : 0.06), sheet: name, opt: { ...(mat === 'hair' || mat === 'feather' ? { flow: axis === 1 ? 'y' : 'z' } : {}), ...opt } });
        at = at.map((v, k) => k === axis ? v + sign * L : v);
        up = bone;
    }
    return { end: at, last: up };
};

// Una ola que baja por los tramos. lag: cuánto tarda en pasar de uno a otro, en vueltas; grow: cuánto más se mueve cada uno que el anterior.
// Si va por el suelo como una serpiente, avanza (largo del tramo / lag) píxeles por vuelta: con esa velocidad no patina.
const onda = (list, length, amp, { turns = 1, lag = 0.12, grow = 0, phase = 0, base = null } = {}) => {
    const out = {};
    list.forEach((b, i) => { out[b] = { rotation: wave(length, amp.map(v => v * (1 + grow * i)), { turns, phase: phase + i * lag, base: base ? pick(base, i) : [0, 0, 0] }) }; });
    return out;
};

// Un golpe de látigo: se recoge, sale, se queda un momento y vuelve; cada tramo, un poco después que el anterior.
// wind, hit: [segundo, grados, curva]. Los grados: un número (en x), una lista con uno por tramo o una función del tramo. lag, en segundos.
const latigo = (list, length, { wind, hit, hold = null, lag = 0.015, lagBack = 0.03 }) => {
    const out = {}, V = v => { const p = Array.isArray(v) ? v : [v, 0, 0]; return p.slice(); };
    list.forEach((b, i) => {
        const w = V(pick(wind[1], i)), h = V(pick(hit[1], i)), end = hold || hit[0] + 0.12, R = v => round(v, 3);
        out[b] = { rotation: [[0, [0, 0, 0]], [R(wind[0] - 0.06 + i * lag), w, wind[2] || 'easeInOutSine'], [R(hit[0] - 0.08 + i * lag), w.map(v => v * 1.08)],
            [R(hit[0] + i * lag), h, hit[2] || 'easeInQuad'], [R(end + i * lag), h.map(v => v * 0.85), 'easeOutQuad'], [R(Math.min(length - 0.02, end + (length - end) * 0.75 + i * lagBack)), h.map(v => v * -0.06), 'easeInOutSine'], [length, [0, 0, 0], 'easeInOutSine']] };
    });
    return out;
};

module.exports = { chain, onda, latigo, names };
