# Configuration Google Drive (Option A — OAuth 2.0)

Pour activer la connexion automatique **Google Drive** dans **BM-BALANCE v1.1** :

1. Ouvre [Google Cloud Console](https://console.cloud.google.com/) et crée un projet (ex. `BM-BALANCE`).
2. Active **Google Drive API** (*APIs & Services → Library → Google Drive API → Enable*).
3. Configure l'écran de consentement OAuth (*External*, mode Test, ajoute ton adresse Gmail en *Test user*).
4. Crée un identifiant OAuth **Android** (*Credentials → Create Credentials → OAuth client ID → Android*) :
   - **Package name** : `com.bm.balance`
   - **SHA-1 fingerprint** : celle de ton APK (depuis Android Studio ou `keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android`).
5. Une fois cet identifiant créé, le bouton **Continuer avec Google** dans **Menu → Google Drive** fonctionnera directement sur ton téléphone !

> En attendant la configuration OAuth, **Sauvegarde sur téléphone** permet déjà d'enregistrer/restaurer ton `.json` directement dans Google Drive via le sélecteur Android.
