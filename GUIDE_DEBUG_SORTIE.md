# 🔍 GUIDE DE DEBUG - PAGE DE SORTIE

## 🎯 Problème Actuel

**Symptôme** : Les détails à droite ne se remplissent pas quand vous cliquez sur un véhicule dans la liste.

---

## ✅ Vérifications à Faire

### 1. Vérifier que la Page se Charge

**Attendu** :
- ✅ Titre "SORTIE DE VÉHICULE" visible
- ✅ Compteur "VÉHICULES ACTIFS" avec un nombre
- ✅ Tableau avec des véhicules affichés
- ✅ Barre de recherche fonctionnelle

**Si rien ne s'affiche** :
- Problème de chargement FXML
- Vérifier la console pour erreurs

### 2. Vérifier les Logs Console

**Après avoir cliqué sur un véhicule**, vous devriez voir dans la console :

```
✅ Véhicule sélectionné: GN-1234-AB
   Type: MOTO
   Zone: Zone A
   Place: A015
   Montant: 2,500 GNF
✅ Bouton 'Procéder au Paiement' activé
✅ Détails affichés avec succès
```

**Si vous ne voyez PAS ces logs** :
→ Le listener de sélection ne se déclenche pas
→ Problème dans `setupTable()`

**Si vous voyez une erreur** :
→ Un des labels est null
→ Problème d'injection FXML

### 3. Test de Sélection

**Étapes** :
1. Ouvrir la page Sortie
2. Cliquer sur une ligne du tableau
3. Observer la console
4. Observer les détails à droite

**Résultats possibles** :

| Observation | Cause Probable | Solution |
|-------------|----------------|----------|
| Aucun log dans console | Listener pas attaché | Vérifier `setupTable()` |
| Log "Véhicule null" | Données mal chargées | Vérifier `loadAllVehicles()` |
| Log erreur NullPointer | Label FXML non injecté | Vérifier fx:id dans FXML |
| Logs OK mais rien affiché | Labels null | Problème injection FXML |

---

## 🔧 Solutions par Problème

### Problème 1 : Listener ne se Déclenche Pas

**Symptôme** : Aucun log quand vous cliquez

**Cause** : Le listener dans `setupTable()` n'est pas attaché

**Solution** : Vérifier que cette ligne existe dans `initialize()` :
```java
setupTable();
```

### Problème 2 : Labels sont Null

**Symptôme** : Erreur `NullPointerException` dans les logs

**Cause** : Les `fx:id` dans le FXML ne correspondent pas aux noms des variables

**Solution** : Vérifier que dans le FXML, vous avez bien :
```xml
<Label fx:id="lblSelectedPlate" .../>
<Label fx:id="lblSelectedType" .../>
<Label fx:id="lblSelectedEntry" .../>
<Label fx:id="lblSelectedDuration" .../>
<Label fx:id="lblSelectedAmount" .../>
<Label fx:id="lblSelectedSpot" .../>
<Label fx:id="lblSelectedZone" .../>
```

### Problème 3 : Données Vides

**Symptôme** : Logs OK mais affiche "--" partout

**Cause** : Les données du véhicule sont null

**Solution** : Vérifier que `getActiveVehiclesWithRealTimePrice()` retourne des données complètes

---

## 🧪 Tests à Effectuer

### Test 1 : Vérifier Injection FXML

**Ajouter temporairement dans `initialize()`** :
```java
System.out.println("=== VÉRIFICATION INJECTION ===");
System.out.println("lblSelectedPlate: " + (lblSelectedPlate != null ? "OK" : "NULL"));
System.out.println("lblSelectedType: " + (lblSelectedType != null ? "OK" : "NULL"));
System.out.println("lblSelectedEntry: " + (lblSelectedEntry != null ? "OK" : "NULL"));
System.out.println("lblSelectedDuration: " + (lblSelectedDuration != null ? "OK" : "NULL"));
System.out.println("lblSelectedAmount: " + (lblSelectedAmount != null ? "OK" : "NULL"));
System.out.println("lblSelectedSpot: " + (lblSelectedSpot != null ? "OK" : "NULL"));
System.out.println("lblSelectedZone: " + (lblSelectedZone != null ? "OK" : "NULL"));
System.out.println("btnProcessExit: " + (btnProcessExit != null ? "OK" : "NULL"));
System.out.println("tableVehicles: " + (tableVehicles != null ? "OK" : "NULL"));
```

**Résultat attendu** : Tous doivent afficher "OK"

**Si un affiche "NULL"** :
→ Le `fx:id` dans le FXML ne correspond pas au nom de la variable Java

### Test 2 : Vérifier Listener

**Ajouter temporairement dans `setupTable()`** :
```java
tableVehicles.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
    System.out.println("🔔 LISTENER DÉCLENCHÉ!");
    System.out.println("   Ancienne sélection: " + oldVal);
    System.out.println("   Nouvelle sélection: " + newVal);
    if (newVal != null) {
        handleVehicleSelected(newVal);
    }
});
```

**Résultat attendu** : Quand vous cliquez, vous devez voir "🔔 LISTENER DÉCLENCHÉ!"

### Test 3 : Vérifier Données

**Ajouter temporairement dans `loadAllVehicles()`** :
```java
for (ActiveVehicleSession v : vehicles) {
    System.out.println("📋 Véhicule chargé:");
    System.out.println("   Plaque: " + v.getImmatriculation());
    System.out.println("   Type: " + v.getTypeVehicule());
    System.out.println("   Zone: " + v.getNomZone());
    System.out.println("   Place: " + v.getNumeroPlace());
    System.out.println("   Montant: " + v.getMontantFormate());
}
```

**Résultat attendu** : Vous devez voir toutes les données pour chaque véhicule

---

## 🚨 Erreurs Fréquentes

### Erreur 1 : "Cannot invoke setText on null object"

**Cause** : Un label n'est pas injecté

**Solution** :
1. Vérifier que le `fx:id` dans FXML correspond exactement au nom de la variable
2. Vérifier que la variable a l'annotation `@FXML`
3. Recompiler : `mvn clean compile`

### Erreur 2 : "No content in table"

**Cause** : `getActiveVehiclesWithRealTimePrice()` retourne une liste vide

**Solution** :
1. Vérifier qu'il y a des véhicules EN_COURS dans la base
2. Vérifier la requête SQL dans `DashboardService`
3. Ajouter des logs dans `getActiveVehiclesWithRealTimePrice()`

### Erreur 3 : "Button stays disabled"

**Cause** : `btnProcessExit.setDisable(false)` n'est pas appelé

**Solution** :
1. Vérifier que le listener se déclenche
2. Vérifier que `handleVehicleSelected()` est appelé
3. Vérifier les logs console

---

## 📝 Checklist de Debug

Cochez au fur et à mesure :

- [ ] Page se charge sans erreur
- [ ] Tableau affiche des véhicules
- [ ] Compteur "VÉHICULES ACTIFS" correct
- [ ] Clic sur ligne déclenche log "LISTENER DÉCLENCHÉ"
- [ ] Log "Véhicule sélectionné" apparaît
- [ ] Tous les labels sont injectés (pas NULL)
- [ ] Détails s'affichent à droite
- [ ] Bouton "Procéder au Paiement" s'active
- [ ] Champ recherche se remplit

---

## 🎯 Prochaines Étapes

1. **Relancer l'application** : `mvn javafx:run`
2. **Ouvrir la console** : Observer les logs
3. **Cliquer sur un véhicule** : Noter ce qui s'affiche
4. **Copier les logs** : Me les envoyer pour analyse

**Je suis là pour vous aider ! 🚀**
