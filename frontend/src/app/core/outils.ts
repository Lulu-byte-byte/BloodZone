import { HttpErrorResponse } from '@angular/common/http';

/** Message à montrer : celui du serveur, ou une explication quand il n'a pas répondu. */
export function messageErreur(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) return 'Connexion impossible. Vérifiez votre réseau, puis réessayez.';
    if (typeof err.error?.message === 'string') return err.error.message;
  }
  return 'Une erreur est survenue. Réessayez dans un instant.';
}

/** Date locale au format attendu par le serveur et les champs date. */
export function dateIso(date: Date): string {
  const deux = (n: number) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${deux(date.getMonth() + 1)}-${deux(date.getDate())}`;
}

export function dansJours(jours: number): Date {
  const date = new Date();
  date.setHours(12, 0, 0, 0);
  date.setDate(date.getDate() + jours);
  return date;
}

/** Fonction de traduction ; par défaut, le texte français avec ses paramètres remplacés. */
export type Traduire = (texte: string, params?: Record<string, unknown>) => string;
export const sansTraduction: Traduire = (texte, params) =>
  Object.entries(params ?? {}).reduce((r, [k, v]) => r.split(`{${k}}`).join(String(v)), texte);

export function pluriel(n: number, mot: string, motPluriel = mot + 's'): string {
  return `${n} ${n > 1 ? motPluriel : mot}`;
}

/** « 45 min », « 3 h », « 2 jours ». */
export function duree(minutes: number, t: Traduire = sansTraduction): string {
  if (minutes < 60) return t('{n} min', { n: minutes });
  if (minutes < 48 * 60) return t('{n} h', { n: Math.round(minutes / 60) });
  return t('{n} jours', { n: Math.round(minutes / 1440) });
}

/** « 08:30 » devient « 8h30 », « 08:00 » devient « 8h ». */
export function heureCourte(heure: string): string {
  const [h, m] = heure.split(':');
  return m === undefined ? heure : `${Number(h)}h${m === '00' ? '' : m}`;
}

export function joursEntre(debut?: string | null, fin?: string | null): number {
  if (!debut || !fin) return 0;
  return Math.round((Date.parse(fin) - Date.parse(debut)) / 86_400_000);
}

/**
 * Numéro camerounais (9 chiffres, commençant par 2 ou 6), avec ou sans +237.
 * Renvoie « +237 6 77 12 34 56 », '' pour un champ vide, ou null s'il est invalide.
 */
export function normaliserTelephone(saisie: string): string | null {
  let chiffres = saisie.replace(/[\s.\-()]/g, '');
  if (!chiffres) return '';
  if (chiffres.startsWith('+')) chiffres = chiffres.slice(1);
  else if (chiffres.startsWith('00')) chiffres = chiffres.slice(2);
  if (chiffres.length === 12 && chiffres.startsWith('237')) chiffres = chiffres.slice(3);
  if (!/^[26]\d{8}$/.test(chiffres)) return null;
  return `+237 ${chiffres[0]} ${chiffres.slice(1, 3)} ${chiffres.slice(3, 5)} ${chiffres.slice(5, 7)} ${chiffres.slice(7)}`;
}

/** Validateur de formulaire : vide accepté, sinon numéro camerounais valide. */
export function telephoneCamerounais(control: { value: unknown }): { telephone: true } | null {
  return normaliserTelephone(String(control.value ?? '')) === null ? { telephone: true } : null;
}

/** « à l'instant », « il y a 12 min », « il y a 3 h », « hier », « il y a 4 jours ». */
export function ilYA(date: string | Date, t: Traduire = sansTraduction, maintenant = Date.now()): string {
  const minutes = Math.max(0, Math.round((maintenant - new Date(date).getTime()) / 60_000));
  if (minutes < 1) return t("à l'instant");
  if (minutes < 60) return t('il y a {n} min', { n: minutes });
  const heures = Math.round(minutes / 60);
  if (heures < 24) return t('il y a {n} h', { n: heures });
  const jours = Math.round(heures / 24);
  return jours === 1 ? t('hier') : t('il y a {n} jours', { n: jours });
}

/** « avant ce soir 20 h », « avant demain 14 h », « avant jeudi », « avant le 12 janvier ». */
export function echeance(date: string | Date, t: Traduire = sansTraduction, langue: 'fr' | 'en' = 'fr', maintenant = new Date()): string {
  const d = new Date(date);
  const jour = (x: Date) => new Date(x.getFullYear(), x.getMonth(), x.getDate()).getTime();
  const ecart = Math.round((jour(d) - jour(maintenant)) / 86_400_000);
  const h = d.getHours();
  const heure = langue === 'en'
    ? new Intl.DateTimeFormat('en-US', { hour: 'numeric', minute: d.getMinutes() ? '2-digit' : undefined }).format(d)
    : `${h} h${d.getMinutes() ? String(d.getMinutes()).padStart(2, '0') : ''}`;
  const locale = langue === 'en' ? 'en-US' : 'fr-FR';
  if (ecart <= 0) return h >= 17 ? t('avant ce soir {h}', { h: heure }) : t("avant {h} aujourd'hui", { h: heure });
  if (ecart === 1) return t('avant demain {h}', { h: heure });
  const nomJour = new Intl.DateTimeFormat(locale, { weekday: 'long' }).format(d);
  const dateLongue = new Intl.DateTimeFormat(locale, { day: 'numeric', month: 'long' }).format(d);
  if (ecart < 7) return t('avant {jour}', { jour: nomJour });
  return t('avant le {date}', { date: dateLongue });
}
