# 📘 MANUEL D'UTILISATION - GESTION DES TARIFS (PREMIUM)

Ce module permet de définir et modifier les prix du parking en temps réel.
Toute modification ici est IMMÉDIATEMENT prise en compte pour les véhicules en cours de stationnement.

## 1. Accès au Module
Depuis le menu principal, cliquez sur **"Gestion des Tarifs"**.
L'interface présente une vue "Cartes" moderne pour chaque type de véhicule configuré.

## 2. Interface Principale

L'écran affiche une carte pour chaque catégorie (Voiture, Moto, Camion, Van, Bus).
Chaque carte indique :
- **L'icône** du véhicule.
- **Le Prix Actuel** en GNF par heure (ex: 5 000 GNF / heure).
- **Le Statut** (ACTIF ou INACTIF).

## 3. Modifier un Prix
Pour changer le prix d'une catégorie (ex: passer le Bus à 40 000 GNF) :

1. Cliquez sur le bouton bleu **"Modifier le Prix"** sur la carte correspondante.
2. Une fenêtre s'ouvre.
3. Le champ **"Type de Tarif"** est verrouillé sur **"HORAIRE"** (Standardisation).
4. Le champ **"Durée"** est verrouillé sur **"60 min"**.
5. Modifiez simplement le **Montant** (ex: 40000).
6. Cliquez sur **"Enregistrer"**.

✅ **Résultat :** Le prix est mis à jour en base de données instantanément.

## 4. Activer / Désactiver un Tarif
Si vous souhaitez interdire temporairement une catégorie (ex: plus de Camions le week-end) ou juste désactiver la tarification :
- Cliquez sur le bouton **"Désactiver"** (ou "Activer") sur la carte.
- Confirmez l'action.
- Le badge passe au GRIS (Inactif) ou au VERT (Actif).

## 5. Ajouter un Nouveau Type de Tarif
Pour ajouter un tarif pour un véhicule qui n'en a pas encore (ex: Van) :
1. Cliquez sur le bouton **"➕ Nouveau Tarif"** en haut à droite.
2. Sélectionnez le **Type de Véhicule** dans la liste.
3. Entrez le **Montant**.
4. Validez.

---

# ⚠️ Règles de Gestion Importantes

1.  **Tarification Horaire Unique** : 
    Le système fonctionne désormais EXCLUSIVEMENT en mode horaire linéaire.
    - 1h = Prix Base
    - 2h = Prix Base x 2
    - 30 min = Prix Base / 2
    Les "Forfaits Journée" complexes ont été supprimés pour éviter les erreurs de calcul.

2.  **Synchronisation Temps Réel** :
    N'oubliez pas que si vous changez le prix d'une voiture de 5 000 à 10 000 GNF alors qu'une voiture est garée depuis 2h, elle paiera le NOUVEAU PRIX (20 000 GNF) à sa sortie. Le système recalcule toujours au moment du paiement.

3.  **Temps de Grâce** :
    Tout stationnement inférieur à **15 minutes** est GRATUIT (0 GNF). C'est automatique.

---
*Document généré par l'Assistant IA - Parking Management System 2.0*
