// Gente sencilla: el cuerpo del jugador, con su misma textura de siempre, y cuatro detalles en volumen. Para quien no es una estrella: rasos, guardianes, instructores.
// Cada uno son dos archivos cortos: <id>.js, con los detalles, y pieles/<id>.py, con la pintura. Ver docs/blockbench/RECETA.md.
//
//     const { m, T, save } = require('./sencillo')('gon', { detail: 1, over: ['hat'], speed: 0.3, scale: 1, stance: { right_arm: [6, 0, 4] } });
//     m.box('head', 'pelo_1', [-4, 31, -4], [8, 3, 3], 'piel', { r: [20, 0, 0], o: [0, 31, 0] });     ← detalles; todo lo pinta pieles/<id>.py por su nombre. Lo que lleve right_, con m.mirror() al final no: usar pair()
//     T.hang(['capa_1', 'capa_2'], { tip: [0, 4, 3] });                                                ← lo que cuelga (tela.js), ya con las medidas de este tamaño
//     cloth('capa', 'body', [0, 23, 2.5], 8, [6, 6]);                                                             ← un paño que cuelga: de dónde, lo ancho y el largo de cada tramo
//     save();
//
// over: qué partes llevan la segunda capa de la skin (hat, jacket, sleeves, pants). speed: la del NPC en ModWorldNpcs, para que los pies no patinen. scale: a cuánto se dibujará en el juego.
// heel y toe: lo que sobresale el pie por detrás y por delante, si lleva botas.
// stance: cómo se planta, en grados por hueso. idle, walk, attack y cast son de aquí; las demás, de nen_npc. moves: { nombre: animación } para cambiar o añadir alguna.
'use strict';
const { Model, wave, round } = require('./taller'), h = require('./humano');
// Cada parte: dónde está, lo que mide, y su sitio en la skin de siempre, por dentro y por fuera
const PARTS = [['head', [-4, 24, -4], [8, 8, 8], [0, 0], 'hat', [32, 0], 0.5], ['body', [-4, 12, -2], [8, 12, 4], [16, 16], 'jacket', [16, 32], 0.25],
    ['right_arm', [4, 12, -2], [4, 12, 4], [40, 16], 'right_sleeve', [40, 32], 0.25], ['left_arm', [-8, 12, -2], [4, 12, 4], [32, 48], 'left_sleeve', [48, 48], 0.25],
    ['right_leg', [0, 0, -2], [4, 12, 4], [0, 16], 'right_pants', [0, 32], 0.25], ['left_leg', [-4, 0, -2], [4, 12, 4], [16, 48], 'left_pants', [0, 48], 0.25]];
const LEG = 12, RAD = Math.PI / 180, flip = v => [v[0], -v[1], -v[2]], other = n => n.replace(/(^|_)right(_|$)/, '$1left$2');

