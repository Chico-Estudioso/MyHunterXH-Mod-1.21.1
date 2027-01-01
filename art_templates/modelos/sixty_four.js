// El círculo de los Sesenta y cuatro golpes, partido en ocho: un gajo son tres losas de dentro afuera, cada una con el canto de fuera encendido, y encima las rayas de su signo, enteras o partidas.
// Va hacia -z desde el centro. Cada losa es un hueso con el pivote en su borde de dentro: el dibujo las tiende en el suelo y, al final, las levanta como los pétalos de una flor.
'use strict';
const { Model } = require('./taller');
const m = new Model('sixty_four', [128, 128]), slab = require('./losas')(m, [0, 0, 0], 'aura'), G = { mat: 'core', glow: 1 };
m.bone('root', null, [0, 0, 0]);
const T = 2 * Math.tan(Math.PI / 8);
[[4, 16], [16, 28], [28, 40]].forEach(([a, b], n) => {
    const l = b - a, rows = 3;
    slab('losa_' + (n + 1), [0, 0, -a], [0, 0, 0], ...Array.from({ length: rows }, (_, k) => { const d = a + l * (k + 0.5) / rows; return [[0, 0, -(d - a)], [Math.max(2, d * T - 2), 1, l / rows], null, { shade: -0.24 + 0.05 * k }]; }),
        [[-(a + l / 2) * T / 2 + 1.0, 0.3, -l / 2], [1, 1, l + 1], [0, 22.5, 0], { shade: 0.10 }], [[(a + l / 2) * T / 2 - 1.0, 0.3, -l / 2], [1, 1, l + 1], [0, -22.5, 0], { shade: 0.10 }]);
    slab('canto_' + (n + 1), [0, 0, -a], [0, 0, 0], [[0, 0, -l + 0.6], [b * T - 2, 3, 1], null, G], [[-(b * T - 2) / 2, 0.3, -l + 0.6], [2, 4, 2], [0, 45, 0], G], [[(b * T - 2) / 2, 0.3, -l + 0.6], [2, 4, 2], [0, 45, 0], G]);
    const w = [5, 11, 17][n];
    slab('entera_' + (n + 1), [0, 0, -a], [0, 0, 0], [[0, 0, -l * 0.46], [w, 3, 3], null, G]);
    slab('partida_' + (n + 1), [0, 0, -a], [0, 0, 0], [[-w * 0.31, 0, -l * 0.46], [Math.ceil(w * 0.36), 3, 3], null, G], [[w * 0.31, 0, -l * 0.46], [Math.ceil(w * 0.36), 3, 3], null, G]);
});
// La punta de la flor: al cerrarse ocupa el sitio de la losa de fuera, que se ensancha hacia donde no toca.
slab('punta', [0, 0, -28], [0, 0, 0], [[0, 0, -1.8], [9, 1, 4], null, { shade: 0 }], [[0, 0.1, -5.2], [7, 1, 4], null, { shade: 0.06 }], [[0, 0.2, -8.6], [5, 1, 4], null, { shade: 0.12 }], [[0, 0.3, -11.8], [3, 1, 3], null, { shade: 0.18 }], [[0, 0, -6], [1, 3, 11], null, G], [[0, 0.2, -14], [2, 3, 3], [0, 45, 0], G]);
m.pack([/./]);
m.save(process.argv[2]);
