# Testy

## Wyniki

| Rodzaj | Liczba testów | Wynik | Jak uruchomić |
| --- | --- | --- | --- |
| Jednostkowe (JVM) | 221 | wszystkie zaliczone, 0 błędów | `./gradlew testDebugUnitTest` |
| Interfejsu i bazy (emulator) | 84 | uruchamiane ręcznie na emulatorze | `./gradlew connectedDebugAndroidTest` |
| Android Lint | – | 0 błędów, 23 ostrzeżenia | `./gradlew lint` |

Wyniki testów jednostkowych pochodzą z ostatniego uruchomienia (Windows, Gradle). Testy interfejsu przechodziły
na emulatorze po każdym kroku prac; pełne uruchomienie przed oddaniem projektu należy wpisać tutaj:

- Data i urządzenie: ________  Wynik: ___ / 84

## Co jest testowane

- **ViewModele:** walidacja i zapis formularzy (terrarium, zwierzę, wpis opieki), ładowanie i usuwanie,
  ustawienia, odczyty klimatu.
- **Repozytoria i mappery:** zapis wpisów, aktualizacja wagi zwierzęcia, dziennik opieki, modele prezentacyjne.
- **Reguły domeny:** zgodność zwierzęcia z terrarium, reguły rodzajów zdarzeń, terminy przypomnień, formy polskie.
- **Nawigacja:** budowanie tras i przypisanie ekranów do zakładek.
- **Interfejs (Compose):** formularze z komunikatami błędów, okna potwierdzeń wyjścia i usuwania, profil zwierzęcia,
  szczegóły terrarium, wybór motywu.
- **Baza (Room):** zapytania DAO na prawdziwej bazie w emulatorze.

## Uwagi z lintu

Brak błędów. Ostrzeżenia dotyczą głównie dostępnych nowszych wersji bibliotek, nieużywanych zasobów
i drobnych sugestii (KTX).

## Ograniczenia

Zapis motywu w `SharedPreferences` i pobieranie listy gatunków z sieci nie mają automatycznych testów
i były sprawdzane ręcznie.
