// El Grifo suelto: «justa y seca». Un ave de presa que juzga: se queda clavada, mira a golpes, salta, agarra y tapa con las alas.
// Por delante, águila (pecho enorme, garras); por detrás, león (zarpas y cola con borla).
'use strict';
const { Model, wave } = require('./taller');
const { both, keys, fan, ramp } = require('./gestos');
const m = new Model('grifo', [128, 176]);

// ── Tronco: el pecho manda y el lomo cae hacia atrás ─────────────────────────
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, 20, 0]);
m.box('body', 'barrel', [-4.5, 14.4, -3], [9, 9, 9], 'fur', { i: 0.1, opt: { under: 0.14 } });

m.bone('chest', 'body', [0, 21, -3]);
m.box('chest', 'ribs', [-6, 14.6, -9.4], [12, 12, 8], 'scales', { opt: { soft: 0.55 } });
m.box('chest', 'breast', [-5, 14.4, -12.4], [10, 12, 4], 'scales', { r: [9, 0, 0], o: [0, 14.4, -10], i: 0.1, opt: { soft: 0.55, shade: 0.05 } });
// La pechera: tres filas de plumas pegadas al pecho, una encima de otra, como una coraza.
[[26.2, 2.4, 4, 5], [22.6, 0, 6, 5], [19, 2.2, 4, 6]].forEach(([y, x, w, h], i) => {
    const put = (name, cx) => m.plate('chest', name, [cx - w / 2, y - h, -13 + i * 0.12], [w, h, 1], 'feather', { r: [9, 0, 0], o: [0, 14.4, -10], opt: { flow: 'down', tip: 1, shade: 0.03 - i * 0.05 } });
    if (x) put(`right_bib_${i + 1}`, x); else put(`bib_${i + 1}`, 0);
});
m.box('chest', 'keel', [-3, 13, -11.4], [6, 3, 7], 'scales', { r: [-8, 0, 0], o: [0, 14, -8], opt: { soft: 0.55, shade: -0.06 } });
m.box('chest', 'withers', [-4, 25.6, -8.6], [8, 2, 7], 'scales', { r: [14, 0, 0], o: [0, 26, -8] });
// Donde acaba el plumaje y empieza el león: plumas que se pisan sobre el costado.
[[21.6, 9, 12, -3], [18, 8, 9, 3], [14.8, 7, 6, 8]].forEach(([y, w, turn, dip], i) =>
    m.plate('chest', `right_mantle_${i + 1}`, [5.1 - i * 0.3, y - 1, -3.6], [1, 4, w], 'feather', { r: [dip, -turn * 0.5, 0], o: [5.6, y + 1, -3.4], opt: { flow: 'z', tip: 1 } }));
m.plate('chest', 'mantle_top', [-3, 25, -3.2], [6, 1, 8], 'feather', { r: [17, 0, 0], o: [0, 25.6, -3], opt: { flow: 'z', tip: 1 } });

m.bone('hips', 'body', [0, 20, 4]);
m.box('hips', 'loin', [-4, 15.2, 4.4], [8, 8, 7], 'fur', { i: 0.1 });
m.box('hips', 'croup', [-3.5, 15.6, 10.2], [7, 7, 2], 'fur', { r: [-12, 0, 0], o: [0, 22.4, 10.4], i: 0.05 });

// ── Cuello corto y grueso, con gorguera; cabeza grande y siempre a nivel ─────
const NECK = -24, TOP = -8, HEAD = -3;
m.bone('neck', 'chest', [0, 23.5, -7.6], [NECK, 0, 0]);
m.box('neck', 'neck_base', [-4, 20.4, -11.6], [8, 10, 8], 'scales', { i: 0.15, opt: { soft: 0.55, shade: 0.04 } });
m.bone('neck_top', 'neck', [0, 29, -8], [TOP - NECK, 0, 0]);
m.box('neck_top', 'neck_upper', [-3, 27.4, -11.2], [6, 8, 6], 'scales', { i: 0.35, opt: { soft: 0.55, shade: 0.08 } });

