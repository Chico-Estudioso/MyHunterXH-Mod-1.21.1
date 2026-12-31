// El Dragón suelto: «orgullosa, le pone precio a todo». Pesado y lento: no salta, no corre si puede andar, y las cuatro patas se quedan en el suelo
// mientras el cuello hace el trabajo. Lo que se reconoce en negro: alas de membrana, cuernos hacia atrás, cuello en S y una cola larga con púas.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, fan, ramp } = require('./gestos');
const m = new Model('dragon', [144, 200]);
const HORN = -0.24;

// Una púa del lomo: una lámina echada hacia atrás.
const spike = (bone, name, y, z, h, lean = 40, long = 3) => m.plate(bone, name, [-0.5, y - 1, z - long / 2], [1, h + 1, long], 'beak', { r: [lean, 0, 0], o: [0, y, z], i: 0.08, opt: { shade: HORN, tip: 1 } });

// ── Tronco: un arcón. Entre las placas del pecho se ve el horno ──────────────
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 19, 0]);
m.box('body', 'barrel', [-5.5, 12.6, -4], [11, 11, 10], 'scale', { i: 0.1, opt: { shade: -0.07, big: 1.5 } });
m.box('body', 'belly_1', [-4, 11.4, -3.4], [8, 2, 4], 'beak', { i: 0.2, opt: { shade: 0.14 + 0.02 } });
m.box('body', 'belly_2', [-4, 11.6, 1.2], [8, 2, 4], 'beak', { i: 0.1, opt: { shade: 0.14 + -0.02 } });
spike('body', 'spike_3', 23.4, -1, 4); spike('body', 'spike_4', 23.4, 3.4, 4);

m.bone('chest', 'body', [0, 20, -4]);
m.box('chest', 'ribs', [-6, 12.4, -11], [12, 13, 8], 'scale', { i: 0.1, opt: { shade: -0.05, big: 1.5 } });
m.box('chest', 'withers', [-4, 24, -10], [8, 3, 9], 'scale', { r: [10, 0, 0], o: [0, 25, -7], opt: { shade: -0.03, big: 1.5 } });
m.box('chest', 'furnace', [-3, 12.6, -12.4], [6, 11, 2], 'gem', { opt: { glow: 1 } });
[[21.6, 9, 4, 10], [17.1, 8, 4, 0], [12.6, 7, 4, -10]].forEach(([y, w, h, lean], i) =>
    m.box('chest', `plate_${i + 1}`, [-w / 2, y - 0.2, -13.6], [w, h - 1, 3], 'beak', { r: [lean, 0, 0], o: [0, y + 1.5, -12], i: 0.05, opt: { shade: 0.14 + 0.06 - i * 0.04 } }));
m.box('chest', 'keel', [-4, 11, -10.6], [8, 2, 7], 'beak', { i: 0.15, opt: { shade: 0.14 + 0 } });
spike('chest', 'spike_1', 25.8, -8, 5, 36); spike('chest', 'spike_2', 25.4, -4.4, 5);

m.bone('hips', 'body', [0, 19, 5]);
m.box('hips', 'loin', [-5, 12.8, 5], [10, 10, 7], 'scale', { i: 0.1, opt: { shade: -0.07, big: 1.5 } });
m.box('hips', 'croup', [-4, 13.2, 11], [8, 8, 3], 'scale', { r: [-10, 0, 0], o: [0, 20, 11], i: 0.1, opt: { shade: -0.09, big: 1.5 } });
spike('hips', 'spike_5', 22.4, 7.6, 4); spike('hips', 'spike_6', 21.6, 11.6, 3, 46);

