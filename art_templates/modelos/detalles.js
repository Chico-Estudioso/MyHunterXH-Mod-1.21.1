// Detalles sueltos para la gente sencilla, los que valen para más de uno. Sus dibujos salen de pieles/serie.py o de la piel de cada cual.
//
//     const K = require('./sencillo')('killua_body', {…}), D = require('./detalles')(K);
//     D.zapatilla({ ancho: 5, largo: 8 })                 ← suela, cuerpo, puntera y lengüeta. right_suela, right_zapa, right_puntera, right_lengueta
//     D.gafas({ y: 24, w: 3, h: 2 })                      ← montura fina, sin cristal: gafa_*. Con cristal: true, también cristal_*
//     D.cadena('cadena_a', 'right_arm', [7, 12, -1], 3)   ← eslabones que cuelgan con peso; el último hueso es cadena_a_3
//     D.faldon({ alto: 4, vuelo: 7 })                     ← media falda en cada pierna: se abre al andar sin que la pierna la atraviese
//     D.kimono({ largo: [5, 6] })                         ← el kimono entero: cuello cruzado, faja con su cuerda y su lazo, falda hasta los pies y mangas que cuelgan. Cada cosa, también suelta: D.cruce, D.faja, D.falda, D.mangas.
//                                                           cadera, right_frente_1…, right_lado_1…, detras_1…, right_manga, right_bolsa_1…, right_solapa, cuello, faja, faja_cuerda, faja_lazo
//     D.kunais('k_faja', 'body', [0, 18, -3.4], 4)        ← una fila de kunais en su correa: k_faja y k_faja_correa. turn: en un costado. Y D.kunai('k_mano', 'right_arm', [6, 12, -1]), uno entero, para la mano
//     D.sandalia()                                        ← calcetín blanco y suela: right_suela, right_tabi
//     D.bota({ alto: 6, vuelta: 1 })                      ← right_suela, right_empeine, right_cana y, si la lleva, right_vuelta. Con alto: 2, un zapato
//     D.aro('right_arm', 'puno', 13, 2)                   ← algo que rodea un brazo o una pierna (un puño, una venda, un guante, media manga), en los dos lados. solo: true, en uno
//     D.cinturon({ hebilla: [3, 3] })                     ← cinturon y hebilla
//     D.solapas({ alto: 7 })                              ← las de una chaqueta, abiertas en uve: right_lapela. Y D.corbata({ largo: 5 }): corbata_nudo, corbata, corbata_punta
//     D.cola({ largo: [5, 5, 3] })                        ← los dos faldones de atrás de un frac: right_cola_1…
//     D.capa({ ancho: [11, 13, 15], largo: [6, 7, 6] })   ← capa_1… y lo que tapa los hombros: capa_hombros, capa_cuello
//     D.capucha({ pico: 2 })                              ← capucha_*: arriba, atras, pico_1…, right_capucha_lado, right_capucha_esquina
//     D.empuna('right_arm', [['mango', [-0.5, -8, -0.5], [1, 16, 1]]], { r: [-30, 0, 0] }) ← algo en la mano, hecho de piezas: una pala, un bastón, una flauta
//                                                           con derecho: true se mide como se ve con el brazo en su postura, y no hay que calcular ningún giro
//     D.abanico('right_arm')   D.katana('right_arm')   D.vaina()   ← abanico_1…7; katana_mango, katana_guarda, katana_hoja, katana_punta; vaina, vaina_boca
//     D.lacito('lazo', 'head', [5, 29, -1], { gira: 90 })  ← lazo_a, lazo_b, lazo_c, lazo_d y lazo_nudo
//     D.llama('fuego_a', 'head', [0, 32, 0], [4, 2], [4, 3]) ← una llama de dos tramos: fuego_a_1, fuego_a_2
//     D.rayo('right_rayo_1', [3, 31, 0], [0, 0, -50])     ← un mechón en zigzag, como un relámpago: right_rayo_1_1…5; con chico: true, hasta 4
//     D.boina({ lado: 1 })                                ← boina_banda, boina_plato, boina_alto y boina_cae, caída hacia su derecha
//     D.cuernos()                                         ← right_cuerno_1…5, de la raíz a la punta
//     D.campana([[11, 3, 8], [15, 3, 12], …])             ← falda de gala: campana_1… y la enagua de delante, enagua_1…
//     D.corona('piel', 'body', [0, 23, 0], [6, 4], 12)    ← bolitas en redondo: el cuello o el puño de piel, un volante
//     D.casco({ frente: 2, lados: 4, atras: 7 })          ← el pelo de base, pegado a la cabeza: pelo_alto, pelo_atras, pelo_frente, right_pelo_sien. Encima van los mechones (spike)
//     D.rizos('rizo', [[x, y, z, tamaño], …])             ← bolas de pelo sueltas; con right_, a los dos lados
//     D.mano('right_arm', { abierta: 20 })                ← la palma y los dedos: right_palma, right_dedo_1…4, right_pulgar. hueso: otro del que cuelgue
//     D.tramo('luna', 'rama_1', [0, 20, 0], [4, 26, -2], [2, 2]) ← una pieza de un punto a otro: patas de insecto, antenas, ramas
'use strict';
const FINO = -0.35; // un píxel de textura, pero tres décimas de gordo
// Giros encadenados: matriz de [x, y, z] en grados (primero x, luego y, luego z), producto, del revés y vuelta a grados
const RAD = Math.PI / 180, por = (A, B) => A.map(r => B[0].map((_, j) => r.reduce((s, v, k) => s + v * B[k][j], 0))), vuelta = A => A[0].map((_, j) => A.map(r => r[j]));
const matriz = ([x, y, z]) => {
    const [a, b, c] = [x, y, z].map(v => v * RAD), R = (i, j, t) => [0, 1, 2].map(p => [0, 1, 2].map(q => p === q ? (p === i || p === j ? Math.cos(t) : 1) : p === i && q === j ? -Math.sin(t) : p === j && q === i ? Math.sin(t) : 0));
    return por(R(0, 1, c), por(R(2, 0, b), R(1, 2, a)));
};
const grados = M => [Math.atan2(M[2][1], M[2][2]), -Math.asin(Math.max(-1, Math.min(1, M[2][0]))), Math.atan2(M[1][0], M[0][0])].map(v => Math.round(v / RAD * 100) / 100);

