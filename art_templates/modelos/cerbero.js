// El Cerbero suelto: tres voces que nunca están de acuerdo. Un perro guardián ancho de hombros y bajo de grupa, con tres cabezas a tres alturas, y cada
// una con lo suyo: la de en medio, grande y serena; la de la derecha (a), de orejas tiesas, que lo olisquea todo; la de la izquierda (b), gacha, con las
// orejas echadas atrás y media partida, que gruñe. Llevan a y b, y no right y left, para que mirror() no las haga gemelas.
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, ramp } = require('./gestos');
const m = new Model('cerbero', [144, 128]);

// ── Tronco: todo hombro. El lomo cae hacia la grupa ──────────────────────────
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 16.4, 0]);
m.box('body', 'barrel', [-4.5, 10.6, -3.6], [9, 9, 9], 'fur', { r: [5, 0, 0], o: [0, 16, 0], i: 0.15 });
m.bone('chest', 'body', [0, 17, -3]);
m.box('chest', 'ribs', [-6.5, 9.4, -11], [13, 12, 9], 'fur', {});
m.box('chest', 'withers', [-5, 20, -10], [10, 3, 9], 'fur', { r: [9, 0, 0], o: [0, 21, -6], i: 0.1, opt: { shade: 0.04 } });
m.box('chest', 'brisket', [-4, 8, -11.6], [8, 5, 6], 'fur', { r: [-8, 0, 0], o: [0, 10, -8], opt: { shade: -0.05 } });
m.bone('hips', 'body', [0, 16.4, 4]);
m.box('hips', 'loin', [-4, 10.8, 4], [8, 8, 8], 'fur', { r: [6, 0, 0], o: [0, 16, 4], i: 0.05 });
// El pelo del lomo, en tres hileras que se erizan
[[-7, 23, 9, 9, 30], [-0.6, 20.8, 7, 8, 26], [5.4, 19.2, 5, 7, 22]].forEach(([z, y, w, len, lift], i) => {
    m.bone(`mane_${i + 1}`, ['chest', 'body', 'hips'][i], [0, y - 0.8, z]);
    m.plate(`mane_${i + 1}`, `mane_${i + 1}_top`, [-w / 2, y - 1, z - 0.5], [w, 1, len], 'hair', { r: [-lift, 0, 0], o: [0, y - 0.8, z], opt: { flow: 'z', tip: 1, shade: -0.18 } });
    m.plate(`mane_${i + 1}`, `mane_${i + 1}_low`, [-(w - 2) / 2, y - 1.6, z - 0.8], [w - 2, 1, len], 'hair', { r: [-lift - 18, 0, 0], o: [0, y - 1.2, z], opt: { flow: 'z', tip: 1, shade: -0.26 } });
});
m.plate('chest', 'right_shoulder_fur', [5, 12.4, -10.4], [1, 9, 7], 'fur', { r: [0, 0, -7], o: [6.4, 21, -7], i: 0.2, opt: { shade: 0.06 } });

