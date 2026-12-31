// El Fénix suelto: el tranquilo. Lo ha visto acabar todo muchas veces. No pisa: flota despacio, con los ojos casi cerrados y las piernas colgando. Las plumas son
// oscuras junto al cuerpo y se vuelven fuego en la punta, y lleva una cola de cintas más larga que él. Le está volviendo a salir media ala izquierda.
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const m = new Model('fenix', [160, 144]);
const DOWN = (shade, o = {}) => ({ soft: 0.7, dark: 1, shade: shade - 0.2, ...o });

const Y = 25, LEAN = 40, REST = {
    neck: [[52, 0], [82, 0], [100, 0], [66, 0], [12, 0]], // el último es el de la cabeza
    train: [[-56, 0], [-40, 0], [-18, 0], [2, 0], [18, 0], [30, 0], [38, 0]],
    side: [[-48, 16], [-34, 30], [-20, 36], [-6, 32], [8, 22], [22, 10], [34, 2], [42, -4]],
};
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, Y, 0]);
// Del pecho a la rabadilla, echado hacia atrás. Lo que cuelga de él se dice ya girado
const turned = ([x, y, z]) => { const a = LEAN * Math.PI / 180, dy = y - Y; return [x, Y + dy * Math.cos(a) - z * Math.sin(a), dy * Math.sin(a) + z * Math.cos(a)].map(v => Math.round(v * 100) / 100); };
m.bone('torso', 'body', [0, Y, 0], [LEAN, 0, 0]);
m.box('body', 'chest', [-4, Y - 4, -8], [8, 8, 8], 'scales', { r: [LEAN, 0, 0], o: [0, Y, 0], sheet: 'torso', i: 0.1, opt: DOWN(-0.28) });
m.box('torso', 'keel', [-3, Y - 5.2, -7.4], [6, 4, 8], 'scales', { r: [-6, 0, 0], o: [0, Y - 3, -3], i: 0, opt: DOWN(-0.16) });
m.box('body', 'belly', [-3.5, Y - 3.6, -1], [7, 7, 7], 'scales', { r: [LEAN, 0, 0], o: [0, Y, 0], sheet: 'torso', i: 0, opt: DOWN(-0.34) });
m.box('body', 'rump', [-2.5, Y - 2.6, 5], [5, 5, 5], 'scales', { r: [LEAN, 0, 0], o: [0, Y, 0], sheet: 'torso', i: 0.05, opt: DOWN(-0.4) });
[[-6.6, 7, 0.02], [-2.4, 7, -0.05], [1.8, 6, 0.02], [5.4, 6, -0.05]].forEach(([z, len, tone], i) => { // el lomo, por filas
    m.plate('torso', `back_${i + 1}`, [-2, Y + 3.3 - i * 0.35, z], [4, 1, len], 'feather', { r: [-7, 0, 0], o: [0, Y + 3.8 - i * 0.35, z], opt: { flow: 'z', tip: 1, shade: -0.44 + tone } });
    m.plate('torso', `right_back_${i + 1}`, [1, Y + 2.7 - i * 0.35, z + 1], [3, 1, len], 'feather', { r: [-6, 14, -22], o: [2, Y + 3.2 - i * 0.35, z + 1], opt: { flow: 'z', tip: 1, shade: -0.52 - tone } });
});
[[-5.2, 0, 6, 4], [-3.4, 1.7, 7, 3], [-1.2, 0, 7, 4], [1, 1.6, 6, 3]].forEach(([z, x, len, w], i) => { // la pechera, con el calor de dentro asomando por las puntas
    const put = (name, cx) => m.plate('torso', name, [cx - w / 2, Y - 6 + i * 0.5, z - 2], [w, 1, len], 'flame', { r: [9, cx * 4, 0], o: [cx, Y - 5 + i * 0.5, z - 2], i: 0.02, opt: { flow: 'z', tip: 1, heat: [-0.1, 1.15], shade: -0.12 } });
    if (x) put(`right_bib_${i + 1}`, x); else put(`bib_${i + 1}`, 0);
});