module.exports = ({ m, T, pair, cloth, stance, size: { LEG, TW, TD, NECK } }) => {
    const zapatilla = ({ ancho = 5, largo = 8, alto = 3, atras = 2.8, lengueta = true, solo = false } = {}) => { // solo: nada más la derecha
        const z = atras - largo, o = { o: [2, 0, 0], i: 0.05 }, pon = solo ? (...a) => m.box(...a) : pair;
        pon('right_leg', 'right_suela', [-0.2, 0, z], [ancho, 1, largo], 'piel', { ...o, i: 0.2 });
        pon('right_leg', 'right_zapa', [-0.2, 1, atras - 5], [ancho, alto, 5], 'piel', { ...o, i: 0.12 });
        pon('right_leg', 'right_puntera', [-0.2, 1, z], [ancho, 2, largo - 5], 'piel', o);
        if (lengueta) pon('right_leg', 'right_lengueta', [0.3, alto - 0.4, atras - 6.1], [4, 3, 1], 'piel', { r: [14, 0, 0], o: [2, alto - 0.4, atras - 5.6] });
    };
    const gafas = ({ y, z = -4.9, w = 3, h = 2, hueco = 1, cristal = false, patilla = 6 }) => {
        const x = hueco / 2;
        if (cristal) pair('head', 'right_cristal', [x, y, z + 0.1], [w, h, 1], 'piel', { i: -0.1 });
        for (const [n, v] of [['arriba', y + h - 0.5], ['abajo', y - 0.5]]) pair('head', 'right_gafa_' + n, [x - 0.5, v, z], [w + 1, 1, 1], 'piel', { i: FINO });
        for (const [n, u] of [['dentro', x - 0.5], ['fuera', x + w - 0.5]]) pair('head', 'right_gafa_' + n, [u, y - 0.5, z], [1, h + 1, 1], 'piel', { i: FINO });
        m.box('head', 'gafa_puente', [-1, y + h - 1, z], [2, 1, 1], 'piel', { i: FINO });
        pair('head', 'right_gafa_bisagra', [x + w - 0.3, y + h - 1, z], [2, 1, 1], 'piel', { i: FINO });
        pair('head', 'right_gafa_patilla', [4.1, y + h - 1, z], [1, 1, patilla], 'piel', { i: FINO });
    };
    const cadena = (name, parent, [x, y, z], n, { largo = 3, punta = null, gota = 0, ...more } = {}) => { // gota: lo que se hincha la punta
        const names = [];
        for (let i = 0; i < n; i++) {
            const b = `${name}_${i + 1}`;
            m.bone(b, names[i - 1] || parent, [x, y - i * largo, z]);
            m.box(b, b, [x - 0.5, y - (i + 1) * largo - 0.3, z - 0.5], [1, largo + 1, 1], 'piel', { i: -0.2 });
            names.push(b);
        }
        if (punta) m.box(names[n - 1], name + '_punta', [x - punta[0] / 2, y - n * largo - punta[1] + 0.4, z - punta[2] / 2], punta, 'piel', { i: gota });
        T.hang(names, { tip: [x, y - n * largo, z], soft: 0.7, weight: 220, air: 9, wind: 3, ...more });
    };
    const faldon = ({ y, alto = 4, vuelo = 7, ancho = 5, i = 0.2 }) => pair('right_leg', 'right_faldon', [-0.1, y - alto, -vuelo / 2], [ancho, alto, vuelo], 'piel', { i });
    // ── El kimono ──
    const LADOS = [['right', 1], ['left', -1]], lado = ([x, y, z], k) => [x * k, y, z];
    // La solapa izquierda, por encima de la derecha: al revés se viste a los muertos
    const cruce = ({ alto = 6, ancho = 2, gira = 26 } = {}) => {
        const z = -TD / 2 - 0.75;
        m.box('body', 'right_solapa', [0.9, NECK - alto + 0.3, z], [ancho, alto, 1], 'piel', { r: [0, 0, -gira], o: [1 + ancho / 2, NECK, z], i: -0.1 });
        m.box('body', 'left_solapa', [-0.9 - ancho, NECK - alto - 0.7, z - 0.25], [ancho, alto + 1, 1], 'piel', { r: [0, 0, gira], o: [-1 - ancho / 2, NECK, z], i: -0.1 });
        m.box('body', 'cuello', [-3, NECK - 1.4, TD / 2 - 1.6], [6, 2, 2], 'piel', { i: 0.2 });
    };
    const faja = ({ y = LEG + 1, alto = 5, cuerda = 2, lazo = [7, 5, 2] } = {}) => {
        m.box('body', 'faja', [-TW / 2 - 0.5, y, -TD / 2 - 1], [TW + 1, alto, TD + 2], 'piel', { i: 0.15 });
        if (cuerda) m.box('body', 'faja_cuerda', [-TW / 2 - 0.5, y + cuerda, -TD / 2 - 1], [TW + 1, 1, TD + 2], 'piel', { i: 0.4 });
        if (lazo) m.box('body', 'faja_lazo', [-lazo[0] / 2, y + alto / 2 - lazo[1] / 2, TD / 2 + 0.9], lazo, 'piel');
    };
    // Cinco paños que se abren hacia abajo. Delante van dos, para que cada pierna empuje el suyo, y el izquierdo monta encima
    // vuelo: lo que se ensancha de más por abajo, si se abre mucho. delante: false, un abrigo abierto; hueco, lo que se separan los dos de delante. cadera: false, sin la caja que tapa la ingle
    const falda = ({ y = LEG + 1.4, largo = [5, 6], abre = 11, abre_lado = 7, soft = 0.5, delante = true, hueco = 0, cadera = true, vuelo = 0, pega = 0, ...more } = {}) => { // pega: lo que se arrima al cuerpo, si al moverse se le ve el hueco
        const n = largo.length, w = (a, b) => largo.map((_, i) => Math.round(a + (b - a) * i / (n - 1 || 1))), o = { soft, wind: 5, air: 9, ...more };
        if (cadera) m.box('body', 'cadera', [-TW / 2 - 0.5, LEG - 4, -TD / 2 - 0.5], [TW + 1, 5, TD + 1], 'piel', { i: -0.05 });
        for (const [s, k] of LADOS) {
            if (delante) cloth(s + '_frente', 'body', [k * (TW / 4 + 0.6 + hueco), y, -TD / 2 - (k > 0 ? 0.75 : 1) + pega], w(TW / 2 + 2 - hueco, TW / 2 + 3 - hueco + vuelo / 2), largo, { tilt: [abre, 0, 0], ...o });
            cloth(s + '_lado', 'body', [k * (TW / 2 + 0.5), y, 0], w(TD + 2, TD + 5 + vuelo), largo, { turn: true, tilt: [0, 0, k * abre_lado], ...o });
        }
        cloth('detras', 'body', [0, y, TD / 2 + 0.8 - pega], w(TW + 2, TW + 4 + vuelo), largo, { tilt: [-abre, 0, 0], ...o });
    };
    // La manga ancha y, por debajo, la bolsa que cuelga por detrás de la mano. Al levantar el brazo, cae sola
    const mangas = ({ y = NECK - 9.6, alto = 5, ancho = 6, bolsa = [4, 3], deep = 3, ...more } = {}) => {
        pair('right_arm', 'right_manga', [TW / 2 - 0.4, y, -ancho / 2], [5, alto, ancho], 'piel');
        for (const [s, k] of LADOS) cloth(s + '_bolsa', s + '_arm', lado([TW / 2 + 2.9, y + 1.4, 1.6], k), bolsa.map((_, i) => ancho - 2 - i), bolsa, { turn: true, deep, soft: 0.6, wind: 6, ...more });
    };
    const kimono = ({ largo, abre, manga = {}, ...o } = {}) => { cruce(o.cruce); faja(o.faja); falda({ ...(largo && { largo }), ...(abre && { abre }), ...o.falda }); mangas(manga); };

    // Una fila de n kunais, dibujados en una lámina gorda, y la correa que los sujeta. paso: lo que va de uno a otro. r y o, si van en algo inclinado
    const kunais = (name, bone, [x, y, z], n, { turn = false, paso = 2, r, o } = {}) => {
        const w = Math.ceil(paso * n), s = turn ? [1, 6, w] : [w, 6, 1], c = turn ? [1, 1, w] : [w, 1, 1], put = (v, h) => turn ? [x - 0.5, h, z - w / 2] : [x - w / 2, h, z - 0.5], at = { r, o };
        m.box(bone, name, put(0, y - 6), s, 'piel', { i: -0.25, ...at });
        m.box(bone, name + '_correa', put(0, y - 3.4), c, 'piel', { i: 0.15, ...at });
    };
    // Uno entero, colgando del dedo por la anilla
    const kunai = (name, bone, [x, y, z]) => {
        m.box(bone, name + '_anilla', [x - 1, y - 2, z - 0.5], [2, 2, 1], 'piel', { i: -0.1 });
        m.box(bone, name + '_mango', [x - 0.5, y - 4.4, z - 0.5], [1, 3, 1], 'piel', { i: 0.05 });
        m.box(bone, name + '_hoja', [x - 1, y - 7.2, z - 0.5], [2, 3, 1], 'piel', { i: -0.05 });
        m.box(bone, name + '_punta', [x - 0.5, y - 9, z - 0.5], [1, 2, 1], 'piel', { i: -0.1 });
    };
    const sandalia = () => {
        pair('right_leg', 'right_suela', [0, 0, -3.3], [4, 1, 6], 'piel', { i: 0.2, o: [2, 0, 0] });
        pair('right_leg', 'right_tabi', [0, 1, -3], [4, 2, 5], 'piel', { i: 0.1, o: [2, 0, 0] });
    };
    // ── Ropa de calle ──
    const bota = ({ alto = 6, empeine = 2, largo = 7, atras = 2.7, ancho = 5, suela = 1, vuelta = 0, x = 0.1 } = {}) => {
        const z = atras - largo, o = { o: [2, 0, 0] };
        pair('right_leg', 'right_suela', [x, 0, z - 0.1], [ancho, suela, largo], 'piel', { ...o, i: 0.25 });
        pair('right_leg', 'right_empeine', [x, suela, z], [ancho, empeine, largo], 'piel', { ...o, i: 0.08 });
        if (alto > empeine) pair('right_leg', 'right_cana', [x, suela + empeine, atras - 5], [ancho, alto - empeine, 5], 'piel', o);
        if (vuelta) pair('right_leg', 'right_vuelta', [x, suela + alto, atras - 5], [ancho, vuelta, 5], 'piel', { ...o, i: 0.3 });
    };
    const aro = (bone, name, y, alto, { i = 0.35, solo = false, grueso = 4 } = {}) => {
        const x = bone.includes('arm') ? TW / 2 : 0, left = bone.startsWith('left_'), s = left ? 'left_' : 'right_', from = [left ? -x - grueso : x, y, -2], size = [grueso, alto, 4];
        if (solo) m.box(bone, s + name, from, size, 'piel', { i }); else pair(bone, s + name, from, size, 'piel', { i });
    };
    const cinturon = ({ y = LEG, alto = 2, hebilla = [3, 3], i = 0.35 } = {}) => {
        m.box('body', 'cinturon', [-TW / 2, y, -TD / 2], [TW, alto, TD], 'piel', { i });
        if (hebilla) m.box('body', 'hebilla', [-hebilla[0] / 2, y + alto / 2 - hebilla[1] / 2, -TD / 2 - 1], [...hebilla, 1], 'piel', { i: -0.15 });
    };
    const solapas = ({ alto = 7, ancho = 2, gira = 15, x = 1.5, i = -0.15 } = {}) => pair('body', 'right_lapela', [x, NECK - alto, -TD / 2 - 0.85], [ancho, alto, 1], 'piel', { r: [0, 0, -gira], o: [x + ancho / 2, NECK, -TD / 2], i });
    const corbata = ({ largo = 5 } = {}) => {
        m.box('body', 'corbata_nudo', [-1, NECK - 2.1, -TD / 2 - 0.95], [2, 2, 1], 'piel', { i: 0.06 });
        m.box('body', 'corbata', [-1, NECK - 2 - largo, -TD / 2 - 0.8], [2, largo, 1], 'piel', { i: -0.15 });
    };
    const cola = ({ y = LEG + 1, largo = [5, 5, 3], ancho = [4, 4, 3], abre = 8, ...more } = {}) => { for (const [s, k] of LADOS) cloth(s + '_cola', 'body', [k * 2.15, y, TD / 2 + 0.7], ancho, largo, { tilt: [-abre, 0, k * 2], soft: 0.55, wind: 6, ...more }); };
    const capa = ({ y = NECK - 0.6, ancho = [11, 13, 15], largo = [6, 7, 6], abre = 9, hombros = 3, cuello = true, z = TD / 2 + 1, ...more } = {}) => {
        cloth('capa', 'body', [0, y, z], ancho, largo, { tilt: [-abre, 0, 0], soft: 0.55, wind: 9, ...more });
        if (hombros) m.box('body', 'capa_hombros', [-TW / 2 - 4.5, NECK - hombros + 0.4, -TD / 2 - 0.6], [TW + 9, hombros, TD + 2], 'piel', { i: 0.1 });
        if (cuello) m.box('body', 'capa_cuello', [-3.5, NECK - 0.8, -3], [7, 2, 6], 'piel', { i: 0.15 });
    };
    const capucha = ({ pico = 2, fondo = 10, baja = 1 } = {}) => {
        const y = NECK, z = -5.3;
        m.box('head', 'capucha_arriba', [-5, y + 8, z], [10, 1, fondo], 'piel', { i: 0.05 });
        pair('head', 'right_capucha_lado', [4.1, y - baja, z], [1, 9 + baja, fondo], 'piel', { i: 0.05 });
        m.box('head', 'capucha_atras', [-4, y - baja, z + fondo - 1], [8, 9 + baja, 1], 'piel', { i: 0.05 });
        pair('head', 'right_capucha_esquina', [2.3, y + 6.2, z + 0.1], [2, 2, 2], 'piel');
        for (let n = 1; n <= pico; n++) m.box('head', 'capucha_pico_' + n, [-5 + 1.5 * n, y + 8 + n, z + 1.2 * n], [10 - 3 * n, 1, fondo - 2 * n], 'piel', { i: 0.05 });
    };
    // Una llama: cuelga hacia arriba, así que se tuerce al andar y nunca está quieta. ancho: el de cada tramo
    const llama = (name, parent, [x, y, z], ancho, largo, { deep = ancho, ...more } = {}) => {
        const names = [];
        largo.forEach((l, i) => {
            const b = `${name}_${i + 1}`;
            m.bone(b, names[i - 1] || parent, [x, y, z]);
            m.box(b, b, [x - ancho[i] / 2, y - 0.6, z - deep[i] / 2], [ancho[i], l + 1, deep[i]], 'piel', { i: -0.06 * i });
            names.push(b); y += l;
        });
        T.hang(names, { tip: [x, y, z], soft: 0.35, weight: -70, air: 12, wind: 42, hit: false, ...more });
    };
    // Un mechón en forma de rayo: cuatro bloques que se van corriendo de lado. Sale de [x, y, z] y apunta hacia donde diga r
    const rayo = (name, [x, y, z], r, { lado = 1, chico = false, parent = 'head' } = {}) => {
        const put = name.startsWith('right_') ? pair : (...a) => m.box(...a), o = { r, o: [x, y, z] };
        (chico ? [[-1.5, -1, 3, 3, 2], [0, 1, 2, 2, 2], [0.6, 2.2, 2, 2, 1], [1.8, 3.4, 1, 2, 1]] : [[-1.5, -1, 3, 4, 3], [0, 2, 3, 2, 2], [0.4, 3.4, 3, 2, 2], [2, 4.6, 2, 2, 1], [3, 6, 1, 2, 1]]).forEach(([u, v, w, h, d], n) => {
            const a = lado > 0 ? u : -u - w;
            put(parent, `${name}_${n + 1}`, [x + a, y + v, z - d / 2], [w, h, d], 'piel', { ...o, i: n % 2 ? 0 : 0.06 });
        });
    };
    // Una boina caída hacia un lado: la banda, el plato y lo que cuelga
    const boina = ({ lado = 1 } = {}) => {
        const y = NECK + 6.2, o = { r: [0, 0, lado * 5], o: [0, y, 0] };
        m.box('head', 'boina_banda', [-4.5, y, -4.6], [9, 1, 9], 'piel', { i: 0.12 });
        m.box('head', 'boina_plato', [lado > 0 ? -4.6 : -6.4, y + 0.9, -5], [11, 2, 10], 'piel', { ...o, i: 0.1 });
        m.box('head', 'boina_alto', [lado > 0 ? -3.6 : -5.4, y + 2.9, -4], [9, 1, 8], 'piel', o);
        m.box('head', 'boina_cae', [lado > 0 ? 4.9 : -6.9, y - 1, -4], [2, 3, 8], 'piel', o);
    };
    // Dos cuernos que salen hacia fuera y suben: right_cuerno_1…5, de la raíz a la punta
    const cuernos = ({ x = 2.6, y = NECK + 6.6, z = -2.6 } = {}) => [[[0, 0, 0], [3, 3, 3], 0], [[1.8, 1.6, 0.3], [3, 3, 2], -18], [[3, 3.8, 0.3], [2, 3, 2], 0], [[2.7, 6.4, 0.6], [2, 2, 1], 12], [[2, 8, 0.6], [1, 2, 1], 26]]
        .forEach(([[a, b, c], size, r], n) => pair('head', 'right_cuerno_' + (n + 1), [x + a, y + b, z + c], size, 'piel', { r: [0, 0, r], o: [x + a + size[0] / 2, y + b + size[1] / 2, z + c + size[2] / 2], i: n % 2 ? 0.05 : 0.1 }));
    // Falda de gala, hasta el suelo: escalones que se ensanchan, cada uno con su hueso, así que se mece entera. pisos: [ancho, alto, fondo] de arriba abajo. Delante, la enagua: enagua_1…
    const campana = (pisos, { y = LEG + 1, enagua = 7, ...more } = {}) => {
        const names = [];
        pisos.forEach(([w, h, d], n) => {
            const b = `campana_${n + 1}`;
            m.bone(b, names[n - 1] || 'body', [0, y, 0]);
            m.box(b, b, [-w / 2, y - h, -d / 2], [w, h, d], 'piel', { i: 0.12 });
            if (enagua) m.box(b, `enagua_${n + 1}`, [-(enagua + n) / 2, y - h, -d / 2 - 0.6], [enagua + n, h, 1], 'piel', { i: 0.05 });
            names.push(b); y -= h;
        });
        T.hang(names, { tip: [0, y, 0], soft: 0.15, weight: 260, air: 3, wind: 2, hit: false, lie: -30, ...more }); // lie: que no choque con el suelo, que ya lo roza
    };
    // Volantes o pelo en el borde de una manga: una corona de bolitas alrededor del brazo o del cuello
    const corona = (name, bone, [x, y, z], radio, n, size = [2, 2, 2], { desde = 0, hasta = 360 } = {}) => {
        for (let k = 0; k < n; k++) {
            const a = (desde + (hasta - desde) * k / (hasta - desde === 360 ? n : n - 1)) * RAD, p = [x + Math.sin(a) * radio[0], y + (k % 2) * 0.5, z - Math.cos(a) * radio[1]].map(v => Math.round(v * 100) / 100);
            m.box(bone, `${name}_${k + 1}`, p.map((v, j) => v - size[j] / 2), size, 'piel', { r: [0, -Math.round(a / RAD), 0], o: p, i: 0.1 * (k % 2) });
        }
    };
    // ── El pelo y las manos ──
    const casco = ({ alto = 2, frente = 2, lados = 4, atras = 7, sien = 5, i = 0 } = {}) => {
        const top = NECK + 8;
        m.box('head', 'pelo_alto', [-4.5, top - 0.8, -4.6], [9, alto, 9], 'piel', { i });
        m.box('head', 'pelo_atras', [-4.5, top - atras, 1.6], [9, atras - 1, 3], 'piel', { i: i + 0.05 });
        if (frente) m.box('head', 'pelo_frente', [-4.5, top - frente, -5], [9, frente, 1], 'piel', { i });
        if (lados) pair('head', 'right_pelo_sien', [3.7, top - lados, -4.6], [1, lados, sien + 2], 'piel', { i: i + 0.02 });
    };
    const rizos = (name, list, parent = 'head') => list.forEach(([x, y, z, s = 3, r = 0], n) => {
        const size = Array.isArray(s) ? s : [s, s, s], from = [x - size[0] / 2, y - size[1] / 2, z - size[2] / 2], o = { r: [0, r, 0], o: [x, y, z] };
        if (name.startsWith('right_')) pair(parent, `${name}_${n + 1}`, from, size, 'piel', o); else m.box(parent, `${name}_${n + 1}`, from, size, 'piel', o);
    });
    // abierta: lo que se separan los dedos, en grados. gira: la palma, hacia delante (90) o hacia el cuerpo (0)
    // lejos: del centro del cuerpo al de la mano; paso y gordo: lo que va de un dedo a otro y lo que se hincha cada uno, para una mano enorme; dobla: los grados que se cierran hacia delante
    const mano = (bone, { abierta = 14, largo = 3, palma = [4, 2, 3], y = NECK - 12, lejos = TW / 2 + 2, paso = 1.06, gordo = 0, dobla = 0, pulgar = true } = {}) => {
        const k = bone.startsWith('left_') ? -1 : 1, s = k > 0 ? 'right_' : 'left_', x = k * lejos, c = [x, y, 0], o = (r = [0, 0, 0]) => ({ r, o: c });
        m.box(bone, s + 'palma', [x - palma[0] / 2, y - palma[1], -palma[2] / 2], palma, 'piel', { ...o(), i: 0.05 });
        for (let n = 0; n < 4; n++) { const u = n - 1.5; m.box(bone, `${s}dedo_${n + 1}`, [x + u * paso - 0.5, y - palma[1] - largo + (n === 0 || n === 3 ? 0.6 : 0), -0.5], [1, largo, 1], 'piel', { r: [dobla, 0, u * abierta / 1.5], o: [x + u * (paso - 0.06), y - palma[1] + 0.4, 0], i: gordo }); }
        if (pulgar) m.box(bone, s + 'pulgar', [x - k * (palma[0] / 2 + 0.2) - 0.5, y - palma[1] - largo + 1.4, -1], [1, largo, 1], 'piel', { r: [dobla, 0, -k * 38], o: [x - k * palma[0] / 2, y - 1, -0.5], i: gordo });
    };
    // Una pieza que va de un punto a otro: la pata de un insecto, una antena, una rama. grueso: [lo ancho, lo hondo]. sobra: lo que se pasa por cada punta, para que los codos no dejen hueco
    const tramo = (bone, name, a, b, grueso, { sobra = 0.3, ...more } = {}) => {
        const d = b.map((v, j) => v - a[j]), L = Math.hypot(...d), l = Math.max(1, Math.round(L + 2 * sobra)), c = a.map((v, j) => Math.round((v + b[j]) * 50) / 100), grado = v => Math.round(v / RAD * 10) / 10;
        m.box(bone, name, [c[0] - grueso[0] / 2, c[1] - l / 2, c[2] - grueso[1] / 2], [grueso[0], l, grueso[1]], 'piel', { r: [grado(Math.asin(d[2] / L)), 0, grado(Math.atan2(-d[0], d[1]))], o: c, ...more });
    };
    // Algo empuñado, hecho de piezas: cada una, con su esquina y su tamaño medidos desde la mano, y su giro propio si lo lleva. r: lo que se gira todo a la vez.
    // derecho: true, lo mide como se ve con el brazo ya puesto en su postura (stance), no como cuelga
    const empuna = (bone, list, { r = [0, 0, 0], derecho = false, x = TW / 2 + 2, y = NECK - 11, z = 0 } = {}) => {
        const o = [bone.startsWith('left_') ? -x : x, y, z], base = derecho ? por(vuelta(matriz(stance[bone] || [0, 0, 0])), matriz(r)) : matriz(r);
        for (const [name, [a, b, c], size, { r: own = [0, 0, 0], ...more } = {}] of list) m.box(bone, name, [o[0] + a, o[1] + b, o[2] + c], size, 'piel', { ...more, r: grados(por(base, matriz(own))), o });
    };
    // Un abanico abierto: n varillas desde la mano. Se pinta con abanico() (pieles/kimono.py)
    const abanico = (bone, { n = 7, largo = 7, abre = 110, ...more } = {}) => empuna(bone, Array.from({ length: n }, (_, i) => [`abanico_${i + 1}`, [-1, 0.6, -0.5 + (i % 2) * 0.12], [2, largo, 1], { r: [0, 0, abre * (0.5 - i / (n - 1))], i: -0.34 }]), { derecho: true, ...more });
    // Una katana: desenvainada, en la mano, con la hoja hacia delante; y la vaina, en la cadera. inclina: cuánto baja la punta
    const katana = (bone, { largo = 14, inclina = 25, ...more } = {}) => empuna(bone, [['katana_mango', [-0.5, -0.5, -2], [1, 1, 5], { i: 0.05 }], ['katana_guarda', [-1, -1, -2.9], [2, 2, 1], { i: 0.1 }], ['katana_hoja', [-0.5, -0.9, -2.6 - largo], [1, 2, largo], { i: -0.28 }], ['katana_punta', [-0.5, -0.4, -3.9 - largo], [1, 1, 2], { i: -0.3 }]], { derecho: true, r: [-inclina, 0, 0], ...more });
    const vaina = ({ x = -TW / 2 - 0.9, y = LEG + 1, z = -1, largo = 13, r = [-58, 0, 0] } = {}) => {
        m.box('body', 'vaina', [x - 0.5, y - largo, z - 0.5], [1, largo, 1], 'piel', { r, o: [x, y, z], i: 0.2 });
        m.box('body', 'vaina_boca', [x - 0.5, y - 0.4, z - 0.5], [1, 1, 1], 'piel', { r, o: [x, y, z], i: 0.35 });
    };
    // Un lazo: dos alas, el nudo y, si los lleva, dos cabos. gira: el lazo entero, mirando a un costado (90) o al frente (0)
    const lacito = (name, bone, [x, y, z], { ala = [3, 3], cabo = 3, gira = 0 } = {}) => {
        const c = Math.round(Math.cos(gira * Math.PI / 180)), put = (n, u, v, [w, h], tilt) => m.box(bone, `${name}_${n}`, c ? [x + u, y + v, z - 0.5] : [x - 0.5, y + v, z + u], c ? [w, h, 1] : [1, h, w], 'piel', { r: c ? [0, 0, tilt] : [-tilt, 0, 0], o: [x, y, z] });
        put('a', 0.3, -ala[1] / 2, ala, 14); put('b', -0.3 - ala[0], -ala[1] / 2, ala, -14);
        if (cabo) { put('c', 0.1, -cabo - 0.6, [1, cabo], 20); put('d', -1.1, -cabo - 0.6, [1, cabo], -20); }
        m.box(bone, name + '_nudo', [x - 0.5, y - 0.5, z - 0.5], [1, 1, 1], 'piel', { i: 0.3 });
    };
    return { empuna, abanico, katana, vaina, lacito, zapatilla, gafas, cadena, faldon, cruce, faja, falda, mangas, kimono, kunais, kunai, sandalia, bota, aro, cinturon, solapas, corbata, cola, capa, capucha, llama, rayo, boina, cuernos, campana, corona, casco, rizos, mano, tramo };
};
