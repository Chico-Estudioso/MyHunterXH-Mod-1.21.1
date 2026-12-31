// Ala de plumas que arden: brazo, antebrazo, mano y cinco plumas largas con la punta suelta, que se riza hacia arriba como una llama. Se modela abierta: el
// brazo va hacia +x y las plumas hacia +z. Los huesos se llaman como en alas.js (<n>, <n>_mid, <n>_tip, right_quill_1…5), más right_ember_1…5, las puntas.
'use strict';
module.exports = (m, parent, [X, Y, Z], { arm = 9, fore = 11, hand = 5, long = [10, 11, 12, 14, 15, 16, 16], quill = [13, 15, 15, 13, 11], ember = [8, 9, 9, 8, 7], dark = -0.4 } = {}) => {
    const n = 'right_wing', mid = n + '_mid', tip = n + '_tip';
    const plate = (bone, name, mat, x, y, z, w, len, r, o, opt) => m.plate(bone, name, [x, y, z], [w, 1, len], mat, { r, o, sheet: 'wing', opt: { flow: 'z', ...opt } });
    m.bone(n, parent, [X, Y, Z]);
    m.box(n, n + '_arm', [X - 1, Y - 1.5, Z - 1.6], [arm, 3, 3], 'scales', { i: 0.1, sheet: 'wing', opt: { soft: 0.5, dark: 1, shade: dark + 0.06 } });
    const M = X + arm - 1.2, T = M + fore - 1;
    m.bone(mid, n, [M, Y, Z]);
    m.box(mid, n + '_forearm', [M - 0.8, Y - 1, Z - 1.2], [fore, 2, 2], 'scales', { i: 0.25, sheet: 'wing', opt: { soft: 0.5, dark: 1, shade: dark + 0.1 } });
    long.forEach((len, i) => { // las del brazo: cada una arde un poco más que la anterior
        const on = i < 3 ? n : mid, x = i < 3 ? X + 1.2 + i * 2.9 : M + 1.4 + (i - 3) * 2.8;
        plate(on, `${n}_long_${i + 1}`, 'flame', x - 2, Y - 0.9 + (i % 2) * 0.3, Z + 0.4, 4, len, [-3, 2 + i * 2.4, 0], [x, Y, Z + 0.4], { tip: 1, heat: [-0.25, 0.95 + i * 0.03], shade: dark + (i % 2) * 0.07 });
    });
    for (let i = 0; i < 5; i++) {
        const on = i < 2 ? n : mid, x = i < 2 ? X + 1.8 + i * 4 : M + 1.4 + (i - 2) * 3.8;
        plate(on, `${n}_cover_${i + 1}`, 'feather', x - 2.5, Y + 0.3 + (i % 2) * 0.2, Z - 0.2, 5, 7, [-4, 3 + i * 3, 0], [x, Y, Z], { shade: dark + 0.02 + (i % 2) * 0.08 });
    }
    m.bone(tip, mid, [T, Y, Z]);
    m.box(tip, n + '_hand', [T - 0.6, Y - 1, Z - 1], [hand, 2, 2], 'scales', { i: 0.05, sheet: 'wing', opt: { soft: 0.5, dark: 1, shade: dark + 0.14 } });
    plate(tip, `${n}_cover_6`, 'feather', T - 0.6, Y + 0.3, Z, 5, 7, [-3, 24, 0], [T + 0.6, Y, Z], { shade: dark + 0.06 });
    [[0, 14], [1.2, 27], [2.4, 41], [3.4, 56], [4, 71]].forEach(([dx, turn], i) => {
        const bone = `right_quill_${i + 1}`, end = `right_ember_${i + 1}`, x = T + dx, y = Y - 0.8 + (i % 2) * 0.25, L = quill[i];
        m.bone(bone, tip, [x, Y, Z], [0, turn, 0]);
        plate(bone, bone, 'flame', x - 1.5, y, Z, 3, L, undefined, null, { heat: [-0.3, 0.55], shade: dark + (i % 2) * 0.07 });
        m.bone(end, bone, [x, Y, Z + L - 1], [-14, 0, 0]);
        plate(end, end, 'flame', x - 2, y, Z + L - 1.6, 4, ember[i], undefined, null, { tip: 1, run: 1, heat: [0.45, 1.3], shade: dark + 0.1 });
    });
};
