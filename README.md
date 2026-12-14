# Spendo Setup Stick

Configuratie-app voor de **Z100 / AE100** Android POS-terminal (ZCS).

## Doel
- Eenvoudig WiFi instellen via USB-stick
- Minimale setup uitvoeren
- Aanmelden bij Spendo Cashgenic software
- Klaarzetten voor latere upgrade via het Windows-programma

## Gebruik op de Z100/AE100
1. Download de nieuwste APK uit de [Releases](https://github.com/Europat64/Spendo-Setup-Stick/releases) of uit de Actions-artifacts.
2. Zet de APK op een USB-stick.
3. Steek de USB-stick in de Z100.
4. Open de bestandsbeheerder en installeer de APK (sta onbekende bronnen toe indien nodig).
5. Start **Spendo Setup Stick**.
6. Vul WiFi-gegevens en Spendo-server in → de app doet de rest.

## Bouwen
De APK wordt automatisch gebouwd via GitHub Actions bij elke push naar `main`.

Lokaal bouwen:
```bash
./gradlew assembleRelease
```

APK komt in `app/build/outputs/apk/release/`.

## Configuratie
Pas in de app de server-URL van jullie Spendo Cashgenic aan. De registratie-endpoint kan in `MainActivity.kt` worden aangepast.
