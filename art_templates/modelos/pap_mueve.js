// Cómo se mueve Pap: el montón apenas respira, y todo lo demás no para de tocar. Los bigotes tantean el aire, los ojos parpadean por parejas y cada uno a lo suyo, y por los
// hilos baja un bulto detrás de otro, de las cabezas a la rendija. Los suyos duermen y sonríen. Nunca se enfada: cuando pega, es para que te estés quieto.
// Los tiempos son de BreathEncounter: 1,3 s lo que cae bajo tus pies (26 tics) y 2,4 s el abrazo (48), que es cuando tienes que tener puesto el Ken.
'use strict';
const c = require('./curvas');
module.exports = (m, { right, left, HOLD, FEEL, WAVE, K, reach, TIE, string, HEADS, EYES, DOLLS }) => {
    const R3 = v => Math.round(v * 1000) / 1000, E = 'easeInOutSine', IN = 'easeInQuad', OUT = 'easeOutQuad', TAU = Math.PI * 2;
    const ease = { [E]: u => (1 - Math.cos(Math.PI * u)) / 2, [IN]: u => u * u, [OUT]: u => u * (2 - u) };
    const add = (name, length, loop, ...parts) => { const bones = {}; for (const p of parts) for (const b in p) bones[b] = { ...bones[b], ...p[b] }; m.animations[name] = { length, loop, bones: c.slim(bones) }; };
    const mix = (a, b, u) => Array.isArray(a) ? a.map((v, i) => mix(v, b[i], u)) : a + (b - a) * u;
    const at = (l, t) => { const i = l.findIndex(k => k[0] >= t - 1e-6); if (i < 0) return l[l.length - 1][1]; if (!i) return l[0][1]; const [a, b] = [l[i - 1], l[i]]; return mix(a[1], b[1], (ease[b[2]] || (v => v))((t - a[0]) / (b[0] - a[0]))); };
    const times = (L, step, own) => { const all = [...new Set([0, L, ...own])].filter(t => t <= L).sort((a, b) => a - b), out = []; all.forEach((t, i) => { if (i) { const a = all[i - 1], n = Math.max(1, Math.round((t - a) / step)); for (let k = 1; k < n; k++) out.push(R3(a + (t - a) * k / n)); } out.push(t); }); return out; };

    // ── La tapa (+ se abre) y el montón (respira) ────────────────────────────
    const lid = l => ({ lid: { rotation: l.map(([t, x, z, e]) => [t, [x, 0, z || 0], e]) } });
    const breath = (L, turns, a = 1) => ({ base: { scale: Array.from({ length: 8 * turns + 1 }, (_, i) => { const w = Math.sin(TAU * (i % 8) / 8) * a; return [R3(L * i / (8 * turns)), [R3(1 + 0.012 * w), R3(1 + 0.004 * w), R3(1 + 0.012 * w)]]; }) } });
    // ── Los ojos, por parejas: 1 abiertos, 0 cerrados. Los de dentro, solo si se le pide ─
    const eyes = (L, f) => Object.fromEntries(EYES.map((_, i) => [`eyes_${i + 1}`, { scale: f(i).map(([t, v, e]) => [R3(Math.min(L, t)), [R3(Math.max(0.001, v > 1 ? v : 0.4 + 0.6 * v)), R3(Math.max(0.001, v)), 1], e]) }]));
    const all = l => i => i < 9 ? l : [[0, 0], [l[l.length - 1][0], 0]];
    // ── Los bigotes: por dónde pasan. Además, se les va un poco la punta, siempre ─
    const feelers = (L, f, { stir = 1, turns = 1, step = 0.16 } = {}) => Object.assign({}, ...FEEL.names.map((names, i) => {
        const l = f(i), rest = { dirs: reach(i, WAVE(i)) };
        return c.poses(names, rest, times(L, step, l.map(k => k[0])).map(t => {
            const pts = at(l, t).map((p, j) => { const a = TAU * (turns * t / L + i * 0.27 - j * 0.16), q = stir * (j + 1) * 0.9; return [p[0] + q * (Math.sin(a) - Math.sin(TAU * (i * 0.27 - j * 0.16))), p[1] + q * 0.8 * (Math.cos(a) - Math.cos(TAU * (i * 0.27 - j * 0.16))), p[2] + q * 0.5 * (Math.sin(a + 1) - Math.sin(TAU * (i * 0.27 - j * 0.16) + 1))]; });
            return [t, { dirs: reach(i, pts) }];
        }));
    }));
    const side = (i, a, b) => (i < 2 ? a : b).map(([x, y, z]) => [K(i) * x, y, z]);
    // ── Los hilos y los suyos. pull: lo que tira de cada cabeza (sube y se acerca) ─
    const RAD = Math.PI / 180, SIP = 0.001;
    const turnOf = i => DOLLS[i][2] * RAD, headAt = (i, lift) => { // la cabeza, al levantar el pecho esos grados
        const [x, z] = DOLLS[i], a = lift * RAD, p = [0, 2.4, 8], y = 1 + p[1] * Math.cos(a) + p[2] * Math.sin(a), d = p[2] * Math.cos(a) - p[1] * Math.sin(a);
        return [x + Math.sin(turnOf(i)) * d, y, z + Math.cos(turnOf(i)) * d];
    };
    const ties = (L, f, { sway = 1, turns = 1, step = 0.16, gulp = 2 } = {}) => {
        const o = {};
        DOLLS.forEach((d, i) => {
            const l = f(i), own = times(L, step, l.map(k => k[0]));
            Object.assign(o, c.poses(TIE.names[i], { dirs: string(i) }, own.map(t => [t, { dirs: string(i, headAt(i, at(l, t)), sway * 2 * Math.sin(TAU * (turns * t / L) + 0) * (i % 2 ? 1 : -1)) }])));
            o[`doll_${i + 1}_up`] = { rotation: own.map(t => [t, [R3(-at(l, t)), 0, 0]]) };
            TIE.names[i].forEach((b, k) => { // el bulto sube por el hilo, de la cabeza a la rendija
                const n = Math.round(L * 10); o[b + '_sip'] = { scale: Array.from({ length: n + 1 }, (_, q) => { const u = (((gulp * q / n + i * 0.37 + k / TIE.n) % 1) + 1) % 1, v = gulp ? Math.max(0, 1 - Math.abs(u - 0.5) * 7) : 0; return [R3(L * q / n), Array(3).fill(R3(Math.max(SIP, v)))]; }) };
            });
        });
        return o;
    };
    // ── Los brazos: dónde está cada mano y cuánto cierran los dedos ──────────
    const flip = v => [-v[0], v[1], v[2]], REST = { R: HOLD.R, H: HOLD.H, L: HOLD.L, K: HOLD.K, f: 0 };
    const arms = (L, list) => {
        const full = []; let was = REST;
        for (const k of list) { was = { ...(k.rest ? REST : was), e: undefined, ...k, ...(k.both ? { L: flip(k.R), K: [k.H[0], -k.H[1], -(k.H[2] || 0)] } : {}) }; full.push(was); }
        const o = { ...right.poses(right.aim(HOLD.R, HOLD.H), full.map(k => [k.t, k.R, k.H, k.e])), ...left.poses(left.aim(HOLD.L, HOLD.K), full.map(k => [k.t, k.L, k.K, k.e])) };
        for (const n of ['right', 'left']) for (let j = 0; j < 4; j++) {
            const mine = k => n === 'left' && k.g !== undefined ? k.g : k.f, of = k => mine(k) + (mine(k) ? 0 : 3 * Math.sin(j * 1.4 + TAU * 2 * k.t / L) - 3 * Math.sin(j * 1.4)), w = n === 'right' ? 1 : -1;
            o[`${n}_finger_${j + 1}`] = { rotation: full.map(k => [k.t, [R3(-of(k)), R3(mine(k) < 0 ? (j - 1.5) * mine(k) * 0.5 * w : 0), 0], k.e]) };
            o[`${n}_finger_${j + 1}_tip`] = { rotation: full.map(k => [k.t, [R3(-of(k) * 1.2), 0, 0], k.e]) };
        }
        return o;
    };
    const stalks = (L, turns, a = 1) => Object.fromEntries([1, 2, 3, 4].map(i => [`flower_${i}`, { rotation: Array.from({ length: 6 * turns + 1 }, (_, q) => { const w = TAU * (q % 6) / 6 + i; return [R3(L * q / (6 * turns)), [R3(5 * a * (Math.sin(w) - Math.sin(i))), 0, R3(4 * a * (Math.cos(w) - Math.cos(i)))]]; }) }]));

    // ── Las orejas: + las levanta. La punta llega siempre un poco tarde ───────
    const ears = (L, l, twitch = []) => {
        const own = times(L, 0.12, [...l.map(k => k[0]), ...twitch.flatMap(t => [t, t + 0.08, t + 0.18])]), jerk = (t, k) => twitch.reduce((s, w, i) => s + (i % 2 === k && t > w && t < w + 0.18 ? 9 : 0), 0), o = {};
        [['right', 1, 0], ['left', -1, 1]].forEach(([n, d, k]) => {
            o[n + '_ear'] = { rotation: own.map(t => [t, [0, 0, R3(d * (at(l, t) + jerk(t, k)))]]) };
            o[n + '_ear_tip'] = { rotation: own.map(t => { const end = Math.min(1, t / 0.3, (L - t) / 0.3), late = at(l, Math.max(0, t - 0.16)); return [t, [0, 0, R3(d * ((at(l, t) > 0 ? 0.9 * late : -0.2 * late) + (late - at(l, t)) * 1.1 * end + jerk(t - 0.05, k) * end))]]; }) };
        });
        return o;
    };

    { // En reposo: respira, tantea y les acaricia la cabeza con un dedo, primero a unos y después a otros
        const L = 6.4;
        add('idle', L, true, ears(L, [[0, 0], [1.6, 4, E], [3.2, 0, E], [4.8, 4, E], [L, 0, E]], [1.1, 1.36, 4.2]), lid([[0, 0], [1.6, 1.6, 0.4, E], [3.2, 0, 0, E], [4.8, 1.6, -0.4, E], [L, 0, 0, E]]), breath(L, 2), stalks(L, 2),
            feelers(L, i => [[0, WAVE(i)], [1.8, WAVE(i).map(([x, y, z], j) => [x + K(i) * j * 2, y - j * 3, z - j]), E], [3.6, WAVE(i).map(([x, y, z], j) => [x - K(i) * j * 1.5, y + j * 2, z + j]), E], [L, WAVE(i), E]], { stir: 1.6, turns: 2, step: 0.32 }),
            ties(L, i => [[0, 0], [1 + i * 0.5, 0], [1.6 + i * 0.5, 7, E], [2.6 + i * 0.5, 0, E], [L, 0]], { turns: 2, step: 0.32, gulp: 4 }),
            eyes(L, i => { if (i > 8) return [[0, 0], [L, 0]]; const t = 0.6 + (i * 1.7) % 5; return [[0, 1], [t, 1], [t + 0.1, 0], [t + 0.24, 1], [L, 1]]; }),
            arms(L, [{ t: 0 }, { t: 1, e: E, R: [18, 16, -38], H: [-10, -40] }, { t: 1.5, e: E, R: [16.6, 15.5, -37], f: 14, g: 0 }, { t: 2, e: E, R: [18, 16, -38], f: 4 }, { t: 2.8, e: E, rest: true }, { t: 3.8, e: E, L: [-24, 16, -36], K: [-10, 34] }, { t: 4.3, e: E, L: [-22, 15.5, -35], g: 14 }, { t: 4.8, e: E, L: [-24, 16, -36], g: 4 }, { t: 5.6, e: E, rest: true }, { t: L, rest: true }]));
    }
    { // Lo que cae bajo tus pies (26 tics): los cuatro bigotes se encogen para atrás y bajan como látigos
        const L = 1.9, H = 1.3, up = i => side(i, [[13, 52, 4], [18, 74, 10], [22, 88, 0], [22, 84, -12]], [[36, 50, 10], [52, 66, 16], [58, 80, 6], [56, 78, -8]]), hit = i => side(i, [[12, 32, -12], [13, 22, -34], [13, 5, -52], [13, 2, -58]], [[36, 30, -4], [46, 20, -24], [48, 5, -40], [48, 2, -46]]);
        add('attack', L, false, ears(L, [[0, 0], [1.05, 16, E], [H, -14, IN], [1.6, 3, OUT], [L, 0, E]]), lid([[0, 0], [1.05, 7, 0, E], [H, -2.5, 0, IN], [1.5, 0.8, 0, OUT], [L, 0, 0, E]]), breath(L, 1), stalks(L, 1, 2),
            feelers(L, i => [[0, WAVE(i)], [0.9, up(i), E], [1.08, up(i).map(([x, y, z], j) => [x, y + 1, z + j * 1.5]), E], [H, hit(i), IN], [1.45, hit(i)], [L, WAVE(i), E]], { step: 0.07, stir: 0.4 }),
            ties(L, i => [[0, 0], [1.05, 4, E], [H, 10, IN], [1.55, 2, OUT], [L, 0, E]], { step: 0.12, gulp: 1 }), eyes(L, all([[0, 1], [1, 1.35, E], [H, 0.35, IN], [1.6, 1, E], [L, 1]])),
            arms(L, [{ t: 0 }, { t: 1, e: E, R: [23, 8, -42], H: [-4, -50], L: [-26, 8, -41], K: [-4, 46], f: -6 }, { t: H, e: IN, R: [17, 9.5, -41], H: [-6, -70], L: [-20, 9.5, -40], K: [-6, 66], f: 12 }, { t: L, e: E, rest: true }]));
    }
    { // Tira de ti: alarga las manos, clava los dedos y te arrima. Dos veces
        const L = 3, far = { R: [30, 6, -60], H: [-4, 8], both: true, f: -14 }, near = { R: [17, 13.5, -40], H: [0, 4], both: true, f: 34 };
        const go = i => side(i, [[14, 38, -12], [18, 34, -38], [18, 22, -58], [18, 14, -62]], [[38, 34, -6], [54, 32, -26], [58, 20, -46], [56, 12, -52]]), come = i => side(i, [[13, 36, -4], [18, 40, -22], [12, 30, -36], [6, 20, -34]], [[38, 38, 2], [50, 38, -12], [44, 24, -28], [34, 16, -32]]);
        add('cast', L, false, ears(L, [[0, 0], [0.5, 18, E], [1.3, 6, E], [1.75, 18, E], [2.4, 6, E], [L, 0, E]]), lid([[0, 0], [0.5, 6, 0, E], [1.3, 13, 1, E], [1.7, 9, 0, E], [2.4, 13, -1, E], [L, 0, 0, E]]), breath(L, 2, 1.6), stalks(L, 2, 1.6),
            feelers(L, i => [[0, WAVE(i)], [0.6, go(i), E], [1.3, come(i), E], [1.75, go(i), E], [2.4, come(i), E], [L, WAVE(i), E]], { step: 0.1, stir: 0.6 }),
            ties(L, i => [[0, 0], [0.6, 2, E], [1.2, 16, E], [1.75, 6, E], [2.4, 16, E], [L, 0, E]], { gulp: 4, step: 0.12 }), eyes(L, i => i < 9 ? [[0, 1], [0.5, 1.4, E], [2.4, 1.4], [L, 1, E]] : [[0, 0], [0.5, 0], [1.1, 1, E], [2.4, 1], [2.8, 0, E], [L, 0]]),
            arms(L, [{ t: 0 }, { t: 0.55, e: E, ...far }, { t: 0.72, e: IN, ...far, R: [30, 11.5, -59], f: 20 }, { t: 1.3, e: E, ...near }, { t: 1.7, e: E, ...far }, { t: 1.87, e: IN, ...far, R: [30, 11.5, -59], f: 20 }, { t: 2.4, e: E, ...near }, { t: L, e: E, rest: true }]));
    }
    { // El abrazo (48 tics): abre los brazos de par en par, te los enseña, y los cierra. No aprieta: arropa
        const L = 3.4, H = 2.4, open = { R: [60, 44, -34], H: [20, 14], both: true, f: -16 }, shut = { R: [9, 17, -36], H: [2, -62], L: [-9, 24, -34], K: [2, 62], f: 26 };
        const fan = i => side(i, [[16, 48, 2], [30, 68, -4], [40, 78, -16], [44, 74, -26]], [[42, 42, 6], [66, 50, 2], [80, 50, -8], [86, 42, -16]]), wrap = i => side(i, [[14, 42, -8], [18, 46, -28], [6, 36, -44], [-8, 26, -42]], [[38, 32, -6], [42, 26, -30], [24, 20, -46], [6, 16, -46]]);
        add('hug', L, false, ears(L, [[0, 0], [0.75, 24, E], [2, 28, E], [H, -10, IN], [2.8, -12, E], [L, 0, E]], [1.2, 1.5]), lid([[0, 0], [0.7, 10, 0, E], [2, 13, 0, E], [H, -1.5, 0, IN], [2.8, 0.5, 0, E], [L, 0, 0, E]]), breath(L, 1, 2), stalks(L, 2, 1.5),
            feelers(L, i => [[0, WAVE(i)], [0.75, fan(i), E], [2, fan(i).map(([x, y, z], j) => [x + K(i) * j, y + j, z + j]), E], [H, wrap(i), IN], [2.75, wrap(i), E], [L, WAVE(i), E]], { step: 0.09, stir: 0.7, turns: 2 }),
            ties(L, i => [[0, 0], [0.8, 14, E], [2, 18, E], [H, 4, IN], [L, 0, E]], { gulp: 3, step: 0.12 }), eyes(L, i => i < 9 ? [[0, 1], [0.7, 1.45, E], [2.05, 1.45], [H, 0.12, IN], [2.9, 0.12], [L, 1, E]] : [[0, 0], [0.7, 1, E], [2.05, 1], [H, 0, IN], [L, 0]]),
            arms(L, [{ t: 0 }, { t: 0.75, e: E, ...open }, { t: 1.4, e: E, ...open, R: [62, 47, -31], H: [24, 18] }, { t: 2, e: E, ...open, R: [64, 48, -28], H: [26, 22], f: -20 }, { t: H, e: IN, ...shut }, { t: 2.62, e: OUT, ...shut, R: [8, 16, -34], L: [-8, 23, -32], f: 34 }, { t: 2.85, ...shut, R: [8, 16, -34], L: [-8, 23, -32], f: 34 }, { t: L, e: E, rest: true }]));
    }
    { // Segunda fase (30 tics): se abre de verdad, y resulta que hay muchos más ojos
        const L = 2.6, H = 1.5, low = i => side(i, [[14, 34, -6], [18, 32, -22], [15, 22, -34], [12, 14, -36]], [[36, 32, 2], [48, 30, -10], [48, 18, -22], [44, 12, -26]]), fan = i => side(i, [[15, 54, 0], [24, 80, 0], [32, 98, -10], [34, 100, -20]], [[42, 48, 8], [66, 64, 8], [82, 72, -2], [88, 68, -10]]);
        add('phase2', L, false, ears(L, [[0, 0], [1.2, -14, E], [H, 40, IN], [1.75, 32, OUT], [2.1, 34, E], [L, 0, E]]), lid([[0, 0], [0.8, -3, 0, E], [1.2, -3.5, 0, E], [H, 27, 0, IN], [1.7, 24, 2, OUT], [1.9, 27, -2, E], [2.1, 24, 1, E], [L, 0, 0, E]]), breath(L, 1, 2), stalks(L, 2, 2.4),
            feelers(L, i => [[0, WAVE(i)], [1.1, low(i), E], [H, fan(i), IN], [2.1, fan(i), E], [L, WAVE(i), E]], { step: 0.07, turns: 3 }),
            ties(L, i => [[0, 0], [1.1, 3, E], [H, 34, IN], [2.1, 30, E], [L, 0, E]], { gulp: 5, step: 0.09 }), eyes(L, i => i < 9 ? [[0, 1], [0.9, 0.1, E], [1.25, 0.1], [H, 1.7, IN], [2.1, 1.5], [L, 1, E]] : [[0, 0], [1.3, 0], [H + i * 0.02, 1.7, IN], [2.1, 1.5], [2.4, 0, E], [L, 0]]),
            arms(L, [{ t: 0 }, { t: 1.1, e: E, R: [14, 11.5, -36], H: [-6, -74], L: [-17, 11.5, -35], K: [-6, 70], f: 18 }, { t: H, e: IN, R: [52, 6, -40], H: [-8, 10], both: true, f: -18 }, { t: 2.1, e: E, R: [50, 6, -39], H: [-8, 6], both: true, f: -12 }, { t: L, e: E, rest: true }]));
    }
    { // Los suelta: abre las manos, se le van cerrando los ojos por parejas y los hilos caen flojos. Los suyos siguen durmiendo, pero ya por su cuenta
        const L = 3.6, limp = i => side(i, [[13, 25, -4], [15, 8, -14], [20, 1.6, -30], [22, 1.6, -42]], [[34, 24, 0], [42, 8, -8], [54, 1.6, -18], [60, 1.6, -26]]), n = TIE.n;
        const tired = i => side(i, [[13, 36, -6], [16, 38, -24], [18, 22, -38], [18, 10, -42]], [[36, 34, 2], [50, 36, -10], [56, 20, -24], [56, 10, -28]]);
        const slack = i => { const [x, y, z] = TIE.from[i], k = Math.sign(DOLLS[i][0]); return [[x, y, z], [x * 1.02, 21, 6], [x * 1.05 + k, 12, 0.5], [x * 1.08 + k * 2, 1.4, -2], [x * 1.1 + k * 7, 0.8, -6], [x * 1.1 + k * 14, 0.8, -7]]; };
        const loose = Object.assign({}, ...DOLLS.map((_, i) => { const t0 = 0.9 + i * 0.22, own = times(L, 0.12, [t0, t0 + 0.7]); return c.poses(TIE.names[i], { dirs: string(i) }, own.map(t => { const u = Math.max(0, Math.min(1, (t - t0) / 0.7)), a = string(i), b = c.follow(slack(i), n, TIE.len[i]), w = u * u; return [t, { dirs: a.map((d, k) => c.one(d.map((v, j) => v * (1 - w) + b[k][j] * w))) }]; })); }));
        add('death', L, 'hold', ears(L, [[0, 0], [0.6, 12, E], [2.2, 2, E], [3.1, -13, E], [L, -12, E]], [1.3]), lid([[0, 0], [0.6, 6, 0, E], [2.2, 1, 0, E], [3.1, -4.5, 0, E], [L, -4.2, 0, E]]), breath(L, 1, 1.5), stalks(L, 1, 1.5), feelers(L, i => [[0, WAVE(i)], [0.7, WAVE(i).map(([x, y, z], j) => [x, y + j, z]), E], [1.6, tired(i), E], [2.5 + (i % 3) * 0.2, limp(i), IN], [L, limp(i)]], { step: 0.1, stir: 0 }),
            loose, Object.fromEntries(DOLLS.map((_, i) => { const t = 0.9 + i * 0.22; return [`doll_${i + 1}_up`, { rotation: [[0, [0, 0, 0]], [t, [-14, 0, 0], E], [t + 0.35, [0, 0, 0], IN], [L, [0, 0, 0]]] }]; })), Object.fromEntries(TIE.names.flat().map(b => [b + '_sip', { scale: [[0, Array(3).fill(SIP)], [L, Array(3).fill(SIP)]] }])),
            eyes(L, i => i > 8 ? [[0, 0], [L, 0]] : i === 0 ? [[0, 1], [1.4, 0.7, E], [1.6, 1, E], [2.7, 0.3, E], [2.9, 0.6, E], [3.3, 0, E], [L, 0]] : [[0, 1], [0.7 + (i * 0.73) % 1.9, 1], [0.95 + (i * 0.73) % 1.9, 0, E], [L, 0]]),
            arms(L, [{ t: 0 }, { t: 0.7, e: E, R: [22, 11, -42], H: [-2, -46], L: [-25, 11, -41], K: [-2, 42], f: -8 }, { t: 2, e: E, R: [46, 8, -34], H: [-6, 18], both: true, f: -10 }, { t: 2.6, e: IN, R: [48, 4.4, -32], H: [-3, 24], both: true, f: 3 }, { t: L, R: [48, 4.4, -32], H: [-3, 24], both: true, f: 3 }]));
    }
};