// ── Cuello, fino y en ese, y cabeza pequeña con tres plumas de fuego ─────────
const neck = s.build(m, { name: 'neck', parent: 'body', from: turned([0, Y + 0.4, -6]), sign: -1, len: 4, rest: REST.neck.slice(0, -1), draw: (i, bone, [, y, z], L) => {
    const t = [6, 5, 4, 4][i];
    m.box(bone, bone, [-t / 2, y - t / 2, z - L - 1], [t, t, L + 2], 'scales', { i: i % 2 ? 0.05 : 0.15, sheet: 'neck', opt: DOWN(-0.26 + i * 0.05) });
    m.plate(bone, `${bone}_mane`, [-1.5, y + t / 2 - 0.4, z - L + 0.4], [3, 1, 6], 'flame', { r: [-24 - i * 4, 0, 0], o: [0, y + t / 2, z - L + 0.4], sheet: 'neck', opt: { flow: 'z', tip: 1, heat: [-0.1, 1.05], shade: -0.2 } });
    if (i < 2) m.plate(bone, `${bone}_right_ruff`, [t / 2 - 0.6, y - 1.5, z - L + 1], [1, 3, 6], 'flame', { r: [0, 24, 0], o: [t / 2, y, z - L + 1], sheet: 'neck', opt: { flow: 'z', tip: 1, heat: [-0.1, 1.05], shade: -0.18 } });
} });
const [, HY, HZ] = neck.end, turn = s.angles(-1, REST.neck)[4].map(v => Math.round(v * 1000) / 1000);
m.bone('head', neck.last, neck.end, turn);
m.box('head', 'skull', [-2.5, HY - 2.4, HZ - 5], [5, 5, 6], 'scales', { i: 0.05, opt: DOWN(-0.02) });
m.box('head', 'brow', [-2, HY + 1.4, HZ - 6], [4, 1, 5], 'face', { r: [6, 0, 0], o: [0, HY + 2, HZ - 4], i: 0.15, opt: { shade: 0 } });
m.box('head', 'cere', [-1.5, HY - 1.6, HZ - 6.4], [3, 3, 2], 'beak', { i: 0.1, opt: { shade: -0.04 } });
m.box('head', 'beak', [-1, HY - 1.2, HZ - 10], [2, 2, 5], 'beak', { r: [-8, 0, 0], o: [0, HY, HZ - 6], i: 0.1, opt: { shade: -0.12 } });
m.box('head', 'hook', [-0.5, HY - 3.2, HZ - 10.8], [1, 3, 1], 'beak', { r: [-20, 0, 0], o: [0, HY - 0.6, HZ - 10], i: 0.2, opt: { shade: -0.24, tip: 1 } });
m.box('head', 'right_eye', [2.1, HY - 1, HZ - 4.4], [1, 2, 3], 'gem', { r: [0, 6, 0], o: [2.5, HY, HZ - 3], i: -0.1, opt: { glow: 1 } });
m.bone('right_lid', 'head', [2.9, HY + 1.6, HZ - 3]);
m.box('right_lid', 'right_lid', [2.1, HY - 0.4, HZ - 4.6], [1, 2, 3], 'face', { r: [0, 6, 0], o: [2.5, HY, HZ - 3], i: 0.12, opt: { shade: -0.3 } });
m.plate('head', 'right_lash', [2.2, HY + 0.6, HZ - 2.6], [1, 2, 9], 'flame', { r: [-16, 16, 0], o: [2.8, HY + 1.4, HZ - 2.4], i: 0.02, opt: { flow: 'z', tip: 1, heat: [0.1, 1.2], shade: -0.1 } });
m.bone('jaw', 'head', [0, HY - 1.6, HZ - 4]);
m.box('jaw', 'jaw', [-1, HY - 2.6, HZ - 9], [2, 1, 6], 'beak', { r: [-4, 0, 0], o: [0, HY - 2, HZ - 4], i: 0.05, opt: { shade: -0.26 } });
[['crest_1', 0, 0, 10, 40], ['right_crest', 1.4, 20, 8, 28]].forEach(([b, x, yaw, len, lift]) => {
    m.bone(b, 'head', [x, HY + 2.2, HZ - 1.6], [-lift, yaw, 0]);
    m.plate(b, b, [x - 1, HY + 1.7, HZ - 2], [2, 1, len], 'flame', { opt: { flow: 'z', heat: [0, 0.75], shade: -0.06 } });
    m.bone(b + '_end', b, [x, HY + 2.2, HZ - 2.6 + len], [22, 0, 0]);
    m.plate(b + '_end', b + '_end', [x - 1.5, HY + 1.7, HZ - 3.2 + len], [3, 1, 7], 'flame', { opt: { flow: 'z', tip: 1, run: 1, heat: [0.6, 1.4], shade: 0 } });
});