// ── Las tres cabezas. s: a quién pertenece; el cuello se hace de pie y se tumba con los huesos ─
const NECKS = { '': { at: [0, 19.4, -9], yaw: 0, tilt: [-46, -20, -2], long: [8, 7], thick: 7, big: 1 }, a: { at: [4.6, 17, -9.4], yaw: -27, tilt: [-66, -42, -6], long: [6, 6], thick: 6 }, b: { at: [-4.6, 16.4, -9.4], yaw: 29, tilt: [-84, -70, -8], long: [7, 6], thick: 6 } };
for (const [s, n] of Object.entries(NECKS)) {
    const _ = k => s ? `${k}_${s}` : k, [x, y, z] = n.at, T = n.thick, [L1, L2] = n.long, side = s === 'b' ? -1 : 1, B = n.big;
    const yaw = s ? n.yaw : 0;
    m.bone(_('neck'), 'chest', [x, y, z], [n.tilt[0], yaw, 0]);
    m.box(_('neck'), _('neck_base'), [x - T / 2, y - 3, z - T / 2 - 0.2], [T, L1 + 4, T], 'fur', { i: 0.2, opt: { shade: 0.02 } });
    // Collar de hierro con púas, y un trozo de cadena rota en el de en medio
    m.box(_('neck'), _('collar'), [x - T / 2, y + L1 - 3.4, z - T / 2 - 0.2], [T, 2, T], 'iron', { i: 0.7, opt: { shade: -0.12 } });
    const top = y + L1 - 0.4;
    m.bone(_('neck_top'), _('neck'), [x, top, z], [n.tilt[1] - n.tilt[0], 0, 0]);
    m.box(_('neck_top'), _('neck_upper'), [x - T / 2 + 0.5, top - 1.6, z - T / 2 + 0.3], [T - 1, L2 + 2, T - 1], 'fur', { i: 0.25, opt: { shade: 0.03 } });
    [[0, 0], [1, 62], [-1, 62]].forEach(([k, turn], i) => m.plate(_('neck_top'), `${_('ruff')}_${i + 1}`, [x + k * (T / 2 - 0.8) - 2, top, z + (k ? 0 : T / 2 - 0.6)], [4, L2 + 1, 1], 'hair', { r: [k ? 14 : 13, k * turn, 0], o: [x + k * (T / 2 - 0.8), top, z + (k ? 0 : T / 2 - 0.6)], opt: { flow: 'y', tip: 1, shade: -0.14 } }));
    const hy = top + L2 - 0.6, hz = z - 0.4;
    m.bone(_('head'), _('neck_top'), [x, hy, hz], [n.tilt[2] - n.tilt[1], 0, 0]);
    m.box(_('head'), _('skull'), [x - (B ? 3.5 : 3), hy - 2, hz - 5.4], [B ? 7 : 6, 6, 7], 'face', { opt: { shade: 0.06 } });
    m.box(_('head'), _('muzzle'), [x - (B ? 2 : 1.5), hy - 1.8, hz - 11.6], [B ? 4 : 3, 4, 7], 'face', { r: [-3, 0, 0], o: [x, hy, hz - 5], i: B ? 0.15 : 0.25, opt: { shade: 0.02 } });
    m.box(_('head'), _('nose'), [x - 1, hy + 0.8, hz - 12.4], [2, 2, 1], 'hoof', { i: 0.15, opt: { shade: -0.3 } });
    m.box(_('head'), _('brow'), [x - (B ? 3 : 2.5), hy + 3, hz - 6.2], [B ? 6 : 5, 1, 3], 'face', { r: [-10, 0, 0], o: [x, hy + 3.4, hz - 4], i: 0.35, opt: { shade: 0.12 } });
    for (const k of [1, -1]) {
        m.plate(_('head'), `${_('cheek')}_${k > 0 ? 1 : 2}`, [x + k * (B ? 3.4 : 2.9) - 0.5, hy - 3.6, hz - 3.4], [1, 6, 6], 'hair', { r: [-12, k * 24, 0], o: [x + k * 3, hy, hz - 3], opt: { flow: 'z', tip: 1, shade: -0.1 } });
        m.box(_('head'), `${_('fang')}_${k > 0 ? 1 : 2}`, [x + k * 1.3 - 0.5, hy - 3.8, hz - 11.2], [1, 2, 1], 'beak', { r: [-3, 0, 0], o: [x, hy, hz - 5], i: 0.05, opt: { shade: 0.3, tip: 1, flow: 'down' } });
        const ear = `${_('ear')}_${k > 0 ? 1 : 2}`, tall = s === 'b' && k > 0 ? 2 : s === 'a' ? 5 : 4; // la b tiene una oreja partida
        m.bone(ear, _('head'), [x + k * (B ? 2.4 : 2), hy + 3.6, hz - 0.6], s === 'b' ? [68, k * 20, 0] : s === 'a' ? [-6, k * -10, k * -8] : [24, k * -14, k * -18]);
        m.box(ear, ear, [x + k * (B ? 2.4 : 2) - 1, hy + 3.2, hz - 1.2], [2, tall, 1], 'face', { i: 0.15, opt: { shade: -0.12 } });
        if (tall > 3) m.box(ear, ear + '_tip', [x + k * (B ? 2.4 : 2) - 0.5, hy + 2.8 + tall, hz - 1.2], [1, 2, 1], 'face', { i: 0.05, opt: { shade: -0.24 } });
    }
    m.box(_('head'), _('gullet'), [x - 1, hy - 1.9, hz - 10], [2, 1, 5], 'gem', { i: 0.05, opt: { glow: 1 } }); // lo que se ve al abrir la boca
    m.bone(_('jaw'), _('head'), [x, hy - 1.4, hz - 4.4]);
    m.box(_('jaw'), _('jaw'), [x - 1.5, hy - 3.6, hz - 11], [3, 2, 7], 'muzzle', { r: [3, 0, 0], o: [x, hy - 2, hz - 4.4], i: B ? 0.1 : -0.05, opt: { shade: -0.08 } });
    for (const k of [1, -1]) m.box(_('jaw'), `${_('jaw_fang')}_${k > 0 ? 1 : 2}`, [x + k * 0.9 - 0.5, hy - 2, hz - 10.6], [1, 2, 1], 'beak', { r: [3, 0, 0], o: [x, hy - 2, hz - 4.4], i: -0.08, opt: { shade: 0.3, tip: 1 } });
}
{
    const [x, y, z] = [0, NECKS[''].at[1] + 5.6, NECKS[''].at[2] - 4.4]; // la cadena cuelga del collar de en medio
    m.bone('chain_1', 'neck', [x, y, z], [46, 0, 0]);
    m.box('chain_1', 'chain_1', [-1.5, y - 3, z - 0.5], [3, 4, 1], 'iron', { i: 0.05, opt: { shade: 0.06 } });
    m.bone('chain_2', 'chain_1', [x, y - 2.6, z]);
    m.box('chain_2', 'chain_2', [-0.5, y - 6, z - 1.5], [1, 4, 3], 'iron', { i: 0.05, opt: { shade: -0.02 } });
    m.bone('chain_3', 'chain_2', [x, y - 5.6, z]);
    m.box('chain_3', 'chain_3', [-1.5, y - 7.4, z - 0.5], [2, 2, 1], 'iron', { r: [0, 0, 24], o: [0, y - 5.6, z], i: 0.05, opt: { shade: 0.06 } });
}

