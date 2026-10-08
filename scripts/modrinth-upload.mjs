// Uploads every jar from build/libs to Modrinth as a separate version.
// Usage:  MODRINTH_TOKEN=... node scripts/modrinth-upload.mjs <project-slug-or-id> [--publish]
// Without --publish it only prints what would be done (dry run).
// --replace additionally deletes ALL existing versions of the project first (irreversible).
import { readdirSync, readFileSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const API = 'https://api.modrinth.com/v2';
const UA = 'mel1x/SmoothFOV upload script';
const [project, ...flags] = process.argv.slice(2);
const publish = flags.includes('--publish');
const replace = flags.includes('--replace');
const token = process.env.MODRINTH_TOKEN;

if (!project || (publish && !token)) {
    console.error('Usage: MODRINTH_TOKEN=... node scripts/modrinth-upload.mjs <project-slug> [--replace] [--publish]');
    process.exit(1);
}

const headers = { 'User-Agent': UA, ...(token ? { Authorization: token } : {}) };
const get = async (path) => {
    const r = await fetch(API + path, { headers });
    if (!r.ok) throw new Error(`${path}: ${r.status} ${await r.text()}`);
    return r.json();
};

const libs = join(dirname(fileURLToPath(import.meta.url)), '..', 'build', 'libs');
const jars = readdirSync(libs).filter((f) => /^SmoothFOV-.+\+mc.+\.jar$/.test(f));

const [cloth, modmenu, proj] = await Promise.all([
    get('/project/cloth-config'),
    get('/project/modmenu'),
    get(`/project/${project}`),
]);
console.log(`Project: ${proj.title} (${proj.id}); cloth=${cloth.id}; modmenu=${modmenu.id}`);

if (replace) {
    const existing = await get(`/project/${proj.id}/version`);
    for (const v of existing) {
        console.log(`${publish ? 'DELETE' : 'dry-run delete'}: ${v.version_number} (${v.id})`);
        if (!publish) continue;
        const r = await fetch(`${API}/version/${v.id}`, { method: 'DELETE', headers });
        if (!r.ok) console.log(`  FAILED ${r.status} ${await r.text()}`);
    }
}

for (const jar of jars) {
    const m = jar.match(/^SmoothFOV-(.+)\+mc(.+)\.jar$/);
    const [, ver, mc] = m;
    const data = {
        name: `SmoothFOV ${ver} for Minecraft ${mc}`,
        version_number: `${ver}+mc${mc}`,
        changelog: 'Initial release.',
        dependencies: [
            { project_id: cloth.id, dependency_type: 'required' },
            { project_id: modmenu.id, dependency_type: 'optional' },
        ],
        game_versions: [mc],
        version_type: 'release',
        loaders: ['fabric', 'quilt'],
        featured: false,
        project_id: proj.id,
        file_parts: ['file'],
        primary_file: 'file',
    };
    console.log(`${publish ? 'UPLOAD' : 'dry-run'}: ${jar} -> MC ${mc}`);
    if (!publish) continue;

    const form = new FormData();
    form.append('data', JSON.stringify(data));
    form.append('file', new Blob([readFileSync(join(libs, jar))], { type: 'application/java-archive' }), jar);
    const r = await fetch(`${API}/version`, { method: 'POST', headers, body: form });
    console.log(r.ok ? '  ok' : `  FAILED ${r.status} ${await r.text()}`);
}
