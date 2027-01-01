// Los gestos que piden todos los jefes (los de nen_npc, más el cambio de fase y la caída), con codos y rodillas y a la medida de cada cuerpo. Es la base: quien tenga una manera propia de
// saludar, sentarse o caer escribe la suya encima. Las posturas están hechas para una cadera a 42 px y se encogen o crecen con la de cada uno.
//
//     require('./gestos_jefe')(J, m, { wear: { kneel: { tail: SUELO }, sit: { back_pelt: [-84, 0, 0] } } });
//
// wear: lo que cada uno lleva colgando (capa, cola, pelo) en cada gesto. Devuelve KNEEL y SIT, por si hacen falta.
'use strict';
const { more } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack';
module.exports = (J, m, { wear = {} } = {}) => {
    const k = m.size.hip[1] / 42;
    const fit = p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, b === 'root' ? v.map(x => x * k) : b === 'right' || b === 'left' ? [v[0], v[1] * k, v[2] * k] : v]));
    // Lo que lleva puesto se pone en todas las posturas del gesto, menos en la de reposo
    const go = (name, length, loop, ...list) => J.go(m, name, length, loop, ...list.map(([t, p, e]) => [t, Object.keys(p).length ? { ...(wear[name] || {}), ...fit(p) } : p, e]));

    // Rodilla derecha y puño derecho en el suelo, el otro brazo encima de la pierna de delante
    const KNEEL = { root: [0, -20.5, 0], right: [-72, 0, 17], left: [0, 0, -13], body: [-36, 8, 0], head: [-8, -4, 0], right_arm: [46, 4, 8], right_forearm: [8, 0, 0], left_arm: [50, 0, -10], left_forearm: [44, 0, 0] };
    const HEAVE = more(KNEEL, { root: [0, -20.1, 0.3], body: [-33, 8, 0], head: [-13, -4, 0], right_arm: [43, 4, 9], right_forearm: [9, 0, 0], left_arm: [47, 0, -11] }); // cogiendo aire
    go('kneel', 4, true, [0, KNEEL], [1.1, HEAVE, IO], [2, KNEEL, IO], [3.1, HEAVE, IO], [4, KNEEL, IO]);
    // Aturdido: el golpe lo echa atrás, hinca la rodilla, sacude la cabeza y se levanta apoyándose en el puño
    go('stagger', 2.6, false, [0, {}], [0.12, { root: [0, -2, 5], right: [0, 0, 2], body: [16, 10, 4], head: [20, 6, 8], jaw: [-22, 0, 0], right_arm: [-20, 0, 34], left_arm: [-10, 0, -40], right_forearm: [50, 0, 0], left_forearm: [44, 0, 0] }, OUT],
        [0.36, more(KNEEL, { root: [0, -21.4, 0], body: [-44, 8, 0], jaw: [-12, 0, 0] }), IN], [0.5, KNEEL, OUT], [0.95, more(HEAVE, { head: [-26, -4, 0], jaw: [-10, 0, 0] }), IO],
        [1.1, more(HEAVE, { head: [-20, 26, 6] }), IO], [1.26, more(HEAVE, { head: [-20, -30, -6] }), IO], [1.42, more(HEAVE, { head: [-18, 24, 5] }), IO], [1.62, more(HEAVE, { head: [10, -2, 0], jaw: [-6, 0, 0] }), IO],
        [2.1, { root: [0, -8, -1], right: [-20, 0, 9], left: [0, 0, -9], body: [-24, 6, 0], head: [18, 0, 0], jaw: [-6, 0, 0], right_arm: [16, 0, 16], right_forearm: [50, 0, 0], left_arm: [40, 0, -14], left_forearm: [50, 0, 0] }, IO], [2.6, {}, IO]);
    // Vencido: recula, quiere volver a por ti, y la rodilla no le aguanta. No muere: se queda respirando, como en kneel
    go('death', 2.4, 'hold', [0, {}], [0.22, { root: [0, -3, 6], right: [0, 0, 11], body: [20, 12, 6], head: [22, 8, 6], jaw: [-26, 0, 0], right_arm: [-26, 0, 40], left_arm: [-14, 0, -44], right_forearm: [40, 0, 0], left_forearm: [36, 0, 0] }, OUT],
        [0.6, { root: [0, -7, 5], right: [0, 0, 11], body: [-8, -22, 0], head: [2, 16, 0], jaw: [-10, 0, 0], right_arm: [-20, 0, 26], right_forearm: [84, 0, 0], left_arm: [40, 0, -10], left_forearm: [60, 0, 0] }, IO],
        [0.86, { root: [0, -9, -1], right: [-24, 0, 13], left: [0, 0, -9], body: [-22, 10, 4], head: [16, -4, 0], jaw: [-22, 0, 0], right_arm: [40, 0, 14], right_forearm: [60, 0, 0], left_arm: [10, 0, -26], left_forearm: [50, 0, 0] }, IO],
        [1.15, more(KNEEL, { root: [0, -21.6, 0], body: [-46, 8, 0], jaw: [-14, 0, 0] }), IN], [1.3, more(KNEEL, { jaw: [-12, 0, 0] }), OUT], [1.8, more(HEAVE, { jaw: [-8, 0, 0] }), IO], [2.4, KNEEL, IO]);
    // A mitad de combate: se encoge y revienta. Quien pelea con él tiene medio segundo para apartarse
    const OPEN = { root: [0, -5, 0], right: [0, 0, 3], left: [0, 0, -4], body: [12, 0, 0], head: [16, 0, 0], jaw: [-36, 0, 0], right_arm: [-14, 0, 62], left_arm: [-14, 0, -62], right_forearm: [40, 0, 0], left_forearm: [40, 0, 0] };
    const TIGHT = { root: [0, -11, 1], right: [0, 0, 3], left: [0, 0, -4], body: [-34, 0, 0], head: [-14, 0, 0], jaw: [-3, 0, 0], right_arm: [46, 30, 0], left_arm: [46, -30, 0], right_forearm: [100, 0, 0], left_forearm: [100, 0, 0] };
    go('phase2', 1.6, false, [0, {}], [0.4, TIGHT, IO], [0.52, more(TIGHT, { root: [0, -12, 1], body: [-37, 0, 0], head: [-18, 0, 0] })], [0.62, OPEN, BACK],
        ...[0.7, 0.78, 0.86, 0.94, 1.02, 1.1].map((t, i) => [t, more(OPEN, { head: [16 + (i % 2 ? 2 : -2), i % 2 ? 2 : -2, 0], body: [12 + (i % 2 ? 1.2 : -1.2), 0, 0] })]), [1.6, {}, IO]);
    // Lanzar: junta las manos delante del pecho y las abre
    const CLASH = { root: [0, -3, 0], body: [-10, 0, 0], head: [8, 0, 0], right_arm: [44, 26, 22], left_arm: [44, -26, -22], right_forearm: [78, 0, 0], left_forearm: [78, 0, 0] };
    go('cast', 1, false, [0, {}], [0.3, { root: [0, -1, 1], body: [8, 0, 0], head: [-4, 0, 0], right_arm: [30, -20, 50], left_arm: [30, 20, -50], right_forearm: [80, 0, 0], left_forearm: [80, 0, 0] }, OUT], [0.42, CLASH, IN], [0.5, more(CLASH, { root: [0, -4, 0] }), OUT], [0.66, CLASH], [1, {}, IO]);
    go('attack', 0.6, false, [0, {}], [0.08, { body: [0, 18, 0], head: [0, -14, 0], right_arm: [40, 40, 10], right_forearm: [90, 0, 0], left_arm: [16, 0, -16], left_forearm: [50, 0, 0] }, OUT], [0.15, { root: [0, -3, -3], left: [0, 0, -6], body: [-8, 30, 0], head: [6, -24, 0], right_arm: [84, 0, 14], right_forearm: [16, 0, 0], left_arm: [-16, 0, -22], left_forearm: [60, 0, 0] }, IN],
        [0.28, { root: [0, -3, -3], left: [0, 0, -6], body: [-8, 28, 0], head: [6, -22, 0], right_arm: [80, 0, 14], right_forearm: [20, 0, 0], left_arm: [-14, 0, -22], left_forearm: [56, 0, 0] }], [0.6, {}, IO]);
    go('greet', 1.5, false, [0, {}], [0.4, { body: [-3, -6, 0], head: [-6, 4, 0], right_arm: [40, 0, 24], right_forearm: [96, 0, 0] }, OUT], [0.75, { body: [-10, -6, 0], head: [-14, 4, 0], right_arm: [38, 0, 22], right_forearm: [100, 0, 0] }, IO], [1.05, { body: [-3, -4, 0], head: [2, 2, 0], right_arm: [36, 0, 22], right_forearm: [96, 0, 0] }, IO], [1.5, {}, IO]);
    // Hablar: con el antebrazo por delante, dejando caer la mano en cada frase; y con los dos, abre los brazos y se encoge de hombros
    const say = n => { const d = n === 'right' ? 1 : -1, o = (a, f, h, b, e) => ({ [n + '_arm']: [a, 0, 16 * d], [n + '_forearm']: [f, 0, 0], [n + '_hand']: [h, 0, 0], body: [b, 6 * d, 0], head: [e, -6 * d, 2 * d], jaw: [-8, 0, 0] }); return [[0, {}], [0.3, o(24, 78, -10, -2, 2), OUT], [0.5, o(26, 60, 12, -5, 0), IN], [0.8, o(24, 82, -8, -1, 4), IO], [1, o(28, 58, 14, -6, -2), IN], [1.25, o(26, 62, 8, -4, 0), OUT], [1.7, {}, IO]]; };
    go('talk_right', 1.7, false, ...say('right')); go('talk_left', 1.7, false, ...say('left'));
    const SHRUG = { body: [5, 0, 0], head: [8, 0, 8], right_arm: [18, -12, 38], left_arm: [18, 12, -38], right_forearm: [74, 0, 0], left_forearm: [74, 0, 0], jaw: [-8, 0, 0] };
    go('talk_both', 1.9, false, [0, {}], [0.4, more(SHRUG, { head: [6, 0, 6], right_arm: [16, -10, 34], left_arm: [16, 10, -34] }), OUT], [0.9, SHRUG, IO], [1.2, { body: [-4, 0, 0], right_arm: [20, 0, 20], left_arm: [20, 0, -20], right_forearm: [44, 0, 0], left_forearm: [44, 0, 0] }, IN], [1.9, {}, IO]);
    // Sentado en el suelo: una rodilla arriba con el brazo encima, y la otra mano detrás, aguantando el peso
    const SIT = { root: [0, -34, 4], right: [0, 0, -18], left: [0, 0, -27], body: [6, -6, 0], head: [-6, 6, 0], right_arm: [58, 0, 10], right_forearm: [26, 0, 0], right_hand: [20, 0, 0], left_arm: [-38, 0, -18], left_forearm: [4, 0, 0], left_hand: [-20, 0, 0] };
    const SIGH = more(SIT, { body: [9, -6, 0], head: [-4, 4, 2], right_arm: [56, 0, 11], left_arm: [-41, 0, -18] });
    go('sit', 6, true, [0, SIT], [1.5, SIGH, IO], [3, more(SIT, { head: [-2, -16, 0] }), IO], [4.5, more(SIGH, { head: [-2, -14, -2] }), IO], [6, SIT, IO]);
    // Al frenar una carrera: los dos pies delante y el cuerpo que se le va
    go('hit_leap', 0.65, false, [0, { root: [0, -9, -2], right: [0, 0, 6], left: [0, 0, -12], body: [-40, 14, 0], head: [34, -12, 0], right_arm: [-14, 0, 20], right_forearm: [70, 0, 0], left_arm: [-14, 0, -20], left_forearm: [70, 0, 0] }],
        [0.14, { root: [0, -11, 4], right: [6, 0, -8], left: [0, 0, -13], body: [10, 10, 0], head: [0, -6, 0], right_arm: [20, 0, 40], right_forearm: [56, 0, 0], left_arm: [10, 0, -44], left_forearm: [50, 0, 0] }, OUT], [0.3, { root: [0, -9, 2], right: [0, 0, -7], left: [0, 0, -12], body: [-4, 6, 0], right_arm: [16, 0, 26], right_forearm: [40, 0, 0], left_arm: [12, 0, -28], left_forearm: [40, 0, 0] }, IO], [0.65, {}, IO]);
    return { KNEEL: fit(KNEEL), HEAVE: fit(HEAVE), SIT: fit(SIT), OPEN: fit(OPEN), TIGHT: fit(TIGHT) };
};
