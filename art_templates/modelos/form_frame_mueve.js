// Cómo se mueve el Armazón. Todo va a golpes de motor: arranca fuerte, llega y se para en seco. Cada paso cae entero, hunde el cuerpo y se queda ahí un instante. La cabeza gira a tirones y la luz de la
// rendija llega siempre antes que ella. Los puños se estiran por su raíl. Los tiempos de los golpes son los de race/form/kit/Armazon.
//
// Se dibuja a la mitad: 32 píxeles son un bloque. GAIT, los bloques que avanza en cada vuelta: a otro paso se acelera o se frena la animación, y los pies no patinan.
// En la postura, además de los huesos: ext [puño derecho, izquierdo] lo que salen por el raíl (42 como mucho) · door [0 a 1] las compuertas · guard [derecho, izquierdo] los escudos, de 0 a 1 · twist [derecho, izquierdo] lo que gira la muñeca · fire [botas, suelas] y
// jet [derecho, izquierdo] las llamas, de 0 a 1 · core [lo que sale, lo que crece] · flare [0 a 1] · flap [grados] las tapas de las chimeneas · eye [hacia qué lado mira] · lid [0 a 1] la visera · sink [cuánto se hunde la cabeza]
'use strict';
const jefe = require('./jefe'), { at } = require('./patas'), { holder } = require('./brazo'), { more } = jefe, IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', HARD = 'easeOutCubic', BACK = 'easeOutBack';
const GAIT = { walk: 1.6, run: 2.7 };
const STAND = {
    root: [0, -2, 0], right: [0, 0, 2], left: [0, 0, -3], body: [-2, 0, 0], chest: [-5, 3, 0], head: [6, -3, 0],
    right_arm: [0, 0, 1], left_arm: [6, 0, -2], right_forearm: [16, 0, -2], left_forearm: [14, 0, 2], right_hand: [0, 0, 0], left_hand: [0, 0, 0],
};
const OWN = { ext: [0, 0, 0], door: [0, 0, 0], guard: [0, 0, 0], twist: [0, 0, 0], fire: [0, 0, 0], jet: [0, 0, 0], core: [0, 0, 0], flare: [0, 0, 0], flap: [0, 0, 0], eye: [0, 0, 0], lid: [0, 0, 0], sink: [0, 0, 0] };
const PLACES = ['root', 'right', 'left'], SIDES = [['right', 1, 0], ['left', -1, 1]];
// La misma postura, del otro lado
const flip = p => Object.fromEntries(Object.entries(p).map(([b, v]) => {
    const other = b.startsWith('right') ? b.replace('right', 'left') : b.startsWith('left') ? b.replace('left', 'right') : b;
    return [other, ['ext', 'guard', 'jet', 'twist'].includes(b) ? [v[1], v[0], v[2] || 0] : ['right', 'left', 'fire', 'core', 'door', 'flare', 'flap', 'lid', 'sink'].includes(b) ? v : b === 'root' || b === 'eye' ? [-v[0], v[1], v[2]] : [v[0], -v[1], -v[2]]];
}));

