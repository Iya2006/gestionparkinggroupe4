-- 1. Nettoyage des tarifs existants
DELETE FROM tarifs;

-- 2. S'assurer que les types de véhicules existent (avec ignore pour éviter doublons)
INSERT IGNORE INTO types_vehicules (id_type, nom_type) VALUES 
(1, 'Voiture'),
(2, 'Moto'),
(3, 'Camion'),
(4, 'Van'),
(5, 'Bus');

-- 3. Insertion des Nouveaux Tarifs PROPRES (Uniques et Horaires)
-- Voiture : 5 000 / h
INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) 
VALUES ('Tarif Horaire Voiture', 1, 'HORAIRE', 5000.00, 60, CURRENT_DATE, 1);

-- Moto : 2 000 / h
INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) 
VALUES ('Tarif Horaire Moto', 2, 'HORAIRE', 2000.00, 60, CURRENT_DATE, 1);

-- Camion : 30 000 / h
INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) 
VALUES ('Tarif Horaire Camion', 3, 'HORAIRE', 30000.00, 60, CURRENT_DATE, 1);

-- Van : 15 000 / h (Nouveau)
INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) 
VALUES ('Tarif Horaire Van', 4, 'HORAIRE', 15000.00, 60, CURRENT_DATE, 1);

-- Bus : 30 000 / h
INSERT INTO tarifs (nom_tarif, id_type_vehicule, type_tarif, montant, duree_minutes, date_debut, actif) 
VALUES ('Tarif Horaire Bus', 5, 'HORAIRE', 30000.00, 60, CURRENT_DATE, 1);

-- Vérification
SELECT * FROM tarifs;
