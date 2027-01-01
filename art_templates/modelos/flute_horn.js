// La larga que escupe, la segunda bestia de la flauta: una trompeta viva. Coge aire con un fuelle, toca con tres pistones que lleva en el lomo, y el cuello acaba en una campana
// enorme que es la boca. Debajo le cuelga un saco, como a una rana: cuando se le hincha, va a soplar.
'use strict';
const { Model } = require('./taller'), F = require('./flauta'), serpiente = require('./serpiente');
const m = new Model('flute_horn', [224, 160]);
m.paint = F.paint({
    tube: ['33200e', '6c441a', 'a87428', 'd6a848', 'f2d684', 'fffbe2'],
    patina: ['0e2420', '1c4038', '33645a', '558e80', '8abaaa', 'cfeade'],
    wood: ['14090c', '2e1318', '521f24', '7c3530', 'aa5c42', 'dc9a6c'],
    hide: ['0f0c14', '201a28', '352c40', '51455e', '776a82', 'aa9cb0'],
    drum: ['54402a', '86704a', 'b49c70', 'd6c294', 'eee2be', 'fdf8e4'],
});
const { P, at, limb, paw, tube } = F.kit(m), RAD = Math.PI / 180;
const Y = 11;
m.bone('root', null, [0, 0, 0]);
m.bone('body', 'root', [0, Y, 0]);
m.bone('chest', 'body', [0, Y, -5]);
m.bone('hips', 'body', [0, Y, 9]);

// ── El cuerpo: dos aros de latón y, entre los dos, el fuelle, que son los pulmones. Cada pliegue en su hueso, para que se hinche ─
tube('body', 'collar', [0, Y, -8], 11, 4, 'copper', 'tube', { sheet: 'body', shade: -0.04 });
tube('body', 'collar_ring', [0, Y, -5.6], 12, 1, 'husk', 'wood', { sheet: 'body', shade: 0.04 });
for (let i = 0; i < 6; i++) {
    const b = `fold_${i + 1}`, z = -4 + i * 2;
    m.bone(b, 'body', [0, Y, z + 1]);
    tube(b, b + '_in', [0, Y, z - 0.1], 9, 2, 'wrinkle', 'hide', { sheet: 'body', shade: -0.16, share: 2 });
    tube(b, b + '_out', [0, Y, z + 0.5], 11, 1, 'skin', 'drum', { sheet: 'body', shade: -0.12 - 0.03 * (i % 2), share: 4 });
}
at('body', 'lung', [0, Y, 2], [6, 7, 14], 'husk', 'dark', { sheet: 'body', shade: -0.2 });
tube('body', 'rump', [0, Y, 8], 11, 5, 'copper', 'tube', { sheet: 'body', shade: -0.08 });
tube('body', 'rump_ring', [0, Y, 9], 12, 1, 'husk', 'wood', { sheet: 'body', shade: 0.02 });

// ── El espinazo, y en él los tres pistones: el cuerpo es fijo y lo de arriba baja al tocar ─
at('body', 'spine', [0, 17, 2], [5, 2, 17], 'husk', 'wood', { sheet: 'body', shade: -0.04 });
at('body', 'spine_plate', [0, 18.1, 2], [4, 1, 16], 'copper', 'tube', { sheet: 'body', shade: 0.06 });
[-3, 1.2, 5.4].forEach((z, i) => {
    const b = `valve_${i + 1}`;
    at('body', b + '_case', [0, 20, z], [4, 4, 3], 'gold', 'tube', { sheet: 'body', shade: -0.14, more: { share: 1 } });
    at('body', b + '_case_side', [0, 20, z], [3, 4, 4], 'gold', 'tube', { sheet: 'body', i: -0.02, shade: -0.1, more: { share: 1 } });
    at('body', b + '_lip', [0, 22, z], [4, 1, 4], 'copper', 'patina', { sheet: 'body', i: 0.1, shade: 0, more: { share: 1 } });
    m.bone(b, 'body', [0, 22, z]);
    at(b, b + '_rod', [0, 22.8, z], [1, 4, 1], 'rod', 'tube', { i: 0.2, shade: 0.06, more: { share: 1 } });
    at(b, b + '_cap', [0, 25, z], [3, 1, 3], 'husk', 'wood', { i: 0.15, shade: 0.1, more: { share: 1 } });
    at(b, b + '_pearl', [0, 25.8, z], [2, 1, 2], 'bone', 'horn', { i: 0.1, shade: 0.12, more: { share: 1 } });
});
// La vuelta que da el tubo encima de la grupa: un aro por el que se ve el cielo
const C = [0, 21.4, 12.4], LR = 4.9;
m.bone('loop', 'body', [0, 16.6, 12.4]);
for (let k = 0; k < 8; k++) at('loop', `loop_${k + 1}`, [C[0], C[1] + Math.cos(k * 45 * RAD) * LR, C[2] + Math.sin(k * 45 * RAD) * LR], [3, 2, 5], 'gold', 'tube', { sheet: 'body', r: [k * 45, 0, 0], i: 0.05 - 0.02 * (k % 2), shade: -0.4, more: { share: 2 } });
at('loop', 'loop_tie', [0, 17.2, 11.6], [4, 2, 4], 'fibre', 'rope', { i: 0.1, shade: -0.08, more: { along: 0 } });

