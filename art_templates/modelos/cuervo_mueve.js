// Cómo se mueve el cuervo (cuervo.js): seco y curioso. La cabeza no gira: salta de un sitio a otro y se queda, ladeada. Anda a saltitos y vuela con aletazos hondos; planeando, abre
// las plumas de la punta como dedos. Lo usan form_crow y la Bandada.
//
//     idle, hop, fly, glide     en bucle
//     flap 0,4 · land 0,5       de una vez: el aletazo sale de planear y vuelve a planear; al posarse acaba como empieza idle
//     caw 0,6                   de una vez y solo del cuello al pico: se puede poner encima de cualquiera de las otras
//
// hop avanza GAIT.hop bloques por vuelta, con el pájaro dibujado a la mitad. A otro paso, se acelera o se frena la animación y los pies no patinan.
'use strict';
const { wave } = require('./taller'), { both, keys, fan, ramp } = require('./gestos'), { at, thin } = require('./patas'), { wings } = require('./cuervo');
const R = v => Math.round(v * 100) / 100, DEG = 180 / Math.PI;
const GAIT = { hop: 1.73 };

module.exports = m => {
    const pivot = Object.fromEntries(m.bones.map(b => [b.name, b.pivot]));
    const join = (...l) => { const out = {}; for (const o of l) for (const b in o) out[b] = { ...out[b], ...o[b] }; return out; };
    // Un pájaro sencillo no tiene párpados ni barba: lo que mueva un hueso que no está, fuera.
    const add = (name, length, loop, ...bones) => { m.animations[name] = { length, loop, bones: Object.fromEntries(Object.entries(join(...bones)).filter(([b]) => pivot[b])) }; };
    const rot = (bone, ...l) => ({ [bone]: { rotation: keys(...l) } }), pos = (bone, ...l) => ({ [bone]: { position: keys(...l) } });

    // ── Las patas: se dice dónde está el pie y salen los giros ───────────────
    const two = (a, b) => [pivot[b][1] - pivot[a][1], pivot[b][2] - pivot[a][2]], dir = ([y, z]) => Math.atan2(z, y);
    const v1 = two('right_leg', 'right_shin'), v2 = two('right_shin', 'right_foot'), L1 = Math.hypot(...v1), L2 = Math.hypot(...v2), wrap = a => Math.atan2(Math.sin(a), Math.cos(a)) * DEG;
    // low: lo que baja el cuerpo; z: el pie, hacia atrás; y: lo que se levanta del suelo; toe: la punta, en grados
    const leg = (low, { y = 0, z = 0, toe = 0 }) => {
        const d = [pivot.right_foot[1] + y - pivot.right_leg[1] - low, pivot.right_foot[2] + z - pivot.right_leg[2]], far = Math.min((L1 + L2) * 0.999, Math.max(L2 - L1 + 0.5, Math.hypot(...d)));
        const line = dir(d), open = Math.acos((L1 * L1 + far * far - L2 * L2) / (2 * L1 * far)), a1 = line - open; // la rodilla de un pájaro, la que se ve, dobla hacia atrás
        const g1 = a1 - dir(v1), g2 = dir([far * Math.cos(line) - L1 * Math.cos(a1), far * Math.sin(line) - L1 * Math.sin(a1)]) - dir(v2);
        return [wrap(g1), wrap(g2 - g1), wrap(toe / DEG - g2)];
    };
    const feet = (length, root, where, step = 0.02) => Object.assign({}, ...['right', 'left'].map(side => {
        const out = [[], [], []], n = Math.round(length / step);
        for (let i = 0; i <= n; i++) { const t = R(length * i / n); leg(at(root, t)[1], where(t, side)).forEach((a, k) => out[k].push([t, [R(a), 0, 0], 'smooth'])); }
        return Object.fromEntries(['leg', 'shin', 'foot'].map((b, k) => [`${side}_${b}`, { rotation: thin(out[k]) }]));
    }));
    const TUCK = [-62, 28, -34], tucked = (L, amp = 3, turns = 1) => both({ right_leg: { rotation: wave(L, [amp, 0, 0], { turns, base: [TUCK[0], 0, 0] }) }, right_shin: { rotation: [[0, [TUCK[1], 0, 0]], [L, [TUCK[1], 0, 0]]] }, right_foot: { rotation: wave(L, [amp * 1.4, 0, 0], { turns, phase: 0.2, base: [TUCK[2], 0, 0] }) } });

    // ── De pie ───────────────────────────────────────────────────────────────
    const STAND = { body: 26, neck: -4, poll: -20, tail: -8 }, flat = (L, v) => ({ rotation: [[0, [v, 0, 0]], [L, [v, 0, 0]]] });
    // [segundo, x, y, z]: la cabeza salta ahí en siete centésimas. late y k: cuánto tarda y cuánto hace el que va detrás
    const snap = (L, list, k = [1, 1, 1], late = 0, base = 0) => {
        const out = [[0, [base, 0, 0]]];
        let was = [base, 0, 0];
        for (const [t, x, y, z] of list) { const to = [base + x * k[0], y * k[1], z * k[2]].map(R); out.push([R(t + late), was], [R(t + late + 0.07), to, 'easeOutQuad']); was = to; }
        out.push([L, was]);
        return { rotation: out };
    };
    const IN = [0, 0, 0], OUT = [1.2, 0, 0], lids = (L, ...when) => both({ right_lid: { position: [[0, IN], ...when.flatMap(t => [[t, IN], [R(t + 0.03), OUT], [R(t + 0.09), OUT], [R(t + 0.13), IN]]), [L, IN]] } });
    const puff = (...l) => ({ throat: { rotation: keys(...l.map(([t, k, e]) => [t, 17 * k, 0, 0, e])), scale: l.map(([t, k, e]) => [t, [1 + 0.24 * k, 1 + 0.1 * k, 1 + 0.06 * k], e]) } });

    {   // Mira a un lado, tuerce la cabeza, mira al otro, se agacha a ver algo del suelo y se sacude
        const L = 5.2, look = [[0.5, 2, 36, 0], [1.05, -4, 40, 24], [1.9, 2, -30, 0], [2.35, -6, -36, -26], [3.05, -30, 6, 0], [3.3, -34, 10, 14], [3.75, 0, 0, 0]];
        const root = keys([0, 0, 0, 0], [0.9, 0, -0.35, 0, 'easeInOutSine'], [1.8, 0, 0, 0, 'easeInOutSine'], [2.95, 0, -0.3, 0, 'easeInOutSine'], [3.12, 0, -1.5, 0, 'easeOutQuad'], [3.7, 0, -1.5, 0], [3.9, 0, 0, 0, 'easeInOutSine'], [4.3, 0, -0.5, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']);
        const shake = (amp, from) => [0, 1, 2, 3, 4, 5].map(i => [R(from + i * 0.07), (i % 2 ? -1 : 1) * amp * (1 - i / 6)]);
        add('idle', L, true, wings([[0, 0]]), { root: { position: root } }, feet(L, root, () => ({}), 0.05),
            rot('body', [0, 26, 0, 0], [0.56, 26, 0, 0], [0.8, 27, -5, 0, 'easeInOutSine'], [1.94, 27, -5, 0], [2.2, 27, 5, 0, 'easeInOutSine'], [2.95, 27, 5, 0], [3.14, 12, -2, 0, 'easeOutQuad'], [3.7, 12, -2, 0], [3.95, 28, 0, 0, 'easeInOutSine'], ...shake(7, 4.14).map(([t, a]) => [t, 30, 0, a]), [4.66, 27, 0, 0, 'easeInOutSine'], [L, 26, 0, 0, 'easeInOutSine']),
            { neck: snap(L, look, [0.35, 0.3, 0.1], 0.02, -4), poll: flat(L, STAND.poll) },
            { head: { rotation: [...snap(L, look, [0.75, 0.8, 1]).rotation.slice(0, -1), [4.14, [0, 0, 0]], ...shake(16, 4.2).map(([t, a]) => [t, [4, a * 0.6, a]]), [4.72, [0, 0, 0], 'easeInOutSine'], [L, [0, 0, 0]]] } },
            lids(L, 1.02, 1.88, 3.72, 4.3), puff([0, 0], [1, 0.14, 'easeInOutSine'], [2, 0, 'easeInOutSine'], [3.95, 0], [4.18, 1, 'easeOutQuad'], [4.6, 0.8], [5, 0, 'easeInOutSine'], [L, 0]),
            rot('jaw', [0, 0, 0, 0], [3.42, 0, 0, 0], [3.47, 14, 0, 0, 'easeOutQuad'], [3.55, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]),
            rot('tail', [0, -8, 0, 0], [1.1, -8, 0, 0], [1.18, 4, 0, 0, 'easeOutQuad'], [1.36, -9, 0, 0, 'easeInOutSine'], [2.95, -8, 0, 0], [3.16, -18, 0, 0, 'easeOutQuad'], [3.7, -17, 0, 0], [3.96, -6, 0, 0, 'easeInOutSine'], ...shake(14, 4.2).map(([t, a]) => [t, -4, a, 0]), [4.74, -8, 0, 0, 'easeInOutSine'], [L, -8, 0, 0]),
            both({ right_shut: { rotation: keys([0, 0, 0, 0], [3.95, 0, 0, 0], [4.16, 0, 6, 20, 'easeOutQuad'], [4.3, 0, 3, 9], [4.42, 0, 6, 18], [4.72, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) }, ...Object.fromEntries([1, 2, 3].map(i => [`right_tail_${i}`, { rotation: keys([0, 0, 0, 0], [4.14, 0, 0, 0], [4.28, 0, 5 * i, 0, 'easeOutQuad'], [4.6, 0, 4 * i, 0], [4.9, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) }])) }));
    }
    {   // A saltitos, con los dos pies a la vez: en el suelo, poco más de siete centésimas
        const L = 0.4, part = 0.18, slide = GAIT.hop * 32 * part, down = L * part, hang = L - down;
        const root = [[0, [0, -1.9, 0]], [0.04, [0, -2.1, 0], 'easeOutQuad'], [0.08, [0, -0.6, 0], 'easeInQuad'], [0.22, [0, 6.2, 0], 'easeOutQuad'], [0.26, [0, 6, 0]], [L, [0, -1.9, 0], 'easeInQuad']];
        const where = (t, side) => {
            const late = side === 'left' ? 0.01 : 0; // un pelo a destiempo, o parecería un muelle
            if (t <= down) return { z: -slide / 2 + slide * t / down, toe: -22 * ramp(t, 0.04, down) };
            const k = (t - down) / hang, lift = Math.sin(Math.PI * Math.min(1, k + late));
            return { z: slide / 2 - slide * (0.5 - 0.5 * Math.cos(Math.PI * k)), y: Math.max(0, at(root, t)[1] + 0.6) * 0.9 + 1.4 * lift, toe: -22 + 52 * ramp(k, 0.1, 0.6) - 30 * ramp(k, 0.75, 1) };
        };
        add('hop', L, true, wings([[0, 0]]), { root: { position: root } }, feet(L, root, where, 0.01),
            rot('body', [0, 18, 0, 0], [0.08, 22, 0, 0, 'easeInQuad'], [0.2, 31, 0, 0, 'easeOutQuad'], [L, 18, 0, 0, 'easeInOutSine']),
            rot('neck', [0, 4, 0, 0], [0.1, -6, 0, 0, 'easeInOutSine'], [0.28, -10, 0, 0, 'easeInOutSine'], [L, 4, 0, 0, 'easeInOutSine']), { poll: flat(L, STAND.poll) },
            rot('head', [0, 2, 0, 0], [0.08, 4, 0, 0], [0.22, 2, 0, 0, 'easeInOutSine'], [L, 2, 0, 0, 'easeInOutSine']),
            rot('tail', [0, -2, 0, 0], [0.1, -12, 0, 0, 'easeOutQuad'], [0.3, 2, 0, 0, 'easeInOutSine'], [L, -2, 0, 0, 'easeInOutSine']),
            both({ right_shut: { rotation: keys([0, 0, 0, 5], [0.1, 0, 3, 3, 'easeInOutSine'], [0.24, 0, 7, 20, 'easeOutQuad'], [L, 0, 0, 5, 'easeInOutSine']) } }), puff([0, 0.3], [0.16, 0, 'easeInOutSine'], [L, 0.3, 'easeInOutSine']), lids(L));
    }

    // ── En el aire ───────────────────────────────────────────────────────────
    const W = (arm, mid, tip, open) => ({ arm, mid, tip, open });
    const GLIDE = W([-3, 5, 11], [0, 3, -4], [0, 4, 9], 1.04), HIGH = W([-10, -14, 58], [0, 10, 6], [0, 8, 10], 0.9), LOW = W([10, -10, -36], [0, 2, -10], [0, -2, -14], 1.08), FOLD = W([4, 22, 20], [0, -18, -46], [0, -14, -30], 0.45);
    const BRAKE = W([-34, -20, 34], [0, 8, 4], [0, 8, 10], 1.1), SHUT = W([20, -62, -14], [0, -10, -28], [0, -46, -12], 0.1);
    const wing = (L, list, lag = 0.02) => {
        const late = (t, d) => t === 0 || t === L ? t : R(Math.min(L - 0.01, t + d)), col = (p, d) => ({ rotation: list.map(([t, w, e]) => [late(t, d), w[p], e]) });
        return both({ right_wing: col('arm', 0), right_wing_mid: col('mid', lag), right_wing_tip: col('tip', lag * 2), ...fan(list.map(([t, w, e]) => [late(t, lag * 2), w.open, e])) });
    };
    const spread = (...l) => both(Object.fromEntries([1, 2, 3].map(i => [`right_tail_${i}`, { rotation: keys(...l.map(([t, k, e]) => [t, 0, 7 * i * k, 0, e])) }])));

    {   // Un aletazo hondo por vuelta: baja deprisa y abierta, sube doblada por la muñeca. El cuerpo sube cuando el ala baja, y la cabeza se queda quieta
        const L = 0.48;
        add('fly', L, true, wings([[0, 1]]), wing(L, [[0, HIGH], [0.2, LOW, 'easeInOutSine'], [0.34, FOLD, 'easeInOutSine'], [L, HIGH, 'easeOutQuad']], 0.03), tucked(L, 4),
            pos('root', [0, 0, -0.8, 0], [0.22, 0, 1.3, 0, 'easeInOutSine'], [L, 0, -0.8, 0, 'easeInOutSine']),
            rot('body', [0, 5, 0, 0], [0.16, -2, 0, 0, 'easeInOutSine'], [0.34, 7, 0, 0, 'easeInOutSine'], [L, 5, 0, 0, 'easeInOutSine']),
            rot('neck', [0, -5, 0, 0], [0.16, 2, 0, 0, 'easeInOutSine'], [0.34, -7, 0, 0, 'easeInOutSine'], [L, -5, 0, 0, 'easeInOutSine']), { poll: flat(L, 0) },
            pos('head', [0, 0, 0.3, 0], [0.22, 0, -0.4, 0, 'easeInOutSine'], [L, 0, 0.3, 0, 'easeInOutSine']),
            rot('tail', [0, -4, 0, 0], [0.24, 7, 0, 0, 'easeInOutSine'], [L, -4, 0, 0, 'easeInOutSine']), spread([0, 0.2], [0.24, 0.9, 'easeInOutSine'], [L, 0.2, 'easeInOutSine']), lids(L), puff([0, 0], [L, 0]));
    }
    const sail = { body: [3, 0, 0], tail: [0, 0, 0] };
    {   // Planea: casi no mueve las alas, solo corrige. Las puntas tiemblan con el viento y mira abajo a un lado y a otro
        const L = 4, look = [[0.7, -22, 26, 8], [1.7, -8, 0, 0], [2.4, -24, -30, -10], [3.5, 0, 0, 0]], trim = (p, amp, base) => ({ rotation: wave(L, amp, { turns: 2, phase: p, base }) });
        const side = (s, p) => { const f = s === 'right' ? 1 : -1, b = v => [v[0], v[1] * f, v[2] * f]; return {
            [s + '_wing']: trim(p, [2.5, 0, 2.6], b(GLIDE.arm)), [s + '_wing_mid']: trim(p + 0.1, [0, 1, 2.4], b(GLIDE.mid)), [s + '_wing_tip']: trim(p + 0.2, [0, 1.5, 4.5], b(GLIDE.tip)),
            ...Object.fromEntries([1, 2, 3, 4, 5].map(i => [`${s}_quill_${i}`, { rotation: wave(L, [3.4, 0, 0], { turns: 4, phase: i * 0.17 + p, base: [0, f * 44 * 0.04 * i / 5, 0] }) }])) }; };
        add('glide', L, true, wings([[0, 1]]), side('right', 0), side('left', 0.3), tucked(L, 2, 2),
            { root: { position: wave(L, [0, 0.7, 0], { turns: 2 }) }, body: { rotation: wave(L, [1.2, 1.5, 5], { base: sail.body }) }, neck: snap(L, look, [0.3, 0.35, 0.2], 0.02), poll: flat(L, 0), head: snap(L, look, [0.8, 0.8, 1]) },
            { tail: { rotation: wave(L, [3, 3, 9], { phase: 0.5 }) } }, spread([0, 0.9], [1, 1.2, 'easeInOutSine'], [2, 0.8, 'easeInOutSine'], [3, 1.2, 'easeInOutSine'], [L, 0.9, 'easeInOutSine']), lids(L, 1.66, 3.48), puff([0, 0], [L, 0]));
    }
    {   // El aletazo de subir: las alza (aviso), las baja de un golpe y vuelve a planear
        const L = 0.4;
        add('flap', L, false, wings([[0, 1]]), wing(L, [[0, GLIDE], [0.1, HIGH, 'easeOutQuad'], [0.13, HIGH], [0.21, LOW, 'easeInQuad'], [0.25, LOW], [0.32, FOLD, 'easeInOutSine'], [L, GLIDE, 'easeInOutSine']], 0.02),
            pos('root', [0, 0, 0, 0], [0.1, 0, -1.6, 0, 'easeOutQuad'], [0.22, 0, 3, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']),
            rot('body', [0, 3, 0, 0], [0.1, 16, 0, 0, 'easeOutQuad'], [0.22, 24, 0, 0, 'easeInOutSine'], [L, 3, 0, 0, 'easeInOutSine']),
            rot('neck', [0, 0, 0, 0], [0.1, -8, 0, 0, 'easeOutQuad'], [0.22, -12, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']), { poll: flat(L, 0) },
            rot('head', [0, 0, 0, 0], [0.12, -6, 0, 0, 'easeOutQuad'], [0.24, -10, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            rot('tail', [0, 0, 0, 0], [0.12, -14, 0, 0, 'easeOutQuad'], [0.25, 12, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']), spread([0, 0.9], [0.12, 0.2, 'easeOutQuad'], [0.24, 1.7, 'easeOutQuad'], [L, 0.9, 'easeInOutSine']),
            both({ right_leg: { rotation: keys([0, TUCK[0], 0, 0], [0.14, TUCK[0] + 26, 0, 0, 'easeOutQuad'], [L, TUCK[0], 0, 0, 'easeInOutSine']) }, right_shin: flat(L, TUCK[1]), right_foot: { rotation: keys([0, TUCK[2], 0, 0], [0.16, TUCK[2] - 20, 0, 0, 'easeOutQuad'], [L, TUCK[2], 0, 0, 'easeInOutSine']) } }), lids(L), puff([0, 0], [L, 0]));
    }
    {   // Se posa: frena con las alas de frente y las patas por delante, toca a las 0,16, se hunde y las recoge
        const L = 0.5, root = keys([0, 0, 3.4, 0], [0.16, 0, -0.6, 0, 'easeInQuad'], [0.25, 0, -2.7, 0, 'easeOutQuad'], [0.42, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]);
        const where = (t, side) => { const k = 1 - ramp(t, 0, side === 'left' ? 0.17 : 0.15); return { y: 3.2 * k, z: -3.4 * k, toe: 34 * k }; };
        add('land', L, false, wings([[0, 1], [0.38, 0]]), { root: { position: root } }, feet(L, root, where, 0.02),
            wing(L, [[0, BRAKE], [0.08, HIGH, 'easeInOutSine'], [0.17, W([-20, -16, 4], [0, 4, -4], [0, 0, 6], 1.1), 'easeInQuad'], [0.26, HIGH, 'easeInOutSine'], [0.37, SHUT, 'easeInQuad'], [L, SHUT]], 0),
            rot('body', [0, 50, 0, 0], [0.16, 44, 0, 0], [0.26, 18, 0, 0, 'easeInOutSine'], [0.4, 29, 0, 0, 'easeInOutSine'], [L, 26, 0, 0, 'easeInOutSine']),
            rot('neck', [0, -16, 0, 0], [0.18, -18, 0, 0], [0.27, 6, 0, 0, 'easeInOutSine'], [0.42, -7, 0, 0, 'easeInOutSine'], [L, -4, 0, 0, 'easeInOutSine']), { poll: flat(L, STAND.poll) },
            rot('head', [0, -12, 0, 0], [0.18, -10, 0, 0], [0.28, 2, 0, 0, 'easeInOutSine'], [0.42, 3, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            rot('tail', [0, -34, 0, 0], [0.18, -30, 0, 0], [0.3, 6, 0, 0, 'easeInOutSine'], [0.42, -12, 0, 0, 'easeInOutSine'], [L, -8, 0, 0, 'easeInOutSine']), spread([0, 1.9], [0.18, 1.7], [0.4, 0, 'easeInOutSine'], [L, 0]),
            both({ right_shut: { rotation: keys([0, 0, 8, 26], [0.37, 0, 8, 26], [L, 0, 0, 0, 'easeOutQuad']) } }), lids(L, 0.2), puff([0, 0], [0.24, 0.6, 'easeOutQuad'], [L, 0, 'easeInOutSine']));
    }
    {   // Grazna: encoge el cuello e hincha la barba (aviso), y lo suelta hacia delante con el pico abierto del todo, temblando
        const L = 0.6, OPEN = 34;
        add('caw', L, false,
            rot('neck', [0, 0, 0, 0], [0.12, 16, 0, 0, 'easeOutQuad'], [0.19, -16, 0, 0, 'easeInQuad'], [0.4, -13, 0, 0], [L, 0, 0, 0, 'easeInOutSine']),
            pos('neck', [0, 0, 0, 0], [0.12, 0, -0.5, 1, 'easeOutQuad'], [0.19, 0, 0.1, -0.9, 'easeInQuad'], [0.4, 0, 0, -0.7], [L, 0, 0, 0, 'easeInOutSine']),
            rot('head', [0, 0, 0, 0], [0.12, -16, 0, 0, 'easeOutQuad'], [0.2, 26, 0, 0, 'easeInQuad'], [0.25, 21, 0, 3], [0.3, 25, 0, -3], [0.35, 21, 0, 2], [0.4, 23, 0, 0], [0.56, -2, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            rot('jaw', [0, 0, 0, 0], [0.13, 0, 0, 0], [0.19, -OPEN, 0, 0, 'easeOutQuad'], [0.25, -OPEN + 7, 0, 0], [0.3, -OPEN, 0, 0], [0.35, -OPEN + 8, 0, 0], [0.4, -OPEN + 2, 0, 0], [0.47, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]),
            puff([0, 0], [0.12, 0.7, 'easeOutQuad'], [0.2, 1.3, 'easeOutQuad'], [0.3, 1.05], [0.4, 1.2], [L, 0, 'easeInOutSine']));
    }
};
module.exports.GAIT = GAIT;
