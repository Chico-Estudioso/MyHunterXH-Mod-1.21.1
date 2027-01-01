// Lo que comparten las seis alfas de Pórpora: los tiempos de sus golpes, que se leen del juego, y las ayudas para contarlos. Lo que hace suya a cada una va en su <id>_mueve.js.
//
//     const A = require('./alfa')(m, 'WOLF', base);      base: lo que devuelve cuatro_patas.js (o nada, si no anda a cuatro patas)
//     A.hit.leap     ← en qué segundo cae ese golpe. El aviso del suelo se llena justo ahí: el gesto tiene que pegar entonces
//     A.done()       ← quita lo que una alfa no usa y avisa si falta el gesto de alguno de sus golpes
//     const { set, face, ears, hackles, sway, tailTo, planted } = A.four({ tail: 5, mane: 3 });      las que andan a cuatro patas
//     ...lie(L, { drop })   ← echada, con los codos en el suelo y las manos por delante: para «rest», que es como descansa
//     ...face([t, cuello, nuca, cabeza, boca, girar, torcer, curva], …)   ...tailTo([t, subir, de lado, curva], …)
'use strict';
const fs = require('fs'), path = require('path');
const { at } = require('./patas');
const SRC = fs.readFileSync(path.join(__dirname, '../../src/main/java/com/myhunterxh/hunt/alpha/AlphaMove.java'), 'utf8');

module.exports = (m, kind, base = {}) => {
    const windup = Object.fromEntries([...SRC.matchAll(/^\s+([A-Z]+)\((\d+), /gm)].map(([, n, t]) => [n.toLowerCase(), +t / 20]));
    const own = (SRC.match(new RegExp(`case ${kind} -> new AlphaMove\\[\\] \\{([^}]+)\\}`)) || [])[1];
    if (!own) throw Error('No está en AlphaMove: ' + kind);
    const moves = own.split(',').map(s => s.trim().toLowerCase());
    return {
        hit: windup, moves,
        // Un trozo de otra animación metido en esta: lo que vale un hueso de «name» en el momento t, dando vueltas si es un bucle.
        from: (name, bone, kind2, t) => { const a = m.animations[name], tr = a.bones[bone]; return at(tr && tr[kind2], ((t % a.length) + a.length) % a.length); },
        // Lo que mueven igual todas las de cuatro patas. tail: cuántos huesos tiene la cola; mane: cuántas hileras de pelo se le erizan.
        four: require('./gestos4')(base),
        done() {
            for (const n of ['attack', 'cast', 'rush_wind', 'rush', 'fuse']) delete m.animations[n];
            const missing = moves.filter(n => !m.animations[n]);
            if (missing.length) throw Error(`${m.id}: le falta el gesto de ${missing.join(', ')}`);
            console.log(`${m.id}: pega en ${moves.map(n => `${n} ${windup[n]} s`).join(', ')}`);
        },
    };
};
