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

export function pluriel(n: number, mot: string, motPluriel = mot + 's'): string {
  return `${n} ${n > 1 ? motPluriel : mot}`;
}

/** « 45 min », « 3 h », « 2 jours ». */
export function duree(minutes: number): string {
  if (minutes < 60) return `${minutes} min`;
  if (minutes < 48 * 60) return `${Math.round(minutes / 60)} h`;
  return `${Math.round(minutes / 1440)} jours`;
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
