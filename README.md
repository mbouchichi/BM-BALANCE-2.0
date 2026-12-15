# BM-BALANCE (Android natif)

Application personnelle **100 % hors ligne** de suivi des avances de frais, justificatifs, bons d'avance et relevés PDF A4 (`MAD / DH`, français uniquement).

## Caractéristiques
- **Thème LG ThinQ Bleu Nuit / OLED** (`#000000`, cartes `#1E2126`, accent `#6B8AFF` / `#4F6EF7`, 4 onglets **Accueil · Avances · Bilan · Menu** avec swipe horizontal).
- **Base locale Room vierge au premier lancement** (zéro donnée de démonstration, zéro nom d'entreprise codé en dur).
- **Numérotation unique des avances** au format `JJMMAA` (`131226`, `131226-2`, ...).
- **PDF A4 natifs hors ligne** (`android.graphics.pdf.PdfDocument`) : `RELEVE DE FRAIS`, `Bilan` (mention **`Signature`** uniquement) et `Justificatifs-<ref>.pdf` sur fond blanc sans cadre.
- **ML Kit Document Scanner + OCR** (règles marocaines) + **Catégories personnalisables** avec icônes intuitives automatiques (dont `⚙️` pour les pièces détachées).
- **Corbeille 15 jours**, **PIN & Biométrie**, `FLAG_SECURE` désactivé par défaut, rappels **WorkManager J-2**, sauvegarde locale sur téléphone et **Google Drive OAuth (`drive.file`)**.

## Compiler l'APK
### Option 1 : GitHub Actions (sans PC puissant)
1. Crée un dépôt GitHub privé et importe le contenu de ce dossier.
2. Va dans **Actions → Build BM-BALANCE APK → Run workflow**.
3. Télécharge l'artefact **`BM-BALANCE-debug-apk`** et installe-le sur ton téléphone Android.

### Option 2 : Android Studio
Ouvre ce dossier avec Android Studio (JDK 17, compileSdk 35), puis **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
