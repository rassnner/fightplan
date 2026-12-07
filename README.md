# FightPlan

Android-App, die meinen Papier-Wochenplan fürs Muay-Thai-Training ersetzt: Trainingsplan mit Übungen, Makro-Ziele pro Tag, Gewichtsverlauf und wöchentlicher Check-in. Alles bleibt lokal auf dem Handy, es gibt kein Backend, keinen Login und keine Benachrichtigungen.

## Funktionen

- **Heute:** Tagestyp, Termine, Übungen der heutigen Einheiten (Sätze × Wdh., Hinweise), Kalorien und Makros für den heutigen Tagestyp, Eingabe des Morgengewichts
- **Woche:** Tabelle mit Schule und Training; ein Tipp auf eine Einheit zeigt ihre Übungen, darunter stehen die Regeln zu Progression und Steuerung (Double Progression, Pausen, Deload, Notbremse)
- **Gewicht:** Diagramm mit Tageswerten und 7-Tage-Schnitt, Verlust pro Woche, Taillenumfang, Anpassungsvorschläge
- **Check-in:** Schlaf, Stimmung, Libido, Infekt, Kraft, Sprunghöhe; ab 2 Warnzeichen erscheint ein roter Hinweis
- **Mehr:** Start- und Zielgewicht, Makro-Anpassungen, JSON-Export und -Import
- **Widget „FightPlan Heute“ (4×2):** Tagestyp, Kalorien und Makros des Tages, nächster Termin

Der Plan (Einheiten mit Übungen, Tagestypen mit Makro-Faktoren, Anpassungsregeln, Trainingsregeln) steht in `app/src/main/assets/plan.json`. Wenn sich der Plan ändert, reicht es, diese Datei zu bearbeiten und die App neu zu bauen.

## Rechenlogik

- Tagestypen: **Doppeltag** (Mo, Di, Do, Sa) und **Einzel- & Ruhetag** (Mi, Fr, So). Bei 78 kg ergibt das 2.995 kcal (160 g E / 465 g KH / 55 g F) bzw. 2.600 kcal (160 / 355 / 60), im Wochenschnitt etwa 2.830 kcal
- Makros = Faktor (g/kg) × aktueller 7-Tage-Schnitt, sinken also beim Abnehmen mit; kcal = 4·KH + 4·E + 9·F
- Anpassung: Verglichen wird der 7-Tage-Schnitt von heute mit dem von vor 2 Wochen. Unter 0,3 kg/Woche schlägt die App −150 kcal an Einzel- & Ruhetagen vor, über 0,8 kg/Woche +200 kcal an allen Tagen. Jede Änderung muss bestätigt werden. Danach kommt frühestens nach 14 Tagen ein neuer Vorschlag.
- Ist das Zielgewicht erreicht, schlägt die App Erhaltungskalorien vor (+350 kcal)
- Alles ist in `domain/` ohne Android-Abhängigkeiten und durch Unit-Tests abgedeckt

## Build

Voraussetzungen: JDK 17 oder neuer, Android SDK (Platform 36). Entweder liegt das Projekt in Android Studio, oder `local.properties` enthält `sdk.dir=/pfad/zum/sdk`.

```bash
./gradlew assembleDebug
```

Die APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk`.

Tests (Rechenlogik, Export/Import-Roundtrip, Datenbank-Migration, Robolectric-Smoke-Test der App):

```bash
./gradlew testDebugUnitTest
```

## Installation per ADB

1. Am Handy die Entwickleroptionen aktivieren (7× auf „Build-Nummer“ tippen) und USB-Debugging einschalten
2. Das Handy per USB verbinden und die Abfrage am Handy bestätigen
3. Installieren:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Berechtigungen

Die App braucht keine. Das Widget aktualisiert sich still über einen ungenauen Systemtimer zu Beginn und Ende jedes Termins und um 00:05. Dabei kommt keine Benachrichtigung, und das Handy wird nicht geweckt.

## Datensicherung

**Mehr → Export** schreibt Gewicht, Taille, Check-ins und Einstellungen als JSON-Datei über die Android-Dateiauswahl, zum Beispiel nach Google Drive oder in „Downloads“. **Import** ersetzt alle Daten durch den Inhalt der Datei.