// ── Patas: delante, columnas; detrás, más finas. Zarpas anchas ───────────────
const paw = (bone, n, x, z) => {
    m.box(bone, n + '_paw', [x - 2.5, 0, z - 3], [5, 3, 5], 'fur', { i: 0.05, opt: { shade: 0.08 } });
    for (let i = 0; i < 3; i++) {
        m.box(bone, `${n}_toe_${i + 1}`, [x - 2.7 + i * 1.7, 0.1, z - 4.6], [2, 2, 3], 'fur', { i: -0.05, opt: { shade: 0.14 - (i % 2) * 0.06 } });
        m.box(bone, `${n}_claw_${i + 1}`, [x - 2.2 + i * 1.7, 0.1, z - 5.9], [1, 1, 2], 'beak', { i: 0.05, opt: { shade: -0.3, tip: 1 } });
    }
};
const FX = 4.8, FZ = -7;
m.bone('front_right_leg', 'chest', [FX, 16.4, FZ]);
m.box('front_right_leg', 'front_right_shoulder', [FX - 2.4, 8.6, FZ - 3.4], [5, 10, 7], 'fur', { r: [6, 0, -3], o: [FX, 16, FZ], i: 0.1, opt: { shade: 0.03 } });
m.box('front_right_leg', 'front_right_arm', [FX - 2, 6.4, FZ - 1.8], [4, 4, 4], 'fur', { i: 0.1 });
m.plate('front_right_leg', 'front_right_elbow', [FX - 0.5, 6.8, FZ + 1.6], [1, 4, 3], 'hair', { r: [-18, 0, 0], o: [FX, 9, FZ + 2], opt: { flow: 'z', tip: 1, shade: -0.16 } });
m.bone('front_right_shin', 'front_right_leg', [FX, 7.8, FZ + 0.2]);
m.box('front_right_shin', 'front_right_cannon', [FX - 1.5, 1.8, FZ - 1.3], [3, 7, 3], 'fur', { i: 0.35, opt: { shade: -0.02 } });
m.bone('front_right_hoof', 'front_right_shin', [FX, 2.6, FZ + 0.2]);
paw('front_right_hoof', 'front_right', FX, FZ);
const BX = 3.4, BZ = 9;
m.bone('back_right_leg', 'hips', [BX, 16.4, BZ]);
m.box('back_right_leg', 'back_right_thigh', [BX - 2, 8.8, BZ - 3.8], [4, 10, 7], 'fur', { r: [9, 0, -2], o: [BX, 16, BZ], i: 0.1, opt: { shade: 0.03 } });
m.bone('back_right_shin', 'back_right_leg', [BX, 10.4, BZ - 1.4]);
m.box('back_right_shin', 'back_right_gaskin', [BX - 1.5, 5.2, BZ - 3.2], [3, 6, 4], 'fur', { r: [-26, 0, 0], o: [BX, 10.4, BZ - 1.4], i: 0.15 });
m.bone('back_right_foot', 'back_right_shin', [BX, 6.4, BZ + 1.8]);
m.box('back_right_foot', 'back_right_cannon', [BX - 1, 1.6, BZ + 0.6], [2, 6, 2], 'fur', { r: [3, 0, 0], o: [BX, 6.4, BZ + 1.8], i: 0.35, opt: { shade: -0.02 } });
m.plate('back_right_foot', 'back_right_feather', [BX - 0.5, 4.4, BZ + 2.4], [1, 3, 3], 'hair', { r: [-14, 0, 0], o: [BX, 6, BZ + 2.6], opt: { flow: 'z', tip: 1, shade: -0.16 } });
m.bone('back_right_hoof', 'back_right_foot', [BX, 2.6, BZ + 1.8]);
paw('back_right_hoof', 'back_right', BX, BZ + 1.8);

