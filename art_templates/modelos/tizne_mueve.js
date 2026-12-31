// Cómo se mueve Tizne: pesado de un lado y ligero del otro. Todo se dice con dónde están las manos (brazos.js) y el cuerpo va detrás del martillo.
// Los golpes caen cuando los marca BreathEncounter: 1,4, 2,1 y 2,8 s los tres martillazos (28, 42 y 56 tics desde la primera marca), 1,7 s los radios (34)
// y 2,6 s el tizne (52), que es cuando se cierra la mano.
'use strict';
const s = require('./serpiente');
const { way } = require('./brazos');
const { keys, wave } = { ...require('./gestos'), ...require('./taller') };
module.exports = (m, { right, left, HOLD, TAIL }) => {
    const R3 = v => Math.round(v * 1000) / 1000, E = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad';
    const restR = right.aim(HOLD.R, HOLD.H), restL = left.aim(HOLD.L, HOLD.P);
    const add = (name, length, loop, ...parts) => { const out = {}; for (const p of parts) for (const b in p) out[b] = { ...out[b], ...p[b] }; m.animations[name] = { length, loop, bones: out }; };
    // Una lista de momentos: { t, e, r y p del cuerpo, R y H (puño y hacia dónde va el mango), L y P (la otra muñeca y hacia dónde va la mano) }. Lo que no se dice, sigue como estaba.
    const act = list => {
        const full = []; let was = { r: [0, 0, 0], p: [0, 0, 0], ...HOLD };
        for (const k of list) { was = { ...was, e: undefined, ...k }; full.push(was); }
        const last = full[full.length - 1].t, lag = (k, i) => i === 0 || k.t === last ? k.t : R3(Math.min(last - 0.001, k.t + 0.07));
        return {
            body: { rotation: full.map(k => [k.t, k.r, k.e]), position: full.map(k => [k.t, k.p, k.e]) },
            ...right.poses(restR, full.map(k => [k.t, k.R, k.H, k.e, k])), ...left.poses(restL, full.map(k => [k.t, k.L, k.P, k.e, k])),
            skirt: { rotation: full.map((k, i) => [lag(k, i), [Math.min(8, -k.r[0] * 0.9), 0, -k.r[2]], k.e]) },
        };
    };
    const tail = (L, turns, lean = () => [0, 0, 0]) => s.flow(s.names('tail', 4), -1, TAIL, L, t => TAIL.map(([r, a], i) => [r + (4 + i * 3) * Math.sin(2 * Math.PI * (turns * t / L - i * 0.17)), a + (6 + i * 9) * Math.cos(2 * Math.PI * (turns * t / L - i * 0.21))]), { turns, base: lean });
    const loose = (L, turns, a = 1) => {
        const out = {};
        [1, 2, 3].forEach((k, i) => { out[`skirt_${k}`] = { rotation: wave(L, [4 * a, 0, 2 * a], { phase: i * 0.21, turns }) }; out[`skirt_${k}_low`] = { rotation: wave(L, [7 * a, 0, 3 * a], { phase: i * 0.21 + 0.16, turns }) }; });
        [1, 2, 3, 4].forEach(k => { out[`tag_${k}`] = { rotation: wave(L, [5 * a, 0, 9 * a], { phase: k * 0.27, turns }) }; });
        [[1, 4], [2, 3]].forEach(([c, n]) => { for (let i = 1; i <= n; i++) out[`chain_${c}_${i}`] = { rotation: wave(L, [4 * a, 0, 5 * a], { phase: c * 0.4 + i * 0.1, turns }) }; });
        [1, 2, 3].forEach(i => { out[`plume_${i}`] = { rotation: wave(L, [6 + i * 3, 0, 7 + i * 4], { phase: i * 0.19, turns: Math.max(2, turns) }) }; });
        for (const n of ['right', 'left']) out[`${n}_string`] = { rotation: wave(L, [6 * a, 0, 4 * a], { phase: n === 'left' ? 0.3 : 0, turns }) };
        return out;
    };
    const head = l => ({ head: { rotation: keys(...l) } });
    const visor = l => ({ visor: { rotation: keys(...l.map(([t, v, e]) => [t, v, 0, 0, e])) } });
    const size = (bone, l) => ({ [bone]: { scale: keys(...l.map(([t, v, e]) => [t, v, v, v, e])) } });
    const fingers = l => { const out = {}; for (let j = 1; j <= 4; j++) { out[`palm_finger_${j}`] = { rotation: keys(...l.map(([t, v, e]) => [t, v, v < 0 ? (2.5 - j) * -v * 0.2 : 0, 0, e])) }; out[`palm_finger_${j}_tip`] = { rotation: keys(...l.map(([t, v, e]) => [t, v * 1.2, 0, 0, e])) }; } out.palm_thumb = { rotation: keys(...l.map(([t, v, e]) => [t, v * 0.5, v * -0.5, 0, e])) }; return out; }; // + cierra
    // El golpe en la propia palma: k = 0 tocando, 1 arriba. La mano cede un poco cuando le dan.
    const tap = (k, dip = 0) => ({ R: [HOLD.R[0], 63.8 - dip + 3.8 * k, HOLD.R[2]], H: [25 * k, -88], L: [HOLD.L[0], HOLD.L[1] - dip, HOLD.L[2]] });

    { // En reposo: el martillo no para. Cuatro golpes, y ninguno donde tocaría
        const L = 5, hits = [0.7, 1.3, 2.9, 4.1], list = [{ t: 0, ...tap(1) }], sway = t => ({ r: [2 * Math.sin(2 * Math.PI * t / L), 3 * Math.sin(2 * Math.PI * t / L + 1) - 3 * Math.sin(1), 0], p: [0, 1.6 * Math.sin(4 * Math.PI * t / L), 0] });
        const put = (t, k, e, dip) => list.push({ t: R3(t), e, ...tap(k, dip), ...sway(t) });
        put(0.45, 1.12, E);
        hits.forEach((h, i) => {
            const next = hits[i + 1] || L;
            put(h, 0, IN, 0.6); put(h + 0.09, 0.12, OUT, 2.2); put(h + 0.24, 0.25, E);
            if (hits[i + 1]) { put(h + (next - h) * 0.62, 0.8 + 0.2 * (i % 2), E); put(next - 0.2, 0.9 + 0.2 * (i % 2), E); }
        });
        list.push({ t: L, e: E, ...tap(1), ...sway(L) }); list[list.length - 1].r = [0, 0, 0]; list[list.length - 1].p = [0, 0, 0];
        const beat = (low, high) => [[0, low], ...hits.flatMap(h => [[R3(h - 0.02), low], [R3(h + 0.05), high, OUT], [R3(h + 0.4), low, E]]), [L, low]];
        add('idle', L, true, act(list), tail(L, 2), loose(L, 2), head([[0, 0, 0, 0], [0.7, -10, 6, 0, E], [1.3, -12, 6, 4, E], [2.1, -2, -10, 0, E], [2.9, -10, 8, -3, E], [4.1, -11, 6, 2, E], [L, 0, 0, 0, E]]),
            visor([[0, 0], ...hits.flatMap(h => [[h, 0], [R3(h + 0.06), -4, OUT], [R3(h + 0.25), 0, E]]), [L, 0]]), size('heart', beat(1, 1.18)), size('ember', beat(1, 1.35)), size('brand', beat(0.6, 1.2)), fingers([[0, 0], ...hits.flatMap(h => [[h, 0], [R3(h + 0.08), 12, OUT], [R3(h + 0.35), 0, E]]), [L, 0]]));
    }
    { // Los tres martillazos: uno, otro cruzado y el tercero, el ancho, con las dos manos
        const L = 3.9, at = [-22, 62, 4], low = -28;
        add('attack', L, false, act([{ t: 0 }, { t: 0.55, e: E, r: [8, -26, 0], p: [0, 4, 3], R: [29, 96, 6], H: [112, -10], L: [-17, 68, -28], P: [16, 6, 0] }, { t: 1.12, e: E, r: [12, -30, 0], p: [0, 6, 4], R: [28, 99, 10], H: [128, -6], L: [-16, 70, -29] },
            { t: 1.4, e: IN, r: [-36, 14, 0], p: [0, -13, -5], R: [17, 31, -39], H: [low, 0], L: at, P: [-30, -30, 0] }, { t: 1.5, r: [-34, 13, 0], p: [0, -12, -5], R: [17, 32, -39] }, { t: 1.8, e: OUT, r: [4, -16, 0], p: [0, 2, 1], R: [27, 95, -4], H: [110, 0], L: [-20, 66, -12] },
            { t: 1.88, r: [5, -17, 0] }, { t: 2.1, e: IN, r: [-36, -4, 0], p: [0, -13, -5], R: [9, 31, -39], H: [low, -20], L: at }, { t: 2.18, r: [-35, -4, 0], p: [0, -12, -5], R: [9, 32, -39] },
            { t: 2.52, e: OUT, r: [16, 0, 0], p: [0, 10, 5], R: [12, 108, 8], H: [122, -12], L: [3, 101, 6], P: [60, 40, 0] }, { t: 2.62, r: [18, 0, 0], p: [0, 11, 5] }, { t: 2.8, e: IN, r: [-44, 0, 0], p: [0, -16, -7], R: [8, 31.5, -42], H: [low, -8], L: [-2, 34, -36], P: [-40, 50, 0] },
            { t: 3.15, r: [-42, 0, 0], p: [0, -15, -7] }, { t: L, e: E, r: [0, 0, 0], p: [0, 0, 0], ...HOLD }]),
            tail(L, 2), loose(L, 4, 1.6), head([[0, 0, 0, 0], [0.55, -6, 24, 0, E], [1.12, -8, 28, 0], [1.4, 24, -10, 0, IN], [1.8, 0, 12, 0, OUT], [2.1, 24, 6, 0, IN], [2.6, -10, 0, 0, E], [2.8, 28, 0, 0, IN], [3.15, 26, 0, 0], [L, 0, 0, 0, E]]),
            visor([[0, 0], [1.4, 0], [1.46, 14, OUT], [1.7, 0, E], [2.1, 0], [2.16, 14, OUT], [2.4, 0, E], [2.8, 0], [2.87, 26, OUT], [3.2, 0, E], [L, 0]]), size('heart', [[0, 1], [1.1, 1.3, E], [1.45, 0.9, OUT], [2.6, 1.6, E], [2.85, 0.9, OUT], [L, 1, E]]), size('ember', [[0, 1], [1.1, 1.5, E], [2.6, 1.8, E], [L, 1, E]]), size('brand', [[0, 0.6], [L, 0.6]]),
            fingers([[0, 0], [0.55, -10, E], [1.4, 30, IN], [2.3, 30], [2.55, 50, E], [3.2, 50], [L, 0, E]]));
    }
    { // Los radios: coge vuelo, da una vuelta entera con el martillo por fuera y lo planta
        const L = 3, spun = { r: [-6, 24, 8], p: [0, 2, 0], R: [40, 58, -16], H: [-4, 84], L: [-34, 70, 4], P: [10, -70, 0] };
        add('cast', L, false, act([{ t: 0 }, { t: 0.6, e: E, r: [-4, -24, 6], p: [0, -4, 0], R: [42, 58, -4], H: [-8, 104], L: [-20, 62, -26], P: [10, 20, 0] }, { t: 0.95, e: E, ...spun }, { t: 1.38, ...spun },
            { t: 1.54, e: OUT, r: [12, 0, 0], p: [0, 8, 3], R: [24, 100, 0], H: [112, 0], L: [-16, 84, -14], P: [50, 30, 0] }, { t: 1.7, e: IN, r: [-42, 0, 0], p: [0, -15, -6], R: [13, 31.5, -41], H: [-28, -4], L: [-22, 60, 4], P: [-30, -30, 0] }, { t: 2.15, r: [-40, 0, 0], p: [0, -14, -6] }, { t: L, e: E, r: [0, 0, 0], p: [0, 0, 0], ...HOLD }]),
            { spin: { rotation: keys([0, 0, 0, 0], [0.6, 0, -30, 0, E], [1.54, 0, 345, 0, 'easeInQuad'], [1.7, 0, 360, 0, OUT], [1.701, 0, 0, 0], [L, 0, 0, 0]) } }, tail(L, 3), loose(L, 4, 2), head([[0, 0, 0, 0], [0.6, 0, 26, 0, E], [1, 0, -14, 0, E], [1.54, -8, 0, 0, E], [1.7, 28, 0, 0, IN], [2.15, 26, 0, 0], [L, 0, 0, 0, E]]),
            visor([[0, 0], [1.7, 0], [1.77, 22, OUT], [2.1, 0, E], [L, 0]]), size('heart', [[0, 1], [1.5, 1.6, E], [1.75, 0.9, OUT], [L, 1, E]]), size('ember', [[0, 1], [1.5, 1.7, E], [L, 1, E]]), size('brand', [[0, 0.6], [L, 0.6]]), fingers([[0, 0], [0.9, -14, E], [1.7, 30, IN], [2.2, 30], [L, 0, E]]));
    }
    { // Tizna: baja el martillo, levanta la careta —no hay nadie— y te pone la palma delante. Cuando cierra la mano, la postura que llevabas ya no vale
        const L = 3.4, H = 2.6, down = { R: [32, 46, -8], H: [-62, 10] };
        add('brand', L, false, act([{ t: 0 }, { t: 0.6, e: E, r: [6, 16, 0], p: [0, 3, 2], ...down, L: [-19, 70, -14], P: [66, 6, 170] }, { t: 0.95, e: OUT, r: [-12, 14, 0], p: [0, 0, -4], L: [-10, 74, -34], P: [74, 0, 178] }, { t: 1.8, e: E, r: [-14, 14, 1], p: [0, 1, -5], L: [-9, 75, -35] },
            { t: 2.45, e: E, r: [-15, 14, 0], p: [0, 0, -6], L: [-9, 76, -36] }, { t: H, e: IN, r: [-2, 4, 0], p: [0, 0, 0], L: [-14, 66, -25], P: [50, 14, 172] }, { t: 2.85, L: [-14, 65, -25] }, { t: L, e: E, r: [0, 0, 0], p: [0, 0, 0], ...HOLD }]),
            tail(L, 2), loose(L, 3, 1.2), head([[0, 0, 0, 0], [0.4, 10, 0, 0, E], [0.7, -4, -10, 0, OUT], [1.6, 0, -12, 6, E], [2.45, -2, -12, -4, E], [H, 12, -4, 0, IN], [L, 0, 0, 0, E]]), visor([[0, 0], [0.35, -5, E], [0.7, 104, OUT], [0.85, 96, E], [2.45, 100], [H, -4, IN], [2.72, 3, OUT], [2.85, 0, E], [L, 0]]),
            size('heart', [[0, 1], [0.8, 1.3, E], [2.45, 1.7, E], [H, 0.9, IN], [L, 1, E]]), size('ember', [[0, 1], [0.7, 1.9, OUT], [1.3, 1.6, E], [1.9, 2.1, E], [2.45, 2.4, E], [H, 1, IN], [L, 1]]), size('brand', [[0, 0.6], [0.9, 1.2, OUT], [1.4, 1, E], [1.9, 1.3, E], [2.45, 1.5, E], [H, 0.5, IN], [L, 0.6, E]]),
            fingers([[0, 0], [0.6, 20, E], [0.95, -26, OUT], [1.8, -20, E], [2.45, -30, E], [H, 72, IN], [2.9, 72], [L, 0, E]]));
    }
    { // A mitad de camino: se encoge sobre el martillo y revienta hacia arriba con los brazos abiertos y la careta levantada
        const L = 2.8, up = { r: [20, 0, 0], p: [0, 10, 0], R: [36, 104, 0], H: [84, 30], L: [-36, 100, -4], P: [60, -34, 170] };
        add('phase2', L, false, act([{ t: 0 }, { t: 0.62, e: E, r: [-28, 0, 0], p: [0, -9, 0], R: [22, 52, -30], H: [-16, -70], L: [-14, 46, -26], P: [0, 40, 0] }, { t: 0.86, e: OUT, ...up }, { t: 1.15, e: E, r: [16, 5, 3], p: [0, 8, 0] }, { t: 1.45, e: E, r: [19, -5, -3], p: [0, 10, 0] }, { t: 1.8, e: E, r: [14, 0, 0], p: [0, 7, 0] }, { t: L, e: E, r: [0, 0, 0], p: [0, 0, 0], ...HOLD }]),
            tail(L, 3), loose(L, 4, 2.2), head([[0, 0, 0, 0], [0.62, -16, 0, 0, E], [0.86, 24, 0, 0, OUT], [1.2, 20, 8, 0, E], [1.5, 22, -8, 0, E], [1.8, 18, 0, 0, E], [L, 0, 0, 0, E]]), visor([[0, 0], [0.62, -6, E], [0.84, 112, OUT], [1.8, 104], [2.05, 0, IN], [2.12, 8, OUT], [2.25, 0, E], [L, 0]]),
            size('heart', [[0, 1], [0.62, 0.7, E], [0.86, 2, OUT], [1.8, 1.8], [L, 1, E]]), size('ember', [[0, 1], [0.62, 0.7, E], [0.86, 2.8, OUT], [1.2, 2.2, E], [1.6, 2.7, E], [2.05, 1.2, IN], [L, 1]]), size('brand', [[0, 0.6], [0.86, 1.5, OUT], [1.8, 1.4], [L, 0.6, E]]), fingers([[0, 0], [0.62, 40, E], [0.86, -28, OUT], [1.8, -24], [L, 0, E]]));
    }
    { // Para. Un golpe más, otro que levanta y no llega a dar, y planta el martillo en el suelo y se apoya en él. Se apaga
        const L = 4, rest = { r: [-22, 0, 0], p: [0, -12, 0], R: [4, 42, -30], H: [-86, 0], L: [-7, 50, -26], P: [-16, 62, 0] };
        add('death', L, 'hold', act([{ t: 0 }, { t: 0.4, e: IN, ...tap(0, 0.6) }, { t: 0.5, e: OUT, ...tap(0.12, 2) }, { t: 1.1, e: E, ...tap(0.9), r: [3, 0, 0], p: [0, 1, 0] }, { t: 1.7, ...tap(0.85) }, { t: 2.6, e: E, ...rest }, { t: 3.3, e: E, r: [-27, 0, 0], p: [0, -14, 0] }, { t: L, r: [-27, 0, 0], p: [0, -14, 0] }]),
            tail(L, 1), loose(L, 1, 0.7), head([[0, 0, 0, 0], [0.4, -10, 6, 0, E], [1.1, 2, 0, 0, E], [1.7, 6, 0, 8, E], [2.6, 4, 0, 4, E], [3.4, -26, 0, 0, E], [L, -26, 0, 0]]), visor([[0, 0], [2.6, 0], [3.1, 14, E], [3.45, -3, IN], [3.6, 0, E], [L, 0]]),
            size('heart', [[0, 1], [0.45, 1.2, OUT], [1.7, 0.9, E], [3.4, 0.3, E], [L, 0.3]]), size('ember', [[0, 1], [1.7, 0.9, E], [3.4, 0.3, E], [L, 0.3]]), size('brand', [[0, 0.6], [0.45, 1.1, OUT], [1.7, 0.4, E], [L, 0.2, E]]), fingers([[0, 0], [1.7, 0], [2.6, 34, E], [L, 34]]));
    }
};
