// Lo que comparten los seis Guardianes de Pórpora: estatuas que se mueven, con máscara de mármol, gola, brazales, botas y el sello del Palacio en el cinturón. Encima, lo de cada uno.
//     const { m, T, pair, save, cloth } = require('./guardian')('porpora_vidente_body', { scale: 1.15, stance: {…} });
//     cloth('velo', 'head', [0, 31, 4.5], 6, [5, 5, 4]);           ← un paño que cuelga: nombre, de dónde, el punto de arriba, lo ancho y el largo de cada tramo. Con { turn: true }, de lado
'use strict';
module.exports = (id, { mask = true, ...o } = {}) => {
    const K = require('./sencillo')(id, { detail: 2, tex: [128, 128], scale: 1.12, heel: 2.3, toe: 3.3, over: ['hat', 'jacket'], ...o }), { m, T, pair } = K;
    if (mask) m.box('head', 'mascara', [-4, 24.4, -5.2], [8, 7, 1], 'piel');
    m.box('body', 'gola', [-4.5, 22.4, -3], [9, 2, 6], 'piel', { i: 0.2 });
    m.box('body', 'sello', [-1.5, 11.8, -3.1], [3, 3, 1], 'piel');
    pair('right_arm', 'right_brazal', [3.5, 13.2, -2.5], [5, 3, 5], 'piel');
    pair('right_leg', 'right_bota', [0, 0, -3], [4, 3, 5], 'piel', { i: 0.3, o: [2, 0, 0] });
    const cloth = (name, parent, [x, y, z], wide, lengths, { turn = false, ...more } = {}) => {
        const names = [];
        lengths.forEach((l, i) => {
            const b = `${name}_${i + 1}`;
            m.bone(b, names[i - 1] || parent, [x, y, z]);
            m.box(b, b, turn ? [x - 0.5, y - l - 0.2, z - wide / 2] : [x - wide / 2, y - l - 0.2, z - 0.5], turn ? [1, l, wide] : [wide, l, 1], 'piel', { i: 0.12 - i * 0.05 });
            names.push(b); y -= l;
        });
        T.hang(names, { tip: [x, y, z], soft: 0.72, weight: 170, air: 7, wind: 12, side: turn ? [0, 0, wide / 2] : [wide / 2, 0, 0], ...more });
        return names;
    };
    return { ...K, cloth };
};
