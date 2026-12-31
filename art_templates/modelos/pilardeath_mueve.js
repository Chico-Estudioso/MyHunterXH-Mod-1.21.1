// Cómo se mueve PilarDeath: despacio y muy derecha, como lo que era. Los brazos cortos cosen siempre; los largos cuelgan hasta que hacen falta.
// Lo que pide lo hace ella antes: cinco posturas, una por técnica, y en todas la luz se le va adonde iría el aura. Llega en medio segundo largo y la aguanta hasta
// que se acaba el tiempo: 2,4 s (48 tics), que es cuando tienes que tenerla puesta.
// Los golpes, cuando los marca BreathEncounter: 1,2 y 1,4 s lo que cae (24 y 28 tics) y de 1,3 a 1,7 s los anillos y los radios (de 26 a 34).
'use strict';
const s = require('./serpiente');
const { keys, wave } = { ...require('./gestos'), ...require('./taller') };
module.exports = (m, { right, left, HOLD, sewR, sewL, SEW, STITCH, AROUND, TURNS, trail }) => {
    const R3 = v => Math.round(v * 1000) / 1000, E = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad', TAU = Math.PI * 2;
    const add = (name, length, loop, ...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; m.animations[name] = { length, loop, bones: out }; };
    const fill = (list, first) => { const full = []; let was = first; for (const k of list) { was = { ...was, e: undefined, ...k }; full.push(was); } return full; };
    const REST = { r: [0, 0, 0], p: [0, 0, 0], ...HOLD };
    // Momentos: { t, e, r y p del cuerpo, R y H (muñeca derecha y hacia dónde va la mano), L y K (la izquierda) }
    const act = list => {
        const full = fill(list, REST);
        return {
            body: { rotation: full.map(k => [k.t, k.r, k.e]), position: full.map(k => [k.t, k.p, k.e]) },
            ...right.poses(right.aim(HOLD.R, HOLD.H), full.map(k => [k.t, k.R, k.H, k.e, k])), ...left.poses(left.aim(HOLD.L, HOLD.K), full.map(k => [k.t, k.L, k.K, k.e, k])),
        };
    };
    // Los brazos cortos van contados desde el cuerpo, no desde el suelo: cosen igual esté como esté. n: hasta dónde llega el hilo (0, cortado).
    const sew = list => {
        const full = fill(list, { ...SEW, n: 1 }), way = k => { const v = [k.R[0] - STITCH[0], k.R[1] - STITCH[1], k.R[2] - STITCH[2]]; return { far: Math.hypot(...v), at: [[Math.asin(v[1] / Math.hypot(...v)) * 180 / Math.PI, Math.atan2(v[0], -v[2]) * 180 / Math.PI]] }; };
        return {
            ...sewR.poses(sewR.aim(SEW.R, SEW.H), full.map(k => [k.t, k.R, k.H, k.e])), ...sewL.poses(sewL.aim(SEW.L, SEW.K), full.map(k => [k.t, k.L, k.K, k.e])),
            thread_1: { ...s.poses(['thread_1'], -1, [[0, 0]], full.map(k => [k.t, way(k).at, k.e])).thread_1, scale: full.map(k => [k.t, [k.n ? 1 : 0.001, k.n ? 1 : 0.001, R3(way(k).far / 10 * (k.n || 0.001))], k.e]) },
        };
    };
    // La luz: 0, apagada; 1, por las rendijas; más de 1, se sale. body, slab, head, right y left.
    const lit = o => {
        const out = {}, cross = (v, a, b) => R3(v <= 0 ? a : v <= 1 ? a + (1 - a) * v : 1 + (v - 1) * b), of = o.all;
        const put = (bone, l, f) => { out[bone] = { scale: l.map(([t, v, e]) => [t, f(v), e]) }; };
        put('seam_body', o.body || of, v => [cross(v, 0.88, 0.3), 1, cross(v, 0.86, 0.3)]);
        put('seam_head', o.head || of, v => [cross(v, 0.88, 0.25), 1, cross(v, 0.88, 0.25)]);
        put('seam_slab', o.slab || of, v => [cross(v, 0.001, 0.12), cross(v, 0.001, 0.1), 1]);
        for (const n of ['right', 'left']) {
            for (const i of [1, 2]) put(`${n}_seam_${i}`, o[n] || of, v => [cross(v, 0.8, 0.45), cross(v, 0.8, 0.45), 1]);
            put(`${n}_seam_3`, o[`${n}_hand`] || o[n] || of, v => [cross(v, 0.75, 0.3), cross(v, 0.6, 0.6), cross(v, 0.75, 0.2)]);
        }
        return out;
    };
    const head = l => ({ head: { rotation: keys(...l) } });
    const fingers = (side, l) => { // un número para los cuatro, o uno por dedo: + cierra
        const out = {}, k = side === 'right' ? 1 : -1, of = (v, j) => Array.isArray(v) ? v[j] : v;
        for (let j = 0; j < 4; j++) {
            out[`${side}_finger_${j + 1}`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, j), of(v, j) < 0 ? (1.5 - j) * -of(v, j) * 0.4 : 0, 0, e])) };
            out[`${side}_finger_${j + 1}_tip`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, j) * 1.1, 0, 0, e])) };
        }
        out[`${side}_thumb`] = { rotation: keys(...l.map(([t, v, e]) => [t, -of(v, 0) * 0.4, of(v, 0) * 0.5 * k, 0, e])) };
        return out;
    };
    const both = l => ({ ...fingers('right', l), ...fingers('left', l) });
    // Las vendas de abajo. open: cuánto se separan del altar (0, como siempre; 1, volando); turn: cuánto se enroscan; stir: lo que ondean.
    const TURN = 'trail', names = k => s.names(`${TURN}_${k + 1}`, 4);
    const shape = (k, { open = 0, turn = 0, stir = 1 }, phase) => trail(AROUND[k]).map(([rise, side], i) => {
        const up = [[-52, -8], [-86, -4], [-70, -14], [-6, 6]][i], w = Math.sin(TAU * (phase - i * 0.17 - k * 0.21)), v = Math.cos(TAU * (phase - i * 0.13 - k * 0.29));
        return [up[0] + (up[1] - up[0]) * open + stir * w * [2, 4, 6, 3][i], side + turn * (i + 1) * 14 + stir * v * [3, 6, 9, 12][i]];
    });
    const trails = (L, turns, list = [{ t: 0 }], base = () => [0, 0, 0]) => {
        const out = {}, n = 8 * turns, at = t => {
            let i = list.length - 1; while (i > 0 && list[i].t > t) i--;
            const a = { open: 0, turn: 0, stir: 1, ...list[i] }, b = list[i + 1] ? { open: 0, turn: 0, stir: 1, ...list[i + 1] } : a, q = a === b ? 0 : (t - a.t) / (b.t - a.t), k = b.e === IN ? q * q : b.e === OUT ? q * (2 - q) : (1 - Math.cos(Math.PI * q)) / 2;
            return { open: a.open + (b.open - a.open) * k, turn: a.turn + (b.turn - a.turn) * k, stir: a.stir + (b.stir - a.stir) * k };
        };
        const times = [...new Set([...Array.from({ length: n + 1 }, (_, i) => R3(L * i / n)), ...list.map(k => k.t)])].sort((a, b) => a - b);
        AROUND.forEach((_, k) => Object.assign(out, s.poses(names(k), -1, trail(AROUND[k]), times.map(t => [t, shape(k, at(t), turns * (t >= L ? 0 : t) / L)]), base)));
        return out;
    };
    const lean = list => t => { let i = list.length - 1; while (i > 0 && list[i][0] > t) i--; const a = list[i], b = list[i + 1] || a, k = a === b ? 0 : (t - a[0]) / (b[0] - a[0]); return a[1].map((v, j) => v + (b[1][j] - v) * k); };
    const tails = (L, turns, a = 1) => Object.fromEntries(['right', 'left'].flatMap((n, q) => [1, 2, 3].map(i => [`${n}_tail_${i}`, { rotation: wave(L, [(4 + i * 3) * a, (5 + i * 4) * a, 0], { phase: i * 0.16 + q * 0.3, turns }) }])));

    { // En reposo: cose. Mete la aguja, tira hasta que el hilo se tensa y vuelve. Los brazos largos cuelgan y los dedos se le mueven solos
        const L = 5.6, one = (t, k) => [{ t: t + 0.55, e: IN, R: [3 + k, 65, -11], H: [-4, -74] }, { t: t + 0.8, R: [2.6 + k, 65, -10.6], H: [2, -82] }, { t: t + 1.45, e: E, R: [15, 73 + k, -18], H: [24, -30] }, { t: t + 1.65, e: OUT, R: [17, 75 + k, -19], H: [30, -24], L: [-6.6, 62.4, -11.4] }, { t: t + 1.85, e: E, R: [15.6, 73 + k, -18], L: SEW.L }];
        const sway = [], n = 16;
        for (let i = 0; i <= n; i++) {
            const t = R3(L * i / n), a = TAU * (i % n) / n, z = Math.sin(a), w = Math.sin(2 * a);
            sway.push({ t, r: [R3(1.2 * w), R3(2.5 * z), R3(1.6 * z)], p: [0, R3(0.8 * w), 0], R: [19 + 1.5 * z, 46 + 1.4 * w, -7 - 2 * z], H: [-72 + 5 * w, -8], L: [-19 + 1.2 * z, 48 - 1.4 * w, -9 + 2 * z], K: [-66 - 5 * w, 10] });
        }
        const crawl = p => Array.from({ length: 9 }, (_, i) => [R3(L * i / 8), [0, 1, 2, 3].map(j => R3(9 + 9 * Math.sin(TAU * ((i % 8) / 8 * 2 - j * 0.14 + p)))), i ? E : undefined]);
        add('idle', L, true, act(sway), sew([{ t: 0 }, ...one(0, 0), { t: 2.8, e: E, ...SEW }, ...one(2.8, 1).map(k => ({ ...k, t: R3(k.t) })), { t: L, e: E, ...SEW }]), lit({ all: [[0, 0.75], [1.4, 0.95, E], [2.8, 0.7, E], [4.2, 1, E], [L, 0.75, E]] }),
            head([[0, -10, -6, 4], [0.7, -14, -4, 5, E], [1.6, -4, -14, 2, E], [2.8, -12, -5, 5, E], [3.5, -15, -4, 6, E], [4.4, 2, 8, -3, E], [L, -10, -6, 4, E]]), fingers('right', crawl(0)), fingers('left', crawl(0.4)), trails(L, 2, undefined, lean(sway.map(k => [k.t, k.r]))), tails(L, 2));
    }
    { // Lo que cae (24 y 28 tics): sube los dos brazos, se estira entera y clava las manos en el suelo. Las vendas le siguen
        const L = 2.4, H = 1.2, list = [{ t: 0 }, { t: 0.6, e: E, r: [7, 0, 0], p: [0, 5, 0], R: [24, 122, -14], H: [70, -4], L: [-24, 122, -14], K: [70, 4] }, { t: 0.92, e: E, r: [10, 0, 0], p: [0, 7, 0], R: [25, 126, -10], H: [84, -4], L: [-25, 126, -10], K: [84, 4] },
            { t: H, e: IN, r: [-24, 0, 0], p: [0, -7, 0], R: [16, 15, -44], H: [-62, 0], L: [-16, 15, -44], K: [-62, 0] }, { t: 1.42, r: [-25, 0, 0], p: [0, -8, 0], R: [16, 14.4, -44], L: [-16, 14.4, -44] }, { t: 1.7, e: E, r: [-18, 0, 0], p: [0, -5, 0], R: [18, 24, -38], H: [-70, 0], L: [-18, 24, -38], K: [-70, 0] }, { t: L, e: E, ...REST }];
        add('attack', L, false, act(list), sew([{ t: 0 }, { t: 0.5, e: E, R: [9, 74, -14], H: [30, -30], L: [-9, 74, -14], K: [30, 30], n: 1 }, { t: H, e: IN, R: [8, 66, -14], H: [-20, -40], L: [-8, 66, -14], K: [-20, 40] }, { t: 1.7 }, { t: L, e: E, ...SEW }]),
            lit({ all: [[0, 0.75], [0.9, 1.3, E], [H, 1.6, IN], [1.6, 0.9, E], [L, 0.75, E]], right_hand: [[0, 0.75], [0.9, 1.8, E], [H, 2.4, IN], [1.5, 1.2, E], [L, 0.75, E]], left_hand: [[0, 0.75], [0.9, 1.8, E], [H, 2.4, IN], [1.5, 1.2, E], [L, 0.75, E]] }),
            head([[0, -10, -6, 4], [0.6, 12, 0, 0, E], [0.92, 14, 0, 0], [H, 8, 0, 0, IN], [1.5, 10, 0, 0], [L, -10, -6, 4, E]]), both([[0, [9, 9, 9, 9]], [0.6, -14, E], [0.95, -20], [H, 26, IN], [1.6, 26], [L, 9, E]]),
            trails(L, 1, [{ t: 0 }, { t: 0.9, open: -0.12, stir: 0.5 }, { t: H + 0.1, e: OUT, open: 0.5, stir: 1.6 }, { t: 1.7, open: 0.15 }, { t: L }], lean(list.map(k => [k.t, k.r || [0, 0, 0]]))), tails(L, 1, 2));
    }
    { // Anillos y radios: se enrosca sobre sí misma y se suelta de golpe, con los brazos y las vendas abiertos en redondo
        const L = 2.7, H = 1.5, wide = { R: [56, 78, -4], H: [-6, 84], L: [-56, 78, -4], K: [-6, -84] }, list = [{ t: 0 }, { t: 0.7, e: E, r: [-6, -8, 0], p: [0, -5, 0], R: [-6, 80, -26], H: [10, -80], L: [6, 70, -28], K: [4, 80] }, { t: 1.05, e: E, r: [-8, -10, 0], p: [0, -6, 0] },
            { t: H, e: IN, r: [4, 0, 0], p: [0, 6, 0], ...wide }, { t: 1.75, r: [5, 0, 0], p: [0, 7, 0], R: [57, 80, 2], L: [-57, 80, 2] }, { t: L, e: E, ...REST }];
        add('cast', L, false, act(list), { spin: { rotation: keys([0, 0, 0, 0], [0.75, 0, -28, 0, E], [1.05, 0, -30, 0], [H, 0, 0, 0, IN], [1.72, 0, 7, 0, OUT], [2.2, 0, 0, 0, E], [L, 0, 0, 0]) } }, sew([{ t: 0 }, { t: 0.7, e: E, R: [4, 72, -12], H: [30, -60], L: [-4, 72, -12], K: [30, 60] }, { t: H, e: IN, R: [16, 74, -14], H: [10, 30], L: [-16, 74, -14], K: [10, -30], n: 1 }, { t: 1.9 }, { t: L, e: E, ...SEW }]),
            lit({ all: [[0, 0.75], [1.05, 0.2, E], [H, 2, IN], [1.75, 1.7], [L, 0.75, E]] }), head([[0, -10, -6, 4], [0.7, -22, 0, 0, E], [1.05, -24, 0, 0], [H, 14, 0, 0, IN], [1.8, 12, 0, 0], [L, -10, -6, 4, E]]), both([[0, 9], [0.7, 46, E], [1.1, 50], [H, -22, IN], [1.8, -18], [L, 9, E]]),
            trails(L, 1, [{ t: 0 }, { t: 1.05, open: -0.15, turn: -1, stir: 0.3 }, { t: H, e: IN, open: 1, turn: 0.6, stir: 0.6 }, { t: 1.8, open: 0.85, turn: 0.9, stir: 1.4 }, { t: L }], lean(list.map(k => [k.t, k.r || [0, 0, 0]]))), tails(L, 1, 2.2));
    }

    // ── Lo que pide. Cada una, la postura de esa técnica: la hace, la aguanta hasta 2,4 s y la suelta ─
    const ASK = 2.4, END = 3.1, stop = [0.55, ASK];
    const ask = (name, pose, hands, light, look, grip, ribbon, live = {}) => {
        const list = [{ t: 0 }, ...(live.wind ? [{ t: 0.3, e: E, ...live.wind }] : []), { t: live.wind ? 0.6 : 0.65, e: live.wind ? OUT : E, ...pose }, ...(live.hold || []), { t: ASK, e: live.hold ? E : undefined, ...pose }, { t: END, e: E, ...REST }];
        add(name, END, false, act(list), sew([{ t: 0 }, { t: 0.6, e: E, ...hands }, { t: ASK }, { t: END, e: E, ...SEW, n: 1 }]), lit(light), head([[0, -10, -6, 4], [0.65, ...look, E], [ASK, ...look], [END, -10, -6, 4, E]]), grip,
            trails(END, live.turns || 1, [{ t: 0 }, { t: 0.65, e: live.wind ? OUT : undefined, ...ribbon }, { t: ASK, ...ribbon }, { t: END }], lean(list.map(k => [k.t, k.r || [0, 0, 0]]))), tails(END, live.turns || 1, live.stir || 1));
    };
    const hold = (a, b) => [[0, 0.75], [0.6, a, E], [1.2, b, E], [1.8, a, E], [ASK, b, E], [END, 0.75, E]];
    const same = v => [[0, 9], [0.6, v, E], [ASK, v], [END, 9, E]];
    // Ten: muy derecha, los brazos un poco abiertos y las palmas hacia ti. La luz, igual por todas partes, y nada se mueve
    ask('ask_ten', { r: [2, 0, 0], p: [0, 2, 0], R: [30, 52, -14], H: [-24, 18, 180], L: [-30, 52, -14], K: [-24, -18, 180] }, { R: [2.4, 74, -14], H: [40, -40], L: [-2.4, 74, -14], K: [40, 40], n: 1 }, { all: hold(1.25, 1.35) }, [4, 0, 0], both(same(-6)), { open: 0.08, stir: 0.3 });
    // Ren: se encoge y se abre de golpe hacia arriba. La luz se le sale y las vendas vuelan
    ask('ask_ren', { r: [12, 0, 0], p: [0, 8, 0], R: [44, 108, -8], H: [52, 40], L: [-44, 108, -8], K: [52, -40] }, { R: [13, 82, -14], H: [50, 20], L: [-13, 82, -14], K: [50, -20], n: 1 }, { all: [[0, 0.75], [0.3, 0.2, E], [0.6, 2.8, OUT], [0.85, 2.1, E], [1.1, 2.6, E], [1.4, 2.1, E], [1.7, 2.7, E], [2, 2.2, E], [ASK, 2.8, E], [END, 0.75, E]] }, [18, 0, 0], both([[0, 9], [0.3, 50, E], [0.6, -26, OUT], [ASK, -26], [END, 9, E]]), { open: 0.8, stir: 1.8 },
        { wind: { r: [-16, 0, 0], p: [0, -8, 0], R: [16, 60, -26], H: [-10, -30], L: [-16, 60, -26], K: [-10, 30] }, hold: [{ t: 0.9, e: E, p: [0, 6, 0], R: [43, 105, -8], L: [-43, 105, -8] }, { t: 1.2, e: E, p: [0, 8.5, 0], R: [45, 109, -8], L: [-45, 109, -8] }, { t: 1.5, e: E, p: [0, 6, 0], R: [43, 105, -8], L: [-43, 105, -8] }, { t: 1.8, e: E, p: [0, 8.5, 0], R: [45, 109, -8], L: [-45, 109, -8] }, { t: 2.1, e: E, p: [0, 6, 0], R: [43, 105, -8], L: [-43, 105, -8] }], turns: 3, stir: 2 });
    // Zetsu: se abraza, agacha la cabeza y se apaga entera. Se queda como un pilar
    ask('ask_zetsu', { r: [-7, 0, 0], p: [0, -7, 0], R: [-9, 82, -17], H: [14, -84], L: [9, 72, -19], K: [10, 84] }, { R: [3, 62, -10], H: [-30, -60], L: [-3, 60, -10], K: [-30, 60], n: 1 }, { all: [[0, 0.75], [0.35, 0.9, E], [0.8, 0, E], [ASK, 0], [END, 0.75, E]] }, [-34, 0, 0], both(same(22)), { open: -0.18, stir: 0 }, { stir: 0.2 });
    // Ken: los dos antebrazos de pie delante, como un muro. La luz, en ellos
    ask('ask_ken', { r: [-6, 0, 0], p: [0, -4, 0], R: [7.5, 98, -27], H: [80, -10], L: [-7.5, 98, -27], K: [80, 10] }, { R: [4, 70, -14], H: [50, -50], L: [-4, 70, -14], K: [50, 50], n: 1 }, { all: hold(0.9, 1), right: hold(1.9, 2.1), left: hold(1.9, 2.1) }, [-8, 0, 0], both(same(58)), { open: 0.02, turn: 0.5, stir: 0.3 });
    // Ryu: una mano delante y la otra atrás, y la luz pasa de una a otra
    const go = (a, b) => [[0, 0.75], [0.6, a, E], [1.05, a], [1.35, b, E], [1.75, b], [2.05, a, E], [ASK, a], [END, 0.75, E]];
    ask('ask_ryu', { r: [-3, 24, 0], p: [0, 0, 0], R: [16, 86, -52], H: [62, 4], L: [-34, 58, 14], K: [-20, -120] }, { R: [6, 76, -15], H: [30, -20], L: [-8, 64, -13], K: [0, 40], n: 1 }, { all: hold(0.5, 0.6), right: go(1.6, 0.4), right_hand: go(3, 0.3), left: go(0.4, 1.6), left_hand: go(0.3, 3) }, [2, -20, 0], { ...fingers('right', same(-10)), ...fingers('left', same(18)) }, { open: 0.12, turn: 0.8, stir: 0.9 },
        { hold: [{ t: 1.05 }, { t: 1.35, e: E, r: [-3, -20, 0], R: [30, 60, 10], H: [-20, 110], L: [-16, 86, -50], K: [62, -4] }, { t: 1.75 }, { t: 2.05, e: E, r: [-3, 24, 0], R: [16, 86, -52], H: [62, 4], L: [-34, 58, 14], K: [-20, -120] }] });

    { // A mitad de camino: se le saltan las costuras. Se coge el pecho con las manos, se lo abre y sale toda la luz; luego se lo vuelve a cerrar
        const L = 2.8, grab = { r: [-18, 0, 0], p: [0, -6, 0], R: [5, 80, -20], H: [6, -78], L: [-5, 80, -20], K: [6, 78] }, wide = { r: [16, 0, 0], p: [0, 9, 0], R: [46, 90, -16], H: [30, 60], L: [-46, 90, -16], K: [30, -60] };
        const list = [{ t: 0 }, { t: 0.6, e: E, ...grab }, { t: 0.72, r: [-19, 0, 0] }, { t: 0.88, e: OUT, ...wide }, { t: 1.2, e: E, r: [13, 4, 3], p: [0, 7, 0] }, { t: 1.5, e: E, r: [15, -4, -3], p: [0, 9, 0] }, { t: 1.85, e: E, r: [12, 0, 0], p: [0, 6, 0] }, { t: L, e: E, ...REST }];
        add('phase2', L, false, act(list), sew([{ t: 0 }, { t: 0.6, e: E, R: [5, 70, -12], H: [10, -60], L: [-5, 70, -12], K: [10, 60] }, { t: 0.88, e: OUT, R: [15, 84, -14], H: [50, 20], L: [-15, 84, -14], K: [50, -20], n: 1 }, { t: 1.85 }, { t: L, e: E, ...SEW }]), lit({ all: [[0, 0.75], [0.6, 0.1, E], [0.88, 3, OUT], [1.2, 2.3, E], [1.5, 2.9, E], [1.85, 2.2, E], [L, 0.75, E]] }),
            head([[0, -10, -6, 4], [0.6, -26, 0, 0, E], [0.88, 24, 0, 0, OUT], [1.2, 20, 0, 9, E], [1.5, 23, 0, -9, E], [1.85, 18, 0, 0, E], [L, -10, -6, 4, E]]), both([[0, 9], [0.6, 56, E], [0.88, -28, OUT], [1.85, -22], [L, 9, E]]), trails(L, 2, [{ t: 0 }, { t: 0.6, open: -0.15, stir: 0.3 }, { t: 0.9, e: OUT, open: 1, stir: 1.6 }, { t: 1.85, open: 0.8, stir: 1.8 }, { t: L }], lean(list.map(k => [k.t, k.r || [0, 0, 0]]))), tails(L, 2, 2.4));
    }
    { // Se duerme: da la última puntada, corta el hilo, cruza los brazos y vuelve a ser un pilar
        const L = 4.4, shut = { r: [0, 0, 0], p: [0, -8, 0], R: [-8, 84, -14], H: [26, -80], L: [8, 76, -16], K: [22, 80] }, list = [{ t: 0 }, { t: 1.5 }, { t: 2.6, e: E, ...shut }, { t: 3.4, e: E, p: [0, -10, 0] }, { t: L }];
        add('death', L, 'hold', act(list), sew([{ t: 0 }, { t: 0.45, e: IN, R: [3, 65, -11], H: [-4, -74] }, { t: 0.65 }, { t: 1.2, e: E, R: [16, 76, -18], H: [30, -24] }, { t: 1.35, e: OUT, R: [18, 79, -19], H: [40, -18] }, { t: 1.42, n: 0 }, { t: 2.4, e: E, R: [4, 60, -9], H: [-50, -40], L: [-4, 60, -9], K: [-50, 40], n: 0 }, { t: L, n: 0 }]), lit({ all: [[0, 0.75], [1.35, 1.2, E], [2.6, 0.6, E], [3.6, 0, E], [L, 0]] }),
            head([[0, -10, -6, 4], [0.5, -16, -4, 5, E], [1.35, 0, -10, 0, E], [2.6, -14, 0, 0, E], [3.4, -26, 0, 0, E], [L, -26, 0, 0]]), both([[0, 9], [1.5, 6, E], [2.6, 24, E], [L, 24]]), trails(L, 1, [{ t: 0 }, { t: 2.6, open: -0.2, turn: 0.4, stir: 0.3 }, { t: 3.6, open: -0.22, turn: 0.5, stir: 0 }, { t: L, open: -0.22, turn: 0.5, stir: 0 }]), tails(L, 1, 0.4));
    }
};
