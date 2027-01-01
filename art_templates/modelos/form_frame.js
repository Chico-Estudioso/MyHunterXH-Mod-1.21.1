// La forma de los autómatas: el Armazón, un robot pesado. 2,8 bloques de alto y 1,9 de ancho. Torso de caldera, cabeza hundida entre los hombros, brazos finos que acaban en dos puños
// enormes y botas con propulsores. El puño derecho (right_fist) es un hueso aparte: sale volando y el codo se queda. Hecho al doble.
'use strict';
const { Model } = require('./taller');
const m = new Model('form_frame', [512, 384]); m.detail = 1;
const { cube, limb, sides, tan, ramp } = require('./persona')(m, { plate: 'metal', dark: 'metal', joint: 'metal', core: 'light' });
m.paint = { plate: ramp('98a2ae'), dark: ramp('4e5660'), joint: ramp('32383f'), core: ramp('5fe6ff'), glow: ramp('5fe6ff') };
const HIP = [8.6, 38, 0], KNEE = [9.6, 23, -1], ANKLE = [10.2, 7, 1], SHOULDER = [18.6, 68, 0], ELBOW = [22.4, 51, 0.4], WRIST = [23, 29, -1], LIT = { opt: { glow: true } };
m.size = { hip: HIP, knee: KNEE, ankle: ANKLE, chest: 46, shoulder: SHOULDER, elbow: ELBOW, wrist: WRIST };
m.bone('root', null, [0, 0, 0]); m.bone('body', 'root', [0, HIP[1], 0]); m.bone('chest', 'body', [0, 46, 0]); m.bone('head', 'chest', [0, 76, -5]); m.bone('core', 'chest', [0, 61, -11]);
sides((n, k, at) => {
    const A = n + '_arm', E = n + '_forearm', W = n + '_fist', H = n + '_hand', T = n + '_leg', S = n + '_shin', F = n + '_foot';
    m.bone(A, 'chest', at(SHOULDER)); m.bone(E, A, at(ELBOW)); m.bone(W, E, at([22.6, 47.4, 0])); m.bone(H, W, at(WRIST));
    m.bone(T, 'root', at(HIP)); m.bone(S, T, at(KNEE)); m.bone(F, S, at(ANKLE));
    // Brazo: hombrera caída hacia fuera, un pistón fino y el puño, más ancho que la pierna
    cube(A, 'pauldron', at([20, 70, 0]), [14, 13, 20], 'plate', [0, 0, -k * 16]); cube(A, 'pauldron_rim', at([23, 63.4, 0]), [10, 4, 18], 'dark', [0, 0, -k * 16]); cube(A, 'pauldron_top', at([18.4, 77, 0]), [9, 3, 15], 'plate', [0, 0, -k * 20], tan(0.06));
    limb(A, 'piston', at([21, 64, 0]), at([22.4, 49.6, 0.4]), 6, 6, 'joint'); cube(E, 'elbow', at([22.4, 50.4, 0.4]), [8, 7, 9], 'joint');
    cube(W, 'cuff', at([22.8, 45, 0]), [10, 5, 11], 'dark'); cube(W, 'gauntlet_top', at([22.6, 39.4, -0.4]), [13, 8, 16], 'plate'); cube(W, 'band', at([22.6, 34.8, -0.4]), [12, 2, 15], 'core', [0, 0, 0], LIT); cube(W, 'gauntlet', at([22.6, 30.2, -0.6]), [15, 8, 18], 'plate', [0, 0, 0], tan(0.03));
    cube(H, 'knuckles', at([22.8, 22.6, -2]), [13, 9, 15], 'dark'); cube(H, 'thumb', at([16, 24.6, -6]), [4, 7, 6], 'dark', [0, 0, k * 8], tan(0.05));
    // Pierna: muslo corto, bota que se abre hacia abajo y, detrás, el propulsor
    limb(T, 'thigh', at([8.6, 41, 0]), at([9.6, 21, -1]), 10, 11, 'dark'); cube(S, 'knee', at([9.8, 24.4, -5]), [10, 8, 5], 'plate', [-8, 0, 0], tan(0.06));
    cube(S, 'boot_top', at([10, 18.6, 0.2]), [12, 8, 13], 'plate'); cube(S, 'boot', at([10.4, 10.4, 0.4]), [15, 10, 16], 'plate', [0, 0, 0], tan(0.02)); cube(S, 'thruster', at([10, 15, 9.4]), [8, 11, 6], 'dark', [6, 0, 0]);
    cube(F, 'sole', at([10.8, 3, -2]), [16, 6, 22], 'dark'); cube(F, 'toe', at([10.8, 5.6, -9.4]), [13, 4, 7], 'plate', [12, 0, 0]);
});
cube('body', 'pelvis', [0, 39, 0], [18, 9, 14], 'dark'); cube('body', 'waist', [0, 46, 0], [14, 8, 11], 'joint');
cube('chest', 'barrel', [0, 62, 0], [32, 20, 21], 'plate'); cube('chest', 'belly', [0, 51, -0.4], [24, 7, 18], 'dark'); cube('chest', 'yoke', [0, 73, 1.6], [26, 5, 18], 'plate', [0, 0, 0], tan(0.05)); cube('chest', 'collar', [0, 76, 3], [18, 5, 13], 'dark');
cube('chest', 'pack', [0, 62, 13], [20, 20, 8], 'dark'); sides((n, k, at) => limb('chest', 'stack', at([7.4, 64, 15.6]), at([9.4, 84, 18]), 6, 6, 'joint'));
cube('core', 'ring', [0, 61, -10.8], [14, 14, 3], 'dark'); cube('core', 'core', [0, 61, -11.8], [8, 8, 2], 'core', [0, 0, 0], LIT);
cube('head', 'skull', [0, 82, -5.6], [14, 11, 13], 'plate'); cube('head', 'brow', [0, 86.4, -6.4], [15, 4, 14], 'dark', [-4, 0, 0]); cube('head', 'visor', [0, 82.4, -12], [11, 3, 2], 'core', [0, 0, 0], LIT); cube('head', 'jaw', [0, 78, -11], [9, 4, 4], 'dark');
m.pack([/./]);
m.animations.silueta = { length: 1, loop: true, bones: require('./gestos').both({ right_arm: { rotation: [[0, [2, 0, 1]]] }, right_forearm: { rotation: [[0, [14, 0, -1]]] } }) };
m.save(process.argv[2]);
