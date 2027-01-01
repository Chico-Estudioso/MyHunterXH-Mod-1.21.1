// node hondo.js <id> <anim> : lo más hondo que baja cada hueso
const { Model } = require('./taller'), d = require('./donde'), { matrix } = require('./serpiente');
let m; Model.prototype.save = function () { m = this; }; const say = console.log; console.log = () => {}; require('./' + process.argv[2]); console.log = say;
const a = m.animations[process.argv[3]], low = {}, top = {};
for (let t = 0; t <= a.length + 1e-6; t += 0.05) for (const c of m.cubes) {
    const f = d.frame(m, a.bones, t, c.bone), size = [0, 1, 2].map(k => Math.hypot(f.m[0][k], f.m[1][k], f.m[2][k])); if (Math.min(...size) < 0.02) continue;
    const r = matrix(c.rot || [0, 0, 0]), o = c.origin || c.from.map((v, k) => v + c.size[k] / 2);
    for (let q = 0; q < 8; q++) { const y = d.out(f, d.go(r, c.from.map((v, k) => v + ((q >> k) & 1) * c.size[k] - o[k])).map((v, k) => v + o[k]))[1]; if (!top[c.bone] || y > top[c.bone][0]) top[c.bone] = [y, t]; if (!low[c.bone] || y < low[c.bone][0]) low[c.bone] = [y, t]; }
}
for (const [b, [y, t]] of Object.entries(low).sort((x, z) => x[1][0] - z[1][0]).slice(0, 9)) say(b.padEnd(18), y.toFixed(1), t.toFixed(2));

say('   arriba: ' + Object.entries(top).sort((x, z) => z[1][0] - x[1][0]).slice(0, 4).map(([b, [y, t]]) => `${b} ${y.toFixed(1)} (${t.toFixed(2)})`).join(', '));
