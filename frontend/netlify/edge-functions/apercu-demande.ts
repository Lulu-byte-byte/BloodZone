// Aperçu d'un lien /d/CODE partagé sur WhatsApp ou Facebook : ces services ne lisent pas le JavaScript,
// alors on écrit dans la page le groupe, la ville et le nombre de donneurs qui manquent.
// Si le serveur ne répond pas vite (serveur endormi), la page part avec l'aperçu général.

const API = 'https://bloodzone.onrender.com/api/public/demandes/';
const ATTENTE_MS = 2500;

function echapper(texte: string): string {
  return texte.replace(/&/g, '&amp;').replace(/"/g, '&quot;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

function remplacerMeta(html: string, attribut: string, nom: string, valeur: string): string {
  const balise = `<meta ${attribut}="${nom}" content="${echapper(valeur)}">`;
  const motif = new RegExp(`<meta ${attribut}="${nom}" content="[^"]*">`);
  return motif.test(html) ? html.replace(motif, balise) : html.replace('</head>', `  ${balise}\n</head>`);
}

export default async (requete: Request, contexte: { next: () => Promise<Response> }) => {
  const reponse = await contexte.next();
  const url = new URL(requete.url);
  const code = url.pathname.split('/')[2] ?? '';
  if (!/^[A-Za-z0-9]{4,16}$/.test(code) || !(reponse.headers.get('content-type') ?? '').includes('text/html')) return reponse;

  // deno-lint-ignore no-explicit-any
  let d: any;
  try {
    const r = await fetch(API + code.toUpperCase(), { signal: AbortSignal.timeout(ATTENTE_MS) });
    if (!r.ok) return reponse;
    d = await r.json();
  } catch {
    return reponse;
  }

  const ville = d.villeEtablissement ? ` à ${d.villeEtablissement}` : '';
  const ouverte = d.ouverte && d.donneursManquants > 0;
  const titre = ouverte
    ? `Sang ${d.groupeSanguinRecherche} recherché${ville} : ${d.donneursManquants} donneur${d.donneursManquants > 1 ? 's' : ''} ${d.donneursManquants > 1 ? 'manquent' : 'manque'}`
    : `Demande ${d.groupeSanguinRecherche}${ville} terminée. Merci aux donneurs.`;
  const description = ouverte
    ? `${d.nomEtablissement} cherche des donneurs. Groupes qui peuvent aider : ${(d.groupesCompatibles ?? []).join(', ')}. Demande vérifiée par l'hôpital.`
    : `D'autres patients attendent. Inscrivez-vous pour être prévenu quand votre groupe est recherché.`;

  let html = await reponse.text();
  html = html.replace(/<title>[^<]*<\/title>/, `<title>${echapper(titre)}</title>`);
  html = remplacerMeta(html, 'name', 'description', description);
  html = remplacerMeta(html, 'property', 'og:title', titre);
  html = remplacerMeta(html, 'property', 'og:description', description);
  html = remplacerMeta(html, 'property', 'og:url', url.origin + url.pathname);
  html = remplacerMeta(html, 'property', 'og:image', `${url.origin}/assets/apercu-partage.jpg`);

  const entetes = new Headers(reponse.headers);
  entetes.delete('content-length');
  entetes.set('cache-control', 'public, max-age=0, must-revalidate');
  return new Response(html, { status: reponse.status, headers: entetes });
};

export const config = { path: '/d/*' };
