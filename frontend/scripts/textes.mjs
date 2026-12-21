// Liste tous les textes français affichés par l'application et vérifie qu'ils ont une traduction anglaise.
//   node scripts/textes.mjs            → affiche les textes sans traduction
//   node scripts/textes.mjs --verifier → échoue s'il en manque (utilisé par le CI)
//   node scripts/textes.mjs --json     → écrit la liste complète des textes
import { readFileSync, readdirSync, statSync, existsSync } from 'node:fs';
import { join } from 'node:path';

const racine = new URL('..', import.meta.url).pathname;
const app = join(racine, 'src/app');
const backend = join(racine, '../backend/src/main/java');

function fichiers(dossier, extensions) {
  if (!existsSync(dossier)) return [];
  return readdirSync(dossier).flatMap((nom) => {
    const chemin = join(dossier, nom);
    return statSync(chemin).isDirectory() ? fichiers(chemin, extensions) : extensions.some((e) => nom.endsWith(e)) ? [chemin] : [];
  });
}

const LITTERAL = /'((?:[^'\\\n]|\\.)*)'|"((?:[^"\\\n]|\\.)*)"/g;
const nettoyer = (s) => s.replace(/\\'/g, "'").replace(/\\"/g, '"').replace(/\\\\'/g, "'").replace(/\\n/g, '\n');
const francais = (s) => /[a-zà-ÿ]{3}/.test(s) && (/\s/.test(s) || /[À-ÿ]/.test(s) || /^[A-ZÉÀ][a-zà-ÿ]+$/.test(s))
  && !/^(\.|\/|@|http|assets|[a-z-]+\/)/.test(s) && !/[{;]\s*$/.test(s) && !/^[a-z-]+(\s[a-z-]+)*$/.test(s.trim()) || /^[a-zà-ÿ' ]*[à-ÿ][a-zà-ÿ' ]*$/.test(s);

const textes = new Set();
const ajouter = (s) => { const t = nettoyer(s); if (t.trim() && t !== '&ngsp;') textes.add(t); };

for (const f of fichiers(app, ['.ts', '.html'])) {
  if (f.includes('/core/i18n/')) continue;
  let src = readFileSync(f, 'utf8');
  // 1. littéraux suivis de | tr
  for (const m of src.matchAll(/'((?:[^'\\\n]|\\.)*)'\s*\|\s*tr\b|"((?:[^"\\\n]|\\.)*)"\s*\|\s*tr\b/g)) ajouter(m[1] ?? m[2]);
  // 2. attributs d'entrée des boîtes de confirmation
  for (const m of src.matchAll(/\b(?:titre|message|texteConfirmer|texteAnnuler)="([^"{[]+)"/g)) ajouter(m[1]);
  // 3. tout littéral passé à t(…) ou l.t(…)
  for (const m of src.matchAll(/(?:\.|(?<![\w$]))t\(/g)) {
    let i = m.index + m[0].length, prof = 1, debut = i;
    while (i < src.length && prof) { const c = src[i]; if (c === '(') prof++; else if (c === ')') prof--; else if (c === "'" || c === '"') { const fin = src.indexOf(c, i + 1); i = fin < 0 ? i : fin; } i++; }
    const args = src.slice(debut, i - 1);
    for (const a of args.matchAll(LITTERAL)) { const v = a[1] ?? a[2]; if (/[a-zà-ÿ]{2}/.test(v)) ajouter(v); }
  }
  // 4. chaînes françaises du code (hors gabarits et styles)
  if (f.endsWith('.ts')) {
    src = src.replace(/template:\s*`[\s\S]*?`/g, '').replace(/styles?:\s*\[?\s*`[\s\S]*?`\s*\]?/g, '')
      .replace(/^\s*import .*$/gm, '').replace(/\/\*[\s\S]*?\*\//g, '').replace(/^\s*\/\/.*$/gm, '');
    for (const m of src.matchAll(LITTERAL)) {
      const s = m[1] ?? m[2];
      if (francais(nettoyer(s))) ajouter(s);
    }
  }
}
// 5. messages du serveur affichés tels quels
for (const f of fichiers(backend, ['.java'])) {
  const src = readFileSync(f, 'utf8');
  for (const m of src.matchAll(/(?:Exception|MessageResponse)\(\s*"((?:[^"\\]|\\.)*)"\s*\)|message\s*=\s*"((?:[^"\\]|\\.)*)"/g)) ajouter(m[1] ?? m[2]);
}

const liste = [...textes].sort((a, b) => a.localeCompare(b, 'fr'));
const en = JSON.parse(readFileSync(join(racine, 'src/assets/i18n/en.json'), 'utf8'));
const manquants = liste.filter((t) => !(t in en));

if (process.argv.includes('--json')) {
  console.log(JSON.stringify(liste, null, 1));
} else {
  for (const t of manquants) console.log(JSON.stringify(t));
  console.error(`${liste.length} textes, ${manquants.length} sans traduction anglaise`);
  if (process.argv.includes('--verifier') && manquants.length) process.exit(1);
}
