// La cola de Neferpitou: larga, fina y con vida propia, como la de un gato. Cada postura son unos rumbos [subida, lado], que cola.js reparte entre los trece tramos.
'use strict';
const C = require('./cola')({ parts: 13, len: 4.6 }), { spread } = C;
module.exports = {
    ...C,
    rest: spread([[-34, 0], [-40, -8], [8, -20], [62, -26], [96, -20], [118, -14], [70, -12]]),        // cae, da la vuelta y sube por detrás, con la punta en gancho
    high: spread([[4, 0], [30, 0], [74, 6], [100, 10], [88, 4], [130, 0], [206, 0]]),                    // tiesa hacia arriba: algo le ha llamado la atención
    low: spread([[-20, 0], [-12, 0], [0, 6], [8, 14], [20, 8], [44, 0], [70, -6]]),                    // de caza: a ras, con la punta levantada
    back: spread([[4, 0], [6, 0], [8, 0], [6, 0], [2, 0], [0, 0]]),                                     // recta, en el salto
    round: spread([[-26, 0], [-8, -34], [0, -72], [2, -108], [4, -146], [8, -178], [20, -200]]),         // recogida alrededor de sí, con la que toma impulso
    whip: spread([[-14, 0], [-4, 10], [0, 20], [0, 26], [0, 30], [0, 32]]),                             // estirada a media altura: con la que barre
    floor: spread([[-54, 0], [-62, -10], [-22, -30], [0, -62], [0, -96], [0, -130], [4, -160]]),         // caída en el suelo, alrededor
    bush: spread([[10, 0], [44, 0], [84, 24], [66, -24], [96, 24], [74, -20], [110, 0]]),                 // erizada
};
