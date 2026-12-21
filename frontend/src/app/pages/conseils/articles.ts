/** Articles de la rubrique Conseils. Texte à faire relire par la banque de sang partenaire. */
export interface Article {
  slug: string;
  titre: string;
  categorie: string;
  photo: string;
  legende: string;
  resume: string;
  sections: { titre: string; paragraphes: string[] }[];
}

export const ARTICLES: Article[] = [
  {
    slug: 'le-jour-du-don',
    titre: 'Le jour du don : comment bien se préparer',
    categorie: 'Avant et après le don',
    photo: 'assets/photos/prelevement.webp',
    legende: 'Une main gantée pose l\'aiguille d\'un prélèvement',
    resume: 'Manger, boire, apporter sa pièce d\'identité et se reposer après : ce qu\'il faut savoir pour que tout se passe bien.',
    sections: [
      {
        titre: 'Avant de venir',
        paragraphes: [
          'Ne venez pas à jeun : prenez un repas normal dans les heures qui précèdent le don, en évitant les plats très gras.',
          'Buvez de l\'eau, la veille et le matin même. Un corps bien hydraté supporte mieux le prélèvement.',
          'Apportez une pièce d\'identité. Si vous avez déjà donné ailleurs, indiquez la date de votre dernier don dans votre profil BloodZone.'
        ]
      },
      {
        titre: 'Sur place',
        paragraphes: [
          'Un membre de l\'équipe vous pose quelques questions sur votre santé et vérifie que vous pouvez donner. C\'est lui qui décide, pour votre sécurité et celle du patient.',
          'Le prélèvement lui-même dure une dizaine de minutes. Le matériel est stérile et à usage unique.'
        ]
      },
      {
        titre: 'Après le don',
        paragraphes: [
          'Restez assis quelques minutes et prenez la collation proposée. Buvez davantage que d\'habitude pendant la journée.',
          'Évitez les efforts physiques intenses le jour même. Si vous vous sentez mal, prévenez l\'équipe ou l\'hôpital.'
        ]
      }
    ]
  },
  {
    slug: 'analyse-des-poches',
    titre: 'Ce que l\'analyse vérifie avant qu\'une poche serve',
    categorie: 'Comprendre',
    photo: 'assets/photos/laboratoire.webp',
    legende: 'Une biologiste manipule une pipette au laboratoire',
    resume: 'Pourquoi votre poche n\'est pas transfusée le jour même, et pourquoi BloodZone ne la compte dans le stock qu\'après l\'analyse.',
    sections: [
      {
        titre: 'Le groupe sanguin, à nouveau',
        paragraphes: [
          'Le laboratoire confirme le groupe ABO et le rhésus de chaque poche, même si vous connaissez déjà le vôtre. Une erreur de groupe peut être grave pour le patient.'
        ]
      },
      {
        titre: 'Les infections transmissibles',
        paragraphes: [
          'Chaque don est dépisté pour les infections qui peuvent passer par le sang, en particulier le VIH, les hépatites B et C et la syphilis.',
          'Une poche dont un résultat n\'est pas conforme est écartée. L\'établissement vous invite alors à le rencontrer, en toute confidentialité.'
        ]
      },
      {
        titre: 'Ce que vous voyez dans BloodZone',
        paragraphes: [
          'Tant que l\'analyse n\'est pas terminée, votre don apparaît « en analyse » et la poche n\'entre pas dans le stock de l\'hôpital.',
          'Quand le résultat est enregistré, vous recevez une notification et votre historique se met à jour.'
        ]
      }
    ]
  },
  {
    slug: 'idees-recues',
    titre: 'Donner son sang affaiblit-il ? Les idées reçues',
    categorie: 'Idées reçues',
    photo: 'assets/photos/mains.webp',
    legende: 'Quatre mains se tiennent par les poignets',
    resume: 'Les craintes qu\'on entend souvent autour du don de sang, et ce qu\'il faut en retenir.',
    sections: [
      {
        titre: '« Donner fatigue pour longtemps »',
        paragraphes: [
          'Le corps reconstitue rapidement le volume de sang prélevé, puis les globules rouges en quelques semaines. C\'est pour cela qu\'il faut attendre entre deux dons : BloodZone calcule pour vous la date à partir de laquelle vous pouvez revenir.'
        ]
      },
      {
        titre: '« On peut attraper une maladie en donnant »',
        paragraphes: [
          'Non. Le matériel utilisé est stérile et jeté après chaque donneur.'
        ]
      },
      {
        titre: '« Le sang se vend »',
        paragraphes: [
          'Le don est gratuit. Si quelqu\'un vous demande de l\'argent contre du sang, ou vous en propose pour donner, prévenez l\'hôpital.'
        ]
      },
      {
        titre: '« Mon groupe n\'intéresse personne »',
        paragraphes: [
          'Tous les groupes sont utiles. Sur la page d\'accueil, l\'outil « Qui peut donner à qui ? » montre à quels patients votre groupe peut servir.'
        ]
      }
    ]
  }
];
