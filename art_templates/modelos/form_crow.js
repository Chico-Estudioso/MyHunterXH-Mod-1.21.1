// La forma de la raza humana: un cuervo seco y curioso. 0,9 bloques de largo y 1,6 de ala a ala. El pájaro está en cuervo.js, para la Bandada también. Hecho al doble.
'use strict';
const { Model } = require('./taller');
const { ramp } = require('./persona');
const m = new Model('form_crow', [128, 96]); m.detail = 1;
m.paint = { scales: ramp('2c2a38'), feather: ramp('34324a'), fur: ramp('2c2a38'), beak: ramp('5a5650'), light: ramp('e8c860'), glow: ramp('e8c860') };
const { wings } = require('./cuervo'), { both } = require('./gestos');
require('./cuervo')(m);
m.mirror();
m.pack([/torso/, /wing/, /./]);
const merge = (...list) => list.reduce((out, bones) => { for (const b in bones) out[b] = { ...out[b], ...bones[b] }; return out; }, {});
const still = (x, y, z) => ({ rotation: [[0, [x, y, z]]] });
m.animations.silueta = { length: 1, loop: true, bones: merge(wings([[0, 0]]), both({ body: still(26, 0, 0), neck: still(-4, 0, 0), head: still(-20, 0, 0), tail: still(-8, 0, 0) })) };
m.animations.silueta_2 = { length: 1, loop: true, bones: merge(wings([[0, 1]]), both({ right_wing: still(0, 6, 16), right_wing_mid: still(0, 4, 4), right_leg: still(-58, 0, 0), right_foot: still(-30, 0, 0) })) };
m.save(process.argv[2]);