module.exports = m => {
    // Lo que se dice en la postura, pasado a huesos
    const dress = (out, times, o) => {
        const own = {}, turn = (b, t) => out[b] && out[b].rotation ? at(out[b].rotation, t) : [0, 0, 0], every = f => times.map(t => [t, f(t)]), tiny = v => Math.max(0.002, v);
        for (const b in OWN) { const track = out[b] || [[0, OWN[b]]]; own[b] = t => at(track, t); delete out[b]; }
        const flicker = (t, i) => 1 + 0.16 * Math.sin(t / o.length * 2 * Math.PI * Math.round(o.length * 9) + i * 1.9); // la llama tiembla, y el bucle casa
        for (const [n, k, i] of SIDES) {
            out[n + '_rod'] = { position: every(t => [0, -own.ext(t)[i] / 2, 0]) };
            out[n + '_fist'] = { ...out[n + '_fist'], position: every(t => [0, -own.ext(t)[i], 0]), rotation: every(t => [0, k * own.twist(t)[i], 0]) };
            out[n + '_guard'] = { rotation: every(t => [0, k * 88 * own.guard(t)[i], 0]), position: every(t => [-k * 7.6 * own.guard(t)[i], 0, 10.4 * own.guard(t)[i]]), scale: every(t => { const s = own.guard(t)[i]; return [1, 1 + 0.5 * s, 1 + 0.18 * s]; }) };
            out[n + '_door'] = { rotation: every(t => [0, -k * 116 * own.door(t)[0], 0]) };
            out[n + '_jet'] = { scale: every(t => { const s = own.jet(t)[i]; return [tiny(s), tiny(s * flicker(t, i)), tiny(s)]; }) };
            out[n + '_flame'] = { scale: every(t => { const s = own.fire(t)[0]; return [tiny(s), tiny(s * flicker(t, i)), tiny(s)]; }) };
            out[n + '_sole_flame'] = { scale: every(t => { const s = own.fire(t)[1]; return [tiny(s), tiny(s * flicker(t, i + 2)), tiny(s)]; }) };
            out[n + '_flap'] = { rotation: every(t => [-own.flap(t)[0] * (i ? 0.8 : 1), 0, 0]) };
            if (!out[n + '_pauldron']) out[n + '_pauldron'] = { rotation: every(t => { const r = turn(n + '_arm', t); return [Math.max(-14, Math.min(34, r[0] * 0.34)), 0, k * Math.max(-12, Math.min(34, k * r[2] * 0.6 - 2))]; }) };
        }
        out.core = { position: every(t => [0, 0, -own.core(t)[0]]), scale: every(t => { const s = 1 + own.core(t)[1]; return [s, s, 1]; }) };
        out.flare = { scale: every(t => { const s = own.flare(t)[0]; return [tiny(s * flicker(t, 0)), tiny(s * flicker(t, 1)), tiny(s)]; }), rotation: every(t => [0, 0, own.flare(t)[1]]) };
        out.eye = { position: every(t => [own.eye(t)[0], own.eye(t)[1], 0]) }; out.lid = { position: every(t => [0, -4.4 * own.lid(t)[0], -0.3 * own.lid(t)[0]]) }; out.head = { ...out.head, position: every(t => [0, -own.sink(t)[0], 0]) };
        jefe.trail(out, times, o, { bones: ['antenna'], of: ['body', 'chest', 'head'], k: 1.4, lag: 0.07, max: 28 });
        if (!loose) jefe.handsUp(m, out, times, { tips: [[22.6, 17, -8], [22.6, 17, 5]] });
    };
    let loose = false;
    const J = jefe.of(m, { rest: STAND, own: OWN, stance: { wide: 2.2, toes: 9 }, toe: 14, heel: 9, dress });
    const put = holder(m.size); // pone un puño donde se diga, contado desde el suelo
    const P = p => more(STAND, p), go = (name, length, loop, ...list) => J.go(m, name, length, loop, ...list);
    const arms = (r, l, rf, lf) => ({ right_arm: r, left_arm: l, right_forearm: rf, left_forearm: lf });

    // Quieto: los pistones lo suben y lo bajan, mira a un lado y a otro a tirones, y la muñeca derecha da un cuarto de vuelta para probarse
    const UP = { root: [0, -1, 0.2], chest: [-3, 3, 0] }, L = { head: [4, 20, 0] }, R = { head: [7, -24, 0] }, TW = { right_hand: [0, 90, 0], right_forearm: [30, 0, -2], right_arm: [4, 0, 7] };
    go('idle', 4, true, [0, {}], [0.5, P({ ...UP, eye: [0, 0, 0] }), IO], [0.62, P({ ...UP, eye: [3, 0, 0] }), OUT], [0.84, P({ ...UP, ...R, eye: [3, 0, 0], core: [0, 0.06, 0] }), HARD], [1.45, P({ ...R, eye: [3, 0, 0] }), IO], [1.56, P({ ...R, eye: [-3, 0, 0] }), OUT], [1.9, P({ ...L, eye: [-3, 0, 0], flap: [0, 0, 0] }), HARD],
        [2, P({ ...L, eye: [-3, 0, 0], flap: [34, 0, 0], core: [0, 0, 0] }), OUT], [2.3, P({ ...UP, ...L, eye: [0, 0, 0], flap: [0, 0, 0] }), IO], [2.52, P({ ...UP, ...L, ...TW, head: [-4, -10, 0], eye: [2, -0.4, 0], core: [0, 0.06, 0] }), HARD], [2.95, P({ ...UP, ...L, ...TW, head: [-4, -12, 0], eye: [2, -0.4, 0] }), IO], [3.15, P({ head: [-2, -10, 0], eye: [0, 0, 0] }), HARD], [3.4, P({ flap: [0, 0, 0] }), HARD], [3.5, P({ flap: [20, 0, 0] }), OUT], [3.7, {}, IO], [4, {}]);

    // Andar: el pie cae, el cuerpo se hunde con él y se para. Correr es lo mismo con más prisa, echado hacia delante, y con un instante en el aire
    const pace = (name, W, on, { dip, high, lean, twist, swing, lift, sway }) => {
        const reach = GAIT[name] * 32 * on / 2;
        const S = (y, x, t, more_ = {}) => P({ root: [x * sway, y, 0], body: [-lean * 0.4, 0, x * 1.2], chest: [-5 - lean * 0.6, t, x * 1.6], head: [6 + lean * 0.8, -t * 0.9, -x * 2], ...arms([swing * -t / twist, 0, 7], [swing * t / twist, 0, -7], [24 + lean, 0, -3], [24 + lean, 0, 3]), ...more_ });
        // A cero pisa el derecho, con el brazo izquierdo delante; a la mitad, el otro
        const half = k => [[0, S(high, 0, -twist * k)], [0.07, S(dip, k, -twist * k, { flap: [30, 0, 0] }), HARD], [0.2, S(dip + 0.3, k, -twist * k, { flap: [0, 0, 0] }), IO], [0.36, S((dip + high) / 2, k * 0.8, twist * k * 0.5), IO]];
        const list = [...half(1).map(([u, p, e]) => [u * W, p, e]), ...half(-1).map(([u, p, e]) => [(u + 0.5) * W, p, e || IO]), [W, S(high, 0, -twist), IO]];
        J.act(m, name, W, true, { ...J.tracks(list), right: J.step(W, reach, 0, { lift, on, roll: 12, push: 14 }), left: J.step(W, reach, 0.5, { lift, on, roll: 12, push: 14 }) });
    };
    pace('walk', 0.9, 0.6, { dip: -6.6, high: -4, lean: 4, twist: 9, swing: 22, lift: 6, sway: 2.4 });
    pace('run', 0.64, 0.42, { dip: -8, high: -4.4, lean: 16, twist: 14, swing: 40, lift: 9, sway: 1.4 });

    // ── Los golpes ───────────────────────────────────────────────────────────
    // El puñetazo: recoge, suelta la cadera y el puño sale por el raíl. Cae a 0,25 y a 0,5 ya está de pie
    {
        const COCK = P({ root: [0, -5, 4], left: [0, 0, -8], body: [-2, -10, 0], chest: [-4, -26, 0], head: [6, 30, 0], eye: [0, 0, 0], ...arms([-34, 0, 12], [44, 0, -6], [92, 0, -6], [52, 0, 14]) });
        const HIT = P({ root: [0, -8, -9], left: [0, 0, -14], right: [-16, 0, 9], body: [-8, 14, 0], chest: [-8, 30, 0], head: [12, -38, 0], ext: [42, 0, 0], flap: [40, 0, 0], ...arms([86, -42, 0], [-18, 0, -14], [3, 0, 0], [64, 0, 8]) });
        const punch = f => [[0, f({})], [0.13, f(COCK), HARD], [0.25, f(HIT), IN], [0.31, f(more(HIT, { root: [0, -7.6, -8], ext: [38, 0, 0], flap: [20, 0, 0] })), OUT], [0.4, f(more(HIT, { root: [0, -5, -4], left: [0, 0, -8], right: [0, 0, 5], ext: [6, 0, 0], body: [-5, 6, 0], chest: [-6, 14, 0], head: [8, -16, 0], flap: [0, 0, 0], ...arms([52, -14, 0], [0, 0, -8], [34, 0, 0], [30, 0, 4]) })), IO], [0.5, {}, IO]];
        go('punch_right', 0.5, false, ...punch(p => p)); go('punch_left', 0.5, false, ...punch(p => Object.keys(p).length ? more(STAND, flip(p)) : p));
    }

    // El puño suelto: apunta con el brazo entero, la otra mano sujeta el codo, prende y a 0,35 se va. Desde ahí right_fist está encogido: lo dibuja el juego por su cuenta. Se queda apuntando hasta que vuelva
    {
        const AIM = P({ root: [0, -7, -2], left: [0, 0, -13], right: [0, 0, 10], body: [-4, 10, 0], chest: [-6, 24, 0], head: [8, -31, 0], ...arms([88, -34, 0], [-36, 0, -14], [3, 0, 0], [84, 0, 6]) });
        const KICK = more(AIM, { root: [0, -5, 6], body: [3, 6, 0], chest: [6, 14, 0], head: [-4, -18, 0], flap: [60, 0, 0], right_arm: [108, -20, 0], right_forearm: [18, 0, 0] }), WAIT = more(AIM, { root: [0, -5, 2], flap: [0, 0, 0], ...arms([84, -34, 0], [-22, 0, -12], [6, 0, 0], [60, 0, 6]) });
        const gone = (...k) => ({ scale: k.map(([t, v]) => [t, [v, v, v]]) });
        const act = (name, length, loop, scale, ...list) => J.act(m, name, length, loop, { ...J.tracks(list), right_fist: gone(...scale) });
        act('fist', 0.8, 'hold', [[0, 1], [0.35, 1], [0.36, 0.002], [0.8, 0.002]], [0, {}], [0.16, AIM, HARD], [0.22, more(AIM, { ext: [-2, 0, 0], jet: [0.5, 0, 0], root: [0.3, -6.4, 2] }), OUT], [0.3, more(AIM, { ext: [-2, 0, 0], jet: [1.1, 0, 0], root: [-0.3, -6.6, 1.4] })], [0.35, more(AIM, { ext: [16, 0, 0], jet: [1.3, 0, 0], root: [0, -6.4, 2] }), IN], [0.36, more(AIM, { root: [0, -6.2, 2.4] })], [0.43, KICK, HARD], [0.62, WAIT, IO], [0.8, WAIT]);
        // Y cuando vuelve: encaja de golpe y le empuja el brazo hacia atrás
        act('catch', 0.5, false, [[0, 0.002], [0.04, 0.002], [0.05, 1], [0.5, 1]], [0, WAIT], [0.05, more(WAIT, { ext: [14, 0, 0] })], [0.1, more(WAIT, { ext: [0, 0, 0] }), IN], [0.18, more(WAIT, { root: [0, -6, 6], body: [1, 0, 0], chest: [2, -8, 0], head: [2, 4, 0], flap: [40, 0, 0], ...arms([40, 0, 2], [14, 0, -9], [66, 0, -4], [36, 0, 4]) }), HARD], [0.5, {}, IO]);
    }

    // Propulsores: se agacha, prende, y a 0,3 despega. En el aire, las piernas le cuelgan y los brazos hacen de alas. Al caer, clava un puño y una rodilla
    {
        const LOW = P({ root: [0, -15, 1], body: [-16, 0, 0], chest: [-16, 0, 0], head: [28, 0, 0], ...arms([-44, 0, 16], [-44, 0, -16], [30, 0, -4], [30, 0, 4]), flap: [70, 0, 0] }), OFF = P({ root: [0, 1, -1], right: [-20, 3, 3], left: [-20, 3, 1], body: [-6, 0, 0], chest: [-4, 0, 0], head: [16, 0, 0], ...arms([-26, 0, 22], [-26, 0, -22], [10, 0, -4], [10, 0, 4]), flap: [70, 0, 0] });
        loose = true;
        go('launch', 0.3, 'hold', [0, {}], [0.16, LOW, HARD], [0.22, more(LOW, { fire: [0.7, 0.3, 0], root: [0.3, -15.4, 1] })], [0.3, more(OFF, { fire: [1.5, 1.3, 0] }), IN]);
        const FLY = (y, a, f) => P({ root: [0, y, 0], right: [-26, 7 + a, 7], left: [-30, 4 - a, 12], body: [-8, 0, 0], chest: [-8, 2 * a, a], head: [18, -2 * a, -a], ...arms([-30 - 2 * a, 0, 30 + a], [-30 + 2 * a, 0, -30 + a], [22, 0, -6], [22, 0, 6]), fire: [f, f * 0.9, 0], flap: [62 + 6 * a, 0, 0] });
        go('air', 0.8, true, [0, FLY(0, -1, 1.25)], [0.2, FLY(0.6, 0, 1.05), IO], [0.4, FLY(0, 1, 1.25), IO], [0.6, FLY(-0.6, 0, 1.05), IO], [0.8, FLY(0, -1, 1.25), IO]);
        const LAND = put(P({ root: [0, -17, 3], right: [-34, 0, 17], left: [0, 0, -13], body: [-16, 8, 0], chest: [-20, 14, 0], head: [26, -18, 0], ...arms([0, 0, 0], [-50, 0, -34], [0, 0, 0], [26, 0, 6]), flap: [80, 0, 0] }), 'right', [15, 10, -28], [22, 33, -27], [14, -3, -28]);
        go('slam', 0.5, false, [0, more(LAND, { root: [2, -9, -1], body: [-10, 6, 0], ...arms([70, 0, 8], [-40, 0, -34], [40, 0, 0], [26, 0, 6]), fire: [0.6, 0, 0] })], [0.06, more(LAND, { fire: [0, 0, 0] }), IN], [0.13, more(LAND, { root: [3, -18, -3] }), OUT], [0.24, more(LAND, { root: [3, -16.6, -3], flap: [10, 0, 0] }), IO], [0.5, {}, IO]);
        loose = false;
    }

    // Cerrarse: se hunde entre los hombros, cruza los puños por delante y los dos escudos se abren en pared. En bucle, aguantando: todo él tiembla un poco
    {
        loose = true;
        const WALL = ['right', 'left'].reduce((p, n) => { const k = n === 'right' ? 1 : -1; return put(p, n, [k * 10, 69, -14], [k * 18, 49, -11], [k * 10, 80, -14]); }, P({ root: [0, -12, 8], body: [-3, 0, 0], chest: [-2, 0, 0], head: [2, 0, 0], sink: [5, 0, 0], lid: [1, 0, 0], guard: [1, 1, 0], twist: [26, 26, 0] }));
        const SHUT = (x, a) => more(WALL, { root: [x, -12 + a * 0.3, 8], chest: [-2 + a, 0, x], core: [0, 0.1 * a, 0] });
        const beat = [[0, 0], [0.1, 1], [0.2, -0.3], [0.3, 0.2], [0.5, 0], [0.6, 1], [0.7, -0.3], [0.8, 0.2], [1, 0]]; // dos latidos por vuelta
        go('shut', 1, true, ...beat.map(([t, a], i) => [t, SHUT(i % 2 ? 0.25 : 0, a), IO]));
        loose = false;
    }

    // Abrir el pecho: se planta, las compuertas giran, sale el núcleo, y de 0,6 a 1,6 aguanta el retroceso mientras sale el rayo. Después se cierra de un portazo
    {
        const SET = P({ root: [0, -8, 2], left: [0, 0, -6], right: [0, 0, 8], body: [-4, 0, 0], chest: [4, 0, 0], head: [2, 0, 0], ...arms([-26, 0, 32], [-26, 0, -32], [62, 0, -10], [62, 0, 10]) }), OPEN = more(SET, { chest: [-4, 0, 0], head: [6, 0, 0], door: [1, 0, 0], core: [5, 0.25, 0], flap: [70, 0, 0] });
        const FIRE = (i, back) => more(OPEN, { root: [i % 2 ? 0.35 : -0.35, -9 + (i % 3) * 0.25, 3 + back], chest: [1 + (i % 2) * 1.2, 0, i % 2 ? 0.7 : -0.7], head: [3, 0, 0], core: [6, 0.4 + 0.12 * (i % 2), 0], flare: [0.62 + 0.1 * (i % 2), 90 * (i * 0.1), 0] });
        go('chest', 2, false, [0, {}], [0.22, SET, HARD], [0.3, more(SET, { door: [0.08, 0, 0] }), OUT], [0.46, OPEN, BACK], [0.56, more(OPEN, { core: [5.4, 0.3, 0], flare: [0.3, 0, 0], root: [0, -9, 0] }), IN], [0.6, FIRE(0, 0), OUT], ...Array.from({ length: 10 }, (_, i) => [+(0.7 + i * 0.1).toFixed(2), FIRE(i + 1, Math.min(4, 0.6 * (i + 1)))]),
            [1.66, more(OPEN, { root: [0, -8, 5], flare: [0, 90, 0], core: [5, 0.1, 0], chest: [-10, 0, 0], head: [10, 0, 0] }), OUT], [1.76, more(SET, { door: [1, 0, 0], core: [0, 0, 0], root: [0, -7, 4], chest: [-8, 0, 0] }), IO], [1.86, more(SET, { root: [0, -7, 3], chest: [-10, 0, 0], head: [10, 0, 0], flap: [60, 0, 0] }), IN], [2, {}, IO]);
    }
};
module.exports.GAIT = GAIT;
