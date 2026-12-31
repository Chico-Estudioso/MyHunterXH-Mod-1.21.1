// El Kukulkán suelto: el bromista. Una serpiente larguísima que no toca el suelo, enroscada en el aire con el cuello en alto, y una corona de plumas que
// abre y cierra según le hace gracia. Se modela derecha y a la misma altura: la postura sale de los rumbos (serpiente.js).
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const m = new Model('kukulkan', [144, 112]);

const Y = 16, REST = {
    neck: [[5, 0], [38, 0], [82, 0], [96, 0], [58, 0], [14, 0], [-4, 0]], // el último es el de la cabeza
    tail: [[-52, 0], [-14, 70], [-10, 115], [-10, 158], [-9, 198], [-9, 238], [-8, 278], [-6, 318], [8, 352], [20, 380]],
};
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, Y, 0]);

// Cada tramo: escama oscura, una pluma tumbada en el lomo y otra a cada lado. Todas miran hacia la cola.
const plumes = (bone, x, y, z, t, i) => {
    const w = Math.max(2, Math.round(t - 1)), len = t > 4 ? 7 : 6, tone = i % 2 ? -0.26 : -0.02;
    m.plate(bone, `${bone}_plume`, [-w / 2, y + t / 2 - 0.3, z], [w, 1, len], 'feather', { r: [-15, 0, 0], o: [0, y + t / 2, z], opt: { flow: 'z', tip: 1, shade: tone } });
    if (t > 3) m.plate(bone, `${bone}_right_plume`, [t / 2 - 0.2, y - t / 2 + 1, z + 0.6], [1, Math.min(4, t - 2), len - 1], 'feather', { r: [0, 15, -14], o: [t / 2, y + 0.5, z + 0.6], opt: { flow: 'z', tip: 1, shade: i % 2 ? -0.06 : -0.24 } });
};
m.box('body', 'coil', [-3.5, Y - 3.5, -5], [7, 7, 10], 'scale', { opt: { shade: -0.3, big: 1.3 } });
plumes('body', 0, Y, -4, 7, 0);

const THICK = { neck: [7, 6, 6, 5, 5, 5], tail: [7, 6, 6, 6, 5, 5, 5, 4, 3, 2] };
const neck = s.build(m, { name: 'neck', parent: 'body', from: [0, Y, -3.5], sign: -1, len: 5, rest: REST.neck.slice(0, -1), draw: (i, bone, [, y, z], L) => {
    const t = THICK.neck[i];
    m.box(bone, bone, [-t / 2, y - t / 2, z - L - 1.5], [t, t, L + 3], 'scale', { i: i % 2 ? 0 : 0.08, sheet: 'neck', opt: { shade: -0.3, big: 1.2 } });
    m.plate(bone, `${bone}_belly`, [-(t - 2) / 2, y - t / 2 - 0.5, z - L - 0.6], [t - 2, 1, L + 1], 'scales', { i: 0.02, sheet: 'neck', opt: { soft: 0.4, shade: -0.04 } });
    plumes(bone, 0, y, z - L, t, i + 1);
} });
const tail = s.build(m, { name: 'tail', parent: 'body', from: [0, Y, 3.5], sign: 1, len: i => [6, 6, 6, 6, 5, 5, 5, 5, 4, 4][i], rest: REST.tail, draw: (i, bone, [, y, z], L) => {
    const t = THICK.tail[i];
    m.box(bone, bone, [-t / 2, y - t / 2, z - 1.5], [t, t, L + 3], 'scale', { i: i % 2 ? 0 : 0.08, sheet: 'tail', opt: { shade: -0.3 - i * 0.01, big: 1.2 } });
    plumes(bone, 0, y, z, t, i);
} });
// La punta: un abanico
m.bone('tail_fan', tail.last, tail.end, [0, 0, 0]);
m.plate('tail_fan', 'tail_fan_mid', [-1.5, Y - 0.5, tail.end[2] - 0.5], [3, 1, 11], 'feather', { opt: { flow: 'z', tip: 1, shade: 0.02 } });
m.bone('right_fan', 'tail_fan', tail.end);
[[24, 10, 0.3], [48, 8, -0.2]].forEach(([turn, len, up], i) => m.plate('right_fan', `right_fan_${i + 1}`, [-1.5, Y - 0.5 + up, tail.end[2] - 0.2], [3, 1, len], 'feather', { r: [0, turn, 0], o: tail.end, opt: { flow: 'z', tip: 1, shade: i ? 0 : -0.24 } }));

