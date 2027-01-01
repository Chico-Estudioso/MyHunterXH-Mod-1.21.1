// Meruem, como en la serie: delgado y no muy alto. Casco verde oscuro con ala, cresta y dos cuernos morados tumbados hacia atrás, disco en las sienes y dos hebras largas que le
// cuelgan junto a la cara; chaleco negro abierto, vientre de placas, mangas moradas de caparazón con su línea de remaches, calzas negras, espinillas a franjas, cuatro dedos en cada
// mano y en cada pie, y una cola de anillos que acaba en aguijón.
// 32 px son un bloque.
'use strict';
const { Model } = require('./taller');
const s = require('./serpiente');
const m = new Model('meruem_body', [512, 512]); m.detail = 1; // hecho al doble y dibujado a la mitad: 32 píxeles por bloque
m.paint = {
    skin: ['43563a', '6a8455', '93ae78', 'b8d09a', 'd6e8ba', 'eefadb'],
    navy: ['05070b', '0a1017', '121a24', '1b2734', '283847', '3c5061'],
    violet: ['0d0719', '1a1033', '2a1a4c', '3c2869', '553c8c', '7f63b8'],
    teal: ['1a2a2a', '2c4545', '446461', '5f847e', '82a59c', 'aecdc2'],
    shell: ['050c0b', '0a1614', '11241f', '1a352d', '274a3e', '3d6656'],
    mint: ['3f6660', '628f86', '87b3a8', 'abd3c7', 'cdeae0', 'ecfaf4'],
    dark: ['050608', '0a0c10', '11141a', '1a1e26', '252b35'],
    maw: ['0a0208', '1c0612', '380d22', '5c1834', '842a4a'],
    white: ['b4bcb0', 'd4dad0', 'eaeee6', 'f8faf6', 'ffffff'],
    eye: ['8a1c86', 'b02cae', 'd850d8', 'f28af0', 'ffd2ff'],
    glow: ['8a1c86', 'a828a6', 'c840c8', 'e468e2'],
};
const { cube, spot, limb, sides, skeleton, hand, eyes, tan } = require('./persona')(m, { navy: 'cloth', violet: 'husk', teal: 'husk', shell: 'husk', mint: 'husk' });
skeleton({
    hip: [3.8, 33, 0], knee: [4.5, 19.5, -0.5], ankle: [4.9, 4, 0.8], chest: 40, neck: [0, 49, 0], jaw: [0, 51.6, 0],
    shoulder: [8.2, 46.6, 0], elbow: [10, 38, 0.2], wrist: [11, 29.4, -0.8], index: [11.4, 25.6, -2.6], fingers: [11.4, 25.6, 0], thumb: [10.6, 28, -2.8],
});
sides((n, k, at) => { m.bone(n + '_feeler', 'head', at([3.6, 54.4, -3.6])); m.bone(n + '_feeler_tip', n + '_feeler', at([4.2, 48, -4.9])); });

// ── Las piernas ──────────────────────────────────────────────────────────────
sides((n, k, at) => {
    const T = n + '_leg', S = n + '_shin', F = n + '_foot';
    limb(T, 'thigh', at([3.9, 34.6, 0]), at([4.5, 18.6, -0.4]), 6, 7, 'navy');
    limb(T, 'quad', at([4.4, 32, -2.6]), at([4.7, 21, -2.6]), 5, 3, 'navy', tan(0.05));
    limb(T, 'hip', at([5.6, 34, 0.2]), at([5.7, 25, 0]), 4, 6, 'navy', tan(0.02));
    limb(T, 'ham', at([4.2, 32, 2.6]), at([4.6, 22, 1.8]), 5, 3, 'navy', tan(-0.04));
    cube(T, 'knee', at([4.5, 19.8, -2.6]), [4, 5, 3], 'navy', [6, 0, 0], tan(0.08));
    limb(S, 'cuff', at([4.5, 18.4, 0]), at([4.6, 15, 0.1]), 6, 7, 'violet');
    cube(S, 'cuff_tip', at([4.6, 17.2, -3.2]), [4, 4, 2], 'violet', [-8, 0, 0], tan(0.06));
    limb(S, 'shin', at([4.6, 18, 0]), at([4.9, 3, 0.8]), 4, 5, 'skin', tan(-0.02));
    limb(S, 'calf', at([4.7, 15.6, 1.8]), at([4.9, 8.4, 2]), 5, 4, 'skin', tan(0.02));
    // Las franjas de la espinilla
    [[13.2, 'teal'], [11.2, 'violet'], [9.2, 'teal'], [7.4, 'violet']].forEach(([y, p], i) => cube(S, 'stripe', at([4.8, y, -2.3 + i * 0.1]), [3, 2, 2], p, [0, 0, 0], tan(0.04)));
    limb(S, 'anklet', at([4.9, 5.8, 0.7]), at([4.9, 2.9, 0.8]), 5, 6, 'violet', tan(-0.02));
    cube(F, 'heel', at([4.9, 1.9, 1.8]), [5, 4, 5], 'teal', [0, 0, 0], tan(-0.3));
    cube(F, 'instep', at([5.1, 2, -3]), [6, 3, 7], 'teal', [8, -k * 6, 0], tan(-0.24));
    for (let i = 0; i < 4; i++) {
        const x = 2.9 + i * 1.65, z = -6.6 + Math.abs(i - 0.6) * 0.55;
        cube(F, 'toe', at([x, 1.05, z - 0.8]), [2, 2, 5], 'skin', [0, -k * (i * 5 - 4), 0], tan(0.02 - i * 0.02));
        spot(F, 'claw', at([x + (i - 1) * 0.12, 1.3, z - 3.4]), [1, 1, 1], 'dark');
    }
});

