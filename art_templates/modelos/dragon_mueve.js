// Cómo se mueve el Dragón. Del Pegaso solo coge el paso, y más lento. Lo demás es suyo: las patas no se mueven del sitio y pega el cuello.
'use strict';
const { chain } = require('./gestos');
module.exports = (m, { both, keys, fan, ramp, wave }) => {
    // Recogidas como un manto: las muñecas en alto, a los lados del cuello, y los dedos cayendo hacia atrás.
    const WING = [14, -44, 62], MID = [0, 10, -112], TIP = [0, -34, -8], SHUT = 0.2, SIDES = ['right', 'left'], ALL = ['front_right', 'front_left', 'back_right', 'back_left'];
    const { legs, add, airborne } = require('./cuatro_patas')(m, {
        mane: [], tailUp: -1,
        wings: { arm: WING, mid: MID, tip: TIP, shut: SHUT },
        idle: { breath: 2, look: 0, tail: 5 },
        walk: { length: 1.4, stride: 13, lift: [3.2, 2.2], low: 1, bob: 0.6, roll: 2.6, sway: 1.8, nod: 0, tail: 5 },
        run: { length: 0.7, part: 0.32, stride: 19, lift: [5.5, 4.5], pitch: 5, bend: 0.8, bob: 1.6, tail: 5 },
        toe: 8, flick: 14, nail: 8.6,
    });
    const set = (name, bones) => Object.assign(m.animations[name].bones, bones);
    const wings = (arm, mid, tip, open) => both({ right_wing: { rotation: keys(...arm) }, right_wing_mid: { rotation: keys(...mid) }, right_wing_tip: { rotation: keys(...tip) }, ...fan(open) });
    const frill = (...list) => both({ right_ear: { rotation: keys(...list.map(([t, k, e]) => [t, 0, 46 * k, 0, e])) } });
    const NECK = ['neck', 'neck_mid', 'neck_top', 'head'];
    // El cuello entero de una vez: por cada momento, lo que gira cada junta (arriba o abajo) y, si acaso, hacia los lados. Cada una llega un poco después.
    const neck = (list, late = 0) => Object.fromEntries(NECK.map((b, i) => [b, { rotation: list.map(([t, up, side = [0, 0, 0, 0], e, roll = 0]) => [Math.min(list[list.length - 1][0], t && t < list[list.length - 1][0] ? Math.round((t + i * late) * 1000) / 1000 : t), [up[i], side[i], i === 3 ? roll : 0], e]) }]));
    const REST = [0, 0, 0, 0], COIL = [34, 30, -46, -14], BITE = [-26, -40, -26, 78];

    // ── En reposo: respira hondo y pasea la cabeza, despacio, de un lado a otro ─
    set('idle', {
        neck: { rotation: wave(4, [2.4, 5, 0], { second: [1.2, 0, 0] }) },
        neck_mid: { rotation: wave(4, [2.4, 7, 0], { phase: 0.08 }) },
        neck_top: { rotation: wave(4, [2, 8, 0], { phase: 0.16 }) },
        head: { rotation: wave(4, [3, 6, 3], { phase: 0.24 }) },
        jaw: { rotation: keys([0, 0, 0, 0], [1.6, 0, 0, 0], [1.9, -9, 0, 0, 'easeInOutSine'], [2.5, 0, 0, 0, 'easeInOutSine'], [4, 0, 0, 0]) },
        ...frill([0, 0], [1.6, 0], [1.9, 0.5, 'easeOutQuad'], [2.6, 0, 'easeInOutSine'], [4, 0]),
    });
    // ── Al paso: el cuello va y viene como el de quien no tiene prisa ────────
    set('walk', {
        neck: { rotation: wave(1.4, [2, 4, 0], { base: [-5, 0, 0] }) }, neck_mid: { rotation: wave(1.4, [2, 5, 0], { phase: 0.1, base: [-2, 0, 0] }) },
        neck_top: { rotation: wave(1.4, [2, 5, 0], { phase: 0.2, base: [2, 0, 0] }) }, head: { rotation: wave(1.4, [2, 4, 2], { phase: 0.3, base: [5, 0, 0] }) },
    });
    // ── Corriendo: el cuello por delante, bajo, como un ariete ───────────────
    set('run', {
        neck: { rotation: wave(0.7, [4, 0, 0], { phase: 0.45, base: [-18, 0, 0] }) }, neck_mid: { rotation: wave(0.7, [4, 0, 0], { phase: 0.52, base: [-26, 0, 0] }) },
        neck_top: { rotation: wave(0.7, [4, 0, 0], { phase: 0.6, base: [-14, 0, 0] }) }, head: { rotation: wave(0.7, [-5, 0, 0], { phase: 0.55, base: [56, 0, 0] }) },
        ...frill([0, -0.3], [0.7, -0.3]),
        ...chain('tail', 8, 0.7, 5, 1, -10), // tendida hacia atrás, como contrapeso del cuello
    });

    const planted = (L, body, slide = () => 0) => Object.assign({}, ...ALL.map(p => legs.solve(p, L, 0.02, body, t => ({ y: 0, z: slide(t) }))));

    // ── Atacar: recoge el cuello como una cobra (aviso), lo suelta entero, muerde y sacude ─
    {
        const L = 1, HIT = 0.42, body = {
            body: {
                position: keys([0, 0, 0, 0], [0.24, 0, -1, 4, 'easeInOutSine'], [0.34, 0, -1.4, 4.6], [HIT, 0, -2.4, -5, 'easeInQuad'], [0.52, 0, -2.6, -5.4, 'easeOutQuad'], [0.7, 0, -1.6, -3.4, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.24, 5, 0, 0, 'easeInOutSine'], [0.34, 6, 0, 0], [HIT, -6, 0, 0, 'easeInQuad'], [0.7, -4, 0, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']),
            },
            chest: { rotation: keys([0, 0, 0, 0], [0.34, 3, -5, 0, 'easeInOutSine'], [HIT, -3, 4, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        add('attack', L, false, {
            ...body, ...planted(L, body),
            ...neck([[0, REST], [0.24, COIL, [-6, -8, 4, 6], 'easeInOutSine'], [0.32, [36, 33, -50, -15], [-7, -9, 5, 7]], [HIT - 0.02, BITE, [2, 2, 0, 0], 'easeInQuad'], [0.52, [-25, -36, -22, 66], [10, 12, 8, 0], 'easeInOutSine', 14], [0.62, [-23, -34, -20, 62], [-10, -14, -10, 0], 'easeInOutSine', -14], [0.74, [-12, -20, -10, 30], [0, 0, 0, 0], 'easeInOutSine'], [L, REST, undefined, 'easeInOutSine']]),
            jaw: { rotation: keys([0, 0, 0, 0], [0.2, 0, 0, 0], [0.34, -30, 0, 0, 'easeOutQuad'], [0.4, -44, 0, 0], [0.45, 0, 0, 0, 'easeInQuad'], [0.72, 0, 0, 0], [0.8, -14, 0, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            ...frill([0, 0], [0.24, 1, 'easeOutQuad'], [0.34, 1.1], [0.45, -0.3, 'easeInQuad'], [L, 0, 'easeInOutSine']),
            ...wings([[0, ...WING], [0.3, 8, -30, 74, 'easeInOutSine'], [HIT + 0.04, 6, -62, 40, 'easeInQuad'], [0.6, 8, -56, 46, 'easeOutQuad'], [L, ...WING, 'easeInOutSine']],
                [[0, ...MID], [0.3, 0, 8, -84, 'easeInOutSine'], [HIT + 0.06, 0, 16, -40, 'easeInQuad'], [0.62, 0, 14, -52, 'easeOutQuad'], [L, ...MID, 'easeInOutSine']],
                [[0, ...TIP], [0.32, 0, -24, -10, 'easeInOutSine'], [HIT + 0.08, 0, -10, 8, 'easeInQuad'], [L, ...TIP, 'easeInOutSine']],
                [[0, SHUT], [0.32, 0.36, 'easeInOutSine'], [HIT + 0.06, 0.7, 'easeOutQuad'], [0.66, 0.5], [L, SHUT, 'easeInOutSine']]),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.3, -6, -14, 0, 'easeInOutSine'], [0.46, -10, 16, 0, 'easeInQuad'], [0.7, -4, 6, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_3: { rotation: keys([0, 0, 0, 0], [0.34, 0, -16, 0, 'easeInOutSine'], [0.52, 0, 20, 0, 'easeInOutSine'], [0.76, 0, 4, 0, 'easeOutQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_5: { rotation: keys([0, 0, 0, 0], [0.38, 0, -16, 0, 'easeInOutSine'], [0.58, 0, 22, 0, 'easeInOutSine'], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── Lanzar: se hincha, traga aire con el cuello en alto y lo suelta todo por la boca ─
    {
        const L = 1.4, HIT = 0.62, body = {
            body: { position: keys([0, 0, 0, 0], [0.42, 0, 0.8, 3.4, 'easeInOutSine'], [0.54, 0, 1, 3.8], [HIT, 0, -2.6, -1, 'easeInQuad'], [0.72, 0, -2.2, 0.6, 'easeOutQuad'], [1, 0, -2, 0.8], [L, 0, 0, 0, 'easeInOutSine']),
                rotation: keys([0, 0, 0, 0], [0.42, 8, 0, 0, 'easeInOutSine'], [0.54, 9, 0, 0], [HIT, -5, 0, 0, 'easeInQuad'], [1, -3, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            chest: { rotation: keys([0, 0, 0, 0], [0.42, 5, 0, 0, 'easeInOutSine'], [HIT, -3, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) },
        };
        add('cast', L, false, {
            ...body, ...planted(L, body),
            ...neck([[0, REST], [0.4, [30, -8, -26, 6], undefined, 'easeInOutSine'], [0.52, [34, -5, -26, 8]], [HIT - 0.02, [-8, -34, -34, 58], undefined, 'easeInQuad'], [0.72, [-4, -30, -32, 50], [3, 3, 2, 0], 'easeOutQuad'], [0.86, [-6, -32, -32, 54], [-3, -3, -2, 0], 'easeInOutSine'], [0.98, [-5, -31, -32, 52]], [L, REST, undefined, 'easeInOutSine']]),
            jaw: { rotation: keys([0, 0, 0, 0], [0.16, -16, 0, 0, 'easeOutQuad'], [0.46, -10, 0, 0], [0.54, 0, 0, 0, 'easeInOutSine'], [HIT + 0.02, -46, 0, 0, 'easeOutQuad'], [0.98, -42, 0, 0], [1.14, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...frill([0, 0], [0.5, 0.5, 'easeInOutSine'], [HIT + 0.04, 1.4, 'easeOutBack'], [0.98, 1.2], [L, 0, 'easeInOutSine']),
            ...wings([[0, ...WING], [0.46, 10, -24, 78, 'easeInOutSine'], [0.54, 10, -22, 80], [HIT + 0.04, -4, -8, 26, 'easeInQuad'], [0.76, -4, -12, 34, 'easeOutQuad'], [1, -4, -12, 30], [L, ...WING, 'easeInOutSine']],
                [[0, ...MID], [0.5, 0, 4, -70, 'easeInOutSine'], [HIT + 0.06, 0, 4, 6, 'easeInQuad'], [1, 0, 4, 2], [L, ...MID, 'easeInOutSine']],
                [[0, ...TIP], [0.52, 0, -20, -12, 'easeInOutSine'], [HIT + 0.09, 0, 4, 12, 'easeInQuad'], [1, 0, 2, 8], [L, ...TIP, 'easeInOutSine']],
                [[0, SHUT], [0.52, 0.4, 'easeInOutSine'], [HIT + 0.06, 1, 'easeOutBack'], [1, 0.95], [L, SHUT, 'easeInOutSine']]),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.5, -4, 0, 0, 'easeInOutSine'], [HIT + 0.06, -24, 0, 0, 'easeOutBack'], [1, -18, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            tail_4: { rotation: keys([0, 0, 0, 0], [0.54, 0, 0, 0], [HIT + 0.12, -16, 0, 0, 'easeOutBack'], [1, -10, 0, 0], [L, 0, 0, 0, 'easeInOutSine']) },
        });
    }

    // ── La ráfaga: suspendido delante de ti, el cuello pica a un lado y a otro; al final da la vuelta entera y cierra con la cola ─
    const FLY = 16, hang = both({
        back_right_leg: { rotation: keys([0, -62, 0, -8]) }, back_right_shin: { rotation: keys([0, 26, 0, 0]) }, back_right_foot: { rotation: keys([0, -30, 0, 0]) }, back_right_hoof: { rotation: keys([0, -34, 0, 0]) },
        front_right_leg: { rotation: keys([0, 34, 0, 10]) }, front_right_shin: { rotation: keys([0, -74, 0, 0]) }, front_right_hoof: { rotation: keys([0, 30, 0, 0]) },
    });
    const DRAWN = [22, 20, -34, 2], OUT = [-24, -34, -24, 66];
    {
        const L = 0.5;
        add('rush_wind', L, 'hold', {
            root: { scale: keys([0, 0.2, 0.2, 0.2], [0.28, 1.05, 1.05, 1.05, 'easeOutCubic'], [0.38, 1, 1, 1, 'easeInOutSine']), position: keys([0, 0, 8, 22], [0.32, 0, 9, 2, 'easeOutCubic'], [L, 0, 9, 5, 'easeInOutSine']) },
            body: { rotation: keys([0, -20, 0, 0], [0.36, FLY + 4, 0, 0, 'easeOutCubic'], [L, FLY + 6, 0, 0]) },
            ...neck([[0, [-30, -20, -10, 40]], [0.34, DRAWN, [-6, -6, 0, 0], 'easeOutCubic'], [L, [26, 24, -38, 2], [-8, -8, 0, 0], 'easeInOutSine']]),
            jaw: { rotation: keys([0, 0, 0, 0], [0.4, -34, 0, 0, 'easeOutQuad'], [L, -36, 0, 0]) }, ...frill([0, 0], [0.4, 1.2, 'easeOutBack'], [L, 1.1]),
            ...hang,
            ...wings([[0, 0, -76, 10], [0.36, -4, -14, 50, 'easeOutBack'], [L, -4, -14, 56]], [[0, 0, 30, 0], [0.42, 0, 6, 12, 'easeOutBack']], [[0, 0, -60, 0], [0.46, 0, 4, 12, 'easeOutBack']], [[0, 0], [0.42, 1, 'easeOutBack']]),
            tail_1: { rotation: keys([0, -10, 0, 0], [L, -26, 0, 0, 'easeInOutSine']) },
        });
    }
    {
        const L = 1.5, BEAT = 0.15, R = v => Math.round(v * 1000) / 1000, bites = [], jaw = [], roll = [];
        for (let b = 0; b < 8; b++) { // un mordisco cada 0,15 s, por la izquierda y por la derecha, unos altos y otros bajos
            const h = b * BEAT, s = b % 2 ? 1 : -1, low = [0, -8, 6, -4][b >> 1];
            bites.push([R(h), DRAWN, [9 * s, 11 * s, 4 * s, 0], b ? 'easeOutQuad' : undefined], [R(h + 0.06), OUT.map((v, i) => v + (i === 0 ? low : i === 3 ? -low : 0)), [-6 * s, -9 * s, -6 * s, 0], 'easeInQuad', 16 * s]);
            jaw.push([R(h), [-38, 0, 0], b ? 'easeOutQuad' : undefined], [R(h + 0.055), [-30, 0, 0]], [R(h + 0.075), [0, 0, 0], 'easeInQuad']);
            roll.push([R(h), [2, 5 * s, 3 * s], 'easeInOutSine'], [R(h + 0.07), [-4, -5 * s, -4 * s], 'easeInQuad']);
        }
        bites.push([1.2, DRAWN, undefined, 'easeOutQuad'], [1.32, [30, 26, 16, -30], undefined, 'easeInOutSine'], [1.42, [-30, -30, -20, 20], undefined, 'easeInQuad'], [L, [-28, -28, -18, 18]]);
        add('rush', L, 'hold', {
            root: { position: keys([0, 0, 9, 5], [0.06, 0, 8, 0, 'easeInQuad'], [0.6, 0, 9, -1, 'easeInOutSine'], [1.2, 0, 9, 0, 'easeInOutSine'], [1.32, 0, 17, 3, 'easeOutQuad'], [1.42, 0, 9, -8, 'easeInQuad'], [L, 0, 8, -8]) },
            // La vuelta: el morro va al suelo, la cola pasa por encima y cae delante.
            body: { rotation: keys([0, FLY + 6, 0, 0], [0.06, FLY, 0, 0, 'easeInQuad'], [1.2, FLY, 0, 0], [1.26, FLY + 14, 0, 0, 'easeOutQuad'], [1.34, -70, 0, 0, 'easeInQuad'], [1.42, -196, 0, 0], [1.46, -204, 0, 0, 'easeOutQuad'], [L, -202, 0, 0]) },
            chest: { rotation: [...roll, [1.2, [0, 0, 0], 'easeInOutSine'], [L, [0, 0, 0]]] },
            ...neck(bites, 0),
            jaw: { rotation: [...jaw, [1.2, [0, 0, 0]], [L, [0, 0, 0]]] }, ...frill([0, 1.1], [1.2, 0.9], [1.42, -0.3, 'easeInOutSine'], [L, -0.3]),
            ...hang,
            ...both({ // aletazos lentos y hondos
                right_wing: { rotation: [...wave(1.2, [5, 8, 34], { turns: 3, base: [-4, -12, 18] }), [1.34, [0, -58, 20], 'easeInOutSine'], [1.42, [0, -20, 40], 'easeOutQuad'], [L, [0, -20, 44]]] },
                right_wing_mid: { rotation: [...wave(1.2, [0, 4, 16], { turns: 3, phase: 0.14, base: [0, 6, -2] }), [1.34, [0, 20, -40], 'easeInOutSine'], [1.42, [0, 6, 0], 'easeOutQuad'], [L, [0, 6, 4]]] },
                right_wing_tip: { rotation: [...wave(1.2, [0, 4, 20], { turns: 3, phase: 0.28, base: [0, 0, 0] }), [1.34, [0, -30, 0], 'easeInOutSine'], [1.44, [0, 0, 6], 'easeOutQuad'], [L, [0, 0, 6]]] },
                ...fan([[0, 1], [1.2, 1], [1.32, 0.4, 'easeInOutSine'], [1.42, 1, 'easeOutQuad'], [L, 1]]),
            }),
            ...Object.fromEntries([1, 2, 3, 4, 5, 6, 7, 8].map(i => [`tail_${i}`, { rotation: [...wave(1.2, [3, 4 + i, 0], { turns: 4, phase: i * 0.1, base: [i === 1 ? -26 : 0, 0, 0] }), // durante la vuelta se queda atrás; al caer, adelanta
                [1.34, [i === 1 ? -30 : 14, 0, 0], 'easeInOutSine'], [1.43, [i === 1 ? -20 : -9, 0, 0], 'easeInQuad'], [L, [i === 1 ? -20 : -6, 0, 0]]] }])),
        });
    }

    // ── Fundirse: se alza detrás de ti, abre las alas del todo y las cierra a tu alrededor ─
    // El primer giro del ala (x) cuelga la piel hacia abajo; el segundo la lleva delante. Así envuelve en vez de aplaudir.
    {
        const L = 2, IN = 1, body = {
            body: { position: keys([0, 0, 0, 0], [0.12, 0, -2, 1, 'easeOutQuad'], [0.42, 0, 7, 5, 'easeInOutSine'], [0.6, 0, 8, 5], [0.86, 0, 6, 2, 'easeInOutSine'], [L, 0, 6, 2]),
                rotation: keys([0, 0, 0, 0], [0.12, -5, 0, 0, 'easeOutQuad'], [0.42, 38, 0, 0, 'easeInOutSine'], [0.6, 41, 0, 0], [0.86, 26, 0, 0, 'easeInOutSine'], [L, 26, 0, 0]) },
        };
        const feet = {}, off = t => ramp(t, 0.6, 0.7);
        for (const s of SIDES) {
            Object.assign(feet, airborne('back_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: off, bones: { leg: keys([0, -34, 0, 0]), shin: keys([0, 24, 0, 0]), foot: keys([0, -26, 0, 0]), hoof: keys([0, -30, 0, 0]) } }));
            Object.assign(feet, airborne('front_' + s, L, 0.02, body, () => ({ y: 0, z: 0 }), { weight: t => ramp(t, 0.12, 0.22), bones: { leg: keys([0, 30, 0, 6], [0.42, 46, 0, 14, 'easeInOutSine'], [0.6, 48, 0, 16], [0.86, 74, 0, -14, 'easeInOutSine']), shin: keys([0, -70, 0, 0], [0.5, -84, 0, 0], [0.86, -50, 0, 0, 'easeInOutSine']), hoof: keys([0, 10, 0, 0]) } }));
        }
        add('fuse', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.56, 0, 0, 0], [0.84, 0, 0, -20, 'easeInOutSine'], [IN, 0, 8, -34, 'easeInQuad'], [L, 0, 8, -34]), scale: keys([0, 1, 1, 1], [0.84, 1, 1, 1], [IN, 0.12, 0.12, 0.12, 'easeInCubic'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) },
            ...body, ...feet,
            ...neck([[0, REST], [0.4, [8, -20, -30, -4], undefined, 'easeInOutSine'], [0.56, [10, -18, -30, -8]], [0.84, [-22, -34, -40, 6], undefined, 'easeInOutSine'], [L, [-22, -34, -40, 6]]]),
            jaw: { rotation: keys([0, 0, 0, 0], [0.34, 0, 0, 0], [0.48, -40, 0, 0, 'easeOutQuad'], [0.62, -36, 0, 0], [0.82, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            ...frill([0, 0], [0.48, 1.3, 'easeOutBack'], [0.84, 0, 'easeInOutSine'], [L, 0]),
            ...wings([[0, ...WING], [0.42, -4, -6, 46, 'easeOutCubic'], [0.58, -4, -8, 50], [0.84, 72, 52, 8, 'easeInOutCubic'], [L, 74, 58, 6]],
                [[0, ...MID], [0.46, 0, 4, 8, 'easeOutCubic'], [0.6, 0, 4, 10], [0.86, 0, 6, -58, 'easeInOutCubic'], [L, 0, 6, -64]],
                [[0, ...TIP], [0.5, 0, 4, 10, 'easeOutCubic'], [0.62, 0, 4, 10], [0.88, 0, 8, -48, 'easeInOutCubic'], [L, 0, 8, -52]],
                [[0, SHUT], [0.48, 1, 'easeOutBack'], [0.64, 1], [0.88, 0.7, 'easeInOutSine'], [L, 0.7]]),
            tail_1: { rotation: keys([0, 0, 0, 0], [0.42, -40, 0, 0, 'easeInOutSine'], [0.6, -42, 0, 0], [0.86, -28, 0, 0, 'easeInOutSine'], [L, -28, 0, 0]) },
            tail_3: { rotation: keys([0, 0, 0, 0], [0.46, 4, 0, 0, 'easeInOutSine'], [L, 4, 0, 0]) },
        });
    }
};
