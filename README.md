# Spendo Setup Stick

**Kant-en-klare configuratie-app voor de Z100 / AE100 Android POS-terminal (ZCS).**

Zorgt voor een vlotte minimale setup via USB-stick:
1. WiFi instellen (of huidige overnemen)
2. Aanmelden bij Spendo Cashgenic
3. Apparaat klaarzetten voor upgrade via jullie Windows-programma

## Snelle start op de Z100/AE100

1. Download de nieuwste APK:
   - Ga naar **Actions** → laatste succesvolle "Build APK" → download het artifact
   - Of wacht tot er een Release is aangemaakt
2. Zet de `.apk` op een USB-stick (FAT32 aanbevolen)
3. Steek de USB-stick in een USB-poort van de Z100
4. Open de bestandsbeheerder (of Settings → Storage) en installeer de APK
   - Sta "Onbekende bronnen" / "Installeren van onbekende apps" toe als daarom wordt gevraagd
5. Start **Spendo Setup Stick**
6. Controleer/vul in:
   - WiFi SSID (wordt automatisch overgenomen als er al een verbinding is)
   - Wachtwoord
   - Spendo server URL
   - Apparaat-ID (wordt automatisch gegenereerd)
7. Druk op **Setup uitvoeren**
8. Wacht tot je het groene ✅ ziet
9. Upgrade daarna naar de laatste versie via jullie Windows Spendo Cashgenic programma

## Wat de app doet
- Detecteert huidige WiFi
- Stelt WiFi in (WPA of open)
- Wacht kort tot de verbinding stabiel is
- Stuurt een registratie naar `{server}/api/register` met device-info
- Geeft duidelijke status in het Nederlands
- Schakelt de knop tijdelijk uit tijdens de setup

## Aanpassen
Pas de registratie-URL of payload aan in `MainActivity.kt` → functie `registerDevice()` als jullie API anders is.

## Bouwen
APK wordt automatisch gebouwd via GitHub Actions bij elke push naar `main`.

Lokaal:
```bash
./gradlew assembleRelease
```

---

Gemaakt voor een vlotte first-time setup van de Z100/AE100 bij Spendo Cashgenic.