// ── El tronco ────────────────────────────────────────────────────────────────
cube('body', 'pelvis', [0, 31.8, 0], [7, 5, 7], 'navy', [0, 0, 0], tan(0.02)); cube('body', 'waistband', [0, 35, 0], [7, 2, 6], 'skin', [0, 0, 0], tan(-0.12));
cube('body', 'groin', [0, 30.2, -2.6], [3, 6, 3], 'navy', [8, 0, 0], tan(-0.04));
cube('body', 'seat', [0, 32.4, 2.6], [8, 6, 4], 'navy', [0, 0, 0], tan(0));
sides((n, k, at) => limb('body', 'iliac', at([4.4, 36.6, -1.8]), at([1.9, 33.2, -3.1]), 2, 2, 'skin', tan(-0.02)));
[[35.6, 7, 6], [38, 7, 6], [40.4, 8, 6]].forEach(([y, w, d], i) => cube('body', 'belly', [0, y, 0.2], [w, 3, d], 'skin', [0, 0, 0], tan(-0.05 + (i % 2) * 0.03)));
for (let i = 0; i < 3; i++) sides((n, k, at) => cube('body', 'plate', at([1.9, 36 + i * 2.3, -2.8 - (i === 1) * 0.2]), [4, 2, 2], 'skin', [0, k * 8, k * 16], tan(0.06)));
cube('body', 'tail_root', [0, 35, 3.4], [6, 6, 4], 'teal', [-20, 0, 0], tan(-0.1));

cube('chest', 'ribs', [0, 44.6, 0.2], [11, 9, 7], 'skin', [0, 0, 0], tan(-0.02));
cube('chest', 'waist', [0, 40.8, 0.2], [8, 3, 6], 'skin', [0, 0, 0], tan(-0.06));
sides((n, k, at) => {
    cube('chest', 'pec', at([1.8, 45.6, -3.2]), [3, 4, 2], 'skin', [4, k * 6, 0], tan(0.05)); cube('chest', 'rib', at([1.9, 42.6, -3.1]), [3, 2, 2], 'skin', [0, k * 8, k * 12], tan(0.03));
    // El chaleco: dos delanteros que se abren, el hombro y el cuello levantado
    cube('chest', 'vest', at([5, 44.2, -2.2]), [5, 11, 5], 'navy', [0, k * 6, k * 3], tan(0.02));
    cube('chest', 'vest_side', at([5.4, 44, 1.4]), [4, 11, 6], 'navy', [0, 0, k * 2]);
    limb('chest', 'lapel', at([5.2, 50, -3.2]), at([2.9, 39.4, -4]), 2, 2, 'navy', { opt: { shade: 0.12 } });
    cube('chest', 'yoke', at([4.6, 48.6, 0.2]), [6, 3, 7], 'navy', [0, 0, -k * 14], tan(0.05));
    cube('chest', 'collar', at([3.8, 50, 0.6]), [2, 4, 7], 'navy', [0, 0, -k * 12], tan(0.09));
});
cube('chest', 'vest_back', [0, 44.4, 3], [11, 11, 4], 'navy', [0, 0, 0], tan(-0.02));
cube('chest', 'collar_back', [0, 50, 3.4], [8, 4, 2], 'navy', [-10, 0, 0], tan(0.06));
for (let i = 0; i < 4; i++) cube('chest', 'spine', [0, 48 - i * 2.4, 5], [3, 2, 2], 'navy', [-8, 0, 0], tan(0.14));
limb('chest', 'neck', [0, 51.4, 0], [0, 47, 0.6], 5, 5, 'skin', tan(-0.1));