// ── Cuello en S, con cuatro juntas. Se modela de pie y se tumba con los huesos ─
const N = [-56, -26, -4], HEAD = 4;
m.bone('neck', 'chest', [0, 21.6, -8.6], [N[0], 0, 0]);
m.box('neck', 'neck_base', [-4, 19.6, -12.2], [8, 12, 7], 'scale', { i: 0.1, opt: { shade: -0.05, big: 1.5 } });
m.box('neck', 'throat_1', [-3, 21.4, -13.2], [6, 10, 2], 'beak', { i: 0.1, opt: { shade: 0.14 + 0.04 } });
m.bone('neck_mid', 'neck', [0, 31, -8.6], [N[1] - N[0], 0, 0]);
m.box('neck_mid', 'neck_middle', [-3, 29.4, -11.4], [6, 11, 6], 'scale', { i: 0.25, opt: { shade: -0.05, big: 1.5 } });
m.box('neck_mid', 'throat_2', [-2, 30.4, -12.3], [4, 9, 2], 'beak', { i: 0.25, opt: { shade: 0.14 + 0.06 } });
m.bone('neck_top', 'neck_mid', [0, 39.6, -8.6], [N[2] - N[1], 0, 0]);
m.box('neck_top', 'neck_upper', [-2.5, 38.2, -11], [5, 9, 5], 'scale', { i: 0.25, opt: { shade: -0.03, big: 1.5 } });
m.box('neck_top', 'throat_3', [-1.5, 39, -11.8], [3, 7, 2], 'beak', { i: 0.2, opt: { shade: 0.14 + 0.08 } });
[['neck', 24.4, 4], ['neck', 28.4, 4], ['neck_mid', 32.6, 4], ['neck_mid', 36.8, 4], ['neck_top', 41.2, 3], ['neck_top', 44.6, 3]].forEach(([b, y, h], i) => // en el cuello, de pie, las púas salen hacia atrás
    m.plate(b, `mane_spike_${i + 1}`, [-0.5, y - 1.5, b === 'neck' ? -6 : b === 'neck_mid' ? -6.2 : -6.6], [1, 3, h + 1], 'beak', { r: [-28, 0, 0], o: [0, y, -6.4], i: 0.08, opt: { shade: HORN, tip: 1 } }));

// ── Cabeza en cuña, con cuernos largos ───────────────────────────────────────
m.bone('head', 'neck_top', [0, 46.6, -8.8], [HEAD - N[2], 0, 0]);
m.box('head', 'skull', [-3.5, 45, -15], [7, 6, 8], 'face', { opt: { shade: -0.02 } });
m.box('head', 'snout', [-2.5, 45.4, -21.6], [5, 4, 7], 'face', { r: [-5, 0, 0], o: [0, 47, -15], i: 0.05, opt: { shade: -0.04 } });
m.box('head', 'snout_ridge', [-1.5, 48.8, -21], [3, 1, 8], 'beak', { r: [-9, 0, 0], o: [0, 49, -15], i: 0.1, opt: { shade: -0.14 } });
m.box('head', 'nose_horn', [-0.5, 48.8, -21.4], [1, 3, 2], 'beak', { r: [24, 0, 0], o: [0, 49, -20.4], i: 0.15, opt: { shade: HORN, tip: 1 } });
m.box('head', 'right_nostril', [1, 47.4, -22.2], [2, 2, 2], 'face', { r: [0, -12, 0], o: [2, 48, -21], opt: { shade: 0.04 } });
m.box('head', 'right_brow', [1.4, 49.4, -16.4], [3, 2, 7], 'beak', { r: [-12, -14, -10], o: [3, 50, -11], opt: { shade: -0.08 } });
m.box('head', 'right_cheek', [2.2, 44.4, -10.8], [2, 4, 4], 'scale', { r: [6, 10, 0], o: [3, 46, -9], i: 0.1, opt: { shade: -0.05, big: 1.5 } });
[[-20.6, 2], [-18, 1]].forEach(([z, h], i) => m.box('head', `right_fang_${i + 1}`, [1.5, 45.6 - h, z], [1, h, 1], 'beak', { i: 0.1 - i * 0.08, opt: { shade: 0.3, tip: 1 } }));
m.box('head', 'right_horn_a', [1.8, 49.6, -10], [2, 2, 6], 'beak', { r: [-26, 16, 0], o: [2.8, 50.4, -9.6], i: 0.35, opt: { shade: -0.18 } });
m.box('head', 'right_horn_b', [3.4, 52, -5], [2, 2, 6], 'beak', { r: [-8, 8, 0], o: [4.3, 52.8, -5], i: 0.1, opt: { shade: -0.24 } });
m.box('head', 'right_horn_c', [4.6, 53, 0], [1, 1, 6], 'beak', { r: [-34, -10, 0], o: [5, 53.4, 0.2], i: 0.2, opt: { shade: -0.34, tip: 1 } });
m.box('head', 'mouth_fire', [-1.5, 44.8, -18.6], [3, 1, 7], 'gem', { i: -0.12, opt: { glow: 1 } }); // solo se ve al abrir la boca
m.bone('right_ear', 'head', [3.4, 48, -8.6]); // la gola: tres espinas con piel, que se abren cuando se enfada
[[6, -18, 5], [22, -6, 6], [40, 8, 5]].forEach(([turn, dip, len], i) =>
    m.plate('right_ear', `right_frill_${i + 1}`, [3, 47.4 - i * 1.1, -9], [1, 2, len], i % 2 ? 'beak' : 'skin', { r: [dip, 58 - turn, 0], o: [3.5, 48 - i, -8.8], i: 0.1, opt: { flow: 'z', shade: i % 2 ? 0 : 0.1 } }));
