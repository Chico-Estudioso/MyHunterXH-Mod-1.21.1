// Cómo se mueve un cuerpo hecho de tramos: uno o varios cuellos con su cabeza, una cola que se arrastra y, si los hay, tentáculos a los lados.
// Da las siete animaciones de una bestia; lo que le dé carácter a cada una se escribe encima, como en cuatro_patas.js.
//
//     require('./por_tramos')(m, { necks: ['neck'], tail: 'tail', limbs: ['right_tentacle'] });
//
// Con varios cuellos, cada uno va a destiempo: la cabeza y la mandíbula de «neck_b» son head_b y jaw_b; las de «neck», head y jaw.
'use strict';
const { wave } = require('./taller');
const { both, keys } = require('./gestos');
const { onda, latigo, names } = require('./tramos');

const USUAL = {
    size: 1, necks: ['neck'], tail: 'tail', limbs: [],
    idle: { length: 4, neck: [2.4, 0, 1.6], tail: 7, limb: [0, 5, 7], look: 7 },
    walk: { length: 1.4, wave: 15, lag: 0.12 }, // avanza (largo del tramo / lag) píxeles por vuelta
    strike: { wind: 16, hit: -24 }, // lo que se recoge y lo que se estira cada tramo del cuello al pegar
};

module.exports = (m, character = {}) => {
    const c = Object.fromEntries(Object.entries(USUAL).map(([k, v]) => [k, v && v.constructor === Object ? { ...v, ...character[k] } : character[k] === undefined ? v : character[k]]));
    const has = new Set(m.bones.map(b => b.name)), S = c.size, all = n => names(n, m.bones.filter(b => new RegExp(`^${n}_\\d+$`).test(b.name)).length);
    const add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones: Object.fromEntries(Object.entries(bones).filter(([b]) => has.has(b))) }; };
    const move = (...list) => keys(...list.map(([t, x, y, z, e]) => [t, x * S, y * S, z * S, e]));
    const ends = n => ['head' + n.slice(4), 'jaw' + n.slice(4)], T = c.tail ? all(c.tail) : [], limb = n => all(n);
    // Lo mismo en cada cuello, el siguiente un poco más tarde
    const necks = make => Object.assign({}, ...c.necks.map((n, k) => make(all(n), ...ends(n), k)));
    const limbs = make => Object.assign({}, ...c.limbs.map((n, k) => { const b = make(limb(n), k); return n.includes('right') ? both(b) : b; }));
    // El giro que no se quiere en la cabeza se le quita a ella: el cuello se dobla y la cara sigue mirando al frente.
    const level = (list, bones, extra = 0) => {
        const times = bones[list[0]].rotation.map(k => k[0]);
        return times.map((t, i) => [t, [-list.reduce((s, b) => s + bones[b].rotation[i][1][0], 0) * 0.8 + (i && i < times.length - 1 ? extra : 0), 0, 0], bones[list[0]].rotation[i][2]]);
    };

    {
        const L = c.idle.length;
        add('idle', L, true, {
            body: { position: wave(L, [0, 0.25, 0], { turns: 2, base: [0, 0.25, 0] }), scale: wave(L, [0.012, 0.02, 0], { turns: 2, base: [1, 1, 1] }) },
            ...necks((list, head, jaw, k) => ({
                ...onda(list, L, c.idle.neck, { lag: 0.1, phase: k * 0.31 }),
                [head]: { rotation: wave(L, [3, c.idle.look, 2], { phase: 0.35 + k * 0.31 }) }, [jaw]: { rotation: wave(L, [1.5, 0, 0], { turns: 2, phase: k * 0.2, base: [-1.5, 0, 0] }) },
            })),
            ...onda(T, L, [0, c.idle.tail, 0], { lag: 0.09, grow: 0.06 }),
            ...limbs((list, k) => onda(list, L, c.idle.limb, { lag: 0.11, grow: 0.12, phase: k * 0.27 })),
        });
    }
    {
        const { length: L, wave: W, lag } = c.walk;
        add('walk', L, true, {
            body: { position: wave(L, [0.8, 0.2, 0], { base: [0, 0.2, 0] }), rotation: wave(L, [0, W * 0.4, 0], { phase: -0.1 }) },
            ...necks((list, head, jaw, k) => ({ ...onda(list, L, [1.5, 0, W * 0.16], { lag: 0.08, phase: k * 0.3 }), [head]: { rotation: wave(L, [2, W * 0.3, 0], { phase: 0.4 + k * 0.3 }) } })),
            ...onda(T, L, [0, W, 0], { lag, grow: 0.05 }),
            ...limbs((list, k) => onda(list, L, [0, W * 0.7, W * 0.5], { lag: 0.12, grow: 0.08, phase: k * 0.5 })),
        });
    }
    {
        // Se recoge en S (aviso), sale como un muelle y vuelve. Con varias cabezas, muerden una detrás de otra.
        const L = 1, HIT = 0.42, { wind, hit } = c.strike;
        add('attack', L, false, {
            body: { position: move([0, 0, 0, 0], [0.32, 0, 0, 2.5, 'easeInOutSine'], [HIT, 0, 0, -3, 'easeInQuad'], [0.56, 0, 0, -2.6], [L, 0, 0, 0, 'easeInOutSine']) },
            ...necks((list, head, jaw, k) => {
                const d = k * 0.1, n = latigo(list, L, { wind: [0.32 + d, wind], hit: [HIT + d, i => hit * (0.7 + 0.15 * i)], hold: 0.54 + d });
                return { ...n, [head]: { rotation: level(list, n, -6) }, [jaw]: { rotation: keys([0, 0, 0, 0], [0.3 + d, -34, 0, 0, 'easeOutQuad'], [HIT - 0.03 + d, -40, 0, 0], [HIT + 0.05 + d, 2, 0, 0, 'easeInQuad'], [L, 0, 0, 0, 'easeInOutSine']) } };
            }),
            ...latigo(T, L, { wind: [0.3, i => i ? 0 : -5], hit: [HIT + 0.04, i => i ? 0 : -1], lag: 0.02 }),
            ...limbs(list => latigo(list, L, { wind: [0.32, 10], hit: [HIT, -14], lag: 0.02 })),
        });
    }
    {
        const L = 1.4, OPEN = 0.62;
        add('cast', L, false, {
            body: { position: move([0, 0, 0, 0], [0.48, 0, 0, 1, 'easeInOutSine'], [OPEN, 0, 1.5, 0, 'easeOutBack'], [0.96, 0, 1, 0], [L, 0, 0, 0, 'easeInOutSine']) },
            ...necks((list, head, jaw) => {
                const n = latigo(list, L, { wind: [0.44, -13], hit: [OPEN, 9, 'easeOutBack'], hold: 0.98, lag: 0.012 });
                return { ...n, [head]: { rotation: level(list, n, 10) }, [jaw]: { rotation: keys([0, 0, 0, 0], [0.5, 0, 0, 0], [OPEN + 0.04, -40, 0, 0, 'easeOutQuad'], [0.96, -32, 0, 0], [1.24, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) } };
            }),
            ...Object.fromEntries(T.map((b, i) => [b, { rotation: keys([0, 0, 0, 0], [0.46, 0, i % 2 ? 9 : -5, 0, 'easeInOutSine'], [OPEN + i * 0.012, 0, i % 2 ? -6 : 5, 0, 'easeOutBack'], [0.98, 0, i % 2 ? -5 : 4, 0], [L, 0, 0, 0, 'easeInOutSine']) }])),
            ...limbs(list => latigo(list, L, { wind: [0.46, -18], hit: [OPEN, 14, 'easeOutBack'], hold: 0.98 })),
        });
    }
    {
        const L = 0.5, W = c.strike.wind;
        add('rush_wind', L, 'hold', {
            root: { scale: keys([0, 0.2, 0.2, 0.2], [0.26, 1.06, 1.06, 1.06, 'easeOutCubic'], [0.36, 1, 1, 1, 'easeInOutSine']), position: move([0, 0, 2, 22], [0.3, 0, 4, 0, 'easeOutCubic'], [L, 0, 4, 3, 'easeInOutSine']) },
            ...necks((list, head, jaw) => ({ ...Object.fromEntries(list.map((b, i) => [b, { rotation: keys([0, -16, 0, 0], [0.36 + i * 0.01, W, 0, 0, 'easeOutCubic'], [L, W * 1.1, 0, 0]) }])), [head]: { rotation: keys([0, 20, 0, 0], [0.4, -W * list.length * 0.8, 0, 0, 'easeOutCubic']) }, [jaw]: { rotation: keys([0, 0, 0, 0], [0.4, -34, 0, 0, 'easeOutQuad']) } })),
            ...onda(T, L, [0, 4, 0], { lag: 0.12 }), ...limbs(list => Object.fromEntries(list.map(b => [b, { rotation: keys([0, 0, 0, 0], [0.4, 12, 0, 0, 'easeOutCubic']) }]))),
        });
    }
    {
        // Un mordisco cada 0,15 s, cada uno por un lado; con varias cabezas se turnan. El último, con todo.
        const L = 1.5, BEAT = 0.15, W = c.strike.wind, H = c.strike.hit * 0.8, R = v => Math.round(v * 1000) / 1000;
        add('rush', L, 'hold', {
            root: { position: move([0, 0, 4, 3], [0.06, 0, 4, -3, 'easeInQuad'], [1.2, 0, 4.4, -4], [1.34, 0, 5, 4, 'easeInOutSine'], [1.42, 0, 3.6, -11, 'easeInCubic'], [L, 0, 3.6, -10]) },
            ...necks((list, head, jaw, k) => {
                const out = Object.fromEntries(list.map(b => [b, { rotation: [[0, [W * 1.1, 0, 0]]] }])), h = [[0, [-W * list.length * 0.8, 0, 0]]], j = [[0, [-34, 0, 0]]], n = c.necks.length;
                for (let b = k; b < 8; b += n) {
                    const t = b * BEAT, side = (b % 2 ? 1 : -1) * 5, back = Math.min(t + 0.06 + BEAT * n * 0.55, 1.28);
                    if (t > 0) { for (const x of list) out[x].rotation.push([R(t), [W, 0, 0], 'easeOutQuad']); h.push([R(t), [-W * list.length * 0.8, 0, 0], 'easeOutQuad']); j.push([R(t), [-36, 0, 0]]); }
                    list.forEach((x, i) => out[x].rotation.push([R(t + 0.07), [H * (0.7 + 0.15 * i), 0, side], 'easeInQuad']));
                    h.push([R(t + 0.07), [-H * list.length * 0.75, 0, 0], 'easeInQuad']);
                    j.push([R(t + 0.08), [0, 0, 0], 'easeInQuad']);
                    if (back < t + BEAT * n - 0.01) for (const x of list) out[x].rotation.push([R(back), [W * 0.7, 0, 0], 'easeOutQuad']);
                }
                for (const x of list) out[x].rotation.push([1.34, [W * 1.3, 0, 0], 'easeInOutSine'], [1.42, [H * 1.2, 0, 0], 'easeInCubic'], [L, [H * 1.1, 0, 0]]);
                h.push([1.34, [-W * list.length, 0, 0], 'easeInOutSine'], [1.42, [-H * list.length * 0.9, 0, 0], 'easeInCubic'], [L, [-H * list.length * 0.85, 0, 0]]);
                j.push([1.34, [-42, 0, 0], 'easeInOutSine'], [1.44, [0, 0, 0], 'easeInQuad'], [L, [0, 0, 0]]);
                const tidy = l => l.filter((v, i, a) => !i || v[0] > a[i - 1][0]);
                for (const x of list) out[x].rotation = tidy(out[x].rotation);
                return { ...out, [head]: { rotation: tidy(h) }, [jaw]: { rotation: tidy(j) } };
            }),
            ...onda(T, L, [0, 11, 0], { turns: 5, lag: 0.12 }), ...limbs(list => onda(list, L, [9, 6, 0], { turns: 5, lag: 0.14, base: [8, 0, 0] })),
        });
    }
    {
        // Se yergue, se enrosca y se te mete en la espalda como una flecha: los 34 píxeles que salta son los de FusedLooks.
        const L = 2, IN = 1;
        add('fuse', L, 'hold', {
            root: { position: keys([0, 0, 0, 0], [0.76, 0, 0, 0], [IN, 0, 10, -34, 'easeInQuad'], [L, 0, 10, -34]), scale: keys([0, 1, 1, 1], [0.8, 1, 1, 1], [IN, 0.12, 0.12, 0.12, 'easeInCubic'], [IN + 0.02, 0, 0, 0], [L, 0, 0, 0]) },
            ...necks((list, head, jaw) => ({
                ...Object.fromEntries(list.map((b, i) => [b, { rotation: keys([0, 0, 0, 0], [0.42 + i * 0.01, 9, 0, 0, 'easeOutBack'], [0.54, 8, 0, 0], [0.74 + i * 0.01, 17, 0, 0, 'easeInOutCubic'], [0.95, -20, 0, 0, 'easeInCubic'], [L, -20, 0, 0]) }])),
                [head]: { rotation: keys([0, 0, 0, 0], [0.42, -20, 0, 0, 'easeOutCubic'], [0.74, -60, 0, 0, 'easeInOutSine'], [IN, 50, 0, 0, 'easeInQuad'], [L, 50, 0, 0]) }, [jaw]: { rotation: keys([0, 0, 0, 0], [0.36, -34, 0, 0, 'easeOutQuad'], [0.7, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
            })),
            ...Object.fromEntries(T.map((b, i) => [b, { rotation: keys([0, 0, 0, 0], [0.42, 0, i % 2 ? 6 : -4, 0, 'easeInOutSine'], [0.74, 0, i % 2 ? 18 : -14, 0, 'easeInOutSine'], [0.95, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) }])),
            ...limbs(list => latigo(list, L, { wind: [0.42, 16, 'easeOutBack'], hit: [0.95, -20], hold: 1.1, lag: 0.01 })),
        });
    }
    return { add, move, necks, limbs, tail: T };
};
