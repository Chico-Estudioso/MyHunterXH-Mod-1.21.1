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
// build: otras medidas. SLIM, el brazo de tres píxeles de las skins finas; KID, un niño, con la cabeza grande para su cuerpo; o { leg: 12, torso: [10, 12, 5], arm: [5, 12, 5] } para un grandullón. La skin de siempre se ajusta sola: se quitan o se repiten filas, sin estirar un píxel.
//     spike('right_pelo_1', [3, 30, 0], 6, 3, [10, 0, -30])                                                      ← un mechón en punta: de dónde sale, largo, ancho y hacia dónde. Con right_, también el del otro lado
// hold: los brazos que llevan algo agarrado y no se balancean al andar, como ['right_arm', 'left_arm'] con un escudo o una flauta
// zurdo: pega con la izquierda, para quien tiene ahí el brazo bueno.
// flota: los píxeles que va por encima del suelo, para quien no pisa. Anda deslizándose, y en las demás animaciones no se agacha ni mueve las piernas.
// stance: cómo se planta, en grados por hueso. idle, walk, attack y cast son de aquí; las demás, de nen_npc. moves: { nombre: animación } para cambiar o añadir alguna.
'use strict';
const { Model, wave, round } = require('./taller'), h = require('./humano');
// Cada parte: dónde está, lo que mide, y su sitio en la skin de siempre, por dentro y por fuera
const USUAL = { leg: 12, torso: [8, 12, 4], arm: [4, 12, 4] }, SLIM = { leg: 12, torso: [8, 12, 4], arm: [3, 12, 4] }, KID = { leg: 9, torso: [8, 10, 4], arm: [3, 10, 4] };
const parts = ({ leg, torso: [w, h, d], arm: [a, b, c] }) => [['head', [-4, leg + h, -4], [8, 8, 8], [0, 0], 'hat', [32, 0], 0.5], ['body', [-w / 2, leg, -d / 2], [w, h, d], [16, 16], 'jacket', [16, 32], 0.25],
    ['right_arm', [w / 2, leg + h - b, -c / 2], [a, b, c], [40, 16], 'right_sleeve', [40, 32], 0.25], ['left_arm', [-w / 2 - a, leg + h - b, -c / 2], [a, b, c], [32, 48], 'left_sleeve', [48, 48], 0.25],
    ['right_leg', [0, 0, -2], [4, leg, 4], [0, 16], 'right_pants', [0, 32], 0.25], ['left_leg', [-4, 0, -2], [4, leg, 4], [16, 48], 'left_pants', [0, 48], 0.25]];
const RAD = Math.PI / 180, flip = v => [v[0], -v[1], -v[2]], other = n => n.replace(/(^|_)right(_|$)/, '$1left$2');

