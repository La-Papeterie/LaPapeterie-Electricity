# La Papeterie - Electricity (Fabric 1.20.1)

Installation électrique réaliste en 230 V : production avec Create ou le soleil, câbles cachés dans les murs, tableau à disjoncteurs, interrupteurs, prises et éclairage connecté au téléphone.

Projet Fabric autonome, réécrit depuis zéro : il ne partage pas le code Forge de la racine, qui n'est plus développé.

## Dépendances

| Mod | Requis ? | Sert à |
|---|---|---|
| Fabric API, Create 6 | Oui | Dynamo |
| Refurbished Furniture (MrCrayfish) | Non | Meubles alimentés par nos câbles et nos prises |
| La Papeterie - Quality of Life | Non | Appli « Ambiance » du téléphone, Wi-Fi de la box, régie de cinéma, lumière colorée des lasers et projecteurs |
| Indium (si Sodium est installé) | Conseillé | Couleurs des lampes et câbles cachés dessinés dans le chunk |

## Monter une installation

1. **Produire.** Dynamo : 24 W par tour/minute, de 8 à 256 tr/min, pour 8 unités de contrainte par tour/minute. Panneau solaire : 220 W en plein soleil, moins le matin, le soir et sous la pluie.
2. **Stocker.** Batterie murale : 10 kWh, 5 kW. Batteries et panneaux solaires voisins se raccordent entre eux.
3. **Câbler.** Un clic avec un bloc plein cache le câble : il prend l'apparence du bloc. Les appareils muraux se raccordent par leur dos, les plafonniers par le dessus.
4. **Protéger.** Un tableau par logement, n'importe où sur le réseau. Il trouve seul les appareils ; clique sur « » » puis sur un disjoncteur pour en changer un de circuit.
5. **Éclairer.** Visse une ampoule dans chaque luminaire. Avec la mallette, clique sur l'interrupteur puis sur ses lampes. Pour une lampe à poser, clique sur la prise puis sur la lampe (6 blocs au plus).

| Câble | Couleur | Courant admissible | Usage |
|---|---|---|---|
| 1,5 mm² | Jaune | 16 A | Éclairage |
| 2,5 mm² | Rouge | 24 A | Prises |
| 6 mm² | Marron | 40 A | Four |
| 25 mm² | Torsade des trois | 100 A | Arrivée, entre les sources et le tableau |

## Comportement

- **Tension** : elle baisse avec la longueur des câbles, et quand la demande dépasse la production. Sous 160 V, les appareils s'arrêtent.
- **Disjoncteurs** : 10, 16, 20 ou 32 A. Ils sautent selon la surcharge : tout de suite au-delà de sept fois leur calibre, en quelques secondes ou dizaines de secondes sinon.
- **Câbles** : ils chauffent si le disjoncteur est trop gros pour leur section. Ils fument à 95 °C et fondent à 160 °C ; le mur qui les cachait reste en place.
- **Outils** : multimètre et mallette montrent le réseau à travers les murs, coloré par circuit, avec le sens du courant.
- **Temps** : l'énergie suit l'heure du monde (un tick = 3,6 s).
- Le réseau est sauvegardé à part : le courant traverse les chunks déchargés. Une dynamo déchargée garde sa dernière puissance.

## Ampoules

| Ampoule | Puissance | Réglages |
|---|---|---|
| LED connectée | 9 W | Couleur, blanc de 2 000 à 6 500 K, intensité, durée d'allumage et d'extinction (0 à 20 s) |
| Halogène blanc chaud | 42 W | 2 800 K |
| Halogène blanc froid | 42 W | 4 300 K |

Corniche LED et bande LED de marche ont leurs LED intégrées (5 W par bloc). Une ligne de blocs qui se touchent s'alimente par un seul câble et se règle comme une seule lampe.

La couleur teinte vraiment les murs, sans les traverser. Elle est calculée sur l'image, donc sans dépendre d'un pack de shaders.

## Appli « Ambiance »

À télécharger dans le Store du téléphone, connecté au Wi-Fi d'une box. « Ajouter » trouve les ampoules LED alimentées à moins de 40 blocs de la box. Chaque ampoule appartient à une seule box : les voisins ne la voient pas. Pièces, intensité, couleurs, blancs, fondus et douze scènes. Près de son cinéma ou de sa boîte de nuit, le gérant a aussi l'onglet « Salles » : niveaux de la salle et des allées, rideau, ambiances, couleur et mode des effets de scène.

## Cinéma et boîte de nuit (Quality of Life)

- Nos luminaires suivent la régie : fondu au noir au début du film, pause, générique. Ils restent alimentés par le réseau et gardent leur couleur.
- Une lampe posée dans une salle, devant l'écran, la rejoint toute seule. Pour celles déjà posées : bouton « Relier toutes les lampes de la salle » du logiciel de gestion, ou mallette : Maj + clic sur l'ordinateur, puis sur les lampes.
- Les quatre lampes de cinéma de Quality of Life restent disponibles, sans câble. Un clic de mallette les remplace par les nôtres, avec leur salle, leur groupe et leur couleur. Il reste à les câbler.
- Lasers, lyres, projecteurs, boules à facettes, stroboscopes, néons et dalles colorent les surfaces qu'ils touchent, en rythme. Tout se fait ici par mixins (`compat/mixin`), sans toucher à Quality of Life.
- Les blocs lumineux des autres mods de la suite ont une couleur fixe : `client/FixedLights`. Immersive Vehicles a son propre éclairage, laissé tel quel.

## Meubles de MrCrayfish

- Un câble qui touche un meuble électrique l'alimente (circuit « Cuisine » par défaut).
- La prise murale est une source : relie-la aux meubles avec sa clé.
- Leur consommation compte sur le disjoncteur : 2 200 W pour une cuisinière, 900 W pour un micro-ondes en marche.

## Développer

- `./gradlew build` (JDK 17, depuis `fabric/`) → `build/libs/`. Les jars de Create, Refurbished et Quality of Life sont lus dans `Modpacks/Fabric/Client` (`tiers` dans `gradle.properties`).
- `grid/` : `Solver`, `Net`, `Node`, `Panel` n'utilisent aucune classe de Minecraft et sont testés par `./gradlew test`.
- Modèles : `python tools/blender/etiquettes.py`, `bash tools/blender/go.sh [--vite] [noms]`, puis `python tools/gen_assets.py`. Modifier les scripts, pas les fichiers produits. `python tools/planche.py sortie.png` pour tout voir d'un coup.
- `tools/bench/` : mod de pilotage du client de test, jamais livré.
