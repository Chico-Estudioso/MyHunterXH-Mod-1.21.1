// El Ojo suelto (Mau del Especialista), la criatura: un ojo de aura del tamaño de un puño, de pie en tres pestañas largas. Al doble de detalle: 32 píxeles son un bloque. El centro queda a 0,35 bloques del suelo, que es lo que lo separa el código. Las medidas del ojo, en ojo.js.
// El ojo y sus párpados van en «head»: eso es lo que gira hacia donde mire quien lo lanzó. Las patas salen del cuenco y no se mueven.
'use strict';
const { Model, wave } = require('./taller'), { keys, both } = require('./gestos'), E = require('./ojo');
const m = new Model('loose_eye', [128, 64]), MID = [0, 11, 0];
m.detail = 1;
m.paint = {
    white: ['b06a8e', 'd89cba', 'f0c8dc', 'fbe6f0', 'ffffff'], iris: ['7a1650', 'b02878', 'e04aa0', 'ff7cc0', 'ffc0e2'], pupil: ['12030c', '1c0614', '2a0a1e', '5a1c44', 'ffd8ee'],
    veil: ['a03a72', 'cc5896', 'f07ab6', 'ff9fce', 'ffc8e4', 'fff0f8'], lash: ['5c1440', '842460', 'b03c86', 'd860aa', 'f490c8'], light: ['ff9fce', 'ffc8e4', 'ffe4f2', 'ffffff'], glow: ['b02878', 'e04aa0', 'ff7cc0', 'ffb4da', 'fff0f8'],
};
const put = (bone, name, mid, size, mat, paint, { r, shade = 0, glow = 0.5, ...opt } = {}) => m.box(bone, name, mid.map((v, k) => v - size[k] / 2), size, mat, { r, o: mid, opt: { paint, shade, glow, ...opt } });
const at = p => p.map((v, k) => v + MID[k]);
m.bone('root', null, [0, 0, 0]); m.bone('body', 'root', MID); m.bone('head', 'body', MID);
E.BALL.forEach(([p, size], k) => put('head', 'ball_' + (k + 1), at(p), size, 'bisque', 'white', { shade: 0.12 }));
m.bone('iris', 'head', at([0, 0, -4.6]));
put('iris', 'iris', at([0, 0, -4.4]), [5, 5, 1], 'light', 'iris', { shade: -0.30, glow: 0.8 });
put('iris', 'pupil', at([0, 0, -4.7]), [2, 3, 1], 'light', 'pupil', { shade: -0.62, glow: 0 });
put('iris', 'glint', at([1, 1, -4.9]), [1, 1, 1], 'light', 'light', { glow: 1 });
for (const [bone, side] of [['lid_top', 1], ['lid_low', -1]]) {
    m.bone(bone, 'head', MID);
    E.lid(side).forEach(([p, size, r], k) => put(bone, bone + '_' + (k + 1), at(p), size, 'gauze', 'veil', { r, fall: 0, shade: k ? -0.24 - 0.04 * k : -0.02 }));
}
// El cuenco en el que se apoya: una copa de velo, por detrás y por debajo
put('body', 'cup', at([0, -4.6, 0.6]), [6, 2, 6], 'gauze', 'veil', { shade: -0.34 }); put('body', 'cup_back', at([0, -3, 4.2]), [6, 4, 2], 'gauze', 'veil', { shade: -0.30 });
// Las tres pestañas: sale, sube a la rodilla y baja hasta el suelo, cada vez más fina, con la punta vuelta hacia fuera
const leg = (name, a, knee, ankle, tip) => {
    m.bone(name, 'body', a); m.bone(name + '_low', name, knee);
    const one = (bone, part, from, to, thick, shade) => { const h = E.hair(from, to); put(bone, part, h.mid, [thick, thick, h.l], 'gauze', 'lash', { r: h.r, fall: 2, shade, glow: 0.35 }); };
    one(name, name + '_up', a, knee, 2, -0.40); one(name + '_low', name + '_shin', knee, ankle, 2, -0.28); one(name + '_low', name + '_tip', ankle, tip, 1, 0);
};
leg('right_lash', [2.6, 7, -2], [8, 10.4, -6], [9.6, 2.4, -7.4], [11.6, 0.5, -9]);
leg('back_lash', [0, 7, 3.4], [0, 10.8, 9.6], [0, 2.4, 11.4], [0, 0.5, 13.8]);
m.mirror(); m.pack([/./]);
const OPEN = { lid_top: [62, 0, 0], lid_low: [-46, 0, 0] }, add = (name, length, loop, bones) => { m.animations[name] = { length, loop, bones }; };
const blink = (L, ...when) => Object.fromEntries(Object.entries(OPEN).map(([b, [x]]) => [b, { rotation: keys([0, x, 0, 0], ...when.flatMap(t => [[t, x, 0, 0], [t + 0.05, 0, 0, 0, 'easeInQuad'], [t + 0.08, 0, 0, 0], [t + 0.17, x, 0, 0, 'easeOutQuad']]), [L, x, 0, 0]) }]));
{ // De pie: respira por las tres patas, parpadea a destiempo, la pupila trabaja y de vez en cuando recoloca una pestaña
    const L = 4;
    add('idle', L, true, {
        body: { position: wave(L, [0, 0.25, 0], { turns: 2 }), rotation: wave(L, [0.6, 0, 0.5], { turns: 1 }) }, ...blink(L, 1.1, 1.34, 3.2),
        iris: { scale: keys([0, 1, 1, 1], [0.7, 0.86, 0.86, 1, 'easeInOutSine'], [1.5, 1.12, 1.12, 1, 'easeOutBack'], [2.6, 0.94, 0.94, 1, 'easeInOutSine'], [L, 1, 1, 1, 'easeInOutSine']) },
        ...both({ right_lash: { rotation: wave(L, [0.5, 0, 0.8], { turns: 2 }) }, right_lash_low: { rotation: wave(L, [-0.5, 0, -0.8], { turns: 2 }) } }),
        back_lash: { rotation: keys([0, 0, 0, 0], [2.1, 0, 0, 0], [2.24, -16, 9, 0, 'easeOutQuad'], [2.4, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) }, back_lash_low: { rotation: keys([0, 0, 0, 0], [2.1, 0, 0, 0], [2.24, 18, 0, 0, 'easeOutQuad'], [2.4, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
    });
}
{ // Llega hecho un capullo, rebota, abre las pestañas de golpe, se pone de pie y abre el ojo de par en par
    const L = 0.6, shut = (x, y, z, t) => keys([0, x, y, z], [t, x, y, z], [t + 0.12, 0, 0, 0, 'easeOutBack'], [L, 0, 0, 0]);
    add('born', L, false, {
        root: { scale: keys([0, 0.8, 0.8, 0.8], [0.08, 1.15, 0.8, 1.15, 'easeOutQuad'], [0.2, 1, 1, 1, 'easeOutBack'], [L, 1, 1, 1]) },
        body: { position: keys([0, 0, -5, 0], [0.1, 0, -6, 0, 'easeOutQuad'], [0.3, 0, 1.4, 0, 'easeOutQuad'], [0.42, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]), rotation: keys([0, -40, 0, 0], [0.24, 8, 0, 0, 'easeOutQuad'], [0.4, 0, 0, 0, 'easeInOutSine'], [L, 0, 0, 0]) },
        ...both({ right_lash: { rotation: shut(0, 0, -78, 0.08) }, right_lash_low: { rotation: shut(0, 0, -112, 0.11) } }), back_lash: { rotation: shut(-74, 0, 0, 0.14) }, back_lash_low: { rotation: shut(-118, 0, 0, 0.17) },
        lid_top: { rotation: keys([0, 0, 0, 0], [0.32, 0, 0, 0], [0.39, 80, 0, 0, 'easeOutQuad'], [0.52, 62, 0, 0, 'easeInOutSine'], [L, 62, 0, 0]) }, lid_low: { rotation: keys([0, 0, 0, 0], [0.32, 0, 0, 0], [0.39, -64, 0, 0, 'easeOutQuad'], [0.52, -46, 0, 0, 'easeInOutSine'], [L, -46, 0, 0]) },
        iris: { scale: keys([0, 0.5, 0.5, 1], [0.36, 0.5, 0.5, 1], [0.46, 1.2, 1.2, 1, 'easeOutBack'], [L, 1, 1, 1, 'easeInOutSine']) },
    });
}
{ // Se cierra, recoge las pestañas y se va hacia arriba: no pesa
    const L = 0.4, fold = (x, y, z, t) => keys([0, 0, 0, 0], [t, 0, 0, 0], [t + 0.13, x, y, z, 'easeInQuad'], [L, x, y, z]);
    add('gone', L, false, {
        root: { scale: keys([0, 1, 1, 1], [0.24, 1, 1, 1], [L, 0.02, 0.02, 0.02, 'easeInQuad']), position: keys([0, 0, 0, 0], [0.14, 0, 0, 0], [L, 0, 14, 0, 'easeInQuad']), rotation: keys([0, 0, 0, 0], [0.16, 0, 0, 0], [L, 0, 200, 0, 'easeInQuad']) },
        ...both({ right_lash: { rotation: fold(0, 0, -78, 0.05) }, right_lash_low: { rotation: fold(0, 0, -112, 0.08) } }), back_lash: { rotation: fold(-74, 0, 0, 0.07) }, back_lash_low: { rotation: fold(-118, 0, 0, 0.10) },
        lid_top: { rotation: keys([0, 62, 0, 0], [0.08, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) }, lid_low: { rotation: keys([0, -46, 0, 0], [0.08, 0, 0, 0, 'easeInQuad'], [L, 0, 0, 0]) },
    });
}
m.save(process.argv[2]);