// ── El cuello: cinco tramos. Lo que se ve va en un hueso aparte, para que el bulto de aire pase de uno a otro sin empujar a los demás ─
const NECK = [[58, 0], [96, 0], [82, 0], [34, 0], [0, 0]], NW = [8, 7, 7, 6, 6];
const neck = serpiente.build(m, { name: 'neck', parent: 'body', from: [0, 12.4, -6.4], sign: -1, len: 3.7, rest: NECK, draw: (i, b, [x, y, z], L) => {
    const leaf = b.replace('neck', 'pipe'), w = NW[i];
    m.bone(leaf, b, [x, y, z - L / 2]);
    at(b, b + '_gullet', [x, y, z - L / 2], [3, 3, 5], 'husk', 'dark', { sheet: 'neck', shade: -0.2 });
    tube(leaf, leaf, [x, y, z - L - 0.8], w - 1, 6, 'wrinkle', 'hide', { sheet: 'neck', shade: -0.02 - 0.02 * i, share: 4 });
    tube(leaf, leaf + '_ring', [x, y, z - L + 0.2], w + 1, 1, 'copper', 'tube', { sheet: 'neck', shade: 0, share: 4 });
    if (i < 1 || i > 3) return;
    // Un agujero a cada lado: la luz sube por ellos hasta la boca
    const port = `right_port_${i}`, p = [x + w / 2 + 0.1, y, z - L / 2 + 0.4];
    m.bone(port, leaf, p, [0, -90, 0]);
    F.hole(m, port, `right_hole_${i}`, p, 1.7);
} });