// ── Alas, piernas y cola de cintas ───────────────────────────────────────────
const [, WY, WZ] = turned([0, Y + 2.2, -4]);
m.box('body', 'right_shoulder', [2, WY - 2, WZ - 2], [3, 4, 4], 'scales', { i: 0.1, sheet: 'torso', opt: DOWN(-0.24) });
require('./alas_fuego')(m, 'body', [4, WY, WZ]);
const [, LY, LZ] = turned([0, Y - 3, 1.5]);
m.bone('right_thigh', 'body', [2.4, LY + 1, LZ], [-14, 0, 0]);
m.box('right_thigh', 'right_thigh', [0.9, LY - 5, LZ - 2], [3, 6, 4], 'scales', { i: 0.15, sheet: 'leg', opt: DOWN(-0.34) });
m.plate('right_thigh', 'right_breech', [0.9, LY - 9.4, LZ + 1], [3, 7, 1], 'flame', { r: [-16, 0, 0], o: [2.4, LY - 2.6, LZ + 1.6], sheet: 'leg', opt: { flow: 'down', tip: 1, heat: [-0.1, 1.1], shade: -0.24 } });
m.bone('right_shank', 'right_thigh', [2.4, LY - 4.6, LZ], [24, 0, 0]);
m.box('right_shank', 'right_shank', [1.9, LY - 10.6, LZ - 0.5], [1, 7, 1], 'scale', { i: 0.22, sheet: 'leg', opt: { shade: -0.1 } });
m.bone('right_foot', 'right_shank', [2.4, LY - 10.4, LZ], [-34, 0, 0]);
[[-1, 26], [0, 0], [1, -26]].forEach(([x, yaw], i) => {
    m.box('right_foot', `right_toe_${i + 1}`, [1.9 + x * 0.5, LY - 11, LZ - 3.6], [1, 1, 4], 'scale', { r: [0, yaw, 0], o: [2.4 + x * 0.5, LY - 10.5, LZ], i: 0.05, sheet: 'leg', opt: { shade: -0.04 } });
    m.box('right_foot', `right_claw_${i + 1}`, [1.9 + x * 0.5, LY - 11, LZ - 5.2], [1, 1, 2], 'beak', { r: [-24, yaw, 0], o: [2.4 + x * 0.5, LY - 10.5, LZ - 1.6], i: -0.12, sheet: 'leg', opt: { shade: -0.3, tip: 1 } });
});
m.box('right_foot', 'right_spur', [1.9, LY - 11, LZ + 0.2], [1, 1, 3], 'beak', { r: [22, 0, 0], o: [2.4, LY - 10.5, LZ], i: -0.05, sheet: 'leg', opt: { shade: -0.26, tip: 1 } });

