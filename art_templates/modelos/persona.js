// Lo que se repite al hacer a una persona, a 32 px por bloque: el esqueleto, las piezas, las manos y los ojos. La silueta, la ropa y el pelo son de cada uno.
//
//     const P = require('./persona')(m, { cape: 'cloth', horn: 'husk' });     ← de qué material es cada color de m.paint; lo que no se diga, según su nombre
//     P.skeleton({ hip: [3.8, 33, 0], knee: […], … });                            ← los huesos, con los nombres de siempre. Las medidas se dicen solo aquí: jefe.js las lee de m.size
//     P.cube('chest', 'pec', [2, 45, -3], [3, 4, 2], 'skin', [4, 6, 0], P.tan(0.05));   P.limb(hueso, nombre, desde, hasta, ancho, fondo, color);   P.spot(…) ← sin sombra: ojos, uñas, rayas
//     P.sides((n, k, at) => …)                                                    ← una vez por lado: n, 'right' o 'left'; at(punto), el punto de ese lado
//     P.hand(n, { palm: 'teal', digits: 'skin', nail: 'dark', count: 3 });        P.eyes({ at: [1.9, 53.4, -3.8], … });
//     P.rings('body', 'waist', [0, 43, 0], [0, 38, 0], 9, 6, 'band', 5);           ← una venda o un puño a rayas: anillos apilados
//     P.lock('head', [[0, 60, -3], …, punta], 4, 'hair');                         ← un mechón que pasa por esos puntos y acaba en punta
//     P.mark('chest', 'spade', [-3, 47, -5], P.SUITS.spade, 0.8, 'ink');          ← un dibujo a puntos sobre la ropa o la piel: '#' pinta y '.' no
//     m.paint = { skin: P.ramp('a6bf7e'), … }                                     ← seis tonos a partir de uno: la sombra se va al azul y la luz al amarillo
'use strict';
const c = require('./curvas'), s = require('./serpiente');
const MATS = { skin: 'stalk', hair: 'hair', fur: 'burr', cloth: 'cloth', shell: 'husk', metal: 'metal', gold: 'gold', maw: 'maw', dark: 'light', white: 'light', eye: 'light', ink: 'light', nail: 'light' };
const mir = (v, k) => [v[0] * k, v[1], v[2]], tan = (shade, more = {}) => ({ opt: { shade, ...more } });
const rnd = i => { const v = Math.sin(i * 127.1 + 9.1) * 43758.5453; return v - Math.floor(v); };

const ramp = (hex, { n = 6, dark = 0.22, light = 1.3, cold = 0.12 } = {}) => {
    const mid = [0, 2, 4].map(i => parseInt(hex.slice(i, i + 2), 16)), at = Math.round((n - 1) * 0.6);
    return Array.from({ length: n }, (_, i) => {
        const k = i <= at ? dark + (1 - dark) * i / at : 1 + (light - 1) * (i - at) / (n - 1 - at), warm = i <= at ? -cold * (1 - i / at) : cold * 0.5 * (i - at) / (n - 1 - at);
        return mid.map((v, j) => Math.max(0, Math.min(255, Math.round(v * k * (1 + warm * [1, 0, -1][j]) + (k > 1 ? (255 - v) * (k - 1) * 0.6 : 0)))).toString(16).padStart(2, '0')).join('');
    });
};

// Los palos de la baraja y otras marcas, para mark
const SUITS = {
    club: ['..###..', '..###..', '..###..', '#######', '#######', '...#...', '..###..'], spade: ['...#...', '..###..', '.#####.', '#######', '#######', '.#.#.#.', '..###..'],
    heart: ['.##.##.', '#######', '#######', '.#####.', '..###..', '...#...'], diamond: ['...#...', '..###..', '.#####.', '.#####.', '..###..', '...#...'], star: ['..#..', '#####', '.###.', '#...#'], drop: ['.#.', '.#.', '###', '###', '.#.'],
};