// ── Los brazos ───────────────────────────────────────────────────────────────
sides((n, k, at) => {
    const A = n + '_arm', B = n + '_forearm';
    cube(A, 'shoulder', at([8.6, 46.8, 0]), [5, 5, 5], 'skin', [0, 0, -k * 10], tan(0.02));
    cube(A, 'shoulder_cap', at([10.2, 46.4, 0]), [4, 6, 6], 'violet', [0, 0, -k * 14], tan(0.04)); cube(A, 'shoulder_round', at([9.8, 48.2, 0]), [4, 3, 4], 'violet', [0, 0, -k * 24], tan(0.1));
    cube(A, 'socket', at([12.1, 46.9, 0]), [1, 4, 4], 'dark', [0, 0, -k * 14]); spot(A, 'disc', at([12.6, 47, 0]), [1, 3, 3], 'skin', [0, 0, -k * 14], tan(0.06));
    limb(A, 'upper', at([9.4, 45.6, 0]), at([10, 37.6, 0.2]), 4, 5, 'violet', tan(-0.02));
    limb(A, 'biceps', at([9.4, 44, -1.8]), at([9.9, 39.4, -1.6]), 4, 3, 'violet', tan(0.06));
    cube(B, 'elbow', at([10, 38, 0.8]), [4, 3, 5], 'violet', [0, 0, 0], tan(-0.12));
    limb(B, 'forearm', at([10, 38.4, 0]), at([11, 28.8, -0.8]), 4, 5, 'violet');
    limb(B, 'forearm_top', at([10.4, 37, -0.6]), at([11, 31.2, -1]), 5, 5, 'violet', tan(0.06));
    // La línea de remaches, del hombro a la muñeca
    limb(A, 'seam', at([11.4, 43, 0.4]), at([12.1, 38.6, 0.5]), 1, 1, 'teal', { flat: true, opt: { shade: 0.08 } }); limb(B, 'seam', at([12.7, 37.2, -0.4]), at([13.3, 31, -0.9]), 1, 1, 'teal', { flat: true, opt: { shade: 0.08 } });
    for (let i = 0; i < 3; i++) spot(B, 'rivet', at([13.1 + i * 0.14, 36 - i * 2, -0.6 - i * 0.12]), [1, 1, 2], 'mint', [0, 0, 0]);
    hand(n, { palm: 'teal', digits: 'skin', nail: 'dark', count: 3, long: 5.8 });
});

// ── La cabeza ────────────────────────────────────────────────────────────────
cube('head', 'skull', [0, 54, 0.2], [7, 6, 8], 'skin');
cube('head', 'muzzle', [0, 51.5, -1.8], [6, 2, 4], 'skin', [0, 0, 0], tan(-0.01));
cube('jaw', 'chin', [0, 50, -2.2], [4, 2, 4], 'skin', [-6, 0, 0], tan(-0.03)); cube('jaw', 'jawbone', [0, 50.6, 0.2], [6, 2, 5], 'skin', [0, 0, 0], tan(-0.05));
cube('head', 'mouth', [0, 50.8, -2], [4, 1, 3], 'maw');
spot('head', 'lips', [0, 51, -3.95], [3, 1, 1], 'skin', [0, 0, 0], tan(-0.42));
eyes({ at: [1.95, 53.5, -3.75], glow: true }); // rasgados, a la sombra del casco
limb('head', 'nose', [0, 53.6, -3.6], [0, 51.9, -4.3], 1, 1, 'skin', tan(0.08));
sides((n, k, at) => {
    cube('head', 'cheek', at([2.6, 52, -2.6]), [2, 2, 3], 'skin', [0, k * 14, 0], tan(0.05));
    spot('head', 'under_eye', at([2.2, 52.2, -3.72]), [2, 1, 1], 'skin', [0, 0, k * 14], tan(-0.2));
    cube('head', 'ear', at([3.8, 53, 1]), [1, 3, 2], 'skin', [0, 0, 0], tan(-0.04));
    // Las hebras que le cuelgan de la sien
    limb(n + '_feeler', 'feeler', at([3.6, 55, -3.5]), at([4.2, 47.8, -5]), 1, 1, 'skin', { flat: false, opt: { shade: 0.1 } });
    limb(n + '_feeler_tip', 'feeler_tip', at([4.2, 48.4, -4.9]), at([5.2, 42.8, -5.7]), 1, 1, 'skin', { opt: { shade: 0.04 } });
});

