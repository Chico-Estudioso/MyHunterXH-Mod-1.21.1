// El Cepo (Mau del Conjurador): un aro de hierro partido en dos mordazas, con garfios, la placa que se pisa y una estaca con su cadena. Mide lo que pilla: 0,8 bloques del centro al aro.
// Las dos mordazas tienen el eje en medio y se cierran girando sobre x: la «a» está detrás (+z) y la «b», delante. Abiertas están tumbadas.
'use strict';
const { Model } = require('./taller');
const m = new Model('snare', [128, 128]), slab = require('./losas')(m, [0, 16, 0], 'forged');
m.bone('root', null, [0, 0, 0]);
const light = { mat: 'core', glow: 1 }, iron = (shade, rivets) => ({ shade, rivets, glow: 1 }), R = 13.2;
for (const [side, way] of [['a', 1], ['b', -1]]) {
    const arc = [], tips = [];
    for (let k = 0; k < 5; k++) {
        const g = (k - 2) * 36, a = g * Math.PI / 180, out = r => [Math.sin(a) * r, 0, Math.cos(a) * r * way], spin = way > 0 ? g : 180 - g;
        arc.push([out(R), [9, 2, 2], [0, spin, 0], iron(0.06 + k % 2 * 0.06)]);
        // Los garfios: un diente de pie que se dobla hacia dentro, y la punta encendida
        const b = a + (k - 2) * 0.02, tooth = (r, y) => [Math.sin(b) * r, y, Math.cos(b) * r * way];
        arc.push([tooth(R - 0.4, 2.2), [2, 4, 2], [0, spin, 0], iron(0.16)]);
        tips.push([tooth(R - 1.7, 4.3), [1, 2, 3], [0, spin, 0], light]);
    }
    slab(`jaw_${side}`, [0, 1, 0], [0, 0, 0], ...arc);
    slab(`rim_${side}`, [0, 1, 0], [0, 0, 0], ...tips);
}
slab('base', [0, 0.5, 0], [0, 0, 0], [[0, 0, 0], [30, 1, 3], null, iron(-0.02, 6)], [[13.6, 0.9, 0], [3, 3, 6], null, iron(0.14)], [[-13.6, 0.9, 0], [3, 3, 6], null, iron(0.14)], [[0, 0, 0], [3, 1, 20], null, iron(-0.04, 6)]);
slab('plate', [0, 1.6, 0], [0, 0, 0], [[0, 0, 0], [8, 1, 8], null, iron(0.10)], [[0, 0, 0], [8, 1, 8], [0, 45, 0], iron(0.06)]);
slab('rim_plate', [0, 1.6, 0], [0, 0, 0], [[0, 0.5, 0], [4, 1, 4], [0, 45, 0], light]);
slab('stake', [21, 5, -7], [0, 0, 0], [[0, 0, 0], [2, 10, 2], null, iron(0.02)], [[0, 4.6, 0], [4, 2, 4], null, iron(0.18)], [[0, 4.6, 0], [4, 2, 4], [0, 45, 0], iron(0.12)], [[0, 2.2, 0], [3, 1, 3], null, iron(0.10)]);
for (const name of ['link', 'tip']) slab(name, name === 'tip' ? [19, 1, -6] : [16, 1, -5], [0, 0, 0], [[-1, 0, 0], [1, 1, 4], null, iron(0.10)], [[1, 0, 0], [1, 1, 4], null, iron(0.10)], [[0, 0, -1.6], [1, 1, 1], null, iron(0.18)], [[0, 0, 1.6], [1, 1, 1], null, iron(0.18)]);
m.pack([/./]);
m.save(process.argv[2]);