// ── Cabeza: ancha y plana, con diadema de oro, una gema en la frente y discos en las orejas ─
const Z = neck.end[2], turn = s.angles(-1, REST.neck)[6].map(v => Math.round(v * 1000) / 1000);
m.bone('head', neck.last, neck.end, turn);
m.box('head', 'skull', [-3.5, Y - 2, Z - 5], [7, 5, 7], 'scale', { i: 0.05, opt: { shade: -0.16 } });
m.box('head', 'snout', [-2.5, Y - 1.8, Z - 11], [5, 4, 7], 'scale', { r: [-5, 0, 0], o: [0, Y, Z - 5], i: 0, opt: { shade: -0.12 } });
m.box('head', 'lip', [-2, Y - 1.6, Z - 12], [4, 2, 2], 'scale', { r: [-5, 0, 0], o: [0, Y, Z - 5], i: 0.1, opt: { shade: -0.04 } });
m.box('head', 'right_brow', [1.2, Y + 2.6, Z - 6.6], [3, 1, 5], 'scale', { r: [-8, -12, -14], o: [2.6, Y + 3, Z - 4], i: 0.15, opt: { shade: 0.02 } });
m.box('head', 'diadem', [-3.5, Y + 2.4, Z - 2.6], [7, 1, 2], 'metal', { i: 0.35 });
m.box('head', 'brow_gem', [-1, Y + 2.6, Z - 5], [2, 1, 2], 'gem', { r: [-6, 45, 0], o: [0, Y + 3, Z - 4], i: 0.1, opt: { glow: 1 } });
m.box('head', 'right_spool', [3.2, Y - 1.4, Z - 1.6], [1, 3, 3], 'metal', { i: 0.15 });
m.box('head', 'right_spool_gem', [3.8, Y - 0.4, Z - 0.6], [1, 1, 1], 'gem', { i: 0.1, opt: { glow: 1 } });
for (const k of ['right_fang']) m.box('head', k, [1, Y - 3.6, Z - 11], [1, 3, 1], 'beak', { r: [-5, 0, 0], o: [0, Y, Z - 5], i: 0, opt: { shade: 0.3, tip: 1, flow: 'down' } });
m.bone('jaw', 'head', [0, Y - 1.6, Z - 2]);
m.box('jaw', 'jaw', [-2, Y - 3.4, Z - 11], [4, 2, 10], 'muzzle', { r: [2, 0, 0], o: [0, Y - 2, Z - 2], i: 0.1, opt: { shade: 0 } });
m.bone('tongue', 'jaw', [0, Y - 1.6, Z - 8]);
m.box('tongue', 'tongue', [-0.5, Y - 2, Z - 14], [1, 1, 6], 'gem', { i: -0.15, opt: { shade: -0.3 } });
m.box('tongue', 'right_tongue', [-0.5, Y - 2, Z - 16.6], [1, 1, 3], 'gem', { r: [0, -22, 0], o: [0, Y - 1.5, Z - 13.8], i: -0.2, opt: { shade: -0.3 } });

// La corona: medio círculo de plumas largas por detrás de la cabeza, y otra fila corta delante. En reposo, echada hacia atrás
const C = [0, Y + 1.4, Z + 1], LEAN = 42;
const ray = (bone, name, a, len, w, row, tone) => m.plate(bone, name, [-w / 2, C[1] - 0.2, C[2] - 0.5 - row * 0.9], [w, len + 2, 1], 'feather', { r: [LEAN + row * -10, 0, -a], o: C, opt: { flow: 'y', tip: 1, shade: tone } });
m.bone('crown_1', 'head', C);
ray('crown_1', 'crown_long', 0, 13, 3, 0, 0.06);
m.bone('right_crown_1', 'head', C);
[[26, 13, -0.24], [52, 12, 0.06]].forEach(([a, len, tone], i) => ray('right_crown_1', `right_crown_long_${i + 1}`, a, len, 3, 0, tone));
[[13, 6, -0.12], [39, 6, -0.3]].forEach(([a, len, tone], i) => ray('right_crown_1', `right_crown_short_${i + 1}`, a, len, 3, 1, tone));
m.bone('right_crown_2', 'head', C);
[[78, 11, -0.24], [104, 9, 0.06]].forEach(([a, len, tone], i) => ray('right_crown_2', `right_crown_long_${i + 3}`, a, len, 3, 0, tone));
ray('right_crown_2', 'right_crown_short_3', 65, 6, 3, 1, -0.12);
ray('right_crown_2', 'right_crown_short_4', 91, 5, 3, 1, -0.3);
m.mirror();

m.locator('head', 'parte_eye', [0, Y, Z - 12]);
m.locator('head', 'parte_fang', [1.5, Y - 3, Z - 10.5]);
m.locator('tail_10', 'parte_feather', tail.end);
m.locator('body', 'parte_core', [0, Y - 3.5, 0]);
m.locator('body', 'parte_hide', [0, Y + 3.5, 0]);

const used = m.pack([/^(body|tail)$/, /^neck/, /^(head|jaw|tongue)$/, /crown/, /^tail_\d/, /fan/]);
require('./kukulkan_mueve')(m, s, REST);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