module.exports = (id, { tex = [128, 64], detail = 1, over = [], speed = 0.28, scale = 1, stance = {}, stride = 38, swing = 30, lean = 5, heel = 2.2, toe = 2.2, moves = {}, hold = [], flota = 0, zurdo = false, build = USUAL } = {}) => {
    const LEG = build.leg, [TW, TH, TD] = build.torso, NECK = LEG + TH, fits = s => s[1] <= 12 && s[0] <= 8 && s[2] <= (s[1] === 8 ? 8 : 4);
    const m = new Model(id, tex);
    m.detail = detail;
    h.bones(m);
    if (build !== USUAL) for (const b of m.bones) b.pivot = { root: [0, 0, 0], body: [0, LEG, 0], head: [0, NECK, 0], right_arm: [TW / 2 + 1, NECK - 2, 0], left_arm: [-TW / 2 - 1, NECK - 2, 0], right_leg: [2, LEG, 0], left_leg: [-2, LEG, 0] }[b.name];
    for (const [bone, from, size, uv, name, uv2, i] of parts(build)) {
        const at = p => fits(size) ? { at: p } : {}; // si no cabe en su sitio de la skin, donde haya hueco
        m.box(bone, bone, from, size, 'piel', { opt: at(uv) });
        if (over.some(o => name.includes(o.replace(/s$/, '')))) m.box(bone, name, from, size, 'piel', { i, opt: at(uv2) });
    }
    const T = require('./tela').of(m, { floor: 0.25 }), hang = T.hang;
    T.hang = (names, o) => hang(names, { soft: 0.7, weight: 80, air: 3, wind: 9, thick: 0.3, error: 0.6, back: 9, ...o });
    for (const [s, k] of [['right', 1], ['left', -1]]) T.solid(s + '_leg', [2 * k, LEG, 0], [2 * k, 1, 0], 2.3);
    T.solid('body', [0, NECK - 1, 0], [0, LEG + 1, 0], TD / 2 + 0.4);
    // Una pieza y su pareja del otro lado, con su propia pintura
    const pair = (bone, name, from, size, mat = 'piel', o = {}) => {
        m.box(bone, name, from, size, mat, o);
        m.box(other(bone), other(name), [-from[0] - size[0], from[1], from[2]], size, mat, { ...o, r: o.r && flip(o.r), o: o.o && [-o.o[0], o.o[1], o.o[2]], opt: { ...o.opt, mirrored: true } });
    };

    // Un mechón en punta: se estrecha de dos en dos píxeles, así que uno de cinco lleva tres piezas
    const spike = (name, [x, y, z], len, wide, r, { deep = wide, parent = 'head' } = {}) => {
        const put = name.startsWith('right_') ? pair : (...a) => m.box(...a), steps = Math.max(2, Math.ceil(wide / 2)), o = { r, o: [x, y, z] };
        for (let i = 0, from = -1; i < steps; i++) {
            const to = Math.round(len * (steps === 2 ? [0.55, 1] : [0.45, 0.78, 1])[i]), w = Math.max(1, wide - 2 * i), d = Math.max(1, deep - 2 * i);
            put(parent, name + ['', '_punta', '_punta_2'][i], [x - w / 2, y + from, z - d / 2], [w, to - from, d], 'piel', o);
            from = to - 1;
        }
    };

    // Un paño que cuelga: nombre, de qué hueso, el punto de arriba, lo ancho y el largo de cada tramo. turn: de lado. deep: lo gordo, para el pelo. tilt: [x, 0, z], los grados que se abre hacia fuera de pie, como una falda con vuelo
    const cloth = (name, parent, [x, y, z], wide, lengths, { turn = false, deep = 1, tilt = null, i: fat = 0.12, muerde = 0.04, ...more } = {}) => { // muerde: lo que se mete cada tramo en el de antes; en un hilo, que se dobla mucho, más
        const names = [], W = Array.isArray(wide) ? wide : lengths.map(() => wide), side = W[0] / 2, [tx, , tz] = (tilt || [0, 0, 0]).map(v => v * RAD), go = [Math.sin(tz), -Math.cos(tx) * Math.cos(tz), -Math.sin(tx)];
        lengths.forEach((l, i) => {
            // Un paño fino, encogido, dejaría hueco entre tramo y tramo: cada uno sube lo justo para morder al de antes
            const b = `${name}_${i + 1}`, w = W[i], junta = i ? Math.max(0, muerde - 2 * fat + (2 * i - 1) * 0.05) : 0;
            if (junta > 0.01) { x = round(x - (tilt ? go[0] : 0) * junta); y = round(y - (tilt ? go[1] : -1) * junta); z = round(z - (tilt ? go[2] : 0) * junta); }
            m.bone(b, names[i - 1] || parent, [x, y, z]);
            m.box(b, b, turn ? [x - deep / 2, y - l - 0.2, z - w / 2] : [x - w / 2, y - l - 0.2, z - deep / 2], turn ? [deep, l, w] : [w, l, deep], 'piel', { i: round(fat - i * 0.05), ...(tilt && { r: tilt, o: [x, y, z] }) });
            names.push(b);
            if (tilt) { x = round(x + go[0] * l); y = round(y + go[1] * l); z = round(z + go[2] * l); } else y -= l;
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
        // Quien flota lo hace también en lo que tiene un principio y un final
        const alza = (a, k = 0.25) => { const r = a.bones.root = a.bones.root || {}; if (flota && r.position) r.position = r.position.map(([t, p, e]) => [t, [p[0], round(flota + p[1] * k), p[2]], e]); return a; };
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
        for (const b of hold) A.walk.bones[b] = { rotation: wave(W, [2.5, 0, 0], { base: at(b), turns: 2, phase: 0.1 }) };
        T.take({ air: [[0, [0, 0, 42]], [W, [0, 0, 42]]] }, { name: 'walk' });
        // De cerca: echa el hombro atrás, pega en el tic 3 con todo el cuerpo detrás, y vuelve
        A.attack = pose(0.6, [[0, {}], [0.09, { body: [3, -26, 2], head: [0, 22, 0], right_arm: [-34, 0, 20], left_arm: [44, 0, 6], right_leg: [-10, 0, 0], left_leg: [8, 0, 0] }, 'easeOutQuad'],
            [0.15, { body: [-13, 30, -3], head: [8, -24, 0], right_arm: [98, -12, -6], left_arm: [-26, 0, -14], right_leg: [-20, 0, 0], left_leg: [20, 0, 0], up: [0, 0, -1.2] }, 'easeInQuad'],
            [0.25, { body: [-15, 34, -3], head: [9, -26, 0], right_arm: [90, -14, -10], left_arm: [-30, 0, -16], right_leg: [-22, 0, 0], left_leg: [22, 0, 0], up: [0, 0, -1.5] }, 'easeOutQuad'], [0.6, {}, 'easeInOutSine']]);
        if (zurdo) { // el mismo golpe, en el espejo, pero volviendo a su postura de siempre
            const B = A.attack.bones, par = b => b.startsWith('left_') ? b.replace('left', 'right') : b.replace('right', 'left'), gira = ([t, p, e], b) => [t, p.map((v, i) => round(at(b)[i] + (i ? -1 : 1) * (v - at(par(b))[i]))), e];
            A.attack.bones = Object.fromEntries(Object.keys(B).map(b => [b, b === 'root' ? B.root : { rotation: B[par(b)].rotation.map(k => gira(k, b)) }]));
        }
        // De lejos: lo recoge en el pecho, y lo suelta en el tic 10
        A.cast = pose(1, [[0, {}], [0.28, { body: [8, -8, 0], head: [-8, 6, 0], right_arm: [58, 34, -6], left_arm: [58, -34, 6], right_leg: [-6, 0, 2], left_leg: [6, 0, -2] }, 'easeOutQuad'], [0.42, { body: [10, -9, 0], head: [-9, 7, 0], right_arm: [54, 38, -8], left_arm: [54, -38, 8], right_leg: [-7, 0, 2], left_leg: [7, 0, -2] }, 'easeInOutSine'],
            [0.5, { body: [-12, 0, 0], head: [9, 0, 0], right_arm: [98, 12, 0], left_arm: [98, -12, 0], right_leg: [-16, 0, 2], left_leg: [16, 0, -2], up: [0, 0, -0.8] }, 'easeInQuad'],
            [0.58, { body: [-5, 0, 0], head: [5, 0, 0], right_arm: [110, 14, 4], left_arm: [110, -14, -4], right_leg: [-15, 0, 2], left_leg: [15, 0, -2], up: [0, 0, -0.3] }, 'easeOutQuad'], [0.72, { body: [-8, 0, 0], head: [6, 0, 0], right_arm: [95, 12, 2], left_arm: [95, -12, -2], right_leg: [-15, 0, 2], left_leg: [15, 0, -2], up: [0, 0, -0.5] }, 'easeInOutSine'], [1, {}, 'easeInOutSine']]);
        if (flota) {
            for (const a of Object.values(A)) {
                const r = (alza(a).bones.root), L = a.length;
                if (a.loop || !r.position) r.position = wave(L, [0, 0.9, 0], { turns: Math.max(1, Math.round(L / 3)), base: [0, flota, 0] });
                for (const b of ['right_leg', 'left_leg']) if (a.bones[b]) { delete a.bones[b].position; if (a.bones[b].rotation) a.bones[b].rotation = a.bones[b].rotation.map(([t, p, e]) => [t, p.map((v, i) => round(stance[b] ? stance[b][i] + (v - stance[b][i]) * 0.3 : v * 0.3)), e]); }
            }
            const F = 2;
            A.walk = { length: F, loop: true, bones: {
                root: { position: wave(F, [0, 0.7, 0], { base: [0, flota, 0] }) }, body: { rotation: wave(F, [1.2, 2, 1.4], { base: at('body', [-lean * 1.6, 0, 0]), phase: 0.1 }) }, head: { rotation: wave(F, [1, 2, 0], { base: at('head', [lean, 0, 0]), phase: 0.2 }) },
                right_arm: { rotation: wave(F, [3, 0, 2], { base: at('right_arm', [-6, 0, 3]), phase: 0.15 }) }, left_arm: { rotation: wave(F, [3, 0, -2], { base: at('left_arm', [-6, 0, -3]), phase: 0.25 }) },
                right_leg: { rotation: wave(F, [4, 0, 0], { base: at('right_leg', [-9, 0, 0]) }) }, left_leg: { rotation: wave(F, [4, 0, 0], { base: at('left_leg', [-9, 0, 0]), phase: 0.3 }) },
            } };
            T.take({ air: [[0, [0, 0, 34]], [F, [0, 0, 34]]] }, { name: 'walk' });
        }
        Object.assign(A, typeof moves === 'function' ? moves({ pose: (...q) => alza(pose(...q), 1), at, wave, W }) : moves);
    };
    const save = (sheets = []) => {
        m.pack([...sheets, /./]);
        h.animate(m, { boss: false, k: LEG / 12 });
        basics();
        T.all();
        m.save(process.argv[2]);
    };
    return { m, T, pair, cloth, spike, save, stance, size: { LEG, TW, TH, TD, NECK, arm: build.arm } };
};
Object.assign(module.exports, { KID, SLIM });
