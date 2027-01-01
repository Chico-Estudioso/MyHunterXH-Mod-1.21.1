// El pájaro: un cuervo seco, de pico recto y fuerte, barba de plumas en la garganta y la cola en cuña. Lo usan la forma de la raza humana (form_crow) y la Bandada.
// Hecho al doble: 32 unidades son un bloque, y el juego lo dibuja a la mitad.
//
//     require('./cuervo')(m)                        ← entero
//     require('./cuervo')(m, { plain: true })       ← de lejos y de muchos en muchos: sin barba, sin dedos y con la cola de una pieza. Las mismas animaciones
//     m.paint = require('./cuervo').PAINT           ← negro con brillo azul y violeta, como un cuervo al sol
//     require('./cuervo').colours(m)                ← después de mirror(): las plumas cortas, violetas; las de volar, azules
//     require('./cuervo_mueve')(m)                  ← cómo se mueve
//
// Se modela volando, con el cuerpo tumbado; de pie, lo levantan las animaciones. Las patas cuelgan de root: así el pie se queda en el suelo aunque el cuerpo se incline.
// «poll», entre el cuello y la cabeza, no tiene dibujo: endereza la cabeza cuando está de pie. Así graznar (caw) mueve solo del cuello al pico y vale igual posado que volando.
'use strict';
const PIVOT = [0, 10, 1];

// open: cuándo se ve cada ala, [[segundo, 1 abierta o 0 plegada], …]. El cambio es de golpe, en una centésima, y se hace cuando las plumas pasan junto al cuerpo
const wings = open => {
    const size = v => open.flatMap(([t, k], i) => [...(i ? [[+(t - 0.01).toFixed(2), Array(3).fill(Math.abs(v - open[i - 1][1]) < 0.5 ? 1 : 0.01)]] : []), [t, Array(3).fill(Math.abs(v - k) < 0.5 ? 1 : 0.01)]]);
    return Object.fromEntries(['right', 'left'].flatMap(n => [[n + '_wing', { scale: size(1) }], [n + '_shut', { scale: size(0) }]]));
};

// El morado de las plumas cortas lo ha elegido el autor: no se toca. La rampa entera se usa por arriba: casi todo cae entre el cuarto tono y el último
const PAINT = {
    plumage: ['07060a', '0c0b11', '131219', '1c1b25', '282734', '44425a'], fur: ['07060a', '0c0b11', '131219', '1c1b25', '282734', '44425a'],
    feather: ['06070b', '0a0c12', '10131d', '171c2b', '212a42', '3c4b74'], sheen: ['07060c', '0d0a14', '151021', '1f1832', '2d2348', '51407a'],
    beak: ['0a090b', '141216', '211f23', '322f34', '4b474b', '857d76'], gem: ['7a4a10', 'a8701c', 'd09a34', 'ecc458', 'f8dd84', 'fff3c0'], glow: ['7a4a10', 'a8701c', 'd09a34', 'ecc458', 'f8dd84', 'fff3c0'],
};
const colours = m => { for (const c of m.cubes) if (/_cover_|_shut_1$|hackle|crown|bristle/.test(c.name)) c.opt = { ...c.opt, paint: 'sheen' }; };