// La gorguera: un cuello de plumas como el de una toga. En reposo cae; al juzgar se abre.
m.bone('ruff', 'neck_top', [0, 29.6, -8.2]);
m.plate('ruff', 'ruff_front_a', [-2.6, 23.4, -12.2], [3, 7, 1], 'feather', { r: [-14, 0, 6], o: [-1, 30, -11.6], opt: { flow: 'down', tip: 1, shade: 0.08 } });
m.plate('ruff', 'ruff_front_b', [-0.4, 23.4, -12.2], [3, 7, 1], 'feather', { r: [-14, 0, -6], o: [1, 30, -11.6], opt: { flow: 'down', tip: 1, shade: 0.08 } });
m.bone('right_ruff', 'neck_top', [3, 30, -8.4]);
m.plate('right_ruff', 'right_ruff_a', [3, 22.8, -11.4], [1, 8, 4], 'feather', { r: [-5, 0, 17], o: [3.4, 30.4, -9.6], opt: { flow: 'down', tip: 1, shade: 0.08 } });
m.plate('right_ruff', 'right_ruff_b', [3, 23.4, -8.6], [1, 8, 4], 'feather', { r: [10, 0, 14], o: [3.4, 30.6, -7], opt: { flow: 'down', tip: 1, shade: 0.04 } });

m.bone('head', 'neck_top', [0, 34, -8.6], [HEAD - TOP, 0, 0]);
m.box('head', 'skull', [-3.5, 32.8, -14.6], [7, 7, 8], 'face', { i: 0.1, opt: { shade: 0.24 } });
m.box('head', 'crown', [-3, 39, -13.6], [6, 1, 7], 'face', { r: [-5, 0, 0], o: [0, 39, -8], i: 0.1, opt: { shade: 0.28 } });
m.box('head', 'nape', [-3, 31.4, -8], [6, 8, 3], 'scales', { r: [-12, 0, 0], o: [0, 38, -7], i: 0.1, opt: { soft: 0.5, shade: 0.12 } });
m.box('head', 'right_brow', [1, 37.8, -15.9], [4, 2, 6], 'face', { r: [-14, -16, -8], o: [3, 38.4, -10.6], i: -0.1, opt: { shade: 0.3 } });
m.box('head', 'right_cheek', [1.9, 31.4, -12.6], [2, 3, 5], 'face', { r: [8, 0, 0], o: [3, 32, -9], i: 0.05, opt: { shade: 0.16 } });
// El pico: alto y estrecho, sale de la frente en cuesta y cae a plomo por delante. La boca queda bien por detrás de la punta.
m.box('head', 'cere', [-2, 33.8, -16.4], [4, 5, 2], 'beak', { i: 0.35, opt: { shade: 0.12 } });
m.box('head', 'beak', [-1.5, 34, -19.8], [3, 4, 4], 'beak', { r: [-15, 0, 0], o: [0, 38, -16], i: 0.3, opt: { shade: -0.1 } });
m.box('head', 'beak_bow', [-1.5, 32.8, -21.2], [3, 4, 3], 'beak', { r: [-26, 0, 0], o: [0, 36.4, -19.4], i: 0.1, opt: { shade: -0.17 } });
m.box('head', 'beak_hook', [-1, 31, -20.6], [2, 3, 2], 'beak', { r: [-34, 0, 0], o: [0, 33.4, -19.6], i: 0.1, opt: { shade: -0.26, tip: 1 } });
m.bone('jaw', 'head', [0, 33.6, -12.4]);
m.box('jaw', 'jaw', [-1.5, 32.2, -17.6], [3, 2, 6], 'beak', { r: [-4, 0, 0], o: [0, 33, -12.4], i: -0.1, opt: { shade: -0.2 } });

// Penachos, como dos cuernos de pluma: con el pico, lo que se reconoce en negro.
m.bone('right_ear', 'head', [2.8, 38.8, -9.4], [50, -16, -20]);
m.box('right_ear', 'right_ear_root', [1.8, 38, -10.4], [2, 4, 2], 'hair', { i: 0.2, opt: { flow: 'y' } });
m.box('right_ear', 'right_ear_mid', [2.3, 41.4, -10], [1, 4, 2], 'hair', { r: [-14, 0, 0], o: [2.8, 41.6, -9.4], i: 0.2, opt: { flow: 'y' } });
m.plate('right_ear', 'right_ear_tip', [2.3, 44.8, -10.4], [1, 3, 1], 'hair', { r: [-24, 0, 0], o: [2.8, 45, -10.2], i: 0.15, opt: { flow: 'y', tip: 1 } });