const root = turned([0, Y + 0.4, 9]);
const ribbon = (name, from, rest, len, wide) => s.build(m, { name, parent: 'body', from, sign: 1, len, rest, draw: (i, bone, [x, y, z], L) => {
    const n = rest.length, last = i === n - 1, a = i / n, heat = [a * 0.95 - 0.12, (i + 1) / n * 0.95 - 0.12], sheet = name.replace('right_', '');
    if (last) { // la punta: una lágrima de fuego con su ojo
        m.plate(bone, bone, [x - 3, y - 0.5, z - 1], [6, 1, 12], 'flame', { sheet, opt: { flow: 'z', tip: 1, run: 1, heat: [0.6, 1.35] } });
        m.box(bone, bone + '_eye', [x - 1, y - 0.5, z + 2], [2, 1, 3], 'gem', { r: [0, 0, 0], i: 0.18, sheet, opt: { glow: 1 } });
        return;
    }
    const w = wide - (i > n / 2 ? 1 : 0);
    m.plate(bone, bone, [x - w / 2, y - 0.5, z - 0.6], [w, 1, L + 1], 'flame', { i: i % 2 * 0.04, sheet, opt: { flow: 'z', run: 1, heat, shade: -0.26 } });
    if (i > 0) for (const k of name.includes('right') ? ['barb_a', 'barb_b'] : ['right_barb']) { // lenguas a los lados: así es fuego y no una cinta
        const e = k === 'barb_b' ? -1 : 1, d = (i + (e < 0 ? 1 : 0)) % 2 * 1.6;
        m.plate(bone, `${bone}_${k}`, [x + e * w / 2 - 1, y - 0.35, z + d], [2, 1, 6], 'flame', { r: [-6, e * 26, 0], o: [x + e * w / 2, y, z + d], sheet, opt: { flow: 'z', tip: 1, heat: [heat[0], heat[1] + 0.5], shade: -0.2 } });
    }
} });
ribbon('train', root, REST.train, 6, 3);
ribbon('right_train', [1.6, root[1] + 0.4, root[2] - 0.6], REST.side, 6, 3);
m.bone('tail', 'body', root, [-50 + 180 - 180, 0, 0]);
[[0, 0, 10], [16, 1, 9]].forEach(([yaw, k, len]) => m.plate('tail', k ? 'right_tail_fan' : 'tail_fan', [-2 + k * 1.2, root[1] + 0.8 - k * 0.3, root[2] - 2], [4, 1, len], 'flame', { r: [100, yaw, 0], o: [k * 1.2, root[1] + 0.6, root[2] - 1], sheet: 'torso', opt: { flow: 'z', tip: 1, heat: [-0.2, 1.05], shade: -0.3 } }));

m.mirror();
// Media ala izquierda, volviendo a salir: dos plumas quemadas y cortas, y una cresta a medio crecer
for (const c of m.cubes) {
    if (['left_quill_4', 'left_quill_5', 'left_wing_long_5'].includes(c.name)) c.opt = { ...c.opt, shade: -0.52, heat: [-0.6, 0.2] };
    if (['left_ember_4', 'left_ember_5'].includes(c.name)) { c.opt = { ...c.opt, shade: -0.4, heat: [-0.2, 0.75] }; c.size = [c.size[0], 1, 5]; }
}
m.locator('head', 'parte_eye', [2.9, HY, HZ - 3]);
m.locator('body', 'parte_core', turned([0, Y - 4, -4]));
m.locator('right_ember_2', 'parte_feather', m.bones.find(b => b.name === 'right_ember_2').pivot);
m.locator('right_foot', 'parte_claw', [2.4, LY - 11, LZ - 4]);

require('./fenix_mueve')(m, s, REST);
const used = m.pack([/^(head|jaw|right_lid|left_lid|.*crest.*)$/, /^neck/, /^torso/, /^leg|_leg|^left_leg/, /^train/, /wing/]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
