// Los gestos sueltos de quien anda a cuatro patas, para no escribirlos hueso a hueso: la cabeza, las orejas, el pelo del lomo, la cola, quedarse plantado y echarse.
//
//     const base = require('./cuatro_patas')(m, {…});
//     const { set, face, ears, hackles, sway, tailTo, planted, lie } = require('./gestos4')(base)({ tail: 4, mane: 3 });
//     ...face([t, cuello, nuca, cabeza, boca, girar, torcer, curva], …)      ...ears([t, hacia atrás, curva], …)      ...tailTo([t, subir, de lado, curva], …)
//     ...planted(L, cuerpo, 'back_right', …)   ← esas patas no se mueven del sitio, haga lo que haga el cuerpo
//
// Lo usan las alfas (alfa.js) y el lobo que lleva a alguien (form_wolf_mueve.js).
'use strict';
const { wave } = require('./taller');
const SIDES = ['right', 'left'], R = v => Math.round(v * 1000) / 1000;

module.exports = base => ({ tail = 5, mane = 3, still = () => ({ y: 0, z: 0 }) } = {}) => {
    const T = Array.from({ length: tail }, (_, i) => i + 1);
    return {
        set: (name, bones) => Object.assign(base.animations[name].bones, bones),
        planted: (L, body, ...who) => Object.assign({}, ...who.map(p => base.legs.solve(p, L, 0.02, body, still))),
        // La cabeza entera: [t, cuello, nuca, cabeza, boca, girar, torcer, curva]. Con girar en + mira a su derecha.
        face: (...list) => {
            const col = f => list.map(([t, n, k, h, j, turn = 0, tilt = 0, e]) => [R(t), f(n, k, h, j, -turn, tilt), e]);
            return { neck: { rotation: col((n, k, h, j, y) => [n, y * 0.4, 0]) }, neck_top: { rotation: col((n, k, h, j, y) => [k, y * 0.3, 0]) }, head: { rotation: col((n, k, h, j, y, z) => [h, y * 0.3, z]) }, jaw: { rotation: col((n, k, h, j) => [-j, 0, 0]) } };
        },
        // Echada como una esfinge. drop: lo que baja hasta que la panza toca el suelo; elbow: lo que echa el codo atrás; back: dónde queda el pie de atrás
        lie: (L, { drop, elbow = 44, back = -3, cannon = 78, breath = 0.3 }) => {
            const body = { body: { position: wave(L, [0, breath, 0], { turns: 2, base: [0, -drop, 0] }) } }, still2 = v => ({ rotation: [[0, v], [L, v]] });
            return { ...body, ...Object.assign({}, ...SIDES.map((s, i) => ({
                [`front_${s}_leg`]: still2([-elbow, 0, 0]), [`front_${s}_shin`]: still2([elbow + 86 - i * 6, 0, 0]), [`front_${s}_hoof`]: still2([-86 + i * 6, 0, 0]),
                ...base.legs.solve(`back_${s}`, L, L / 24, body, () => ({ y: 0, z: back, cannon })),
            }))) };
        },
        ears: (...list) => Object.fromEntries(SIDES.map(s => [`${s}_ear`, { rotation: list.map(([t, back, e]) => [t, [back, 0, 0], e]) }])),
        hackles: (...list) => Object.fromEntries(Array.from({ length: mane }, (_, i) => [`mane_${i + 1}`, { rotation: list.map(([t, k, e]) => [t, [-24 * k, 0, 0], e]) }])),
        // La cola cuelga del primer hueso: «up» son los grados que la levanta; los demás solo la curvan
        sway: (L, amp, turns, up) => Object.fromEntries(T.map(i => [`tail_${i}`, { rotation: wave(L, [amp * 0.3, amp * (0.5 + i * 0.16), 0], { phase: i * 0.13, turns, base: [i === 1 ? -up : up * 0.12, 0, 0] }) }])),
        tailTo: (...list) => Object.fromEntries(T.map(i => [`tail_${i}`, { rotation: list.map(([t, up, side = 0, e]) => [R(t ? t + (i - 1) * 0.02 : 0), [i === 1 ? -up : up * 0.08, side * (0.6 + i * 0.2), 0], e]) }])),
    };
};
