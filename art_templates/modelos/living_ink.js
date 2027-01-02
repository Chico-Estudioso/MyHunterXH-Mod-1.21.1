// Las piezas de la Tinta viva: trozos de brochazo para tender por un camino (van hacia -z y miden 10), la punta seca de la brocha, las gotas, las lenguas de la salpicadura y el hilo con el que se corre.
'use strict';
const { Model } = require('./taller'), T = require('./tinta');
const m = new Model('living_ink', [96, 64]);
m.paint = T.PAINT;
const { S, stroke, blob } = T.of(m);
m.bone('root', null, [0, 0, 0]);
const at = (bone, x, build) => { m.bone(bone, 'root', [x, 16, 0]); build((y, z) => [x, 16 + y, z]); };
// Dos trozos distintos: la tinta nunca cae igual. El de en medio, cargado; por arriba y por abajo, las cerdas que iban sueltas
at('trazo_1', -40, p => { stroke('trazo_1', 'lomo_a', p(0, -5), p(0, 5), 2, 9, {}); stroke('trazo_1', 'alta_a', p(5, -5), p(5, 5), 1, 2, { paint: 'wash', shade: -0.40 }); stroke('trazo_1', 'baja_a', p(-5.5, -5), p(-5.5, 5), 1, 2, { shade: 0.12 }); });
at('trazo_2', -30, p => { stroke('trazo_2', 'lomo_b', p(0, -5), p(0, 5), 2, 9, { shade: 0.03 }); stroke('trazo_2', 'alta_b', p(5, -5), p(5, 5), 1, 1, { paint: 'wash', shade: -0.30 }); stroke('trazo_2', 'baja_b', p(-5.5, -5), p(-5.5, 5), 1, 2, { paint: 'wash', shade: -0.30 }); });
// Donde se levanta la brocha: cerdas sueltas, de distinto largo
at('cola', -18, p => { stroke('cola', 'cerdas', p(0, 8), p(0, -8), 2, 9, { dry: 1, from: 0.05 }); stroke('cola', 'cerdas_altas', p(5, 8), p(6.4, -5), 1, 3, { dry: 1, from: 0.1, paint: 'wash', shade: -0.2 }); stroke('cola', 'cerdas_bajas', p(-5, 8), p(-7, -7), 1, 3, { dry: 1, from: 0, paint: 'wash', shade: -0.1 }); });
// El principio: la brocha se apoya y hace panza
at('panza', -6, p => { blob('panza', 'mancha', p(-0.4, 0), [3, 7, 6], { paint: 'ink', flow: 'y' }); blob('panza', 'mancha_b', p(0.6, 1.6), [2, 5, 9], { paint: 'ink', shade: 0.05, flow: 'z' }); });
at('raya', 4, p => { stroke('raya', 'raya_a', p(0, 8), p(0, -8), 2, 4, { dry: 1, from: 0.2 }); });
at('gota_1', 14, p => blob('gota_1', 'gota_a', p(0, 0), [3, 3, 5], { paint: 'ink' }));
at('gota_2', 20, p => blob('gota_2', 'gota_b', p(0, 0), [2, 2, 4], { paint: 'ink', shade: 0.06 }));
at('gota_3', 26, p => blob('gota_3', 'gota_c', p(0, 0), [2, 2, 2], { paint: 'wash', shade: -0.3 }));
// Una lengua de la corona: ancha abajo, doblada hacia fuera, con su gota en la punta
at('lengua', 36, p => { blob('lengua', 'pie', p(1.5, 0), [4, 4, 2], { paint: 'ink', flow: 'y' }); blob('lengua', 'medio', p(5, -0.9), [3, 5, 1], { paint: 'ink', shade: 0.08, flow: 'y', r: [24, 0, 0] }); blob('lengua', 'alto', p(8.6, -2.5), [2, 4, 1], { paint: 'ink', shade: 0.16, flow: 'y', r: [30, 0, 0] }); blob('lengua', 'punta', p(11.2, -4.2), [2, 2, 2], { paint: 'wash', shade: -0.34, flow: 'y', r: [34, 0, 0] }); });
at('hilo', 46, p => { stroke('hilo', 'hilo_a', p(0, 6), p(0, -6), 1, 1, { paint: 'wash', shade: -0.25 }); });
m.pack([/./]);
m.save(process.argv[2]);
