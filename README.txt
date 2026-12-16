BOMBAMOD (Fabric 1.21.4, tylko klient)

BUDOWANIE:
1. Wejdz na https://fabricmc.net/develop/template/ , wybierz 1.21.4, pobierz szablon.
2. Podmien w nim folder src/ na src/ z tego projektu (oraz build.gradle i gradle.properties).
3. W folderze: gradlew build   (Java 21)
4. Plik jar: build/libs/bombamod-1.0.0.jar -> wrzuc do folderu mods (potrzebny Fabric Loader + Fabric API).

DZIALANIE:
K = menu z graczami w poblizu (64 bloki). Klik w nick = odliczanie 60s nad glowa (widzisz tylko ty).
Po 0 mod wysyla /kick <nick>. Zadziala tylko jesli masz OP/uprawnienia na serwerze.

BUDOWANIE BEZ INSTALACJI (GitHub):
1. Zaloz konto na github.com, utworz nowe repozytorium (New repository).
2. Wgraj do niego cala zawartosc tego folderu (Add file -> Upload files), razem z ukrytym folderem .github.
3. Zakladka Actions -> poczekaj ok. 3 min na zielony znaczek -> kliknij build -> na dole Artifacts -> bombamod-jar.
4. Rozpakuj, wez plik bombamod-1.0.0.jar (nie ten z -sources) i wrzuc do folderu mods.
