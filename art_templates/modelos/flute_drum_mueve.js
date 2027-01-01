// Cómo se mueve la ancha de tres bocas: se toca a sí misma. La maza le marca el paso en el lomo, y cuando va a morder se oyen dos golpes antes.
'use strict';
const { wave } = require('./taller'), { thin } = require('./patas'), { both, keys, ramp } = require('./gestos'), F = require('./flauta'), serpiente = require('./serpiente');
module.exports = (m, { REST }) => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'];
    const base = require('./cuatro_patas')(m, {
        mane: [], tailUp: -1, toe: 2, flick: 8, nail: 8.4,
        idle: { length: 5, breath: 1, look: 0, tail: 0 },
        walk: { length: 1.04, part: 0.68, stride: 9, lift: [3, 2.2], low: 0.6, bob: 0.5, roll: 2, sway: 2.4, nod: 0, tail: 0 },
        run: { length: 0.62, part: 0.34, stride: 12, lift: [5.2, 3.8], low: 0.2, bob: 1.5, pitch: 4, bend: 0, tail: 0, reach: -1 },
    });
    F.rest(m);
    const { add, legs } = base, { R, sample, ease, out, since, shake, fling: toss } = F.moves(m);
    const HOLES = ['left_hole_2', 'left_hole_1', 'middle_hole', 'right_hole_1', 'right_hole_2'], TAIL = serpiente.names('tail', 5);
    const STAVES = ['front_stave', 'back_stave', ...SIDES.flatMap(s => [1, 2, 3].map(i => `${s}_stave_${i}`))], FRINGE = ['back_fringe', ...SIDES.flatMap(s => [1, 2, 3].map(i => `${s}_fringe_${i}`))];

    // ── Un golpe en el parche: [segundo, fuerza]. La cola sube y cae, el parche se hunde y tiembla, sale un aro de luz, las tablas se abombran y las clavijas vibran ─
    const HIGH = [[4, 0], [38, 0], [68, 0], [90, 0], [102, 0]], HIT = [[25, 0], [75, 0], [120, 0], [165, 0], [187, 0]], REST_RING = 0.42;
    const beat = (L, hits, { loop = false, side = 0 } = {}) => {
        const now = shake(L, hits, loop);
        const ring = t => {
            const last = since(t, L, hits, loop)[0];
            if (!last || last[0] > 0.56) return [REST_RING, 0];
            const [d, k] = last;
            return d < 0.2 ? [0.3 + (0.75 + 0.5 * k) * out(d / 0.2), 0.7 * (d / 0.2)] : d < 0.26 ? [0.01, 0] : [0.01 + (REST_RING - 0.01) * ease((d - 0.26) / 0.3), 0];
        };
        const swing = k => serpiente.mix(REST, HIGH, k), list = [[0, REST]];
        hits.forEach(([at, k], i) => {
            const was = list[list.length - 1][0], next = hits[i + 1] ? hits[i + 1][0] : L, up = Math.max(was + 0.03, at - 0.1 - 0.06 * k), lean = v => v.map(([r, s], n) => [r, s + side * (i % 2 ? -1 : 1) * n * k]);
            list.push([R(up), lean(swing(0.35 + 0.65 * k)), 'easeOutQuad'], [R(at), HIT, 'easeInQuad'], [R(at + 0.05), serpiente.mix(HIT, REST, 0.35 + 0.2 * k), 'easeOutQuad']);
            if (next - at > 0.34) list.push([R(at + Math.min(0.26, next - at - 0.06)), REST, 'easeInOutSine']);
        });
        if (list[list.length - 1][0] < L) list.push([L, REST, 'easeInOutSine']);
        const puff = sample(L, t => [1, 1, 1 + 0.07 * now(t, 34, 9)], 0.006);
        return {
            ...serpiente.poses(TAIL, 1, REST, list),
            skin: { position: sample(L, t => [0, -0.9 * now(t, 44, 10), 0]) },
            pulse: { scale: sample(L, t => { const s = ring(t)[0]; return [s, 1, s]; }, 0.02), position: sample(L, t => [0, ring(t)[1], 0]) },
            ...Object.fromEntries(STAVES.map(b => [b, { scale: puff }])),
            ...Object.fromEntries(SIDES.flatMap((s, j) => [1, 2, 3, 4].map(i => [`${s}_peg_${i}`, { rotation: sample(L, t => [-5 * now(t, 40 + i * 3, 8), 0, (j ? -1 : 1) * 3 * now(t, 47 - i * 2, 8)], 0.3) }]))),
            drop: t => -0.7 * now(t, 26, 9), // lo que se hunde el cuerpo entero: se suma a lo que haga
        };
    };
    const put = (name, parts) => { const { drop, ...bones } = parts; Object.assign(base.animations[name].bones, Object.fromEntries(Object.entries(bones).filter(([b]) => m.bones.some(x => x.name === b)))); };

    // Una castañuela: [t, lo abierta que está (0, como de pie; 1, de par en par; -0.25, cerrada del todo), curva]
    const clack = (side, ...list) => ({ [`${side}_upper`]: { rotation: list.map(([t, k, e]) => [t, [34 * k, 0, 0], e]) }, [`${side}_lower`]: { rotation: list.map(([t, k, e]) => [t, [-34 * k, 0, 0], e]) } });
    // Varios castañeteos seguidos: abre y cierra en cada momento que se le diga
    const clacks = (side, L, times, open = 0.5) => clack(side, [0, 0], ...times.flatMap(t => [[R(t - 0.08), open, 'easeOutQuad'], [R(t), -0.25, 'easeInQuad']]), [R(times[times.length - 1] + 0.2), 0, 'easeInOutSine'], [L, 0]);
    const jaw = (...list) => ({ jaw: { rotation: list.map(([t, k, e]) => [t, [-k, 0, 0], e]) } });
    // El cuello de una castañuela: [t, arriba, hacia fuera, torcida, lo que se estira, curva]
    const AIM = { right: [0.698, 0.242, -0.674], left: [-0.698, 0.242, -0.674] };
    const neck = (side, ...list) => { const k = side === 'right' ? 1 : -1; return { [`${side}_neck`]: { rotation: list.map(([t, up, turn, tilt, , e]) => [t, [up, -turn * k, tilt * k], e]), position: list.map(([t, , , , far, e]) => [t, AIM[side].map(v => R(v * far)), e]) } }; };
    const hang = (L, amp, turns) => ({
        ...Object.fromEntries(SIDES.map((s, j) => [`${s}_tassel`, { rotation: wave(L, [amp, 0, amp * 0.8], { turns, phase: j * 0.4 }) }])),
        ...Object.fromEntries(FRINGE.map((b, i) => [b, { rotation: wave(L, [amp * 0.6, 0, 0], { turns, phase: i * 0.13, base: [-amp * 0.5, 0, 0] }) }])),
    });
    const fling = (L, hits) => toss(L, hits, [...SIDES.map((s, j) => [`${s}_tassel`, 42, j * 0.01]), ...FRINGE.map((b, i) => [b, -24, i * 0.01])]);
    const bells = (L, hits) => Object.fromEntries(SIDES.map((s, j) => [`front_${s}_bells`, { rotation: sample(L, t => { const k = hits[j].flatMap(at => [t - at, t - at + L]).filter(d => d >= 0).reduce((n, d) => n + Math.exp(-d * 9) * Math.sin(d * 46), 0); return [0, 9 * k, 0]; }, 0.5) }]));
    // El cuerpo, sumando a su vaivén lo que le hace cada golpe; los pies, donde tienen que estar
    const resolve = (name, parts) => {
        const a = base.animations[name], L = a.length, { at } = require('./patas'), was = a.bones.body.position;
        a.bones.body.position = sample(L, t => { const p = at(was, t); return [p[0], p[1] + parts.drop(t), p[2]]; }, 0.04);
        return a;
    };

    // ── En reposo: se da dos golpecitos y uno más fuerte, una castañuela le contesta y la otra remata. La boca del medio solo respira ─
    {
        const L = 5, hits = [[1.3, 0.2], [1.62, 0.2], [2.1, 0.5]], parts = beat(L, hits, { loop: true });
        const a = resolve('idle', parts);
        for (const p of ALL) Object.assign(a.bones, legs.solve(p, L, L / 100, { body: a.bones.body, chest: a.bones.chest }, () => ({ y: 0, z: 0 })));
        put('idle', {
            ...parts, ...hang(L, 5, 2),
            ...F.tune(L, HOLES, [[1.3, 1], [1.62, 3], [2.1, 'all'], [2.78, 4], [2.94, 4], [3.1, 4], [3.64, 0], [3.8, 0]]),
            ...clacks('right', L, [2.78, 2.94, 3.1]), ...clacks('left', L, [3.64, 3.8], 0.8),
            ...neck('right', [0, 0, 0, 0, 0], [2.1, -3, 4, 0, 0, 'easeInOutSine'], [2.6, 10, 10, 6, 1, 'easeInOutSine'], [3.3, 8, 4, 4, 1, 'easeInOutSine'], [4.2, -2, -4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 'easeInOutSine']),
            ...neck('left', [0, 0, 0, 0, 0], [0.9, 4, 12, -6, 0, 'easeInOutSine'], [2, -3, -6, 0, 0, 'easeInOutSine'], [3.5, 12, 4, 10, 1.4, 'easeInOutSine'], [4, 9, 6, 6, 1, 'easeInOutSine'], [L, 0, 0, 0, 0, 'easeInOutSine']),
            ...jaw([0, 0], [1.25, 4, 'easeInOutSine'], [2.5, 0, 'easeInOutSine'], [4, 1, 'easeInOutSine'], [4.35, 13, 'easeInOutSine'], [4.6, 11], [4.78, -1, 'easeInQuad'], [L, 0, 'easeInOutSine']),
            head: { rotation: keys([0, 0, 0, 0], [4, 0, 0, 0], [4.35, 3, 0, 0, 'easeInOutSine'], [4.6, 3, 0, 0], [4.78, -1, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── Al paso: cada mano que pisa, un golpe en el lomo. Se bambolea, y los cascabeles suenan ─
    {
        const L = 1.04, hits = [[L * 0.25, 0.45], [L * 0.75, 0.45]], parts = beat(L, hits, { loop: true, side: 3 });
        put('walk', {
            ...parts, ...hang(L, 12, 2), ...bells(L, [[L * 0.25], [L * 0.75]]),
            ...F.tune(L, HOLES, [[0.1, 1], [0.26, 0], [0.5, 2], [0.66, 3], [0.8, 4]], 0.2),
            ...clack('right', [0, 0.1], [L * 0.25, 0.34, 'easeInOutSine'], [L * 0.4, 0, 'easeInQuad'], [L, 0.1, 'easeInOutSine']), ...clack('left', [0, 0.1], [L * 0.5, 0, 'easeInOutSine'], [L * 0.75, 0.34, 'easeInOutSine'], [L * 0.9, 0, 'easeInQuad'], [L, 0.1, 'easeInOutSine']),
            right_neck: { rotation: wave(L, [3, 5, 0], { phase: 0.1 }) }, left_neck: { rotation: wave(L, [3, 5, 0], { phase: 0.6 }) },
            jaw: { rotation: wave(L, [2.4, 0, 0], { turns: 2, base: [-3, 0, 0] }) },
        });
    }

    // ── A la carrera: un golpe por salto, con las tres bocas abiertas y las cintas hacia atrás ─
    {
        const L = 0.62, parts = beat(L, [[L * 0.44, 0.7]], { loop: true });
        put('run', {
            ...parts, ...bells(L, [[L * 0.38], [L * 0.5]]),
            ...F.tune(L, HOLES, [[0.1, 2], [L * 0.44, 'all']], 0.2),
            ...clack('right', [0, 0.5], [L * 0.38, 0.05, 'easeInQuad'], [L, 0.5, 'easeInOutSine']), ...clack('left', [0, 0.35], [L * 0.16, 0.5, 'easeInOutSine'], [L * 0.52, 0.05, 'easeInQuad'], [L, 0.35, 'easeInOutSine']),
            right_neck: { rotation: wave(L, [7, 0, 0], { phase: 0.3, base: [5, 8, 0] }) }, left_neck: { rotation: wave(L, [7, 0, 0], { phase: 0.4, base: [5, -8, 0] }) },
            jaw: { rotation: wave(L, [7, 0, 0], { phase: 0.3, base: [-14, 0, 0] }) }, head: { rotation: wave(L, [2, 0, 0], { phase: 0.3, base: [2, 0, 0] }) },
            ...Object.fromEntries(SIDES.map((s, j) => [`${s}_tassel`, { rotation: wave(L, [14, 0, 4], { phase: j * 0.2, base: [-34, 0, 0] }) }])), ...Object.fromEntries(FRINGE.map((b, i) => [b, { rotation: wave(L, [12, 0, 0], { phase: i * 0.1, base: [-12, 0, 0] }) }])),
        });
    }

    // ── Morder: se planta, y suenan dos golpes en el lomo, uno flojo y otro fuerte (aviso, 0,6 s). Salta y cierra las tres bocas: la del medio y, detrás, una y otra castañuela ─
    {
        const T = 0.6, L = 1.3, hits = [[0.18, 0.55], [0.42, 1]], parts = beat(L, hits);
        const step = (t, far) => ({ z: -far * (ease(ramp(t, T - 0.12, T)) - ease(ramp(t, 0.86, 1.06))), y: 2.4 * (Math.sin(Math.PI * ramp(t, T - 0.12, T)) + Math.sin(Math.PI * ramp(t, 0.86, 1.06))) });
        const was = keys([0, 0, 0, 0], [0.14, 0, -1.4, 1, 'easeOutQuad'], [0.42, 0, -1.6, 2.2, 'easeInOutSine'], [T - 0.1, 0, -1.4, 2.8, 'easeInOutSine'], [T, 0, -0.6, -5.4, 'easeInQuad'], [T + 0.07, 0, -2.4, -5.8, 'easeOutQuad'], [0.84, 0, -1.2, -5, 'easeInOutSine'], [1.08, 0, 0.3, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']);
        const { at } = require('./patas'), body = {
            body: { position: sample(L, t => { const p = at(was, t); return [0, p[1] + parts.drop(t) * (1 - ramp(t, T - 0.06, T)), p[2]]; }, 0.04),
                rotation: keys([0, 0, 0, 0], [0.14, 3, 0, 0, 'easeOutQuad'], [0.42, 8, 0, 0, 'easeInOutSine'], [T - 0.1, 12, 0, 0, 'easeInOutSine'], [T, -8, 0, 0, 'easeInQuad'], [T + 0.08, -10, 0, 0, 'easeOutQuad'], [0.84, -3, 0, 0, 'easeInOutSine'], [1.08, 1.5, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        const feet = Object.assign({}, ...ALL.map((p, i) => legs.solve(p, L, 0.02, body, t => step(t, p.startsWith('front') ? 6 : 4))));
        const { drop, ...own } = parts;
        add('attack', L, false, {
            ...own, ...body, ...feet, ...fling(L, [[0.18, 0.3], [0.42, 0.5], [T, 1.2]]), ...bells(L, [[T], [T]]),
            ...F.tune(L, HOLES, [[0.18, 1], [0.18, 3], [0.42, 'all'], [T, 'all']], 0.16),
            ...jaw([0, 0], [0.16, 8, 'easeInOutSine'], [0.2, 5, 'easeInQuad'], [0.42, 24, 'easeInOutSine'], [T - 0.1, 36, 'easeOutQuad'], [T - 0.05, 38], [T, -3, 'easeInCubic'], [0.68, 5, 'easeOutQuad'], [0.76, -2, 'easeInQuad'], [0.86, 0, 'easeOutQuad'], [L, 0]),
            head: { rotation: keys([0, 0, 0, 0], [0.42, 6, 0, 0, 'easeInOutSine'], [T - 0.05, 12, 0, 0, 'easeOutQuad'], [T, -4, 0, 0, 'easeInCubic'], [0.72, 0, 0, 0, 'easeOutQuad'], [L, 0, 0, 0]) },
            ...clack('right', [0, 0], [0.18, -0.2, 'easeInOutSine'], [0.42, 0.7, 'easeInOutSine'], [T - 0.06, 1.1, 'easeOutQuad'], [T, 1.1], [T + 0.05, -0.25, 'easeInCubic'], [0.74, 0.25, 'easeOutQuad'], [0.82, -0.25, 'easeInQuad'], [1, 0, 'easeInOutSine'], [L, 0]),
            ...clack('left', [0, 0], [0.18, -0.2, 'easeInOutSine'], [0.42, 0.7, 'easeInOutSine'], [T, 1.1, 'easeOutQuad'], [T + 0.06, 1.1], [T + 0.11, -0.25, 'easeInCubic'], [0.82, 0.25, 'easeOutQuad'], [0.9, -0.25, 'easeInQuad'], [1.08, 0, 'easeInOutSine'], [L, 0]),
            ...neck('right', [0, 0, 0, 0, 0], [0.42, 12, 14, 0, -0.8, 'easeInOutSine'], [T - 0.04, 16, 18, 0, -1, 'easeOutQuad'], [T + 0.05, -6, -8, 0, 4.4, 'easeInCubic'], [0.78, -4, -6, 0, 3.4, 'easeInOutSine'], [1.06, 3, 2, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 'easeInOutSine']),
            ...neck('left', [0, 0, 0, 0, 0], [0.42, 12, 14, 0, -0.8, 'easeInOutSine'], [T + 0.02, 16, 18, 0, -1, 'easeOutQuad'], [T + 0.11, -6, -8, 0, 4.4, 'easeInCubic'], [0.84, -4, -6, 0, 3.4, 'easeInOutSine'], [1.1, 3, 2, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 0, 'easeInOutSine']),
        });
    }

    // ── El mordisco corto, el que dan las tres cuando van a su aire: las tres bocas de un golpe ─
    {
        const L = 0.5;
        add('nip', L, false, {
            ...jaw([0, 0], [0.08, 20, 'easeOutQuad'], [0.16, -2, 'easeInQuad'], [0.26, 3, 'easeOutQuad'], [L, 0, 'easeInOutSine']), head: { rotation: keys([0, 0, 0, 0], [0.08, 7, 0, 0, 'easeOutQuad'], [0.16, -4, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            ...Object.assign({}, ...SIDES.map((s, i) => ({ ...clack(s, [0, 0], [0.09 + i * 0.03, 0.9, 'easeOutQuad'], [0.17 + i * 0.03, -0.25, 'easeInQuad'], [0.34, 0, 'easeInOutSine'], [L, 0]), ...neck(s, [0, 0, 0, 0, 0], [0.09, 6, 6, 0, -0.6, 'easeOutQuad'], [0.17 + i * 0.03, -4, -6, 0, 2.6, 'easeInQuad'], [L, 0, 0, 0, 0, 'easeInOutSine']) }))),
            ...F.tune(L, HOLES, [[0.16, 'all']], 0.16), pulse: { scale: keys([0, REST_RING, 1, REST_RING], [L, REST_RING, 1, REST_RING]) },
        });
    }

    // ── Aparecer: sale de un punto de un brinco, cae plantada, le brotan las clavijas en corro y se estrena el parche ─
    {
        const L = 1.25, LAND = 0.42, parts = beat(L, [[0.94, 1]]), { drop, ...own } = parts;
        const body = { body: { position: sample(L, t => [0, (ramp(t, LAND, LAND + 0.02) - 1e-9) * -3.4 * Math.exp(-Math.max(0, t - LAND) * 9) * Math.cos(Math.max(0, t - LAND) * 15) + drop(t), 0], 0.04) } };
        const pop = i => keys([0, 0.01, 0.01, 0.01], [R(LAND + 0.04 + i * 0.05), 0.01, 0.01, 0.01], [R(LAND + 0.14 + i * 0.05), 1.15, 1.25, 1.15, 'easeOutQuad'], [R(LAND + 0.22 + i * 0.05), 1, 1, 1, 'easeInOutSine'], [L, 1, 1, 1]);
        for (const [j, s] of SIDES.entries()) for (const i of [1, 2, 3, 4]) own[`${s}_peg_${i}`] = { ...own[`${s}_peg_${i}`], scale: pop(j ? 8 - i : i - 1) };
        add('born', L, false, {
            ...own, ...body, ...Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, body, () => ({ y: 0, z: 0 })))), ...fling(L, [[LAND, 1], [0.94, 0.5]]), ...bells(L, [[LAND], [LAND]]),
            root: { scale: keys([0, 0.02, 0.02, 0.02], [0.2, 0.7, 1.15, 0.7, 'easeOutQuad'], [0.32, 0.94, 1.06, 0.94, 'easeInOutSine'], [LAND, 1, 1, 1, 'easeInQuad'], [L, 1, 1, 1]), position: keys([0, 0, 2, 0], [0.22, 0, 11, 0, 'easeOutQuad'], [LAND, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
            ...F.tune(L, HOLES, [[0.5, 0], [0.58, 1], [0.66, 2], [0.74, 3], [0.82, 4], [0.94, 'all']], 0.2),
            ...clack('right', [0, -0.25], [0.5, -0.25], [0.64, 0.9, 'easeOutQuad'], [0.74, -0.25, 'easeInQuad'], [0.9, 0, 'easeInOutSine'], [L, 0]), ...clack('left', [0, -0.25], [0.58, -0.25], [0.72, 0.9, 'easeOutQuad'], [0.82, -0.25, 'easeInQuad'], [0.98, 0, 'easeInOutSine'], [L, 0]),
            ...jaw([0, 0], [0.24, 20, 'easeOutQuad'], [LAND, 0, 'easeInQuad'], [0.8, 4, 'easeInOutSine'], [0.94, 22, 'easeOutQuad'], [1.08, 16], [L, 0, 'easeInOutSine']),
        });
    }

    // ── Irse: un último golpe; se encoge sobre la maza y se queda en nada, como una nota que se apaga ─
    {
        const L = 0.9, parts = beat(L, [[0.2, 1]]), { drop, ...own } = parts, body = { body: { position: sample(L, t => [0, -4.4 * ease(ramp(t, 0.24, 0.5)) + drop(t), 0], 0.04) } };
        add('gone', L, false, {
            ...own, ...body, ...Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, body, () => ({ y: 0, z: 0 })))), ...fling(L, [[0.2, 0.6]]),
            root: { scale: keys([0, 1, 1, 1], [0.44, 1, 1, 1], [0.56, 1.12, 0.84, 1.12, 'easeInOutSine'], [0.78, 0.26, 1.3, 0.26, 'easeInQuad'], [L, 0.004, 0.004, 0.004, 'easeInQuad']), position: keys([0, 0, 0, 0], [0.56, 0, 0, 0], [0.78, 0, 6, 0, 'easeInQuad'], [L, 0, 16, 0, 'easeOutQuad']) },
            ...F.tune(L, HOLES, [[0.2, 'all'], [0.34, 4], [0.42, 3], [0.5, 2], [0.58, 1], [0.66, 0]], 0.14),
            ...clack('right', [0, 0], [0.16, 0.5, 'easeOutQuad'], [0.3, -0.25, 'easeInQuad'], [L, -0.25]), ...clack('left', [0, 0], [0.22, 0.5, 'easeOutQuad'], [0.36, -0.25, 'easeInQuad'], [L, -0.25]),
            ...jaw([0, 0], [0.2, 18, 'easeOutQuad'], [0.5, 0, 'easeInQuad'], [L, 0]),
        });
    }
};
