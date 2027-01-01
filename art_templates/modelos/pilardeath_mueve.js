// Cómo se mueve PilarDeath: despacio y muy derecho, como lo que es. Los brazos cortos cosen siempre; los largos cuelgan hasta que hacen falta. El pilar no se mueve nunca:
// de él solo se abren y se cierran las dos hojas.
// Lo que pide lo hace él antes: cinco posturas, una por técnica. En todas duran lo mismo (3,1 s) y acaban como empiezan, así que se pueden encadenar. La postura está puesta a los 0,65 s y
// la aguanta hasta los 2,4 s (48 tics), que es cuando tienes que tenerla tú. Se distinguen de tres maneras: por la silueta, por dónde brilla y por cómo se mueve.
// Los golpes: a los 1,2 s lo que cae (24 tics, y hasta el 28 con las manos en el suelo) y a los 1,5 s los anillos y los radios (30; se ven del 26 al 34).
'use strict';
const s = require('./serpiente');
const { keys } = require('./gestos'), { slim } = require('./curvas');
module.exports = (m, { right, left, HOLD, sewR, sewL, SEW, STITCH, LOOSE, HANG, hang, OPEN }) => {
    const R3 = v => Math.round(v * 1000) / 1000, E = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad', TAU = Math.PI * 2;
    const add = (name, length, loop, ...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; m.animations[name] = { length, loop, bones: slim(out) }; };
    // Lo que aparece o desaparece lo hace de golpe: la medida de antes se queda hasta el momento justo.
    const snap = list => list.flatMap(([t, v, e], i) => i && (v[0] < 0.01) !== (list[i - 1][1][0] < 0.01) ? [[R3(t - 0.02), v[0] < 0.01 ? [1, 1, v[3] || 1] : list[i - 1][1].slice(0, 3)], [t, v.slice(0, 3)]] : [[t, v.slice(0, 3), e]]);
    const fill = (list, first) => { const full = []; let was = first; for (const k of list) { was = { ...was, e: undefined, hint: undefined, ...k }; full.push(was); } return full; };
    // De una lista de momentos con números, cuánto vale cada uno en cualquier instante.
    const between = (list, first) => t => {
        let i = list.length - 1; while (i > 0 && list[i].t > t) i--;
        const a = { ...first, ...list[i] }, b = list[i + 1] ? { ...first, ...list[i + 1] } : a, q = a === b ? 0 : (t - a.t) / (b.t - a.t), k = b.e === IN ? q * q : b.e === OUT ? q * (2 - q) : (1 - Math.cos(Math.PI * q)) / 2;
        return Object.fromEntries(Object.keys(first).map(n => [n, a[n] + (b[n] - a[n]) * k]));
    };
    const REST = { r: [0, 0, 0], p: [0, 0, 0], g: 0, d: 0, hint: undefined, ...HOLD };
    // Dentro del pilar: los hombros recogidos, los codos abajo, las manos detrás de la cabeza y las hojas cerradas
    const TUCK = [0, -1, -0.05], SHUT = { r: [0, 0, 0], p: [0, -1, 8], g: 1, d: 1, hint: TUCK, R: [12, 90, 12], H: [88, 0], L: [-12, 90, 12], K: [88, 0] };
    // Momentos: { t, e, r y p del cuerpo, R y H (muñeca derecha y hacia dónde va la mano), L y K (la izquierda), g (hombros recogidos, de 0 a 1), d (hojas cerradas, de 0 a 1) }
    const act = list => {
        const full = fill(list, REST), out = {
            body: { rotation: full.map(k => [k.t, k.r, k.e]), position: full.map(k => [k.t, k.p, k.e]) },
            ...right.poses(right.aim(HOLD.R, HOLD.H), full.map(k => [k.t, k.R, k.H, k.e, k])), ...left.poses(left.aim(HOLD.L, HOLD.K), full.map(k => [k.t, k.L, k.K, k.e, k.hint ? { ...k, hint: [-k.hint[0], k.hint[1], k.hint[2]] } : k])),
        };
        for (const [k, n] of [[1, 'right'], [-1, 'left']]) {
            out[`${n}_girdle`] = { position: full.map(q => [q.t, [-9.5 * k * q.g, 0, 0], q.e]) };
            out[`${n}_door`] = { rotation: full.map(q => [q.t, [0, R3(-OPEN * k * q.d), 0], q.de || q.e]) };
        }
        // Las vendas que lo atan siguen a la cintura, y con el pilar cerrado se quedan planas contra la piedra
        [-0.6, -0.8, -0.8, -0.6].forEach((q, i) => { out[`tie_${i + 1}`] = { rotation: full.map(k => [k.t, [R3(k.r[0] * -q - k.p[2] * 14 / 8), 0, R3(k.r[2] * 0.6)], k.e]) }; });
        return out;
    };
    // Los brazos cortos van contados desde el cuerpo, no desde el suelo: cosen igual esté como esté. n: hasta dónde llega el hilo (0, cortado). a: la aguja, de cruzada (0) a de pie (1)
    const IDLE_HANDS = { R: [5, 52, -5.4], H: [-84, 0], L: [-5, 52, -5.4], K: [-84, 0], n: 0, a: 1 };
    const sew = list => {
        const full = fill(list, { ...SEW, n: 1, a: 0 }), way = k => { const v = [k.R[0] - STITCH[0], k.R[1] - STITCH[1], k.R[2] - STITCH[2]], far = Math.hypot(...v); return { far, at: [[Math.asin(v[1] / far) * 180 / Math.PI, Math.atan2(v[0], -v[2]) * 180 / Math.PI]] }; };
        return {
            ...sewR.poses(sewR.aim(SEW.R, SEW.H), full.map(k => [k.t, k.R, k.H, k.e])), ...sewL.poses(sewL.aim(SEW.L, SEW.K), full.map(k => [k.t, k.L, k.K, k.e])),
            needle: { rotation: full.map(k => [k.t, [0, 78 * k.a, 0], k.e]) },
            thread_1: { ...s.poses(['thread_1'], -1, [[0, 0]], full.map(k => [k.t, way(k).at, k.e])).thread_1, scale: snap(full.map(k => [k.t, [k.n ? 1 : 0.001, k.n ? 1 : 0.001, k.n ? R3(way(k).far / 10) : 0.001, R3(way(k).far / 10)], k.e])) },
        };
    };
    // La luz: 0, apagada (metida en lo oscuro); 1, por las rendijas; más de 1, le asoma por encima de las vendas. Cada sitio por su cuenta: body, head, slab (el hueco del pilar), sew (los
    // brazos cortos), right y left, right_hand y left_hand. all vale para lo que no se diga. flare: las lenguas que se le salen, de 0 a 1. core: lo que guarda en el pecho
    const NONE = [[0, 0]];
    const lit = o => {
        const out = {}, cross = (v, a, b) => R3(v <= 0 ? a : v <= 1 ? a + (1 - a) * v : 1 + (v - 1) * b), of = o.all || NONE, put = (bone, l, f) => { out[bone] = { scale: (l || of).map(([t, v, e]) => [t, f(v), e]) }; };
        put('seam_body', o.body, v => [cross(v, 0.88, 0.035), 1, cross(v, 0.86, 0.05)]);
        put('seam_head', o.head, v => [cross(v, 0.88, 0.05), 1, cross(v, 0.88, 0.05)]);
        put('seam_slab', o.slab, v => [cross(v, 0.001, 0.02), cross(v, 0.001, 0.01), v > 0.01 ? 1 : 0.001]);
        for (const n of ['right', 'left']) {
            for (const i of [1, 2]) {
                put(`${n}_seam_${i}`, (i === 2 && o[`${n}_fore`]) || o[n], v => [cross(v, 0.8, 0.28), cross(v, 0.8, 0.28), 1]);
                put(`${n}_seam_sew_${i}`, o.sew, v => [cross(v, 0.75, 0.1), cross(v, 0.75, 0.1), 1]);
            }
            const palm = o[`${n}_hand`] || o[`${n}_fore`] || o[n];
            put(`${n}_seam_3`, palm, v => [cross(v, 0.75, 0.2), cross(v, 0.6, 0.4), cross(v, 0.75, 0.15)]);
            for (let j = 1; j <= 4; j++) put(`${n}_nail_${j}`, palm, v => [cross(v, 0.6, 0.35), cross(v, 0.6, 0.35), cross(v, 0.6, 0.1)]);
        }
        put('core', o.core || NONE, v => [R3(Math.max(v, 0.001)), R3(Math.max(v, 0.001)), R3(Math.max(v, 0.001))]);
        for (let i = 1; i <= 11; i++) put(`flare_${i}`, o.flare || NONE, v => { const q = R3(Math.max(0.001, v * (1 + 0.16 * Math.sin(i * 2.4 + v * 9)))); return [R3(Math.max(0.001, Math.min(1, v * 1.3))), q, v > 0.01 ? 1 : 0.001]; });
        return out;
    };
    // El pecho: 0, cosido; 1, abierto del todo. Las puntadas saltan en cuanto se abre
    const chest = l => ({ right_flap: { rotation: l.map(([t, k, e]) => [t, [0, -118 * k, 0], e]) }, left_flap: { rotation: l.map(([t, k, e]) => [t, [0, 118 * k, 0], e]) }, stitches: { scale: snap(l.flatMap(([t, k], i) => [...(i && k > 0.02 && l[i - 1][1] <= 0.02 ? [[R3(l[i - 1][0] + 0.03), [0.001, 0.001, 0.001]]] : []), [t, k > 0.02 ? [0.001, 0.001, 0.001] : [1, 1, 1]]])) } });
    const SEWN = chest([[0, 0]]);
    const LOOK = [-10, -6, 4], head = l => ({ head: { rotation: keys(...l) } });
    const curl = (j, turn) => R3(9 + 9 * Math.sin(TAU * (turn * 2 - j * 0.14))), RELAX = { right: 0, left: 0.2 }; // en reposo se le mueven solos, uno detrás de otro
    const fingers = (side, l) => { // un número para los cuatro, o uno por dedo: + cierra. 9: como los tiene al empezar el reposo
        const out = {}, k = side === 'right' ? 1 : -1, of = (v, j) => Array.isArray(v) ? v[j] : v === 9 ? curl(j, RELAX[side]) : v;
        for (let j = 0; j < 4; j++) {
            out[`${side}_finger_${j + 1}`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, j), of(v, j) < 0 ? (1.5 - j) * -of(v, j) * 0.4 : 0, 0, e])) };
            out[`${side}_finger_${j + 1}_tip`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, j) * 1.1, 0, 0, e])) };
        }
        out[`${side}_thumb`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, 0) * 0.4, of(v, 0) * 0.5 * k, 0, e])) };
        return out;
    };
    const both = l => ({ ...fingers('right', l), ...fingers('left', l) });
    // Los cabos sueltos del pilar. open: 0, colgando; 1, volando en redondo. turn: hacia dónde se los lleva. stir: lo que ondean
    const FLY = [-10, 6, -2, -26], times = (L, turns, list) => [...new Set([...Array.from({ length: 8 * turns + 1 }, (_, i) => R3(L * i / (8 * turns))), ...list.map(k => k.t)])].sort((a, b) => a - b);
    const trails = (L, turns, list = [{ t: 0 }]) => {
        const at = between(list, { open: 0, turn: 0, stir: 1 }), out = {};
        LOOSE.forEach(([a], k) => Object.assign(out, s.poses(s.names(`trail_${k + 1}`, 4), -1, hang(a), times(L, turns, list).map(t => {
            const { open, turn, stir } = at(t), phase = turns * (t >= L ? 0 : t) / L;
            return [t, HANG.map(([rise, side], i) => [rise + (FLY[i] - rise) * open + stir * Math.max(0, 1 + Math.sin(TAU * (phase - i * 0.17 - k * 0.21))) * [1, 2, 4, 6][i], a + side + turn * (i + 1) * 14 + stir * Math.sin(TAU * (phase - i * 0.13 - k * 0.29)) * [3, 6, 10, 14][i]])];
        }))));
        return out;
    };
    // Los dos cabos de la cabeza. fold: 1, recogidos hacia abajo, para que no asomen del pilar
    const tails = (L, turns, a = 1, list = [{ t: 0 }]) => {
        const at = between(list, { fold: 0 }), out = {};
        for (const [k, n] of [[1, 'right'], [-1, 'left']]) {
            const rest = [[10, 50 * k], [-52, 72 * k], [-74, 60 * k]], down = [[-84, 20 * k], [-88, 20 * k], [-88, 20 * k]];
            Object.assign(out, s.poses(s.names(`${n}_tail`, 3), 1, rest, times(L, turns, list).map(t => {
                const f = at(t).fold, phase = turns * (t >= L ? 0 : t) / L, w = 1 + (a - 1) * Math.min(1, t / 0.4, (L - t) / 0.4); // empieza y acaba como en reposo
                return [t, s.mix(rest.map(([u, v], i) => [u + w * (4 + i * 3) * Math.sin(TAU * (phase - i * 0.16 - k * 0.15)), v + w * (5 + i * 4) * Math.sin(TAU * (phase - i * 0.16 - k * 0.3))]), down, f)];
            })));
        }
        return out;
    };
    // Lo que brilla en reposo: la cara y el pecho, nada más
    const CALM = { body: 0.8, head: 1, slab: 0, sew: 0, right: 0, left: 0, right_hand: 0, left_hand: 0 };
    const calm = (o = {}) => Object.fromEntries(Object.entries(CALM).map(([n, v]) => [n, o[n] || (o.all ? [[0, v], ...o.all, [o.end, v, E]] : [[0, v]])]));

    { // En reposo: cose. Mete la aguja, tira hasta que el hilo se tensa y vuelve. Los brazos largos cuelgan y los dedos se le mueven solos
        const L = 5.6, one = (t, k) => [{ t: t + 0.55, e: IN, R: [2.4 + k, 73, -12], H: [-4, -74] }, { t: t + 0.8, R: [2 + k, 73, -11.6], H: [2, -82] }, { t: t + 1.45, e: E, R: [14, 80 + k, -18.6], H: [24, -30] }, { t: t + 1.65, e: OUT, R: [16, 82 + k, -19.4], H: [30, -24], L: [-6.6, 64.4, -13.4] }, { t: t + 1.85, e: E, R: [14.6, 80 + k, -18.6], L: SEW.L }].map(q => ({ ...q, t: R3(q.t) }));
        const sway = [], n = 16;
        for (let i = 0; i <= n; i++) {
            const t = R3(L * i / n), a = TAU * (i % n) / n, z = Math.sin(a), w = Math.sin(2 * a);
            sway.push({ t, r: [R3(1.2 * w), R3(2.5 * z), R3(1.6 * z)], p: [0, R3(0.8 * w), 0], R: [20 + 1.5 * z, 48 + 1.4 * w, -9 - 2 * z], H: [-72 + 5 * w, -8], L: [-20 + 1.2 * z, 50 - 1.4 * w, -11 + 2 * z], K: [-66 - 5 * w, 10] });
        }
        const crawl = p => Array.from({ length: 9 }, (_, i) => [R3(L * i / 8), [0, 1, 2, 3].map(j => curl(j, (i % 8) / 8 + p)), i ? E : undefined]);
        add('idle', L, true, act(sway), SEWN, sew([{ t: 0 }, ...one(0, 0), { t: 2.8, e: E, ...SEW }, ...one(2.8, 1), { t: L, e: E, ...SEW }]), lit({ ...calm(), body: [[0, 0.8], [1.4, 1, E], [2.8, 0.8, E], [4.2, 1, E], [L, 0.8, E]] }),
            head([[0, ...LOOK], [0.7, -14, -4, 5, E], [1.6, -4, -14, 2, E], [2.8, -12, -5, 5, E], [3.5, -15, -4, 6, E], [4.4, 2, 8, -3, E], [L, ...LOOK, E]]), fingers('right', crawl(RELAX.right)), fingers('left', crawl(RELAX.left)), trails(L, 2), tails(L, 2));
    }
    { // Lo que cae (tic 24): sube los dos brazos, se estira entero y clava las manos en el suelo
        const L = 2.4, H = 1.2, list = [{ t: 0 }, { t: 0.6, e: E, r: [7, 0, 0], p: [0, 5, 0], R: [24, 122, -14], H: [70, -4], L: [-24, 122, -14], K: [70, 4] }, { t: 0.92, e: E, r: [10, 0, 0], p: [0, 7, 0], R: [25, 126, -10], H: [84, -4], L: [-25, 126, -10], K: [84, 4] },
            { t: H, e: IN, r: [-34, 0, 0], p: [0, -5, -2], R: [17, 22, -46], H: [-68, 0], L: [-17, 22, -46], K: [-68, 0] }, { t: 1.42, r: [-35, 0, 0], p: [0, -6, -2], R: [17, 21.4, -46], L: [-17, 21.4, -46] }, { t: 1.7, e: E, r: [-25, 0, 0], p: [0, -4, 0], R: [19, 30, -40], H: [-74, 0], L: [-19, 30, -40], K: [-74, 0] }, { t: L, e: E, ...REST }];
        const arms = [[0, 0], [0.5, 0], [0.92, 1.3, E], [H, 1.42, IN], [1.5, 1.1, E], [1.9, 0, E]];
        add('attack', L, false, act(list), SEWN, sew([{ t: 0 }, { t: 0.5, e: E, R: [9, 74, -14], H: [30, -30], L: [-9, 74, -14], K: [30, 30], n: 1 }, { t: H, e: IN, R: [8, 66, -14], H: [-20, -40], L: [-8, 66, -14], K: [-20, 40] }, { t: 1.7 }, { t: L, e: E, ...SEW }]),
            lit({ ...calm(), body: [[0, 0.8], [0.9, 1.3, E], [H, 1.6, IN], [1.6, 1, E], [L, 0.8, E]], right: arms, left: arms, right_hand: arms, left_hand: arms }),
            head([[0, ...LOOK], [0.6, 12, 0, 0, E], [0.92, 14, 0, 0], [H, 16, 0, 0, IN], [1.5, 18, 0, 0], [L, ...LOOK, E]]), both([[0, 9], [0.6, -14, E], [0.95, -20], [H, 20, IN], [1.6, 20], [L, 9, E]]),
            trails(L, 1, [{ t: 0 }, { t: H, stir: 0.6 }, { t: H + 0.15, e: OUT, open: 0.3, stir: 1.6 }, { t: 1.8, open: 0.06 }, { t: L }]), tails(L, 1, 2));
    }
    { // Anillos y radios (tic 30): se enrosca sobre sí mismo y se suelta de golpe, con los brazos y los cabos abiertos en redondo
        const L = 2.7, H = 1.5, wide = { R: [56, 78, -10], H: [-6, 80], L: [-56, 78, -10], K: [-6, -80] }, list = [{ t: 0 }, { t: 0.7, e: E, r: [-6, -8, 0], p: [0, -5, 0], R: [-6, 80, -26], H: [10, -80], L: [6, 70, -28], K: [4, 80] }, { t: 1.05, e: E, r: [-8, -10, 0], p: [0, -6, 0] },
            { t: H, e: IN, r: [4, 0, 0], p: [0, 6, 0], ...wide }, { t: 1.75, r: [5, 0, 0], p: [0, 7, 0], R: [57, 80, -6], L: [-57, 80, -6] }, { t: L, e: E, ...REST }];
        const burst = [[0, 0], [1.05, 0], [H, 1.4, IN], [1.75, 1.4], [2.3, 0, E]];
        add('cast', L, false, act(list), SEWN, { spin: { rotation: keys([0, 0, 0, 0], [0.75, 0, -28, 0, E], [1.05, 0, -30, 0], [H, 0, 0, 0, IN], [1.72, 0, 7, 0, OUT], [2.2, 0, 0, 0, E], [L, 0, 0, 0]) } }, sew([{ t: 0 }, { t: 0.7, e: E, R: [4, 74, -12], H: [30, -60], L: [-4, 74, -12], K: [30, 60] }, { t: H, e: IN, R: [16, 76, -14], H: [10, 30], L: [-16, 76, -14], K: [10, -30], n: 1 }, { t: 1.9 }, { t: L, e: E, ...SEW }]),
            lit({ all: burst, body: [[0, 0.8], [1.05, 0, E], [H, 2, IN], [1.75, 1.7], [L, 0.8, E]], head: [[0, 1], [1.05, 0.6, E], [H, 2, IN], [1.75, 1.7], [L, 1, E]] }), head([[0, ...LOOK], [0.7, -22, 0, 0, E], [1.05, -24, 0, 0], [H, 14, 0, 0, IN], [1.8, 12, 0, 0], [L, ...LOOK, E]]), both([[0, 9], [0.7, 46, E], [1.1, 50], [H, -22, IN], [1.8, -18], [L, 9, E]]),
            trails(L, 1, [{ t: 0 }, { t: 1.05, turn: -0.6, stir: 0.3 }, { t: H, e: IN, open: 1, turn: 0.6, stir: 0.6 }, { t: 1.8, open: 0.8, turn: 0.9, stir: 1.4 }, { t: L }]), tails(L, 1, 2.2));
    }

    // ── Lo que pide. Cada una, la postura de esa técnica: la hace, la aguanta hasta 2,4 s y la suelta ─
    const ASK = 2.4, END = 3.1, SET = 0.65;
    // pose: el cuerpo y los brazos largos. hands: los cortos. light, grip y ribbon: la luz, los dedos y los cabos sueltos. live: { wind: de dónde sale, hold: lo que hace mientras aguanta, … }
    const ask = (name, pose, hands, light, look, grip, ribbon, live = {}) => {
        const list = [{ t: 0 }, ...(live.wind ? [{ t: 0.3, e: E, ...live.wind }] : []), { t: SET, e: live.wind ? OUT : E, ...pose }, ...(live.hold || []), { t: ASK, e: live.hold ? E : undefined, ...pose }, ...(live.back || []), { t: END, e: E, ...REST }], fold = { t: SET, fold: live.fold || 0 };
        add(name, END, false, act(list), SEWN, sew([{ t: 0 }, { t: 0.5, e: E, ...hands }, { t: ASK }, { t: END, e: E, ...SEW, n: 1, a: 0 }]), lit(light), head([[0, ...LOOK], [SET, ...look, E], [ASK, ...look], [END, ...LOOK, E]]), grip,
            trails(END, live.turns || 1, [{ t: 0 }, { t: SET, e: live.wind ? OUT : undefined, ...ribbon }, { t: ASK, ...ribbon }, { t: END }]), tails(END, live.turns || 1, live.stir || 1, [{ t: 0 }, fold, { ...fold, t: ASK }, { t: END }]));
    };
    const to = (v, from = 0) => [[0, from], [0.55, v, E], [ASK, v], [2.95, from, E]], same = v => [[0, 9], [0.6, v, E], [ASK, v], [END, 9, E]], away = (from, by = 0.45) => [[0, from], [by, 0, E], [ASK, 0], [END, from, E]];
    // Ten: muy derecho, los brazos un poco abiertos hacia abajo y las palmas hacia ti. La luz, igual por todas partes, y nada se mueve
    ask('ask_ten', { r: [2, 0, 0], p: [0, 2, 0], R: [36, 53, -14], H: [-34, 24, 180], L: [-36, 53, -14], K: [-34, -24, 180] }, { R: [12, 62, -14], H: [-40, 20], L: [-12, 62, -14], K: [-40, -20], n: 1 }, { all: to(1.05), body: to(1.05, 0.8), head: to(1.05, 1) }, [4, 0, 0], both(same(-6)), { stir: 0.2 });
    // Ren: se encoge y se abre de golpe hacia arriba. La luz se le sale en lenguas y los cabos vuelan
    const roar = (a, b, from) => [[0, from], [0.3, 0, E], [SET, a, OUT], [0.95, b, E], [1.25, a, E], [1.55, b, E], [1.85, a, E], [2.15, b, E], [ASK, a, E], [END, from, E]], high = { R: [46, 112, -8], H: [54, 40], L: [-46, 112, -8], K: [54, -40] }, less = { R: [45, 108, -8], L: [-45, 108, -8] };
    ask('ask_ren', { r: [8, 0, 0], p: [0, 8, 0], ...high }, { R: [14, 82, -14], H: [50, 20], L: [-14, 82, -14], K: [50, -20], n: 1 }, { all: roar(1.42, 1.2, 0), body: roar(2.4, 1.8, 0.8), head: roar(2.4, 1.8, 1), flare: roar(1, 0.72, 0) }, [18, 0, 0], both([[0, 9], [0.3, 50, E], [SET, -26, OUT], [ASK, -26], [END, 9, E]]), { open: 0.75, stir: 1.8 },
        { wind: { r: [-16, 0, 0], p: [0, -8, 0], R: [18, 60, -28], H: [-10, -30], L: [-18, 60, -28], K: [-10, 30] }, hold: [0.95, 1.25, 1.55, 1.85, 2.15].map((t, i) => ({ t, e: E, p: [0, i % 2 ? 8.5 : 6, 0], ...(i % 2 ? high : less) })), turns: 3, stir: 2 });
    // Zetsu: se abraza, se mete en el pilar y se cierra. Ni una luz: solo queda la piedra, con una rendija
    ask('ask_zetsu', { ...SHUT, d: 0.93 }, IDLE_HANDS, { all: NONE, body: away(0.8), head: away(1) }, [-9, 0, 0], both([[0, 9], [0.3, 46, E], [SET, -10, E], [ASK, -10], [2.72, 40, E], [END, 9, E]]), { stir: 0 }, { fold: 1, stir: 0.2,
        wind: { r: [-6, 0, 0], p: [0, -4, 2], g: 0.6, d: 0.12, hint: [0.3, -1, 0], R: [4, 85, -15], H: [36, -84], L: [-4, 81, -18], K: [36, 84] }, back: [{ t: 2.72, e: E, r: [-6, 0, 0], p: [0, -4, 2], g: 0.6, d: 0.12, hint: [0.3, -1, 0], R: [10, 78, -20], H: [10, -40], L: [-10, 76, -22], K: [10, 40] }] });
    // Ken: los codos abiertos y los dos antebrazos de pie, con los puños cerrados, como otros dos pilares. La luz, solo en ellos
    ask('ask_ken', { r: [-4, 0, 0], p: [0, -4, 0], hint: [1, -0.7, -0.1], R: [35, 102, -14], H: [86, 0], L: [-35, 102, -14], K: [86, 0] }, { R: [5, 74, -14], H: [50, -50], L: [-5, 74, -14], K: [50, 50], n: 1 }, { all: NONE, body: away(0.8), head: away(1), right_fore: to(1.42), left_fore: to(1.42) }, [-6, 0, 0], both(same(62)), { stir: 0.2 }, { stir: 0.5 });
    // Ryu: una mano arriba y la otra abajo, y la luz pasa de una a otra mientras se cambian
    const go = (a, b) => [[0, 0], [0.55, a, E], [1, a], [1.35, b, E], [1.75, b], [2.1, a, E], [ASK, a], [2.95, 0, E]], up = { r: [-2, 0, -9], p: [0, 0, 0], R: [42, 112, -14], H: [52, 40], L: [-38, 52, -10], K: [-46, -50] }, low = { r: [-2, 0, 9], R: [38, 52, -10], H: [-46, 50], L: [-42, 112, -14], K: [52, -40] };
    ask('ask_ryu', up, { R: [10, 76, -15], H: [30, 10], L: [-10, 64, -13], K: [-20, -10], n: 1 }, { all: NONE, body: away(0.8), head: away(1), right: go(1.42, 0), right_hand: go(1.8, 0), left: go(0, 1.42), left_hand: go(0, 1.8) }, [2, 0, 0], { ...fingers('right', [[0, 9], [0.6, -14, E], [1, -14], [1.35, 24, E], [1.75, 24], [2.1, -14, E], [ASK, -14], [END, 9, E]]), ...fingers('left', [[0, 9], [0.6, 24, E], [1, 24], [1.35, -14, E], [1.75, -14], [2.1, 24, E], [ASK, 24], [END, 9, E]]) }, { stir: 0.9 },
        { hold: [{ t: 1 }, { t: 1.35, e: E, ...low }, { t: 1.75 }, { t: 2.1, e: E, ...up }] });

    { // A mitad de camino: se le saltan las costuras. Se coge el pecho con las manos, se lo abre y sale toda la luz; luego se lo vuelve a cerrar
        const L = 2.8, grab = { r: [-18, 0, 0], p: [0, -6, 0], R: [11, 80, -26], H: [6, -70], L: [-11, 80, -26], K: [6, 70] }, wide = { r: [14, 0, 0], p: [0, 8, 0], R: [48, 92, -18], H: [30, 60], L: [-48, 92, -18], K: [30, -60] };
        const list = [{ t: 0 }, { t: 0.6, e: E, ...grab }, { t: 0.72, r: [-19, 0, 0] }, { t: 0.88, e: OUT, ...wide }, { t: 1.2, e: E, r: [11, 4, 3], p: [0, 6, 0] }, { t: 1.5, e: E, r: [13, -4, -3], p: [0, 8, 0] }, { t: 1.85, e: E, r: [10, 0, 0], p: [0, 5, 0] }, { t: 2.25, e: E, ...grab, r: [-8, 0, 0], p: [0, -2, 0] }, { t: L, e: E, ...REST }];
        const out = (a, b, from) => [[0, from], [0.6, 0, E], [0.88, a, OUT], [1.2, b, E], [1.5, a, E], [1.85, b, E], [2.3, from, E]];
        add('phase2', L, false, act(list), chest([[0, 0], [0.74, 0], [0.88, 1, OUT], [1.9, 1], [2.25, 0, E], [L, 0]]), sew([{ t: 0 }, { t: 0.6, e: E, R: [13, 62, -12], H: [-10, 20], L: [-13, 62, -12], K: [-10, -20] }, { t: 0.88, e: OUT, R: [17, 80, -14], H: [40, 40], L: [-17, 80, -14], K: [40, -40], n: 0 }, { t: 1.85, n: 0 }, { t: 2.3, e: E, ...SEW, n: 0 }, { t: L, e: E, ...SEW, n: 1 }]),
            lit({ all: out(1.42, 1.2, 0), body: out(2.2, 1.7, 0.8), head: out(2.2, 1.7, 1), flare: out(0.85, 0.6, 0), core: [[0, 0], [0.6, 0.6, E], [0.88, 1.5, OUT], [1.2, 1.1, E], [1.5, 1.5, E], [1.85, 1.1, E], [2.25, 0, E]] }),
            head([[0, ...LOOK], [0.6, -26, 0, 0, E], [0.88, 24, 0, 0, OUT], [1.2, 20, 0, 9, E], [1.5, 23, 0, -9, E], [1.85, 18, 0, 0, E], [L, ...LOOK, E]]), both([[0, 9], [0.6, 50, E], [0.74, 50], [0.88, -28, OUT], [1.85, -22], [2.25, 40, E], [L, 9, E]]), trails(L, 2, [{ t: 0 }, { t: 0.7, stir: 0.3 }, { t: 0.92, e: OUT, open: 1, stir: 1.6 }, { t: 1.85, open: 0.7, stir: 1.8 }, { t: L }]), tails(L, 2, 2.4));
    }
    { // Sin fuerzas: le sacude, se le va la luz y se vence hacia delante, colgando de las vendas que lo atan. El pecho se le abre: de 0,5 a 2,3 s (tics 10 a 46) está a la vista
        const L = 3, hung = { r: [-30, 0, 5], p: [0, -6, 0], hint: [1, 0.2, 0.6], R: [30, 32, -26], H: [-86, 0], L: [-29, 30, -24], K: [-86, 0] };
        const list = [{ t: 0 }, { t: 0.14, e: OUT, r: [12, 0, 0], p: [0, 4, 1], R: [30, 62, -4], H: [-30, 30], L: [-30, 62, -4], K: [-30, -30] }, { t: 0.55, e: IN, ...hung }, { t: 0.72, e: OUT, r: [-25, 0, 4], p: [0, -5, 0], R: [31, 34, -23], L: [-30, 32, -21] }, { t: 0.95, e: E, ...hung }, { t: 1.6, e: E, r: [-27, 0, 3], p: [0, -5, 0], R: [30, 33, -24], L: [-29, 31, -22] }, { t: 2.2, e: E, ...hung }, { t: 2.6, e: E, r: [-10, 0, 0], p: [0, -3, 0], R: [24, 42, -14], H: [-80, 0], L: [-24, 42, -14], K: [-80, 0] }, { t: L, e: E, ...REST }];
        const gone = (from) => [[0, from], [0.12, 1.8, OUT], [0.24, 0.3], [0.32, 1.2], [0.5, 0, E], [2.4, 0], [L, from, E]], weak = { R: [12, 58, -9], H: [-80, 10], L: [-12, 56, -9], K: [-80, -10], n: 0 };
        add('stagger', L, false, act(list), chest([[0, 0], [0.2, 0], [0.45, 1, OUT], [0.6, 0.86, E], [0.8, 0.96, E], [2.3, 0.94], [2.7, 0, E], [L, 0]]), sew([{ t: 0 }, { t: 0.14, e: OUT, R: [14, 74, -14], H: [20, 20], L: [-14, 74, -14], K: [20, -20], n: 0 }, { t: 0.55, e: IN, ...weak }, { t: 2.3, ...weak }, { t: 2.75, e: E, ...SEW, n: 0 }, { t: L, e: E, ...SEW, n: 1 }]),
            lit({ all: [[0, 0], [0.12, 1.4, OUT], [0.24, 0], [0.32, 0.9], [0.5, 0, E], [L, 0]], body: gone(0.8), head: gone(1), core: [[0, 0], [0.2, 0.4], [0.5, 0.95, E], [0.95, 0.75, E], [1.35, 0.95, E], [1.75, 0.75, E], [2.2, 0.9, E], [2.65, 0, E]] }),
            head([[0, ...LOOK], [0.14, 26, 0, 0, OUT], [0.6, -34, 6, 16, IN], [0.78, -26, 6, 12, OUT], [1, -33, 6, 16, E], [1.6, -29, 4, 18, E], [2.2, -34, 6, 16, E], [L, ...LOOK, E]]), both([[0, 9], [0.14, -20, OUT], [0.55, 14, E], [2.3, 12], [L, 9, E]]), trails(L, 1, [{ t: 0 }, { t: 0.3, e: OUT, open: 0.2 }, { t: 0.8, stir: 0.4 }, { t: 2.4, stir: 0.4 }, { t: L }]), tails(L, 1, 1.4));
    }
    { // Se duerme: da la última puntada, corta el hilo, se recoge dentro y el pilar se cierra. Acaba como sleep
        const L = 4.4, hug = { r: [-6, 0, 0], p: [0, -3, 1], g: 0.5, hint: [0.3, -1, 0], R: [8, 84, -18], H: [30, -50], L: [-8, 82, -20], K: [30, 50] }, list = [{ t: 0 }, { t: 1.5 }, { t: 2.3, e: E, ...hug }, { t: 2.9, e: E, ...SHUT, d: 0.1 }, { t: 3.9, e: E, ...SHUT, de: IN }, { t: L, ...SHUT }];
        add('death', L, 'hold', act(list), SEWN, sew([{ t: 0 }, { t: 0.45, e: IN, R: [2.4, 73, -12], H: [-4, -74] }, { t: 0.65 }, { t: 1.2, e: E, R: [15, 82, -18], H: [30, -24] }, { t: 1.35, e: OUT, R: [16, 84, -19], H: [40, -18] }, { t: 1.42, n: 0 }, { t: 2.4, e: E, ...IDLE_HANDS }, { t: L, ...IDLE_HANDS }]),
            lit({ all: NONE, body: [[0, 0.8], [1.35, 1.2, E], [2.6, 0.9, E], [3.6, 0, E], [L, 0]], head: [[0, 1], [2.6, 1], [3.7, 0, E], [L, 0]], slab: [[0, 0], [1.4, 0], [2, 1, E], [3.2, 1], [3.8, 0, E]] }),
            head([[0, ...LOOK], [0.5, -16, -4, 5, E], [1.35, 0, -10, 0, E], [2.3, -20, 0, 0, E], [2.9, -4, 0, 0, E], [L, -4, 0, 0]]), both([[0, 9], [1.5, 6, E], [2.6, -10, E], [L, -10]]), trails(L, 1, [{ t: 0 }, { t: 3.7, stir: 0.3 }, { t: 3.95, e: OUT, open: 0.12, stir: 0.4 }, { t: L, stir: 0.35 }]), tails(L, 1, 0.6, [{ t: 0 }, { t: 1.6 }, { t: 2.7, fold: 1 }, { t: L, fold: 1 }]));
    }
    { // Dormido: un pilar con unas vendas viejas. Solo se mueven los cabos sueltos, como con un poco de aire
        const L = 4;
        add('sleep', L, true, act([{ t: 0, ...SHUT }]), SEWN, sew([{ t: 0, ...IDLE_HANDS }]), lit({ all: NONE }), head([[0, -4, 0, 0]]), both([[0, -10]]), trails(L, 1, [{ t: 0, stir: 0.35 }]), tails(L, 1, 0, [{ t: 0, fold: 1 }]));
    }
    { // Despierta: la luz le asoma por la raja, las hojas se abren, saca los brazos, se despega con el pecho por delante y la cabeza es lo último que suelta la piedra
        const L = 3, list = [{ t: 0, ...SHUT }, { t: 0.45, ...SHUT }, { t: 0.62, e: OUT, ...SHUT, d: 0.9 }, { t: 0.8, e: E, ...SHUT, d: 0.94 }, { t: 1.3, e: E, ...SHUT, d: 0, de: OUT }, { t: 1.65, e: OUT, r: [4, 0, 0], p: [0, 0, 7], g: 0.1, d: 0, R: [30, 96, 0], H: [50, 60], L: [-30, 96, 0], K: [50, -60] }, { t: 1.95, e: E, r: [10, 0, 0], p: [0, 2, 3], g: 0, R: [34, 84, -10], H: [10, 40], L: [-34, 84, -10], K: [10, -40] },
            { t: 2.3, e: IN, r: [-9, 0, 0], p: [0, 0, -1], R: [30, 58, -22], H: [-50, 10], L: [-30, 58, -22], K: [-50, -10] }, { t: 2.55, e: OUT, r: [-12, 0, 0], p: [0, -2, -1], R: [27, 50, -20], H: [-66, 0], L: [-27, 50, -20], K: [-66, 0] }, { t: L, e: E, ...REST }];
        add('wake', L, false, act(list), SEWN, sew([{ t: 0, ...IDLE_HANDS }, { t: 1.9, ...IDLE_HANDS }, { t: 2.5, e: E, R: [8, 72, -16], H: [10, -40], L: [-8, 66, -14], K: [6, 50], n: 0, a: 0 }, { t: 2.8, e: E, ...SEW, n: 0 }, { t: L, e: E, ...SEW, n: 1 }]),
            lit({ all: NONE, slab: [[0, 0], [0.4, 0.4, E], [0.8, 1, E], [2, 1], [2.7, 0, E]], body: [[0, 0], [0.2, 0], [0.45, 1.1, E], [2.4, 1.3, E], [L, 0.8, E]], head: [[0, 0], [1.9, 0], [2.35, 1.6, OUT], [L, 1, E]] }),
            head([[0, -4, 0, 0], [1.3, -4, 0, 0], [1.95, 6, 0, 0, E], [2.3, 38, 0, 0, IN], [2.4, 40, 0, 0], [2.62, -18, -4, 2, IN], [2.78, -4, -7, 5, OUT], [L, ...LOOK, E]]), both([[0, -10], [1.3, -10], [1.65, -24, OUT], [1.95, 10, E], [2.3, 30, E], [L, 9, E]]), trails(L, 1, [{ t: 0, stir: 0.35 }, { t: 0.9, stir: 0.5 }, { t: 1.3, e: OUT, open: 0.2 }, { t: L }]), tails(L, 1, 1, [{ t: 0, fold: 1 }, { t: 1.9, fold: 1 }, { t: 2.7 }, { t: L }]));
    }
};