// ── La campana: ocho hojas que se abren como una flor. De pie está abierta; al soplar, se abre del todo ─
const H = neck.end, FL = [0, 45, 90, 135, 180];
m.bone('head', neck.last, H.slice());
tube('head', 'neck_ring', [H[0], H[1], H[2] - 1.6], 8, 2, 'husk', 'wood', { sheet: 'bell', shade: 0.04 });
tube('head', 'bell_root', [H[0], H[1], H[2] - 3], 6, 3, 'gold', 'tube', { sheet: 'bell', shade: -0.1 });
m.flat('head', 'throat_light', [H[0] - 2, H[1] - 2, H[2] - 3.4], [4, 4, 0.5], 'light', { sheet: 'light', opt: P('light', -0.3, { glow: true }) });
const PROFILE = [[0, 2.9], [3.6, 4], [6.6, 6.4], [8, 9]]; // lo que se adelanta y lo que se abre
FL.forEach((a, n) => {
    const b = a === 0 ? 'petal_top' : a === 180 ? 'petal_bottom' : `right_petal_${n}`, z0 = H[2] - 1.6;
    m.bone(b, 'head', [H[0], H[1], z0], [0, 0, -a]);
    PROFILE.slice(1).forEach(([d, r], i) => {
        const [d0, r0] = PROFILE[i], tilt = Math.atan2(r - r0, d - d0) / RAD, mid = [H[0], H[1] + (r + r0) / 2, z0 - (d + d0) / 2], out = [Math.cos(tilt * RAD) * 0.5, Math.sin(tilt * RAD) * 0.5], w = [4, 5, 7][i], len = [5, 5, 4][i], odd = n % 2 ? -0.03 : 0.03;
        at(b, `${b}_${i + 1}`, [mid[0], mid[1] + out[0], mid[2] + out[1]], [w, 1, len], 'copper', 'tube', { sheet: 'bell', r: [tilt, 0, 0], i: n % 2 ? 0.03 : 0, shade: 0.02 - 0.04 * i + odd, more: { share: 2 } });
        at(b, `${b}_in_${i + 1}`, [mid[0], mid[1] - out[0] * 0.9, mid[2] - out[1] * 0.9], [w, 1, len], i < 2 ? 'maw' : 'copper', i < 2 ? 'maw' : 'tube', { sheet: 'bell', r: [tilt, 0, 0], i: -0.1, shade: i < 2 ? 0.1 + 0.18 * i : 0.02, more: { share: 2 } });
        if (i !== 2) return;
        // El borde, vuelto hacia atrás, y un colmillo que mira hacia dentro
        at(b, b + '_rim', [H[0], H[1] + r + 0.5, z0 - d - 0.2], [8, 2, 2], 'husk', 'wood', { sheet: 'bell', r: [20, 0, 0], i: n % 2 ? 0.08 : 0.02, shade: 0.06, more: { share: 2 } });
        m.box(b, b + '_fang', [H[0] - 1, H[1] + r0 - 1.1, z0 - d0 - 1.2], [2, 2, 1], 'bone', { r: [-20, 0, 0], o: [H[0], H[1] + r0, z0 - d0], sheet: 'small', opt: P('horn', 0, { share: 1 }) });
        m.box(b, b + '_fang_tip', [H[0] - 0.5, H[1] + r0 - 2.4, z0 - d0 - 1.2], [1, 2, 1], 'bone', { r: [-20, 0, 0], o: [H[0], H[1] + r0, z0 - d0], i: 0.05, sheet: 'small', opt: P('horn', 0.14, { share: 1 }) });
    });
});
// El soplido: un aro de sonido que sale de la boca. De pie está encogido y no se ve
m.bone('blast', 'head', [H[0], H[1], H[2] - 11]);
m.plate('blast', 'blast', [H[0] - 10, H[1] - 10, H[2] - 11.5], [20, 20, 1], 'sonar', { sheet: 'blast', opt: { paint: 'light', glow: true, shade: -0.3, rings: [[0.86, 1], [0.7, 0.76]] } });
// La lengüeta, que es su lengua: una tira de caña que vibra
m.bone('reed', 'head', [H[0], H[1] - 1.6, H[2] - 3]);
at('reed', 'reed', [H[0], H[1] - 1.6, H[2] - 6.4], [3, 1, 7], 'skin', 'drum', { shade: 0.06 });
at('reed', 'reed_tip', [H[0], H[1] - 1.5, H[2] - 10.4], [2, 1, 2], 'skin', 'drum', { i: -0.1, shade: 0.14 });

// ── El saco: cuelga del cuello, debajo de la campana ─────────────────────────
const s = m.bones.find(b => b.name === 'neck_4').pivot, SAC = [s[0], s[1] - 3.2, s[2] - 1.2];
at('neck_4', 'sac_root', [s[0], s[1] - 2.2, s[2] - 1.4], [3, 3, 3], 'skin', 'drum', { sheet: 'neck', shade: -0.14 });
m.bone('sac', 'neck_4', SAC);
at('sac', 'sac', [SAC[0], SAC[1] - 2, SAC[2]], [6, 5, 6], 'skin', 'drum', { sheet: 'neck', shade: -0.08, more: { hangs: true } });
at('sac', 'sac_wide', [SAC[0], SAC[1] - 2, SAC[2]], [7, 4, 4], 'skin', 'drum', { sheet: 'neck', i: -0.02, shade: -0.04 });
at('sac', 'sac_long', [SAC[0], SAC[1] - 2, SAC[2]], [4, 4, 7], 'skin', 'drum', { sheet: 'neck', i: -0.03, shade: -0.06 });
at('sac', 'sac_low', [SAC[0], SAC[1] - 4.6, SAC[2]], [4, 1, 4], 'skin', 'drum', { sheet: 'neck', i: 0.1, shade: -0.14 });

