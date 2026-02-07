# 🧠 Comprendre le Formulaire "Complexe"

Vous trouviez le formulaire un peu lourd. C'est normal, c'est un formulaire **Professionnel**. Voici comment le lire simplement :

## 1. La Logique "De ... À ..."
Au lieu de dire "Le prix est 5000", on dit :
- **De 0 à 60 minutes** -> C'est 5000 (Forfait)
- **De 61 à l'infini** -> C'est 3000 par heure (Horaire)

C'est cette puissance qui rend le formulaire "lourd", mais c'est ce qui permet de gérer des cas réels complexes comme dans les aéroports.

## 2. Les Champs Expliqués

| Champ | Explication Simple |
| :--- | :--- |
| **Type Véhicule** | Voiture, Moto, Camion... |
| **Nom Palier** | Un nom pour vous rappeler (ex: "Tarif Nuit", "Première Heure") |
| **Plage (Min)** | **De** quelle minute **À** quelle minute ce prix s'applique ? |
| **Montant** | Le prix à payer. |
| **Type Taux** | **FLAT** = Prix fixe (Forfait) | **HOURLY** = Prix par heure |
| **Plafond (Max)** | Le maximum qu'un client paiera par jour (ex: 25 000 GNF max). |
| **Grâce** | Le temps gratuit au début (ex: 15 min). |

## 3. Bouton Fermer
Il n'y a pas de croix "X" en haut, mais il y a un bouton **❌ Annuler** rouge en bas qui ferme la fenêtre sans rien changer. C'est plus sûr pour éviter les fermetures accidentelles.

---

# ✅ Confirmation Technique
- **Table utilisée** : `pricing_tiers` (Confirmé). L'ancienne table est ignorée.
- **Calcul** : Automatique dès qu'une voiture sort. Le système regarde la durée, trouve les paliers correspondants, et fait l'addition.

Tout est prêt pour votre présentation ! 🚀
