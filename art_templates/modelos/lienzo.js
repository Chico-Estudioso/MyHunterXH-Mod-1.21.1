// El cuerpo de jugador sin nada encima, con sus dos capas y los dos anchos de brazo: donde pieles/retoques.py pinta una skin de 64 × 64.
//     node lienzo.js <carpeta>      → persona_4.json y persona_3.json
'use strict';
const sencillo = require('./sencillo'), dir = process.argv[2];
for (const [n, build] of [[4, undefined], [3, sencillo.SLIM]]) {
    process.argv[2] = `${dir}/persona_${n}.json`;
    sencillo('persona', { tex: [64, 64], over: ['hat', 'jacket', 'sleeves', 'pants'], build }).save();
}