// La cresta: tres plumas tumbadas hacia atrás que se levantan cuando va a juzgar.
[['crest_1', 0, 0, 10, 20], ['right_crest', 2, 16, 8, 12]].forEach(([b, x, turn, len, dip]) => {
    m.bone(b, 'head', [x, 39.4, -8.4]);
    m.plate(b, b, [x - 1.5, 39, -8.6], [3, 1, len], 'feather', { r: [dip, turn, 0], o: [x, 39.4, -8.4], opt: { flow: 'z', tip: 1, shade: 0.06 } });
});

// ── Delante: calzas de pluma, caña fina de escama y garras ───────────────────
const talon = (bone, n, x, z) => {
    m.box(bone, n + '_palm', [x - 1.5, 0.6, z - 1.8], [3, 2, 3], 'scale', { i: 0.15 });
    [[-27, 4], [0, 5], [27, 4], [180, 3]].forEach(([turn, len], i) => {
        const o = [x, 1, z - 0.4], r = [0, turn, 0], back = i === 3 ? 0.6 : 0;
        m.box(bone, `${n}_toe_${i + 1}`, [x - 1, 0.1, z - 0.8 - len + back], [2, 2, len], 'scale', { r, o, i: i % 2 ? 0 : -0.1 });
        m.box(bone, `${n}_claw_${i + 1}`, [x - 0.5, 0, z - 3.2 - len + back], [1, 1, 3], 'beak', { r, o, i: 0.12, opt: { shade: -0.24, tip: 1 } });
        m.box(bone, `${n}_knuckle_${i + 1}`, [x - 0.5, 1, z - 1.8 - len + back], [1, 1, 2], 'beak', { r, o, i: 0.2, opt: { shade: -0.16 } });
    });
};
const FX = 4.4, FZ = -6.6;
m.bone('front_right_leg', 'chest', [FX, 18.5, FZ]);
m.box('front_right_leg', 'front_right_shoulder', [FX - 2.5, 12.8, FZ - 3], [5, 8, 6], 'scales', { r: [4, 0, 0], o: [FX, 18, FZ], i: 0.15, opt: { soft: 0.55 } });
m.box('front_right_leg', 'front_right_thigh', [FX - 2, 8, FZ - 2], [4, 6, 4], 'scales', { i: 0.1, opt: { soft: 0.55, shade: 0.04 } });
m.plate('front_right_leg', 'front_right_breeches_a', [FX - 1.5, 6.4, FZ + 1.4], [3, 8, 1], 'feather', { r: [16, 0, 0], o: [FX, 14, FZ + 1.6], opt: { flow: 'down', tip: 1 } });
m.plate('front_right_leg', 'front_right_breeches_b', [FX + 1.4, 7, FZ - 1.5], [1, 7, 4], 'feather', { r: [4, 0, 9], o: [FX + 1.8, 13.6, FZ], opt: { flow: 'down', tip: 1 } });
m.bone('front_right_shin', 'front_right_leg', [FX, 8.8, FZ + 0.1]);
m.box('front_right_shin', 'front_right_cannon', [FX - 1, 2, FZ - 0.9], [2, 7, 2], 'scale', { i: 0.25 });
m.bone('front_right_hoof', 'front_right_shin', [FX, 2.6, FZ + 0.1]);
talon('front_right_hoof', 'front_right', FX, FZ + 0.1);

