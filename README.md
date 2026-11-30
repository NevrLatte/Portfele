# Portfele

Aplikacja na Androida do śledzenia oszczędności podzielonych na portfele (cele). Dla każdego portfela zapisujesz wpłaty, wypłaty i wyceny, a aplikacja liczy aktualną wartość, zysk lub stratę i postęp celu. Kwoty w obcych walutach są przeliczane po kursach Narodowego Banku Polskiego.

## Funkcje

- **Konto użytkownika** (Firebase Authentication): rejestracja i logowanie e-mailem i hasłem, reset hasła mailem, wylogowanie w Ustawieniach. Sesja jest zapamiętywana, więc po restarcie nie trzeba logować się ponownie. Portfele nadal leżą lokalnie na telefonie.
- **Portfele** z nazwą, walutą (PLN, EUR, USD, GBP, CHF) i opcjonalnym celem. Przy tworzeniu można podać początkowy stan portfela.
- **Wpisy:** wpłata, wypłata, wycena (faktyczny stan portfela).
  - Wpłaty i wypłaty mogą być w innej walucie niż portfel. Są przeliczane po kursie NBP z dnia wpisu (w weekend lub święto po kursie z ostatniego dnia roboczego). Kurs i przeliczona kwota zapisują się razem z wpisem.
- **Wartość portfela** = ostatnia wycena + późniejsze wpłaty − późniejsze wypłaty.
- **Zysk** = wartość − (suma wpłat − suma wypłat), także w procentach.
- **Lista portfeli** pokazuje sumę w PLN po bieżących kursach i wykres kołowy składu portfeli.
- **Tryb prywatności** (kwoty wyświetlane jako `•••••`):
  - przycisk z ikoną oka,
  - **czujnik zbliżeniowy:** zasłonięcie góry telefonu ukrywa kwoty na czas zasłonięcia,
  - **akcelerometr:** potrząśnięcie telefonem włącza lub wyłącza ukrywanie (z krótką wibracją),
  - każdy czujnik można wyłączyć w Ustawieniach.
- **Praca offline:** dane leżą lokalnie, a ostatnie kursy są zapamiętane w bazie. Bez internetu aplikacja pokazuje baner i korzysta z zapisanych kursów.
- Jasny i ciemny motyw.

## Technologie

| Obszar | Biblioteka |
|---|---|
| Język, UI | Kotlin 2.2, Jetpack Compose (BOM 2026.02.01), Material 3 |
| Nawigacja | Navigation Compose 2.10 (trasy `@Serializable`) |
| Stan | ViewModel + `StateFlow` (lifecycle 2.11) |
| Baza danych | Room 2.8 (KSP) |
| Sieć | Retrofit 3 + kotlinx.serialization, OkHttp |
| Kursy walut | API NBP, tabela A (`https://api.nbp.pl/`) |
| Logowanie | Firebase Authentication (BoM 34.19.0) |
| Testy | JUnit 4 (JVM), AndroidX Test (instrumentacyjne, Room in-memory) |

Kwoty są trzymane jako `Long` w groszach/centach, a kursy jako `BigDecimal`, żeby uniknąć błędów zaokrągleń typu `Double`.

## Architektura

```
com.kacper.portfele
├── domain
│   ├── model        Wallet, Entry, CurrencyCode, CurrentRates, AppError, LoadResult
│   └── logic        czyste funkcje: summarizeWallet, convertMinor, compositionPercents
├── data
│   ├── local        Room: encje, DAO, PortfeleDatabase, mappery
│   ├── remote/nbp   Retrofit: NbpApi, DTO, mappery, mapowanie błędów
│   ├── repository   WalletRepository (Room), ExchangeRateRepository (NBP + cache w Room)
│   ├── network      NetworkMonitor (ConnectivityManager)
│   ├── settings     SettingsRepository (SharedPreferences)
│   ├── auth         AuthRepository (Firebase Authentication)
│   └── sensor       PrivacySensors, ShakeDetector
└── ui
    ├── login, walletlist, walletdetails, walletform, entryform, settings
    ├── navigation   AppNavHost, trasy, bezpieczna nawigacja
    ├── common       ikony, formatowanie kwot, komunikaty błędów
    └── theme        kolory, typografia
```

- **Zależności** tworzy ręcznie `AppContainer`, a trzyma je `PortfeleApp` (klasa `Application`).
- **Ekrany:** każdy ma bezstanowy `Screen` (podglądy w Android Studio), `ViewModel` z `StateFlow` oraz `Destination`, który łączy jedno z drugim.
- **Room** jest jedynym źródłem prawdy. DAO zwracają `Flow`, więc ekrany odświeżają się same po każdej zmianie w bazie.
- **Błędy sieci** (brak internetu, timeout, brak kursu dla daty, błąd serwera, zła odpowiedź) są zamieniane na `AppError` i pokazywane jako czytelne komunikaty po polsku.
- **Czujniki** działają tylko wtedy, gdy aplikacja jest na ekranie: `MainActivity.onStart`/`onStop` je włącza i wyłącza.

## Uruchomienie

1. Android Studio (testowane na wersji 2026.2.1), JDK z Android Studio.
2. `File → Open` → folder projektu.
3. W [konsoli Firebase](https://console.firebase.google.com/) utwórz projekt, dodaj aplikację Android `com.kacper.portfele`, pobierz `google-services.json` do folderu `app/` i włącz metodę logowania **E-mail/hasło** (Authentication → Sign-in method). Bez tego pliku projekt się nie zbuduje.
4. Poczekaj na Gradle Sync.
5. Uruchom konfigurację `app` na emulatorze lub telefonie (minSdk 26, Android 8.0+).

Przy pierwszym uruchomieniu załóż konto na ekranie logowania. Potem aplikacja startuje pusta, a pierwszy portfel dodajesz przyciskiem „+”.

## Testy

- **Jednostkowe (JVM):** `app/src/test`, czyli logika wyceny, przeliczanie walut, mappery, repozytorium kursów z fałszywym API, wykrywanie potrząśnięcia, walidacja formularza logowania. Uruchomienie: prawy przycisk na `app/src/test/java` → **Run 'Tests in…'**. Testy na żywym API NBP (`NbpLiveTest`) są domyślnie pominięte (`@Ignore`).
- **Instrumentacyjne:** `app/src/androidTest`, czyli baza Room, repozytorium portfeli i ustawienia. Wymagają włączonego emulatora lub telefonu.

### Czujniki na emulatorze

- **Zbliżeniowy:** `⋯` (Extended controls) → **Virtual sensors → Additional sensors → Proximity**. Wartość 0 oznacza „zasłonięty”.
- **Potrząśnięcie:** najpewniej na prawdziwym telefonie. Na emulatorze możesz spróbować w terminalu:
  ```
  adb emu sensor set acceleration 30:0:0; adb emu sensor set acceleration 0:9.8:0; adb emu sensor set acceleration 30:0:0; adb emu sensor set acceleration 0:9.8:0
  ```

## Źródło danych

Kursy średnie z tabeli A Narodowego Banku Polskiego: [api.nbp.pl](https://api.nbp.pl/).