// ── El casco ─────────────────────────────────────────────────────────────────
cube('head', 'band', [0, 56.2, 0.2], [9, 2, 10], 'teal', [0, 0, 0], tan(-0.1));
cube('head', 'brim_front', [0, 55.9, -6], [10, 1, 5], 'shell', [-10, 0, 0], tan(0.05)); cube('head', 'brim_peak', [0, 56.6, -8.2], [6, 1, 2], 'shell', [-22, 0, 0], tan(0.1));
cube('head', 'brim_back', [0, 56, 6.2], [10, 1, 4], 'shell', [14, 0, 0], tan(0.02)); cube('head', 'nape', [0, 53.8, 4.6], [8, 5, 2], 'shell', [-6, 0, 0], tan(-0.06));
sides((n, k, at) => {
    cube('head', 'brim_side', at([5.6, 56.1, 0]), [3, 1, 11], 'shell', [0, 0, k * 14], tan(0.03));
    cube('head', 'brim_corner', at([4.7, 56.2, -5.4]), [4, 1, 5], 'shell', [-10, -k * 38, k * 8], tan(0.06)); cube('head', 'brim_corner_back', at([4.6, 56.2, 5.4]), [4, 1, 4], 'shell', [10, k * 40, k * 8], tan(0.01));
    cube('head', 'disc_base', at([4.8, 57.2, 0.6]), [2, 4, 4], 'teal', [0, 0, 0], tan(-0.1)); cube('head', 'disc_core', at([5.6, 57.2, 0.6]), [1, 2, 2], 'mint', [0, 0, 0], tan(-0.12));
    // El cuerno: nace en la frente, asoma un poco, se tumba siguiendo el casco y acaba en punta por detrás
    const H = [[2.2, 57.8, -5.7], [2.8, 61, -5.2], [3.3, 63, -2.4], [3.5, 62.8, 1.4], [3.2, 60, 5.4]];
    [[2, 2], [3, 2], [3, 2], [2, 2]].forEach(([w, d], i) => limb('head', 'horn', at(H[i]), at(H[i + 1].map((v, j) => v + (v - H[i][j]) * 0.14)), w, d, 'violet', tan(0.12 + (i === 1 || i === 2) * 0.08)));
    cube('head', 'dome_side', at([3.6, 60, 0]), [3, 4, 8], 'shell', [0, 0, -k * 22], tan(0.02));
});
cube('head', 'dome_low', [0, 58.4, 0.1], [9, 4, 10], 'shell'); cube('head', 'dome_mid', [0, 60.6, 0.1], [8, 3, 9], 'shell', [0, 0, 0], tan(0.03)); cube('head', 'dome_high', [0, 62.4, 0.1], [6, 2, 7], 'shell', [0, 0, 0], tan(0.06));
for (const z of [-5, 5]) cube('head', 'dome_face', [0, 59.4, z], [6, 5, 1], 'shell', [z * 2.4, 0, 0], tan(0.02));
limb('head', 'crest', [0, 58, -5.8], [0, 63.4, -3.8], 2, 2, 'shell', tan(0.16)); limb('head', 'crest', [0, 63.4, -4.2], [0, 63.6, 3.2], 2, 2, 'shell', tan(0.18)); limb('head', 'crest', [0, 63.4, 2.6], [0, 57.6, 5.9], 2, 2, 'shell', tan(0.12));

// ── La cola: anillos claros y oscuros, y el aguijón ──────────────────────────
const TAIL = require('./meruem_body_cola'), THICK = [5, 5, 5, 5, 5, 4, 4, 4, 4, 4, 4];
s.build(m, { name: 'tail', parent: 'body', from: [0, 35, 4.4], sign: 1, len: TAIL.len, rest: TAIL.rest, draw: (i, bone, at, L) => {
    if (i < THICK.length) { const t = THICK[i], p = i % 2 ? 'shell' : 'teal'; cube(bone, 'ring', [0, at[1], at[2] + L / 2], [t, t, 6], p, [0, 0, 0], tan(i % 2 ? 0.08 : 0)); return; }
    cube(bone, 'collar', [0, at[1], at[2] + 0.6], [5, 5, 2], 'shell', [0, 0, 0], tan(0.12)); cube(bone, 'vial', [0, at[1], at[2] + 4.4], [6, 6, 7], 'mint'); cube(bone, 'cap', [0, at[1], at[2] + 8.2], [4, 4, 2], 'teal', [0, 0, 0], tan(0.06));
    limb(bone, 'needle', [0, at[1], at[2] + 8.4], [0, at[1], at[2] + 15], 1, 1, 'white', { flat: true, opt: { shade: -0.1 } });
} });

m.pack([/^skin$/, /^navy$/, /^violet$/, /^teal$/, /^shell$/, /^mint$/, /^maw$/, /^light$/, /./]);
require('./meruem_body_mueve')(m);
m.save(process.argv[2]);
