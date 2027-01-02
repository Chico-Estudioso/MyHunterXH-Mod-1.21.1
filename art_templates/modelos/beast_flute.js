// La Flauta de las tres bestias: tres tubos abiertos en abanico desde una sola boquilla, uno por bestia, y las notas de piedra de luz con las que las llama. Los tres tubos son de lo mismo que ellas:
// el corto y ancho, de madera, con su parche y su cuerda; el largo, de latón, con la boca de trompeta; y el curvo, de oro, con tres cuerdas de arpa.
'use strict';
const { Model } = require('./taller');
const F = require('./flauta');
const m = new Model('beast_flute', [160, 128]), slab = require('./losas')(m, [0, 0, 0], 'metal');
const NOTE = ['3c3c4c', '6c6c80', '9c9cb0', 'd0d0de', 'ffffff'];
m.paint = F.paint({
    wood: ['14090c', '2e1318', '521f24', '7c3530', 'aa5c42', 'dc9a6c'],
    gold: ['33200e', '6c441a', 'a87428', 'd6a848', 'f2d684', 'fffbe2'],
    tube: ['33200e', '6c441a', 'a87428', 'd6a848', 'f2d684', 'fffbe2'],
    drum: ['54402a', '86704a', 'b49c70', 'd6c294', 'eee2be', 'fdf8e4'],
    note: NOTE,
    glow: ['5c5c6c', '8c8c9c', 'b8b8c8', 'e4e4ee', 'ffffff'],
});
const { at, tube } = F.kit(m), Y = 16;
m.bone('root', null, [0, 0, 0]);

// ── La flauta: la boca en el cero, y hacia -z ────────────────────────────────
m.bone('flauta', 'root', [0, Y, 0]);
at('flauta', 'pico', [0, Y + 0.3, -1.2], [2, 2, 4], 'beak', 'horn', { shade: 0.06 });
at('flauta', 'labio', [0, Y - 0.6, 0.2], [3, 1, 2], 'beak', 'horn', { shade: -0.04 });
at('flauta', 'aro', [0, Y, -3.4], [4, 4, 1], 'copper', 'brass', { i: 0.2 });
at('flauta', 'nudo', [0, Y, -5.6], [7, 4, 4], 'husk', 'wood', { shade: 0.02 }); // donde se abren los tres
at('flauta', 'nudo_alto', [0, Y + 2.2, -5.4], [5, 1, 3], 'husk', 'wood', { shade: 0.1 });
for (const s of [-1, 1]) at('flauta', `cuerno_${s < 0 ? 'izq' : 'der'}`, [s * 4.2, Y + 1.6, -4.6], [3, 2, 2], 'beak', 'horn', { r: [0, 0, s * 28], shade: -0.02 });
// El corto y ancho, a la izquierda
m.bone('tubo_1', 'root', [-2, Y, -6.6], [0, 24, 0]);
tube('tubo_1', 'caja', [-2, Y, -15.6], 5, 10, 'husk', 'wood', { shade: 0.04 });
tube('tubo_1', 'canto', [-2, Y, -16.4], 7, 2, 'copper', 'brass', {});
at('tubo_1', 'parche', [-2, Y, -16.7], [5, 5, 1], 'skin', 'drum', { shade: 0.06 });
for (const k of [0, 1, 2]) at('tubo_1', 'cuerda_' + k, [-2, Y + 2.9, -8.6 - k * 2.6], [5, 1, 1], 'fibre', 'rope', { r: [0, k % 2 ? 24 : -24, 0] });
// El largo, en medio, con su campana
m.bone('tubo_2', 'root', [0, Y, -7]);
tube('tubo_2', 'vara', [0, Y, -24], 3, 18, 'copper', 'tube', { shade: 0.02 });
tube('tubo_2', 'anillo_a', [0, Y, -13], 5, 1, 'copper', 'brass', {});
tube('tubo_2', 'anillo_b', [0, Y, -20], 5, 1, 'copper', 'brass', {});
tube('tubo_2', 'campana_a', [0, Y, -26.6], 5, 3, 'copper', 'tube', { shade: 0.06 });
tube('tubo_2', 'campana_b', [0, Y, -28.6], 8, 2, 'copper', 'tube', { shade: 0.1 });
at('tubo_2', 'garganta', [0, Y, -28.9], [5, 5, 1], 'maw', 'dark', { shade: -0.2 });
// El curvo, a la derecha, con sus cuerdas
m.bone('tubo_3', 'root', [2, Y, -6.6], [0, -24, 0]);
const ARC = [[2, -6.6], [3.6, -11.4], [3.2, -16.2], [0.4, -20.2], [-2.2, -21.6]];
const beam = F.beam({ at });
for (let i = 0; i + 1 < ARC.length; i++) beam('tubo_3', 'arco_' + i, 'xz', Y, ARC[i], ARC[i + 1], [3, 3], 'copper', 'gold', { shade: 0.03 * (i % 2) });
at('tubo_3', 'voluta', [-3, Y, -21], [2, 4, 3], 'copper', 'gold', { shade: 0.1 });
[[-10.4, 3.6], [-13.8, 4.2], [-17.2, 3.2]].forEach(([z, w], i) => at('tubo_3', 'cuerda_' + i, [3.2 - w / 2, Y, z], [Math.round(w) + 1, 1, 1], 'light', 'glow', { i: -0.3, r: [0, 18, 0], more: { glow: 1 } }));
// Los agujeros de los dedos: uno por hueso, para encenderlos de uno en uno con lo que toca
[['tubo_1', -2, 3, -9.6], ['tubo_1', -2, 3, -13.2], ['tubo_2', 0, 1.9, -10.6], ['tubo_2', 0, 1.9, -16.4], ['tubo_3', 3.5, 1.9, -12], ['tubo_3', 2.4, 1.9, -17.4]].forEach(([bone, x, y, z], i) => {
    at(bone, 'cerco_' + i, [x, Y + y, z], [3, 1, 3], 'copper', 'brass', { i: -0.1 });
    m.bone('hueco_' + (i + 1), 'root', [x, Y + y + 0.4, z]);
    at('hueco_' + (i + 1), 'luz_' + i, [x, Y + y + 0.4, z], [2, 1, 2], 'light', 'glow', { i: -0.15, more: { glow: 1 } });
});

