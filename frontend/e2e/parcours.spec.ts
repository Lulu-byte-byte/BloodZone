import { expect, Page, test } from '@playwright/test';
import donnees from './donnees.json';

const STATS = { donneurs: 128, etablissements: 6, pochesRecueillies: 214, demandesOuvertes: 3, demandesCompletees: 41,
  villes: 4, pochesCeMois: 23, venusParPartage: 57, delaiMedianHeures: 19 };

function ilYa(minutes: number) {
  return new Date(Date.now() - minutes * 60_000).toISOString().slice(0, 19);
}

/** Toutes les réponses du serveur sont simulées ; ce qui n'est pas prévu renvoie une liste vide. */
async function serveur(page: Page, surcharges: Record<string, unknown> = {}) {
  const reponses: Record<string, unknown> = {
    '/public/statistiques': STATS,
    '/public/demandes': donnees.demandes,
    '/public/activite': [
      { type: 'RESERVATION', groupeSanguin: 'O+', ville: 'Douala', code: null, date: ilYa(12) },
      { type: 'DEMANDE_COMPLETE', groupeSanguin: 'A+', ville: 'Yaoundé', code: null, date: ilYa(95) }
    ],
    ...surcharges
  };
  await page.route('**/api/**', async (route) => {
    const chemin = new URL(route.request().url()).pathname.replace(/^\/api/, '');
    if (chemin.startsWith('/public/demandes/')) return route.fulfill({ json: donnees.demandes[0] });
    const r = reponses[chemin];
    if (typeof r === 'function') return (r as (x: typeof route) => Promise<void>)(route);
    return route.fulfill({ json: r ?? [] });
  });
}

test('l\'accueil montre les vrais chiffres et l\'activité du réseau', async ({ page }) => {
  await serveur(page);
  await page.goto('/');
  await expect(page.getByRole('heading', { level: 1 })).toContainText('Un patient attend un donneur');
  const chiffres = page.locator('dl.chiffres');
  await expect(chiffres).toContainText('214');
  await expect(chiffres).toContainText('poches de sang recueillies');
  await expect(chiffres).toContainText('19 h');
  await expect(page.getByText('Un donneur O+ a réservé un créneau').first()).toBeVisible();
  await expect(page.getByText('Hôpital de district').first()).toBeVisible();
});

test('les chiffres sont masqués tant que le réseau est presque vide', async ({ page }) => {
  await serveur(page, { '/public/statistiques': { ...STATS, donneurs: 1, etablissements: 0, pochesRecueillies: 0, demandesCompletees: 0, venusParPartage: 0, delaiMedianHeures: null, villes: 0, pochesCeMois: 0 }, '/public/activite': [] });
  await page.goto('/');
  await expect(page.getByText('Hôpital de district').first()).toBeVisible();
  await expect(page.locator('dl.chiffres')).toHaveCount(0);
  await expect(page.getByText('Ce qui se passe sur le réseau')).toHaveCount(0);
});

test('une demande se partage sur WhatsApp avec son lien', async ({ page }) => {
  await serveur(page);
  const d = donnees.demandes[0];
  await page.goto(`/d/${d.code}`);
  await expect(page.getByRole('heading', { level: 1 })).toContainText('Un patient a besoin de vous');
  const lien = page.getByRole('link', { name: 'Partager sur WhatsApp' });
  const href = decodeURIComponent((await lien.getAttribute('href')) ?? '');
  expect(href).toContain('https://wa.me/?text=');
  expect(href).toContain(d.groupeSanguinRecherche);
  expect(href).toContain(`/d/${d.code}`);
});

test('le téléphone est vérifié pendant la saisie puis mis en forme', async ({ page }) => {
  await serveur(page);
  await page.goto('/inscription?type=etablissement');
  const tel = page.getByLabel('Téléphone de la banque de sang');
  await tel.fill('12345');
  await tel.blur();
  await expect(tel).toHaveAttribute('aria-invalid', 'true');
  await expect(page.getByText('9 chiffres commençant par 6 ou 2')).toBeVisible();
  await tel.fill('677123456');
  await tel.blur();
  await expect(tel).toHaveValue('+237 6 77 12 34 56');
  await expect(tel).not.toHaveAttribute('aria-invalid', 'true');
});

test('un message prévient quand le serveur met du temps à répondre', async ({ page }) => {
  await serveur(page, {
    '/public/statistiques': async (route: { fulfill: (r: object) => Promise<void> }) => {
      await new Promise((r) => setTimeout(r, 6000));
      await route.fulfill({ json: STATS });
    }
  });
  await page.goto('/');
  await expect(page.getByText('Connexion au serveur…')).toBeVisible({ timeout: 6000 });
  await expect(page.getByText('Connexion au serveur…')).toBeHidden({ timeout: 10_000 });
});

test('un donneur se connecte et arrive sur son tableau de bord', async ({ page }) => {
  await serveur(page, {
    '/auth/connexion': async (route: { fulfill: (r: object) => Promise<void> }) =>
      route.fulfill({ json: { nom: 'Awa Ndzi', email: 'awa@test.cm', role: 'DONNEUR', token: 'jeton' } }),
    '/donneur/tableau-de-bord': donnees.tableauDonneur,
    '/notifications/non-lues': { total: 0 }
  });
  await page.goto('/connexion');
  await page.getByLabel('Email').fill('awa@test.cm');
  await page.getByLabel('Mot de passe').fill('motdepasse1');
  await page.getByRole('button', { name: /Se connecter/ }).click();
  await expect(page).toHaveURL(/\/donneur\/tableau-de-bord/);
  await expect(page.getByText('O-').first()).toBeVisible();
});

/** Sur téléphone, le sélecteur de langue est dans le menu. */
async function ouvrirMenu(page: Page) {
  const menu = page.locator('button.burger');
  if (await menu.isVisible()) await menu.click();
}

test('le site passe en anglais et retient ce choix', async ({ page }) => {
  await serveur(page);
  await page.goto('/');
  await ouvrirMenu(page);
  await page.getByRole('button', { name: 'Read in English' }).click();
  await expect(page.getByRole('heading', { level: 1 })).toContainText('A patient is waiting for a donor');
  await expect(page.locator('html')).toHaveAttribute('lang', 'en');
  await expect(page.locator('dl.chiffres')).toContainText('blood bags collected');
  // Le choix est retenu, et le message WhatsApp part en anglais
  const d = donnees.demandes[0];
  await page.goto(`/d/${d.code}`);
  await expect(page.getByRole('heading', { level: 1 })).toContainText('A patient needs you');
  const href = decodeURIComponent((await page.getByRole('link', { name: 'Share on WhatsApp' }).getAttribute('href')) ?? '');
  expect(href).toContain('Request verified by the hospital');
  await ouvrirMenu(page);
  await page.getByRole('button', { name: 'Lire en français' }).click();
  await expect(page.getByRole('heading', { level: 1 })).toContainText('Un patient a besoin de vous');
});
