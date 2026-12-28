"""Joue le parcours principal contre le backend démarré en mode production. Usage : essai_production.py <journal du backend>"""
import datetime, io, json, re, struct, sys, time, urllib.error, urllib.request, zlib

API = "http://localhost:8080"
JOURNAL = sys.argv[1]
SUFFIXE = str(int(time.time()))


def appel(verbe, chemin, corps=None, jeton=None, brut=None, type_="application/json", plus=None):
    donnees = brut if brut is not None else json.dumps(corps).encode() if corps is not None else None
    entetes = {"Content-Type": type_, **({"Authorization": "Bearer " + jeton} if jeton else {}), **(plus or {})}
    requete = urllib.request.Request(API + chemin, donnees, entetes, method=verbe)
    try:
        with urllib.request.urlopen(requete) as r:
            contenu, code, recus = r.read(), r.status, r.headers
    except urllib.error.HTTPError as e:
        contenu, code, recus = e.read(), e.code, e.headers
    lisible = contenu and "json" in (recus.get("Content-Type") or "")
    return code, json.loads(contenu) if lisible else contenu, recus


def verifier(nom, condition, detail=""):
    print(("ok     " if condition else "ECHEC  ") + nom, "" if condition else detail, flush=True)
    if not condition:
        sys.exit(1)


def code_recu(email):
    """EMAIL_MODE=journal écrit les codes dans la console."""
    for _ in range(20):
        codes = re.findall(r"pour " + re.escape(email) + r" : (\d{6})", open(JOURNAL, encoding="utf-8").read())
        if codes:
            return codes[-1]
        time.sleep(0.5)
    raise SystemExit("aucun code pour " + email)


def connexion(email, mot_de_passe="motdepasse-essai"):
    return appel("POST", "/api/auth/connexion", {"email": email, "motDePasse": mot_de_passe})


def multipart(parties):
    """parties : (nom, nom de fichier ou None, type, octets)."""
    limite = "----bz" + SUFFIXE
    morceaux = []
    for n, f, t, o in parties:
        fichier = '; filename="%s"' % f if f else ""
        tete = '--%s\r\nContent-Disposition: form-data; name="%s"%s\r\nContent-Type: %s\r\n\r\n' % (limite, n, fichier, t)
        morceaux.append(tete.encode() + o + b"\r\n")
    corps = b"".join(morceaux) + ("--%s--\r\n" % limite).encode()
    return corps, "multipart/form-data; boundary=" + limite


PDF = b"%PDF-1.7\n1 0 obj\n<<>>\nendobj\n%%EOF"
AUTORISATION = {"statutJuridique": "PRIVE", "numeroAutorisation": "A-2019/112", "dateAutorisation": "2019-06-01",
                "categorieAutorisation": "Clinique", "declarationSurHonneur": True}


def compte(nom, email, role, piece=None, **plus):
    donnees = {"nom": nom, "email": email, "motDePasse": "motdepasse-essai", "role": role, **plus}
    if piece is None:
        r = appel("POST", "/api/auth/inscription", donnees)
    else:
        corps, type_ = multipart([("donnees", None, "application/json", json.dumps(donnees).encode()), ("piece", "acte.pdf", "application/pdf", piece)])
        r = appel("POST", "/api/auth/inscription", brut=corps, type_=type_)
    verifier("inscription " + role, r[0] == 200, r)
    r = appel("POST", "/api/auth/verification-code", {"email": email, "code": code_recu(email)})
    verifier("activation " + role, r[0] == 200, r)


def png():
    bloc = lambda t, d: struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))
    return (b"\x89PNG\r\n\x1a\n" + bloc(b"IHDR", struct.pack(">IIBBBBB", 400, 300, 8, 2, 0, 0, 0))
            + bloc(b"IDAT", zlib.compress(b"".join(b"\0" + b"\xc8\x10\x2e" * 400 for _ in range(300)))) + bloc(b"IEND", b""))


r = appel("GET", "/api/profil")
verifier("sans session : 401", r[0] == 401, r)
verifier("en-tête anti-cadre", r[2].get("X-Frame-Options") == "DENY", dict(r[2]))
r = appel("GET", "/api/profil", plus={"X-Forwarded-Proto": "https", "X-Forwarded-For": "41.202.1.1"})
verifier("proxy de Render reconnu", r[2].get("Strict-Transport-Security"), dict(r[2]))
verifier("documentation fermée", appel("GET", "/v3/api-docs")[0] == 404)
verifier("ancien compte public inutilisable", connexion("coordinateur@bloodzone.fr", "Coordo123!")[0] == 401)

COORDO = {"email": "coordination@essai.cm", "motDePasse": "motdepasse-coordination"}
r = appel("POST", "/api/auth/connexion", COORDO)
verifier("coordinateur : code demandé", r[0] == 200 and r[1]["codeRequis"] and not r[1].get("token"), r)
r = appel("POST", "/api/auth/connexion", {**COORDO, "code": code_recu(COORDO["email"])})
verifier("coordinateur connecté", r[0] == 200 and r[1].get("token"), r)
coordo = r[1]["token"]

