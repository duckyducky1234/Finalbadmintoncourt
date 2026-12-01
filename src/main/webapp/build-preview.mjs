/** Frontend-only build utility. Expands presentation includes into static HTML.
 * No Java compilation, application server, database or package installation is needed.
 * Generated files live outside the repository by default; source JSPs remain unchanged.
 */
import { readFile, writeFile, mkdir, readdir, copyFile } from 'node:fs/promises';
import { resolve, dirname, relative, isAbsolute, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { tmpdir } from 'node:os';

const sourceRoot = fileURLToPath(new URL('.', import.meta.url));
const option = process.argv.indexOf('--out');
if (option >= 0 && !process.argv[option + 1]) throw new Error('Pass a directory after --out.');
const outputRoot = resolve(option >= 0 ? process.argv[option + 1] : join(tmpdir(), 'ducky-court-frontend'));
const prefix = '/ducky-court';
const routes = {
  '': 'home.jsp', home: 'home.jsp', schedule: 'schedule.jsp',
  'bookings/history': 'history.jsp', wallet: 'wallet.jsp',
  'auth/login': 'auth/login.jsp', 'auth/register': 'auth/register.jsp',
  'auth/verify-email': 'auth/verify-email.jsp'
};
function inside(root, path) {
  const rel = relative(root, path);
  return !isAbsolute(rel) && rel !== '..' && !rel.startsWith('..\\') && !rel.startsWith('../');
}
if (inside(sourceRoot, outputRoot) || inside(outputRoot, sourceRoot)) {
  throw new Error('Preview output must be separate from the project source.');
}
async function render(file, depth = 0) {
  const absolute = resolve(file);
  if (!inside(sourceRoot, absolute) || depth > 16) throw new Error('Invalid JSP include.');
  const source = await readFile(absolute, 'utf8');
  const include = /<%@\s*include\s+file="([^"]+)"\s*%>/g;
  let rendered = '', cursor = 0;
  for (const match of source.matchAll(include)) {
    rendered += source.slice(cursor, match.index);
    rendered += await render(resolve(dirname(absolute), match[1]), depth + 1);
    cursor = match.index + match[0].length;
  }
  rendered += source.slice(cursor);
  return rendered.replace(/<%@.*?%>/gs, '')
    .replaceAll('${pageContext.request.contextPath}', prefix)
    .replaceAll('${sessionScope.csrfToken}', '');
}
async function copyAssets(folder) {
  for (const entry of await readdir(folder, { withFileTypes: true })) {
    const source = join(folder, entry.name);
    if (entry.isDirectory()) await copyAssets(source);
    else if (entry.isFile()) {
      const content = await readFile(source);
      if (!content.length) continue;
      const destination = join(outputRoot, prefix.slice(1), relative(sourceRoot, source));
      await mkdir(dirname(destination), { recursive: true });
      await copyFile(source, destination);
    }
  }
}
for (const [route, view] of Object.entries(routes)) {
  const destination = join(outputRoot, prefix.slice(1), route, 'index.html');
  await mkdir(dirname(destination), { recursive: true });
  await writeFile(destination, await render(join(sourceRoot, 'WEB-INF/views', view)), 'utf8');
}
await copyAssets(join(sourceRoot, 'assets'));
console.log(`Built ${Object.keys(routes).length} frontend preview pages in ${outputRoot}`);
console.log(`Serve: python -m http.server 18080 --bind 127.0.0.1 --directory "${outputRoot}"`);
console.log('Open: http://127.0.0.1:18080/ducky-court/home/?demo=1&scene=UI01');
