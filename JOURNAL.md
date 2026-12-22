# Journal des modifications - LaPapeterie-Electricity-main

Entrées les plus récentes en haut. Voir `CLAUDE.md` : lire après chaque pull, compléter après chaque push.

## 22/12/2026 - Version 1.1.0 (Bready, avec Claude) : Electricity réécrit pour Fabric

- Nouveau projet autonome dans `fabric/` (voir `fabric/README.md`). Le code Forge de la racine reste en 0.2.2 et n'est plus développé.
- **Réseau 230 V** (`grid/`, testé par JUnit) : dynamo Create, solaire, batterie, câbles cachés dans les murs, tableau à disjoncteurs, interrupteurs, prises. Sauvegarde à part des blocs.
- **Éclairage** : 14 luminaires, ampoules LED ou halogène, fondus réglables, lumière colorée calculée sur l'image (`client/LightPass`, avec ou sans shaders).
- **Quality of Life** : appli « Ambiance », régie de cinéma, lumière des lasers et projecteurs. Tout est ici, par mixins (`compat/mixin`, `require = 0`) : un renommage de `CinemaServer.lights/device/detect/release`, `CinemaScreen.devices`, `Fx.cone/ray/clip` ou `ClubDeviceRenderer.renderDevice` coupe le lien sans erreur. À revérifier à chaque version.
- Anciennes lampes de cinéma : retirées des recettes et de l'onglet créatif, identifiants gardés, la mallette les remplace.
- À ne pas casser : tout travail au chargement d'un chunk passe par `Grid.later`, sinon le serveur se fige.
- Vérifié en jeu : circuits, disjoncteurs, fondus, coupures, redémarrage, régie de cinéma, Iris, pack complet, démarrage sans Quality of Life.
- **Non testé** : deux joueurs, fabrication en survie, lumières sur une vraie musique, cordon d'un meuble MrCrayfish, mallette vers une salle de cinéma.
- À regarder : dans le pack complet, une salle avec tous les effets de scène passe de 109 à 55 images par seconde.

## 21/12/2026 - Documentation (Yahiito, avec Claude)

- README : la suite présente La Papeterie - Quality of Life à la place des cinq mods réunis (Multimédia, PersoManager, Économie, Véhicules, Temps). Aucun changement de code.

## Reprise du journal (historique récent tiré de git)

- 15/12/2026 - Yahiito : Electricity 0.2.2 : textures 64x64 seulement, les autres définitions passent par les packs La Papeterie
- 14/12/2026 - Yahiito : README : MinePhone et CinemaTV réunis dans Multimédia and More
- 06/12/2026 - Yahiito : README : fonctionnalités complètes par thème, ajout de La Papeterie - Temps
- 04/12/2026 - Yahiito : Version 0.2.1
- 04/12/2026 - Yahiito : Réaliste : textures redessinées de zéro
- 04/12/2026 - Yahiito : Textures Réaliste faites à l'avance (512 px, matières par face des modèles 3D)
- 04/12/2026 - Yahiito : Textures redessinées pour les 6 niveaux de qualité (16 à 512 px)
- 04/12/2026 - Yahiito : Noms « La Papeterie - X », niveaux de qualité (very_low/low), suite : ajout de La Papeterie - Qualité
- 04/12/2026 - Yahiito : Version 0.2.0 : textures 64x64
- 04/12/2026 - Yahiito : Textures 64x64 par défaut (originales gardées dans lapapeterie_quality/low)
