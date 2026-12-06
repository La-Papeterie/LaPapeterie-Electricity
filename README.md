<div align="center">

# ⚡ La Papeterie — Electricity Age

**Produisez, stockez et distribuez de l’électricité avec des câbles, des générateurs et des machines intégrées à Create.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.x-E04E14)
![Create](https://img.shields.io/badge/Create-6.0.0%2B-8A5CF6)
![Java](https://img.shields.io/badge/Java-17-007396)
![Version](https://img.shields.io/badge/version-0.1.1-6C5CE7)

</div>

---

## Sommaire

- [Fonctionnalités](#-fonctionnalités)
- [Installation](#-installation)
- [Prise en main](#-prise-en-main)
- [Mesures et sécurité](#-mesures-et-sécurité)
- [Commandes et configuration](#-commandes-et-configuration)
- [Compiler depuis les sources](#-compiler-depuis-les-sources)
- [La suite La Papeterie](#-la-suite-la-papeterie)
- [Crédits et licence](#-crédits-et-licence)

## ✨ Fonctionnalités

Le mod ajoute un réseau électrique simulé avec tension, courant, puissance, câblage et machines alimentées.

### Production et stockage
- **Dynamos Create** 50 V et 200 V : produisent de l’électricité à partir de l’énergie mécanique.
- **Générateurs à combustible** 50 V et 200 V : fournissent de l’électricité en consommant du carburant lorsqu’ils alimentent effectivement le réseau.
- **Panneaux solaires** : leur production dépend de la visibilité du ciel et de son obscurcissement.
- **Batterie** : stocke l’énergie électrique et peut la restituer au réseau.

### Transport et utilisation
- Câbles de **basse tension (50 V)** et de **moyenne tension (200 V)**.
- Variantes de câbles fins pour les installations posées sur les surfaces.
- **Four électrique** alimenté par le réseau, avec traitement des recettes de cuisson vanilla.
- **Multimètre** pour mesurer la tension, le courant et la puissance sur les câbles et les machines.
- Onglet créatif dédié aux blocs et objets du mod.

### Simulation et sécurité
- Réseau simulé : tension, courant et puissance calculés pour chaque nœud.
- Échauffement des câbles au-delà de leur courant maximal (20 A, 15 A pour les câbles fins).
- Claquage de l’isolant au-delà de 130 % de la tension nominale du câble.

### Textures
- Six niveaux de qualité (16 à 512 px) choisis avec La Papeterie - Qualité, dont des textures Réaliste dessinées en 512 px.

## 📦 Installation

| Composant | Version | Requis ? |
|---|---|---|
| Minecraft | 1.20.1 | Oui |
| Minecraft Forge | 47.x | Oui |
| [Create](https://www.curseforge.com/minecraft/mc-mods/create) | 6.0.0 ou plus récent | **Oui** |

1. Installez Create 6.x dans une instance Minecraft 1.20.1 avec Forge 47.x.
2. Téléchargez [`electricity-0.1.1.jar`](../../releases/latest) depuis les [Releases](../../releases).
3. Placez le JAR dans `mods/` du client et du serveur.
4. En multijoueur, installez des versions compatibles des dépendances des deux côtés.

## 🎮 Prise en main

1. Placez une dynamo Create ou un générateur pour produire de l’énergie.
2. Reliez la source, les câbles et les machines à alimenter avec les blocs électriques adaptés.
3. Ajoutez une batterie pour stocker l’énergie, selon votre installation.
4. Utilisez le **multimètre** sur un câble ou une machine pour relever les valeurs du réseau.
5. Consultez les interfaces des machines pour leurs états et options.

Les tensions nominales des câbles et des machines comptent : choisissez le réseau correspondant à votre installation.

## 🔌 Mesures et sécurité

- Les câbles sont conçus pour des niveaux de tension et courants maximum différents; respectez leurs valeurs nominales.
- Le multimètre affiche notamment tension, courant et puissance; sur un câble, il permet également de consulter sa limite de courant et son échauffement.
- Une surtension importante et persistante peut déclencher la logique de protection des nœuds électriques. Prenez en compte les valeurs du réseau lorsque vous raccordez vos machines.

## 💬 Commandes et configuration

Aucune commande ou configuration dédiée n’est déclarée par Electricity Age. Les blocs, les câbles, le multimètre et les interfaces des machines sont les outils de gestion du réseau.

### 🖼️ Qualité des textures

> **Réaliste** : textures redessinées de zéro en 512 px (formes, matières et relief dessinés), dans `lapapeterie_quality/realistic/`. Les textures d'atlas des modèles OBJ et les photos sont repeintes zone par zone (contours lisses, matières).

Les textures sont en **64x64 par défaut** (qualité Moyenne). Avec [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite), chaque joueur choisit la qualité de ce mod : très basse (16x16), basse (32x32), moyenne (64x64), haute (128x128), très haute (256x256) ou ultra (512x512).
Les textures d'origine sont gardées dans `src/main/resources/lapapeterie_quality/very_low/` (16x16) et `low/` (32x32) ; une texture faite à la main pour un niveau se range dans `lapapeterie_quality/<niveau>/assets/...`. Les autres niveaux sont générés par La Papeterie - Qualité.
Pour repasser une texture ajoutée en 64x64 : `java tools/Upscale64.java .` (l'original est sauvegardé automatiquement dans le bon niveau).

## 🛠️ Compiler depuis les sources

Prérequis : **JDK 17**.

```bash
# Windows
./gradlew.bat build

# Linux / macOS
./gradlew build
```

Le JAR est généré dans `build/libs/`.

## 🧩 La suite La Papeterie

La Papeterie est une suite de mods développée par **Bready**, en collaboration avec **Yahiito**. Les projets restent indépendants : leurs dépendances sont indiquées dans chaque dépôt.

| Mod | Auteur | Description |
|---|---|---|
| [La Papeterie - ArchitectureCraft](https://github.com/Bready214/LaPapeterie-ArchitectureCraft) | Bready | Portage 1.20.1 d'ArchitectureCraft : toits, colonnes, arches, fenêtres, escaliers… |
| [La Papeterie - Casino](https://github.com/Bready214/LaPapeterie-Casino) | Bready | Jetons de casino et caisse de change pour MineVegas Casino. |
| [La Papeterie - CinemaTV](https://github.com/Bready214/LaPapeterie-CinemaTV) | Bready | Écrans de cinéma et télévisions avec un OS intégré et un navigateur web. |
| [La Papeterie - ColonyLife](https://github.com/Bready214/LaPapeterie-ColonyLife) | Bready | Citoyens MineColonies vivants : discussions par IA, mémoire, affinité. |
| [La Papeterie - EarthHudFix](https://github.com/Bready214/LaPapeterie-EarthHudFix) | Bready | Masque les lignes de debug d'Earth Platform quand l'écran F3 est fermé. |
| [La Papeterie - Économie](https://github.com/Yahiito/LaPapeterie-Economie) | Yahiito | Euros, comptes bancaires, cartes bancaires avec code, distributeurs. |
| [La Papeterie - Electricity](https://github.com/Bready214/LaPapeterie-Electricity) | Bready | Électricité réaliste : volts, ampères, câbles, générateurs, batteries et machines. |
| [La Papeterie - EssentialsX](https://github.com/Yahiito/LaPapeterie-EssentialsX) | Yahiito | Commandes essentielles (téléportation, admin, chat, modération) avec rôles et permissions. |
| [La Papeterie - FlenixRoads](https://github.com/Bready214/LaPapeterie-FlenixRoads) | Bready | Portage 1.20.1 de FlenixRoads : routes à hauteur variable, peintures au sol, trottoirs. |
| [La Papeterie - MalisisDoors](https://github.com/Bready214/LaPapeterie-MalisisDoors) | Bready | Portage 1.20.1 de MalisisDoors : portes animées et coulissantes, rideaux, digicode… |
| [La Papeterie - MinePhone](https://github.com/Bready214/LaPapeterie-MinePhone) | Bready | Téléphones fonctionnels : carte SIM, appels, messages, photos, store d'applications, MineChats. |
| [La Papeterie - MTR](https://github.com/Yahiito/LaPapeterie-MTR) | Yahiito | Addon Minecraft Transit Railway : rails tout droit et rapides, styles de voie, rames, écrans et annonces de gare. |
| [La Papeterie - NoCraft](https://github.com/Yahiito/LaPapeterie-NoCraft) | Yahiito | Désactivation des recettes de craft en jeu, par recette ou par mod. |
| [La Papeterie - PersoManager](https://github.com/Bready214/LaPapeterie-PersoManager) | Bready | Création et personnalisation du personnage (taille, carrure, tête, couleur, nom RP). |
| [La Papeterie - Qualité](https://github.com/Yahiito/LaPapeterie-Qualite) | Yahiito | Un seul écran pour choisir la qualité des textures de chaque mod, de 16x16 à 512x512. |
| [La Papeterie - Temps](https://github.com/Yahiito/LaPapeterie-Temps) | Yahiito | Calendrier du monde, heure et saisons. |
| [La Papeterie - Véhicules](https://github.com/Yahiito/LaPapeterie-Vehicules) | Yahiito | Addon Immersive Vehicles : stations-service, radars, avis de contravention, cartes grises. |
| [La Papeterie - WorldGuard](https://github.com/Yahiito/LaPapeterie-WorldGuard) | Yahiito | Régions protégées avec flags, membres et règles pour chaque mod installé. |

## 📄 Crédits et licence

Recréation 1.20.1 inspirée d’**Electrical Age**. Licence indiquée par le projet : **LGPL-3.0 pour le code** et **CC BY-NC-SA 3.0 pour les assets Electrical Age**. Consultez les fichiers de licence et crédits du dépôt avant toute redistribution ou réutilisation des ressources.
