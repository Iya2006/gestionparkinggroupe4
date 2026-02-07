# Manuel d'Utilisation - Système de Gestion de Parking

## 📋 Table des Matières

1. [Vue d'ensemble du système](#vue-densemble-du-système)
2. [Rôles et privilèges](#rôles-et-privilèges)
3. [Connexion au système](#connexion-au-système)
4. [Interface principale](#interface-principale)
5. [Modules et fonctionnalités](#modules-et-fonctionnalités)
6. [Guide par rôle](#guide-par-rôle)

---

## 🎯 Vue d'ensemble du système

Le **Système de Gestion de Parking** est une application JavaFX complète permettant de gérer efficacement un parking avec plusieurs zones, types de véhicules, et tarifs. Le système offre :

- **Gestion en temps réel** des places de parking
- **Suivi des entrées/sorties** de véhicules
- **Gestion des paiements** avec plusieurs modes
- **Rapports et statistiques** détaillés
- **Gestion multi-utilisateurs** avec contrôle d'accès
- **Historique complet** des activités

### Architecture du système

- **Base de données** : MySQL 8.0+
- **Interface** : JavaFX avec design moderne
- **Sécurité** : Authentification BCrypt, gestion de sessions
- **Zones** : 3 zones (A, B, C) avec 100 places totales
- **Types de véhicules** : Voiture, Moto, Camion, Van, Bus

---

## 👥 Rôles et privilèges

Le système définit **3 rôles utilisateurs** avec des privilèges spécifiques :

### 1. ADMINISTRATEUR 👑

**Accès complet au système** - Peut tout faire

#### Privilèges exclusifs :
- ✅ Gestion des utilisateurs (créer, modifier, supprimer)
- ✅ Gestion des tarifs
- ✅ Gestion des zones et places de parking
- ✅ Accès aux paramètres système
- ✅ Toutes les fonctionnalités des autres rôles

#### Menus disponibles :
- Tableau de bord
- Gestion utilisateurs
- Gestion tarifs
- Gestion zones / places
- Paramètres
- Entrée véhicule
- Sortie véhicule
- Rapports & Statistiques
- Historique Activités

---

### 2. CAISSIER 💰

**Gestion des opérations quotidiennes**

#### Privilèges :
- ✅ Enregistrer l'entrée des véhicules
- ✅ Traiter la sortie et les paiements
- ✅ Consulter le tableau de bord
- ❌ Pas d'accès à la gestion des utilisateurs
- ❌ Pas d'accès aux rapports détaillés

#### Menus disponibles :
- Tableau de bord
- Entrée véhicule
- Sortie véhicule

---

### 3. GESTIONNAIRE 📊

**Consultation et analyse**

#### Privilèges :
- ✅ Consulter tous les rapports et statistiques
- ✅ Voir l'historique des activités
- ✅ Consulter le tableau de bord
- ❌ Pas d'accès aux opérations de caisse
- ❌ Pas d'accès à la gestion des utilisateurs

#### Menus disponibles :
- Tableau de bord
- Rapports & Statistiques
- Historique Activités

---

## 🔐 Connexion au système

### Écran de connexion

L'écran de connexion est le point d'entrée du système.

#### Champs requis :
- **Identifiant** : Votre nom d'utilisateur
- **Mot de passe** : Votre mot de passe sécurisé

#### Compte par défaut :
```
Identifiant : admin
Mot de passe : Admin@123
Rôle : ADMINISTRATEUR
```

#### Processus de connexion :

1. Saisir votre identifiant
2. Saisir votre mot de passe
3. Cliquer sur **"Se connecter"**
4. Le système vérifie vos identifiants
5. Redirection vers le tableau de bord adapté à votre rôle

#### Sécurité :

- Les mots de passe sont **hashés avec BCrypt**
- La session est enregistrée dans `SessionManager`
- L'heure de dernière connexion est mise à jour
- Toutes les connexions sont journalisées

---

## 🏠 Interface principale

### Structure du dashboard

Après connexion, vous accédez au **dashboard principal** composé de :

#### 1. Barre latérale gauche (Menu)

- **Logo et nom de l'application** en haut
- **Menu de navigation** adapté à votre rôle
- **Bouton de déconnexion** en bas

#### 2. En-tête supérieur

- **Message de bienvenue** : "Bienvenue, [Prénom] [Nom]"
- **Badge de rôle** : Affiche votre rôle actuel
- **Photo de profil** (si configurée)

#### 3. Zone de contenu centrale

Affiche le contenu du module sélectionné :
- Tableau de bord (par défaut)
- Formulaires de saisie
- Tableaux de données
- Graphiques et statistiques

---

## 📦 Modules et fonctionnalités

### 1. 📊 Tableau de bord (Tous les rôles)

**Accès** : Menu "Tableau de bord"

#### Vue d'ensemble en temps réel

**Cartes statistiques** :
- 🅿️ **Places libres** : Nombre de places disponibles
- 🚗 **Places occupées** : Nombre de places prises
- 🔢 **Véhicules actuels** : Véhicules en stationnement
- 💵 **Recettes du jour** : Total des paiements aujourd'hui

#### Filtres de période

Sélectionnez la période d'analyse :
- Aujourd'hui
- Cette semaine
- Ce mois
- Cette année
- Période personnalisée (avec sélection de dates)

#### Graphiques interactifs

1. **Revenus horaires** (Graphique en barres)
   - Affiche les revenus par heure
   - Permet d'identifier les heures de pointe

2. **Occupation par zone** (Graphique en barres)
   - Compare l'occupation des zones A, B, C
   - Taux d'occupation en pourcentage

3. **Types de véhicules** (Graphique circulaire)
   - Distribution : Voiture, Moto, Camion, etc.
   - Pourcentages visuels

4. **Tendance des revenus** (Graphique linéaire)
   - Évolution des revenus sur la période
   - Tendances à la hausse/baisse

#### Statistiques détaillées

- Durée moyenne de stationnement
- Revenu moyen par véhicule
- Taux d'occupation global
- Top 3 des zones performantes

#### Actions disponibles

- 🔄 **Rafraîchir** : Actualiser les données
- 📄 **Exporter PDF** : Générer un rapport PDF
- 📊 **Exporter Excel** : Exporter vers Excel
- ⛶ **Plein écran** : Mode plein écran

---

### 2. 🚗 Entrée véhicule (Admin + Caissier)

**Accès** : Menu "Entrée véhicule"

#### Fonctionnalité

Enregistre l'arrivée d'un véhicule dans le parking.

#### Formulaire d'entrée

**Informations véhicule** :
- **Immatriculation** (obligatoire) : Ex: AB-1234-CD
- **Type de véhicule** : Voiture, Moto, Camion, Van, Bus
- **Marque** : Ex: Toyota, Honda
- **Modèle** : Ex: Corolla, Civic
- **Couleur** : Ex: Blanc, Noir

**Informations propriétaire** :
- **Nom du propriétaire** : Nom complet
- **Téléphone** : Numéro de contact

**Sélection de place** :
- **Zone** : A, B, ou C
- **Place** : Liste des places libres dans la zone

#### Processus

1. Saisir l'immatriculation
2. Remplir les informations du véhicule
3. Sélectionner une zone
4. Choisir une place libre
5. Cliquer sur **"Enregistrer l'entrée"**
6. Un ticket est généré automatiquement
7. La place devient "OCCUPÉE"

#### Résultat

- Création d'un enregistrement dans `stationnements`
- Création/mise à jour du véhicule dans `vehicules`
- Génération d'un ticket avec QR code
- Journalisation de l'action

---

### 3. 🚪 Sortie véhicule (Admin + Caissier)

**Accès** : Menu "Sortie véhicule"

#### Fonctionnalité

Traite la sortie d'un véhicule et le paiement.

#### Recherche du véhicule

**Méthodes de recherche** :
- Par **immatriculation**
- Par **numéro de place**
- Par **scan du ticket** (QR code)

#### Informations affichées

Une fois le véhicule trouvé :
- Immatriculation
- Type de véhicule
- Numéro de place
- Heure d'entrée
- Durée de stationnement
- **Montant à payer** (calculé automatiquement)

#### Calcul du tarif

Le système applique le tarif selon :
- Type de véhicule
- Durée de stationnement
- Tarif horaire ou forfait

Exemple :
```
Voiture - Tarif horaire : 500 GNF/heure
Durée : 3h 30min
Montant = 4 × 500 = 2000 GNF
```

#### Dialogue de paiement

**Informations** :
- Montant dû
- Mode de paiement (Espèces, Carte bancaire, Mobile Money, Chèque)
- Montant payé
- Montant rendu (calculé automatiquement)

**Actions** :
- **Valider le paiement** : Enregistre et libère la place
- **Imprimer le reçu** : Génère un reçu de paiement
- **Annuler** : Ferme sans enregistrer

#### Résultat

- Mise à jour du stationnement (statut = TERMINÉ)
- Enregistrement du paiement
- Libération de la place (statut = LIBRE)
- Génération du reçu
- Journalisation

---

### 4. 👤 Gestion utilisateurs (Admin uniquement)

**Accès** : Menu "Gestion utilisateurs"

#### Vue d'ensemble

Tableau listant tous les utilisateurs avec :
- Identifiant
- Nom complet
- Rôle
- Statut (ACTIF, INACTIF, SUSPENDU)
- Date de création
- Dernière connexion

#### Actions disponibles

**Boutons de la barre d'outils** :
- ➕ **Nouvel utilisateur** : Créer un compte
- ✏️ **Modifier** : Modifier l'utilisateur sélectionné
- 🗑️ **Supprimer** : Supprimer l'utilisateur
- 🔄 **Activer/Suspendre** : Changer le statut
- 🔑 **Réinitialiser mot de passe** : Générer un nouveau mot de passe
- 🔍 **Rechercher** : Filtrer la liste

#### Créer un utilisateur

**Formulaire** :
- Identifiant (unique)
- Mot de passe (minimum 8 caractères)
- Nom
- Prénom
- Email (optionnel)
- Téléphone (optionnel)
- Rôle (ADMINISTRATEUR, CAISSIER, GESTIONNAIRE)
- Statut (ACTIF, INACTIF, SUSPENDU)
- Photo de profil (optionnel)

**Validation** :
- Identifiant unique
- Mot de passe fort recommandé
- Tous les champs obligatoires remplis

#### Modifier un utilisateur

- Impossible de modifier l'identifiant
- Pas besoin de ressaisir le mot de passe
- Possibilité de changer le rôle et le statut

#### Supprimer un utilisateur

- Confirmation requise
- Impossible de supprimer son propre compte
- Suppression définitive

#### Statistiques utilisateurs

Affiche :
- Total d'utilisateurs
- Utilisateurs actifs
- Utilisateurs inactifs
- Utilisateurs suspendus
- Créations ce mois
- Répartition par rôle

---

### 5. 💵 Gestion tarifs (Admin uniquement)

**Accès** : Menu "Gestion tarifs"

#### Vue d'ensemble

Tableau des tarifs avec :
- Nom du tarif
- Type de véhicule
- Type de tarif (HORAIRE, FORFAIT_JOUR, etc.)
- Montant
- Période de validité
- Statut (Actif/Inactif)

#### Types de tarifs

1. **HORAIRE** : Tarif par heure
2. **FORFAIT_JOUR** : Forfait journée (24h)
3. **FORFAIT_SEMAINE** : Forfait semaine
4. **FORFAIT_MOIS** : Forfait mensuel

#### Créer/Modifier un tarif

**Champs** :
- Nom du tarif
- Type de véhicule
- Type de tarif
- Montant (en GNF)
- Durée en minutes (pour forfaits)
- Date de début
- Date de fin (optionnel)
- Actif (oui/non)

#### Gestion

- Activer/Désactiver un tarif
- Historique des tarifs
- Tarifs par type de véhicule

---

### 6. 🅿️ Gestion zones/places (Admin uniquement)

**Accès** : Menu "Gestion zones / places"

#### Onglet Zones

**Liste des zones** :
- Nom de la zone (A, B, C)
- Description
- Capacité totale
- Places libres
- Places occupées
- Taux d'occupation
- Statut (ACTIVE, INACTIVE, MAINTENANCE)

**Actions** :
- Créer une nouvelle zone
- Modifier une zone
- Changer le statut
- Voir les places de la zone

#### Onglet Places

**Liste des places** avec filtres :
- Numéro de place
- Zone
- Type (STANDARD, HANDICAPE, MOTO, VIP)
- Statut (LIBRE, OCCUPEE, RESERVEE, HORS_SERVICE)

**Actions** :
- Créer des places
- Modifier le type
- Mettre hors service
- Réserver une place

#### Types de places

- **STANDARD** : Place normale
- **HANDICAPE** : Réservée PMR
- **MOTO** : Pour deux-roues
- **VIP** : Places premium

---

### 7. 📈 Rapports & Statistiques (Admin + Gestionnaire)

**Accès** : Menu "Rapports & Statistiques"

#### Sections disponibles

**1. Statistiques générales**
- Revenus totaux par période
- Nombre de véhicules traités
- Durée moyenne de stationnement
- Taux d'occupation moyen

**2. Historique détaillé des sessions**

Tableau complet avec :
- Immatriculation
- Type de véhicule
- Place
- Heure d'entrée
- Heure de sortie
- Durée
- Montant payé
- Mode de paiement
- Agent

**Filtres** :
- Par date
- Par type de véhicule
- Par zone
- Par statut

**3. Analyse par zone**
- Performance de chaque zone
- Revenus par zone
- Taux d'occupation

**4. Analyse par type de véhicule**
- Répartition des véhicules
- Revenus par type

**5. Analyse des paiements**
- Répartition par mode de paiement
- Espèces vs Carte vs Mobile Money

#### Export des rapports

- **PDF** : Rapport formaté
- **Excel** : Données brutes pour analyse
- **Impression** : Impression directe

---

### 8. 📜 Historique Activités (Admin + Gestionnaire)

**Accès** : Menu "Historique Activités"

#### Fonctionnalité

Journal complet de toutes les actions effectuées dans le système.

#### Informations enregistrées

- **Utilisateur** : Qui a fait l'action
- **Action** : Type d'action (LOGIN, USER_CREATE, PAYMENT, etc.)
- **Module** : Partie du système concernée
- **Description** : Détails de l'action
- **Date et heure** : Horodatage précis
- **Adresse IP** : IP de l'utilisateur

#### Types d'actions journalisées

- `LOGIN` / `LOGOUT` : Connexions/déconnexions
- `USER_CREATE` / `USER_UPDATE` / `USER_DELETE` : Gestion utilisateurs
- `VEHICLE_ENTRY` / `VEHICLE_EXIT` : Entrées/sorties
- `PAYMENT` : Paiements
- `TARIFF_CREATE` / `TARIFF_UPDATE` : Gestion tarifs
- `ZONE_CREATE` / `ZONE_UPDATE` : Gestion zones

#### Filtres disponibles

- Par utilisateur
- Par module
- Par type d'action
- Par période
- Recherche textuelle

#### Utilité

- **Audit** : Traçabilité complète
- **Sécurité** : Détection d'actions suspectes
- **Analyse** : Comprendre l'utilisation du système

---

### 9. ⚙️ Paramètres (Admin uniquement)

**Accès** : Menu "Paramètres"

#### Configuration système

**Informations générales** :
- Nom du parking
- Logo de l'application
- Devise (GNF par défaut)
- Email de contact
- Téléphone de contact

**Paramètres de tarification** :
- Durée de grâce (minutes gratuites)
- Arrondi des montants

**Thème de l'interface** :
- Clair
- Sombre

**Sauvegarde et maintenance** :
- Nettoyer l'historique ancien
- Exporter la configuration

---

## 📖 Guide par rôle

### Guide ADMINISTRATEUR

En tant qu'administrateur, vous gérez l'ensemble du système.

**Tâches quotidiennes** :
1. Vérifier le tableau de bord
2. Superviser les opérations
3. Gérer les utilisateurs si besoin
4. Ajuster les tarifs selon la demande

**Tâches hebdomadaires** :
1. Consulter les rapports
2. Analyser les performances
3. Vérifier l'historique des activités

**Tâches mensuelles** :
1. Réviser les tarifs
2. Gérer les zones et places
3. Nettoyer l'historique ancien

---

### Guide CAISSIER

En tant que caissier, vous gérez les opérations quotidiennes.

**Workflow d'une journée** :

1. **Connexion**
   - Se connecter au système
   - Vérifier le tableau de bord

2. **Entrée de véhicule**
   - Client arrive
   - Enregistrer les informations
   - Attribuer une place
   - Remettre le ticket

3. **Sortie de véhicule**
   - Client revient
   - Scanner/saisir l'immatriculation
   - Vérifier le montant
   - Encaisser le paiement
   - Remettre le reçu
   - Libérer la place

4. **Fin de journée**
   - Vérifier les recettes
   - Se déconnecter

---

### Guide GESTIONNAIRE

En tant que gestionnaire, vous analysez les performances.

**Tâches principales** :

1. **Analyse quotidienne**
   - Consulter le tableau de bord
   - Vérifier les revenus du jour
   - Identifier les tendances

2. **Rapports hebdomadaires**
   - Générer les rapports de la semaine
   - Analyser l'occupation par zone
   - Comparer avec la semaine précédente

3. **Rapports mensuels**
   - Rapport complet du mois
   - Analyse des types de véhicules
   - Recommandations d'amélioration

4. **Audit**
   - Consulter l'historique des activités
   - Vérifier la conformité des opérations

---

## 🎨 Apparence du système

### Design moderne

- **Interface épurée** avec design premium
- **Couleurs harmonieuses** et professionnelles
- **Animations fluides** pour une meilleure UX
- **Graphiques interactifs** avec JavaFX Charts
- **Icônes FontAwesome** pour la navigation

### Responsive

- Adaptation à différentes résolutions
- Mode plein écran disponible
- Redimensionnement intelligent

---

## 🔒 Sécurité

### Authentification

- Mots de passe hashés avec **BCrypt**
- Rounds de hashage configurables
- Session sécurisée avec `SessionManager`

### Contrôle d'accès

- Vérification des rôles à chaque action
- Menu adapté au rôle de l'utilisateur
- Impossible d'accéder aux fonctions non autorisées

### Traçabilité

- Toutes les actions sont journalisées
- Enregistrement de l'IP et de l'horodatage
- Historique complet consultable

---

## 📞 Support

Pour toute question ou problème :

- **Email** : contact@parking.com
- **Téléphone** : +224 XXX XXX XXX
- **Administrateur système** : Contacter l'administrateur de votre parking

---

## 📝 Notes importantes

1. **Ne partagez jamais votre mot de passe**
2. **Déconnectez-vous toujours après utilisation**
3. **Vérifiez toujours les montants avant validation**
4. **Sauvegardez régulièrement les rapports importants**
5. **Signalez toute anomalie à l'administrateur**

---

**Version du manuel** : 1.0  
**Date de création** : Janvier 2026  
**Système** : Parking Management System v1.0
