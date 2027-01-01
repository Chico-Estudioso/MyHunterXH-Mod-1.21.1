// Cómo se mueve el Forzado: el brazo malo tira de él, y con el bueno se lo sujeta. Cada segundo y medio, que es cuando se le va un punto de vida, le da un latigazo. Nunca ataca él: el brazo sale y él va detrás.
// Cómo se escribe una postura, en jefe.js. Lo suyo: burn: [lo altas que son las llamas, de 0 a 1,4; la luz de las grietas, de 0 a 1 (a medias, parpadea); lo que se separa la piel quemada, de 0 a 1].
'use strict';
const { wave } = require('./taller'), { at } = require('./patas'), { rnd } = require('./persona')(new (require('./taller').Model)('nada', [16, 16])), d = require('./donde');
const { more, of, hands } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack';

module.exports = (m, { chains, flames, lights, shells }) => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const T = require('./tela').of(m, { floor: 0.3 }); T.own.air = [0, 130, 0]; // el aura empuja hacia arriba lo que lleva suelto
    for (const [names, tip, o] of chains) T.hang(names, { tip, ...o });
    for (const [n, k] of [['right', 1], ['left', -1]]) { T.solid(n + '_leg', [2.9 * k, 34, 0], [3.1 * k, 19.6, -0.4], 3.6, 3.2); T.solid(n + '_shin', [3.1 * k, 19.6, -0.4], [3.1 * k, 6, 0.7], 2.8, 2.8); }
    T.solid('chest', [0, 46, 0.3], [0, 41, 0.3], 4, 4); T.solid('body', [0, 38, 0.3], [0, 34, 0.3], 4, 4);

    const { to, both, floor, still, once } = hands(m), OWN = { ...T.own, burn: [0.7, 1, 0.1] };
    const dress = (out, times, info) => {
        const burn = out.burn || [[0, OWN.burn]], L = info.length; delete out.burn;
        const fine = d.every(0, L, 0.05), loop = info.loop === true, turn = j => loop && j === fine.length - 1 ? 0 : j;
        flames.forEach((b, i) => { out[b] = { scale: fine.map((t, j) => { const [high] = at(burn, t), q = turn(j), s = high * (0.78 + 0.34 * rnd(i * 17.3 + q * 5.7)), wide = Math.max(0.01, Math.min(s * 1.4, 0.55 + s * 0.4)); return [t, [wide, Math.max(0.01, s * (0.85 + 0.4 * rnd(i * 3.1 + q * 9.1))), wide]]; }) }; });
        lights.forEach((b, i) => { out[b] = { scale: fine.map((t, j) => { const lit = at(burn, t)[1], on = lit > 0.98 || lit > 0.02 && rnd(i * 23.9 + turn(j) * 4.3) < lit, s = on ? 1 : 0.72; return [t, [s, s, s]]; }) }; });
        shells.forEach((b, i) => { out[b] = { scale: fine.map((t, j) => { const wide = at(burn, t)[2], s = 1 + wide * 0.15 + (wide > 0.01 ? 0.012 * Math.sin(2 * Math.PI * Math.max(1, Math.round(L * 1.4)) * t / L + i) : 0); return [t, [s, 1 + (s - 1) * 0.4, s]]; }) }; });
        T.take(out, info);
    };

    // ── En reposo: encogido, el brazo malo colgando como un peso muerto y la otra mano agarrándolo ──
    const HEAVY = (y = 0, z = 0, how = 'limp') => to('right', [11.8, 28.8 + y, -4.4 + z], how, { point: [0.1, -1, -0.35], palm: [-1, 0, 0.2], pole: [1, -0.1, 0.9] }), HOLD = (y = 0, z = 0) => to('left', [3.4, 33.4 + y, -8.6 + z], 'claw', { point: [1, -0.25, -0.1], palm: [0.1, -0.3, 1], pole: [-1, -0.9, -0.1] });
    const REST = { root: [0.8, -3.2, 0.6], right: [0, 0, 3.4], left: [0, 0, -3], body: [-20, -4, -7], head: [12, 2, 12], ...HEAVY(), ...HOLD() };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: OWN, dress, toe: 8.6, heel: 4.2, heel_low: 5 }), go = (...a) => J.go(m, ...a);
    const lib = require('./gestos_jefe')(J, m, {}); delete m.animations.phase2; // no tiene segunda fase
    // De rodillas: h, a qué altura queda la cadera; z, dónde se apoyan las rodillas. El resto sale solo
    const knees = (h, z = -2) => { const a = m.size.hip[1] - m.size.knee[1], b = m.size.knee[1] - m.size.ankle[1], back = Math.sqrt(Math.max(0, a * a - (h - 3) ** 2)); return { root: [0, h - m.size.hip[1], z + back], right: [-177, -2.8, z + b - 0.8], left: [-177, -2.8, z + b - 0.8] }; };

    // El latigazo: el brazo se le va, las llamas suben y él lo vuelve a sujetar
    const JERK = (t, side) => [[t, { burn: [0.7, 1, 0.1] }, IO], [t + 0.1, { root: [1.6, -4.4, 0.6], body: [-27, 8, -10], head: [22, -8, 16], jaw: [-12, 0, 0], ...HEAVY(3, -3, 'claw'), ...HOLD(2, -2), burn: [1.25, 1, 0.9] }, OUT], [t + 0.24, { root: [0.4, -3.8, 0.6], body: [-24, side * 5, -6], head: [18, -side * 8, 10], jaw: [-8, 0, 0], ...HEAVY(1.4, -1, 'claw'), ...HOLD(1), burn: [1, 1, 0.5] }, IO]];
    const shiver = (t, n, p = {}) => Array.from({ length: n }, (_, i) => [+(t + i * 0.07).toFixed(2), { ...p, head: [(p.head || REST.head)[0] + (i % 2 ? 1.6 : -1), (p.head || REST.head)[1] + (i % 2 ? 2 : -2), (p.head || REST.head)[2]], root: [REST.root[0] + (i % 2 ? 0.25 : -0.25), REST.root[1], REST.root[2]] }]);
    go('idle', 3, true, [0, {}], ...JERK(0.1, 1), [0.6, {}, IO], ...shiver(0.7, 7), [1.3, { head: [8, 14, 6], body: [-18, -6, -6] }, IO], ...JERK(1.6, -1), [2.1, {}, IO], [2.35, { head: [-2, -12, 8], body: [-17, -2, -7] }, IO], ...shiver(2.42, 6, { head: [-2, -12, 8], body: [-17, -2, -7] }), [3, {}, IO]);
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);

    // ── Andar: una carrera a tropezones. El brazo va detrás, arrastrado, y cada vez que cae sobre la derecha casi se va al suelo ──
    const W = 0.56, FLY = { ...to('right', [13, 30.6, 8], 'claw', { point: [0.3, -1, 0.5], palm: [-0.6, 0, -1], pole: [1, 0.2, -0.2] }), ...to('left', [-13, 38.6, -6.6], 'open', { point: [-0.7, 0.2, -1], palm: [0.2, -1, 0], pole: [-1, -0.5, 0.6] }) };
    J.act(m, 'walk', W, true, { root: [[0, [1.4, -6.4, 0]], [W * 0.25, [0.4, -3.4, 0], IO], [W * 0.5, [-0.6, -4.8, 0], IO], [W * 0.75, [0.4, -3, 0], IO], [W, [1.4, -6.4, 0], IO]], right: J.step(W, 17, 0, { lift: 7, on: 0.4, roll: 8, push: 40 }), left: J.step(W, 17, 0.5, { lift: 9, on: 0.4, roll: 10, push: 42 }), body: { rotation: wave(W, [5, 12, 6], { base: [-36, 0, -6], phase: -0.22 }) }, head: { rotation: wave(W, [4, -10, -4], { base: [27, 0, 8], phase: -0.2 }) }, jaw: { rotation: once([-10, 0, 0]) },
        ...still(FLY), right_arm: { rotation: wave(W, [13, 0, 5], { base: FLY.right_arm, phase: 0.3 }) }, left_arm: { rotation: wave(W, [16, 0, 0], { base: FLY.left_arm, phase: 0.8 }) }, air: once([0, 130, 330]), burn: once([0.95, 1, 0.3]) });

    // ── Los golpes ──
    // El brazo sale solo, de abajo arriba, y él va detrás. Pega en el tic 3
    const COCK = { root: [1.4, -5.6, 3], right: [0, 0, 7], left: [0, 0, -5], body: [-10, -36, -8], head: [6, 30, 6], ...to('right', [14.6, 35, 9.4], 'fist', { point: [0.2, -0.7, 0.6], palm: [-1, 0, 0], pole: [1, 0.2, 0.4] }), ...to('left', [-8, 44, -12], 'open', { point: [0.2, 0.6, -1], palm: [0.6, -0.4, -0.6], pole: [-1, -0.8, 0.2] }) };
    const SMASH = { root: [-1, -5, -6], right: [-34, 6, 12], left: [0, 0, -13], body: [-20, 40, 6], head: [14, -34, 4], jaw: [-22, 0, 0], ...to('right', [5.4, 47.6, -16], 'fist', { point: [-0.1, 0.5, -1], palm: [-1, 0, 0], pole: [1, -0.5, 0.2] }), ...to('left', [-14.6, 41, 7], 'open', { point: [-0.8, -0.3, 0.5], palm: [0, -1, 0], pole: [-1, 0.3, 0.7] }) };
    go('attack', 0.6, false, [0, {}], [0.07, { ...COCK, burn: [1, 1, 0.6] }, OUT], [0.14, { ...SMASH, burn: [1.4, 1, 1] }, IN], [0.25, { ...SMASH, root: [-1.6, -5.6, -6.6], body: [-24, 46, 8], burn: [1.2, 1, 0.8] }, OUT], [0.4, { root: [0.6, -6.4, -3], right: [0, 0, 1], left: [0, 0, -8], body: [-34, 10, -8], head: [24, -8, 10], ...HEAVY(2, -4, 'claw'), ...HOLD(1, -1), burn: [0.9, 1, 0.4] }, IO], [0.6, {}, IO]);
    // Lanzar: lo levanta con las dos manos, no lo puede aguantar, y la descarga (tic 10) lo echa atrás a él también
    const RAISE = { root: [0.6, -4, 2.6], right: [0, 0, 5], left: [0, 0, -6], body: [6, -16, -4], head: [10, 12, 8], jaw: [-10, 0, 0], ...to('right', [9.6, 52, -8.6], 'claw', { point: [0, 1, 0.1], palm: [-0.2, 0, -1], pole: [1, -0.6, -0.1] }), ...to('left', [0.6, 47.4, -11], 'claw', { point: [1, 0.3, 0], palm: [0.2, 0, 1], pole: [-1, -0.9, -0.2] }) };
    const BLAST = { root: [0, -7, -3], right: [-16, 1, 10], left: [0, 0, -11], body: [-18, 18, 0], head: [18, -14, 8], jaw: [-26, 0, 0], ...to('right', [6.6, 45, -16.4], 'open', { point: [0, 1, -0.2], palm: [0, 0.1, -1], pole: [1, -0.5, 0.1] }), ...to('left', [-1, 42.6, -13.4], 'claw', { point: [1, 0.3, 0], palm: [0.2, 0, 1], pole: [-1, -0.8, 0.2] }) };
    const KICKED = { root: [0.6, -5.4, 6], right: [0, 0, 11], left: [14, 0, -4], body: [20, -10, -4], head: [10, 8, 10], jaw: [-18, 0, 0], ...to('right', [12.6, 53, -8], 'open', { point: [0.3, 1, -0.3], palm: [0, 0.2, -1], pole: [1, -0.5, 0.1] }), ...to('left', [-12.6, 40, -6], 'open', { point: [-0.7, 0.3, -0.6], palm: [0, -0.6, -1], pole: [-1, -0.5, 0.4] }) };
    go('cast', 1, false, [0, {}], [0.2, { ...RAISE, burn: [1, 1, 0.5] }, OUT], ...[0.27, 0.34, 0.41].map((t, i) => [t, more(RAISE, { body: [7 + (i % 2), -18 + (i % 2 ? 3 : -2), -4], head: [12, 12 + (i % 2 ? 4 : -2), 8], burn: [1.1 + i * 0.1, 1, 0.6 + i * 0.2] })]), [0.5, { ...BLAST, burn: [1.4, 1, 1] }, IN], [0.62, { ...KICKED, burn: [1.1, 1, 0.7] }, OUT], [0.78, { root: [1.4, -6, 2], right: [0, 0, 8], left: [0, 0, -5], body: [-26, 2, -9], head: [20, -6, 12], jaw: [-8, 0, 0], ...HEAVY(1, -2), ...HOLD(1), burn: [0.8, 1, 0.3] }, IO], [1, {}, IO]);

    // ── Cuando se suelta a pelear: se abraza el brazo, no le cabe más, y revienta. «Me dijeron... que no dolería...» ──
    const TIGHT = { root: [0.4, -12, 1], right: [0, 0, 4], left: [0, 0, -5], body: [-52, 2, -6], head: [-6, -4, 6], ...to('right', [6.4, 34, -9], 'fist', { point: [-0.8, 0.4, -0.5], palm: [0, 0, 1], pole: [1, -0.6, 0.4] }), ...to('left', [2.6, 35.6, -13.6], 'claw', { point: [1, -0.1, 0.3], palm: [0.2, 0, 1], pole: [-1, -0.5, -0.3] }) };
    const WIDE = { root: [0, -4.6, 0], right: [0, 0, 6], left: [0, 0, -7], body: [22, 0, 0], head: [30, 0, 6], jaw: [-34, 0, 0], ...to('right', [19, 48.6, -2.6], 'claw', { point: [0.7, 0.7, -0.3], palm: [-0.3, 0.4, -1], pole: [0.6, -1, 0.2] }), ...to('left', [-18, 44, -3], 'claw', { point: [-0.8, 0.6, -0.3], palm: [0.3, 0.4, -1], pole: [-0.6, -1, 0.3] }) };
    go('burst', 1.4, false, [0, {}], [0.3, { ...TIGHT, burn: [0.3, 0.8, 0] }, IO], ...[0.36, 0.42, 0.48].map((t, i) => [t, more(TIGHT, { root: [0.4 + (i % 2 ? 0.5 : -0.5), -12.6, 1], body: [-55, 2 + (i % 2 ? 2 : -2), -6], burn: [0.3, 1, 0.3 + i * 0.1] })]), [0.6, { ...WIDE, burn: [1.4, 1, 1] }, BACK], ...[0.68, 0.76, 0.84, 0.92, 1].map((t, i) => [t, more(WIDE, { body: [22 + (i % 2 ? 1.4 : -1.4), 0, 0], head: [30 + (i % 2 ? 2 : -2), i % 2 ? 3 : -3, 6], burn: [1.4, 1, 1] })]), [1.4, {}, IO]);

    // ── Se apaga: las grietas parpadean, el brazo se queda a oscuras, lo mira, y se dobla sobre él. No muere: respira ──
    const OFF = { burn: [0, 0, 0], air: [0, 0, 0] }, K = (h, z, body, x) => { const p = { ...knees(h, z), body }; return { ...p, ...x(p) }; };
    const LAP = (p, y = 0) => ({ ...floor(p, 'right', [9.4, 14.6 + y, -12.4], 'limp', { point: [-0.5, -0.1, -1], palm: [0.1, 1, 0.2], pole: [1, -0.2, 0.7] }), ...floor(p, 'left', [-2.4, 15 + y, -12.8], 'limp', { point: [1, -0.2, -0.3], palm: [0.1, -1, 0.1], pole: [-1, -0.2, 0.6] }) });
    const CURL = (b = 0) => K(10.4, -3, [-50 + b, 4, -9], p => ({ head: [-26 - b * 0.5, 8, 10], ...floor(p, 'right', [14.4, 6, -12], 'limp', { point: [0.2, 0, -1], palm: [-0.2, -1, 0], pole: [1, 0.6, 0.6] }), ...floor(p, 'left', [3.4, 12.4 - b * 0.1, -13.4], 'limp', { point: [1, -0.5, -0.1], palm: [0.1, -1, 0.2], pole: [-1, 0.1, 0.3] }), ...OFF }));
    go('kneel', 5, true, [0, CURL()], [1.4, CURL(3), IO], [2.5, CURL(), IO], [3.9, CURL(3), IO], [5, CURL(), IO]);
    go('death', 4.6, 'hold', [0, {}], [0.14, { ...KICKED, burn: [1.4, 1, 1] }, OUT], [0.5, { root: [1, -6, 3], right: [0, 0, 8], left: [0, 0, -3], body: [-22, 8, -9], head: [16, -12, 14], jaw: [-10, 0, 0], ...HEAVY(1, -2, 'claw'), ...HOLD(1), burn: [1, 0.8, 0.4], air: [0, 100, 0] }, IO],
        [0.72, { root: [-0.6, -4.6, -1], right: [-20, 3, 3], left: [0, 0, -7], body: [-14, -10, -4], head: [6, 12, 6], jaw: [-8, 0, 0], ...HEAVY(3, -5, 'claw'), ...to('left', [-11, 40, -8], 'open', { point: [-0.5, 0, -1], palm: [0, -1, 0], pole: [-1, -0.5, 0.5] }), burn: [0.5, 0.5, 0.2], air: [0, 60, 0] }, IO],
        [1, K(16.4, -2, [-30, 4, -6], p => ({ head: [-6, -2, 8], jaw: [-12, 0, 0], ...LAP(p), burn: [0.7, 0.5, 0.2], air: [0, 50, 0] })), IN], [1.14, K(15.4, -2, [-34, 4, -6], p => ({ head: [-10, -2, 8], jaw: [-8, 0, 0], ...LAP(p), burn: [0.35, 0.4, 0.1], air: [0, 30, 0] })), OUT], [1.7, K(15.6, -2, [-26, 2, -5], p => ({ head: [-10, -12, 6], jaw: [-5, 0, 0], ...LAP(p, 1.4), burn: [0.3, 0.45, 0.1], air: [0, 20, 0] })), IO], [2.1, K(15.6, -2, [-26, 2, -5], p => ({ head: [-12, -14, 6], jaw: [-5, 0, 0], ...LAP(p, 1.6), burn: [0.06, 0.2, 0] , air: [0, 0, 0] })), IO],
        [2.5, K(15.4, -2, [-27, 2, -5], p => ({ head: [-14, -14, 8], ...LAP(p, 1.2), ...OFF })), IO], [3, K(13.4, -2, [-34, 0, -6], p => ({ head: [-6, 4, 6], jaw: [-4, 0, 0], ...LAP(p, 0.4), ...OFF })), IO], [3.9, CURL(-2), IO], [4.6, CURL(), IO]);

    // Sentado, abrazándose las rodillas con el brazo bueno; el otro, en el suelo, a su lado
    const SEAT = (x = {}) => { const root = [0, -28.4, 7], body = [-20, -6, -5]; return { root, body, right: [0, 0, -7], left: [0, 0, -9], ...floor({ root, body }, 'right', [16.4, 6, 3], 'limp', { point: [0.5, 0, -1], palm: [0, -1, 0], pole: [1, 0.5, 0.6] }), ...floor({ root, body }, 'left', [1.6, 17, -11.6], 'limp', { point: [1, -0.3, 0.2], palm: [0, -0.4, 1], pole: [-1, 0, -0.2] }), ...x }; };
    go('sit', 3, true, [0, SEAT({ head: [-14, 6, 8] })], [0.1, SEAT({ head: [-14, 6, 8] })], [0.2, SEAT({ head: [2, -10, 12], jaw: [-8, 0, 0], burn: [1.2, 1, 0.8] }), OUT], [0.5, SEAT({ head: [-8, -14, 8] }), IO], [1.5, SEAT({ head: [-16, 4, 6] }), IO], [1.7, SEAT({ head: [0, -12, 10], jaw: [-8, 0, 0], burn: [1.2, 1, 0.8] }), OUT], [2.1, SEAT({ head: [-10, -4, 8] }), IO], [3, SEAT({ head: [-14, 6, 8] }), IO]);

    // ── Cuando habla ──
    // Saludar: levanta la mano buena, con vergüenza, y el brazo malo le da un tirón
    const HI = (r, x = {}) => ({ body: [-14, 4, -5], head: [8, -4, 14], ...to('left', [-11, 47.6, -9], 'open', { point: [-0.2 + r, 1, 0], palm: [0, 0, -1], pole: [-1, -0.9, 0.2] }), ...x });
    go('greet', 1.5, false, [0, {}], [0.3, HI(0), OUT], [0.45, HI(-0.3), IO], [0.6, HI(0.2), IO], [0.72, HI(-0.1, { body: [-26, 12, -10], head: [20, -10, 16], jaw: [-10, 0, 0], ...HEAVY(3, -3, 'claw'), burn: [1.2, 1, 0.9] }), OUT], [0.95, { root: [1.2, -4, 0.6], body: [-24, 2, -8], head: [18, 0, 12], ...HEAVY(1, -1), ...HOLD(1), burn: [0.9, 1, 0.3] }, IO], [1.5, {}, IO]);
    // Con la derecha: la levanta hasta donde puede, para verla. Con la izquierda: se toca la venda, donde le duele. Con las dos: una es la suya, y la otra ya no
    const LOOK = (y, x = {}) => ({ body: [-16, 6, -5], head: [-2, -14, 10], jaw: [-6, 0, 0], ...to('right', [10.4, 40 + y, -12.6], 'open', { point: [-0.2, 0.9, -0.4], palm: [-0.2, 0.3, 1], pole: [1, -1, 0.1] }), ...HOLD(3, -4), burn: [0.9, 1, 0.4], ...x });
    go('talk_right', 1.8, false, [0, {}], [0.4, LOOK(0), OUT], [0.8, LOOK(1, { head: [-4, -18, 6], ...to('right', [10.4, 41, -12.6], 'claw', { point: [-0.2, 0.9, -0.4], palm: [-0.2, 0.3, 1], pole: [1, -1, 0.1] }) }), IO], [1.15, LOOK(0, { head: [10, 6, 12], burn: [1.1, 1, 0.6] }), IO], [1.35, { root: [1.2, -4.2, 0.6], body: [-25, 0, -9], head: [18, 0, 12], ...HEAVY(0.5, -1), ...HOLD(0.6) }, IN], [1.8, {}, IO]);
    const ACHE = (x = {}) => ({ body: [-17, -12, -6], head: [-6, 8, -6], jaw: [-5, 0, 0], ...to('left', [-4.2, 52, -8.6], 'limp', { point: [0.9, 0.6, 0.3], palm: [0.3, -0.2, 1], pole: [-1, -0.8, 0] }), ...x });
    go('talk_left', 1.7, false, [0, {}], [0.35, ACHE(), OUT], [0.65, ACHE({ head: [-8, 12, -8] }), IO], [0.95, ACHE({ head: [-4, 2, -4], jaw: [-9, 0, 0] }), IO], [1.25, { body: [-16, -2, -6], head: [6, -4, 8], jaw: [-6, 0, 0], ...to('left', [-9, 41.6, -11.4], 'open', { point: [-0.2, 0.1, -1], palm: [0.2, 1, 0.1], pole: [-1, -1, 0.3] }) }, IO], [1.7, {}, IO]);
    const PAIR = (x = {}) => ({ body: [-14, 0, -5], head: [-4, 10, 8], jaw: [-5, 0, 0], ...to('right', [11.4, 36.4, -12.4], 'open', { point: [0, 0.2, -1], palm: [-0.2, 1, 0.1], pole: [1, -1, 0.4] }), ...to('left', [-7.4, 39, -12.4], 'open', { point: [0, 0.2, -1], palm: [0.2, 1, 0.1], pole: [-1, -1, 0.4] }), ...x });
    go('talk_both', 1.8, false, [0, {}], [0.35, PAIR(), OUT], [0.75, PAIR({ head: [-4, 14, 10] }), IO], [1.05, PAIR({ head: [-4, -16, 4], burn: [1, 1, 0.5] }), IO], [1.3, PAIR({ head: [10, 0, 10], ...to('right', [11.4, 35, -12.4], 'claw', { point: [0, 0.1, -1], palm: [-0.2, 1, 0.1], pole: [1, -1, 0.4] }) }), IO], [1.8, {}, IO]);

    T.all({ kneel: 'death' });
};