// ── Las notas: cada una en su hueso, con el centro en el cero y de cara a -z ─
const note = { mat: 'metal', paint: 'note', glow: 1 }, n = (mid, size, rot, shade = 0) => [mid, size, rot, { ...note, shade }];
// La del tambor, la más ancha que hay: un aro entre dos pares de barras
slab('nota_1', [40, Y, 0], [0, 0, 0], n([0, 4, 0], [12, 3, 5], null, 0.1), n([0, -4, 0], [12, 3, 5], null, -0.06), n([-6, 0, 0], [3, 7, 5], null, 0.02), n([6, 0, 0], [3, 7, 5], null, 0.02),
    ...[-1, 1].flatMap(s => [n([s * 9.5, 0, 0], [2, 18, 4], null, 0.06), n([s * 13, 0, 0], [2, 14, 3], null, -0.02)]));
// La de la trompeta: la cabeza, la plica y dos corchetes que se van hacia atrás como humo
slab('nota_2', [-40, Y, 0], [0, 0, 0], n([-4, -9, 0], [9, 6, 5], [0, 0, 20], 0.06), n([-4, -9, 0], [7, 8, 4], [0, 0, 20], 0), n([0, 3, 0], [2, 24, 3], null, 0.08),
    ...[0, 1].flatMap(k => [n([3.4, 13 - 6 * k, 0], [7, 3, 3], [0, 0, -24], 0.1), n([9, 9.6 - 6 * k, 0], [7, 3, 3], [0, 0, -40], 0.04), n([13, 4.6 - 6 * k, 0], [3, 7, 2], [0, 0, 14], -0.02)]));
// La del arpa: un acorde de tres, y a su lado la raya que dice que se toca cuerda a cuerda
slab('nota_3', [40, Y + 40, 0], [0, 0, 0], ...[-8, -1, 6].flatMap((y, i) => [n([-3 + i % 2 * 1.5, y, 0], [8, 5, 5], [0, 0, 18], 0.02 + 0.04 * i), n([-3 + i % 2 * 1.5, y, 0], [6, 6, 4], [0, 0, 18], -0.02)]), n([2.4, 4, 0], [2, 24, 3], null, 0.08),
    ...[0, 1, 2, 3, 4, 5].map(i => n([-10.5, -9 + i * 4, 0], [2, 5, 2], [0, 0, i % 2 ? 34 : -34], 0.04)));
// La pequeña, la que corre por los hilos
slab('corchea', [-40, Y + 40, 0], [0, 0, 0], n([-1.6, -4, 0], [5, 4, 3], [0, 0, 18], 0.06), n([0.8, 1, 0], [1, 11, 2], null, 0.08), n([3, 5, 0], [4, 2, 2], [0, 0, -30], 0.04), n([5, 2.6, 0], [2, 4, 1], [0, 0, 10], 0));
// La clave, que no es la de nadie: tres puntas que salen de una espiral, como los tres tubos de la boquilla
slab('clave', [0, Y + 70, 0], [0, 0, 0],
    n([0, 2, 0], [3, 34, 4], null, 0.10), n([0, 20, 0], [5, 5, 5], [0, 0, 45], 0.14),
    ...[-1, 1].flatMap(s => [n([s * 4, 9, 0], [9, 3, 4], [0, 0, s * 38], 0.06), n([s * 8.6, 15, 0], [3, 8, 4], [0, 0, s * -8], 0.08), n([s * 8, 20, 0], [3, 5, 4], [0, 0, s * 20], 0.12)]),
    // la espiral de abajo
    n([5, -4, 0], [9, 3, 4], [0, 0, 20], 0.04), n([10, -9, 0], [3, 9, 4], [0, 0, -6], 0.02), n([6, -15, 0], [9, 3, 4], [0, 0, 24], -0.02), n([-2, -17, 0], [9, 3, 4], [0, 0, -8], -0.04), n([-7.4, -12.6, 0], [3, 8, 4], [0, 0, 12], 0), n([-3, -8.4, 0], [7, 3, 4], [0, 0, 12], 0.04));
// El calderón, el que manda quedarse quieto: medio arco y un punto debajo
slab('calderon', [0, Y + 120, 0], [0, 0, 0], ...[-72, -48, -24, 0, 24, 48, 72].map(a => n([13 * Math.sin(a * Math.PI / 180), 13 * Math.cos(a * Math.PI / 180) - 6, 0], [7, 4, 5], [0, 0, -a], 0.1 - Math.abs(a) / 700)), n([0, -4, 0], [5, 5, 5], [0, 0, 45], 0.12), n([0, -4, 0], [5, 5, 5], null, 0.06));
// La barra del final: una fina y una gorda
slab('barra', [40, Y + 80, 0], [0, 0, 0], n([-2.4, 0, 0], [1, 18, 2], null, 0), n([1.4, 0, 0], [3, 18, 3], null, 0.1));
m.pack([/./]);
m.save(process.argv[2]);