module.exports = (m, { plain = false } = {}) => {
    const F = (shade = 0, o = {}) => ({ shade: shade - 0.02, ...o });
    m.bone('root', null, [0, 0, 0]);
    m.bone('body', 'root', PIVOT);
    m.box('body', 'trunk', [-3, 7, -6], [6, 6, 10], 'plumage', { i: 0.1, sheet: 'torso', opt: F() });
    m.box('body', 'breast', [-2.5, 6.4, -8], [5, 5, 5], 'plumage', { r: [18, 0, 0], o: [0, 9, -6], i: 0.1, sheet: 'torso', opt: F(0.04) });
    m.box('body', 'rump', [-2, 7.6, 3], [4, 4, 5], 'plumage', { r: [-4, 0, 0], o: [0, 10, 4], i: 0.05, sheet: 'torso', opt: F(-0.05) });

    m.bone('neck', 'body', [0, 11, -6]);
    m.box('neck', 'neck', [-2, 9.4, -10], [4, 5, 6], 'plumage', { r: [26, 0, 0], o: [0, 11, -6], i: 0.1, sheet: 'torso', opt: F(0.02) });
    m.bone('poll', 'neck', [0, 13.4, -8.6]);
    m.bone('head', 'poll', [0, 13.4, -8.6]);
    m.box('head', 'skull', [-2.5, 11.6, -13], [5, 5, 6], 'plumage', { i: 0.05, opt: F(0.06) });
    m.box('head', 'crown', [-2, 16, -12], [4, 1, 5], 'plumage', { r: [-8, 0, 0], o: [0, 16, -9], i: 0.1, opt: F(0.1) });
    // El pico: recto, hondo en la base y con la punta caída
    m.box('head', 'beak', [-1, 13, -17], [2, 2, 5], 'beak', { i: 0.2, opt: { shade: 0 } });
    m.box('head', 'beak_ridge', [-0.5, 14.4, -16.4], [1, 1, 4], 'beak', { r: [-7, 0, 0], o: [0, 15, -13], i: 0.25, opt: { shade: 0.08 } });
    m.box('head', 'beak_tip', [-0.5, 12.6, -18.6], [1, 2, 2], 'beak', { r: [-14, 0, 0], o: [0, 14, -17], i: 0.15, opt: { shade: -0.06 } });
    m.box('head', 'bristle', [-1, 14.5, -14.8], [2, 1, 3], 'feather', { r: [-8, 0, 0], o: [0, 15, -12], i: 0.28, opt: { flow: 'z', shade: -0.14 } }); // las cerdas que le tapan la base del pico
    m.box('head', 'right_eye', [1.74, 13.6, -12], [1, 2, 2], 'gem', { i: 0.06, opt: { glow: 1 } });
    m.box('head', 'right_brow', [1.8, 15.3, -12.9], [1, 1, 4], 'plumage', { r: [9, -4, 0], o: [2.3, 15.8, -10], i: 0.14, opt: F(-0.1) }); // la ceja, baja por delante: mirada seria
    if (!plain) { // el párpado descansa dentro de la cabeza, y al parpadear sale: así, en un gesto que no lo nombre, el ojo sigue abierto
        m.bone('right_lid', 'head', [1, 14.6, -11]);
        m.box('right_lid', 'right_lid', [0.6, 13.6, -12], [1, 2, 2], 'plumage', { i: 0.1, opt: F(-0.16) });
    }
    m.bone('jaw', 'head', [0, 12.8, -12.4]);
    m.box('jaw', 'beak_low', [-1, 12, -16.6], [2, 1, 5], 'beak', { i: 0.05, opt: { shade: -0.1 } });
    // La barba: plumas largas que nacen bajo el pico y cuelgan sueltas. Se hincha al graznar y al sacudirse
    m.bone('throat', 'neck', [0, 11, -9]);
    if (!plain) [[-10.6, 11, 5, 46], [-8.8, 10.2, 5, 42], [-7, 9.3, 4, 36]].forEach(([z, y, len, r], i) => {
        m.plate('throat', `hackle_${i + 1}`, [-1.5, y - 0.5, z], [3, 1, len], 'feather', { r: [r, 0, 0], o: [0, y, z], sheet: 'torso', opt: { flow: 'z', tip: 1, shade: 0.02 } });
        m.plate('throat', `right_hackle_${i + 1}`, [0.7, y, z + 0.5], [2, 1, len - 1], 'feather', { r: [r - 16, 3, 40], o: [1.2, y + 0.5, z + 0.5], i: -0.14, sheet: 'torso', opt: { flow: 'z', tip: 1, shade: -0.08 } });
    });

    // La cola, en cuña: las del medio, más largas
    m.bone('tail', 'body', [0, 9.8, 6.4]);
    if (plain) m.plate('tail', 'tail_fan', [-2.5, 9.2, 6], [5, 1, 8], 'feather', { opt: { flow: 'z', tip: 1, shade: -0.08 } });
    else {
        m.plate('tail', 'tail_mid', [-1.5, 9.6, 6], [3, 1, 8], 'feather', { opt: { flow: 'z', tip: 1, shade: -0.04 } });
        [[0.4, 7, 7], [0.9, 6, 15], [1.2, 5, 24]].forEach(([x, len, turn], i) => {
            m.bone(`right_tail_${i + 1}`, 'tail', [x, 9.8, 6.2], [0, turn, 0]);
            m.plate(`right_tail_${i + 1}`, `right_tail_${i + 1}`, [x - 1.5, 9.4 - i * 0.22, 6.2], [3, 1, len], 'feather', { sheet: 'tail', opt: { flow: 'z', tip: 1, shade: -0.1 - i * 0.03 } });
        });
    }

    require('./alas')(m, 'body', [2.4, 11, -3], 0.72);

    // El ala plegada es otra pieza, pegada al costado: doblando la abierta, las plumas acaban de punta. De pie se ve esta y la otra se encoge a nada; volando, al revés (wings)
    m.bone('right_shut', 'body', [3, 11.4, -4]);
    m.plate('right_shut', 'right_shut_1', [2.7, 7.4, -5.4], [1, 5, 9], 'feather', { r: [-4, 4, 6], o: [3, 11, -4], i: 0.15, sheet: 'wing', opt: { flow: 'z', tip: 1, shade: 0.04 } });
    m.plate('right_shut', 'right_shut_2', [2.9, 7.6, 0.6], [1, 4, 7], 'feather', { r: [-3, -6, 6], o: [3, 11, -4], i: 0.05, sheet: 'wing', opt: { flow: 'z', tip: 1, shade: -0.04 } });
    m.plate('right_shut', 'right_shut_3', [2.6, 8.4, 5.6], [1, 2, 6], 'feather', { r: [-2, -12, 6], o: [3, 11, -4], sheet: 'wing', opt: { flow: 'z', tip: 1, shade: -0.12 } });

    m.bone('right_leg', 'root', [2, 8.4, 1.2]);
    m.box('right_leg', 'right_thigh', [0.8, 5, -0.6], [3, 4, 3], 'plumage', { r: [-10, 0, 0], o: [2, 8, 1], i: 0.1, sheet: 'legs', opt: F(-0.08) });
    m.bone('right_shin', 'right_leg', [2.2, 5.4, 1.6]);
    m.box('right_shin', 'right_shank', [1.7, 0.8, 1], [1, 5, 1], 'beak', { i: 0.1, sheet: 'legs', opt: { shade: -0.06 } });
    m.bone('right_foot', 'right_shin', [2.2, 1, 1.5]);
    (plain ? [[0, 4]] : [[-24, 4], [0, 4], [24, 4], [180, 3]]).forEach(([turn, len], i) => {
        m.box('right_foot', `right_toe_${i + 1}`, [1.7, 0, 1.5 - len], [1, 1, len], 'beak', { r: [0, turn, 0], o: [2.2, 0.5, 1.5], sheet: 'legs', opt: { shade: 0 } });
    });
    return { PIVOT };
};
Object.assign(module.exports, { wings, PAINT, colours });
