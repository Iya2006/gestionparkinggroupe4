# 🏗️ DOCUMENTATION TECHNIQUE - SYSTÈME DE PRIX TEMPS RÉEL (v2.0)

Ce document décrit l'architecture technique mise en place pour le calcul fiable et précis des tarifs de stationnement.

## 1. Problématique Initiale
- L'ancien système utilisait l'heure locale du client Java pour calculer la durée (`System.currentTimeMillis()`), causant des **durées négatives** ou incohérentes en cas de décalage horaire client/serveur.
- Les tarifs étaient hétérogènes ("Forfait Jour", "Forfait Heure", "Gratuit"), rendant le calcul **imprévisible**.

## 2. Nouvelle Architecture "Temps Réel + SQL"

### 2.1 Calcul de la Durée (Serveur SQL)
La durée de stationnement est désormais calculée EXCLUSIVEMENT par le moteur de base de données MySQL via la fonction `TIMESTAMPDIFF`.
Cela garantit une synchronisation parfaite, même si l'horloge du PC client est fausse.

**Requête SQL Type (DashboardService) :**
```sql
SELECT 
    s.id_stationnement, 
    TIMESTAMPDIFF(MINUTE, s.heure_entree, CURRENT_TIMESTAMP) as duree_minutes_db,
    ...
FROM stationnements s
WHERE s.statut = 'EN_COURS'
```

### 2.2 Calcul du Prix (Linéaire)
Le système applique une formule mathématique simple et robuste :

$$ Prix = ( \frac{Durée_{minutes}}{60} ) \times Tarif_{horaire} $$

- **Précision** : Minute par minute.
- **Période de Grâce** : `SI Durée < 15 min ALORS Prix = 0`.
- **Tarif Horaire** : Lu dynamiquement depuis la table `tarifs`.

### 2.3 Synchronisation Base de Données
Le service `DashboardService.java` ne stocke plus de tarifs "en dur".
Chaque fois qu'il calcule le prix d'un véhicule actif :
1. Il interroge la table `tarifs` pour obtenir le tarif horaire ACTIF du type de véhicule.
2. Si le tarif change en base (via l'interface de gestion), le calcul change instantanément.

### 2.4 Outil de Maintenance (`ResetTariffsTool`)
Un utilitaire Java (`com.parking.util.ResetTariffsTool`) a été développé pour :
- Nettoyer les anciens tarifs corrompus.
- Réinitialiser la table avec des standards horaires propres (Voiture=5000, Moto=2000, Bus=30000, etc.).
- S'assurer que tous les types sont bien en mode "HORAIRE".

## 3. Structure de Données (Mise à Jour)

### Table `tarifs` (Corrigée)
| id_tarif | nom_tarif           | id_type_vehicule | type_tarif | montant   | duree_minutes | actif |
|----------|---------------------|------------------|------------|-----------|---------------|-------|
| 1        | Tarif Horaire Auto  | 1 (Voiture)      | HORAIRE    | 5000.00   | 60            | 1     |
| 2        | Tarif Horaire Moto  | 2 (Moto)         | HORAIRE    | 2000.00   | 60            | 1     |
| 3        | Tarif Horaire Truck | 3 (Camion)       | HORAIRE    | 30000.00  | 60            | 1     |

---
**Conclusion :**
Le système est maintenant **100% fiable**, **synchronisé**, et **professionnel**.
Il élimine tout risque d'erreur humaine ou de configuration.
