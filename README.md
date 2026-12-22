# Calisthenics System – Awakening

Application Android native de calisthénie, pensée pour fonctionner hors ligne.

## Première version
- Tableau de bord façon RPG : niveau, XP et progression.
- Programme de démarrage sur 30 jours.
- Séance quotidienne avec validation des exercices.
- Sauvegarde locale de la progression sur l'appareil.
- Compilation APK Debug automatique avec GitHub Actions.

## Générer l'APK
1. Ouvrir l'onglet **Actions** du dépôt.
2. Sélectionner **Build Android APK**.
3. Lancer **Run workflow** (ou pousser un commit).
4. Télécharger l'artefact `Calisthenics-Awakening-debug-apk` à la fin du workflow.

## Développement
Projet Android natif en Kotlin et Jetpack Compose.
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Compile SDK 35
- Min SDK 26

Cette première livraison constitue une base fonctionnelle. Les prochaines versions pourront ajouter animations, sons, statistiques détaillées, profils et progression annuelle.
