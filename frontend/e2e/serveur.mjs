// Sert l'application construite, avec retour sur index.html pour les adresses de l'application.
import { createServer } from 'node:http';
import { readFile, stat } from 'node:fs/promises';
import { extname, join, normalize } from 'node:path';

const racine = new URL('../dist/blood-zone-frontend/browser/', import.meta.url).pathname;
const types = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.css': 'text/css', '.json': 'application/json',
  '.webp': 'image/webp', '.jpg': 'image/jpeg', '.png': 'image/png', '.svg': 'image/svg+xml', '.woff2': 'font/woff2', '.webmanifest': 'application/manifest+json' };

createServer(async (req, res) => {
  let chemin = normalize(join(racine, decodeURIComponent(new URL(req.url, 'http://x').pathname)));
  if (!chemin.startsWith(racine)) { res.writeHead(403).end(); return; }
  try { if (!(await stat(chemin)).isFile()) throw new Error(); } catch { chemin = join(racine, 'index.html'); }
  res.writeHead(200, { 'content-type': types[extname(chemin)] ?? 'application/octet-stream' });
  res.end(await readFile(chemin));
}).listen(4300, '127.0.0.1');
