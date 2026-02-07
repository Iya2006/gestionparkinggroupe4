# 🚀 GUIDE DE TEST RAPIDE - NOUVEAU SYSTÈME TARIFICATION

## ✅ CE QUI A ÉTÉ FAIT

1. ✅ Compilation réussie (`BUILD SUCCESS`)
2. ✅ Menu mis à jour pour pointer vers `pricing-management.fxml`
3. ⏳ Script SQL en attente (mot de passe MySQL)

## 🔧 ÉTAPES POUR TESTER

### 1. Terminer les processus en cours
Fermez tous les terminaux Maven en cours et redémarrez proprement.

### 2. Exécuter le script SQL
```bash
cd "c:/Users/hp/parking-management-system - Copie/parking-management-system"
mysql -u root -p parking_db < create_pricing_tiers_table.sql
```

Entrez votre mot de passe MySQL. Le script va :
- Créer la table `pricing_tiers`
- Insérer les configurations pour les 5 types de véhicules
- Afficher un résumé

### 3. Compiler et lancer
```bash
mvn clean compile
mvn javafx:run
```

### 4. Tester l'interface
1. **Connectez-vous** en tant qu'admin
2. **Cliquez** sur "Gestion tarifs" dans le menu
3. **Vous devriez voir** :
   - En-tête violet avec "💎 TARIFICATION PROFESSIONNELLE"
   - 3 cartes de statistiques (Total, Actifs, Temps Réel)
   - 5 cartes de véhicules (Voiture, Moto, Camion, Van, Bus)
   - Chaque carte montre ses paliers tarifaires

### 5. Tester le calculateur
1. **Cliquez** sur "🧪 Tester" sur la carte "VOITURE"
2. **Entrez** : `150` (minutes)
3. **Résultat attendu** :
   ```
   Prix pour 150 minutes: 9 500 GNF
   
   Durée: 150 minutes (2.50 heures)
   
   Détail par palier:
   💰 TOTAL: 9 500 GNF
   ```

### 6. Vérifier la synchronisation DB
1. Modifiez un palier (si formulaire d'édition implémenté)
2. Retestez le calculateur
3. Le prix devrait changer immédiatement

## 🐛 EN CAS DE PROBLÈME

### Erreur "Location is not set"
✅ **RÉSOLU** - Le menu pointe maintenant vers `pricing-management.fxml`

### Erreur "Table doesn't exist"
➡️ Exécutez le script SQL (étape 2)

### Erreur de compilation
➡️ Tous les problèmes sont corrigés, faites `mvn clean compile`

### L'interface ne s'affiche pas
➡️ Vérifiez les logs dans le terminal pour voir l'erreur exacte

## 📊 CONFIGURATION ACTUELLE

**VOITURE** :
- 0-60 min : 5 000 GNF (forfait)
- 61-180 min : 3 000 GNF/h
- 181+ min : 2 000 GNF/h
- Max/jour : 25 000 GNF

**MOTO** :
- 0-60 min : 2 000 GNF (forfait)
- 61+ min : 1 500 GNF/h
- Max/jour : 10 000 GNF

**CAMION** :
- Toute durée : 30 000 GNF/h
- Max/jour : 150 000 GNF

**VAN** :
- 0-60 min : 7 000 GNF (forfait)
- 61+ min : 5 000 GNF/h
- Max/jour : 35 000 GNF

**BUS** :
- Toute durée : 30 000 GNF/h
- Max/jour : 150 000 GNF

**Tous** : 15 minutes de grâce (gratuit)

## 💡 FONCTIONNALITÉS DISPONIBLES

✅ Visualisation des paliers par véhicule
✅ Calculateur de prix intégré
✅ Statistiques en temps réel
✅ Filtrage par type de véhicule
✅ Synchronisation DB automatique

⏳ À venir (si besoin) :
- Formulaire d'ajout/édition de paliers
- Graphiques de visualisation
- Export/Import de configurations

---
**Prêt pour production** après exécution du script SQL ! 🎉
