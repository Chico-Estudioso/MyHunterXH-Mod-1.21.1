// Detalles sueltos para la gente sencilla, los que valen para más de uno. Sus dibujos salen de pieles/serie.py o de la piel de cada cual.
//
//     const K = require('./sencillo')('killua_body', {…}), D = require('./detalles')(K);
//     D.zapatilla({ ancho: 5, largo: 8 })                 ← suela, cuerpo, puntera y lengüeta. right_suela, right_zapa, right_puntera, right_lengueta
//     D.gafas({ y: 24, w: 3, h: 2 })                      ← montura fina, sin cristal: gafa_*. Con cristal: true, también cristal_*
//     D.cadena('cadena_a', 'right_arm', [7, 12, -1], 3)   ← eslabones que cuelgan con peso; el último hueso es cadena_a_3
//     D.faldon({ alto: 4, vuelo: 7 })                     ← media falda en cada pierna: se abre al andar sin que la pierna la atraviese
'use strict';
const FINO = -0.35; // un píxel de textura, pero tres décimas de gordo

module.exports = ({ m, T, pair }) => {
    const zapatilla = ({ ancho = 5, largo = 8, alto = 3, atras = 2.8, lengueta = true } = {}) => {
        const z = atras - largo, o = { o: [2, 0, 0], i: 0.05 };
        pair('right_leg', 'right_suela', [-0.2, 0, z], [ancho, 1, largo], 'piel', { ...o, i: 0.2 });
        pair('right_leg', 'right_zapa', [-0.2, 1, atras - 5], [ancho, alto, 5], 'piel', { ...o, i: 0.12 });
        pair('right_leg', 'right_puntera', [-0.2, 1, z], [ancho, 2, largo - 5], 'piel', o);
        if (lengueta) pair('right_leg', 'right_lengueta', [0.3, alto - 0.4, atras - 6.1], [4, 3, 1], 'piel', { r: [14, 0, 0], o: [2, alto - 0.4, atras - 5.6] });
    };
    const gafas = ({ y, z = -4.9, w = 3, h = 2, hueco = 1, cristal = false, patilla = 6 }) => {
        const x = hueco / 2;
        if (cristal) pair('head', 'right_cristal', [x, y, z + 0.1], [w, h, 1], 'piel', { i: -0.1 });
        for (const [n, v] of [['arriba', y + h - 0.5], ['abajo', y - 0.5]]) pair('head', 'right_gafa_' + n, [x - 0.5, v, z], [w + 1, 1, 1], 'piel', { i: FINO });
        for (const [n, u] of [['dentro', x - 0.5], ['fuera', x + w - 0.5]]) pair('head', 'right_gafa_' + n, [u, y - 0.5, z], [1, h + 1, 1], 'piel', { i: FINO });
        m.box('head', 'gafa_puente', [-1, y + h - 1, z], [2, 1, 1], 'piel', { i: FINO });
        pair('head', 'right_gafa_bisagra', [x + w - 0.3, y + h - 1, z], [2, 1, 1], 'piel', { i: FINO });
        pair('head', 'right_gafa_patilla', [4.1, y + h - 1, z], [1, 1, patilla], 'piel', { i: FINO });
    };
    const cadena = (name, parent, [x, y, z], n, { largo = 3, punta = null, ...more } = {}) => {
        const names = [];
        for (let i = 0; i < n; i++) {
            const b = `${name}_${i + 1}`;
            m.bone(b, names[i - 1] || parent, [x, y - i * largo, z]);
            m.box(b, b, [x - 0.5, y - (i + 1) * largo - 0.3, z - 0.5], [1, largo + 1, 1], 'piel', { i: -0.2 });
            names.push(b);
        }
        if (punta) m.box(names[n - 1], name + '_punta', [x - punta[0] / 2, y - n * largo - punta[1] + 0.4, z - punta[2] / 2], punta, 'piel');
        T.hang(names, { tip: [x, y - n * largo, z], soft: 0.7, weight: 220, air: 9, wind: 3, ...more });
    };
    const faldon = ({ y, alto = 4, vuelo = 7, ancho = 5, i = 0.2 }) => pair('right_leg', 'right_faldon', [-0.1, y - alto, -vuelo / 2], [ancho, alto, vuelo], 'piel', { i });
    return { zapatilla, gafas, cadena, faldon };
};
