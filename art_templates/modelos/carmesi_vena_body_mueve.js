// Cómo se mueve La Vena: no sabe estarse quieta. Todo es de golpe y sin inercia, como una chispa, hasta que pierde; entonces, por primera vez, va despacio.
// Cómo se escribe una postura, en jefe.js. Lo suyo: spark: [de 0 a 1, cuántas chispas saltan] y pulse: [segundos entre latidos, lo alto que es el pico de la máscara].
'use strict';
const { wave } = require('./taller'), { at } = require('./patas'), { rnd } = require('./persona')(new (require('./taller').Model)('nada', [16, 16])), d = require('./donde');
const { more, grip, of, hands } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack', NONE = [0, 0, 0];

module.exports = (m, { chains, sparks }) => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const T = require('./tela').of(m, { floor: 0.3 });
    for (const [names, tip, o] of chains) T.hang(names, { tip, ...o });
    for (const [n, k] of [['right', 1], ['left', -1]]) { T.solid(n + '_leg', [2.9 * k, 36, 0], [3.1 * k, 20.8, -0.6], 3.6, 3.2); T.solid(n + '_shin', [3.1 * k, 20.8, -0.5], [3.2 * k, 9, 1.4], 3, 2.6); }
    T.solid('chest', [0, 50, 0.6], [0, 42, 0.4], 4.4, 3.4); T.solid('body', [0, 40, 0.2], [0, 35.6, 0.4], 3.4, 3.8);

    const { to, both, floor, still, once } = hands(m), MASK = d.shed(m, 'mask'), OWN = { ...T.own, ...MASK.own, spark: NONE, pulse: [0.6, 1, 0] };
    const dress = (out, times, info) => {
        const get = k => { const v = out[k] || [[0, OWN[k]]]; delete out[k]; return v; }, spark = get('spark'), pulse = get('pulse'), L = info.length;
        // La línea del pulso: entre latido y latido casi plana. Se cuentan los latidos que van, porque al perder el corazón se le calma
        const fine = d.every(0, L, 0.05); let beat = info.loop === 'hold' ? -fine.slice(1).reduce((sum, t, i) => sum + (t - fine[i]) / at(pulse, t)[0], 0) : 0; // lo que se queda quieto acaba en un latido: de ahí sale lo siguiente
        out.pulse = { scale: fine.map((t, i) => { const [P, high] = at(pulse, t); if (i) beat += (t - fine[i - 1]) / P; const u = ((beat + 0.5) % 1) - 0.5; return [t, [1, Math.max(0.06, high * (0.3 + 0.8 * Math.exp(-((u / 0.16) ** 2)))), 1]]; }) };
        // Las chispas: cada una se enciende y se apaga a su aire, nunca dos iguales seguidas
        const lit = spark.some(k => k[1][0]);
        sparks.forEach((b, i) => { out[b] = { scale: lit ? fine.map((t, j) => { const on = at(spark, t)[0], q = info.loop === true && j === fine.length - 1 ? 0 : j, v = rnd(i * 31.7 + q * 7.3) < on * 0.85 ? 0.7 + 0.6 * rnd(i * 5.1 + q * 13.9) : 0.01; return [t, [v, v, v]]; }) : once([0.01, 0.01, 0.01]) }; });
        MASK.dress(out, times); T.take(out, info);
    };

    // ── En reposo: en guardia de corredora, un pie atrás y las manos sueltas. Salta de un pie a otro al ritmo del pulso ──
    const LOW = { ...to('right', [11.4, 34.4, 3.6], 'limp', { point: [0.2, -1, 0.2], palm: [-1, 0, 0.1], pole: [0.8, 0, 1] }), ...to('left', [-10, 37.6, -8.6], 'limp', { point: [0.3, -0.5, -1], palm: [1, -0.4, 0], pole: [-1, -0.4, 0.6] }) };
    const REST = { root: [0, -2.6, -0.6], right: [-8, 1.4, 5.4], left: [-3, 0.5, -5], body: [-13, 12, 0], head: [9, -11, 5], ...LOW };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: OWN, dress, toe: 10, heel: 6.4, heel_low: 8 }), go = (...a) => J.go(m, ...a);
    const lib = require('./gestos_jefe')(J, m, {}); delete m.animations.phase2; // no tiene segunda fase

    const hop = (t, side, x = {}) => [[t + 0.08, { root: [0, -4.1, -0.6], ...x }, OUT], [t + 0.3, { root: [side * 0.9, -0.9, -0.6], [side > 0 ? 'left' : 'right']: side > 0 ? [-16, 4.4, -4.6] : [-20, 5, 4.4], ...x }, OUT], [t + 0.52, { root: [0, -2.8, -0.6], ...x }, IN]];
    const SHAKE = a => ({ right_hand: [REST.right_hand[0] + a, REST.right_hand[1], REST.right_hand[2] + a * 0.5] }), PEEK = { head: [4, 14, -9] }, NOD = { head: [14, -16, 12] };
    go('idle', 2.4, true, [0, {}], ...hop(0, 1), ...hop(0.6, -1, PEEK), ...hop(1.2, 1, { ...PEEK, ...SHAKE(16) }), ...hop(1.8, -1, { ...NOD, ...SHAKE(-14) }).slice(0, 2), [2.4, {}, IN]);
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);

    // ── Andar es correr: el cuerpo echado hacia delante, zancadas largas y los brazos atrás ──
    const W = 0.5, FLY = { ...to('right', [12.6, 35, 9], 'open', { point: [0.3, -0.9, 1], palm: [-0.4, -0.8, -0.3], pole: [1, 0.3, 0.2] }), ...to('left', [-12.6, 35, 9], 'open', { point: [-0.3, -0.9, 1], palm: [0.4, -0.8, -0.3], pole: [-1, 0.3, 0.2] }) }, sway = (n, k) => wave(W, [7, 0, 0], { base: FLY[n + '_arm'], phase: k });
    J.act(m, 'walk', W, true, { root: wave(W / 2, [0, 1.5, 0], { base: [0, -5, 0], phase: 0.1 }).concat(wave(W / 2, [0, 1.5, 0], { base: [0, -5, 0], phase: 0.1 }).slice(1).map(([t, v]) => [+(t + W / 2).toFixed(4), v])), right: J.step(W, 15, 0, { lift: 11, on: 0.36, roll: 10, push: 46 }), left: J.step(W, 15, 0.5, { lift: 11, on: 0.36, roll: 10, push: 46 }), body: { rotation: wave(W, [0, 9, 3], { base: [-50, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0, -8, -2], { base: [41, 0, 0], phase: -0.22 }) },
        ...still(FLY), right_arm: { rotation: sway('right', 0.25) }, left_arm: { rotation: sway('left', 0.75) }, air: once([0, 30, 330]), spark: once([0.1, 0, 0]), pulse: once([0.25, 1.1, 0]) });

    // ── Los golpes ──
    const GUARD = { ...to('right', [9.6, 42, -7], 'fist', { point: [-0.3, 1, -0.5], palm: [-1, 0, 0], pole: [1, -0.8, 0.4] }), ...to('left', [-6, 46, -10.6], 'fist', { point: [0.3, 1, -0.5], palm: [1, 0, 0], pole: [-1, -0.8, 0.3] }) }, WING = { ...to('right', [14.6, 41, 7.4], 'open', { point: [0.9, -0.5, 0.4], palm: [0, -1, 0], pole: [1, 0.3, 0.6] }), ...to('left', [-8.6, 46.6, -9.4], 'fist', { point: [0.5, 1, -0.3], palm: [1, 0, 0.3], pole: [-1, -0.8, 0.3] }) };
    // Una patada con la cuchilla, seca: recoge la rodilla y la suelta. Pega en el tic 3
    const KICK = { root: [0, -1.4, 0.4], left: [0, 0, 1], right: [58, 36, -25.6], body: [24, 26, 0], head: [-16, -20, 6], spin: [0, -16, 0], ...WING };
    go('attack', 0.6, false, [0, {}], [0.07, { root: [0, -2.4, 0.6], left: [0, 0, -0.6], right: [-30, 19, -4], body: [-12, 2, 0], head: [8, -2, 4], spin: [0, -6, 0], ...GUARD, spark: [0.3, 0, 0] }, OUT], [0.14, { ...KICK, spark: [0.9, 0, 0] }, IN], [0.24, { ...KICK, body: [21, 24, 0], spark: [0.5, 0, 0] }], [0.35, { root: [0, -2.4, 0.4], left: [0, 0, -1], right: [-20, 17, -4], body: [-4, 6, 0], head: [4, -6, 4], spin: [0, -6, 0], ...GUARD }, OUT], [0.6, {}, IO]);
    // La descarga: aprieta el antebrazo, que se le enciende, y la suelta con la palma. Sale a la mitad, en el tic 10
    const LOAD = { root: [0, -7, 4], right: [-6, 0.8, 9], left: [0, 0, -9], body: [4, -36, 0], head: [-2, 32, 4], ...to('right', [13.4, 44, 8.6], 'claw', { point: [0, 0.7, -1], palm: [0, 0.2, -1], pole: [1, -0.5, 0.7] }), ...to('left', [-2, 45, -14.6], 'open', { point: [0.2, 0.3, -1], palm: [0.6, -1, 0], pole: [-1, -0.8, 0] }) };
    const PALM = { root: [0, -8, -5], right: [-30, 4, 13], left: [0, 0, -12], body: [-17, 34, 0], head: [12, -30, 4], jaw: [-8, 0, 0], ...to('right', [5, 47, -16.6], 'open', { point: [0, 1, -0.25], palm: [0, 0.1, -1], pole: [1, -0.6, 0.1] }), ...to('left', [-12.6, 40, 6], 'fist', { point: [-0.2, -0.3, 1], palm: [0.5, -1, 0], pole: [-1, 0.2, 0.8] }) };
    go('cast', 1, false, [0, {}], [0.16, { ...LOAD, root: [0, -5, 2.4], spark: [0.15, 0, 0] }, OUT], [0.38, { ...LOAD, spark: [0.6, 0, 0], pulse: [0.15, 1.2, 0] }, IO], [0.43, { ...more(LOAD, { body: [6, -40, 0] }), spark: [0.9, 0, 0], pulse: [0.15, 1.3, 0] }, IO], [0.5, { ...PALM, spark: [1, 0, 0], pulse: [0.15, 1.3, 0] }, IN], [0.68, { ...PALM, body: [-18, 35, 0], spark: [0.5, 0, 0] }], [1, {}, IO]);

    // ── El aviso de su salto (25 tics): «a sus puestos», las manos en el suelo; «listos», sube la cadera, y las chispas se la comen. Acaba a punto de salir ──
    const start = (root, body, hand, x = {}) => ({ root, right: [-42, 0, 14], left: [-20, 0, 2], body, ...floor({ root, body }, 'right', [hand[0], hand[1], hand[2]], 'open', { point: [0.3, -1, -0.35], palm: [-0.2, -0.3, 1], pole: [1, 0.1, 0.9] }), ...floor({ root, body }, 'left', [-hand[0], hand[1], hand[2]], 'open', { point: [-0.3, -1, -0.35], palm: [0.2, -0.3, 1], pole: [-1, 0.1, 0.9] }), ...x });
    const SET = start([0, -18, 5], [-58, 0, 0], [7, 9.4, -12], { head: [34, 0, 0] }), READY = start([0, -7, -2], [-100, 0, 0], [7, 9.6, -14.6], { head: [76, 0, 0], right: [-46, 0, 17], left: [-30, 0, 5] });
    const shake = Array.from({ length: 7 }, (_, i) => [+(0.9 + i * 0.05).toFixed(2), { ...READY, root: [(i % 2 ? 0.5 : -0.5) * (0.4 + i * 0.12), -7, -2], head: [76 + (i % 2), i % 2 ? 1.6 : -1.6, 0], spark: [0.75 + i * 0.04, 0, 0], pulse: [0.1, 1.3, 0] }]);
    go('charge', 1.25, 'hold', [0, { spark: [0.1, 0, 0] }], [0.22, { ...SET, spark: [0.2, 0, 0], pulse: [0.4, 1, 0] }, OUT], [0.5, { ...SET, head: [38, 0, 0], spark: [0.4, 0, 0], pulse: [0.3, 1.1, 0] }, IO], [0.8, { ...READY, spark: [0.55, 0, 0], pulse: [0.15, 1.2, 0] }, IO], ...shake, [1.25, { ...READY, root: [0, -8, 0], spark: [1, 0, 0], pulse: [0.1, 1.3, 0] }, IO]);
    // Y aparece a tu espalda: llega derrapando, con una mano en el suelo, y ya está en guardia
    const slide = (z, low, x = {}) => { const root = [0, low, 5 + z], body = [-20, -30, 0]; return { root, right: [-26, 0, 15 + z], left: [18, 0, -15 + z], body, head: [6, 26, 6], ...floor({ root, body }, 'right', [13, 8, 5 + z], 'claw', { point: [0.4, -1, 0.3], palm: [-0.5, -0.2, -1], pole: [1, 0.3, 0.8] }), ...to('left', [-12.6, 50, -3], 'open', { point: [-0.7, 0.8, -0.2], palm: [0, 0.2, -1], pole: [-1, 0, 0.6] }), ...x }; };
    go('dash', 0.7, false, [0, { ...slide(18, -17), spark: [1, 0, 0], pulse: [0.15, 1.3, 0], air: [0, 20, 400] }], [0.16, { ...slide(2, -19), spark: [0.9, 0, 0], pulse: [0.15, 1.3, 0], air: [0, 20, 120] }, OUT], [0.3, { ...slide(0, -18), spark: [0.4, 0, 0], pulse: [0.3, 1.1, 0] }, OUT], [0.46, { root: [0, -9, 0], right: [-12, 0, 8], left: [0, 0, -8], body: [-20, 4, 0], head: [12, -4, 4], ...GUARD, spark: [0.15, 0, 0] }, IO], [0.7, {}, IO]);

    // ── Vencida: quiere volver a salir y las piernas no le responden. Se le cae la máscara, se sienta y se mira la mano. «Qué raro se ve todo... más despacio». No muere ──
    const SEAT = (x = {}) => { const root = [0, -31.4, 6], body = [16, -6, 0]; return { root, body, right: [16, 0, -13], left: [64, 0, -21], ...floor({ root, body }, 'left', [-10.6, 2.6, 17], 'open', { point: [-0.5, 0, 1], palm: [0, -1, 0], pole: [-1, 0.4, 0.6] }), ...x }; };
    const SEE = (dy = 0, how = 'limp') => to('right', [8.6, 45.4 + dy, -12.4], how, { point: [-0.25, 1, -0.1], palm: [-0.35, 0.1, 1], pole: [1, -1, 0.1] }), ON = { mask: NONE, mask_at: [4, 20, -22], mask_turn: [-40, 10, 0] }, OFF = { mask: [1, 0, 0], mask_at: [13, 1.7, -23], mask_turn: [84, 26, 0] }, SLOW = { pulse: [1.6, 0.55, 0] };
    const DONE = { ...SEAT(), head: [-8, -2, 4], jaw: [-4, 0, 0], ...SEE(), ...OFF, ...SLOW };
    go('kneel', 4.8, true, [0, DONE], [1.2, more(DONE, { body: [14, -6, 0], head: [-7, -4, 6], ...SEE(0.7, 'open') }), IO], [2.2, more(DONE, { head: [2, 6, -6] }), IO], [3.1, more(DONE, { body: [14, -6, 0], head: [4, 8, -6] }), IO], [4, more(DONE, { head: [-6, -2, 2], ...SEE(0.4, 'claw') }), IO], [4.8, DONE, IO]);
    const four = (drop, hand, x = {}) => { const root = [0, -19, 3 + drop], body = [-62, 0, 0]; return { root, body, right: [-160, -4, 14], left: [-160, -4, 11], ...floor({ root, body }, 'right', [7, 3, -13 + hand], 'open', { point: [0.2, 0, -1], palm: [0, -1, 0], pole: [1, 0.3, 0.8] }), ...floor({ root, body }, 'left', [-7, 3, -12 + hand], 'open', { point: [-0.2, 0, -1], palm: [0, -1, 0], pole: [-1, 0.3, 0.8] }), ...x }; };
    go('death', 4.4, 'hold', [0, ON], [0.14, { root: [0, -3, 6], right: [-10, 0, 12], left: [0, 0, -4], body: [20, -14, 6], head: [20, 8, -8], ...both(15.4, 45, 2, 'open', { point: [0.9, 0.3, -0.3], palm: [0, 0, -1] }), ...ON, spark: [1, 0, 0], pulse: [0.15, 1.3, 0] }, OUT], [0.48, { ...SET, ...ON, spark: [0.5, 0, 0], pulse: [0.2, 1.2, 0] }, IO], [0.72, { ...READY, ...ON, spark: [0.7, 0, 0], pulse: [0.2, 1.2, 0] }, IO],
        [0.92, { ...four(-4, 0), head: [20, 10, 6], ...ON, spark: [0.2, 0, 0], pulse: [0.4, 1, 0] }, IN], [1.06, { ...four(-4, 0), head: [-4, 0, 0], ...ON, pulse: [0.6, 1, 0] }, OUT], [1.3, { ...four(-3, 0), head: [-10, 0, 0], ...ON, pulse: [0.7, 0.9, 0] }, IO], [1.42, { ...four(-3, 0), head: [-8, 0, 0], ...OFF, mask_at: [7, 8, -24], mask_turn: [20, 20, 30], pulse: [0.8, 0.9, 0] }, IN], [1.54, { ...four(-3, 0), head: [-6, 0, 0], ...OFF, pulse: [0.9, 0.8, 0] }, IN], [1.64, { ...four(-3, 0), head: [-4, 0, 0], ...OFF, mask_at: [13, 3.4, -23.4], mask_turn: [70, 26, 8], pulse: [0.9, 0.8, 0] }, OUT], [1.76, { ...four(-3, 0), head: [-2, 2, 0], ...OFF, pulse: [1, 0.8, 0] }, IN],
        [2.3, { ...SEAT(), head: [10, 10, 0], jaw: [-8, 0, 0], ...to('right', [9, 36, -9], 'limp', { point: [0, -0.6, -1], palm: [-0.3, -1, 0], pole: [1, -0.2, 0.6] }), ...OFF, pulse: [1.2, 0.7, 0] }, IO], [2.8, { ...SEAT(), head: [12, -14, 4], jaw: [-8, 0, 0], ...to('right', [9, 36.6, -9], 'limp', { point: [0, -0.6, -1], palm: [-0.3, -1, 0], pole: [1, -0.2, 0.6] }), ...OFF, pulse: [1.4, 0.6, 0] }, IO], [3.6, { ...DONE, ...SEE(0.6, 'open'), head: [-4, -2, 6] }, IO], [4.4, DONE, IO]);

    // Sentarse, no se sienta: en cuclillas, con los puños juntos delante y un pie que no para
    const SQUAT = { root: [0, -22, 4], right: [-22, 0, 5], left: [-18, 0, -1], body: [-30, 0, 0], head: [20, 6, 6], ...both(3, 42.6, -12.6, 'fist', { point: [-0.7, 0.9, -0.2], palm: [-0.5, -0.4, 1], pole: [1, -0.9, -0.1] }) };
    go('sit', 3, true, [0, SQUAT], ...Array.from({ length: 11 }, (_, i) => [+(0.25 * (i + 1)).toFixed(2), more(SQUAT, { right: [i % 2 ? -22 : -32, 0, 5], root: [0, i % 4 > 1 ? -21.5 : -22, 4], head: i > 4 && i < 9 ? [22, -16, -4] : [20, 6, 6] }), IO]), [3, SQUAT, IO]);

    // ── Con prisa ──
    // Saludar: dos dedos a la sien, y los suelta
    const SALUTE = (x, z, how) => to('right', [10.6 + x, 55, -5.4 + z], how, { point: [-0.6 + x * 0.12, 0.7, -0.5], palm: [-0.4, -0.5, 1], pole: [1, -0.5, 0.2] });
    go('greet', 1.1, false, [0, {}], [0.2, { body: [-6, 8, 0], head: [2, -8, 10], ...SALUTE(0, 0, 'point') }, OUT], [0.42, { body: [-6, 8, 0], head: [0, -8, 12], ...SALUTE(0, 0, 'point') }, IO], [0.52, { root: [0, -3.4, -1], body: [-12, 14, 0], head: [6, -14, 2], ...SALUTE(3, -6, 'point'), spark: [0.4, 0, 0] }, IN], [0.74, { root: [0, -3, -1], body: [-11, 14, 0], head: [6, -14, 2], ...SALUTE(3, -6, 'limp') }, OUT], [1.1, {}, IO]);
    // Hablar: con la derecha dibuja un círculo en el aire, que es la sangre dando la vuelta; con la izquierda se da golpecitos en la muñeca: tarde
    const ROUND = Array.from({ length: 9 }, (_, i) => { const a = i / 8 * Math.PI * 2; return [+(0.3 + i * 0.1).toFixed(2), { body: [-8, 10, 0], head: [6, -10 + Math.sin(a) * 4, 8], jaw: [-6, 0, 0], ...to('right', [9 + Math.sin(a) * 3.4, 47 + Math.cos(a) * 3.4, -13], 'point', { point: [-0.1, 0.5, -1], palm: [-0.5, -0.6, 0], pole: [1, -0.9, 0.2] }) }, i ? null : OUT]; });
    go('talk_right', 1.6, false, [0, {}], ...ROUND.map(([t, p, e]) => e ? [t, p, e] : [t, p]), [1.24, { body: [-12, 14, 0], head: [8, -14, 4], ...to('right', [6, 46, -15.4], 'point', { point: [-0.1, 0, -1], palm: [-0.3, -1, 0], pole: [1, -0.7, 0] }) }, IN], [1.6, {}, IO]);
    const WATCH = y => ({ body: [-9, -4, 0], head: [-6, 6, 8], jaw: [-5, 0, 0], ...to('right', [1, 41.4, -11.6], 'fist', { point: [-1, 0.1, 0.1], palm: [0, -1, 0], pole: [1, -0.6, 0.3] }), ...to('left', [-5.4, 46 + y, -12], 'point', { point: [0.5, -1, 0], palm: [0.6, 0.2, 1], pole: [-1, 0, 0.4] }) });
    go('talk_left', 1.6, false, [0, {}], [0.3, WATCH(1.6), OUT], [0.42, WATCH(0), IN], [0.54, WATCH(1.6), OUT], [0.66, WATCH(0), IN], [0.78, WATCH(1.6), OUT], [0.9, WATCH(0), IN], [1.15, more(WATCH(1.2), { head: [8, -6, -6] }), IO], [1.6, {}, IO]);
    const OPEN = { body: [-3, 0, 0], head: [6, 0, -10], jaw: [-8, 0, 0], ...both(14, 42, -7.6, 'open', { point: [0.7, 0.2, -1], palm: [-0.2, 1, 0.1], pole: [1, -1, 0.5] }) };
    go('talk_both', 1.5, false, [0, {}], [0.22, OPEN, OUT], [0.6, more(OPEN, { head: [8, 8, -12] }), IO], [0.78, { body: [-14, 0, 0], head: [10, 0, 6], ...both(8.6, 39, -11, 'fist', { point: [-0.3, 0.2, -1], palm: [-0.4, -1, 0] }) }, IN], [1.05, { body: [-13, 0, 0], head: [10, 0, 6], ...both(8.6, 39.6, -11, 'fist', { point: [-0.3, 0.2, -1], palm: [-0.4, -1, 0] }) }, IO], [1.5, {}, IO]);

    T.all({ kneel: 'death' });
};
