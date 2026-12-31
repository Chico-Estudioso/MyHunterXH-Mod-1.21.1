// Lo que se repite al hacer a una persona, a 32 px por bloque: el esqueleto, las piezas, las manos y los ojos. La silueta, la ropa y el pelo son de cada uno.
//
//     const P = require('./persona')(m, { cape: 'cloth', horn: 'husk' });     ← de qué material es cada color de m.paint; lo que no se diga, según su nombre
//     P.skeleton({ hip: [3.8, 33, 0], knee: […], … });                            ← los huesos, con los nombres de siempre. Las medidas se dicen solo aquí: jefe.js las lee de m.size
//     P.cube('chest', 'pec', [2, 45, -3], [3, 4, 2], 'skin', [4, 6, 0], P.tan(0.05));   P.limb(hueso, nombre, desde, hasta, ancho, fondo, color);   P.spot(…) ← sin sombra: ojos, uñas, rayas
//     P.sides((n, k, at) => …)                                                    ← una vez por lado: n, 'right' o 'left'; at(punto), el punto de ese lado
//     P.hand(n, { palm: 'teal', digits: 'skin', nail: 'dark', count: 3 });        P.eyes({ at: [1.9, 53.4, -3.8], … });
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

module.exports = (m, mats = {}) => {
    const MAT = { ...MATS, ...mats }, SIDES = [['right', 1], ['left', -1]];
    let count = 0;
    const id = name => `${name}_${++count}`, mat = (paint, o) => o.mat || MAT[paint] || 'stalk';
    const opts = (paint, o) => ({ ...o, sheet: o.sheet || paint, opt: { paint, ...o.opt } });
    const cube = (bone, name, mid, size, paint, r = [0, 0, 0], o = {}) => m.box(bone, id(name), mid.map((v, i) => v - size[i] / 2), size, mat(paint, o), { r, o: mid, ...opts(paint, o) });
    const spot = (bone, name, mid, size, paint, r = [0, 0, 0], o = {}) => m.flat(bone, id(name), mid.map((v, i) => v - size[i] / 2), size, 'light', { r, o: mid, ...opts(paint, { sheet: 'light', ...o }) });
    // El giro que lleva una pieza que cuelga recta a ir de a a b, sin que se retuerza
    const frame = (a, b) => { const v = c.less(b, a), L = c.far(v), q = v.map(x => -x / L), k = 1 / (1 + Math.max(q[1], -0.9999)), [x, , z] = q; return { L, r: s.euler([[1 - x * x * k, x, -x * z * k], [-x, q[1], -z], [-x * z * k, z, 1 - z * z * k]]) }; };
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
    const hand = (n, { palm = 'skin', digits = 'skin', nail = null, back = palm, count: many = 4, long = 6, thick = 2, wide = 5, wristlet = palm } = {}) => {
        const k = n === 'right' ? 1 : -1, at = v => mir(v, k), H = n + '_hand', { wrist: w, index, fingers, thumb } = m.size, gap = (wide - 1.2) / (many - 1);
        cube(H, 'wrist', at([w[0], w[1] - 0.2, w[2]]), [wide - 1, 3, wide], wristlet, [0, 0, 0], tan(-0.12));
        const mid = (w[1] + index[1]) / 2 - 0.6;
        cube(H, 'palm', at([w[0] + 0.3, mid, w[2] - 0.1]), [3, Math.round(w[1] - index[1]), wide], palm, [4, 0, 0], tan(-0.02)); cube(H, 'back', at([w[0] + 1.4, mid + 0.6, w[2] - 0.1]), [2, Math.round(w[1] - index[1]), wide - 1], back, [4, 0, -k * 4], tan(0.07));
        const digit = (bone, name, a, b, e) => {
            limb(bone, name, at(a), at(b), thick, thick, digits, tan(0.03)); limb(bone, name + '_tip', at(b.map((v, i) => v + (a[i] - b[i]) * 0.2)), at(e), Math.max(1, thick - 1), thick, digits, tan(0.06));
            if (nail) spot(bone, 'nail', at([e[0] + 0.3, e[1] + 0.3, e[2]]), [1, 1, 1], nail);
        };
        for (let i = 0; i < many; i++) {
            const at0 = i ? fingers : index, z = index[2] + i * gap, L = long * [0.92, 1, 0.95, 0.78][many === 3 && i === 2 ? 3 : i], lean = (i - 1) * 0.12;
            digit(i ? n + '_fingers' : n + '_index', ['index', 'middle', 'ring', 'little'][i], [at0[0] + 0.1, at0[1] + 0.3, z], [at0[0] - 0.1, at0[1] - L * 0.53, z + lean * 2], [at0[0] - 0.9, at0[1] - L, z + lean * 3]);
        }
        const [x, y, z] = thumb;
        digit(n + '_thumb', 'thumb', [x + 0.1, y + 0.2, z], [x - 0.4, y - long * 0.38, z - 1.5], [x - 0.9, y - long * 0.68, z - 1.9]);
    };

    // Ojos pintados con piezas: hueco, blanco e iris. at: el derecho. tilt: lo que se rasgan. glow: si el iris da luz (los colores, en m.paint.glow)
    const eyes = ({ at: where, socket = 'dark', white = 'white', iris = 'eye', tilt = 10, look = -0.3, size = [3, 2], glow = false }) => sides((n, k, at) => {
        const [x, y, z] = where;
        spot('head', 'socket', at([x, y, z]), [...size, 1], socket, [0, 0, k * tilt]);
        spot('head', 'white', at([x + 0.1, y - 0.15, z - 0.2]), [size[0] - 1, size[1] - 1, 1], white, [0, 0, k * tilt]);
        spot('head', 'iris', at([x + look, y - 0.2, z - 0.4]), [1, Math.max(1, size[1] - 1), 1], iris, [0, 0, 0], glow ? { opt: { glow: true } } : {});
    });
    return { cube, spot, limb, sides, skeleton, hand, eyes, frame, mir, tan, rnd, ramp };
};
module.exports.ramp = ramp;