module.exports = (m, mats = {}) => {
    const MAT = { ...MATS, ...mats }, SIDES = [['right', 1], ['left', -1]];
    let count = 0;
    const id = name => `${name}_${++count}`, mat = (paint, o) => o.mat || MAT[paint] || 'stalk';
    const opts = (paint, o) => ({ ...o, sheet: o.sheet || paint, opt: { paint, ...o.opt } });
    const cube = (bone, name, mid, size, paint, r = [0, 0, 0], o = {}) => m.box(bone, id(name), mid.map((v, i) => v - size[i] / 2), size, mat(paint, o), { r, o: mid, ...opts(paint, o) });
    const spot = (bone, name, mid, size, paint, r = [0, 0, 0], o = {}) => m.flat(bone, id(name), mid.map((v, i) => v - size[i] / 2), size, 'light', { r, o: mid, ...opts(paint, { sheet: 'light', ...o }) });
    // El giro que lleva una pieza que cuelga recta a ir de a a b, sin que se retuerza
    const frame = (a, b) => { const v = c.less(b, a), L = c.far(v), q = v.map(x => -x / L), k = 1 / (1 + Math.max(q[1], -0.9999)), [x, , z] = q; if (q[1] < -0.9999) return { L, r: [180, 0, 0] }; /* recta hacia arriba: media vuelta */ return { L, r: s.euler([[1 - x * x * k, x, -x * z * k], [-x, q[1], -z], [-x * z * k, z, 1 - z * z * k]]) }; };
    const limb = (bone, name, a, b, w, d, paint, o = {}) => {
        const f = frame(a, b), L = Math.max(1, Math.round(f.L));
        m[o.flat ? 'flat' : 'box'](bone, id(name), [a[0] - w / 2, a[1] - L, a[2] - d / 2], [w, L, d], o.flat ? 'light' : mat(paint, o), { r: f.r, o: a, ...opts(paint, o.flat ? { sheet: 'light', ...o } : o) });
    };
    const sides = draw => SIDES.forEach(([n, k]) => draw(n, k, v => mir(v, k)));

    // Todo en el lado derecho (+x); el otro sale solo. chest: a qué altura se dobla la cintura, si se dobla. index, fingers y thumb: los dedos, si los mueve
    const skeleton = size => {
        const { hip, knee, ankle, chest, neck, jaw, shoulder, elbow, wrist, index, fingers, thumb } = size, top = chest ? 'chest' : 'body';
        m.size = size;
        m.bone('root', null, [0, 0, 0]); m.bone('body', 'root', [0, hip[1], 0]);
        if (chest) m.bone('chest', 'body', [0, chest, 0]);
        m.bone('head', top, neck); if (jaw) m.bone('jaw', 'head', jaw);
        sides((n, k, at) => {
            m.bone(n + '_arm', top, at(shoulder)); m.bone(n + '_forearm', n + '_arm', at(elbow)); m.bone(n + '_hand', n + '_forearm', at(wrist));
            for (const [name, spot] of Object.entries({ index, fingers, thumb })) if (spot) m.bone(`${n}_${name}`, n + '_hand', at(spot));
            m.bone(n + '_leg', 'root', at(hip)); m.bone(n + '_shin', n + '_leg', at(knee)); m.bone(n + '_foot', n + '_shin', at(ankle));
        });
    };

    // La mano, abierta y con la palma hacia el cuerpo. count: dedos sin el pulgar. long: lo que miden. Uno va en index y los demás en fingers; se cierran con jefe.js (grip)
    const hand = (n, { palm = 'skin', digits = 'skin', nail = null, claw = 0, back = palm, count: many = 4, long = 6, thick = 2, wide = 5, wristlet = palm } = {}) => {
        const k = n === 'right' ? 1 : -1, at = v => mir(v, k), H = n + '_hand', { wrist: w, index, fingers, thumb } = m.size, gap = (wide - 1.2) / (many - 1);
        cube(H, 'wrist', at([w[0], w[1] - 0.2, w[2]]), [wide - 1, 3, wide], wristlet, [0, 0, 0], tan(-0.12));
        const mid = (w[1] + index[1]) / 2 - 0.6;
        cube(H, 'palm', at([w[0] + 0.3, mid, w[2] - 0.1]), [3, Math.round(w[1] - index[1]), wide], palm, [4, 0, 0], tan(-0.02)); cube(H, 'back', at([w[0] + 1.4, mid + 0.6, w[2] - 0.1]), [2, Math.round(w[1] - index[1]), wide - 1], back, [4, 0, -k * 4], tan(0.07));
        const digit = (bone, name, a, b, e) => {
            limb(bone, name, at(a), at(b), thick, thick, digits, tan(0.03)); limb(bone, name + '_tip', at(b.map((v, i) => v + (a[i] - b[i]) * 0.2)), at(e), Math.max(1, thick - 1), thick, digits, tan(0.06));
            if (claw) limb(bone, 'claw', at(e.map((v, i) => v + (b[i] - e[i]) * 0.1)), at(e.map((v, i) => v + (e[i] - b[i]) / Math.hypot(...e.map((w, j) => w - b[j])) * claw)), 0.8, 1, nail || 'nail', { flat: true }); // uñas largas
            else if (nail) spot(bone, 'nail', at([e[0] + 0.3, e[1] + 0.3, e[2]]), [1, 1, 1], nail);
        };
        for (let i = 0; i < many; i++) {
            const at0 = i ? fingers : index, z = index[2] + i * gap, L = long * [0.92, 1, 0.95, 0.78][many === 3 && i === 2 ? 3 : i], lean = (i - 1) * 0.12;
            digit(i ? n + '_fingers' : n + '_index', ['index', 'middle', 'ring', 'little'][i], [at0[0] + 0.1, at0[1] + 0.3, z], [at0[0] - 0.1, at0[1] - L * 0.53, z + lean * 2], [at0[0] - 0.9, at0[1] - L, z + lean * 3]);
        }
        const [x, y, z] = thumb;
        digit(n + '_thumb', 'thumb', [x + 0.1, y + 0.2, z], [x - 0.4, y - long * 0.38, z - 1.5], [x - 0.9, y - long * 0.68, z - 1.9]);
    };

    // Anillos apilados, uno claro y otro algo más oscuro, desde a hasta b: vendas, puños y calcetines a rayas
    const rings = (bone, name, a, b, w, d, paint, many = 3, o = {}) => {
        const p = t => a.map((v, i) => v + (b[i] - v) * t), high = c.far(c.less(b, a)) / many;
        limb(bone, name, a, b, w - 1, d - 1, paint, { ...o, opt: { shade: -0.16, ...o.opt } }); // la de dentro, entera: es la raya oscura, y así no hay rendijas
        for (let i = 0; i < many; i += 2) limb(bone, name, p(i / many), p(i / many + Math.max(1, high) / (high * many)), w, d, paint, { ...o, opt: { shade: 0.05, ...o.opt } });
    };
    // Un mechón: tramos cada vez más finos por los puntos que se digan, el último en punta
    const lock = (bone, pts, w, paint = 'hair', shade = 0, d = 2) => pts.slice(1).forEach((b, i) => { const a = pts[i], last = i === pts.length - 2; limb(bone, 'lock', a, b.map((v, j) => v + (v - a[j]) * 0.1), last ? Math.max(1, w - 2) : i ? w - 1 : w, last ? 1 : d, paint, { opt: { shade: shade + i * 0.04, share: 6 } }); });
    // Un dibujo a puntos, plano y mirando hacia delante o hacia atrás. mid: su centro. px: lo que mide cada punto. r: lo inclinado que está lo que hay debajo
    const mark = (bone, name, mid, rows, px, paint, r = [0, 0, 0], o = {}) => rows.forEach((row, j) => { for (const run of row.matchAll(/#+/g)) { const w = run[0].length * px, x = mid[0] - row.length * px / 2 + run.index * px, y = mid[1] + (rows.length / 2 - j - 1) * px; m.flat(bone, id(name), [x, y, mid[2] - 0.5], [w, px, 1], 'light', { r, o: mid, ...opts(paint, { sheet: 'light', ...o }) }); } });

    // Ojos pintados con piezas: hueco, blanco e iris. at: el derecho. tilt: lo que se rasgan. glow: si el iris da luz (los colores, en m.paint.glow)
    const eyes = ({ at: where, socket = 'dark', white = 'white', iris = 'eye', tilt = 10, look = -0.3, size = [3, 2], glow = false }) => sides((n, k, at) => {
        const [x, y, z] = where;
        spot('head', 'socket', at([x, y, z]), [...size, 1], socket, [0, 0, k * tilt]);
        spot('head', 'white', at([x + 0.1, y - 0.15, z - 0.2]), [size[0] - 1, size[1] - 1, 1], white, [0, 0, k * tilt]);
        spot('head', 'iris', at([x + look, y - 0.2, z - 0.4]), [1, Math.max(1, size[1] - 1), 1], iris, [0, 0, 0], glow ? { opt: { glow: true } } : {});
    });
    return { cube, spot, limb, rings, lock, mark, SUITS, sides, skeleton, hand, eyes, frame, mir, tan, rnd, ramp };
};
module.exports.ramp = ramp;
