// Un cuervo de la Bandada: el mismo pájaro que la forma de la raza humana (cuervo.js), con otras alas. Hay más de veinte a la vez: aquí cada ala son tres huesos y las plumas de la punta van pegadas a la mano.
// Cada punta lleva una brasa de aura, y por eso de noche se ve la nube. Hecho al doble, como la forma: el Hatsu lo dibuja a la mitad. El ala plegada es otra pieza (right_shut), para los que están posados.
'use strict';
const { Model } = require('./taller'), crow = require('./cuervo');
const m = new Model('bandada', [128, 64]); m.detail = 1;
crow(m, { plain: true });
m.bones = m.bones.filter(b => !/_wing|_quill/.test(b.name));
m.cubes = m.cubes.filter(c => !/_wing|_quill/.test(c.bone));
// Aquí el ojo manda: se tiene que ver desde diez bloques.
for (const c of m.cubes) if (c.name === 'right_eye') Object.assign(c, { from: [1.9, 13.2, -12.4], size: [1, 3, 3], inflate: -0.1 });

const Y = 11, Z = -3, N = 'right_wing';
const feather = (bone, name, x, z, w, len, turn, up, opt = {}) => m.plate(bone, name, [x - w / 2, Y - 0.9 + up, z], [w, 1, len], 'feather', { r: [0, turn, 0], o: [x, Y, z], sheet: 'wing', opt: { flow: 'z', ...opt } });
m.bone(N, 'body', [2.4, Y, Z]);
m.box(N, N + '_arm', [1.4, Y - 1, Z - 1.6], [8, 2, 3], 'plumage', { i: 0.1, sheet: 'wing', opt: { shade: 0.02 } });
feather(N, N + '_a', 3.4, Z + 0.6, 5, 10, 2, 0);
feather(N, N + '_b', 7.2, Z + 0.6, 5, 11, 5, 0.26);
m.bone(N + '_mid', N, [8.6, Y, Z]);
m.box(N + '_mid', N + '_forearm', [8, Y - 1, Z - 1.2], [8, 2, 2], 'plumage', { i: 0.2, sheet: 'wing', opt: { shade: 0.06 } });
feather(N + '_mid', N + '_c', 10.6, Z + 0.4, 5, 12, 8, 0);
feather(N + '_mid', N + '_d', 14.2, Z + 0.4, 5, 13, 13, 0.26);
m.bone(N + '_tip', N + '_mid', [15.4, Y, Z]);
m.box(N + '_tip', N + '_hand', [15, Y - 1, Z - 1], [4, 2, 2], 'plumage', { i: 0.05, sheet: 'wing', opt: { shade: 0.08 } });
[[16, 14, 22], [17, 15, 38], [18, 14, 55], [18.6, 11, 72]].forEach(([x, len, turn], i) => {
    feather(N + '_tip', `${N}_quill_${i + 1}`, x, Z, 3, len, turn, (i % 2) * 0.24, { tip: 1 });
    // La brasa: el último trozo del cañón de cada pluma larga.
    m.box(N + '_tip', `${N}_ember_${i + 1}`, [x - 0.5, Y - 0.9 + (i % 2) * 0.24, Z + len - 5], [1, 1, 5], 'core', { r: [0, turn, 0], o: [x, Y, Z], i: 0.06, sheet: 'wing', opt: { glow: 1 } });
});
m.mirror();
// Una pluma suelta: las que caen de la nube y las que quedan cuando uno se deshace. El pivote, en el centro, para que se meza.
m.bone('pluma', 'root', [0, 1, 18]);
m.plate('pluma', 'pluma', [-2, 0.5, 14], [4, 1, 6], 'feather', { opt: { flow: 'z' } });
m.plate('pluma', 'pluma_punta', [-1.5, 0.5, 20], [3, 1, 4], 'feather', { r: [-16, 0, 0], o: [0, 1, 20], opt: { flow: 'z', tip: 1, shade: 0.06 } });
m.box('pluma', 'pluma_canon', [-0.5, 0.5, 11], [1, 1, 8], 'core', { r: [5, 0, 0], o: [0, 1, 14], i: -0.14, opt: { glow: 1 } });
const used = m.pack([/torso/, /wing/, /./]);
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
