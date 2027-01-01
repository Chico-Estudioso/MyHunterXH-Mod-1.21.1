// Cómo se mueve el Corazón Escarlata: todo le va al compás de un latido, tum-tum, que le corre por los tubos hasta el broche. Con calma se toma el pulso; con los nodos abiertos, el latido lo lleva a él;
// con ellos cerrados, apenas se tiene de pie. Cómo se escribe una postura, en jefe.js. Las manos van a su sitio con reach y la capa la mueve cloak, los dos también allí.
'use strict';
const { wave } = require('./taller'), { at } = require('./patas');
const { more, grip, of, cloak, reach } = require('./jefe');
const IO = 'easeInOutSine', OUT = 'easeOutQuad', IN = 'easeInQuad', BACK = 'easeOutBack', NONE = [0, 0, 0];

module.exports = (m, { beads }) => {
    require('./humano').animate(m, { k: 2 }); // los nombres y las duraciones de nen_npc; lo que venga después lo pisa
    const flip = ([x, y, z]) => [x, -y, -z], side = (n, v) => n === 'right' ? v : flip(v), other = n => n === 'right' ? 'left' : 'right';
    const arm = (n, a, f = 0, how = 'limp') => ({ [n + '_arm']: side(n, a), [n + '_forearm']: [f, 0, 0], [n + '_hand']: NONE, ...grip(n, how) }), both = (a, f, how) => ({ ...arm('right', a, f, how), ...arm('left', a, f, how) });
    const to = (n, spot, how, o) => ({ ...reach(m, n, spot, o), ...grip(n, how) }), flat = (list, out, size) => list.forEach(([b, v]) => out[b] = { scale: v.map(([t, k]) => [t, size(k)]) });

    // ── El latido ── beat: [segundos entre uno y otro, tamaño del corazón del broche, cuánto se hincha]. nodes: [abiertos, de 0 a 1]. eye: [tamaño del talismán en el pecho, lo abierto que está, hacia dónde mira].
    // palm: [tamaño del que lleva en la mano]. roots: [lo que han crecido las raíces]
    const OWN = { beat: [1, 1, 1], nodes: NONE, eye: [0, 1, 0], palm: NONE, roots: NONE, cape: NONE };
    const bump = (u, c, w) => { const d = ((u - c) % 1 + 1.5) % 1 - 0.5; return Math.exp(-((d / w) ** 2)); }, lub = u => bump(u, 0.1, 0.07) + 0.6 * bump(u, 0.36, 0.07); // tum-tum
    const FAR = { chest: 0, head: 1, right_arm: 1, left_arm: 1, right_forearm: 2, left_forearm: 2, right_hand: 3, left_hand: 3, right_leg: 1.5, left_leg: 1.5, right_shin: 2.6, left_shin: 2.6 };
    const dress = (out, times, info) => {
        const get = k => { const v = out[k] || [[0, OWN[k]]]; delete out[k]; return v; }, beat = get('beat'), nodes = get('nodes'), eye = get('eye'), palm = get('palm'), roots = get('roots'), P = beat[0][1][0], L = info.length, fine = [];
        for (let t = 0; t < L - 0.02; t += 0.04) fine.push(+t.toFixed(2)); fine.push(L);
        const shut = v => Math.max(0.01, v), put = (b, f) => { out[b] = { scale: fine.map(t => { const k = f(t); return [t, Array.isArray(k) ? k.map(shut) : [k, k, k].map(shut)]; }) }; };
        put('heart', t => { const [, s, a] = at(beat, t); return s * (1 + 0.24 * a * lub(t / P)); });
        for (const [n, list] of Object.entries(beads)) list.forEach((b, i) => put(b, t => { const [, s, a] = at(beat, t), k = (list.length - i) / (list.length + 1); return s * Math.min(1, a) * Math.min(1, 1.15 * (bump(t / P, 0.1 - 0.5 * (1 - k), 0.11) + 0.7 * bump(t / P, 0.36 - 0.5 * (1 - k), 0.11))); })); // del lomo al broche: llega justo cuando late
        for (const [b, far] of Object.entries(FAR)) put(b + '_nodes', t => { const k = at(nodes, info.loop === true ? t : Math.max(0, t - far * 0.05))[0], a = at(beat, t)[2], w = k * (1 + 0.07 * a * lub(t / P - far * 0.05)); return [w, k, w]; }); // se encienden del pecho a las manos y a los pies
        put('eye', t => at(eye, t)[0] * (1 + 0.06 * lub(t / P))); put('palm_eye', t => at(palm, t)[0]);
        out.eye_iris = { position: fine.map(t => [t, [at(eye, t)[2], 0, 0]]) };
        for (const b of ['eye_top', 'eye_low']) put(b, t => [1, 0.14 + 0.86 * (1 - at(eye, t)[1]), 1]); // los párpados crecen desde fuera hasta juntarse
        for (const n of ['right', 'left']) for (const [b, lag] of [['high', 0], ['low', 0.07]]) put(`${n}_root_${b}`, t => at(roots, Math.max(0, t - lag))[0]);
        // El lóbulo de la capa se levanta con el brazo
        for (const n of ['right', 'left']) if (!out[n + '_mantle']) out[n + '_mantle'] = { rotation: times.map(t => { const a = out[n + '_arm'] && out[n + '_arm'].rotation ? at(out[n + '_arm'].rotation, t) : NONE, k = n === 'right' ? 1 : -1; return [t, [Math.max(-8, Math.min(30, a[0] * 0.3)), 0, k * Math.max(0, Math.min(34, a[2] * k * 0.5 - 4))]]; }) };
        cloak(m, out, times, info, { columns: ['coat', 'right_coat', 'left_coat'].map(n => [n, n + '_mid', n + '_tip']) });
    };

    // ── En reposo se toma el pulso: la muñeca izquierda delante, y encima dos dedos de la otra mano ──
    const WRIST = to('left', [-3.6, 38.6, -10], 'open', { point: [1, 0.16, -0.3], palm: [0, 1, 0.1], pole: [-1, -0.9, 0.5] }), FEEL = dy => to('right', [3.4, 44 + dy, -11.4], 'claw', { point: [-0.9, -0.8, 0.1], palm: [-0.7, -0.7, 0.2], pole: [1, -0.3, 0.5] });
    const PULSE = { ...WRIST, ...FEEL(0) }, REST = { root: [0, -0.5, 0], right: [0, 0, 1], left: [0, 0, -1.4], body: [1, 0, 0], head: [-5, 5, 5], ...PULSE };
    const J = of(m, { rest: REST, split: { chest: 0.5 }, own: OWN, dress, toe: 11, heel: 5 }), go = (...a) => J.go(m, ...a), once = v => [[0, v]], still = p => Object.fromEntries(Object.entries(p).map(([b, v]) => [b, { rotation: once(v) }]));
    const DOWN = both([4, 0, 9], 12), WIDE = { right: [0, 0, 4], left: [0, 0, -5] };
    const lib = require('./gestos_jefe')(J, m, {});

    const I = 4, tap = lub; // cuatro latidos. Los dedos dan con cada uno; al tercero te mira, y sonríe
    const idle = (name, beat) => J.act(m, name, I, true, {
        root: wave(I, [0.15, 0.25, 0], { base: REST.root, turns: 2 }), right: once(REST.right), left: once(REST.left), body: { rotation: wave(I, [0.9, 0.5, 0.3], { base: REST.body, phase: 0.1 }) }, beat: once(beat), cape: wave(I, [1.4, 1, 0], { base: [1.5, 0.6, 0], turns: 1, phase: 0.3 }),
        head: J.rot([0, -5, 5, 5], [1.7, -7, 6, 6, IO], [2.1, 2, -3, -2, OUT], [3.2, 3, -4, -3, IO], [3.7, -5, 5, 5, IO], [I, -5, 5, 5]), jaw: J.rot([0, 0, 0, 0], [2.1, 0, 0, 0], [2.4, -5, 0, 0, OUT], [3.1, -4, 0, 0, IO], [3.5, 0, 0, 0, IO], [I, 0, 0, 0]),
        ...still(WRIST), ...still(FEEL(0)), right_fingers: { rotation: Array.from({ length: 81 }, (_, i) => [+(i * 0.05).toFixed(2), [0, 0, -20 - 16 * tap(i * 0.05)]]) }, right_index: { rotation: Array.from({ length: 81 }, (_, i) => [+(i * 0.05).toFixed(2), [0, 0, -14 - 16 * tap(i * 0.05)]]) },
    });
    idle('idle', [1, 1, 1]);
    go('neutral', m.animations.neutral.length, m.animations.neutral.loop, [0, {}], [m.animations.neutral.length, {}]);

    // ── Andar: despacio y con el pecho por delante, una mano cogida a la cadena de la capa. Cada pisada es un golpe del latido ──
    const W = 1.2, LAPEL = to('left', [-4.6, 47.6, -8.6], 'fist', { point: [0.5, 1, 0.1], palm: [0.4, 0, 1], pole: [-1, -1, 0.1] });
    const swing = (w, a, base, f) => ({ right_arm: { rotation: wave(w, [a, 0, 0], { base, phase: 0.25 }) }, right_forearm: { rotation: wave(w, [a * 0.35, 0, 0], { base: [f, 0, 0], phase: 0.3 }) }, right_hand: once(NONE) && { rotation: once(NONE) } });
    J.act(m, 'walk', W, true, { root: wave(W, [0, 0.6, 0], { base: [0, -1.4, 0], turns: 2, phase: 0.15 }), right: J.step(W, 9.5, 0, { lift: 3.4 }), left: J.step(W, 9.5, 0.5, { lift: 3.4 }), body: { rotation: wave(W, [0, 4, 1.2], { base: [3, 0, 0], phase: -0.25 }) }, head: { rotation: wave(W, [0, -3.4, -1], { base: [-2, 0, 0], phase: -0.22 }) },
        ...swing(W, 15, [2, 0, 10], 16), ...still(grip('right', 'limp')), ...still(LAPEL), beat: once([W, 1, 1]), cape: wave(W, [2.5, 1.5, 0], { base: [7, 1, 0], turns: 2, phase: 0.3 }) });

    // ── Nodos abiertos: se yergue, abre los brazos y el latido lo sacude. El ojo del pecho, de par en par ──
    const LIT = { nodes: [1, 0, 0], eye: [1, 1, 0], beat: [0.5, 1, 1.5] };
    const OPEN = { root: [0, -2.6, -1], ...WIDE, body: [5, 0, 0], head: [2, 0, 0], jaw: [-5, 0, 0], ...both([-4, 0, 36], 34, 'claw'), ...LIT, cape: [30, 14, 0] };
    const O = 3, shake = (amp, base, k = 1) => ({ rotation: Array.from({ length: 61 }, (_, i) => { const t = +(i * 0.05).toFixed(2), b = lub(t / 0.5); return [t, base.map((v, j) => v + amp[j] * b * k + Math.sin(2 * Math.PI * t / O + j) * amp[j] * 0.25 - (i === 60 ? 0 : 0))]; }) });
    J.act(m, 'idle_open', O, true, { root: Array.from({ length: 61 }, (_, i) => [+(i * 0.05).toFixed(2), [0, OPEN.root[1] + 0.7 * lub(i * 0.1), -1]]), right: once(OPEN.right), left: once(OPEN.left), body: shake([2.6, 0, 0], OPEN.body), head: shake([3, 1, 2], OPEN.head), jaw: { rotation: once(OPEN.jaw) },
        right_arm: shake([0, 0, 4], OPEN.right_arm), left_arm: shake([0, 0, -4], OPEN.left_arm), right_forearm: shake([5, 0, 0], OPEN.right_forearm), left_forearm: shake([5, 0, 0], OPEN.left_forearm), ...still(grip('right', 'claw')), ...still(grip('left', 'claw')),
        nodes: once([1, 0, 0]), beat: once(LIT.beat), eye: J.pos([0, 1, 1, 0], [0.9, 1, 1, 0], [1, 1, 1, -1, OUT], [1.6, 1, 1, -1], [1.7, 1, 1, 1, OUT], [2.3, 1, 1, 1], [2.4, 1, 0.1, 0, IN], [2.5, 1, 1, 0, OUT], [O, 1, 1, 0]), cape: wave(O, [7, 5, 0], { base: OPEN.cape, turns: 3, phase: 0.2 }) });
    // Andando: echado encima de ti, los brazos atrás y la capa volando
    const V = 0.8;
    J.act(m, 'walk_open', V, true, { root: wave(V, [0, 0.9, 0], { base: [0, -4.6, -1.5], turns: 2, phase: 0.15 }), right: J.step(V, 13, 0, { lift: 5 }), left: J.step(V, 13, 0.5, { lift: 5 }), body: { rotation: wave(V, [0, 6, 2], { base: [-20, 0, 0], phase: -0.25 }) }, head: { rotation: wave(V, [0, -5, -2], { base: [17, 0, 0], phase: -0.22 }) }, jaw: { rotation: once([-6, 0, 0]) },
        ...both([-34, 0, 26], 26, 'claw'), ...Object.fromEntries(['right', 'left'].flatMap(n => [[n + '_arm', { rotation: wave(V, [n === 'right' ? 12 : -12, 0, 0], { base: side(n, [-34, 0, 26]), phase: 0.25 }) }], [n + '_forearm', { rotation: once([30, 0, 0]) }], [n + '_hand', { rotation: once(NONE) }]])), ...still(grip('right', 'claw')), ...still(grip('left', 'claw')),
        nodes: once([1, 0, 0]), beat: once([0.4, 1, 1.5]), eye: once([1, 1, 0]), cape: wave(V, [6, 4, 0], { base: [40, 10, 0], turns: 2, phase: 0.3 }) });

    // ── Nodos cerrados: doblado sobre el pecho, con la mano en el ojo, que se le cierra. Un latido flojo de vez en cuando ──
    const CLUTCH = to('right', [4.2, 44.6, -10.4], 'claw', { point: [-1, 0.1, 0.1], palm: [0, 0, 1], pole: [1, -1, 0.2] }), DIM = { nodes: NONE, eye: [1, 0.3, 0], beat: [2, 0.8, 0.6] };
    const SHUT = { root: [0, -6.4, 1], right: [0, 0, 5], left: [0, 0, -7], body: [-27, 8, 3], head: [9, -6, 6], jaw: [-9, 0, 0], ...CLUTCH, ...arm('left', [26, 0, 12], 10, 'limp'), ...DIM };
    const gasp = k => more(SHUT, { root: [0, -6.4 + 1.1 * k, 1], body: [-27 + 6 * k, 8, 3], head: [9 - 5 * k, -6, 6], jaw: [-9 - 7 * k, 0, 0], left_arm: [26 - 5 * k, 0, -12] });
    go('idle_shut', 4, true, [0, SHUT], [0.7, gasp(1), IO], [1.5, SHUT, IO], [2.1, more(gasp(0.8), { eye: [1, 0.05, 0] }), IO], [2.9, more(SHUT, { eye: [1, 0.4, 0.6], head: [16, 4, 2] }), IO], [3.5, more(gasp(0.5), { eye: [1, 0.4, -0.6] }), IO], [4, SHUT, IO]);
    // Andando: arrastra la pierna izquierda
    const U = 1.6;
    J.act(m, 'walk_shut', U, true, { root: wave(U, [1, 0.9, 0], { base: [0, -6.6, 0.6], turns: 1, phase: 0.1 }), right: J.step(U, 6.6, 0, { lift: 2.4 }), left: J.step(U, 6.6, 0.5, { lift: 0.3, push: 10, roll: 2 }), body: { rotation: wave(U, [3, 3, 3], { base: [-26, 6, 2], phase: -0.2 }) }, head: { rotation: wave(U, [3, -2, -2], { base: [10, -4, 4], phase: -0.1 }) }, jaw: { rotation: wave(U, [3, 0, 0], { base: [-9, 0, 0] }) },
        ...still(CLUTCH), left_arm: { rotation: wave(U, [8, 0, 0], { base: [24, 0, -11], phase: 0.3 }) }, left_forearm: { rotation: once([12, 0, 0]) }, left_hand: { rotation: once(NONE) }, ...still(grip('left', 'limp')), nodes: once(NONE), beat: once([U, 0.8, 0.6]), eye: once([1, 0.25, 0]) });
    // De abiertos a cerrados, y al revés
    const BURST = more(OPEN, { root: [0, -4, 1], body: [17, 0, 0], head: [20, 0, 0], jaw: [-26, 0, 0], ...both([-10, 0, 66], 20, 'open'), cape: [62, 26, 0], beat: [0.5, 1.1, 1.6] }), FOLD = more(SHUT, { root: [0, -11, 1], body: [-46, 6, 2], head: [-4, 0, 0], jaw: [-4, 0, 0] });
    go('shut', 1, false, [0, OPEN], [0.14, more(OPEN, { root: [0, -3.4, 2], body: [12, 0, 0], head: [14, 0, 0], nodes: [1, 0, 0], jaw: [-20, 0, 0] }), OUT], [0.36, more(FOLD, { eye: [1, 0.6, 0] }), IN], [0.6, more(FOLD, { root: [0, -10, 1], head: [0, 0, 4] }), OUT], [1, SHUT, IO]);
    go('open', 0.9, false, [0, SHUT], [0.28, more(FOLD, { eye: [1, 0, 0] }), IO], [0.38, more(BURST, { nodes: NONE, cape: [20, 8, 0] }), BACK], [0.46, BURST], [0.62, more(BURST, { body: [14, 0, 0], head: [17, 0, 3] })], [0.9, OPEN, IO]);

    // ── Los golpes ──
    // Te busca el corazón: la garra derecha derecha al pecho, cierra el puño y tira. Pega en el tic 3
    const COCK = to('right', [12, 45.4, 3], 'claw', { point: [0, 0.35, -1], palm: [-0.3, -1, 0], pole: [0.6, 0, 1] }), STAB = to('right', [2.4, 46.4, -17.2], 'claw', { point: [0, 0.3, -1], palm: [0, -1, -0.2], pole: [1, -0.6, 0] }), RIP = to('right', [7.4, 42, -7.4], 'fist', { point: [-0.2, 0.9, -0.7], palm: [0, 0.5, 1], pole: [1, -0.6, 0.6] });
    const GUARD = to('left', [-7, 43, -8.4], 'claw', { point: [0.4, 0.8, -0.5], palm: [0.6, -0.2, -0.6], pole: [-1, -0.8, 0.4] });
    go('attack', 0.6, false, [0, {}], [0.08, { root: [0, -2, 1], ...WIDE, body: [3, -22, 0], head: [0, 18, 0], ...COCK, ...GUARD, cape: [6, 4, 0] }, OUT], [0.14, { root: [0, -4, -4], right: [0, 0, -4], left: [-14, 1, 7], body: [-12, 26, 0], head: [8, -22, 0], ...STAB, ...GUARD, cape: [14, 6, 0] }, IN],
        [0.2, { root: [0, -4, -4], right: [0, 0, -4], left: [-14, 1, 7], body: [-12, 30, 0], head: [8, -26, 0], ...STAB, ...grip('right', 'fist'), ...GUARD, cape: [22, 8, 0] }], [0.33, { root: [0, -2.4, 0], ...WIDE, body: [6, -12, 0], head: [-2, 8, 4], ...RIP, ...GUARD, cape: [10, 4, 0], beat: [1, 1.3, 1] }, OUT], [0.6, {}, IO]);
    // Su Nen: te ofrece la palma, y aprieta. Lo que aprieta es tuyo. Cae a la mitad, en el tic 10
    const OFFER = to('right', [10.4, 46.6, -12.4], 'open', { point: [0, 0.5, -1], palm: [0, 1, 0.5], pole: [1, -1, 0] }), CRUSH = to('right', [9.6, 48.4, -12], 'fist', { point: [0, 0.9, -0.5], palm: [0, 0.4, 1], pole: [1, -1, 0] }), BACKED = arm('left', [-26, 0, 20], 50, 'limp');
    go('cast', 1, false, [0, {}], [0.26, { root: [0, -0.8, 1], body: [5, 8, 0], head: [-6, -6, 6], ...OFFER, ...BACKED, cape: [8, 4, 0] }, OUT], [0.42, { root: [0, -0.8, 1], body: [6, 9, 0], head: [-9, -7, 9], ...OFFER, ...grip('right', 'claw'), ...BACKED, cape: [10, 4, 0], beat: [1, 1, 1] }, IO],
        [0.5, { root: [0, -3, -1], body: [-7, 10, 0], head: [2, -8, 3], ...CRUSH, ...BACKED, nodes: [1, 0, 0], beat: [1, 1.5, 1], cape: [26, 12, 0] }, IN], [0.68, { root: [0, -2.6, -1], body: [-6, 10, 0], head: [2, -8, 4], ...CRUSH, ...BACKED, nodes: [0.9, 0, 0], beat: [1, 1.3, 1], cape: [18, 8, 0] }, OUT], [0.84, { ...CRUSH, body: [-1, 5, 0], head: [-3, -2, 4], ...BACKED, nodes: NONE, cape: [6, 2, 0] }, IO], [1, {}, IO]);

    // ── A mitad de combate: saca el talismán de la capa, lo mira y se lo clava en el pecho. El corazón se para un instante, y vuelve siendo de otro ──
    const TUCK = to('right', [-1.6, 46, -7.6], 'pinch', { point: [-1, 0.1, 0.3], palm: [0, 0, 1], pole: [1, -0.6, 0.3] }), SHOW = to('right', [11.6, 51.6, -11], 'claw', { point: [0, 1, -0.1], palm: [-0.5, 0, -0.9], pole: [1, -1, 0] }), SLAM = to('right', [6.6, 45.6, -9.2], 'open', { point: [-1, 0, 0], palm: [0, 0, 1], pole: [1, -0.2, 0.2] });
    const HELD = { palm: [1, 0, 0] }, GONE = { palm: NONE }, SIDE = arm('left', [6, 0, 16], 20, 'claw');
    go('phase2', 2.6, false, [0, {}], [0.3, { body: [-4, 8, 0], head: [-10, 4, 0], ...TUCK, ...SIDE }, IO], [0.36, { body: [-4, 8, 0], head: [-10, 4, 0], ...TUCK, ...SIDE, palm: [0.6, 0, 0] }], [0.62, { root: [0, -0.6, 1], body: [6, -4, 0], head: [2, -24, 6], ...SHOW, ...SIDE, ...HELD, cape: [6, 3, 0] }, OUT], [0.9, { root: [0, -1, 1.4], body: [8, -6, 0], head: [4, -28, 10], ...SHOW, ...SIDE, ...HELD, cape: [8, 4, 0] }, IO],
        [1, { root: [0, -8, -1], ...WIDE, body: [-32, 4, 0], head: [-10, 0, 0], ...SLAM, ...SIDE, ...HELD, eye: [0.2, 1, 0], beat: [1, 0.2, 0] }, IN], [1.06, { root: [0, -9, -1], ...WIDE, body: [-35, 4, 0], head: [-14, 0, 0], ...SLAM, ...SIDE, ...GONE, eye: [1, 0.1, 0], beat: [1, 0.2, 0] }], [1.34, { root: [0, -9.4, -1], ...WIDE, body: [-36, 4, 0], head: [-16, 0, 0], ...SLAM, ...SIDE, ...GONE, eye: [1, 0.1, 0], beat: [1, 0.2, 0] }, IO],
        [1.46, { ...BURST, ...GONE }, BACK], ...[1.58, 1.7, 1.82, 1.94, 2.06].map((t, i) => [t, { ...BURST, ...GONE, head: [20 + (i % 2 ? 3 : -3), i % 2 ? 4 : -4, 0], body: [17 + (i % 2 ? 2 : -2), 0, 0], eye: [1, 1, i % 2 ? 0.8 : -0.8] }]), [2.6, { ...OPEN, ...GONE }, IO]);

    // ── Las raíces de la semilla: se dobla, le salen por la espalda y se clavan (26 tics). Levanta el puño, y brotan donde tú estás ──
    const HUNCH = { root: [0, -9, 0], ...WIDE, body: [-14, 0, 0], head: [-16, 0, 0], jaw: [-4, 0, 0], ...CLUTCH, ...to('left', [-4.6, 42, -9.4], 'claw', { point: [1, 0.2, 0.1], palm: [0, 0, 1], pole: [-1, -1, 0.2] }), ...DIM, eye: [1, 0.1, 0] }, SPREAD = { root: [0, -6, -1], ...WIDE, body: [0, 0, 0], head: [5, 0, 0], jaw: [-16, 0, 0], ...both([10, 0, 34], 44, 'claw'), ...DIM, eye: [1, 1, 0], roots: [1, 0, 0] };
    const LIFT = to('right', [13, 56, -9], 'fist', { point: [0.1, 1, 0], palm: [-0.5, 0, 0.9], pole: [1, -0.6, 0] });
    J.attack(m, 'roots', 26, [[0.3, more(HUNCH, { body: [-34, 0, 0] }), IO], [0.42, more(HUNCH, { body: [-36, 0, 0], roots: [0.05, 0, 0] })], [0.66, SPREAD, BACK], [1, more(SPREAD, { root: [0, -7, -1], ...to('right', [9, 36, -11], 'claw', { point: [0, -0.4, -1], palm: [0, 1, 0], pole: [1, -0.4, 0.6] }) }), IO]], 1.2,
        [[0.06, more(SPREAD, { root: [0, -3, -1], body: [3, 0, 0], ...LIFT }), IN], [0.34, more(SPREAD, { root: [0, -3.4, -1], body: [4, 0, 0], ...LIFT }), OUT], [0.5, more(SPREAD, { root: [0, -3.4, 0], body: [2, 0, 0], roots: [1, 0, 0] }), IO], [0.8, more(SHUT, { body: [-14, 0, 0], roots: [0.01, 0, 0] }), IN], [1.2, SHUT, IO]]);

    // ── Vencido: se le apagan los tubos, cae de rodillas y el talismán se le va de las manos, solo. Y se ríe. No muere ──
    const SEAT = { root: [0, -27.4, 2], right: [-164, -1.4, 2], left: [-164, -1.4, 2] }, LAPS = { ...to('right', [5, 39.6, -9.4], 'open', { point: [-0.2, 0.2, -1], palm: [0, 0.94, 0.34], pole: [1, -0.4, 0.6] }), ...to('left', [-5, 39.6, -9.4], 'open', { point: [0.2, 0.2, -1], palm: [0, 0.94, 0.34], pole: [-1, -0.4, 0.6] }) };
    const PROP = to('left', [-9, 36.4, -10], 'open', { point: [0, 0.56, -0.83], palm: [0, -0.83, -0.56], pole: [-1, 0.2, 0.6] }); // la mano en el suelo, para no caerse
    const DONE = { ...SEAT, body: [-20, 0, 0], head: [-12, 0, 4], ...LAPS, beat: [1, 0.55, 0.3], nodes: NONE, eye: [0, 0, 0] }, LAUGH = k => more(DONE, { body: [-10 + k, 0, 0], head: [16 + k * 1.5, 0, 6], jaw: [-16 - k * 2, 0, 0] });
    go('kneel', 4, true, [0, DONE], [1.2, more(DONE, { body: [-16, 0, 0], head: [-9, 0, 4] }), IO], [2.2, DONE, IO], [3.2, more(DONE, { body: [-17, 0, 0], head: [-8, 6, 3] }), IO], [4, DONE, IO]);
    go('death', 4, 'hold', [0, {}], [0.18, { root: [0, -3, 5], right: [0, 0, 9], body: [18, -8, 4], head: [20, 6, 6], jaw: [-24, 0, 0], ...both([-16, 0, 44], 36, 'open'), cape: [20, 10, 0], eye: [1, 1, 0], nodes: [1, 0, 0], beat: [1, 1, 1] }, OUT], [0.55, more(FOLD, { root: [0, -8, 2], eye: [1, 0.5, 0], nodes: [0.6, 0, 0], beat: [1, 1, 0.6] }), IO],
        [0.95, { ...SEAT, body: [-34, 0, 0], head: [-14, 0, 0], ...CLUTCH, ...PROP, eye: [1, 0.3, 0], beat: [1, 0.3, 0], cape: [14, 8, 0] }, IN], [1.3, { ...SEAT, root: [0, -27.8, 2], body: [-38, 0, 0], head: [-20, 0, 0], ...CLUTCH, ...PROP, eye: [1, 0, 0], beat: [1, 0.3, 0] }, OUT], [1.5, { ...SEAT, body: [-36, 0, 0], head: [-16, 0, 0], ...CLUTCH, ...PROP, eye: [0, 0, 0], palm: [1, 0, 0], beat: [1, 0.3, 0] }],
        [2, more(DONE, { palm: [1, 0, 0], beat: [1, 0.4, 0.1] }), IO], [2.35, more(DONE, { palm: [1, 0, 0] }), IO], [2.45, more(DONE, { palm: [0.02, 0, 0] })], [2.7, LAUGH(0), OUT], ...[2.82, 2.94, 3.06, 3.18, 3.3, 3.42].map((t, i) => [t, LAUGH(i % 2 ? 0 : 4)]), [4, DONE, IO]);

    // ── Con calma ──
    // Saludar: la mano al corazón, abre la capa con la otra y se inclina
    const HEART = to('right', [5, 47, -8.6], 'open', { point: [-1, 0.2, 0], palm: [0, 0, 1], pole: [1, -1, 0.2] }), BOW = { left: [0, 0, 5], right: [0, 0, -2], ...HEART, ...arm('left', [-12, 0, 52], 10, 'open') };
    go('greet', 1.8, false, [0, {}], [0.35, { ...BOW, body: [4, 0, 0], head: [-4, 0, 4], cape: [4, 10, 0] }, OUT], [0.75, { ...BOW, root: [0, -2, 2], body: [-34, 0, 0], head: [-6, 0, 0], cape: [4, 16, 0] }, IO], [1.15, { ...BOW, root: [0, -2, 2], body: [-34, 0, 0], head: [20, 0, 6], cape: [4, 16, 0] }, IO], [1.8, {}, IO]);
    // Hablar: dos dedos que marcan el compás de lo que dice, y la otra mano donde estaba, en su pulso
    const say = (n, list) => list.map(([t, y, o, e]) => [t, o ? { body: [y > 50 ? 3 : -3, n === 'right' ? -5 : 5, 0], head: [y > 50 ? 2 : -7, n === 'right' ? 4 : -4, 4], jaw: [-9, 0, 0], ...to(n, [(n === 'right' ? 11 : -11), y - 4, -11.4], o, { point: [0, 0.9, -0.6], palm: [n === 'right' ? -0.5 : 0.5, 0.2, 0.9], pole: [n === 'right' ? 1 : -1, -1, 0.2] }) } : {}, e]);
    for (const n of ['right', 'left']) go('talk_' + n, 1.7, false, ...say(n, [[0, 0, null], [0.3, 52, 'pinch', OUT], [0.48, 48.5, 'pinch', IN], [0.72, 52, 'pinch', IO], [0.9, 48, 'pinch', IN], [1.25, 49, 'open', OUT], [1.7, 0, null, IO]]));
    const LARGE = { body: [4, 0, 0], head: [6, 0, 6], jaw: [-9, 0, 0], ...to('right', [14, 46, -10], 'open', { point: [0.6, 0.2, -1], palm: [-0.2, 1, 0.2], pole: [1, -1, 0.4] }), ...to('left', [-14, 46, -10], 'open', { point: [-0.6, 0.2, -1], palm: [0.2, 1, 0.2], pole: [-1, -1, 0.4] }), cape: [3, 6, 0] };
    go('talk_both', 1.9, false, [0, {}], [0.4, LARGE, OUT], [0.95, more(LARGE, { head: [4, -6, 8], body: [6, 0, 0] }), IO], [1.2, { ...HEART, body: [-4, 0, 0], head: [-4, 0, 4], jaw: [-6, 0, 0], ...WRIST }, IN], [1.9, {}, IO]);

    // Los nombres comunes, por si el código los pide sin mirar qué es: a cada uno, el suyo que más se parezca
    J.copy(m, 'wind_gather', 'wind_roots'); J.copy(m, 'wind_crouch', 'wind_roots'); J.copy(m, 'hit_release', 'hit_roots');
};
