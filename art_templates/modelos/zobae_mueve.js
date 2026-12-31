// Cómo se mueve Zobae: sin levantarse nunca. En reposo se come el brazo, que le vuelve a crecer; lo que pide lo hace ella antes, y los mordiscos dicen lo mismo con la luz:
// en todos por igual (Ten), a borbotones (Ren), apagada (Zetsu), en los antebrazos (Ken) o de un brazo a otro (Ryu).
// Los tiempos son de BreathEncounter: 1,2 y 1,4 s lo que cae (24 y 28 tics), 1,5 s los anillos y los radios (30), y lo que pide lo aguanta hasta 2,4 s (48), que es cuando
// tienes que tenerlo puesto.
'use strict';
const { keys, wave } = { ...require('./gestos'), ...require('./taller') };
module.exports = (m, { right, left, HOLD, LOCKS, BITES, P }) => {
    const R3 = v => Math.round(v * 1000) / 1000, E = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad', TAU = Math.PI * 2;
    const add = (name, length, loop, ...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; m.animations[name] = { length, loop, bones: out }; };
    const flip = v => [-v[0], v[1], v[2]], turn = h => [h[0], -h[1], -(h[2] || 0)];
    // Momentos: { t, e, r del tronco, h de la cabeza, j la boca (+ abre), R y H (muñeca derecha, en pequeño, y hacia dónde va la mano), L y K (la izquierda), f (dedos: + cierra) }
    // stay: las manos van contadas desde el cuerpo y no desde el suelo. both: la izquierda hace lo mismo que la derecha, del revés
    const REST = { r: [0, 0, 0], h: [0, 0, 0], j: 6, R: HOLD.R, H: HOLD.H, L: HOLD.L, K: HOLD.K, f: 20 };
    const px = k => ({ ...k, ...(k.R ? { R: P(k.R) } : {}), ...(k.L ? { L: P(k.L) } : {}) }), same = k => k.both ? { ...k, L: flip(k.R), K: turn(k.H) } : k, HINT = [1, -0.7, -0.2];
    const at = (list, t, key) => { // lo que vale algo en un momento cualquiera
        let i = list.length - 1; while (i > 0 && list[i].t > t) i--;
        const a = list[i], b = list[i + 1] || a, k = a === b ? 0 : (t - a.t) / (b.t - a.t), q = b.e === IN ? k * k : b.e === OUT ? k * (2 - k) : (1 - Math.cos(Math.PI * k)) / 2;
        return a[key].map ? a[key].map((v, j) => v + (b[key][j] - v) * q) : a[key] + (b[key] - a[key]) * q;
    };
    const act = (L, list, { stay = false, stir = 1, turns = 1 } = {}) => {
        const full = []; let was = REST;
        for (const k of list) { was = { ...was, e: undefined, hint: HINT, ...same(px(k)) }; if (k.rest) was = { ...REST, hint: HINT, t: k.t, e: k.e }; full.push(was); }
        const body = (k, s) => ({ r: stay ? [0, 0, 0] : k.r, p: [0, 0, 0], hint: [k.hint[0] * s, k.hint[1], k.hint[2]] }), out = {
            torso: { rotation: full.map(k => [k.t, k.r, k.e]) }, head: { rotation: full.map(k => [k.t, k.h, k.e]) }, jaw: { rotation: full.map(k => [k.t, [-k.j, 0, 0], k.e]) },
            ...right.poses(right.aim(HOLD.R, HOLD.H), full.map(k => [k.t, k.R, k.H, k.e, body(k, 1)])), ...left.poses(left.aim(HOLD.L, HOLD.K), full.map(k => [k.t, k.L, k.K, k.e, body(k, -1)])),
        };
        for (const n of ['right', 'left']) {
            const s = n === 'right' ? 1 : -1;
            for (let j = 0; j < 4; j++) {
                const of = k => k.f + 3 * Math.sin(j * 1.9 + TAU * 2 * k.t / L);
                out[`${n}_finger_${j + 1}`] = { rotation: full.map(k => [k.t, [R3(-of(k)), k.f < 0 ? R3((j - 1.5) * k.f * 0.45 * s) : 0, 0], k.e]) };
                out[`${n}_finger_${j + 1}_tip`] = { rotation: full.map(k => [k.t, [R3(-of(k) * 1.1), 0, 0], k.e]) };
            }
            out[n + '_thumb'] = { rotation: full.map(k => [k.t, [R3(-k.f * 0.4), R3(k.f * 0.5 * s), 0], k.e]) };
        }
        // El pelo cuelga siempre hacia el suelo, llega tarde a todo y nunca está quieto. Lo de detrás no se mete en la espalda ni lo de delante en la cara.
        const N = Math.round(L * 7), LAG = 0.09, late = t => Math.max(0, Math.min(L, t));
        for (const [name, count] of Object.entries(LOCKS)) {
            const back = /back|mane/.test(name), phase = name.length * 0.37 + (name.startsWith('left') ? 0.5 : 0);
            for (let i = 0; i < count; i++) out[`${name}_${i + 1}`] = { rotation: Array.from({ length: N + 1 }, (_, q) => {
                const t = R3(L * q / N), w = late(t - LAG * (i + 1)), lean = k => at(full, k, 'r')[0] + at(full, k, 'h')[0], side = k => at(full, k, 'h')[1] + at(full, k, 'r')[1];
                const end = Math.min(1, t / 0.25, (L - t) / 0.25), whip = (lean(w) - lean(t)) * 0.5 * end, hang = -lean(t) * (i === 0 ? 0.62 : 0.16), a = TAU * (turns * t / L - i * 0.13 - phase);
                const x = hang + whip, room = back ? [-70, i ? 4 : 2] : [-9, 80];
                return [t, [R3(Math.max(room[0], Math.min(room[1], x)) + stir * (1 + i * 0.7) * Math.sin(a)), 0, R3((side(w) - side(t)) * 0.3 * end + stir * (1.2 + i * 0.9) * Math.sin(a + 1.3))]];
            }) };
        }
        return out;
    };
    // La luz de los mordiscos: 0, apagados; 1, como siempre; más, se les sale. Uno a uno o por grupos
    const LEGS = [1, 2, 3], CHEST = [4], RIGHT = [5, 6, 7], LEFT = [8, 9, 10], ALL = [...LEGS, ...CHEST, ...RIGHT, ...LEFT];
    const lit = (...sets) => {
        const out = {}, flat = v => v < 0.4 ? 0.001 : R3(0.55 + 0.2 * Math.max(0, v - 1)), far = v => v < 0.4 ? 0.001 : R3(0.4 + 5.5 * Math.max(0, v - 1));
        for (const [who, l] of sets) for (const i of who) {
            out['bite_' + i] = { scale: l.map(([t, v, e]) => [t, Array(3).fill(R3(Math.max(0.001, v <= 1 ? v : 1 + (v - 1) * 0.12))), e]) };
            out['flare_' + i] = { scale: l.map(([t, v, e]) => [t, BITES[i - 1] === 2 ? [flat(v), flat(v), far(v)] : [flat(v), far(v), flat(v)], e]) };
        }
        return out;
    };
    const eyes = l => { const s = { scale: l.map(([t, v, e]) => [t, [1 + Math.max(0, v - 1) * 0.12, v, 1 + Math.max(0, v - 1) * 0.3].map(x => R3(Math.max(0.001, Math.min(2, x)))), e]) }; return { right_eye: s, left_eye: s }; };
    const legs = (L, l, toes) => ({ // + abre las rodillas; los dedos del pie se levantan
        right_leg: { rotation: l.map(([t, v, e]) => [t, [0, 0, -v], e]) }, left_leg: { rotation: l.map(([t, v, e]) => [t, [0, 0, v], e]) },
        right_toes: { rotation: toes.map(([t, v, e]) => [t, [Math.abs(v), 0, 0], e]) }, left_toes: { rotation: toes.map(([t, v, e], i) => [t, [Math.abs(v) * (i % 2 ? 0.6 : 1), 0, 0], e]) },
    });
    const breath = (L, turns, a = 1) => { const n = 8 * turns; return { ribs: { scale: Array.from({ length: n + 1 }, (_, i) => { const w = Math.sin(TAU * (i % 8) / 8); return [R3(L * i / n), [R3(1 + 0.02 * a * w), R3(1 + 0.008 * a * w), R3(1 + 0.035 * a * w)]]; }) } }; };

    { // En reposo: muerde, tira, mastica y vuelve. Donde ha mordido se cierra solo, y otro se abre
        const L = 6.4, tug = (t, y) => [{ t: t + 0.35, e: E, r: [-2, 0, 0], h: [-5, y * 0.3, 0], j: 26 }, { t: t + 0.55, e: IN, r: [-3, 0, 0], h: [-8, y * 0.3, 0], j: 2 }, { t: t + 1.05, e: E, r: [3, y * 0.4, 0], h: [6, y, y * 0.5], j: 2, R: [-9, 43.6, -14.6] }, { t: t + 1.2, e: E, h: [7, -y * 0.6, 0] }, { t: t + 1.38, e: E, h: [8, y * 1.2, y * 0.6], R: [-9, 44.4, -15] }, { t: t + 1.55, e: OUT, r: [4, 0, 0], h: [16, y * 0.4, 0], j: 8, R: HOLD.R.map(v => v / 1.25) }];
        const chew = t => [[0.3, 16], [0.5, 4], [0.7, 14], [0.9, 4], [1.1, 12]].map(([d, j]) => ({ t: R3(t + d), e: E, r: [2 - d, 0, 0], h: [12 - d * 8, 0, 0], j }));
        const list = [{ t: 0 }, ...tug(0, 9), ...chew(1.55), { t: 3.2, e: E, rest: true }, ...tug(3.2, -9), ...chew(4.75), { t: L, e: E, rest: true }].map(k => ({ ...k, t: R3(k.t) }));
        const heal = (t0, k) => [[0, k ? 0.9 : 0.55], [R3(t0 + 0.5), k ? 0.9 : 0.35, E], [R3(t0 + 0.62), 1.5, OUT], [R3(t0 + 1.2), 1.25, E], [R3(t0 + 2.4), 0.6, E], [L, k ? 0.9 : 0.55, E]];
        add('idle', L, true, act(L, list, { stay: true, turns: 2 }), breath(L, 3), lit([[5, 8], heal(0, 1)], [[6, 10], heal(3.2, 0)], [[1, 9], [[0, 0.9], [2.1, 0.5, E], [4.3, 1.1, E], [L, 0.9, E]]], [[2, 4], [[0, 0.6], [1.6, 1.1, E], [4.8, 0.5, E], [L, 0.6, E]]], [[3, 7], [[0, 1], [3, 0.55, E], [5.2, 1.1, E], [L, 1, E]]]),
            eyes([[0, 1], [1.7, 1], [1.8, 0], [1.9, 1], [4.4, 1], [4.5, 0], [4.6, 1], [L, 1]]), legs(L, [[0, 0], [1.6, 1.6, E], [3.2, 0, E], [4.8, 1.2, E], [L, 0, E]], [[0, 0], [0.55, -7, E], [1.4, -9, E], [2, 0, E], [3.75, -6, E], [4.6, -8, E], [5.2, 0, E], [L, 0, E]]));
    }
    { // Lo que cae (24 y 28 tics): suelta el brazo, los sube los dos y los deja caer entre los pies
        const L = 2.3, H = 1.2, up = { R: [19, 76, 0], H: [66, -8], both: true }, hit = { R: [8.4, 5.6, -21], H: [-14, -4], both: true };
        add('attack', L, false, act(L, [{ t: 0 }, { t: 0.25, e: E, r: [-6, 0, 0], h: [-6, 0, 0], j: 24, R: [14, 40, -14], H: [10, -20], both: true, f: 10 }, { t: 0.75, e: E, r: [12, 0, 0], h: [14, 0, 0], j: 30, ...up, f: -14 }, { t: 0.98, e: E, r: [15, 0, 0], h: [18, 0, 0], ...up, R: [19, 78, 3], both: true }, { t: H, e: IN, r: [-27, 0, 0], h: [16, 0, 0], j: 44, ...hit, f: 4 }, { t: 1.36, e: OUT, r: [-25, 0, 0], h: [20, 0, 0], ...hit }, { t: 1.6, e: E, r: [-24, 0, 0], h: [12, 0, 0], j: 20, ...hit }, { t: L, e: E, rest: true }], { stir: 1.2 }), breath(L, 1),
            lit([ALL, [[0, 1], [0.95, 1.5, E], [H, 2, IN], [1.6, 1.1, E], [L, 1, E]]]), eyes([[0, 1], [0.9, 1.6, E], [H, 2.4, IN], [1.7, 1.2], [L, 1]]), legs(L, [[0, 0], [0.9, -3, E], [H, 6, IN], [1.6, 4, E], [L, 0, E]], [[0, 0], [0.9, -12, E], [H, 14, IN], [1.5, 0, E], [L, 0]]));
    }
    { // Anillos y radios (30 tics): se hace un ovillo y se abre de golpe, con un grito
        const L = 2.6, H = 1.5, ball = { R: [-8, 40, -10], H: [14, -84], L: [8, 30, -12], K: [8, 84] }, wide = { R: [45, 52, -2], H: [16, 66], both: true };
        add('cast', L, false, act(L, [{ t: 0 }, { t: 0.7, e: E, r: [-13, 0, 0], h: [-24, 0, 0], j: 0, ...ball, f: 46 }, { t: 1.12, e: E, r: [-16, 0, 0], h: [-28, 0, 0], ...ball, f: 54 }, { t: 1.2, e: E, r: [-15, 3, 0], h: [-27, -4, 0] }, { t: H, e: IN, r: [15, 0, 0], h: [30, 0, 0], j: 52, ...wide, f: -20 }, { t: 1.66, e: E, r: [17, 0, 0], h: [33, 5, 0], j: 54, R: [45, 55, 2], H: [20, 72], both: true }, { t: 1.82, e: E, r: [16, 0, 0], h: [32, -5, 0], j: 50 }, { t: 2, e: E, r: [13, 0, 0], h: [26, 0, 0], j: 40 }, { t: L, e: E, rest: true }], { stir: 1.3 }), breath(L, 1),
            lit([ALL, [[0, 1], [0.7, 0.4, E], [1.15, 0.15], [H, 2.3, IN], [1.9, 1.9], [L, 1, E]]]), eyes([[0, 1], [1.1, 0.2, E], [H, 2.6, IN], [1.9, 2.2], [L, 1]]), legs(L, [[0, 0], [1.1, -7, E], [H, 7, IN], [1.9, 6], [L, 0, E]], [[0, 0], [1.1, 10, E], [H, -16, IN], [1.9, -12], [L, 0, E]]));
    }

    // ── Lo que pide: hace la postura, la aguanta hasta 2,4 s y la suelta ──────
    const ASK = 2.4, END = 3.1;
    const ask = (name, pose, light, look, { wind, hold = [], knees = 0, toes = 0, stir = 0.6, turns = 1, chest = 1 } = {}) => add(name, END, false,
        act(END, [{ t: 0 }, ...(wind ? [{ t: 0.3, e: E, ...wind }] : [{ t: 0.22, e: E, h: [6, 0, 0], j: 14 }]), { t: 0.62, e: wind ? OUT : E, ...pose }, ...hold, { t: ASK, e: hold.length ? E : undefined, ...pose }, { t: END, e: E, rest: true }], { stir, turns }),
        breath(END, turns, chest), lit(...light), eyes(look), legs(END, [[0, 0], [0.62, knees, E], [ASK, knees], [END, 0, E]], [[0, 0], [0.62, toes, E], [ASK, toes], [END, 0, E]]));
    const beat = (a, b) => [[0, 1], [0.62, a, E], [1.2, b, E], [1.8, a, E], [ASK, b, E], [END, 1, E]], flat = v => [[0, 1], [0.62, v, E], [ASK, v], [END, 1, E]];
    // Ten: derecha y en calma, los brazos apoyados en las rodillas y las palmas hacia arriba. Todos los mordiscos brillan igual
    ask('ask_ten', { r: [7, 0, 0], h: [6, 0, 0], j: 0, R: [24, 34.5, -21.5], H: [-10, 4, 180], hint: [1, 0.2, 0.2], both: true, f: 12 }, [[ALL, beat(1.35, 1.45)]], flat(1.3), { stir: 0.4 });
    // Ren: se encoge y revienta hacia arriba, con la luz a borbotones
    ask('ask_ren', { r: [14, 0, 0], h: [26, 0, 0], j: 46, R: [33, 74, -4], H: [54, 34], both: true, f: -18 }, [[ALL, [[0, 1], [0.3, 0.3, E], [0.62, 2.5, OUT], [0.9, 1.8, E], [1.15, 2.4, E], [1.4, 1.8, E], [1.7, 2.5, E], [2, 1.9, E], [ASK, 2.5, E], [END, 1, E]]]], [[0, 1], [0.3, 0.4], [0.62, 2.4, OUT], [ASK, 2.4], [END, 1]],
        { wind: { r: [-14, 0, 0], h: [-18, 0, 0], j: 0, R: [13, 40, -16], H: [0, -20], both: true, f: 60 }, hold: [0.9, 1.2, 1.5, 1.8, 2.1].map((t, i) => ({ t, e: E, r: [i % 2 ? 14 : 11, 0, 0], h: [i % 2 ? 27 : 23, i % 2 ? 3 : -3, 0], R: i % 2 ? [33, 74, -4] : [32, 71, -4], H: [54, 34], both: true })), knees: 6, toes: -14, stir: 2, turns: 3, chest: 2 });
    // Zetsu: se abraza, junta las rodillas, esconde la cabeza y se apaga entera. No se le mueve ni el pelo
    ask('ask_zetsu', { r: [-15, 0, 0], h: [-30, 0, 0], j: 0, R: [-9, 38, -8], H: [18, -82], L: [9, 29, -10], K: [12, 82], f: 34 }, [[ALL, [[0, 1], [0.35, 1.1, E], [0.8, 0, E], [ASK, 0], [END, 1, E]]]], [[0, 1], [0.5, 1], [0.7, 0], [ASK, 0], [END, 1]], { knees: -8, toes: 8, stir: 0.1, chest: 0.2 });
    // Ken: los antebrazos cruzados delante de la cara. Solo brillan los de los brazos
    ask('ask_ken', { r: [3, 0, 0], h: [-10, 0, 0], j: 0, R: [-4, 58, -13.5], H: [66, -34], L: [4, 58, -17.5], K: [66, 34], hint: [0.5, -1, -0.5], f: 58 }, [[[...LEGS, ...CHEST], flat(0.25)], [[...RIGHT, ...LEFT], beat(1.9, 2.1)]], flat(1.2), { knees: -3, toes: 10, stir: 0.4, chest: 0.6 });
    // Ryu: una mano delante y otra detrás, y la luz pasa de un brazo a otro
    const go = (a, b) => [[0, 1], [0.62, a, E], [1.05, a], [1.35, b, E], [1.75, b], [2.05, a, E], [ASK, a], [END, 1, E]], fore = { r: [0, 20, 0], h: [0, -18, 0], R: [15, 52, -26], H: [44, 2], L: [-34, 36, 14], K: [-16, -110] }, aft = { r: [0, -20, 0], h: [0, 18, 0], R: [34, 36, 14], H: [-16, 110], L: [-15, 52, -26], K: [44, -2] };
    ask('ask_ryu', { ...fore, j: 0, f: -8 }, [[LEGS, flat(0.4)], [CHEST, flat(0.6)], [RIGHT, go(2.2, 0.2)], [LEFT, go(0.2, 2.2)]], flat(1.3), { hold: [{ t: 1.05 }, { t: 1.35, e: E, ...aft }, { t: 1.75 }, { t: 2.05, e: E, ...fore }], toes: -5 });

    { // Segunda fase (30 tics): se muerde de verdad, tira de lado a lado y lo que arranca es luz: se le encienden todos a la vez
        const L = 2.6, H = 1.5, shake = [0.78, 0.92, 1.06, 1.2].map((t, i) => ({ t, e: E, r: [4 + i * 3, i % 2 ? -5 : 5, 0], h: [6 + i * 2, i % 2 ? -13 : 13, i % 2 ? -6 : 6], j: 2, R: [-9 + (i % 2 ? -2 : 2), 45 + i, -15 - i] }));
        add('phase2', L, false, act(L, [{ t: 0 }, { t: 0.3, e: E, r: [5, 0, 0], h: [14, 0, 0], j: 50 }, { t: 0.5, e: IN, r: [-7, 0, 0], h: [-11, 0, 0], j: 0 }, ...shake, { t: H, e: IN, r: [18, 0, 0], h: [34, 0, 0], j: 56, R: [44, 58, -4], H: [28, 60], both: true, f: -20 }, { t: 1.72, e: E, r: [16, 0, 0], h: [31, 5, 0], R: [44, 60, -2], H: [32, 62], both: true }, { t: 1.95, e: E, r: [15, 0, 0], h: [29, -4, 0], j: 46, R: [42, 58, -4], H: [28, 60], both: true }, { t: L, e: E, rest: true }], { stir: 1.6, turns: 2 }), breath(L, 2, 1.6),
            lit([[5], [[0, 1], [0.5, 1.6, IN], [1.2, 2.2, E], [H, 3, IN], [2, 2.2], [L, 1, E]]], [ALL.filter(i => i !== 5), [[0, 1], [1.2, 0.6, E], [H, 2.6, IN], [2, 2], [L, 1, E]]]), eyes([[0, 1], [0.5, 1.8, IN], [H, 3, IN], [2, 2.4], [L, 1]]), legs(L, [[0, 0], [0.5, -4, IN], [1.2, -5, E], [H, 9, IN], [2, 7], [L, 0, E]], [[0, 0], [0.5, 12, IN], [1.2, 14], [H, -18, IN], [2, -10], [L, 0, E]]));
    }
    { // Se duerme, que es lo único que quería: suelta el brazo, los mordiscos se cierran uno a uno y la cabeza se le va
        const L = 3.2, out = (t, a = 1) => [[0, a], [t, a * 1.25, E], [R3(t + 0.45), 0, IN], [L, 0]], lap = { R: [7, 7, -7], H: [-8, -14], L: [-7.6, 7, -5], K: [-8, 14] };
        add('death', L, 'hold', act(L, [{ t: 0 }, { t: 0.4, e: E, r: [5, 0, 0], h: [12, 0, 0], j: 22, R: [6, 44, -20], H: [-10, -30], f: 6 }, { t: 0.8, e: E, r: [6, 0, 0], h: [16, 4, 3], j: 10, R: [12, 36, -20], H: [-26, -10], L: [-11, 28, -18], K: [-26, 10] }, { t: 1.5, e: E, r: [-4, 0, 0], h: [4, 2, 4], j: 14, R: [9, 18, -14], H: [-40, -8], L: [-9, 16, -12], K: [-40, 8], f: 14 }, { t: 2.05, e: IN, r: [-19, 0, 0], h: [-22, 0, 3], j: 6, ...lap, f: 26 }, { t: 2.25, e: OUT, r: [-17, 0, 0], h: [-18, 0, 4], ...lap }, { t: 2.6, e: E, r: [-20, 0, 0], h: [-26, 0, 5], j: 10, ...lap }, { t: L, e: E, r: [-20.5, 0, 0], h: [-27, 0, 5], j: 10, ...lap }], { stir: 0.5 }), breath(L, 1, 1.4),
            lit(...ALL.map((i, n) => [[i], out(R3(0.35 + n * 0.17))])), eyes([[0, 1], [0.5, 1.3, E], [1.2, 1], [1.7, 0.4, E], [2, 0], [L, 0]]), legs(L, [[0, 0], [0.8, 0], [2.05, 7, IN], [L, 8, E]], [[0, 0], [0.6, -8, E], [1.6, 0, E], [L, 0]]));
    }
};
