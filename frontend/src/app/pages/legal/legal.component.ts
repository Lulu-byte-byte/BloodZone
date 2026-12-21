import { TrPipe } from '../../core/i18n/tr.pipe';
import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { map } from 'rxjs';

interface Bloc { titre: string; paragraphes?: string[]; liste?: string[] }
interface PageLegale { titre: string; intro: string; blocs: Bloc[] }

/** Textes à faire relire avant la mise en ligne : ils décrivent ce que fait réellement l'application. */
const PAGES: Record<string, PageLegale> = {
  confidentialite: {
    titre: 'Confidentialité',
    intro: 'BloodZone traite des informations personnelles, dont certaines touchent à la santé. Voici lesquelles, pourquoi, et ce que vous pouvez en faire.',
    blocs: [
      { titre: 'Ce que nous enregistrons', liste: [
        'Votre compte : nom, email, mode de connexion (mot de passe chiffré ou Google), date d\'inscription et de dernière connexion.',
        'Si vous êtes donneur : groupe sanguin, date de naissance, ville, téléphone, date de votre dernier don, vos rendez-vous et vos dons.',
        'Si vous êtes un établissement : nom, type, adresse, ville et téléphone de l\'établissement, demandes, rendez-vous, dons et stock.',
        'Votre photo ou logo, si vous en ajoutez un.',
        'Les messages envoyés depuis la page Contact.',
        'Un journal de sécurité des actions sensibles (connexions du coordinateur, blocages, suspensions). Il ne contient ni mot de passe ni donnée de santé.'
      ] },
      { titre: 'Pourquoi', liste: [
        'Vous dire si vous pouvez donner et vous prévenir quand un patient compatible a besoin de sang.',
        'Permettre à l\'établissement de vous recevoir et d\'enregistrer votre don.',
        'Garantir que chaque demande vient d\'un établissement vérifié.',
        'Protéger les comptes contre les tentatives d\'intrusion.'
      ] },
      { titre: 'Qui voit quoi', liste: [
        'Le public voit seulement les demandes : groupe recherché, établissement, ville, nombre de donneurs. Jamais le nom d\'un patient ni d\'un donneur.',
        'Un établissement voit le nom, le groupe et le téléphone des donneurs qui ont pris rendez-vous chez lui, et rien d\'autre.',
        'Les coordinateurs du réseau voient la liste des comptes pour vérifier les établissements et suspendre un compte en cas d\'abus.',
        'Nous ne vendons ni ne cédons aucune donnée.'
      ] },
      { titre: 'Où sont les données', paragraphes: [
        'L\'application s\'appuie sur des prestataires techniques : Render pour le serveur, Netlify pour le site, Aiven pour la base de données, Brevo pour l\'envoi des emails et Google si vous choisissez cette connexion. Ils hébergent ou transmettent les données pour notre compte.'
      ] },
      { titre: 'Combien de temps', paragraphes: [
        'Votre compte est conservé tant que vous ne le supprimez pas.',
        'Quand vous supprimez votre compte de donneur, votre nom, votre email, votre téléphone, votre date de naissance, votre ville, votre photo et vos notifications sont effacés. Les dons déjà faits restent enregistrés de façon anonyme, car l\'hôpital doit pouvoir retracer chaque poche de sang.'
      ] },
      { titre: 'Vos droits', liste: [
        'Corriger vos informations à tout moment depuis la page Profil.',
        'Supprimer votre compte de donneur depuis la page Profil.',
        'Pour un compte d\'établissement, ou pour toute autre demande, écrire depuis la page Contact.'
      ] },
      { titre: 'Sécurité', paragraphes: [
        'Les mots de passe sont chiffrés, les tentatives de connexion sont limitées et le coordinateur doit saisir un code reçu par email. Vous pouvez déconnecter tous vos appareils depuis votre profil.'
      ] }
    ]
  },
  conditions: {
    titre: 'Conditions d\'utilisation',
    intro: 'BloodZone met en relation des établissements de santé, des familles et des donneurs de sang volontaires. En utilisant le site, vous acceptez les règles suivantes.',
    blocs: [
      { titre: 'Un service gratuit, pour un don gratuit', paragraphes: [
        'L\'inscription et l\'utilisation sont gratuites. Le don de sang est bénévole : il est interdit de proposer ou de demander de l\'argent contre du sang. Signalez tout abus à l\'hôpital et depuis la page Contact.'
      ] },
      { titre: 'Pas un service d\'urgence', paragraphes: [
        'BloodZone aide à trouver des donneurs, mais ne remplace ni les services d\'urgence ni l\'avis d\'un médecin. En cas d\'urgence médicale, adressez-vous directement à l\'hôpital.'
      ] },
      { titre: 'La décision médicale appartient à l\'établissement', paragraphes: [
        'L\'application indique si vous semblez pouvoir donner, à partir des informations que vous saisissez. Sur place, l\'équipe médicale décide seule si vous pouvez donner, et le sang est toujours analysé avant d\'être utilisé.'
      ] },
      { titre: 'Vos engagements', liste: [
        'Donner des informations exactes, en particulier votre date de naissance et la date de votre dernier don.',
        'Prévenir en annulant votre rendez-vous si vous ne pouvez pas venir.',
        'Pour un établissement : ne publier que des demandes réelles et tenir le stock à jour.',
        'Ne pas tenter d\'accéder aux comptes des autres ni de perturber le service.'
      ] },
      { titre: 'Suspension', paragraphes: [
        'Un coordinateur peut suspendre un compte qui ne respecte pas ces règles. Un établissement n\'est ouvert qu\'après vérification.'
      ] }
    ]
  },
  accessibilite: {
    titre: 'Accessibilité',
    intro: 'Nous voulons que chacun puisse utiliser BloodZone, y compris au clavier, avec un lecteur d\'écran ou sur un petit téléphone.',
    blocs: [
      { titre: 'Ce que nous faisons', liste: [
        'Des couleurs choisies pour un contraste suffisant (niveau AA des règles internationales d\'accessibilité du web).',
        'Un lien « Aller au contenu » et une navigation complète au clavier.',
        'Des boutons et des zones à toucher d\'au moins 44 pixels.',
        'Des textes alternatifs sur les photos et des champs de formulaire tous nommés.'
      ] },
      { titre: 'Un problème ?', paragraphes: [
        'Si une page vous pose difficulté, décrivez-la depuis la page Contact : nous la corrigerons.'
      ] }
    ]
  }
};

@Component({
  selector: 'bz-legal',
  standalone: true,
  imports: [RouterLink, TrPipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (page(); as p) {
      <div class="large">
        <header class="entete-page"><h1>{{ p.titre | tr }}</h1><p>{{ p.intro | tr }}</p></header>
        <div class="texte-long">
          @for (b of p.blocs; track b.titre) {
            <h2>{{ b.titre | tr }}</h2>
            @for (t of b.paragraphes ?? []; track $index) { <p>{{ t | tr }}</p> }
            @if (b.liste) { <ul>@for (t of b.liste; track $index) { <li>{{ t | tr }}</li> }</ul> }
          }
          <p class="section">{{ 'Une question :' | tr }} <a routerLink="/contact">{{ 'écrivez-nous' | tr }}</a>.</p>
        </div>
      </div>
    }
  `
})
export class LegalComponent {
  private cle = toSignal(inject(ActivatedRoute).data.pipe(map((d) => d['page'] as string)));
  page = computed(() => PAGES[this.cle() ?? '']);
}
