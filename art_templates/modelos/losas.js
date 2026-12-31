// Una cosa hecha de losas: cada una es un hueso con el pivote en su centro, y así el código las trae de una en una al formarse y las suelta al romperse.
//     const slab = require('./losas')(m, [0, 16, 0]);   slab(nombre, centro, giro, [centro de la pieza, tamaño, giro, { mat, vein, shade, i }], …)
'use strict';
module.exports = (m, mid, mat = 'rock') => (name, at, rot, ...parts) => {
    const p = at.map((v, k) => v + mid[k]);
    m.bone(name, 'root', p, rot);
    parts.forEach(([c, asked, r, opt = {}], i) => {
        const size = asked.map(v => Math.max(1, Math.round(v))); // un modelo de entidad no admite medidas con decimales
        m.box(name, name + (i ? '_' + ('abcdefghijklmnopqrstuvwxyz'[i] || i) : ''), c.map((v, k) => v + p[k] - size[k] / 2), size, opt.mat || mat, { r: r || [0, 0, 0], o: c.map((v, k) => v + p[k]), opt, i: opt.i || 0 });
    });
};
