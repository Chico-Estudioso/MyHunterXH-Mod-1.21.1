// El esqueleto de una bestia de cuatro patas, por medidas, con un cuerpo liso encima para verla andar. De ahí se parte: los huesos y sus
// nombres se quedan, y las piezas lisas se van cambiando por las suyas hasta que tenga silueta propia.
//
//     const p = require('./cuerpo4')(m, { legs: 0.8, long: 1.2, feet: 'paw', neck: { angles: [-60, -40, -20] } });
//     p.at.head, p.at.back …     ← dónde ha quedado cada cosa, para colgarle lo demás
//
// Las medidas son proporciones: con todo a 1 salen los huesos del Pegaso (el hombro a 18 píxeles, el lomo a 24).
'use strict';
const { chain } = require('./tramos');

const USUAL = {
    legs: 1, long: 1, wide: 1, deep: 1, limb: 1, // alto de las patas, largo del tronco, ancho, grueso del tronco y grueso de las patas
    neck: { long: 1, wide: 1, angles: [-34, -17, -30] }, // lo que lleva inclinado cada uno contando a los de abajo: cuello, nuca y cabeza
    head: 1,
    feet: 'hoof', // hoof: casco; paw: zarpa; talon: garra de ave. O [delante, detrás]
    tail: { count: 5, len: 5, thick: [2, 3, 4, 3, 2], turn: [-26, 40, 32, 14, -24], mat: 'hair' },
    fill: true, // el cuerpo liso. En false, solo los huesos
};

