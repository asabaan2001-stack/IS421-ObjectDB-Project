# IS421 - Object Oriented Database

## Project: Broiler Chick Distribution - Java + JPA + ObjectDB

| | |
|---|---|
| Student | Ahmed Mohamed Shabaan Kotb |
| Submission | Individual submission (no group members) |
| Course | IS421 - Object Oriented Database |
| Language / library | Java 11+, JPA (javax.persistence 2.2), ObjectDB 2.9.6 |
| Database file | `chickdist.odb` (in the project root, created by the program) |

The program manages a small broiler-chick distribution business: the customers who buy
chicks, the suppliers (hatcheries) who sell them, and the batches of chicks bought from a
supplier and sold to a customer. Every batch shows its profit, and every customer shows how
much was sold to him and how much profit he produced.

---

## 1. Entity classes and relations

Three entity classes in `src/main/java/com/chickdist/entity`:

| Entity | Meaning | Main fields |
|---|---|---|
| `Customer` | the farm owner or trader who buys chicks | name, phone, governorate, minQuantity |
| `Supplier` | the hatchery that sells day-old chicks | name, todayPrice, weight |
| `Batch` | one purchase of chicks, sold to one customer | date, quantity, sellPrice, buyPrice |

Every entity has `@Id` + `@GeneratedValue`, an empty constructor, a parameterized
constructor, getters and setters.

Relations:

| Relation | Between | Annotation |
|---|---|---|
| one customer has many batches | Customer -> Batch | `@OneToMany(mappedBy = "customer")` + `@ManyToOne` on Batch |
| one supplier has many batches | Supplier -> Batch | `@OneToMany(mappedBy = "supplier")` + `@ManyToOne` on Batch |
| a customer prefers many suppliers | Customer <-> Supplier | `@ManyToMany` |

Derived values on `Batch`: `getProfit()` = (sellPrice - buyPrice) * quantity, and
`getTotalSell()` = sellPrice * quantity.

---

## 2. Where each course requirement is implemented

| Requirement (slides) | Where |
|---|---|
| At least 3 entity classes with `@Entity`, `@Id`, `@GeneratedValue` | `Customer`, `Supplier`, `Batch` in `com.chickdist.entity` |
| Relations between entities | see the relations table above |
| CRUD with `EntityManager` inside transactions (`begin`, `persist` / `find` / `merge` / `remove`, `commit`, `rollback`) | `com.chickdist.ChickDistService` - `createCustomer`, `findCustomer`, `updateCustomer`, `deleteCustomer` and the same four operations for `Supplier` and `Batch` |
| JPQL: plain `Query` | `findBatchesWithMinQuantity` (ordinal parameters), `soldPerCustomer`, `topCustomer` |
| JPQL: `TypedQuery` | `findAllCustomers`, `findAllSuppliers`, `findAllBatchesByDateDesc`, `findBatchesBetween`, `profitPerBatch`, `countBatches`, `totalSold`, `averageSellPrice` |
| JPQL: `@NamedQuery` | `Customer.findAll`, `Customer.findByGovernorate`, `Supplier.findAll`, `Supplier.findByMaxPrice`, `Batch.findAll`, `Batch.findBetweenDates` |
| Named parameters (`:name`) | `findCustomersByGovernorate(:gov)`, `findSuppliersUpToPrice(:price)`, `findBatchesBetween(:from, :to)` |
| Ordinal parameters (`?1`, `?2`) | `findBatchesWithMinQuantity(?1, ?2)` |
| Aggregates COUNT / SUM / AVG / MIN / MAX | `countBatches`, `countCustomers`, `countSuppliers`, `totalSold`, `averageSellPrice`, `minMaxBuyPrice` |
| Bonus: GUI | `com.chickdist.ui.MainFrame` - 4 tabs (customers, suppliers, batches, reports) |
| `.odb` file inside the repository | `chickdist.odb` |
| README with the student's name | this file |

Queries worth explaining in the viva:

* **Profit per batch:** `SELECT b.id, b.date, c.name, s.name, b.quantity, (b.sellPrice - b.buyPrice) * b.quantity FROM Batch b JOIN b.customer c JOIN b.supplier s ORDER BY (b.sellPrice - b.buyPrice) * b.quantity DESC`
* **Value sold per customer:** `SELECT c.name, SUM(b.sellPrice * b.quantity) FROM Batch b JOIN b.customer c GROUP BY c.name ORDER BY c.name`
* **Top customer:** `SELECT c.name, COUNT(b) FROM Batch b JOIN b.customer c GROUP BY c.name ORDER BY COUNT(b) DESC` with `setMaxResults(1)`.

---

## 3. How to build and run

The two jars the project needs are already inside `lib/` (`objectdb.jar`, `javax.persistence-api-2.2.jar`).
You only need a JDK 11 or newer (`java -version` and `javac -version` must both work).

### Linux / macOS

```bash
./build.sh      # compile + copy persistence.xml + run the ObjectDB enhancer
./run.sh        # console demo: inserts the demo data, then runs CRUD and every query
./gui.sh        # the Swing GUI
```

### Windows (CMD, inside the project folder)

```bat
build.bat       :: compile + copy persistence.xml + run the ObjectDB enhancer
run.bat         :: console demo
gui.bat         :: the GUI
```

### IntelliJ IDEA (if you prefer an IDE)

1. `File > Open` the project folder.
2. Right click `lib/objectdb.jar` and `lib/javax.persistence-api-2.2.jar` -> `Add as Library`.
3. Run `com.chickdist.Main` (console) or `com.chickdist.MainFrame` (GUI).
   IntelliJ runs the ObjectDB enhancer automatically through the `-javaagent`, so the build scripts are not needed.

### First run

The program creates `chickdist.odb` next to the project and fills it with demo data
(4 customers, 3 suppliers, 5 batches) the first time only.
To start with an empty database, delete `chickdist.odb` and run again.

The console run prints, in order: CRUD (create / read / update / delete), then every
query with its real rows - named queries, named parameters, ordinal parameters,
profit per batch, value sold per customer, COUNT / SUM / AVG / MIN / MAX and the top customer.

---

## 4. Project structure

```
IS421-ObjectDB-Project/
├── build.sh, run.sh, gui.sh        # Linux / macOS scripts
├── build.bat, run.bat, gui.bat     # Windows scripts
├── chickdist.odb                   # the ObjectDB database (with demo data)
├── lib/
│   ├── objectdb.jar
│   └── javax.persistence-api-2.2.jar
├── docs/
│   └── classes.md                  # one page: what each class does
└── src/main/
    ├── java/com/chickdist/
    │   ├── Main.java               # console entry point (CRUD + all queries)
    │   ├── ChickDistService.java   # EntityManager, transactions, CRUD, JPQL
    │   ├── entity/                 # Customer, Supplier, Batch
    │   └── ui/MainFrame.java       # Swing GUI
    └── resources/META-INF/persistence.xml
```

---

## 5. If something goes wrong

* `javac: command not found` - you have a JRE, not a JDK. Install a JDK 11 or newer.
* `ObjectDB ... database is locked` - another copy of the program is still running (close it),
  or the `.odb` file is open in ObjectDB Explorer.
* `Class ... is not enhanced` - run the enhancer step (`build.sh` / `build.bat`) again.
