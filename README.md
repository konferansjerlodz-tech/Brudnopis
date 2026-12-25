# Brudnopis – wersja 0.2.0

Prywatna aplikacja do notatek na Androida. Projekt Kotlin + Jetpack Compose, dane przechowywane lokalnie w bazie Room.

## Co zawiera wersja 0.2.0
- tworzenie, edycję i usuwanie notatek;
- wyszukiwanie po tytule, treści i tagach;
- tworzenie i usuwanie folderów;
- boczny panel folderów: Wszystkie, Bez folderu i własne foldery;
- przypisywanie notatek do folderu podczas edycji;
- po usunięciu folderu jego notatki pozostają w bazie i trafiają do „Bez folderu”;
- przełączany jasny/ciemny motyw;
- polski interfejs.

## Ważne: aktualizacja z wersji 0.1.0
Baza danych została podniesiona do wersji 2 i zawiera migrację Room 1→2. Dotychczasowe notatki powinny zostać zachowane i pojawić się w sekcji „Bez folderu”. Nie odinstalowuj starszej wersji aplikacji przed aktualizacją, ponieważ odinstalowanie usuwa jej lokalne dane.

## Wymagania
- Android Studio (aktualna stabilna wersja)
- JDK 17
- Android SDK 35

## Uruchomienie
1. Rozpakuj ZIP.
2. W Android Studio wybierz **Open** i wskaż folder `Brudnopis` (ten, w którym znajduje się `settings.gradle.kts`).
3. Poczekaj na synchronizację Gradle.
4. Uruchom aplikację na emulatorze lub telefonie.

## Budowanie APK
W Android Studio wybierz **Build → Build Bundle(s) / APK(s) → Build APK(s)**. Plik debug APK będzie zwykle w `app/build/outputs/apk/debug/app-debug.apk`.

## Ograniczenia tej wersji
- motyw nie jest jeszcze zapisywany po zamknięciu aplikacji;
- załączniki, zdjęcia, PDF, skaner, OCR, audio, szkice, checklisty i przypomnienia będą dodawane w kolejnych etapach;
- projekt nie został skompilowany ani przetestowany na urządzeniu w tym środowisku. Przed codziennym użyciem wykonaj synchronizację, kompilację i test aktualizacji na kopii danych.
