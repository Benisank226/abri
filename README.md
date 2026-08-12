# Abri — squelette de projet Android

## Pour ouvrir le projet sur ton HP ProBook

1. Décompresse ce dossier où tu veux (ex. `C:\Projets\Abri`).
2. Ouvre Android Studio → **Open** → sélectionne le dossier `Abri`.
3. Laisse Gradle synchroniser (première synchro un peu longue, ça télécharge les dépendances).
4. **Avant de lancer un build**, il manque volontairement deux choses (voir ci-dessous) — le projet ne compilera pas tel quel.

## Ce qui manque encore, volontairement (prochaines étapes à valider ensemble)

1. **Polices** — `Type.kt` référence des fichiers `.ttf` (Space Grotesk, Inter, IBM Plex Mono) qui doivent être
   téléchargés depuis Google Fonts et placés dans `app/src/main/res/font/`. Je peux te donner la liste exacte
   des fichiers à ce moment-là.
2. **Icône de lancement** (`ic_launcher`) — à générer une fois le logo validé (voir le prompt logo qu'on a préparé).
3. **`ContactsReader`** — la classe qui lit le répertoire via `ContentResolver` (`RawContacts`/`Data`) n'existe pas
   encore. C'est la première brique de logique métier à écrire.
4. **`AuthRepository` et `ContactRepository`** — pas encore créés, ils feront le lien entre Retrofit/Room et les écrans.
5. **`SyncWorker.doWork()`** — actuellement vide (`Result.success()` uniquement), en attente de `ContactsReader`
   et des repositories.
6. **Backend Flask** — à développer en parallèle ; l'URL dans `RetrofitClient.kt` pointe vers
   `http://10.0.2.2:5000/`, qui correspond à `localhost` de ta machine hôte vue depuis l'émulateur Android Studio.

## Structure du projet

```
app/src/main/java/com/abri/app/
├── AbriApplication.kt        Point d'entrée : Room, sync périodique, ContentObserver
├── MainActivity.kt           Point d'entrée Compose
├── navigation/                Graphe de navigation (5 écrans de la maquette)
├── ui/theme/                  Couleurs, typographie, thème (tokens de la maquette)
├── ui/screens/                Un dossier par écran : onboarding, auth, dashboard, settings
├── data/local/                Room : entités + DAO (contacts, téléphones, emails, état de sync)
├── data/remote/                Retrofit : API, DTOs
├── data/repository/           (à créer) — couche qui orchestre local + remote
└── sync/                       ContentObserver, SyncWorker, normalisation des numéros
```

## Prochaine étape suggérée

Écrire `ContactsReader` — lecture du répertoire Android via `ContentResolver` sur
`ContactsContract.RawContacts` / `ContactsContract.Data`, avec conversion vers les entités Room ci-dessus.