// ── Cola corta y erizada ─────────────────────────────────────────────────────
const TURN = [40, 6, -18, -26, -20], LEN = [4, 4, 4, 4, 4], W = [3, 3, 3, 2, 2];
let z = 11.6, up = 'hips';
TURN.forEach((turn, i) => {
    const b = `tail_${i + 1}`, w = W[i];
    m.bone(b, up, [0, 17.6, z], [turn, 0, 0]);
    m.box(b, b, [-w / 2, 17.6 - w / 2, z - 0.6], [w, w, LEN[i] + 1], 'fur', { i: 0.1 });
    if (i) for (const [k, dy] of [[1, 0.6], [-1, -0.6]]) m.plate(b, `${b}_brush_${k > 0 ? 1 : 2}`, [-1.5, 17.1 + dy * w * 0.6, z], [3, 1, 5], 'hair', { r: [k * 16, 0, 0], o: [0, 17.6 + dy, z], opt: { flow: 'z', tip: 1, shade: k > 0 ? -0.16 : -0.24 } });
    z += LEN[i]; up = b;
});
m.plate('tail_5', 'tail_end', [-1.5, 17.1, z - 0.6], [3, 1, 5], 'hair', { opt: { flow: 'z', tip: 1, shade: -0.26 } });
m.mirror();
// El pelaje, oscuro: es lo que hace que brillen los ojos, los collares y los colmillos
const COAT = { fur: -0.22, face: -0.13, muzzle: -0.2, hair: -0.2 };
for (const c of m.cubes) if (COAT[c.mat]) c.opt = { ...c.opt, shade: (c.opt.shade || 0) + COAT[c.mat] };

m.locator('head', 'parte_eye', [0, 36, -20]);
m.locator('chest', 'parte_core', [0, 15, -9]);
m.locator('body', 'parte_hide', [0, 20, 0]);
m.locator('front_right_hoof', 'parte_claw', [FX, 1, -11]);

const used = m.pack([/^(body|chest|hips|mane_.*)$/, /^(neck|neck_top|head|jaw|ear_\d|chain_.*)$/, /^(neck|neck_top|head|jaw|ear)_a/, /^(neck|neck_top|head|jaw|ear)_b/, /^tail/, /_right_(leg|shin|foot|hoof)$/, /_left_(leg|shin|foot|hoof)$/]);
require('./cerbero_mueve')(m, { both, keys, ramp, wave });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
