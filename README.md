# KNIGHTFALL SMP (Paper 1.21.11)

## État d'avancement (méthode par étapes)
- [x] 1. Structure du projet (Gradle, plugin.yml, YAML, GitHub Actions)
- [x] 2. Système d'essences (8 essences, un joueur = une essence, GUI de sélection)
- [x] 3. Système d'énergie (kills/morts PvP, min/max, bonus à 10, BossBar, ActionBar, configurable)
- [x] Puissance (points par kill/mort, /kf top) et base de données SQLite
- [ ] 4. Pouvoirs (passif + 2 actifs + ultime, cooldowns serveur, particules/sons) : à venir
- [ ] 5. Évolutions niveaux 1-3 : à venir
- [ ] 6. Autels et rituels : à venir
- [ ] 7. Autres GUI (pouvoirs, évolutions, classement, autels, admin) : à venir
- [ ] 8. Commandes /power /powers /altar /ritual /kf altar|event|boss : à venir
- [ ] 9-10. Tests sur serveur réel et JAR final

> Le code n'a PAS encore été compilé ni testé sur un serveur. Premier build : voir ci-dessous et corrige-moi les erreurs affichées.

## Compiler le JAR
Option A (sans rien installer) : envoie ce dossier sur un dépôt GitHub. L'onglet Actions compile et fournit `KnightfallSMP.jar` (artefact).
Option B (PC avec JDK 21 + Gradle) : `gradle build` puis `build/libs/KnightfallSMP.jar`.

## Installation
1. Mets `KnightfallSMP.jar` dans `plugins/` d'un serveur Paper 1.21.11 et démarre.
2. Les fichiers sont créés dans `plugins/KnightfallSMP/` : config.yml, energy.yml, essences.yml, messages.yml, database.db, players/.
3. Resource pack : héberge `KnightfallSMP-ResourcePack.zip` (ou place-le dans `server.properties` > `resource-pack` avec son sha1) et active `require-resource-pack`.

## Commandes
Joueurs : `/kf` `/kf help` `/kf top` `/essence [info|powers|stats|evolution]` `/energy`
Admin (knightfall.admin) : `/kf give|set <joueur> <essence>`, `/kf remove <joueur>`, `/kf energy <set|add|remove> <joueur> <n>`, `/kf reset <joueur>`, `/kf resetall confirm`, `/kf revive <joueur>`, `/kf stats [joueur]`, `/kf togglepowers`, `/kf toggleenergy`, `/kf invsee <joueur>`, `/kf freeze|unfreeze <joueur>`, `/kf weapon <joueur> <arme>`, `/kf reload`, `/kf debug`

## Permissions (LuckPerms)
knightfall.admin (op) · knightfall.essence (tous) · knightfall.powers (tous) · knightfall.altar (tous) · knightfall.event (op) · knightfall.bypass (op)

## Configurer une essence
Dans `essences.yml`, chaque essence (FIRE, ICE, LIGHTNING, NATURE, SHADOW, WIND, ASTRAL, EARTH) a : description, passive, active1, active2, ultimate (textes affichés dans la GUI). Particule et son sont fixés dans `Essence.java` pour l'instant. Valeurs d'énergie : `energy.yml`. Points de puissance : `config.yml`.

## Debug
`debug: true` dans config.yml ou `/kf debug` : la console logue chargements, kills et erreurs avec la trace complète.

## Resource pack
Textures animées 16x16 (4 images) : `essence_<nom>` (icône d'essence) et `power_<nom>_<passive|a1|a2|ult>` (icône de capacité). Elles sont appliquées via le composant `item_model` (`knightfall:essence_fire`, ...). Le menu utilise déjà les 8 icônes d'essence.

## Armes légendaires
8 armes (une par essence) donnables avec `/kf weapon <joueur> <arme>` (Tab pour la liste). Textures et modèles dans le resource pack (`weapon_<id>`). Les effets spéciaux (feu, givre, foudre...) ne sont pas encore codés : l'objet existe, avec nom, lore et texture.