module.exports = (id, { tex = [128, 64], detail = 1, over = [], speed = 0.28, scale = 1, stance = {}, stride = 38, swing = 30, lean = 5, heel = 2.2, toe = 2.2, moves = {} } = {}) => {
    const m = new Model(id, tex);
    m.detail = detail;
    h.bones(m);
    for (const [bone, from, size, uv, name, uv2, i] of PARTS) {
        m.box(bone, bone, from, size, 'piel', { opt: { at: uv } });
        if (over.some(o => name.includes(o.replace(/s$/, '')))) m.box(bone, name, from, size, 'piel', { i, opt: { at: uv2 } });
    }
    const T = require('./tela').of(m, { floor: 0.25 }), hang = T.hang;
    T.hang = (names, o) => hang(names, { soft: 0.7, weight: 80, air: 3, wind: 9, thick: 0.3, error: 0.6, back: 9, ...o });
    for (const [s, k] of [['right', 1], ['left', -1]]) T.solid(s + '_leg', [2 * k, 12, 0], [2 * k, 1, 0], 2.3);
    T.solid('body', [0, 23, 0], [0, 13, 0], 2.4);
    // Una pieza y su pareja del otro lado, con su propia pintura
    const pair = (bone, name, from, size, mat = 'piel', o = {}) => {
        m.box(bone, name, from, size, mat, o);
        m.box(other(bone), other(name), [-from[0] - size[0], from[1], from[2]], size, mat, { ...o, r: o.r && flip(o.r), o: o.o && [-o.o[0], o.o[1], o.o[2]], opt: { ...o.opt, mirrored: true } });
    };

    // Un paño que cuelga: nombre, de qué hueso, el punto de arriba, lo ancho y el largo de cada tramo. turn: de lado. deep: lo gordo, para el pelo
    const cloth = (name, parent, [x, y, z], wide, lengths, { turn = false, deep = 1, ...more } = {}) => {
        const names = [], W = Array.isArray(wide) ? wide : lengths.map(() => wide), side = W[0] / 2;
        lengths.forEach((l, i) => {
            const b = `${name}_${i + 1}`, w = W[i];
            m.bone(b, names[i - 1] || parent, [x, y, z]);
            m.box(b, b, turn ? [x - deep / 2, y - l - 0.2, z - w / 2] : [x - w / 2, y - l - 0.2, z - deep / 2], turn ? [deep, l, w] : [w, l, deep], 'piel', { i: 0.12 - i * 0.05 });
            names.push(b); y -= l;
        });
        T.hang(names, { tip: [x, y, z], soft: 0.72, weight: 170, air: 7, wind: 12, side: turn ? [0, 0, side] : [side, 0, 0], ...more });
        return names;
    };
    const at = (b, v = [0, 0, 0], k = 1) => v.map((x, i) => round(x + (stance[b] || [0, 0, 0])[i] * k));
    // La cadera, a la altura justa para que el pie de apoyo toque el suelo con el talón o con la punta, según hacia dónde vaya la pierna
    const low = a => LEG * Math.cos(a * RAD) + (a > 0 ? heel : toe) * Math.sin(Math.abs(a) * RAD), stand = (...legs) => round(Math.max(...legs.map(low)) - LEG);
    const still = b => ({ rotation: [[0, at(b)]] });
    const basics = () => {
        const A = m.animations, pose = (L, list, bones = {}) => { // list: [segundo, { hueso: [x, y, z], up: [x, y, z] de root }, curva]. Lo que no se dice, como se planta
            const names = ['body', 'head', 'right_arm', 'left_arm', 'right_leg', 'left_leg'], out = { ...bones };
            for (const b of names) out[b] = { ...(out[b] || {}), rotation: list.map(([t, p, e]) => [t, at(b, p[b]), e]) };
            out.root = { position: list.map(([t, p, e]) => { const up = p.up || [0, 0, 0]; return [t, [up[0], round(up[1] + stand(at('right_leg', p.right_leg)[0], at('left_leg', p.left_leg)[0])), up[2]], e]; }) };
            return { length: L, loop: false, bones: out };
        };
        // Quieto: respira, cambia el peso y mira a un lado y a otro. Cada cosa a su ritmo, para que no parezca una máquina
        const I = 4;
        A.idle = { length: I, loop: true, bones: {
            body: { position: wave(I, [0, 0.22, 0], { turns: 2 }), rotation: wave(I, [0.9, 1.6, 0.7], { base: at('body'), phase: 0.1 }) },
            head: { rotation: [[0, at('head')], [0.9, at('head', [1, 9, 1]), 'easeInOutSine'], [1.7, at('head', [0, 8, 1]), 'easeInOutSine'], [2.5, at('head', [-2, -7, -1]), 'easeInOutSine'], [3.3, at('head', [-1, -6, -1]), 'easeInOutSine'], [I, at('head'), 'easeInOutSine']] },
            right_arm: { rotation: wave(I, [2.4, 0, 1.6], { base: at('right_arm'), phase: 0.18, turns: 2 }) }, left_arm: { rotation: wave(I, [-2, 0, -1.6], { base: at('left_arm'), phase: 0.26, turns: 2 }) },
            right_leg: still('right_leg'), left_leg: still('left_leg'), root: { position: [[0, [0, stand(at('right_leg')[0], at('left_leg')[0]), 0]]] },
        } };
        // Andando: el pie de apoyo va hacia atrás a la velocidad a la que avanza y la cadera baja lo justo, así que no patina ni se hunde
        const reach = LEG * Math.sin(stride * RAD), pace = speed * speed / 0.454 * 20 * 16, W = round(Math.max(0.4, 4 * reach * scale / pace), 2), N = 16, keys = f => Array.from({ length: N + 1 }, (_, i) => [round(W * i / N, 4), f((i % N) / N).map(v => round(v)), 'linear']);
        const leg = u => u < 0.5 ? { a: Math.asin(reach * (1 - 4 * u) / LEG) / RAD, up: 0 } : { a: -stride * Math.cos((u - 0.5) * 2 * Math.PI), up: 1.5 * Math.sin((u - 0.5) * 2 * Math.PI) }, hip = u => stand(leg(u % 0.5).a, u % 0.5 === 0 ? -stride : leg(u % 0.5).a);
        const wag = (u, lag = 0) => Math.cos(2 * Math.PI * (u - lag));
        A.walk = { length: W, loop: true, bones: {
            root: { position: keys(u => [0, hip(u), 0]) },
            right_leg: { rotation: keys(u => [leg(u).a, 0, 0]), position: keys(u => [0, leg(u).up, 0]) }, left_leg: { rotation: keys(u => [leg((u + 0.5) % 1).a, 0, 0]), position: keys(u => [0, leg((u + 0.5) % 1).up, 0]) },
            body: { rotation: keys(u => at('body', [-lean + 1.2 * Math.cos(4 * Math.PI * u), -6 * wag(u, 0.03), 1.2 * Math.sin(2 * Math.PI * u)], 0.5)) },
            head: { rotation: keys(u => at('head', [lean * 0.7 - 1.5 * Math.cos(4 * Math.PI * (u - 0.06)), 5 * wag(u, 0.05), 0], 0.5)) },
            right_arm: { rotation: keys(u => at('right_arm', [-swing * wag(u, 0.06), 0, 2], 0.6)) }, left_arm: { rotation: keys(u => at('left_arm', [swing * wag(u, 0.06), 0, -2], 0.6)) },
        } };
        T.take({ air: [[0, [0, 0, 42]], [W, [0, 0, 42]]] }, { name: 'walk' });
        // De cerca: echa el hombro atrás, pega en el tic 3 con todo el cuerpo detrás, y vuelve
        A.attack = pose(0.6, [[0, {}], [0.09, { body: [3, -26, 2], head: [0, 22, 0], right_arm: [-34, 0, 20], left_arm: [44, 0, 6], right_leg: [-10, 0, 0], left_leg: [8, 0, 0] }, 'easeOutQuad'],
            [0.15, { body: [-13, 30, -3], head: [8, -24, 0], right_arm: [98, -12, -6], left_arm: [-26, 0, -14], right_leg: [-20, 0, 0], left_leg: [20, 0, 0], up: [0, 0, -1.2] }, 'easeInQuad'],
            [0.25, { body: [-15, 34, -3], head: [9, -26, 0], right_arm: [90, -14, -10], left_arm: [-30, 0, -16], right_leg: [-22, 0, 0], left_leg: [22, 0, 0], up: [0, 0, -1.5] }, 'easeOutQuad'], [0.6, {}, 'easeInOutSine']]);
        // De lejos: lo recoge en el pecho, y lo suelta en el tic 10
        A.cast = pose(1, [[0, {}], [0.28, { body: [8, -8, 0], head: [-8, 6, 0], right_arm: [58, 34, -6], left_arm: [58, -34, 6], right_leg: [-6, 0, 2], left_leg: [6, 0, -2] }, 'easeOutQuad'], [0.42, { body: [10, -9, 0], head: [-9, 7, 0], right_arm: [54, 38, -8], left_arm: [54, -38, 8], right_leg: [-7, 0, 2], left_leg: [7, 0, -2] }, 'easeInOutSine'],
            [0.5, { body: [-12, 0, 0], head: [9, 0, 0], right_arm: [98, 12, 0], left_arm: [98, -12, 0], right_leg: [-16, 0, 2], left_leg: [16, 0, -2], up: [0, 0, -0.8] }, 'easeInQuad'],
            [0.58, { body: [-5, 0, 0], head: [5, 0, 0], right_arm: [110, 14, 4], left_arm: [110, -14, -4], right_leg: [-15, 0, 2], left_leg: [15, 0, -2], up: [0, 0, -0.3] }, 'easeOutQuad'], [0.72, { body: [-8, 0, 0], head: [6, 0, 0], right_arm: [95, 12, 2], left_arm: [95, -12, -2], right_leg: [-15, 0, 2], left_leg: [15, 0, -2], up: [0, 0, -0.5] }, 'easeInOutSine'], [1, {}, 'easeInOutSine']]);
        Object.assign(A, typeof moves === 'function' ? moves({ pose, at, wave, W }) : moves);
    };
    const save = (sheets = []) => {
        m.pack([...sheets, /./]);
        h.animate(m, { boss: false });
        basics();
        T.all();
        m.save(process.argv[2]);
    };
    return { m, T, pair, cloth, save };
};
