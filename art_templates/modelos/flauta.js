// Lo que tienen en común las tres bestias de la flauta: cada una es un instrumento, y ninguna tiene ojos. Lo que tienen son agujeros, como los que tapa con los dedos quien
// toca, y se encienden cuando la flauta las llama.
//
//     const F = require('./flauta');
//     m.paint = F.paint({ wood: [...], hide: [...] });                       ← sus colores, encima de los de la familia
//     F.hole(m, bone, 'right_hole_1', [x, y, z], 1.6);                       ← un agujero: el cerco, lo negro y la luz, que va en su propio hueso
//     F.tune(L, ['right_hole_1', …], [[0.3, 0], [0.5, 2], …], dur)           ← una melodía: en qué momento se enciende cada uno
//     F.rest(m)                                                              ← quita las animaciones de la plantilla que no usa ninguna de las tres
'use strict';
const DIM = 0.55, r3 = v => Math.round(v * 1000) / 1000;

const paint = own => ({
    horn: ['3a3026', '6a5a48', '9a8870', 'c4b498', 'e4d8c0', 'fcf8ec'],
    rope: ['3a2810', '644618', '946c24', 'c0953a', 'e0bf68', 'f8e8ac'],
    brass: ['2a1c10', '553a1c', '876030', 'b88c4c', 'deb97c', 'faeac0'],
    maw: ['12060c', '2a0e1a', '4e1a2a', '7c2c3c', 'ac4e58', 'd88a88'],
    dark: ['060408', '0c080e', '140e18', '1e1624', '2c2034', '40304a'],
    light: ['5a3c9c', '8a62dc', 'b894fa', 'e2d2ff', 'ffffff'],
    glow: ['5a3c9c', '8a62dc', 'b894fa', 'e2d2ff', 'ffffff'],
    ...own,
});

// at: el centro, en la superficie; la luz asoma hacia -z. Si la pieza va girada, que lo vaya el hueso o que se diga en r y o.
const hole = (m, bone, name, [x, y, z], size = 1.6, { r, o, sheet = 'light' } = {}) => {
    // Redondo, pero de cubos: dos tiras cruzadas
    const at = (b, n, s, deep, mat, opt) => [[s, s * 0.58, ''], [s * 0.58, s, '_tall']].forEach(([w, h, more]) => m.flat(b, n + more, [x - w / 2, y - h / 2, z - deep], [w, h, deep + 0.6], mat, { r, o, sheet, opt }));
    at(bone, name + '_rim', size + 1.2, 0.1, 'husk', { paint: 'brass', shade: -0.1 });
    at(bone, name + '_dark', size + 0.3, 0.22, 'husk', { paint: 'dark', shade: -0.35 });
    m.bone(name, bone, [x, y, z]);
    at(name, name, size, 0.38, 'light', { paint: 'light', glow: true, shade: -0.06 });
};

// notes: [[segundo, cuál], …], en orden. Los que no suenan se quedan a media luz, encogidos.
const tune = (L, holes, notes, dur = 0.26) => Object.fromEntries(holes.map((h, i) => {
    const mine = notes.filter(n => n[1] === i || n[1] === 'all').map(n => n[0]), keys = [[0, [DIM, DIM, 1]]];
    for (const t of mine) {
        const a = Math.max(keys[keys.length - 1][0] + 0.01, t - 0.04);
        keys.push([r3(a), [DIM, DIM, 1]], [r3(t + 0.02), [1.25, 1.25, 1], 'easeOutQuad'], [r3(Math.min(L - 0.02, t + dur)), [DIM, DIM, 1], 'easeInOutSine']);
    }
    keys.push([L, [DIM, DIM, 1]]);
    return [h, { scale: keys }];
}));

const rest = m => { for (const n of ['attack', 'cast', 'rush_wind', 'rush', 'fuse']) delete m.animations[n]; };

module.exports = { paint, hole, tune, rest, DIM };
