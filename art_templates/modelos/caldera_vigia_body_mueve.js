// Cómo se mueve la máquina de la Caldera apagada: pesa, y la presión manda. Antes de cada golpe sube la aguja, y después suelta humo. El farol mira primero y el cuerpo va detrás. Cómo se escribe una postura, en jefe.js.
// Lo suyo: lid: [grados que tiene subida la visera: 0, cerrada]. fire: [presión de 0 a 1 (la aguja y el humo), grados que se abre la puerta del horno, luz del farol y del fuego de 0 a 1].
'use strict';
const { wave } = require('./taller'), { at } = require('./patas'), { rnd } = require('./persona')(new (require('./taller').Model)('nada', [16, 16])), d = require('./donde');
const { more, of, hands } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack';

module.exports = (m, { chains, smoke }) => {
    for (const b of ['left_index', 'left_fingers', 'left_thumb']) m.bones.push({ name: b, parent: 'left_hand', pivot: [-22, 22.6, 0], rot: [0, 0, 0], empty: true }); // la pala no tiene dedos: se quitan al acabar
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const T = require('./tela').of(m, { floor: 0.3 });
    for (const [names, tip, o] of chains) T.hang(names, { tip, ...o });
    for (const [n, k] of [['right', 1], ['left', -1]]) { T.solid(n + '_leg', [7.4 * k, 30, 0], [8 * k, 17.5, -1], 4, 4); T.solid(n + '_shin', [8 * k, 17.5, -1], [8 * k, 6, 0.6], 4, 4); }

    const { to } = hands(m), OWN = { ...T.own, lid: [58], fire: [0.35, 0, 1] };
    const dress = (out, times, info) => {
        const fire = out.fire || [[0, OWN.fire]], lid = out.lid || [[0, OWN.lid]], L = info.length, fine = d.every(0, L, 0.05), loop = info.loop === true; delete out.fire; delete out.lid;
        const turn = j => loop && j === fine.length - 1 ? 0 : j, each = f => fine.map((t, j) => [t, f(at(fire, t), turn(j), t)]), one = s => [s, s, s];
        out.lid = { rotation: lid.map(([t, v, e]) => [t, [v[0], 0, 0], e]) };
        out.door = { rotation: each(([, open]) => [0, open, 0]) };
        out.needle = { rotation: each(([p], j) => [0, 0, 70 - 140 * Math.min(1, p) + (rnd(j * 3.1) - 0.5) * (p > 0.02 ? 6 + 10 * p : 0)]) };
        for (const b of ['light_fire', 'light_palm', 'light_lamp']) out[b] = { scale: each(([p, , on], j) => one(on > 0.98 || on > 0.02 && rnd(j * 4.3) < on ? (b === 'light_fire' ? 1 + 0.03 * rnd(j * 7.7) : 1) : b === 'light_lamp' ? 0.8 : 0.5)) };
        const beat = Math.max(1, Math.round(L / 1.6)); // las bocanadas casan con el bucle
        smoke.forEach((b, i) => {
            const go = t => (((t / L) * beat + i / smoke.length) % 1 + 1) % 1, size = (q, p) => Math.max(0.01, p <= 0.02 ? 0.01 : (0.5 + p * 0.9) * Math.sin(Math.PI * Math.min(1, 0.12 + q * 0.94)));
            out[b] = { position: each(([p], j, t) => { const q = go(t); return [Math.sin(q * 5 + i) * 1.6, q * (15 + 14 * p), q * (3 + 5 * p)]; }), scale: each(([p], j, t) => one(size(go(t), p))) };
        });
        T.take(out, info);
    };

    // ── En reposo: un poco vencida hacia delante por el peso del farol; la mano abierta casi toca el suelo ──
    const PALM = (p, how = 'limp', o = {}) => to('right', p, how, { point: [0.05, -1, -0.3], palm: [-1, 0, 0.1], pole: [1, -0.1, 0.9], ...o }), SPADE = (p, o = {}) => to('left', p, 'limp', { point: [-0.1, -1, -0.22], palm: [1, 0, 0], pole: [-1, -0.1, 0.9], ...o });
    const REST = { root: [0, -3, 0.6], right: [0, 0, 2.4], left: [0, 0, -2.4], body: [-7, 0, 0], head: [7, 0, 0], ...PALM([24, 29, -5]), ...SPADE([-24, 31.6, -4]) };
    const J = of(m, { rest: REST, split: { chest: 0.6 }, own: OWN, dress, toe: 11, heel: 6, heel_low: 2 }), go = (...a) => J.go(m, ...a);
    require('./gestos_jefe')(J, m, {}); delete m.animations.phase2;

    // Ronda con el farol sin mover los pies: a un lado, al otro, y un resoplido
    go('idle', 4.8, true, [0, {}], [0.5, { root: [0, -3.5, 0.6], body: [-8, 0, 0] }, IO], [1.0, { head: [5, 34, 4], body: [-7, 6, 0], lid: [40] }, IO], [1.5, { head: [9, 36, 4], body: [-7.6, 7, 0], lid: [40] }, IO], [1.58, { head: [9, 36, 4], body: [-7.6, 7, 0], lid: [4] }], [1.7, { head: [9, 35, 4], body: [-7.6, 7, 0], lid: [50] }],
        [2.4, { head: [5, -34, -4], body: [-7, -6, 0], lid: [40] }, IO], [3, { head: [10, -36, -4], body: [-7.6, -7, 0], lid: [40] }, IO], [3.6, { body: [-5, 0, 0], head: [2, 0, 0], lid: [64], fire: [0.55, 0, 1] }, IO], [3.72, { root: [0, -4, 0.8], body: [-9, 0, 0], head: [13, 0, 0], lid: [20], fire: [0.9, 0, 1], ...PALM([24.6, 28, -5]) }, OUT], [4.2, { root: [0, -3.4, 0.6], lid: [50], fire: [0.5, 0, 1] }, IO], [4.8, {}, IO]);
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);

    // Andar: cada paso cae con todo el peso, y el farol se balancea detrás. A 0,22 de velocidad no patina
    const W = 0.8;
    J.act(m, 'walk', W, true, { root: [[0, [1.6, -5.4, 0]], [W * 0.25, [0, -3.2, 0], IO], [W * 0.5, [-1.6, -5.4, 0], IO], [W * 0.75, [0, -3.2, 0], IO], [W, [1.6, -5.4, 0], IO]], right: J.step(W, 15, 0, { lift: 5, on: 0.55, roll: 6, push: 22 }), left: J.step(W, 15, 0.5, { lift: 5, on: 0.55, roll: 6, push: 22 }),
        body: { rotation: wave(W, [0, 6, 3], { base: [-9, 0, 0], phase: 0.25 }) }, head: { rotation: wave(W, [0, -7, 7], { base: [8, 0, 0], phase: 0.45 }) },
        ...Object.fromEntries(Object.entries({ ...PALM([24.6, 30, -5]), ...SPADE([-24.6, 33, -3]) }).map(([b, v]) => [b, { rotation: [[0, v]] }])), right_arm: { rotation: wave(W, [14, 0, 2], { base: PALM([24.6, 30, -5]).right_arm, phase: 0.5 }) }, left_arm: { rotation: wave(W, [12, 0, 2], { base: SPADE([-24.6, 33, -3]).left_arm, phase: 0 }) },
        fire: [[0, [0.5, 0, 1]]], lid: [[0, [52]]] });

    // ── Los golpes ──
    // La pala, de lado y de canto, como quien echa carbón. Pega en el tic 3
    const LOAD = { root: [1, -5, 1.6], right: [0, 0, -5], left: [0, 0, 5], body: [-6, 34, 4], head: [6, -30, 0], ...SPADE([-31, 42, 4], { point: [-1, 0.1, 0.5], palm: [0.4, 0, -1], pole: [-0.4, -1, 0.5] }), ...PALM([22, 38, -14], 'open', { point: [0, 0.3, -1], palm: [-1, 0, 0], pole: [1, -0.6, 0.3] }), lid: [34], fire: [0.9, 0, 1] };
    const SWIPE = { root: [-1, -5.4, -3], right: [0, 0, 6], left: [0, 0, -9], body: [-12, -34, -3], head: [8, 28, 0], ...SPADE([-9, 38, -25], { point: [0.5, -0.1, -1], palm: [1, 0, 0.5], pole: [-1, -0.5, 0.2] }), ...PALM([27, 36, 4], 'open'), lid: [30], fire: [0.7, 0, 1] };
    go('attack', 0.7, false, [0, {}], [0.08, LOAD, OUT], [0.15, SWIPE, IN], [0.26, more(SWIPE, { body: [-13, -42, -4], ...SPADE([-3, 36, -24], { point: [0.9, -0.1, -0.8], palm: [0.8, 0, 0.9], pole: [-1, -0.5, 0.2] }) }), OUT], [0.7, {}, IO]);
    // Abre el horno de par en par y suelta la llamarada, en el tic 10. La presión sube antes, y se ve en la aguja
    const HOLD = { root: [0, -6, 2.4], right: [0, 0, 3], left: [0, 0, -3], body: [6, 0, 0], head: [-4, 0, 0], ...PALM([25, 40, -12], 'open', { point: [0.3, 0.2, -1], palm: [-1, 0, 0], pole: [1, -0.8, 0.3] }), ...SPADE([-27, 38, -6], { point: [-0.5, -1, -0.3] }), lid: [22], fire: [1, 0, 1] };
    const VENT = { root: [0, -6.4, -2.6], right: [0, 0, 7], left: [0, 0, -7], body: [-9, 0, 0], head: [14, 0, 0], jaw: [-50, 0, 0], ...PALM([31, 42, -8], 'open', { point: [0.8, 0.4, -0.6], palm: [-0.6, 0, -1], pole: [0.6, -1, 0.3] }), ...SPADE([-31, 40, -4], { point: [-0.9, -0.7, -0.3] }), lid: [88], fire: [1, -118, 1] };
    go('cast', 1.2, false, [0, {}], [0.24, HOLD, OUT], ...[0.3, 0.36, 0.42].map((t, i) => [t, more(HOLD, { root: [i % 2 ? 0.5 : -0.5, -6.3, 2.4], body: [7, i % 2 ? 1.5 : -1.5, 0] })]), [0.5, VENT, IN], [0.78, more(VENT, { root: [0, -6.8, -1.6], body: [-5, 0, 0], fire: [0.6, -118, 1] }), OUT], [0.92, more(VENT, { body: [-6, 0, 0], jaw: [-10, 0, 0], lid: [60], fire: [0.3, -60, 1] }), IO], [1.2, {}, IO]);

    // ── Lo suyo ──
    // ¡Alto!: se planta y enseña la mano del sello. Es lo primero que hace al verte
    const STOP = { root: [-1, -4, -2], right: [0, 0, -7], left: [0, 0, 5], body: [-3, 20, 0], head: [6, -18, 0], ...PALM([17, 52, -25], 'open', { point: [0, 1, -0.05], palm: [0, 0, -1], pole: [1, -0.9, 0.2] }), ...SPADE([-27, 31.8, 5]), lid: [92], fire: [0.6, 0, 1] };
    go('stop', 2.2, false, [0, {}], [0.3, { body: [-4, -14, 0], head: [5, 14, 0], ...PALM([25, 38, 2], 'open'), lid: [40] }, IO], [0.56, STOP, BACK], [1.1, more(STOP, { body: [-4, 20, 0], lid: [84] }), IO], [1.3, more(STOP, { root: [-1, -5, -2.4], lid: [30], fire: [0.9, 0, 1] }), OUT], [1.6, more(STOP, { lid: [44] }), IO], [2.2, {}, IO]);
    // Apagada: sentada sobre la caldera, con el farol caído y a oscuras
    const OFF = { root: [0, -21.5, 4], right: [0, 0, -13], left: [0, 0, -15], body: [-16, 0, 3], head: [4, 8, -6], jaw: [-16, 0, 0], ...PALM([29, 14.5, -7], 'limp', { point: [0.3, -0.35, -1], palm: [0, -1, 0.2], pole: [1, 0.4, 0.7] }), ...SPADE([-30, 15.5, -3], { point: [-0.35, -0.3, -1], palm: [0.2, -1, 0], pole: [-1, 0.4, 0.7] }), lid: [0], fire: [0, 0, 0] };
    go('sit', 4, true, [0, OFF], [2, more(OFF, { head: [6, 8, -3] }), IO], [4, OFF, IO]);
    go('kneel', 4, true, [0, OFF], [2, more(OFF, { head: [6, 8, -3] }), IO], [4, OFF, IO]);
    // Se enciende: una chispa, el farol parpadea, sube la aguja y se levanta de un tirón
    go('wake', 2.8, false, [0, OFF], [0.5, more(OFF, { fire: [0.05, 0, 0.3] }), IO], [0.9, more(OFF, { head: [-4, 8, 2], lid: [18], fire: [0.3, 0, 0.6] }), IO], [1.3, more(OFF, { root: [0, -22.4, 3], body: [-24, 0, 0], head: [10, 0, 0], jaw: [0, 0, 0], lid: [30], fire: [0.8, 0, 1] }), IO], [1.75, { root: [0, -9, -1], right: [0, 0, -4], left: [0, 0, -5], body: [-26, 0, 0], head: [16, 0, 0], ...PALM([27, 24, -11]), lid: [50], fire: [1, 0, 1] }, IN], [2.1, { body: [3, 0, 0], head: [-6, 0, 0], lid: [90], fire: [1, 0, 1] }, BACK], [2.8, {}, IO]);
    // Se para: suelta toda la presión, las luces se van y cae sentada. La mano, abierta. No se rompe: se puede volver a encender
    go('death', 3.2, 'hold', [0, {}], [0.16, { root: [0, -3, 4], right: [0, 0, 6], left: [0, 0, 4], body: [13, 8, 4], head: [16, 6, 6], jaw: [-30, 0, 0], ...PALM([30, 40, -2], 'open'), ...SPADE([-31, 38, 0], { point: [-0.7, -1, 0] }), lid: [95], fire: [1, -40, 1] }, OUT],
        [0.7, { root: [1, -6, 1], body: [-12, -6, -3], head: [12, -10, 0], lid: [40], fire: [1, -70, 0.7] }, IO], [1.2, { root: [-1, -5, 0], body: [-4, 8, 3], head: [4, 14, -4], lid: [56], fire: [0.6, -50, 0.5] }, IO], [1.75, more(OFF, { root: [0, -21, 3.4], body: [-26, 0, 2], head: [22, 8, 0], lid: [30], fire: [0.3, -20, 0.3] }), IN], [1.95, more(OFF, { body: [-12, 0, 3], head: [-4, 8, -8], lid: [20], fire: [0.15, -10, 0.2] }), OUT], [2.6, more(OFF, { body: [-15, 0, 3], head: [7, 8, -4], lid: [8], fire: [0.04, 0, 0.1] }), IO], [3.2, OFF, IO]);

    T.all({ kneel: 'death' });
    for (const b of ['left_index', 'left_fingers', 'left_thumb']) { m.bones.splice(m.bones.findIndex(x => x.name === b && x.empty), 1); for (const a of Object.values(m.animations)) if (a.bones) delete a.bones[b]; else delete a[b]; }
};
