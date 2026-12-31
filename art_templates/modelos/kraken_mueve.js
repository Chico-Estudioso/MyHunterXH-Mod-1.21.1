// Cómo se mueve el Kraken. Los seis brazos de abajo pisan y no patinan (tentaculos.js); las dos manos van a lo suyo: cuentan, agarran y tapan los ojos.
// El manto es su pulmón: se hincha antes de lanzar y se vacía de golpe.
'use strict';
const { at } = require('./patas');
module.exports = (m, { both, keys, ramp, wave }, s, arms, { MANTLE, PIVOT, CURL }) => {
    const TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), { mix } = s, R = v => Math.round(v * 1000) / 1000, sm = v => v * v * (3 - 2 * v);
    const SIDES = ['right', 'left'], LEGS = Object.keys(arms).filter(n => n.includes('arm')), HANDS = ['right_hand', 'left_hand'], ALL = Object.keys(arms);
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
    const every = (list, f) => Object.assign({}, ...list.map(f));
    const frame = tracks => t => ({ r: at((tracks || {}).rotation, t), p: (tracks || {}).position ? at(tracks.position, t) : [0, 0, 0] });
    const mant = (...k) => s.poses(s.names('mantle', 4), 1, MANTLE, k);
    const puff = (...list) => ({ mantle_1: { scale: keys(...list.map(([t, k, e]) => [t, 1 + k, 1 + k * 0.9, 1 + k * 0.4, e])) } });
    const lids = (...list) => both({ right_lid: { scale: keys(...list.map(([t, k, e]) => [t, 1, 0.6 + 2.7 * k, 1, e])) } }); // 0 abierto del todo, 1 cerrado
    const fins = (L, amp, turns, lift = 0) => both({ right_fin: { rotation: wave(L, [amp * 0.4, 0, amp], { turns, base: [0, 0, lift] }) } });
    const beak = (...list) => ({ beak: { rotation: keys(...list.map(([t, a, e]) => [t, a * 0.5, 0, 0, e])) }, beak_low: { rotation: keys(...list.map(([t, a, e]) => [t, -a, 0, 0, e])) } });
    const join = (...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; return out; };
    const move = (foot, x, y, z) => [foot[0] + x, foot[1] + y, foot[2] + z];
    // La punta, siempre buscando: se enrosca y se estira a destiempo.
    const tip = (v, k = 1) => [[CURL[0][0] + 5 * k * sin(v), CURL[0][1] + 16 * k * sin(v + 0.2)], [CURL[1][0] + 20 * k * sin(v + 0.15), CURL[1][1] + 26 * k * sin(v + 0.3)]];
    // Los pies clavados mientras el cuerpo hace lo que quiera. lift(t) → cuánto se levanta y se adelanta ese brazo.
    const stand = (name, L, body, n, extra = () => ({}), turns = 1) => {
        const a = arms[name], phase = LEGS.indexOf(name) * 0.17, list = [];
        for (let i = 0; i <= n; i++) {
            const t = L * i / n, w = i === n ? 0 : i / n, { x = 0, y = 0, z = 0, calm = 1 } = extra(t);
            list.push([R(t), a.planted(move(a.foot, x * (a.left ? -1 : 1), y, z), body(t), tip(turns * w + phase, calm))]);
        }
        return a.poses(list, body);
    };
    const REST = arms.right_hand.rest;
    // Lo que saben hacer las manos
    const OPEN = [[20, 70], [50, 74], [60, 60], [44, 40], [20, 24], [16, 14], [40, 10]], GRAB = [[4, 12], [4, 6], [0, -4], [-2, -16], [-4, -34], [-8, -62], [-10, -100]], HOLD = [[8, 30], [10, 16], [2, -14], [-6, -52], [-10, -100], [-12, -150], [-14, -196]], PULL = [[10, 56], [24, 40], [10, -20], [-20, -66], [-30, -112], [-30, -160], [-26, -200]];
    const HIDE = [[24, 40], [64, 50], [84, 20], [70, -60], [40, -110], [16, -130], [10, -140]], BACK = [[10, 84], [26, 104], [30, 110], [16, 96], [0, 76], [-10, 60], [10, 50]];
    const wag = (list, e, a) => list.map(([x, y], i) => [x + e * i / 6, y + a * i / 6]);
    const hands = (list, body) => every(HANDS, h => arms[h].poses(list, body));

    // ── En reposo: una mano cuenta sobre la otra, repasa los aros y de pronto mira de reojo ─
    {
        const L = 4, body = { position: wave(L, [0, 0.5, 0], { turns: 2, base: [0, 0.2, 0] }), rotation: wave(L, [1, 2.4, 1], { phase: 0.1 }) }, f = frame(body);
        const PALM = [[-14, 46], [4, 26], [24, -4], [14, -40], [6, -60], [0, -50], [16, -30]], TAP = [[4, 46], [30, 26], [34, -10], [6, -44], [-34, -60], [-60, -50], [-50, -30]];
        const tap = [[0, REST], [0.4, wag(TAP, 30, 0), 'easeInOutSine']];
        for (const t of [0.56, 0.86, 1.16]) tap.push([t, TAP, 'easeInQuad'], [t + 0.16, wag(TAP, 34, 8), 'easeOutQuad']);
        tap.push([1.7, wag(TAP, 40, -10), 'easeInOutSine'], [2.4, wag(TAP, 40, -10)], [2.56, TAP, 'easeInQuad'], [2.74, wag(TAP, 34, 0), 'easeOutQuad'], [3.3, wag(REST, 10, 10), 'easeInOutSine'], [L, REST, 'easeInOutSine']);
        add('idle', L, true, join({ body, head: { rotation: keys([0, 0, 0, 0], [0.4, 8, -4, 0, 'easeInOutSine'], [1.3, 9, -4, 0], [1.5, -4, 24, 8, 'easeInOutSine'], [2.3, -4, 26, 8], [2.5, 8, -4, 0, 'easeInOutSine'], [3, 8, -4, 0], [L, 0, 0, 0, 'easeInOutSine']) } },
            every(LEGS, n => stand(n, L, f, 24, t => n === 'right_arm_b' ? { y: 5 * sm(ramp(t, 1.6, 1.9)) * (1 - sm(ramp(t, 2.1, 2.3))) + 3 * sin(Math.max(0, Math.min(0.5, (t - 2.6) / 0.5))), x: 3 * sm(ramp(t, 1.6, 2)) * (1 - sm(ramp(t, 2.6, 3))), calm: 1 } : {}, 2)),
            arms.right_hand.poses(tap, f), arms.left_hand.poses([[0, REST], [0.4, PALM, 'easeInOutSine'], [1.3, wag(PALM, 4, 4), 'easeInOutSine'], [2.7, PALM, 'easeInOutSine'], [3.4, wag(REST, -8, 8), 'easeInOutSine'], [L, REST, 'easeInOutSine']], f),
            mant([0, MANTLE], [1, wag4(MANTLE, 6, 5), 'easeInOutSine'], [2.2, wag4(MANTLE, -4, -9), 'easeInOutSine'], [3.2, wag4(MANTLE, 5, 4), 'easeInOutSine'], [L, MANTLE, 'easeInOutSine']),
            puff([0, 0], [1, 0.07, 'easeInOutSine'], [1.9, -0.02, 'easeInOutSine'], [2.9, 0.07, 'easeInOutSine'], [L, 0, 'easeInOutSine']),
            lids([0, 0.22], [1.36, 0.22], [1.46, 1, 'easeInQuad'], [1.58, 0.12, 'easeOutQuad'], [2.3, 0.14], [2.42, 1, 'easeInQuad'], [2.54, 0.22, 'easeOutQuad'], [3.4, 0.22], [3.48, 1], [3.6, 0.22], [L, 0.22]),
            fins(L, 7, 2), beak([0, 0], [L, 0]), { siphon: { rotation: wave(L, [4, 5, 0], { turns: 2, phase: 0.3 }) } }));
    }
    function wag4(list, e, a) { return list.map(([x, y], i) => [x + e * (i + 1) / 4, y + a * (i + 1) / 4]); }

    // ── Andar y correr: el pie va hacia atrás justo lo que el cuerpo hacia delante. Entre paso y paso, el brazo se recoge y tantea ─
    const gait = (name, L, part, stride, lift, off, body, hand, more, n = 16) => {
        const f = frame(body);
        add(name, L, true, join({ body }, every(LEGS, leg => {
            const a = arms[leg], list = [];
            for (let i = 0; i <= n; i++) {
                const v = ((i % n) / n + off[leg]) % 1, up = v > part ? (v - part) / (1 - part) : 0, z = v <= part ? stride * (v / part - 0.5) : stride * (0.5 - sm(up)), y = up ? lift * Math.sin(Math.PI * up) : 0;
                list.push([R(L * i / n), a.planted(move(a.foot, 0, y, z), f(L * (i % n) / n), [[CURL[0][0] - 36 * Math.sin(Math.PI * up), CURL[0][1]], [CURL[1][0] - 60 * Math.sin(Math.PI * up) + 10 * sin(v), CURL[1][1] - 20 * sin(v)]])]);
            }
            return a.poses(list, f);
        }), ...HANDS.map((h, i) => arms[h].poses(Array.from({ length: 13 }, (_, j) => [R(L * j / 12), wag(hand, 14 * sin((j % 12) / 12 + i * 0.5), 12 * sin((j % 12) / 12 + 0.25 + i * 0.5))]), f)), more));
    };
    gait('walk', 0.9, 0.62, 9, 4, { right_arm_c: 0, right_arm_b: 0.33, right_arm_a: 0.66, left_arm_c: 0.5, left_arm_b: 0.83, left_arm_a: 0.16 }, { position: wave(0.9, [0, 0.5, 0], { turns: 2, base: [0, 0.1, 0] }), rotation: wave(0.9, [1.4, 3, 2.4], { phase: 0.1 }) }, REST, join(
        s.flow(s.names('mantle', 4), 1, MANTLE, 0.9, t => MANTLE.map(([e], i) => [e - 4 + 4 * sin(2 * t / 0.9 - i * 0.12), 6 * sin(t / 0.9 - i * 0.12)])), puff([0, 0], [0.225, 0.04, 'easeInOutSine'], [0.45, 0, 'easeInOutSine'], [0.675, 0.04, 'easeInOutSine'], [0.9, 0, 'easeInOutSine']), lids([0, 0.3], [0.9, 0.3]), fins(0.9, 9, 1)));
    const CARRY = [[4, 78], [22, 70], [18, 40], [-4, 14], [-20, 0], [-30, -10], [10, -10]];
    gait('run', 0.44, 0.4, 14, 5, { right_arm_a: 0, left_arm_b: 0.04, right_arm_c: 0.08, left_arm_a: 0.5, right_arm_b: 0.54, left_arm_c: 0.58 }, { position: wave(0.44, [0, 0.9, 0], { turns: 2, base: [0, -0.4, 0] }), rotation: wave(0.44, [2, 2, 3], { phase: 0.1, base: [-7, 0, 0] }) }, CARRY, join(
        s.flow(s.names('mantle', 4), 1, MANTLE, 0.44, t => [40, 24, 8, -2].map((e, i) => [e + 5 * sin(2 * t / 0.44 - i * 0.12), 5 * sin(t / 0.44 - i * 0.12)]), { base: t => [-7 * 0, 0, 0] }), puff([0, 0], [0.11, 0.05], [0.22, 0], [0.33, 0.05], [0.44, 0]), lids([0, 0.1], [0.44, 0.1]), fins(0.44, 12, 2, -10)));

    // ── Atacar: abre las dos manos bien altas (aviso), las cierra de golpe delante, aprieta dos veces y tira hacia el pico ─
    {
        const L = 1, body = { position: keys([0, 0, 0, 0], [0.24, 0, 1.4, 2.6, 'easeInOutSine'], [0.33, 0, 1.6, 3], [0.42, 0, -1.4, -3.4, 'easeInQuad'], [0.6, 0, -1.6, -3.6], [0.78, 0, 0.4, 1.6, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            rotation: keys([0, 0, 0, 0], [0.24, 14, 0, 0, 'easeInOutSine'], [0.33, 16, 0, 0], [0.42, -9, 0, 0, 'easeInQuad'], [0.6, -8, 0, 0], [0.78, 8, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) }, f = frame(body);
        add('attack', L, false, join({ body }, every(LEGS, n => stand(n, L, f, 28)),
            hands([[0, REST], [0.22, OPEN, 'easeInOutSine'], [0.34, wag(OPEN, 14, 10)], [0.42, GRAB, 'easeInQuad'], [0.48, HOLD, 'easeOutQuad'], [0.53, wag(HOLD, 0, 26), 'easeInOutSine'], [0.58, wag(HOLD, 0, -14), 'easeInOutSine'], [0.78, PULL, 'easeInOutSine'], [L, REST, 'easeInOutSine']], f),
            mant([0, MANTLE], [0.26, wag4(MANTLE, 10, 0), 'easeInOutSine'], [0.34, wag4(MANTLE, 14, 0)], [0.44, wag4(MANTLE, -46, 0), 'easeInQuad'], [0.6, wag4(MANTLE, -20, 0), 'easeInOutSine'], [L, MANTLE, 'easeInOutSine']),
            puff([0, 0], [0.32, 0.14, 'easeInOutSine'], [0.42, -0.08, 'easeInQuad'], [0.6, 0], [L, 0]), lids([0, 0.22], [0.2, 0, 'easeOutQuad'], [0.4, 0], [0.44, 0.5], [0.6, 0.45], [L, 0.22, 'easeInOutSine']),
            beak([0, 0], [0.5, 0], [0.7, 30, 'easeOutQuad'], [0.8, 0, 'easeInQuad'], [L, 0]), fins(L, 10, 2)));
    }

    // ── Lanzar: coge aire, se hincha entero y se tapa los ojos con las manos (aviso); se vacía de golpe por el sifón ─
    {
        const L = 1.4, HIT = 0.62, body = { position: keys([0, 0, 0, 0], [0.44, 0, -3.4, 0, 'easeInOutSine'], [0.54, 0, -3.8, 0], [HIT, 0, 2.4, 3.4, 'easeOutQuad'], [1.02, 0, 1.4, 2.4], [L, 0, 0, 0, 'easeInOutSine']),
            rotation: keys([0, 0, 0, 0], [0.44, -4, 0, 0, 'easeInOutSine'], [0.54, -6, 0, 0], [HIT, 9, -6, 0, 'easeOutBack'], [1.02, 6, -5, 0], [L, 0, 0, 0, 'easeInOutSine']) }, f = frame(body);
        add('cast', L, false, join({ body, siphon: { rotation: keys([0, 0, 0, 0], [0.44, -20, 14, 0, 'easeInOutSine'], [HIT, 4, 20, 0, 'easeOutBack'], [0.7, -4, 20, 0], [0.8, 4, 20, 0], [0.9, -3, 20, 0], [1.02, 2, 20, 0], [L, 0, 0, 0, 'easeInOutSine']), scale: keys([0, 1, 1, 1], [0.44, 0.9, 0.9, 0.8, 'easeInOutSine'], [HIT, 1.35, 1.35, 1.5, 'easeOutBack'], [1.02, 1.2, 1.2, 1.3], [L, 1, 1, 1, 'easeInOutSine']) } },
            every(LEGS, n => stand(n, L, f, 28, t => ({ calm: 1 - 0.7 * ramp(t, 0.3, 0.5) * (1 - ramp(t, 1, 1.3)) }))),
            hands([[0, REST], [0.4, HIDE, 'easeInOutSine'], [0.54, wag(HIDE, -10, -8)], [HIT, OPEN, 'easeOutQuad'], [0.8, wag(OPEN, -20, 16), 'easeInOutSine'], [1.02, wag(OPEN, -10, 0), 'easeInOutSine'], [L, REST, 'easeInOutSine']], f),
            mant([0, MANTLE], [0.44, wag4(MANTLE, 14, 0), 'easeInOutSine'], [0.54, wag4(MANTLE, 18, 0)], [HIT, wag4(MANTLE, -52, 0), 'easeInQuad'], [0.8, wag4(MANTLE, -26, 0), 'easeOutQuad'], [1.02, wag4(MANTLE, -32, 0)], [L, MANTLE, 'easeInOutSine']),
            puff([0, 0], [0.44, 0.24, 'easeInOutSine'], [0.54, 0.3], [HIT, -0.16, 'easeInQuad'], [0.98, -0.12], [L, 0, 'easeInOutSine']),
            lids([0, 0.22], [0.36, 1, 'easeInOutSine'], [0.56, 1], [HIT, 0, 'easeOutQuad'], [1.02, 0.1], [L, 0.22, 'easeInOutSine']), beak([0, 0], [0.56, 0], [HIT, 26, 'easeOutQuad'], [1, 20], [L, 0]), fins(L, 12, 3)));
    }

    // ── La ráfaga: de pie delante de ti, con el pico al frente y los brazos abiertos en estrella. Da con uno cada 0,15 s y al final con los ocho ─
    // Aquí los rumbos van contados desde el cuerpo: hacia abajo (-90) es hacia el enemigo.
    const LEAN = 74, LAST = n => n.includes('hand') ? 1 : 0;
    const STAR = [[26, 0], [30, 4], [16, 12], [-8, 16], [-30, 10], [-50, 0]], LASH = [[-44, 0], [-84, 0], [-92, 0], [-88, 0], [-84, 0], [-80, 0]], CLOSE = [[-50, 0], [-92, 0], [-104, 0], [-112, 0], [-126, 0], [-150, 0]];
    const fit = (n, l) => LAST(n) ? [...l, l[5]] : l, sway = (l, e, a) => l.map(([x, y], i) => [x + e * i / 5, y + a * i / 5]);
    {
        const L = 0.5;
        add('rush_wind', L, 'hold', join({ root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: keys([0, 0, 8, 22], [0.3, 0, 13, 2, 'easeOutCubic'], [L, 0, 13, 5, 'easeInOutSine']) },
            body: { rotation: keys([0, 40, 0, -120], [0.34, LEAN, 0, 0, 'easeOutCubic'], [L, LEAN + 4, 0, 0]) } },
            every(ALL, (n, i) => arms[n].fixed([[0, fit(n, CLOSE)], [R(0.22 + i * 0.015), fit(n, sway(STAR, 20, 0)), 'easeOutBack'], [0.42, fit(n, STAR), 'easeInOutSine'], [L, fit(n, sway(STAR, 10, 8))]])),
            mant([0, MANTLE], [L, wag4(MANTLE, 10, 0), 'easeInOutSine']), puff([0, -0.1], [0.4, 0.12, 'easeOutQuad'], [L, 0.12]), lids([0, 1], [0.3, 0.05, 'easeOutQuad'], [L, 0.05]), beak([0, 0], [0.4, 26, 'easeOutQuad'], [L, 20]), fins(L, 10, 1)));
    }
    {
        const L = 1.5, BEAT = 0.15, ORDER = ['right_hand', 'left_arm_c', 'right_arm_a', 'left_arm_b', 'left_hand', 'right_arm_c', 'left_arm_a', 'right_arm_b'], twist = [[0, LEAN + 4, 0, 0]];
        ORDER.forEach((n, i) => { const k = n.includes('left') ? -1 : 1, t = i * BEAT; twist.push([R(t + 0.06), LEAN - 4, 0, 9 * k, 'easeInQuad'], [R(t + 0.14), LEAN + 3, 0, 2 * k, 'easeOutQuad']); });
        twist.push([1.32, LEAN + 12, 0, 0, 'easeInOutSine'], [1.42, LEAN - 10, 0, 0, 'easeInQuad'], [L, LEAN - 8, 0, 0]);
        add('rush', L, 'hold', join({ root: { position: keys([0, 0, 13, 5], [0.06, 0, 12.6, -1, 'easeInQuad'], [0.6, 0, 13.6, -1, 'easeInOutSine'], [1.2, 0, 13, -1, 'easeInOutSine'], [1.32, 0, 15, 6, 'easeInOutSine'], [1.42, 0, 12, -8, 'easeInCubic'], [L, 0, 12, -8.4]) }, body: { rotation: keys(...twist) } },
            every(ORDER, (n, i) => {
                const t = i * BEAT, k = [[0, fit(n, sway(STAR, 10, 8))]];
                if (t > 0.1) k.push([R(t - 0.09), fit(n, sway(STAR, 26, -14)), 'easeInOutSine'], [R(t), fit(n, sway(STAR, 40, 0))]);
                k.push([R(t + 0.06), fit(n, LASH), 'easeInQuad'], [R(t + 0.11), fit(n, sway(LASH, -8, 14))], [R(t + 0.26), fit(n, STAR), 'easeOutQuad']);
                const free = k.filter(v => v[0] < 1.2);
                return arms[n].fixed([...free, [1.32, fit(n, sway(STAR, 44, 0)), 'easeInOutSine'], [1.42, fit(n, CLOSE), 'easeInQuad'], [L, fit(n, sway(CLOSE, -10, 0))]]);
            }),
            s.flow(s.names('mantle', 4), 1, MANTLE, L, t => MANTLE.map(([e], i) => [e + 10 + 8 * sin(5 * t / L - i * 0.12), 8 * sin(5 * t / L - i * 0.12 + 0.25)]), { turns: 5, each: 8 }), puff([0, 0.12], [1.2, 0.1], [1.32, 0.26, 'easeInOutSine'], [1.42, -0.12, 'easeInQuad'], [L, -0.1]),
            lids([0, 0.05], [1.3, 0], [1.42, 0.5, 'easeInQuad'], [L, 0.5]), beak([0, 20], [1.32, 40, 'easeInOutSine'], [1.42, 0, 'easeInQuad'], [L, 0]), fins(L, 12, 5)));
    }

    // ── Fundirse: se aplasta contra el suelo con los brazos estirados, salta cerrándolos, y te cae encima abierto como un paraguas ─
    {
        const L = 2, IN = 1, body = { position: keys([0, 0, 0, 0], [0.26, 0, -6.4, 0, 'easeInOutSine'], [0.38, 0, -6.8, 0], [0.46, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]), rotation: keys([0, 0, 0, 0], [0.38, 0, 0, 0], [0.5, -20, 0, 0, 'easeOutQuad'], [0.72, -8, 0, 0, 'easeInOutSine'], [0.86, 0, 0, 0, 'easeInOutSine'], [IN, 0, 120, 0, 'easeInCubic'], [L, 0, 120, 0]) }, f = frame(body);
        const JET = [[-60, 0], [-84, 0], [-90, 0], [-90, 0], [-88, 0], [-80, 0]], BRELLA = [[8, 0], [0, 0], [-14, 0], [-26, 0], [-30, 0], [-10, 0]], BELL = [[-30, 0], [-70, 0], [-96, 0], [-110, 0], [-120, 0], [-130, 0]];
        add('fuse', L, 'hold', join({
            root: { position: keys([0, 0, 0, 0], [0.42, 0, 0, 0], [0.64, 0, 28, -18, 'easeOutQuad'], [0.8, 0, 31, -32, 'easeInOutSine'], [IN, 0, 12, -34, 'easeInQuad'], [L, 0, 12, -34]), scale: keys([0, 1, 1, 1], [0.88, 1, 1, 1], [IN, 0.12, 0.12, 0.12, 'easeInCubic'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) }, body },
            every(ALL, (n, i) => {
                const a = arms[n], flat = LAST(n) ? wag(REST, -6, 0) : null, list = [];
                for (let j = 0; j <= 6; j++) { const t = 0.38 * j / 6, k = sm(j / 6); list.push([R(t), flat ? mix(REST, flat, k) : a.planted(move(a.foot, a.foot[0] * 0.28 * k, 0, a.foot[2] * 0.28 * k), f(t), mix(CURL, [[0, -10], [10, -20]], k))]); }
                return a.poses([...list, [0.5, fit(n, JET), 'easeInQuad'], [0.62, fit(n, sway(JET, 6, 0))], [R(0.76 + i * 0.008), fit(n, BRELLA), 'easeOutBack'], [0.86, fit(n, sway(BRELLA, 8, 0))], [0.98, fit(n, BELL), 'easeInQuad'], [L, fit(n, BELL)]], f);
            }),
            mant([0, MANTLE], [0.36, wag4(MANTLE, -30, 0), 'easeInOutSine'], [0.5, wag4(MANTLE, 40, 0), 'easeOutQuad'], [0.8, wag4(MANTLE, 20, 0), 'easeInOutSine'], [IN, wag4(MANTLE, 44, 0), 'easeInQuad'], [L, wag4(MANTLE, 44, 0)]),
            puff([0, 0], [0.34, 0.26, 'easeInOutSine'], [0.48, -0.14, 'easeInQuad'], [0.8, 0.2, 'easeInOutSine'], [L, 0.1]), lids([0, 0.22], [0.3, 0.7], [0.5, 0, 'easeOutQuad'], [L, 0]), beak([0, 0], [0.7, 0], [0.84, 34, 'easeOutQuad'], [IN, 0, 'easeInQuad'], [L, 0]), fins(L, 12, 4)));
    }
};
