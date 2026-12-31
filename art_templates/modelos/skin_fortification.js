// Quiebra Montañas. Dos cosas: el martinete que se monta detrás del codo (una barra y tres anillos que retroceden a golpes y salen todos juntos), y los picos de roca que levanta el puñetazo, partidos por
// líneas de luz. Los picos llevan el pivote en la base, para que salgan del suelo; los anillos, en su centro, con el eje en z.
'use strict';
const { Model } = require('./taller');
const m = new Model('skin_fortification', [256, 256]), slab = require('./losas')(m, [0, 16, 0], 'light');
m.bone('root', null, [0, 0, 0]);
// ── El martinete ─
slab('ram', [0, 0, 0], [0, 0, 0], [[0, 0, 1], [4, 4, 26], null, { mat: 'core', glow: 1 }], ...[[3, 0], [-3, 0], [0, 3], [0, -3]].map(([x, y]) => [[x, y, 0], [x ? 2 : 3, y ? 2 : 3, 20], null, { shade: 0.02 }]),
    [[0, 0, 14.5], [9, 9, 3], null, { shade: 0.10 }], [[0, 0, 14.5], [7, 7, 3], [0, 0, 45], { shade: 0.02 }], [[0, 0, 16.5], [5, 5, 2], null, { mat: 'core', glow: 1 }]);
[8, 9.5, 11].forEach((r, n) => slab('ring_' + (n + 1), [0, 0, 0], [0, 0, 0], ...[0, 1, 2, 3, 4, 5, 6, 7].flatMap(i => {
    const a = i * Math.PI / 4, at = d => [Math.sin(a) * d, Math.cos(a) * d, 0], long = Math.round(r * 0.80);
    return [[at(r), [long, 2, 3], [0, 0, -i * 45], { shade: i % 2 ? 0.14 : 0.02 }], [at(r - 1.6), [long - 1, 2, 2], [0, 0, -i * 45], { mat: 'core', glow: 1 }], ...(i % 2 ? [] : [[at(r + 2), [3, 3, 4], [0, 0, -i * 45], { shade: 0.22 }]])];
})));
// ── Los picos: bloques que se estrechan, cada uno torcido un poco, con la luz saliendo entre uno y otro ─
[[[15, 13, 12], [11, 13, 9], [7, 11, 6], [3, 8, 3]], [[13, 10, 14], [10, 12, 10], [6, 9, 6]], [[17, 11, 11], [12, 11, 9], [8, 12, 7], [5, 9, 4], [2, 5, 2]], [[12, 15, 10], [7, 14, 7], [4, 9, 4]], [[18, 9, 13], [13, 10, 10], [9, 9, 7], [4, 7, 4]], [[10, 9, 9], [7, 9, 6], [3, 6, 3]]].forEach((steps, n) => {
    const parts = [];
    let y = -3, x = 0, z = 0;
    steps.forEach(([w, h, d], i) => {
        const lean = [((n * 7 + i * 5) % 9) - 4, (n * 31 + i * 23) % 40 - 20, ((n * 5 + i * 7) % 11) - 5];
        parts.push([[x, y + h / 2, z], [w, h, d], lean, { mat: 'rock', shade: 0.05 * i - 0.04, i: 0.01 * i }]);
        if (i < steps.length - 1) parts.push([[x, y + h - 0.6, z], [steps[i + 1][0] + 1, 2, steps[i + 1][2] + 1], [0, lean[1], 0], { mat: 'core', glow: 1 }]);
        if (i < 2) parts.push([[x + (n % 2 ? -1 : 1) * w * 0.52, y + h * 0.42, z + (i ? 1 : -1) * d * 0.28], [Math.round(w * 0.45), Math.round(h * 0.7), Math.round(d * 0.5)], [lean[2] * 2, lean[1] + 30, (n % 2 ? 12 : -12)], { mat: 'rock', shade: -0.08 }]);
        y += h - 1; x += ((n * 3 + i) % 3 - 1) * 1.2; z += ((n + i * 2) % 3 - 1) * 1.0;
    });
    slab('peak_' + (n + 1), [0, 0, 0], [0, 0, 0], ...parts);
});
m.pack([/./]);
m.save(process.argv[2]);