hopital, donneur = f"hopital{SUFFIXE}@essai.cm", f"donneur{SUFFIXE}@essai.cm"
r = appel("POST", "/api/auth/inscription", {"nom": "Sans acte", "email": f"sansacte{SUFFIXE}@essai.cm", "motDePasse": "motdepasse-essai",
                                           "role": "ETABLISSEMENT", "nomEtablissement": "Sans acte", "ville": "Douala", "telephone": "600000001"})
verifier("établissement sans acte refusé", r[0] == 400, r)
compte("Responsable", hopital, "ETABLISSEMENT", piece=PDF, nomEtablissement="Hôpital essai", ville="Yaoundé", telephone="600000000",
       autorisation=AUTORISATION)
u = next(x for x in appel("GET", "/api/coordinateur/utilisateurs", jeton=coordo)[1] if x["email"] == hopital)
r = connexion(hopital)
verifier("établissement en attente : connexion pour suivre le dossier", r[0] == 200 and r[1].get("token"), r)
h = r[1]["token"]
verifier("en attente : espace fermé", appel("GET", "/api/etablissement/tableau-de-bord", jeton=h)[0] == 400)
r = appel("GET", "/api/etablissement/dossier", jeton=h)
verifier("dossier visible par l'établissement", r[0] == 200 and r[1]["pieceDeposee"] and r[1]["statutValidation"] == "EN_ATTENTE", r)
r = appel("GET", "/api/coordinateur/verifications", jeton=coordo)
verifier("dossier à vérifier", r[0] == 200 and any(x["utilisateurId"] == u["id"] for x in r[1]), r)
r = appel("GET", f"/api/coordinateur/etablissements/{u['id']}/autorisation", jeton=coordo)
verifier("document lisible par le coordinateur, sans cache", r[0] == 200 and r[1] == PDF and "no-store" in (r[2].get("Cache-Control") or "")
         and r[2].get("Content-Type", "").startswith("application/pdf"), dict(r[2]))
verifier("document fermé à l'établissement", appel("GET", f"/api/coordinateur/etablissements/{u['id']}/autorisation", jeton=h)[0] == 403)
r = appel("PUT", f"/api/coordinateur/etablissements/{u['id']}/valider", {"nomEtVilleConformes": True}, coordo)
verifier("validation refusée sans les cinq contrôles", r[0] == 400, r)
CONTROLES = {"nomEtVilleConformes": True, "numeroEtDateConformes": True, "cachetEtSignatureLisibles": True,
             "appelEtablissementFait": True, "delegationConsulteeOuSansDoute": True}
r = appel("PUT", f"/api/coordinateur/etablissements/{u['id']}/valider", CONTROLES, coordo)
verifier("établissement accepté après vérification", r[0] == 204, r)
journal = appel("GET", "/api/coordinateur/journal", jeton=coordo)[1]
verifier("consultation du document journalisée", any(e["action"] == "AUTORISATION_CONSULTEE" for e in journal), journal[:5])

corps, type_ = multipart([("photo", "facade.png", "image/png", png())])
r = appel("PUT", "/api/etablissement/photo", brut=corps, jeton=h, type_=type_)
verifier("photo de la façade envoyée", r[0] == 200 and r[1]["photoEtablissementMiseAJour"] and not r[1]["photoEtablissementValidee"], r)
profil_h = r[1]
verifier("photo cachée avant accord", appel("GET", f"/api/public/etablissements/{profil_h['etablissementId']}/photo")[0] == 404)
verifier("photo approuvée", appel("PUT", f"/api/coordinateur/etablissements/{u['id']}/photo/approuver", {}, coordo)[0] == 204)
r = appel("GET", f"/api/public/etablissements/{profil_h['etablissementId']}/photo")
verifier("photo publique après accord", r[0] == 200 and r[1][:3] == b"\xff\xd8\xff", r[0])
r = appel("GET", "/api/public/etablissements")
verifier("annuaire des hôpitaux", r[0] == 200 and any(x["id"] == profil_h["etablissementId"] and x["autorisationVerifiee"] and x["photoMiseAJour"] for x in r[1]), r)

