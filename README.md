# TerrariumCare

Aplikacja na Androida do prowadzenia terrariów: terraria, mieszkańcy (zwierzęta) i dziennik opieki
(karmienie, ważenie, zraszanie, pomiary temperatury i wilgotności). Dane są zapisywane lokalnie na urządzeniu.

## Spis treści

1. [Funkcje](#funkcje)
2. [Uruchomienie](#uruchomienie)
3. [Architektura](#architektura)
4. [Baza danych](#baza-danych)
5. [Przypadki użycia](#przypadki-użycia)
6. [Wymagania](#wymagania)
7. [Technologie](#technologie)
8. [Testy](#testy)
9. [Zrzuty ekranu](#zrzuty-ekranu)

Szczegółowy opis funkcji z punktu widzenia użytkownika: [docs/INSTRUKCJA.md](docs/INSTRUKCJA.md).

## Funkcje

- **Terraria:** dodawanie, edycja, usuwanie, zdjęcie, wymiary, docelowa temperatura i wilgotność.
- **Zwierzęta:** dodawanie, edycja, usuwanie, gatunek z listy pobieranej z sieci (lub własny), wymagania klimatyczne,
  przypisanie do terrarium wraz z ostrzeżeniem, jeśli warunki nie pasują.
- **Dziennik opieki:** karmienie, ważenie, zraszanie, czyszczenie, wylinka, zdrowie i pomiary. Wpis można powiązać ze
  zwierzęciem albo terrarium, a ważenie aktualizuje wagę zwierzęcia.
- **Pomiary klimatu:** szybki zapis temperatury i wilgotności w terrarium; ostatnie wartości widać na kartach.
- **Przypomnienia:** zapisywany jest termin kolejnej opieki (bez powiadomień systemowych).
- **Ustawienia:** motyw jasny, ciemny lub systemowy, informacje o aplikacji.

## Uruchomienie

Wymagania: Android Studio (aktualna stabilna wersja), JDK 17+, Android SDK 37 (minSdk 27).

1. Sklonuj repozytorium: `git clone https://github.com/KahlenAmnell/TerrariumCare.git`
2. Otwórz projekt w Android Studio i poczekaj na synchronizację Gradle.
3. Uruchom emulator lub podłącz telefon z włączonym debugowaniem USB.
4. Wybierz **Run** albo wpisz w terminalu:

```
./gradlew installDebug        # Windows: gradlew.bat installDebug
```

Plik APK: `./gradlew assembleDebug`, wynik w `app/build/outputs/apk/debug/app-debug.apk`.

Do pobrania listy gatunków potrzebne jest połączenie z internetem. Bez niego można wpisać gatunek ręcznie.

## Architektura

Warstwowy MVVM z wstrzykiwaniem zależności (Hilt):

```mermaid
flowchart LR
    UI["Ekrany Compose<br/>(ui/screens)"] --> VM["ViewModel<br/>(ui/viewmodel)"]
    VM --> REPO["Repozytoria<br/>(data/repository)"]
    REPO --> DAO["Room DAO<br/>(data/local)"]
    DAO --> DB[("SQLite")]
    REPO --> API["Retrofit<br/>(data/remote)"]
    API --> NET[("Lista gatunków<br/>JSON w sieci")]
    VM --> SET["SettingsRepository<br/>SharedPreferences"]
```

| Pakiet | Rola |
| --- | --- |
| `ui/screens`, `ui/components` | Ekrany i komponenty Jetpack Compose (Material 3) |
| `ui/viewmodel` | Stan ekranów (`StateFlow`), walidacja formularzy, zapis |
| `domain/model` | Modele prezentacyjne i reguły (np. zgodność zwierzę – terrarium, reguły zdarzeń) |
| `data/local` | Baza Room: encje, DAO, konwertery |
| `data/repository` | Dostęp do danych dla ViewModeli |
| `data/remote` | Pobieranie listy gatunków |
| `data/preferences` | Ustawienia (motyw) |
| `navigation`, `di`, `utils` | Trasy, moduły Hilt, obsługa zdjęć |

Nawigację obsługuje jeden `NavHost` w `MainContainerScreen` z dolnym paskiem (Terraria, Zwierzęta, Ustawienia).

## Baza danych

Room (SQLite). Dla wpisów dziennika `parentType` wskazuje, czy `parentId` dotyczy zwierzęcia, czy terrarium.

```mermaid
erDiagram
    TERRARIUM ||--o{ ANIMAL : "mieszka w (może być brak)"
    TERRARIUM ||--o{ LOG_ENTRY : "dotyczy"
    ANIMAL ||--o{ LOG_ENTRY : "dotyczy"

    TERRARIUM {
        long id PK
        string name
        string habitatType
        string location
        int width_depth_height
        string photoUri
        double targetTempMin_Max
        int targetHumidityMin_Max
    }
    ANIMAL {
        long id PK
        long terrariumId FK
        string name
        string species
        string birthDate
        string sex
        double currentWeight
        string joinedDate
        string photoUri
        double temperatury_i_wilgotnosc_gatunku
    }
    LOG_ENTRY {
        long id PK
        long parentId
        string parentType
        string eventType
        string date_time
        string foodType
        double amountOffered
        double measuredWeight
        double measuredTemperature
        int measuredHumidity
        string notes
        bool reminderEnabled
        string reminderDate
    }
```

Usunięcie terrarium nie usuwa zwierząt, tylko odpina je od terrarium. Zmiana schematu czyści dane
(`fallbackToDestructiveMigration`), bo aplikacja nie ma jeszcze migracji.

## Przypadki użycia

```mermaid
flowchart LR
    U(("Użytkownik"))
    U --> A["Zarządzać terrariami"]
    U --> B["Zarządzać zwierzętami"]
    U --> C["Dodać wpis opieki"]
    U --> D["Zapisać pomiar klimatu"]
    U --> E["Przejrzeć dziennik opieki"]
    U --> F["Zmienić motyw"]
    B --> B1["Przypisać do terrarium<br/>(kontrola zgodności)"]
    B --> B2["Wybrać gatunek z listy online"]
    C --> C1["Włączyć przypomnienie"]
    C --> C2["Zaktualizować wagę"]
```

## Wymagania

**Funkcjonalne**

- CRUD terrariów i zwierząt; dodawanie wpisów dziennika i pomiarów.
- Walidacja formularzy (pola wymagane, zakresy temperatury, wilgotności, wagi, daty).
- Pięć odrębnych obszarów: lista terrariów, szczegóły terrarium, lista zwierząt, profil zwierzęcia, formularze i ustawienia.
- Trwałość danych po restarcie (Room, SharedPreferences).
- Komunikaty o błędach: nieudane pobranie gatunków (z ponowieniem), błędne dane formularzy, ostrzeżenia o niezgodności warunków.

**Niefunkcjonalne**

- Material Design 3, motyw jasny i ciemny.
- Operacje na bazie i sieci poza głównym wątkiem (Coroutines, Flow).
- Stan ekranów w ViewModelach, który przetrwa obrót ekranu.
- Dane tylko lokalnie na urządzeniu, bez kont i bez wysyłania danych użytkownika.

## Technologie

Kotlin, Jetpack Compose (Material 3), Hilt, Room (KSP), Retrofit z Gson, Coil, Kotlin Coroutines i Flow,
Navigation Compose, JUnit 4, Compose UI Test. Wersje: `gradle/libs.versions.toml`.

## Testy

- **Jednostkowe (JVM):** ViewModele, repozytoria, mappery, reguły zdarzeń, zgodność zwierzę – terrarium, trasy,
  odczyty klimatu. Używają ręcznych atrap DAO (bez bibliotek do mockowania).
- **Interfejsu (Compose, emulator):** formularze, dialogi wyjścia, profil zwierzęcia, szczegóły terrarium,
  ustawienia oraz testy DAO.

```
./gradlew testDebugUnitTest            # testy jednostkowe
./gradlew connectedDebugAndroidTest    # testy interfejsu, wymagają emulatora lub telefonu
```

Wyniki ostatniego uruchomienia: patrz [docs/TESTY.md](docs/TESTY.md).

## Zrzuty ekranu

Zrzuty najważniejszych widoków znajdują się w `docs/screenshots/`
(lista terrariów, szczegóły terrarium, lista zwierząt, profil zwierzęcia, dodawanie wpisu opieki, ustawienia).
