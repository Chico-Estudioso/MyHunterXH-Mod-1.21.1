// La forma de los autómatas: el Armazón, un robot pesado. 2,8 bloques de alto y 1,9 de ancho. Torso de caldera, cabeza hundida entre los hombros, brazos finos que acaban en dos puños enormes y botas con
// propulsores. Lo suyo va por piezas que se abren y se estiran: el pecho tiene dos compuertas alrededor del núcleo (door), los puños corren por un raíl (rod) y en cada antebrazo lleva un escudo plegado (guard).
// El puño derecho (right_fist) es un hueso aparte: sale volando y el raíl se queda. Las llamas (flame, jet) y el destello del núcleo (flare) están siempre, encogidos hasta que hacen falta. Hecho al doble.
'use strict';
const { Model } = require('./taller');
const m = new Model('form_frame', [512, 256]); m.detail = 1;
const P = require('./persona')(m, { plate: 'hull', dark: 'hull', joint: 'hull', vent: 'grille', rod: 'rod', warn: 'hazard', core: 'light', pit: 'light' });
const { cube, spot, limb, sides, tan, ramp } = P;
m.paint = {
    plate: ramp('74859a', { dark: 0.26, light: 1.62 }), dark: ramp('3b4656', { dark: 0.3, light: 1.6 }), joint: ramp('252b35', { dark: 0.34, light: 1.7 }), vent: ramp('49525e', { dark: 0.16 }), rod: ramp('a9b4bd', { dark: 0.24, light: 1.5 }),
    warn: ['1c1a1c', '3a3026', '6b5226', 'a87a24', 'd29a2c', 'e8b848'], pit: ['07090c', '0b0f14', '10161d', '161e27', '1d2833', '26343f'], core: ramp('4fdcf8'), glow: ['0c5c78', '1490b4', '28c4e4', '62e6fa', 'aaf6ff', 'f0ffff'],
};
const HIP = [8.6, 38, 0], KNEE = [9.6, 23, -1], ANKLE = [10.2, 7, 1], SHOULDER = [18.6, 68, 0], ELBOW = [22.4, 51, 0.4], WRIST = [23, 28, -1], lit = (shade = 0) => ({ opt: { glow: true, shade } });
m.size = { hip: HIP, knee: KNEE, ankle: ANKLE, chest: 46, shoulder: SHOULDER, elbow: ELBOW, wrist: WRIST, fingers: [22.8, 17, -1] };
m.bone('root', null, [0, 0, 0]); m.bone('body', 'root', [0, HIP[1], 0]); m.bone('chest', 'body', [0, 46, 0]); m.bone('head', 'chest', [0, 76, -4]); m.bone('eye', 'head', [0, 82, -12]); m.bone('lid', 'head', [0, 86, -11]); m.bone('antenna', 'head', [-7.4, 84, -3]);
m.bone('core', 'chest', [0, 61, -10]); m.bone('flare', 'core', [0, 61, -14]);
// Lo redondo, de ocho lados: dos cajas cruzadas
const drum = (bone, name, mid, long, wide, paint, axis = 0, o = tan(0)) => [0, 45].forEach(r => { const s = [wide, wide, wide], t = [0, 0, 0]; s[axis] = long; t[axis] = r; cube(bone, name, mid, s.map(Math.round), paint, t, o); });
// Un disco de ocho lados, de frente
const disc = (bone, name, [x, y, z], wide, deep, paint, o, how = spot) => [0, 45, 90, 135].forEach(r => how(bone, name, [x, y, z], [wide, Math.max(1, Math.round(wide * 0.414)), deep], paint, [0, 0, r], o));
// Una llama: tres tramos, cada vez más finos y más claros hacia dentro. way: -1, hacia abajo
const flame = (bone, [x, y, z], long, wide, way = -1) => [[1, 0.45, -0.34, 0], [0.66, 0.8, -0.1, 45], [0.34, 1, 0.3, 0]].forEach(([w, l, shade, r]) => spot(bone, 'fire', [x, y + way * long * l / 2, z], [wide * w, long * l, wide * w], 'glow', [0, r, 0], lit(shade)));