module.exports = (m, size = {}) => {
    const c = { ...USUAL, ...size, neck: { ...USUAL.neck, ...size.neck }, tail: { ...USUAL.tail, ...size.tail } }, feet = [c.feet].flat();
    const lift = 18 * (c.legs - 1), X = x => x * c.wide, Z = z => z * c.long, body = y => (y - 20) * c.deep + 20 + lift, leg = y => y * c.legs;
    const [NECK, TOP, HEAD] = c.neck.angles, neckY = body(21.5), topY = neckY + 5 * c.neck.long, headY = neckY + 11.5 * c.neck.long, neckZ = Z(-7.5);
    const n = v => Math.max(1, Math.round(v)), put = (bone, name, mid, sizes, mat, o) => { if (c.fill) m.box(bone, name, mid.map((v, i) => v - n(sizes[i]) / 2), sizes.map(n), mat, o); };

    // Tronco en tres, para que el lomo se doble al correr
    m.bone('root', null, [0, 0, 0]);
    m.bone('body', 'root', [0, body(20), 0]);
    put('body', 'barrel', [0, body(19.2), Z(0.5)], [X(8), 8 * c.deep, 10 * c.long], 'fur', { i: 0.15 });
    m.bone('chest', 'body', [0, body(20), Z(-3)]);
    put('chest', 'ribs', [0, body(19.4), Z(-5.6)], [X(9), 10 * c.deep, 8 * c.long], 'fur', {});
    m.bone('hips', 'body', [0, body(20), Z(4)]);
    put('hips', 'loin', [0, body(20), Z(6.6)], [X(9), 8 * c.deep, 8 * c.long], 'fur', { i: 0.05 });

    // Cuello y cabeza: derechos y luego inclinados por el hueso
    const W = c.neck.wide * c.wide, H = c.head;
    m.bone('neck', 'chest', [0, neckY, neckZ], [NECK, 0, 0]);
    put('neck', 'neck_base', [0, neckY + 1.6 * c.neck.long, neckZ - 0.5], [6 * W, 5 * c.neck.long + 5, 7 * W], 'fur', { i: 0.1 });
    m.bone('neck_top', 'neck', [0, topY, neckZ - 0.5], [TOP - NECK, 0, 0]);
    put('neck_top', 'neck_upper', [0, (topY + headY) / 2, neckZ - 0.4], [5 * W, headY - topY + 3, 6 * W], 'fur', {});
    m.bone('head', 'neck_top', [0, headY, neckZ - 0.5], [HEAD - TOP, 0, 0]);
    put('head', 'skull', [0, headY + H, neckZ - 2.1], [6 * H, 6 * H, 6 * H], 'face', {});
    put('head', 'bridge', [0, headY + 0.9 * H, neckZ - 7.4 * H], [4 * H, 4 * H, 6 * H], 'face', { i: 0.1 });
    m.bone('jaw', 'head', [0, headY - 1.2 * H, neckZ - 3.1 * H]);
    put('jaw', 'jaw', [0, headY - 1.8 * H, neckZ - 6.6 * H], [3 * H, 2 * H, 7 * H], 'muzzle', {});
    m.bone('right_ear', 'head', [2 * H, headY + 3.5 * H, neckZ - 0.7], [12, -14, -12]);
    put('right_ear', 'right_ear', [2 * H, headY + 4.8 * H, neckZ - 1], [2 * H, 3 * H, 1], 'face', { i: 0.1 });

    // Patas: las rodillas de delante y las babillas apuntan hacia delante; el corvejón, hacia atrás
    const foot = (front, bone, x, z) => {
        const kind = feet[front ? 0 : 1] || feet[0], name = bone.replace('_hoof', '');
        if (!c.fill) return;
        if (kind === 'hoof') { m.box(bone, bone, [x - 1.5, 0, z - 2.2], [3, 2, 4], 'hoof', { i: 0.1 }); return; }
        if (kind === 'paw') {
            m.box(bone, name + '_paw', [x - 2, 0, z - 3.4], [4, 2, 6], 'fur', { i: 0.1 });
            for (let i = 0; i < 3; i++) m.box(bone, `${name}_claw_${i + 1}`, [x - 1.9 + i * 1.4, 0, z - 4.8], [1, 1, 2], 'hoof', { r: [-8, 0, 0], o: [x, 1, z - 3.4] });
            return;
        }
        m.box(bone, name + '_palm', [x - 1.5, 0.4, z - 1.6], [3, 2, 3], 'fur', { i: 0.1 });
        [[-24, 0], [0, 0], [24, 0], [180, 0]].forEach(([turn], i) => {
            m.box(bone, `${name}_toe_${i + 1}`, [x - 0.5, 0.2, z - (i === 3 ? 4 : 5)], [1, 1, i === 3 ? 3 : 4], 'fur', { r: [0, turn, 0], o: [x, 0.8, z - 0.4], i: 0.2 });
            m.box(bone, `${name}_claw_${i + 1}`, [x - 0.5, 0, z - (i === 3 ? 5.6 : 6.8)], [1, 1, 2], 'hoof', { r: [0, turn, 0], o: [x, 0.8, z - 0.4] });
        });
    };
    const T = c.limb, fx = X(2.8), fz = Z(-6.7), bx = X(3), bz = Z(7);
    m.bone('front_right_leg', 'chest', [fx, leg(18), fz - 0.1]);
    put('front_right_leg', 'front_right_shoulder', [fx + 0.1, leg(17), fz], [4 * T, 7 * c.legs, 5 * T], 'fur', { i: 0.1 });
    put('front_right_leg', 'front_right_forearm', [fx, leg(11.4), fz + 0.1], [3 * T, 7 * c.legs, 3 * T], 'fur', { i: 0.15 });
    m.bone('front_right_shin', 'front_right_leg', [fx, leg(8.6), fz + 0.1]);
    put('front_right_shin', 'front_right_cannon', [fx, leg(5.6), fz + 0.1], [2 * T, 7 * c.legs, 2 * T], 'fur', { i: 0.25 });
    m.bone('front_right_hoof', 'front_right_shin', [fx, 2.8, fz + 0.1]);
    foot(true, 'front_right_hoof', fx, fz);
    m.bone('back_right_leg', 'hips', [bx, leg(19.5), bz]);
    put('back_right_leg', 'back_right_thigh', [bx, leg(16.8), bz + 0.2], [4 * T, 9 * c.legs, 6 * T], 'fur', { r: [9, 0, 0], o: [bx, leg(19), bz], i: 0.1 });
    m.bone('back_right_shin', 'back_right_leg', [bx, leg(12.4), bz - 1]);
    put('back_right_shin', 'back_right_gaskin', [bx, leg(10), bz - 0.3], [3 * T, 7 * c.legs, 4 * T], 'fur', { r: [-24, 0, 0], o: [bx, leg(12.4), bz - 1], i: 0.15 });
    m.bone('back_right_foot', 'back_right_shin', [bx, leg(7.2), bz + 1.8]);
    put('back_right_foot', 'back_right_hock', [bx, leg(7.2), bz + 2.1], [3 * T, 2, 3 * T], 'fur', { i: 0.05 });
    put('back_right_foot', 'back_right_cannon', [bx, leg(7.2) / 2 + 1.3, bz + 2], [2 * T, leg(7.2) - 1.4, 2 * T], 'fur', { i: 0.25 });
    m.bone('back_right_hoof', 'back_right_foot', [bx, 2.8, bz + 1.8]);
    foot(false, 'back_right_hoof', bx, bz + 1.8);

    const tailAt = [0, body(22.6), Z(10.2)];
    if (c.tail.count) chain(m, { name: 'tail', parent: 'hips', from: tailAt, toward: [0, 0, 1], ...c.tail, turn: c.tail.turn.map(v => [v, 0, 0]) });
    return { at: { back: [0, body(24.4), Z(-4)], wing: [X(3.6), body(23.4), Z(-5)], head: [0, headY, neckZ - 0.5], tail: tailAt, hips: [0, body(24), Z(7)] } };
};
