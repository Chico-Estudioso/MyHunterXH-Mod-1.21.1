// Cómo se mueve la Hidra. Anda como un lagarto pesado, y los cinco cuellos van cada uno a destiempo. Cuando unas muerden, siempre queda otra vigilando atrás.
'use strict';
const { at } = require('./patas');
module.exports = (m, { both, keys, ramp, wave }, s, REST, TAIL) => {
    const SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'], HEADS = Object.keys(REST), TAU = Math.PI * 2, sin = v => Math.sin(TAU * v), { mix } = s;
    const { legs, add, airborne, tail } = require('./cuatro_patas')(m, {
        size: 0.55, rear: 40, tailUp: -1, toe: 6, flick: 12, nail: 5.6,
        idle: { length: 4, breath: 1.6, look: 0, tail: 8 },
        walk: { length: 1.1, part: 0.64, stride: 10, lift: [2.6, 2.2], low: 1, bob: 0.3, roll: 2.4, sway: 4, nod: 0, tail: 14 },
        run: { length: 0.52, part: 0.32, stride: 13, lift: [3.6, 3.2], off: { back_right: 0, front_left: 0.08, back_left: 0.5, front_right: 0.58 }, low: 1, bob: 0.9, pitch: 2, bend: 0.4, tail: 12, reach: -1 },
    });
    const set = (name, bones) => Object.assign(m.animations[name].bones, bones), R = v => Math.round(v * 1000) / 1000;
    const bones = k => [...s.names('neck' + k, 4), 'head' + k];
    // Lo que ya va girado el pecho: los rumbos de los cuellos se cuentan desde el suelo, vaya como vaya el cuerpo.
    const lean = tracks => t => [['body', 'chest'].reduce((a, b) => a + at((tracks[b] || {}).rotation, t)[0], 0), 0, 0];
    const neck = (k, list, base) => s.poses(bones(k), -1, REST[k], list, base);
    // La cola, igual: contada desde el suelo, no se clava aunque se levante de manos. [t, sube, a un lado, curva]
    const swing = (body, ...list) => s.poses(s.names('tail', 7), 1, TAIL, list.map(([t, up, side, e]) => [t, TAIL.map(([r, a], i) => [r + up * (0.4 + i * 0.15), a + side * (0.3 + i * 0.25)]), e]), t => [at(body.body.rotation, t)[0], 0, 0]);
    const jaw = (k, ...list) => ({ ['jaw' + k]: { rotation: keys(...list.map(([t, a, e]) => [R(t), -a, 0, 0, e])) } });
    // Las aletas de la nuca: 0 en reposo, 1 abiertas del todo, -1 pegadas al cuello.
    const frill = (k, ...list) => Object.fromEntries([1, 2].map(j => [`frill${k}_${j}`, { rotation: keys(...list.map(([t, a, e]) => [R(t), 0, (j > 1 ? -1 : 1) * 34 * a, 0, e])) }]));
    const every = f => Object.assign({}, ...HEADS.map(f));
    const stand = (L, body) => Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, body, () => ({ y: 0, z: 0 }))));

    // Lo que sabe hacer cada cuello: recogerse, estirarse a morder, abrirse en abanico, agacharse y mirar atrás.
    const COIL = { '': [[96, 0], [126, 0], [70, 0], [-4, 0], [-12, 0]], _a: [[70, 60], [120, 50], [76, 20], [0, 0], [-10, 0]], _b: [[76, -60], [122, -50], [74, -20], [0, 0], [-10, 0]], _c: [[20, 96], [70, 88], [62, 36], [-4, 4], [-10, 0]], _d: [[24, -100], [70, -90], [60, -40], [0, 0], [-10, 0]] };
    const OUT = { '': [[34, 0], [14, 0], [0, 0], [-10, 0], [-8, 0]], _a: [[26, 24], [10, 6], [0, -8], [-8, -14], [-8, -12]], _b: [[26, -26], [10, -6], [0, 8], [-8, 14], [-8, 12]], _c: [[8, 34], [8, 14], [5, -10], [0, -18], [-6, -16]], _d: [[10, -34], [12, -14], [8, 12], [0, 20], [-6, 18]] };
    const FAN = { '': [[74, 0], [84, 0], [62, 0], [40, 0], [22, 0]], _a: [[46, 60], [62, 56], [52, 46], [38, 36], [20, 26]], _b: [[50, -58], [66, -54], [54, -46], [38, -36], [20, -26]], _c: [[6, 84], [24, 78], [34, 64], [28, 48], [14, 36]], _d: [[10, -84], [30, -78], [40, -64], [32, -48], [16, -36]] };
    const LOW = { '': [[46, 0], [14, 0], [-22, 0], [-40, 0], [-24, 0]], _a: [[30, 40], [12, 30], [-16, 20], [-34, 10], [-18, 5]], _b: [[32, -40], [14, -30], [-14, -20], [-32, -10], [-16, -5]], _c: [[16, 60], [10, 40], [-10, 24], [-14, 14], [-8, 8]], _d: [[14, -60], [8, -40], [-8, -24], [-14, -14], [-8, -8]] };
    const BACK = { _b: [[62, -56], [96, -80], [70, -112], [16, -138], [-10, -150]], _d: [[20, -80], [60, -84], [56, -112], [10, -136], [-10, -146]] };
    const wag = (list, e, a) => list.map(([x, y], i) => [x + e * (i / 4), y + a * (i / 4)]);

    // ── En reposo: cada una a lo suyo, y de golpe las cinco miran al mismo sitio ─
    {
        const L = 4, PHASE = { '': 0, _a: 0.27, _b: 0.55, _c: 0.74, _d: 0.4 }, AIM = 34;
        const k = t => ramp(t, 2.34, 2.46) * (1 - ramp(t, 3.1, 3.7)), smooth = v => v * v * (3 - 2 * v); // cuánto mira al ruido
        set('idle', {
            ...every(h => s.flow(bones(h), -1, REST[h], L, t => {
                const f = smooth(k(t)), p = PHASE[h], sniff = h === '_c' ? ramp(t, 0.5, 0.9) * (1 - ramp(t, 1.7, 2.1)) : 0;
                return REST[h].map(([e, a], i) => {
                    const calm = [e + 4 * sin(2 * t / L - i * 0.12 + p) - sniff * [0, 18, 46, 36, 20][i], a + (3 + i * 2) * sin(t / L - i * 0.1 + p)];
                    return [calm[0] + (e + [0, 0, 4, 6, 8][i] - calm[0]) * f, calm[1] + ((i < 2 ? a : i === 2 ? (a + AIM) / 2 : AIM) - calm[1]) * f * (i ? 1 : 0.4)];
                });
            }, { each: 40 })),
            ...every(h => frill(h, [0, 0], [2.34, 0], [2.46, 1, 'easeOutBack'], [3.1, 0.9], [3.6, 0, 'easeInOutSine'], [4, 0])),
            ...jaw('', [0, 0], [2.6, 0], [2.7, 12, 'easeOutQuad'], [3, 9], [3.2, 0, 'easeInOutSine'], [4, 0]), ...jaw('_a', [0, 0], [1.1, 0], [1.4, 22, 'easeInOutSine'], [1.7, 0, 'easeInOutSine'], [4, 0]),
            ...jaw('_d', [0, 0], [2.5, 0], [2.6, 16, 'easeOutQuad'], [3.1, 14], [3.3, 0, 'easeInOutSine'], [4, 0]),
        });
    }
    // ── Al paso y corriendo ──────────────────────────────────────────────────
    {
        const L = 1.1, PHASE = { '': 0, _a: 0.2, _b: 0.45, _c: 0.65, _d: 0.85 };
        set('walk', every(h => s.flow(bones(h), -1, REST[h], L, t => mix(REST[h], OUT[h], 0.18).map(([e, a], i) => [e + 5 * sin(t / L - i * 0.1 + PHASE[h]), a + (3 + i) * sin(t / L - i * 0.12 + PHASE[h] + 0.25)]), { each: 14 })));
    }
    {
        const L = 0.52, PHASE = { '': 0, _a: 0.3, _b: 0.6, _c: 0.8, _d: 0.45 };
        set('run', { ...every(h => s.flow(bones(h), -1, REST[h], L, t => mix(REST[h], OUT[h], 0.62).map(([e, a], i) => [e + 7 * sin(t / L - i * 0.12 + PHASE[h]), a + 4 * sin(t / L - i * 0.14 + PHASE[h] + 0.2)]), { each: 12 })),
            ...every(h => frill(h, [0, -0.6], [L, -0.6])), ...every(h => ({ ['jaw' + h]: { rotation: wave(L, [-8, 0, 0], { phase: PHASE[h], base: [-14, 0, 0] }) } })), ...tail(L, 10, 1, 0) });
    }

    // Un bocado que llega en el segundo t: se recoge (aviso), sale recto con la boca abierta, cierra y sacude.
    const bite = (h, start, t, end, L, base) => {
        const o = OUT[h];
        return { ...neck(h, [[0, REST[h]], [start, COIL[h], 'easeInOutSine'], [t - 0.08, wag(COIL[h], 6, 0)], [t, o, 'easeInQuad'], [t + 0.08, wag(o, -4, 9), 'easeOutQuad'], [t + 0.16, wag(mix(o, REST[h], 0.2), 0, -9), 'easeInOutSine'], [end, REST[h], 'easeInOutSine'], ...(end < L ? [[L, REST[h]]] : [])], base),
            ...jaw(h, [0, 0], [start, 12, 'easeInOutSine'], [t - 0.08, 40, 'easeInOutSine'], [t, 36], [t + 0.03, 0, 'easeInQuad'], [L, 0]),
            ...frill(h, [0, 0], [start, 1, 'easeOutQuad'], [t - 0.08, 1], [t, -0.6, 'easeInQuad'], [t + 0.2, -0.3], [end, 0, 'easeInOutSine'], ...(end < L ? [[L, 0]] : [])) };
    };
    // ── Atacar: se echa atrás con las aletas abiertas (aviso). Muerden tres seguidas; la b mira a la espalda, y la joven bufa ─
    {
        const L = 1, body = {
            body: { position: keys([0, 0, 0, 0], [0.26, 0, -1.4, 3, 'easeInOutSine'], [0.33, 0, -1.6, 3.4], [0.42, 0, -0.8, -3.4, 'easeInQuad'], [0.58, 0, -0.6, -4.2, 'easeOutQuad'], [0.72, 0, -0.6, -3], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.26, 4, 0, 0, 'easeInOutSine'], [0.33, 5, 0, 0], [0.42, -4, 0, 0, 'easeInQuad'], [0.6, -3, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [0.34, 0, 0, 0], [0.42, -3, 0, 0, 'easeInQuad'], [0.52, -2, 7, 0, 'easeInOutSine'], [0.7, 0, 3, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        }, base = lean(body);
        add('attack', L, false, {
            ...body, ...stand(L, body),
            ...bite('', 0.26, 0.42, 0.94, L, base), ...bite('_a', 0.24, 0.5, 0.96, L, base), ...bite('_c', 0.22, 0.58, L, L, base),
            ...neck('_b', [[0, REST._b], [0.22, BACK._b, 'easeInOutSine'], [0.44, wag(BACK._b, 6, 18), 'easeInOutSine'], [0.66, wag(BACK._b, 0, -14), 'easeInOutSine'], [L, REST._b, 'easeInOutSine']], base), ...frill('_b', [0, 0], [0.2, 0.6, 'easeOutQuad'], [0.7, 0.6], [L, 0, 'easeInOutSine']),
            ...neck('_d', [[0, REST._d], [0.24, FAN._d, 'easeOutBack'], [0.42, wag(FAN._d, 8, 10), 'easeInOutSine'], [0.6, wag(FAN._d, 0, -6), 'easeInOutSine'], [L, REST._d, 'easeInOutSine']], base), ...frill('_d', [0, 0], [0.2, 1.1, 'easeOutBack'], [0.7, 1], [L, 0, 'easeInOutSine']), ...jaw('_d', [0, 0], [0.22, 34, 'easeOutQuad'], [0.66, 30], [0.84, 0, 'easeInOutSine'], [L, 0]),
            ...swing(body, [0, 0, 0], [0.32, 4, 26, 'easeInOutSine'], [0.54, 6, -34, 'easeInOutSine'], [0.76, 2, -12, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']),
        });
    }

    // ── Lanzar: hunden las cinco la cabeza (aviso) y se abren en abanico, escupiendo ─
    {
        const L = 1.4, HIT = 0.62, body = {
            body: { position: keys([0, 0, 0, 0], [0.4, 0, -2, 1, 'easeInOutSine'], [0.5, 0, -2.2, 1.2], [HIT, 0, 0.8, -0.6, 'easeOutBack'], [1.02, 0, 0.5, -0.4], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.4, -4, 0, 0, 'easeInOutSine'], [0.5, -5, 0, 0], [HIT, 9, 0, 0, 'easeOutBack'], [1.02, 8, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        }, base = lean(body), LATE = { '': 0, _a: 0.03, _b: 0.03, _c: 0.06, _d: 0.06 };
        add('cast', L, false, {
            ...body, ...stand(L, body),
            ...every(h => ({ ...neck(h, [[0, REST[h]], [0.38, LOW[h], 'easeInOutSine'], [0.5, wag(LOW[h], -6, 0)], [HIT + LATE[h], wag(FAN[h], -16, 0), 'easeInQuad'], [0.74 + LATE[h], wag(FAN[h], -22, 5), 'easeOutQuad'], [0.9, wag(FAN[h], -14, -5), 'easeInOutSine'], [1.04, FAN[h], 'easeInOutSine'], [L, REST[h], 'easeInOutSine']], base),
                ...jaw(h, [0, 0], [0.5, 4], [HIT + LATE[h], 46, 'easeInQuad'], [0.98, 40], [1.14, 0, 'easeInOutSine'], [L, 0]), ...frill(h, [0, 0], [0.4, -1, 'easeInOutSine'], [0.5, -1], [HIT + LATE[h], 1.2, 'easeOutBack'], [1.02, 1], [L, 0, 'easeInOutSine']) })),
            ...swing(body, [0, 0, 0], [0.5, 8, 0, 'easeInOutSine'], [HIT + 0.08, 44, 6, 'easeOutBack'], [1.02, 36, -6, 'easeInOutSine'], [L, 0, 0, 'easeInOutSine']),
        });
    }

    // ── La ráfaga: erguida delante de ti. Muerde una cada 0,15 s, nunca la misma dos veces; al final, las cinco a la vez ─
    const LEAN = 34, hang = both({
        back_right_leg: { rotation: keys([0, -52, 0, -8]) }, back_right_shin: { rotation: keys([0, 26, 0, 0]) }, back_right_foot: { rotation: keys([0, -22, 0, 0]) }, back_right_hoof: { rotation: keys([0, -28, 0, 0]) },
        front_right_leg: { rotation: keys([0, 44, 0, 16]) }, front_right_shin: { rotation: keys([0, -34, 0, 0]) }, front_right_hoof: { rotation: keys([0, 14, 0, 0]) },
    });
    {
        const L = 0.5, body = { body: { rotation: keys([0, -10, 0, 0], [0.34, LEAN + 6, 0, 0, 'easeOutCubic'], [L, LEAN + 8, 0, 0]) } }, base = lean(body);
        add('rush_wind', L, 'hold', {
            root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: keys([0, 0, 10, 22], [0.3, 0, 11, 0, 'easeOutCubic'], [L, 0, 11, 4, 'easeInOutSine']) },
            ...body, ...hang,
            ...every((h, i) => ({ ...neck(h, [[0, OUT[h]], [0.24 + i * 0.03, FAN[h], 'easeOutBack'], [0.4 + i * 0.02, COIL[h], 'easeInOutSine'], [L, wag(COIL[h], 5, 0)]], base), ...jaw(h, [0, 0], [0.3, 40, 'easeOutQuad'], [L, 34]), ...frill(h, [0, -1], [0.3, 1.2, 'easeOutBack'], [L, 1]) })),
            tail_1: { rotation: keys([0, 0, 0, 0], [L, -18, 0, 0, 'easeInOutSine']) },
        });
    }
    {
        const L = 1.5, BEAT = 0.15, TURNS = ['', '_c', '_b', '_a', '_d', '', '_c', '_b'], pos = Object.fromEntries(HEADS.map(h => [h, [[0, wag(COIL[h], 5, 0)]]])), mouth = Object.fromEntries(HEADS.map(h => [h, [[0, 34]]])), fins = Object.fromEntries(HEADS.map(h => [h, [[0, 1]]]));
        const side = { '': 0, _a: -8, _b: 8, _c: -10, _d: 10 }, twist = [[0, [0, 0, 0]]];
        TURNS.forEach((h, i) => {
            const t = i * BEAT;
            if (t) { pos[h].push([t, wag(COIL[h], 5, 0), 'easeInOutSine']); mouth[h].push([t, 40]); fins[h].push([t, 1]); }
            pos[h].push([t + 0.055, OUT[h], 'easeInQuad'], [t + 0.12, wag(OUT[h], -3, 7)], [t + 0.26, COIL[h], 'easeOutQuad']);
            mouth[h].push([t + 0.055, 36], [t + 0.075, 0, 'easeInQuad'], [t + 0.14, 0], [t + 0.26, 30, 'easeInOutSine']);
            fins[h].push([t + 0.055, -0.6, 'easeInQuad'], [t + 0.26, 1, 'easeOutQuad']);
            twist.push([R(t + 0.06), [-2, side[h], 0], 'easeInQuad'], [R(t + 0.14), [1, side[h] * 0.2, 0], 'easeInOutSine']);
        });
        twist.push([1.32, [4, 0, 0], 'easeInOutSine'], [1.42, [-4, 0, 0], 'easeInQuad'], [L, [-4, 0, 0]]);
        const body = { body: { rotation: keys([0, LEAN + 8, 0, 0], [0.06, LEAN, 0, 0, 'easeInQuad'], [1.2, LEAN, 0, 0], [1.32, LEAN + 14, 0, 0, 'easeInOutSine'], [1.42, LEAN - 26, 0, 0, 'easeInCubic'], [L, LEAN - 24, 0, 0]) }, chest: { rotation: twist } }, base = lean(body);
        add('rush', L, 'hold', {
            root: { position: keys([0, 0, 11, 4], [0.06, 0, 10.4, -3, 'easeInQuad'], [0.6, 0, 11.4, -3, 'easeInOutSine'], [1.2, 0, 11, -3, 'easeInOutSine'], [1.32, 0, 15, 5, 'easeInOutSine'], [1.42, 0, 7, -10, 'easeInCubic'], [L, 0, 6.6, -10]) },
            ...body, ...hang,
            ...every(h => {
                const till = l => l.filter(v => v[0] < 1.27);
                return { ...neck(h, [...till(pos[h]), [1.32, wag(COIL[h], 12, 0), 'easeInOutSine'], [1.42, OUT[h], 'easeInQuad'], [L, wag(OUT[h], -3, 0)]], base),
                    ...jaw(h, ...till(mouth[h]), [1.32, 44, 'easeInOutSine'], [1.42, 40], [1.44, 0, 'easeInQuad'], [L, 0]), ...frill(h, ...till(fins[h]), [1.32, 1.3, 'easeInOutSine'], [1.42, -0.8, 'easeInQuad'], [L, -0.7]) };
            }),
            ...Object.fromEntries([1, 2, 3, 4, 5, 6, 7].map(i => [`tail_${i}`, { rotation: wave(L, [3, 4 + i * 2, 0], { turns: 5, phase: i * 0.13, base: [i === 1 ? -18 : 0, 0, 0] }) }])),
        });
    }

    // ── Fundirse: se levanta y se abre como una flor; salta, y las cinco se cierran sobre ti: la cabeza, los brazos y las piernas ─
    {
        const L = 2, IN = 1, body = {
            body: { position: keys([0, 0, 0, 0], [0.16, 0, -1.6, 1, 'easeOutQuad'], [0.42, 0, 4.2, 2.6, 'easeOutCubic'], [0.54, 0, 4.2, 2.6], [0.66, 0, 1, 1, 'easeInOutSine'], [0.84, 0, 9, 0, 'easeOutQuad'], [IN, 0, 9, 0], [L, 0, 9, 0]),
                rotation: keys([0, 0, 0, 0], [0.16, -4, 0, 0, 'easeOutQuad'], [0.42, 34, 0, 0, 'easeOutCubic'], [0.54, 36, 0, 0], [0.66, 14, 0, 0, 'easeInOutSine'], [0.84, 26, 0, 0, 'easeOutQuad'], [IN, 6, 0, 0, 'easeInQuad'], [L, 6, 0, 0]) },
        }, base = lean(body), feet = {}, front = t => t < 0.62 ? ramp(t, 0.16, 0.26) * (1 - ramp(t, 0.56, 0.66)) : ramp(t, 0.68, 0.76), back = t => ramp(t, 0.68, 0.76);
        for (const side of SIDES) {
            Object.assign(feet, airborne('back_' + side, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: back, bones: { leg: keys([0, -50, 0, 0]), shin: keys([0, 24, 0, 0]), foot: keys([0, -20, 0, 0]), hoof: keys([0, -26, 0, 0]) } }));
            Object.assign(feet, airborne('front_' + side, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: front, bones: { leg: keys([0, 40, 0, 14], [0.7, 40, 0, 14], [0.9, 70, 0, 22]), shin: keys([0, -40, 0, 0], [0.9, -14, 0, 0]), hoof: keys([0, 10, 0, 0]) } }));
        }
        const WIDE = Object.fromEntries(HEADS.map(h => [h, FAN[h].map(([e, a]) => [e + 8, a * 1.12])]));
        add('fuse', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.66, 0, 0, 0], [IN, 0, 6, -34, 'easeInSine'], [L, 0, 6, -34]), scale: keys([0, 1, 1, 1], [0.84, 1, 1, 1], [IN, 0.12, 0.12, 0.12, 'easeInCubic'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) },
            ...body, ...feet,
            ...every((h, i) => ({ ...neck(h, [[0, REST[h]], [0.16, LOW[h], 'easeInOutSine'], [0.4 + i * 0.02, WIDE[h], 'easeOutBack'], [0.6, wag(WIDE[h], 6, 0)], [0.8, FAN[h], 'easeInOutSine'], [0.96, OUT[h], 'easeInQuad'], [L, OUT[h]]], base),
                ...jaw(h, [0, 0], [0.2, 0], [0.42 + i * 0.02, 44, 'easeOutQuad'], [0.92, 46], [0.98, 4, 'easeInQuad'], [L, 4]), ...frill(h, [0, 0], [0.16, -0.6, 'easeInOutSine'], [0.42 + i * 0.02, 1.3, 'easeOutBack'], [0.9, 1], [IN, -0.6, 'easeInQuad'], [L, -0.6]) })),
            ...swing(body, [0, 0, 0], [0.1, 6, 0], [0.24, 14, 6, 'easeInOutSine'], [0.42, 12, 12, 'easeInOutSine'], [0.54, 12, 0], [0.66, 14, -10, 'easeInOutSine'], [0.84, 40, 0, 'easeInOutSine'], [L, 40, 0]),
        });
    }
};
