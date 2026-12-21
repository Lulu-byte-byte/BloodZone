import { defineConfig, devices } from '@playwright/test';

/** Parcours vérifiés dans un vrai navigateur, sur l'application construite, avec un serveur simulé. */
export default defineConfig({
  testDir: 'e2e',
  timeout: 30_000,
  retries: process.env['CI'] ? 1 : 0,
  reporter: process.env['CI'] ? 'line' : 'list',
  use: {
    baseURL: 'http://127.0.0.1:4300',
    locale: 'fr-FR',
    timezoneId: 'Africa/Douala',
    // Le service worker ne doit pas court-circuiter les réponses simulées
    serviceWorkers: 'block'
  },
  projects: [
    { name: 'ordinateur', use: { ...devices['Desktop Chrome'] } },
    { name: 'telephone', use: { ...devices['Pixel 7'] } }
  ],
  webServer: { command: 'node e2e/serveur.mjs', url: 'http://127.0.0.1:4300', reuseExistingServer: !process.env['CI'] }
});
