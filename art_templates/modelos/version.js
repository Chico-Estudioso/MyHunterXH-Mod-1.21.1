// La misma persona, en otra versión: de joven, sin sombrero, con gafas. Parte del cuerpo ya hecho de alguien y cambia solo lo que cuente esa versión; el otro no se toca.
//
//     require('./version')('osvaldo_body', 'osvaldo_hoy_body', {
//         sin: [/^punta_/, /^capa_/],                     ← lo que ya no lleva, por el nombre de la pieza o del hueso
//         scale: 1, stance: { body: [-5, 0, 0] },         ← lo que cambie de sencillo.js. De la postura, solo los huesos que se digan
//         con: ({ m, pair, cloth }, D) => { D.cinturon(); },   ← lo que lleva de más, con las herramientas de siempre
//     });
//
// Vale también sobre otra versión: osvaldo_gafas_body sale de osvaldo_hoy_body. La pintura, igual: pieles/<id>.py llama a la de la otra, y lo que no lleve se lo salta (Piel.como).
'use strict';
module.exports = (de, id, { sin = [], con = () => {}, ...cambios }) => {
    const file = require.resolve('./sencillo'), real = require(file), fuera = n => sin.some(r => r.test(n));
    require.cache[file].exports = Object.assign((_, suyo) => {
        const K = real(id, { ...suyo, ...cambios, stance: { ...suyo.stance, ...cambios.stance } }), { m, T, save } = K, { bone, box } = m, { hang } = T, sobran = new Set();
        m.bone = (name, ...o) => { if (!fuera(name)) return bone.call(m, name, ...o); sobran.add(name); return m; };
        m.box = (b, name, ...o) => sobran.has(b) || fuera(name) ? m : box.call(m, b, name, ...o);
        T.hang = (names, ...o) => { if (!names.some(n => sobran.has(n))) hang(names, ...o); };
        K.save = (...o) => { Object.assign(m, { bone, box }); T.hang = hang; con(K, require('./detalles')(K)); save(...o); };
        return K;
    }, real);
    require('./' + de);
};
