# Rush Hour – Kétszemélyes Logikai Kocsis Játék (Java + Maven)

Konzolos, objektumorientált szemléletben készült kétszemélyes **Rush Hour** logikai játék Java nyelven, Maven build-rendszerrel, fájlkezeléssel, H2 adatbázis-alapú High Score toplistával, SLF4J/Logback naplózással, valamint JUnit 5 és Mockito egységtesztekkel.

## A játék célja

A **6×12-es** játéktáblán található járművek (2 egység hosszú személyautók és 3 egység hosszú kamionok) elmozgatásával szabaddá kell tenni az utat a saját főautó (**`A`**) számára, hogy elérje a 3. sor jobb szélén található **`EXIT_A`** kijáratot, még mielőtt az AI ellenfél kijuttatná a saját **`B`** célautóját a 4. sor bal szélén lévő **`EXIT_B`** kijáraton.

### Játékszabályok

* A **vízszintes (`HORIZONTAL`)** járművek csak a saját sorukban (balra vagy jobbra) mozoghatnak.
* A **függőleges (`VERTICAL`)** járművek csak a saját oszlopukban (fel vagy le) mozoghatnak.
* A járművek nem léphetnek le a pályáról, és nem ugorhatnak át más járműveken.
* A konzolos táblán a sorok **1–6**, az oszlopok **1–12** között vannak indexelve.

---

## Projektstruktúra és Architektúra

A projekt a **Clean Code** és a **Single Responsibility (SRP)** elvek mentén épül fel a `hu.jatek` csomagban:

* **`Main`**: A konzolos karakterkódolást (`UTF-8`) beállító és a `Game` osztályt elindító belépési pont.
* **`Game`**: A teljes játékhurkot, a felhasználói parancsokat (`save`, `load`, `scores`, `help`, `exit`), az AI ellenfél köreit és az adatbázis-mentést vezérlő osztály.
* **`Orientation`**: Enum a járművek irányultságához (`HORIZONTAL`, `VERTICAL`).
* **`Vehicle`**: Value Object adatmodell (`equals`, `hashCode`, `toString`), amely tárolja a jármű azonosítóját, hosszát, irányát és aktuális koordinátáit.
* **`Move`**: Egy mozgatási szándékot (jármű + célkoordináták) reprezentáló Value Object osztály.
* **`GameBoard`**: A 6×12-es pályát, a foglaltsági térkép (`getOccupancyGrid`) generálását, a konzolos kirajzolást (`renderBoard`) és mindkét játékos győzelmi feltételének ellenőrzését végző osztály.
* **`MovementValidator`**: A játék üzleti logikájának magja. Ellenőrzi a mozgás irányát, a pályahatárokat és az ütközéseket.
* **`MovementValidatorException`**: Egyedi kivételosztály, amely szabálytalan lépés esetén részletes hibaüzenetet ad.
* **`LevelGenerator`**: A beépített alapértelmezett 6×12-es pályát, valamint az 1–4 nehézségi szint szerinti véletlen pályákat előállító osztály.
* **`AiOpponent`**: A gépi ellenfél lépéseit vezérlő osztály (prioritást ad a `B` célautó kijuttatásának, miközben betartja a korlátozásokat).
* **`BoardFileManager`**: A pályaállások szöveges fájlba mentéséért (`save`) és fájlból történő betöltéséért (`load`, alapértelmezetten `default_level.txt`) felelős osztály.
* **`HighScoreRepository`**: Beágyazott **H2** SQL adatbázisban tárolja és rangsorolja a játékosok győzelmeit (`scores`).
* **Egységtesztek (`src/test/java/hu/jatek`)**: JUnit 5 és Mockito alapú automata tesztek (`GameBoardTest`, `MovementValidatorTest`, `LevelGeneratorTest`, `AiOpponentTest`, `PersistenceAndGameTest`) JaCoCo lefedettség-méréssel.

---

## Futtatás és Tesztelés

### Előfeltételek

* Java JDK 17 vagy újabb (fejlesztve: JDK 25)
* Apache Maven 3.x (vagy a projektben található `./mvnw` / `mvnw.cmd` Maven Wrapper)

### Parancssori parancsok

A projekt fordítása, a JUnit + Mockito tesztek futtatása és a futtatható JAR csomag elkészítése:

```Terminal
<<<<<<< HEAD
.\mvnw clean package
=======
.\mvnw clean package
>>>>>>> f2ac15a (Refactor Game startup to always generate levels, add global exit and full Javadoc comments)
