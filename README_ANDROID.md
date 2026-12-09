# Point-Radio Android App (Kotlin + Jetpack Compose + Media3)

Επίσημο native Android project μόνο με την αρχική σελίδα του Point-Radio, έτοιμο για αυτόματο build σε **.apk** μέσω **GitHub Actions** (χωρίς Android Studio) ή τοπικά στο **Android Studio**.

## Τρόπος 1: Αυτόματο APK χωρίς Android Studio (GitHub Actions)
1. Δημιουργήστε ένα νέο repository στο [github.com](https://github.com/new).
2. Αποσυμπιέστε το `point-radio-android.zip` και ανεβάστε **όλα τα αρχεία & φακέλους** (μαζί με τον φάκελο `.github/workflows/build-apk.yml`) στο repository.
3. Ανοίξτε την καρτέλα **Actions** του repository στο GitHub — μέσα σε ~2–3 λεπτά θα ολοκληρωθεί το build και κάτω από το **Artifacts** θα βρείτε το **`point-radio-debug-apk`** έτοιμο για κατέβασμα και εγκατάσταση στο κινητό Android!

## Τρόπος 2: Μέσω Android Studio
1. Αποσυμπιέστε το `point-radio-android.zip` σε έναν φάκελο (π.χ. `PointRadioAndroid`).
2. Ανοίξτε το **Android Studio** -> **Open** και επιλέξτε τον φάκελο.
3. Περιμένετε 1–2 λεπτά να ολοκληρωθεί το **Gradle Sync** και πατήστε **Build -> Generate APKs** ή **Run**.
