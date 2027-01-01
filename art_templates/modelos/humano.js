// El cuerpo de personajes y jefes. Los siete huesos son los de nen_npc, con su nombre y su sitio, y las animaciones salen de su archivo: si allí
// se cambia una, aquí también. Lo propio de cada uno (capa, cola, pelo) va en huesos aparte, colgados de estos.
//
//     const h = require('./humano');
//     h.bones(m); h.body(m);            ← el cuerpo liso; se quita o se viste
//     h.animate(m);                     ← las veintitrés de nen_npc, más phase2 y death para los jefes
//
// Aquí la derecha es +x. Los brazos y las piernas cuelgan: +x los lleva hacia delante; en el brazo derecho, +z lo abre hacia fuera.
'use strict';
const path = require('path');
const leer = require('./leer');
const { both, keys } = require('./gestos');
const NPC = path.join(__dirname, '../../src/main/resources/assets/myhunterxh/animations/entity/nen_npc.animation.json');

const bones = m => {
    m.bone('root', null, [0, 0, 0]);
    m.bone('body', 'root', [0, 12, 0]);
    m.bone('head', 'body', [0, 24, 0]);
    for (const [s, k] of [['right', 1], ['left', -1]]) m.bone(s + '_arm', 'body', [5 * k, 22, 0]);
    for (const [s, k] of [['right', 1], ['left', -1]]) m.bone(s + '_leg', 'root', [2 * k, 12, 0]);
};

// Cuerpo y ropa: la segunda capa va un cuarto de píxel por fuera, y medio en la cabeza.
const body = (m, { clothes = true } = {}) => {
    const part = (bone, from, size, mat, i) => {
        m.box(bone, bone, from, size, mat);
        if (clothes) m.box(bone, bone + '_ropa', from, size, mat, { i, opt: { shade: 0.1 } });
    };
    part('head', [-4, 24, -4], [8, 8, 8], 'face', 0.5);
    part('body', [-4, 12, -2], [8, 12, 4], 'fur', 0.25);
    for (const [s, k] of [['right', 0], ['left', 1]]) {
        part(s + '_arm', [4 - 12 * k, 12, -2], [4, 12, 4], 'fur', 0.25);
        part(s + '_leg', [-4 * k, 0, -2], [4, 12, 4], 'fur', 0.25);
    }
};

