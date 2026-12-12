# Rush Hour – Logikai Kocsis Játék (Java + Maven)

Konzolos, objektumorientált szemléletben készült **Rush Hour** logikai játék Java nyelven, Maven build-rendszerrel és JUnit 5 egységtesztekkel.

## A játék célja
A 6×6-os játéktáblán található járművek (2 egység hosszú személyautók és 3 egység hosszú kamionok) elmozgatásával szabaddá kell tenni az utat a piros főautó (`X`) számára, hogy elérje a 2-es sor jobb szélén található **KIJÁRAT**-ot.

### Játékszabályok
- A **vízszintes (`HORIZONTAL`)** járművek csak a saját sorukban (balra vagy jobbra) mozoghatnak.
- A **függőleges (`VERTICAL`)** járművek csak a saját oszlopukban (fel vagy le) mozoghatnak.
- A járművek nem léphetnek le a pályáról, és nem ugorhatnak át más járműveken.

---

## Projektstruktúra és Architektúra

A projekt a **Clean Code** és a **Single Responsibility (SRP)** elvek mentén épül fel a `hu.jatek` csomagban:

- **`Orientation`**: Enum a járművek irányultságához (`HORIZONTAL`, `VERTICAL`).
- **`Vehicle`**: Adatmodell, amely tárolja a jármű azonosítóját, hosszát, irányát és aktuális koordinátáit.
- **`Move`**: Egy mozgatási szándékot (jármű + célkoordináták) reprezentáló osztály.
- **`GameBoard`**: A 6×6-os pályát, a foglaltsági térkép (`occupiedMap`) generálását, a konzolos kirajzolást és a győzelmi feltétel ellenőrzését végző osztály.
- **`MovementValidator`**: A játék üzleti logikájának magja. Ellenőrzi a mozgás irányát, a pályahatárokat és az ütközéseket.
- **`MovementValidatorException`**: Egyedi kivételosztály, amely szabálytalan lépés esetén részletes hibaüzenetet ad.
- **`Main`**: A konzolos felhasználói felületet és a játékciklust vezérlő belépési pont.
- **`MovementValidatorTest`**: JUnit 5 alapú automata egységtesztek a validátor és a győzelmi feltétel ellenőrzésére.

---

## Futtatás és Tesztelés

### Előfeltételek
- Java JDK 17 vagy újabb (fejlesztve: JDK 25)
- Apache Maven 3.x

### Parancssori parancsok
A projekt fordítása és a JUnit tesztek futtatása:
```bash
mvn clean test