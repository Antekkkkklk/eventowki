# Eventówki (Fabric, Minecraft 26.2)

Klawisz **`** → menu → **Zmień na eventówkę** → wybierasz eventówkę → **Zastosuj**.
Przedmiot w ręce dostaje teksturę i nazwę wybranej eventówki (komponenty `item_model` + `custom_name`).

## Jak zbudować (najprościej, na GitHubie)
1. Załóż repozytorium na github.com i wgraj do niego CAŁĄ zawartość tego folderu (także ukryty folder `.github`).
2. Zakładka **Actions** -> poczekaj kilka minut -> w „Artifacts" pobierz `eventowki-jar` (w środku jest `.jar`).
3. `.jar` wrzuć do folderu `mods` razem z Fabric Loader 0.19.3+ i Fabric API dla 26.2.

Lokalnie: JDK 25, potem `./gradlew build` (Windows: `gradlew.bat build`), plik w `build/libs/`.

## Komenda /eventowki
1. Otwórz menu serwera z eventówkami (np. sklep/okno z eventami) i zamknij je.
2. Wpisz `/eventowki` - mod wczyta wszystkie przedmioty z tego okna (nazwa + tekstura) jako listę eventówek
   (bez Twojego ekwipunku). Lista pojawi się w menu pod `, ze stronami `<` `>`.
3. `/eventowki reset` przywraca wbudowane eventówki. Lista zapisuje się tylko do wyjścia z gry.

## Ważne
- Mod musi być **i na serwerze, i u graczy** (serwer zamienia przedmiot, klienci rysują teksturę).
  Gracz bez moda zobaczy brakującą teksturę.
- Obecne tekstury to **zastępcze kulki 16x16**. Podmień pliki w
  `src/main/resources/assets/eventowki/textures/item/` na właściwe (te same nazwy, PNG 16x16).
- Dodawanie nowej eventówki: opis w komentarzu na górze `EventItems.java`.
