-- Rejoué sans risque à chaque démarrage, avant Hibernate.
-- Les contraintes d'origine refuseraient les nouveaux statuts (EN_ANALYSE, ABSENT, ...).
ALTER TABLE IF EXISTS dons DROP CONSTRAINT IF EXISTS dons_statut_validation_check;
ALTER TABLE IF EXISTS rendez_vous_dons DROP CONSTRAINT IF EXISTS rendez_vous_dons_statut_check;
ALTER TABLE IF EXISTS notifications DROP CONSTRAINT IF EXISTS notifications_type_check;
ALTER TABLE IF EXISTS historique_emails DROP CONSTRAINT IF EXISTS historique_emails_type_check;
