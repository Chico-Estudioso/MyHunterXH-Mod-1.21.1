// Blockbench sin abrirlo: lo mismo que se le pide por dentro, desde la terminal, en un Chrome sin ventana. Para quien no lo tenga instalado.
//     node sin_ventana.js "Taller.load('vesna_joven_body')" "Taller.save('vesna_joven_body')" "Taller.fichas(['vesna_joven_body'])"
// Cada frase es una llamada, con su rato en medio para que carguen las texturas. Lo que se vaya a fotografiar se carga en la misma orden. Escribe lo que devuelve cada una; con HABLA=1, también lo que diga Blockbench.
//
// BLOCKBENCH dice dónde está su código, ya preparado, y el del plugin de GeckoLib. Una vez, y fuera del repositorio:
//     curl -L https://codeload.github.com/JannisX11/blockbench/tar.gz/refs/heads/master | tar xz
//     curl -L https://codeload.github.com/JannisX11/blockbench-plugins/tar.gz/refs/heads/master | tar xz blockbench-plugins-master/plugins/geckolib/geckolib.js
//     cd blockbench-master && npm install --ignore-scripts && node build.js --target=web
//     export BLOCKBENCH=<la carpeta donde están los dos>
'use strict';
const fs = require('fs'), http = require('http'), path = require('path'), { execSync } = require('child_process');
const REPO = path.resolve(__dirname, '../..').replace(/\\/g, '/') + '/', HOME = process.env.BLOCKBENCH;
const APP = HOME && path.join(HOME, 'blockbench-master'), PLUGIN = HOME && path.join(HOME, 'blockbench-plugins-master/plugins/geckolib/geckolib.js');
if (!HOME || !fs.existsSync(path.join(APP, 'dist/bundle.js')) || !fs.existsSync(PLUGIN)) throw Error('Falta Blockbench: arriba, en este archivo, pone cómo se prepara. BLOCKBENCH=' + HOME);
const need = name => { try { return require(name); } catch { return require(path.join(execSync('npm root -g').toString().trim(), name)); } };

// El fs que usa blockbench.js, desde la página: cada orden, una petición que espera su respuesta. Solo llega a este repositorio.
const inside = f => { const p = path.resolve(f); if (!(p + '/').startsWith(REPO)) throw Error('Fuera del repositorio: ' + p); return p; };
const DISK = {
    readFileSync: (f, how) => how ? fs.readFileSync(inside(f), 'utf8') : fs.readFileSync(inside(f)).toString('base64'),
    writeFileSync: (f, text, how) => fs.writeFileSync(inside(f), text, how || 'utf8'), copyFileSync: (a, b) => fs.copyFileSync(inside(a), inside(b)),
    existsSync: f => fs.existsSync(inside(f)), mkdirSync: f => { fs.mkdirSync(inside(f), { recursive: true }); }, readdirSync: f => fs.readdirSync(inside(f)), unlinkSync: f => fs.unlinkSync(inside(f)),
};
const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.json': 'application/json', '.svg': 'image/svg+xml', '.png': 'image/png', '.woff2': 'font/woff2', '.ttf': 'font/ttf' };
const server = http.createServer((q, a) => {
    if (q.method === 'POST') {
        const parts = [];
        q.on('data', d => parts.push(d)).on('end', () => {
            const [what, ...more] = JSON.parse(Buffer.concat(parts).toString('utf8'));
            let out;
            try { out = { ok: DISK[what](...more) }; } catch (e) { out = { error: e.message }; }
            a.end(JSON.stringify(out));
        });
        return;
    }
    const url = decodeURIComponent(q.url.split('?')[0]), file = url === '/geckolib.js' ? PLUGIN : path.join(APP, url === '/' ? 'index.html' : url);
    if (!path.resolve(file).startsWith(path.resolve(HOME)) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) { a.statusCode = 404; a.end(); return; }
    a.setHeader('Content-Type', TYPES[path.extname(file)] || 'application/octet-stream');
    a.end(fs.readFileSync(file));
});

(async () => {
    await new Promise(r => server.listen(0, '127.0.0.1', r));
    const { chromium } = need('playwright');
    const browser = await chromium.launch({ executablePath: process.env.CHROME || ['/usr/bin/google-chrome', '/usr/bin/chromium'].find(f => fs.existsSync(f)), args: ['--no-sandbox', '--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] });
    const page = await browser.newPage({ viewport: { width: 1400, height: 900 } });
    if (process.env.HABLA) page.on('console', m => console.error('·', m.text())).on('pageerror', e => console.error('!', e.message));
    const home = `http://127.0.0.1:${server.address().port}/`;
    await page.route(u => !u.href.startsWith(home) && !u.href.startsWith('data:') && !u.href.startsWith('blob:'), r => r.abort());
    await page.goto(home);
    await page.waitForFunction(() => window.Blockbench && window.Blockbench.setup_successful !== false && window.Plugins && window.newProject && document.querySelector('#page_wrapper'), null, { timeout: 60000 });
    await page.waitForTimeout(1500);
    const ready = await page.evaluate(async ({ repo }) => {
        const ask = (...what) => { const x = new XMLHttpRequest(); x.open('POST', '/__disco', false); x.send(JSON.stringify(what)); const o = JSON.parse(x.responseText); if (o.error) throw Error(o.error); return o.ok; };
        const disk = Object.fromEntries(['writeFileSync', 'copyFileSync', 'existsSync', 'mkdirSync', 'readdirSync', 'unlinkSync'].map(k => [k, (...a) => ask(k, ...a)]));
        disk.readFileSync = (f, how) => { const t = ask('readFileSync', f, how); return how ? t : { toString: () => t }; }; // sin «utf8», solo lo usa para pasarlo a base64
        window.__require = name => { if (name !== 'fs') throw Error('Sin ventana no hay ' + name); return disk; };
        window.__repo = repo;
        window.confirm = () => true; // pregunta si se fía uno del plugin
        await new Plugin().loadFromFile({ path: 'geckolib.js', content: await (await fetch('/geckolib.js')).text() }, true);
        new Function('require', 'REPO', disk.readFileSync(repo + 'art_templates/modelos/blockbench.js', 'utf8'))(window.__require, repo);
        return { blockbench: Blockbench.version, geckolib: !!Formats.geckolib_model };
    }, { repo: REPO });
    console.error(JSON.stringify(ready));
    for (const say of process.argv.slice(2)) {
        const out = await page.evaluate(code => { const v = (0, eval)(code); return v === undefined ? null : v; }, say);
        console.log(say.slice(0, 90), '→', JSON.stringify(out));
        await page.waitForTimeout(500);
    }
    await browser.close();
    server.close();
})().catch(e => { console.error(e.message || e); process.exit(1); });