sides((n, k, at) => {
    const A = n + '_arm', E = n + '_forearm', W = n + '_fist', H = n + '_hand', T = n + '_leg', S = n + '_shin', F = n + '_foot';
    m.bone(A, 'chest', at(SHOULDER)); m.bone(n + '_pauldron', 'chest', at([15, 74, 0])); m.bone(E, A, at(ELBOW)); m.bone(n + '_rod', E, at([22.6, 47.4, 0])); m.bone(W, E, at([22.6, 47.4, 0])); m.bone(H, W, at(WRIST)); m.bone(n + '_guard', W, at([30.4, 36, -0.5])); m.bone(n + '_jet', W, at([22.6, 46.6, 0]));
    m.bone(T, 'root', at(HIP)); m.bone(S, T, at(KNEE)); m.bone(F, S, at(ANKLE)); m.bone(n + '_flame', S, at([10, 10, 10.4])); m.bone(n + '_sole_flame', F, at([10.8, 0.5, -1]));
    // Hombrera: tres chapas que caen hacia fuera, como tejas
    const U = n + '_pauldron';
    cube(U, 'plate', at([20, 70, 0]), [14, 13, 20], 'plate', [0, 0, -k * 16]); cube(U, 'rim', at([23, 63.4, 0]), [10, 4, 18], 'dark', [0, 0, -k * 16]); cube(U, 'top', at([18.4, 77, 0]), [9, 3, 15], 'plate', [0, 0, -k * 20], tan(0.06));
    for (const z of [-6.4, 6.4]) cube(U, 'bolt', at([25.6, 72.4, z]), [3, 3, 3], 'joint', [45, 0, -k * 16], tan(0.1));
    cube(U, 'lamp', at([20.6, 69.6, -10.4]), [6, 2, 1], 'core', [0, 0, -k * 16], lit(-0.06));
    // Brazo: el hombro, un pistón gordo y otro fino por detrás
    drum(A, 'joint', at([18.6, 67, 0]), 7, 9, 'joint', 0); limb(A, 'sleeve', at([20, 65, 0]), at([21.7, 56, 0.2]), 8, 9, 'dark', tan(0.02)); limb(A, 'rod', at([21.4, 59, 0.2]), at([22.4, 49.6, 0.4]), 5, 5, 'rod'); limb(A, 'strut', at([20, 63, 5.4]), at([22.2, 51, 3.8]), 2, 2, 'rod', tan(-0.06));
    drum(E, 'elbow', at([22.4, 50.6, 0.4]), 9, 7, 'joint', 0, tan(0.04)); cube(E, 'hub', at([27.2, 50.6, 0.4]), [1, 4, 4], 'plate', [45, 0, 0], tan(0.1)); cube(E, 'coupler', at([22.6, 47, 0]), [8, 3, 8], 'joint', [0, 0, 0], tan(0.06)); spot(E, 'coupler_light', at([22.6, 46, 0]), [7, 1, 7], 'core', [0, 0, 0], lit(-0.2));
    limb(E, 'rail', at([22.6, 46, 0]), at([22.6, 23, -0.4]), 5, 5, 'rod', tan(-0.04)); limb(n + '_rod', 'rail', at([22.6, 44, 0]), at([22.6, 21, -0.4]), 6, 6, 'rod', tan(0.02));
    // El puño: un guantelete que se ensancha hacia abajo, con su banda encendida
    cube(W, 'cuff', at([22.8, 45, 0]), [10, 5, 11], 'dark'); cube(W, 'gauntlet_top', at([22.6, 39.4, -0.4]), [13, 8, 16], 'plate', [0, 0, 0], { opt: { panel: 0 } }); spot(W, 'band', at([22.6, 34.8, -0.4]), [12, 2, 15], 'core', [0, 0, 0], lit(-0.04)); cube(W, 'gauntlet', at([22.6, 30.2, -0.6]), [15, 8, 18], 'plate', [0, 0, 0], { opt: { shade: 0.03, panel: 1 } });
    cube(W, 'collar', at([22.6, 43.6, 0]), [12, 2, 13], 'warn', [0, 0, 0], tan(0)); for (const z of [-5, 5]) cube(W, 'nozzle', at([22.6, 47, z]), [5, 3, 3], 'joint', [0, 0, 0], tan(0.04)); for (const z of [-4.4, 3.4]) limb(W, 'ram', at([15.6, 42, z]), at([15, 29, z]), 2, 2, 'rod', tan(0));
    flame(n + '_jet', at([22.6, 47, 0]), 20, 9, 1);
    // La mano, cerrada: cuatro dedos gordos, nudillos de hierro y el pulgar por delante
    cube(H, 'palm', at([22.6, 23.4, -1.4]), [11, 7, 14], 'joint', [0, 0, 0], tan(0.03));
    [-6.6, -2.9, 0.8, 4.5].forEach((z, i) => { cube(H, 'finger', at([25, 21.6, z - 0.2]), [6, 8, 3], 'dark', [0, 0, 0], tan(0.05 + (i % 2) * 0.03)); cube(H, 'finger_tip', at([19.8, 19, z - 0.2]), [7, 4, 3], 'dark', [0, 0, 0], tan(0.01)); cube(H, 'knuckle', at([26.6, 24.6, z - 0.2]), [4, 4, 3], 'plate', [0, 0, -k * 20], tan(0.1)); });
    cube(H, 'thumb', at([17, 24, -7.4]), [4, 6, 4], 'dark', [0, 0, k * 10], tan(0.06)); cube(H, 'thumb_tip', at([18.4, 20.6, -8.2]), [4, 4, 4], 'dark', [0, 0, k * 24], tan(0.02));
    // El escudo del antebrazo, plegado por fuera. Cerrado se gira hacia delante y hace de pared
    cube(n + '_guard', 'guard', at([30.1, 36, -0.5]), [2, 17, 15], 'plate', [0, 0, k * 2], tan(0.06)); cube(n + '_guard', 'guard_rib', at([31.3, 36, -0.5]), [1, 13, 4], 'dark', [0, 0, k * 2], tan(0.08)); cube(n + '_guard', 'guard_edge', at([30.1, 26.8, -0.5]), [3, 2, 12], 'dark', [0, 0, k * 2], tan(0)); cube(n + '_guard', 'guard_hinge', at([29.2, 42, -0.5]), [2, 3, 8], 'joint', [0, 0, 0], tan(0.06));

    // Pierna: cadera, muslo corto con su pistón y una bota que se abre hacia abajo
    drum(T, 'hip', at([9.4, 38, 0]), 8, 9, 'joint', 0, tan(0.03)); limb(T, 'thigh', at([8.8, 40, -0.4]), at([9.6, 21, -1]), 10, 10, 'dark', { opt: { panel: 0 } }); cube(T, 'cuisse', at([9.6, 32, -6]), [9, 9, 2], 'plate', [-3, 0, k * 2], { opt: { shade: 0.03, panel: 1 } }); limb(T, 'ram', at([9, 36, 5.6]), at([9.6, 24, 4.6]), 3, 3, 'rod', tan(0));
    drum(S, 'knee', at([9.6, 23, -0.6]), 11, 8, 'joint', 0, tan(0.02)); cube(S, 'knee_cap', at([9.8, 24, -6]), [10, 9, 4], 'plate', [-8, 0, 0], { opt: { shade: 0.07, panel: 1 } });
    cube(S, 'boot_top', at([10, 18.4, 0.2]), [12, 7, 13], 'plate', [0, 0, 0], { opt: { panel: 0 } }); cube(S, 'boot', at([10.4, 10.6, 0.4]), [15, 10, 16], 'plate', [0, 0, 0], tan(0.02)); spot(S, 'boot_light', at([10.4, 14.4, -7.8]), [7, 2, 1], 'core', [0, 0, 0], lit(-0.06)); cube(S, 'boot_band', at([10.2, 15.6, 0.3]), [13, 1, 14], 'joint', [0, 0, 0], tan(0));
    cube(S, 'thruster', at([10, 16, 9.4]), [8, 10, 6], 'dark', [6, 0, 0]); cube(S, 'bell', at([10, 10.6, 10.4]), [9, 3, 7], 'joint', [6, 0, 0], tan(0.08)); cube(S, 'thruster_vent', at([10, 17, 12.4]), [6, 6, 1], 'vent', [6, 0, 0]); flame(n + '_flame', at([10, 10, 10.4]), 15, 6);
    cube(F, 'sole', at([10.8, 2.5, -2]), [16, 5, 22], 'dark', [0, 0, 0], { opt: { panel: 0 } }); cube(F, 'toe', at([10.8, 5.2, -9.2]), [13, 4, 7], 'plate', [12, 0, 0], tan(0.04)); cube(F, 'heel', at([10.8, 5.6, 7.4]), [12, 4, 5], 'joint', [0, 0, 0], tan(0.04)); cube(F, 'instep', at([10.6, 6.2, -3]), [11, 4, 9], 'dark', [6, 0, 0], tan(0.05)); flame(n + '_sole_flame', at([10.8, 0.6, -1]), 12, 9);

    // Las compuertas: cada una rodea media esfera del núcleo; giran hacia fuera por su canto
    const D = n + '_door';
    m.bone(D, 'chest', at([15, 61, -11.4]));
    cube(D, 'door_top', at([7.5, 69, -12]), [15, 6, 3], 'plate', [0, 0, 0], { opt: { shade: 0.05, panel: 1 } }); cube(D, 'door_low', at([7.5, 53.4, -12]), [15, 6, 3], 'plate', [0, 0, 0], { opt: { shade: -0.02, panel: 1 } }); cube(D, 'door_side', at([11.4, 61.2, -12]), [7, 10, 3], 'plate', [0, 0, 0], { opt: { shade: 0.02, panel: 0 } });
    for (const y of [66.2, 55.9]) cube(D, 'bevel', at([8.2, y, -11.8]), [4, 6, 2], 'dark', [0, 0, k * (y > 61 ? 45 : -45)], tan(0.08)); for (const y of [66.6, 55.6]) cube(D, 'hinge', at([15.2, y, -11.8]), [3, 4, 4], 'joint', [0, 0, 0], tan(0.06));
    cube(D, 'door_vent', at([10.6, 53.4, -13.4]), [6, 4, 1], 'vent');
    limb('chest', 'stack', at([7.4, 64, 15.6]), at([9.4, 84, 18]), 6, 6, 'joint', tan(0.05)); cube('chest', 'stack_rim', at([9.3, 83, 17.9]), [7, 2, 7], 'plate', [-7, 0, -k * 6], tan(0.05)); m.bone(n + '_flap', 'chest', at([9.5, 84.6, 21.2])); cube(n + '_flap', 'flap', at([9.5, 84.8, 18]), [7, 1, 7], 'dark', [-7, 0, -k * 6], tan(0.1));
});
// La pelvis y la cintura, que gira sobre un anillo
cube('body', 'pelvis', [0, 39, 0], [18, 9, 14], 'dark'); cube('body', 'codpiece', [0, 37, -7.4], [8, 9, 2], 'plate', [4, 0, 0], tan(0.04)); drum('body', 'waist', [0, 46, 0], 7, 12, 'joint', 1); cube('body', 'waist_ring', [0, 44, 0], [17, 2, 13], 'plate', [0, 0, 0], tan(0.05)); for (const x of [-7.4, 7.4]) limb('body', 'waist_ram', [x, 52, 4], [x, 42, 3.4], 3, 3, 'rod');
// El pecho: la caldera y, dentro, la cámara del núcleo, que solo se ve con las compuertas abiertas
cube('chest', 'barrel', [0, 62, 0.6], [32, 20, 20], 'plate'); cube('chest', 'belly', [0, 51, 0], [24, 7, 17], 'dark'); cube('chest', 'yoke', [0, 73, 1.6], [26, 5, 18], 'plate', [0, 0, 0], tan(0.05)); cube('chest', 'collar', [0, 76, 2.4], [20, 5, 14], 'dark', [0, 0, 0], tan(0.03));
spot('chest', 'chamber', [0, 61, -9.6], [27, 19, 1], 'pit', [0, 0, 0], { opt: { shade: -0.5 } }); for (const y of [68.6, 53.4]) for (const x of [-7.5, 7.5]) spot('chest', 'coil', [x, y, -10.2], [10, 2, 1], 'glow', [0, 0, 0], lit(-0.3)); for (const x of [-11.6, 11.6]) for (const y of [57.6, 61, 64.4]) spot('chest', 'coil', [x, y, -10.2], [3, 2, 1], 'glow', [0, 0, 0], lit(-0.3));
disc('chest', 'ring', [0, 61, -10.7], 14, 2, 'joint', { opt: { shade: 0.1, panel: 0 } }, cube);
disc('core', 'core', [0, 61, -11.6], 10, 2, 'glow', lit(-0.22)); disc('core', 'core_in', [0, 61, -12.1], 6, 2, 'glow', lit(0.06)); disc('core', 'core_eye', [0, 61, -12.6], 3, 2, 'glow', lit(0.4)); cube('core', 'plunger', [0, 61, -8], [7, 7, 6], 'rod', [0, 0, 0], { opt: { along: 2, ring: 3 } });
disc('flare', 'halo', [0, 61, -13.6], 16, 1, 'glow', lit(-0.16)); disc('flare', 'halo_in', [0, 61, -14.2], 9, 1, 'glow', lit(0.42)); for (const r of [22, 67, 112, 157]) { spot('flare', 'ray', [0, 61, -13.9], [22, 3, 1], 'glow', [0, 0, r], lit(0.1)); spot('flare', 'ray', [0, 61, -13.8], [32, 1, 1], 'glow', [0, 0, r], lit(-0.06)); }
// La espalda: la mochila, entre las dos chimeneas
cube('chest', 'pack', [0, 62, 13], [20, 20, 8], 'dark'); cube('chest', 'pack_plate', [0, 65, 17.4], [12, 12, 2], 'plate', [0, 0, 0], tan(0)); cube('chest', 'pack_vent', [0, 55.4, 17.2], [14, 5, 1], 'vent'); spot('chest', 'pack_light', [0, 65, 18.6], [2, 7, 1], 'core', [0, 0, 0], lit(-0.1));
// La cabeza: un casco sin cuello. La luz de la rendija (eye) se mueve adonde mira, y la visera (lid) baja al cerrarse
cube('head', 'skull', [0, 82, -5.2], [14, 11, 13], 'plate', [0, 0, 0], { opt: { panel: 0 } }); cube('head', 'brow', [0, 86.4, -6], [15, 4, 14], 'dark', [-4, 0, 0], tan(0.06)); cube('head', 'crest', [0, 88.6, -4.6], [4, 2, 12], 'plate', [-4, 0, 0], tan(0.08)); spot('head', 'slit', [0, 82.4, -11.6], [12, 3, 1], 'pit', [0, 0, 0], { opt: { shade: -0.4 } }); spot('head', 'slit_light', [0, 82.4, -11.9], [12, 1, 1], 'glow', [0, 0, 0], lit(-0.5));
spot('eye', 'eye', [0, 82.4, -12.3], [5, 3, 1], 'glow', [0, 0, 0], lit(-0.06)); spot('eye', 'pupil', [0, 82.4, -12.6], [3, 1, 1], 'glow', [0, 0, 0], lit(0.34)); cube('head', 'cheek', [0, 79.4, -11.6], [13, 2, 2], 'dark', [0, 0, 0], tan(0.06)); cube('head', 'jaw', [0, 77.2, -11], [9, 4, 4], 'vent', [6, 0, 0], { opt: { flow: 'y' } });
sides((n, k, at) => { cube('head', 'ear', at([7.6, 82, -4]), [2, 7, 7], 'dark', [0, 0, 0], tan(0.04)); cube('head', 'ear_hub', at([8.8, 82, -4]), [1, 4, 4], 'joint', [45, 0, 0], tan(0.1)); });
cube('lid', 'lid', [0, 86.6, -12.6], [14, 5, 1], 'plate', [0, 0, 0], tan(0.06)); limb('antenna', 'antenna', [-9, 84, -3], [-9.8, 89.6, -1.6], 1, 1, 'rod', tan(0)); spot('antenna', 'antenna_tip', [-9.8, 89.6, -1.6], [2, 2, 2], 'core', [0, 0, 0], lit(0));
m.pack([/fire|ray|halo/, /./]);
if (require('fs').existsSync(__dirname + '/form_frame_mueve.js')) require('./form_frame_mueve')(m); else m.animations.silueta = { length: 1, loop: true, bones: Object.fromEntries(['flare', ...['right', 'left'].flatMap(n => ['jet', 'flame', 'sole_flame'].map(b => n + '_' + b))].map(b => [b, { scale: [[0, [0.01, 0.01, 0.01]]] }])) };
m.save(process.argv[2]);