compte("Donneur", donneur, "DONNEUR", ville="yaounde")
d = connexion(donneur)[1]["token"]
r = appel("PUT", "/api/profil", {"groupeSanguin": "O-", "dateNaissance": "1995-05-05"}, d)
verifier("profil", r[0] == 200 and r[1]["groupeSanguin"] == "O-", r)
limite = datetime.date.today() + datetime.timedelta(days=5)
r = appel("POST", "/api/etablissement/demandes-urgentes", {"groupeSanguinRecherche": "O+", "quantiteNecessaire": 2, "niveauUrgence": "ELEVEE", "dateLimite": f"{limite}T18:00:00"}, h)
verifier("demande publiée", r[0] == 200 and r[1]["donneursManquants"] == 2, r)
demande = r[1]
verifier("donneur prévenu", appel("GET", "/api/notifications/non-lues", jeton=d)[1]["total"] == 1)
verifier("lien public", appel("GET", "/api/public/demandes/" + demande["codePartage"])[0] == 200)
r = appel("GET", "/api/public/demandes")
verifier("demande visible sur l'accueil", r[0] == 200 and any(x["code"] == demande["codePartage"] for x in r[1]), r)
jour = str(datetime.date.today() + datetime.timedelta(days=2))
lieu = demande["profilEtablissementId"]
r = appel("GET", f"/api/donneur/etablissements/{lieu}/creneaux?date={jour}", jeton=d)
verifier("créneaux", r[0] == 200 and len(r[1]) == 16, r)
r = appel("POST", "/api/donneur/rendez-vous", {"profilEtablissementId": lieu, "demandeUrgenteId": demande["id"], "dateRendezVous": jour, "creneauHoraire": "09:30", "viaPartage": True}, d)
verifier("rendez-vous", r[0] == 200, r)
r = appel("PUT", f"/api/etablissement/rendez-vous/{r[1]['id']}/confirmer", {"statut": "CONFIRME"}, h)
verifier("confirmation", r[0] == 200, r)
r = appel("GET", "/api/public/activite")
verifier("activité publique sans nom", r[0] == 200 and {"RESERVATION", "DEMANDE_OUVERTE"} <= {x["type"] for x in r[1]}
         and all(set(x) <= {"type", "groupeSanguin", "ville", "code", "date"} for x in r[1]), r)
r = appel("GET", "/api/public/statistiques")
verifier("statistiques publiques", r[0] == 200 and r[1]["venusParPartage"] >= 1 and r[1]["villes"] >= 1, r)
r = appel("PUT", "/api/etablissement/stock/O%2B", {"quantitePoches": 7}, h)
verifier("stock", r[0] == 200 and r[1]["quantitePoches"] == 7, r)
photo = b'--ZZ\r\nContent-Disposition: form-data; name="photo"; filename="p.png"\r\nContent-Type: image/png\r\n\r\n' + png() + b"\r\n--ZZ--\r\n"
r = appel("PUT", "/api/profil/photo", jeton=d, brut=photo, type_="multipart/form-data; boundary=ZZ")
verifier("photo envoyée", r[0] == 200 and r[1]["photoMiseAJour"], r)
r = appel("GET", "/api/profil/photo", jeton=d)
verifier("photo relue", r[0] == 200 and r[1][:2] == b"\xff\xd8", r[0])
for nom, chemin, jeton in [("donneur", "/api/donneur/tableau-de-bord", d), ("établissement", "/api/etablissement/tableau-de-bord", h), ("réseau", "/api/coordinateur/tableau-de-bord", coordo), ("journal", "/api/coordinateur/journal", coordo)]:
    r = appel("GET", chemin, jeton=jeton)
    verifier("tableau " + nom, r[0] == 200 and r[1], r)
verifier("rôles étanches", appel("GET", "/api/coordinateur/journal", jeton=d)[0] == 403)
verifier("injection SQL refusée", connexion("' OR '1'='1", "' OR '1'='1")[0] == 401)
verifier("essais limités", [connexion(donneur, "faux")[0] for _ in range(6)] == [401] * 5 + [429])
r = appel("POST", "/api/public/contact", {"nom": "Essai", "email": "essai@essai.cm", "sujet": "Partenariat", "message": "Message envoyé par le test automatique."})
verifier("message de contact", r[0] == 200, r)
r = appel("GET", "/api/coordinateur/messages", jeton=coordo)
verifier("message lu par le coordinateur", r[0] == 200 and r[1] and r[1][0]["sujet"] == "Partenariat", r)
verifier("renvoi de code muet", appel("POST", "/api/auth/renvoi-code", {"email": "inconnu@essai.cm"})[0] == 200)
verifier("déconnexion partout", appel("POST", "/api/profil/deconnexion-partout", {}, d)[0] == 200 and appel("GET", "/api/profil", jeton=d)[0] == 401)
partant = f"partant{SUFFIXE}@essai.cm"
compte("Partant", partant, "DONNEUR", ville="douala")
p = connexion(partant)[1]["token"]
r = appel("POST", "/api/profil/suppression", {"motDePasse": "motdepasse-essai", "confirmation": "SUPPRIMER"}, p)
verifier("suppression du compte", r[0] == 200, r)
verifier("compte supprimé inutilisable", connexion(partant)[0] == 401 and appel("GET", "/api/profil", jeton=p)[0] == 401)
print("Parcours complet réussi")