m.bone('jaw', 'head', [0, 45.8, -11]);
m.box('jaw', 'jaw', [-2.5, 43, -20.4], [5, 2, 10], 'face', { r: [3, 0, 0], o: [0, 44.6, -11], i: -0.05, opt: { shade: -0.1 } });
m.box('jaw', 'right_jaw_fang', [1.3, 44.6, -19.8], [1, 2, 1], 'beak', { opt: { shade: 0.3, tip: 1 } });
m.box('jaw', 'chin', [-0.5, 41.6, -19.4], [1, 2, 3], 'beak', { r: [-26, 0, 0], o: [0, 43.4, -18.4], i: 0.1, opt: { shade: HORN, tip: 1 } });

// ── Patas de pilar, con tres garras delante y una detrás ─────────────────────
const claws = (bone, n, x, z, wide) => {
    [-1, 0, 1].forEach((s, i) => {
        m.box(bone, `${n}_toe_${i + 1}`, [x + s * wide - 1, 0.1, z - 3], [2, 2, 3], 'scale', { r: [0, -s * 12, 0], o: [x + s * wide, 1, z], i: 0.1, opt: { shade: -0.09, big: 1.5 } });
        m.box(bone, `${n}_claw_${i + 1}`, [x + s * wide - 0.5, 0.1, z - 5.6], [1, 1, 3], 'beak', { r: [0, -s * 12, 0], o: [x + s * wide, 1, z], i: 0.22, opt: { shade: -0.38, tip: 1 } });
    });
};
const FX = 6, FZ = -7;
m.bone('front_right_leg', 'chest', [FX, 18.4, FZ]);
m.box('front_right_leg', 'front_right_shoulder', [FX - 2.4, 11, FZ - 3.4], [5, 11, 7], 'scale', { r: [5, 0, -5], o: [FX, 18, FZ], i: 0.15, opt: { shade: -0.05, big: 1.5 } });
m.box('front_right_leg', 'front_right_scute', [FX + 0.8, 13.4, FZ - 2.6], [2, 7, 5], 'scale', { r: [5, 0, -12], o: [FX + 2, 19, FZ], i: 0.1, opt: { shade: 0.04, big: 1.5 } });
m.box('front_right_leg', 'front_right_arm', [FX - 2, 7.8, FZ - 2], [4, 5, 5], 'scale', { i: 0.1, opt: { shade: -0.09, big: 1.5 } });
m.plate('front_right_leg', 'front_right_elbow', [FX - 0.5, 8, FZ + 2], [1, 3, 4], 'beak', { r: [-24, 0, 0], o: [FX, 9.6, FZ + 2.4], i: 0.08, opt: { shade: HORN, tip: 1 } });
m.bone('front_right_shin', 'front_right_leg', [FX, 9, FZ + 0.2]);
m.box('front_right_shin', 'front_right_cannon', [FX - 1.5, 2, FZ - 1.4], [3, 8, 3], 'scale', { i: 0.35, opt: { shade: -0.11, big: 1.5 } });
m.bone('front_right_hoof', 'front_right_shin', [FX, 2.6, FZ + 0.2]);
m.box('front_right_hoof', 'front_right_palm', [FX - 2.5, 0, FZ - 2.6], [5, 3, 5], 'scale', { i: 0.1, opt: { shade: -0.11, big: 1.5 } });
claws('front_right_hoof', 'front_right', FX, FZ - 2, 1.8);