// k: cuántas veces más grande está hecho que nen_npc (2 si son 32 px por bloque). Los giros valen igual; lo que se desplaza, no
const animate = (m, { boss = true, k: big = 1 } = {}) => {
    const npc = leer.animations(NPC);
    if (big !== 1) for (const a of Object.values(npc)) for (const b in a.tracks) if (a.tracks[b].position) a.tracks[b].position = a.tracks[b].position.map(([t, v, e]) => [t, v.map(x => x * big), e]);
    for (const [name, a] of Object.entries(npc)) m.animations[name] = { length: a.length, loop: a.loop || (a.hold ? 'hold' : false), bones: a.tracks };
    if (!boss) return;
    const down = (bone, channel) => npc.kneel.tracks[bone][channel][0][1];
    // Cambio de fase: se encoge, aguanta y revienta. Quien pelea con él tiene medio segundo para apartarse.
    const F = 1.6, OUT = 0.62;
    m.animations.phase2 = { length: F, loop: false, bones: {
        root: { position: keys([0, 0, 0, 0], [0.4, 0, -2, 0, 'easeInOutSine'], [0.52, 0, -2.2, 0], [OUT, 0, 1.4, 0, 'easeOutBack'], [0.8, 0, 0, 0, 'easeInQuad'], [F, 0, 0, 0]) },
        body: { rotation: keys([0, 0, 0, 0], [0.4, -26, 0, 0, 'easeInOutSine'], [0.52, -28, 0, 0], [OUT, 14, 0, 0, 'easeOutBack'], [1.2, 11, 0, 0], [F, 0, 0, 0, 'easeInOutSine']) },
        head: { rotation: keys([0, 0, 0, 0], [0.4, -30, 0, 0, 'easeInOutSine'], [OUT + 0.04, 26, 0, 0, 'easeOutBack'], [0.8, 22, 4, 0], [0.95, 24, -4, 0], [1.2, 20, 0, 0], [F, 0, 0, 0, 'easeInOutSine']) },
        ...both({
            right_arm: { rotation: keys([0, 0, 0, 0], [0.4, 64, 34, -8, 'easeInOutSine'], [0.52, 68, 38, -8], [OUT, -26, 0, 74, 'easeOutBack'], [1.2, -20, 0, 64], [F, 0, 0, 0, 'easeInOutSine']) },
            right_leg: { rotation: keys([0, 0, 0, 0], [0.4, 10, 0, 4, 'easeInOutSine'], [OUT, -4, 0, 10, 'easeOutBack'], [1.2, -3, 0, 9], [F, 0, 0, 0, 'easeInOutSine']) },
        }),
    } };
    // Vencido: se tambalea, cae de rodillas y se queda ahí. Nadie con nombre muere en esta historia: respira, pero ya no pelea.
    const E = 2.4, KNEES = 1.15, pose = (b, t, ...more) => ({ rotation: keys([0, 0, 0, 0], ...more, [KNEES, ...down(b, 'rotation'), 'easeInQuad'], [E, ...down(b, 'rotation')]) });
    m.animations.death = { length: E, loop: 'hold', bones: {
        root: { position: keys([0, 0, 0, 0], [0.3, 0, 0, 2.5, 'easeOutQuad'], [0.8, 0, 0, 1.5, 'easeInOutSine'], [KNEES, ...down('root', 'position'), 'easeInQuad'], [KNEES + 0.1, ...down('root', 'position').map((v, i) => i === 1 ? v + 0.5 : v)], [KNEES + 0.2, ...down('root', 'position')], [E, ...down('root', 'position')]) },
        body: { rotation: keys([0, 0, 0, 0], [0.3, 16, 0, 5, 'easeOutQuad'], [0.8, 4, 0, -4, 'easeInOutSine'], [KNEES, -6, 0, 0, 'easeInQuad'], [KNEES + 0.6, -30, 0, 3, 'easeInOutSine'], [E, -32, 0, 3]) },
        head: { rotation: keys([0, 0, 0, 0], [0.3, 24, 0, -6, 'easeOutQuad'], [0.8, 6, 0, 8, 'easeInOutSine'], [KNEES, 12, 0, 0, 'easeInQuad'], [KNEES + 0.75, -30, 0, 6, 'easeInOutSine'], [E, -32, 0, 6]) },
        right_arm: { rotation: keys([0, 0, 0, 0], [0.3, 40, 0, 24, 'easeOutQuad'], [0.8, 10, 0, 6, 'easeInOutSine'], [KNEES + 0.15, 22, 0, 10, 'easeInQuad'], [KNEES + 0.7, 32, 0, 3, 'easeInOutSine'], [E, 32, 0, 3]) },
        left_arm: { rotation: keys([0, 0, 0, 0], [0.3, 26, 0, -30, 'easeOutQuad'], [0.8, 6, 0, -8, 'easeInOutSine'], [KNEES + 0.15, 18, 0, -10, 'easeInQuad'], [KNEES + 0.75, 32, 0, -3, 'easeInOutSine'], [E, 32, 0, -3]) },
        right_leg: pose('right_leg', KNEES, [0.3, -16, 0, 0, 'easeOutQuad'], [0.8, 6, 0, 0, 'easeInOutSine']),
        left_leg: pose('left_leg', KNEES, [0.3, 14, 0, 0, 'easeOutQuad'], [0.8, -10, 0, 0, 'easeInOutSine']),
    } };
};

module.exports = { bones, body, animate };
