# Plan de correction : Crash au démarrage de l'application

L'application plante immédiatement à l'ouverture à cause d'une `SecurityException`. Elle tente d'accéder aux contacts (via un `ContentObserver`) dans la classe `Application`, avant que l'utilisateur n'ait pu accorder les permissions nécessaires.

## Problème identifié
- **Cause** : `AbriApplication.onCreate()` appelle `contactsObserver.register()`.
- **Erreur** : `java.lang.SecurityException: Permission Denial: opening provider com.android.providers.contacts.ContactsProvider2 ... requires android.permission.READ_CONTACTS`.
- **Contexte** : Les permissions "dangereuses" comme la lecture des contacts doivent être accordées au runtime sur Android 6.0+.

## Changements proposés

### 1. [AbriApplication.kt](file:///C:/Users/BIENVENU/Desktop/abri/app/src/main/java/com/abri/app/AbriApplication.kt)
- **Action** : Désactiver le démarrage automatique du `ContactsObserver` dans `onCreate()`.
- **Raison** : Respecter le `TODO` déjà présent dans le code qui indique que la synchronisation ne doit démarrer qu'après une connexion réussie et, par extension, après l'obtention des permissions.
- **Modification** : Commenter ou supprimer l'appel à `contactsObserver.register()`.

### 2. [ContactsObserver.kt](file:///C:/Users/BIENVENU/Desktop/abri/app/src/main/java/com/abri/app/sync/ContactsObserver.kt) (Optionnel mais recommandé)
- **Action** : Ajouter une vérification de permission dans la méthode `register()` pour éviter un crash si elle est appelée par erreur sans permission.

## Vérification
- Déploiement de l'application sur l'appareil.
- L'application doit s'ouvrir sur l'écran d'onboarding sans planter.

Souhaitez-vous que je désactive cet appel pour corriger le démarrage ?