const BX = 5;
m.bone('back_right_leg', 'hips', [BX, 18, 8]);
m.box('back_right_leg', 'back_right_thigh', [BX - 2.4, 9.6, 4], [5, 12, 8], 'scale', { r: [8, 0, -4], o: [BX, 18, 8], i: 0.2, opt: { shade: -0.05, big: 1.5 } });
m.box('back_right_leg', 'back_right_scute', [BX + 1, 12.4, 5.2], [2, 7, 6], 'scale', { r: [8, 0, -11], o: [BX + 2, 18, 8], i: 0.1, opt: { shade: 0.04, big: 1.5 } });
m.bone('back_right_shin', 'back_right_leg', [BX, 11.4, 6.4]);
m.box('back_right_shin', 'back_right_gaskin', [BX - 2, 5.6, 4.6], [4, 7, 5], 'scale', { r: [-24, 0, 0], o: [BX, 11.6, 6.4], i: 0.15, opt: { shade: -0.09, big: 1.5 } });
m.bone('back_right_foot', 'back_right_shin', [BX, 6.6, 9]);
m.box('back_right_foot', 'back_right_cannon', [BX - 1.5, 1.8, 7.4], [3, 6, 3], 'scale', { r: [4, 0, 0], o: [BX, 6.8, 9.2], i: 0.3, opt: { shade: -0.11, big: 1.5 } });
m.box('back_right_foot', 'back_right_spur', [BX - 0.5, 5.6, 10], [1, 1, 4], 'beak', { r: [-30, 0, 0], o: [BX, 6.2, 10], i: 0.2, opt: { shade: HORN, tip: 1 } });
m.bone('back_right_hoof', 'back_right_foot', [BX, 2.6, 9]);
m.box('back_right_hoof', 'back_right_paw', [BX - 2.5, 0, 5.6], [5, 3, 5], 'scale', { i: 0.1, opt: { shade: -0.11, big: 1.5 } });
claws('back_right_hoof', 'back_right', BX, 6, 1.8);

// ── Cola: baja, corre a ras de suelo y acaba en una maza de púas ─────────────
const TURN = [30, 8, -8, -14, -12, -8, -4, 6], LEN = [7, 7, 6, 6, 6, 6, 5, 5], W = [6, 5, 5, 4, 4, 3, 3, 2];
let z = 13, up = 'hips', was = 0;
TURN.forEach((turn, i) => {
    const b = `tail_${i + 1}`, w = W[i];
    m.bone(b, up, [0, 18, z], [turn - was * 0, 0, 0]);
    m.box(b, b, [-w / 2, 18 - w / 2, z - 0.8], [w, w, LEN[i] + 1], 'scale', { i: 0.1, opt: { shade: -0.07, big: 1.5 }, sheet: 'tail' });
    if (i < 7) spike(b, `tail_spike_${i + 1}`, 18 + w / 2 - 0.4, z + LEN[i] * 0.5, i < 3 ? 4 : 3, 48);
    z += LEN[i]; up = b;
});
m.box('tail_8', 'tail_club', [-1.5, 16.5, z - 4], [3, 3, 4], 'beak', { i: 0.45, opt: { shade: -0.12 }, sheet: 'tail' });
m.box('tail_8', 'tail_point', [-0.5, 17.5, z - 0.4], [1, 1, 6], 'beak', { i: 0.25, opt: { shade: -0.32, tip: 1 }, sheet: 'tail' });
[[0, 62, 5], [2, 40, 4]].forEach(([dz, out, len], i) => m.box('tail_8', `right_tail_barb_${i + 1}`, [0.6, 17.5, z - 3.2 + dz], [1, 1, len], 'beak', { r: [0, out, 0], o: [1, 18, z - 3 + dz], i: 0.3 - i * 0.06, opt: { shade: -0.3, tip: 1 }, sheet: 'tail' }));

require('./alas_membrana')(m, 'chest', [4.6, 25, -6], 1.3);
m.box('tail_8', 'tail_barb_top', [-0.5, 18.6, z - 3], [1, 1, 4], 'beak', { r: [-58, 0, 0], o: [0, 19, z - 3], i: 0.25, opt: { shade: -0.3, tip: 1 }, sheet: 'tail' });
m.mirror();

m.locator('head', 'parte_eye', [0, 48, -14]);
m.locator('chest', 'parte_core', [0, 19, -8]);
m.locator('body', 'parte_hide', [0, 23.5, 0]);
m.locator('front_right_hoof', 'parte_claw', [FX, 1, -10]);

const used = m.pack([/^(body|chest|hips)$/, /^(neck.*|head|jaw|.*_ear)$/, /^tail/, /_right_(leg|shin|foot|hoof)$/, /_left_(leg|shin|foot|hoof)$/, /^(wing$|right_(wing|quill))/, /^left_(wing|quill)/]);
require('./dragon_mueve')(m, { both, keys, fan, ramp, wave });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