// ── Detrás: león ─────────────────────────────────────────────────────────────
const BX = 3.6;
m.bone('back_right_leg', 'hips', [BX, 19, 7.6]);
m.box('back_right_leg', 'back_right_thigh', [BX - 2.4, 11.6, 4.4], [5, 10, 7], 'fur', { r: [9, 0, 0], o: [BX, 18.6, 7.6], i: 0.1 });
m.bone('back_right_shin', 'back_right_leg', [BX, 12.2, 6.4]);
m.box('back_right_shin', 'back_right_gaskin', [BX - 1.5, 6.2, 5], [3, 7, 4], 'fur', { r: [-24, 0, 0], o: [BX, 12.2, 6.4], i: 0.25 });
m.bone('back_right_foot', 'back_right_shin', [BX, 7, 9.2]);
m.box('back_right_foot', 'back_right_hock', [BX - 1.5, 6, 8], [3, 2, 3], 'fur', { i: 0.1, opt: { shade: 0.06 } });
m.box('back_right_foot', 'back_right_cannon', [BX - 1.5, 1.8, 7.8], [3, 5, 3], 'fur', { r: [4, 0, 0], o: [BX, 7, 9.4], i: -0.1 });
m.bone('back_right_hoof', 'back_right_foot', [BX, 2.6, 9.2]);
m.box('back_right_hoof', 'back_right_paw', [BX - 2, 0, 5.4], [4, 2, 5], 'fur', { i: 0.2, opt: { shade: -0.04 } });
for (let i = 0; i < 3; i++) {
    m.box('back_right_hoof', `back_right_toe_${i + 1}`, [BX - 2.2 + i * 1.5, 0.1, 4], [1, 2, 2], 'fur', { i: 0.2, opt: { shade: 0 } });
    m.box('back_right_hoof', `back_right_claw_${i + 1}`, [BX - 2.2 + i * 1.5, 0, 2.8], [1, 1, 2], 'beak', { i: -0.1, opt: { shade: -0.2, tip: 1 } });
}

// ── Cola de león: cae, vuelve a subir y acaba en una borla de plumas ─────────
const TURN = [52, 8, -30, -36, -30, -16], LEN = [5, 5, 4, 4, 4, 3];
let z = 11.4, up = 'hips';
TURN.forEach((turn, i) => {
    const b = `tail_${i + 1}`;
    m.bone(b, up, [0, 21.4, z], [turn, 0, 0]);
    m.box(b, b, [-1, 20.4, z - 0.6], [2, 2, LEN[i] + 1], 'fur', { i: i ? 0.05 - i * 0.03 : 0.25 });
    z += LEN[i]; up = b;
});
m.box('tail_6', 'tail_knot', [-1.5, 19.9, z - 2], [3, 3, 5], 'hair', { i: 0.1, opt: { flow: 'z' } });
m.box('tail_6', 'tail_brush', [-1, 20.4, z + 2], [2, 2, 7], 'hair', { i: 0.2, opt: { flow: 'z', shade: -0.08, tip: 1 } });
[[0, 5, 22.1, 0], [0, -5, 19.7, 0], [-6, 0, 0, 1.1], [6, 0, 0, -1.1]].forEach(([yaw, pitch, y, x], i) => // se cierran en punta
    m.plate('tail_6', `tail_tuft_${i + 1}`, y ? [-1, y, z + 0.6] : [x - 0.5, 20.4, z + 0.6], y ? [2, 1, 7] : [1, 2, 7], 'hair', { r: [pitch, yaw, 0], o: [x, y || 21.4, z + 0.6], opt: { flow: 'z', tip: 1, shade: 0.04 } }));

require('./alas')(m, 'chest', [5, 25, -5], 1.14, { long: -0.26, quill: -0.38 }); // las de volar, oscuras; las de encima, claras
m.mirror();

m.locator('head', 'parte_eye', [0, 36, -14]);
m.locator('chest', 'parte_core', [0, 19, -8]);
m.locator('body', 'parte_hide', [0, 23.5, 0]);
m.locator('front_right_hoof', 'parte_claw', [FX, 1, -9]);

const used = m.pack([/^(body|chest|hips)$/, /^(neck|neck_top|head|jaw|.*_ear|.*ruff|.*crest.*)$/, /^tail/, /_right_(leg|shin|foot|hoof)$/, /_left_(leg|shin|foot|hoof)$/, /^(wing$|right_(wing|quill))/, /^left_(wing|quill)/]);
require('./grifo_mueve')(m, { both, keys, fan, ramp, wave });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
