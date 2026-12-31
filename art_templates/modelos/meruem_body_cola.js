// La cola de Meruem: doce tramos, el último el aguijón. Cada postura son doce rumbos [subida, lado], como en serpiente.js: subida +, hacia arriba; lado 0, atrás; 90, a su derecha.
'use strict';
const s = require('./serpiente');
const N = 12, len = i => i === N - 1 ? 9 : 5.2;
// De unos pocos rumbos a los doce: los de en medio salen solos
const spread = list => Array.from({ length: N }, (_, i) => { const u = i / (N - 1) * (list.length - 1), n = Math.min(list.length - 2, Math.floor(u)), k = u - n; return list[n].map((v, j) => v + (list[n + 1][j] - v) * k); });
const other = p => p.map(([rise, side]) => [rise, -side]); // la misma, por el otro lado
const P = {
    rest: spread([[-28, 0], [-52, 14], [-24, 40], [30, 62], [76, 66], [108, 54], [100, 48]]),      // cae, da la vuelta por su derecha y sube con el aguijón a la altura del hombro
    high: spread([[-10, 0], [16, 6], [56, 14], [88, 12], [118, 6], [150, 2], [176, 0]]),           // de escorpión: por encima de la cabeza, apuntando adelante
    stab: spread([[24, 24], [60, 34], [96, 28], [140, 14], [176, 4], [186, 0], [186, 0]]),         // el aguijonazo: por encima del hombro derecho y hacia delante
    back: spread([[-10, 0], [-10, 0], [-4, 0], [4, 0], [10, 0], [12, 0]]),                         // recta detrás
    flat: spread([[-34, 0], [-30, -8], [-10, -18], [2, -26], [4, -30], [4, -32]]),                 // abierta, a media altura: con la que barre
    coil: spread([[-46, 0], [-34, -36], [-6, -78], [0, -122], [2, -166], [6, -204], [12, -240]]),  // enroscada alrededor de las piernas
    floor: spread([[-50, 0], [-62, 10], [-26, 30], [0, 62], [0, 92], [0, 118]]),                   // caída en el suelo
};
module.exports = { N, len, names: s.names('tail', N), spread, other, ...P };
