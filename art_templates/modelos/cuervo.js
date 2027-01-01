// El pájaro: un cuervo seco, de pico recto y fuerte, barba de plumas en la garganta y la cola en cuña. Lo usan la forma de la raza humana (form_crow) y la Bandada.
// Hecho al doble: 32 unidades son un bloque, y el juego lo dibuja a la mitad.
//
//     require('./cuervo')(m)                        ← entero
//     require('./cuervo')(m, { plain: true })       ← de lejos y de muchos en muchos: sin barba, sin dedos y con la cola de una pieza. Mismos huesos, mismas animaciones
//
// Se modela volando, con el cuerpo tumbado; de pie, lo levantan las animaciones. Las patas cuelgan de root: así el pie se queda en el suelo aunque el cuerpo se incline.
'use strict';
const PIVOT = [0, 10, 1];

// open: cuándo se ve cada ala, [[segundo, 1 abierta o 0 plegada], …]. El cambio es de golpe, y se hace cuando las plumas pasan junto al cuerpo
const wings = open => {
    const size = v => open.flatMap(([t, k], i) => [...(i ? [[+(t - 0.001).toFixed(3), Array(3).fill(Math.abs(v - open[i - 1][1]) < 0.5 ? 1 : 0)]] : []), [t, Array(3).fill(Math.abs(v - k) < 0.5 ? 1 : 0)]]);
    return Object.fromEntries(['right', 'left'].flatMap(n => [[n + '_wing', { scale: size(1) }], [n + '_shut', { scale: size(0) }]]));
};

module.exports = (m, { plain = false } = {}) => {
    const F = (shade = 0, o = {}) => ({ shade, soft: 0.6, dark: 1, ...o });
    m.bone('root', null, [0, 0, 0]);
    m.bone('body', 'root', PIVOT);
    m.box('body', 'trunk', [-3, 7, -6], [6, 6, 10], 'scales', { i: 0.1, sheet: 'torso', opt: F() });
    m.box('body', 'breast', [-2.5, 6.4, -8], [5, 5, 5], 'scales', { r: [18, 0, 0], o: [0, 9, -6], i: 0.1, sheet: 'torso', opt: F(0.04) });
    m.box('body', 'rump', [-2, 7.6, 3], [4, 4, 5], 'scales', { r: [-4, 0, 0], o: [0, 10, 4], i: 0.05, sheet: 'torso', opt: F(-0.05) });

    m.bone('neck', 'body', [0, 11, -6]);
    m.box('neck', 'neck', [-2, 9.4, -10], [4, 5, 6], 'scales', { r: [26, 0, 0], o: [0, 11, -6], i: 0.1, sheet: 'torso', opt: F(0.02) });
    m.bone('head', 'neck', [0, 13.4, -8.6]);
    m.box('head', 'skull', [-2.5, 11.6, -13], [5, 5, 6], 'scales', { i: 0.05, opt: F(0.06) });
    m.box('head', 'crown', [-2, 16, -12], [4, 1, 5], 'scales', { r: [-8, 0, 0], o: [0, 16, -9], i: 0.1, opt: F(0.1) });
    // El pico: recto, hondo en la base y con la punta caída
    m.box('head', 'beak', [-1, 13, -17], [2, 2, 5], 'beak', { i: 0.2, opt: { shade: 0 } });
    m.box('head', 'beak_ridge', [-0.5, 14.4, -16.4], [1, 1, 4], 'beak', { r: [-7, 0, 0], o: [0, 15, -13], i: 0.25, opt: { shade: 0.08 } });
    m.box('head', 'beak_tip', [-0.5, 12.6, -18.6], [1, 2, 2], 'beak', { r: [-14, 0, 0], o: [0, 14, -17], i: 0.15, opt: { shade: -0.06 } });
    m.bone('jaw', 'head', [0, 12.8, -12.4]);
    m.box('jaw', 'beak_low', [-1, 12, -16.6], [2, 1, 5], 'beak', { i: 0.05, opt: { shade: -0.1 } });
    if (!plain) [[-9.8, 9.6, 5, 24], [-8.4, 8.2, 5, 14], [-6.8, 7.2, 4, 6]].forEach(([z, y, len, r], i) => { // la barba: plumas sueltas en la garganta
        m.plate('neck', `hackle_${i + 1}`, [-1.5, y, z], [3, 1, len], 'feather', { r: [-r - 30, 0, 0], o: [0, y + 0.5, z], sheet: 'torso', opt: { flow: 'z', tip: 1, shade: 0.02 } });
        m.plate('neck', `right_hackle_${i + 1}`, [0.8, y + 0.8, z + 0.4], [2, 1, len], 'feather', { r: [-r - 24, 16, -24], o: [1, y + 1, z + 0.4], sheet: 'torso', opt: { flow: 'z', tip: 1, shade: -0.06 } });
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
    m.box('right_leg', 'right_thigh', [0.8, 5, -0.6], [3, 4, 3], 'scales', { r: [-10, 0, 0], o: [2, 8, 1], i: 0.1, sheet: 'legs', opt: F(-0.08) });
    m.bone('right_shin', 'right_leg', [2.2, 5.4, 1.6]);
    m.box('right_shin', 'right_shank', [1.7, 0.8, 1], [1, 5, 1], 'beak', { i: 0.1, sheet: 'legs', opt: { shade: -0.06 } });
    m.bone('right_foot', 'right_shin', [2.2, 1, 1.5]);
    (plain ? [[0, 4]] : [[-24, 4], [0, 4], [24, 4], [180, 3]]).forEach(([turn, len], i) => {
        m.box('right_foot', `right_toe_${i + 1}`, [1.7, 0, 1.5 - len], [1, 1, len], 'beak', { r: [0, turn, 0], o: [2.2, 0.5, 1.5], sheet: 'legs', opt: { shade: 0 } });
    });
    return { PIVOT };
};
module.exports.wings = wings;