// ── Las patas: cortas y abiertas, con su greba de latón ──────────────────────
const leg = (p, parent, x, z, back) => {
    m.bone(`${p}_leg`, parent, [x - 0.6, 10, z]);
    limb(`${p}_leg`, `${p}_thigh`, [x - 0.2, 7.8, z], [5, 6, 6], { r: [4, 0, 9], i: 0.1, shade: -0.04 });
    m.bone(`${p}_shin`, `${p}_leg`, [x, 6.2, z + (back ? -1.2 : 0.6)]);
    limb(`${p}_shin`, `${p}_calf`, [x, 4.4, z + (back ? -0.4 : 0)], [4, 5, 4], { r: [back ? -14 : 0, 0, 0], o: [x, 6.2, z], i: 0.2, shade: -0.02 });
    at(`${p}_shin`, `${p}_greave`, [x, 4.8, z - (back ? 2.8 : 2.2)], [4, 4, 1], 'copper', 'tube', { sheet: 'limb', r: [back ? -14 : 0, 0, 0], o: [x, 6.2, z], i: 0.2, shade: -0.04, more: { share: 2 } });
    if (back) {
        m.bone(`${p}_foot`, `${p}_shin`, [x, 4, z + 0.7]);
        limb(`${p}_foot`, `${p}_cannon`, [x, 3, z + 0.7], [4, 3, 4], { i: 0.1, shade: -0.04 });
    }
    m.bone(`${p}_hoof`, back ? `${p}_foot` : `${p}_shin`, [x, 2.4, z + (back ? 0.9 : 0.4)]);
    paw(`${p}_hoof`, p, x, z + (back ? 0.6 : 0), 5);
};
leg('front_right', 'chest', 7, -4.6, false);
leg('back_right', 'hips', 7, 9.4, true);

// ── La cola: se va afinando y acaba en la boquilla ───────────────────────────
const TAIL = [[-10, 0], [-6, 0], [8, 0], [34, 0], [64, 0], [94, 0]], TW = [7, 6, 5, 4, 3, 3];
const tail = serpiente.build(m, { name: 'tail', parent: 'body', from: [0, Y, 12.4], sign: 1, len: 4.2, rest: TAIL, draw: (i, b, [x, y, z], L) => {
    const w = TW[i];
    if (w > 4) tube(b, b, [x, y, z - 0.8], w, 6, i % 2 ? 'copper' : 'wrinkle', i % 2 ? 'tube' : 'hide', { sheet: 'tail', shade: -0.08, share: 4 });
    else at(b, b, [x, y, z + L / 2], [w, w, 6], i % 2 ? 'copper' : 'wrinkle', i % 2 ? 'tube' : 'hide', { sheet: 'tail', i: 0.05 - i * 0.01, shade: -0.04 });
    at(b, b + '_ring', [x, y, z + L - 0.4], [w + 1, w + 1, 1], 'husk', 'wood', { sheet: 'tail', i: 0.02, shade: 0 });
} });
m.bone('mouthpiece', tail.last, tail.end.slice());
const T = tail.end;
at('mouthpiece', 'mouthpiece', [0, T[1], T[2] + 1.4], [3, 3, 3], 'gold', 'tube', { sheet: 'tail', i: 0.1, shade: -0.4 });
tube('mouthpiece', 'mouthpiece_cup', [0, T[1], T[2] + 2.8], 5, 2, 'gold', 'tube', { sheet: 'tail', shade: -0.34 });
m.flat('mouthpiece', 'mouthpiece_hole', [-1.2, T[1] - 1.2, T[2] + 4.3], [2.4, 2.4, 0.7], 'husk', { sheet: 'light', opt: P('dark', -0.35) });
m.mirror();

const used = m.pack([/^body$/, /^(bell|blast)$/, /^neck$/, /^(tail|limb)$/, /^(small|light)$/]);
if (process.env.SIN_MOVER) m.animations.idle = { length: 1, loop: true, bones: {} }; else require('./flute_horn_mueve')(m, { NECK, TAIL });
m.save(process.argv[2]);
console.log(`${m.id}: ${m.bones.length} huesos, ${m.cubes.length} cubos, textura usada hasta ${used} de ${m.tex[1]}`);
