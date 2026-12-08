# IS421 - Object Oriented Database

## Project: كتاكيت (broiler chick distribution) - Java + JPA + ObjectDB

| | |
|---|---|
| Student | Ahmed Shabaan |
| Group | ______ (write your group name and the names of the members here) |
| Course | IS421 - Object Oriented Database |
| Language / library | Java 11+, JPA (javax.persistence 2.2), ObjectDB 2.9.6 |
| Database file | `katakeet.odb` (in the project root, created by the program) |

The program manages a small broiler-chick distribution business: customers (farms),
suppliers (hatcheries), chick batches bought from a supplier and sold to a customer,
the money paid by each customer, and the delivery note of each batch.
Every chick batch shows its profit, and every customer shows what he still owes.

---

## 1. Entity classes and relations

Five entity classes in `src/main/java/com/katakeet/entity`:

| Entity | Table of data | Main fields |
|---|---|---|
| `Customer` | عميل | name, phone, governorate, minQuantity |
| `Supplier` | شركة / مورد | name, todayPrice, weight |
| `Batch` | دفعة كتاكيت | date, quantity, sellPrice, buyPrice |
| `Payment` | دفعة فلوس | date, amount, type (DEPOSIT / SETTLEMENT) |
| `DeliveryNote` | وصل تسليم | driverName, plateNumber, delivered |

Relations:

| Relation | Between | Annotation |
|---|---|---|
| one customer has many batches | Customer -> Batch | `@OneToMany(mappedBy = "customer")` + `@ManyToOne` on Batch |
| one supplier has many batches | Supplier -> Batch | `@OneToMany(mappedBy = "supplier")` + `@ManyToOne` on Batch |
| one customer has many payments | Customer -> Payment | `@OneToMany(mappedBy = "customer")` + `@ManyToOne` on Payment |
| one batch has many payments | Batch -> Payment | `@OneToMany(mappedBy = "batch")` + `@ManyToOne` on Payment |
| one batch has one delivery note | Batch <-> DeliveryNote | `@OneToOne` (owner) + `@OneToOne(mappedBy = "deliveryNote")` |
| a customer prefers many suppliers | Customer <-> Supplier | `@ManyToMany` |

All entities use `@Id` + `@GeneratedValue`. `PaymentType` is an `@Enumerated(EnumType.STRING)` enum.

---

## 2. Where each course requirement is implemented

| Requirement (slides) | Where |
|---|---|
| At least 3 entity classes with `@Entity`, `@Id`, `@GeneratedValue` | 5 entities in `com.katakeet.entity` |
| Relations between entities | see the relations table above |
| CRUD with `EntityManager` inside transactions (`begin`, `persist` / `find` / `merge` / `remove`, `commit`, `rollback`) | `com.katakeet.KatakeetService` - `createCustomer`, `findCustomer`, `updateCustomer`, `deleteCustomer` and the same four operations for `Supplier`, `Batch` and `Payment` |
| JPQL: plain `Query` | `findBatchesWithMinQuantity` (ordinal parameters), `paidPerCustomer`, `purchasedPerCustomer`, `topCustomer` |
| JPQL: `TypedQuery` | `findAllCustomers`, `findAllSuppliers`, `findAllPayments`, `findAllBatches`, `findBatchesBetween`, `profitPerBatch`, `countBatches`, `totalPayments`, `averageSellPrice` |
| JPQL: `@NamedQuery` | `Customer.findAll`, `Customer.findByGovernorate`, `Supplier.findAll`, `Supplier.findByMaxPrice`, `Batch.findAll`, `Batch.findBetweenDates`, `Payment.findAll`, `Payment.findByCustomer` |
| Named parameters (`:name`) | `findCustomersByGovernorate(:gov)`, `findSuppliersUpToPrice(:price)`, `findBatchesBetween(:from, :to)` |
| Ordinal parameters (`?1`, `?2`) | `findBatchesWithMinQuantity(?1, ?2)` |
| Aggregates COUNT / SUM / AVG / MIN / MAX | `countBatches`, `countPayments`, `totalPayments`, `averageSellPrice`, `minMaxBuyPrice` |
| Bonus: GUI | `com.katakeet.ui.MainFrame` - 5 tabs (customers, suppliers, batches, money, reports) |
| `.odb` file inside the repository | `katakeet.odb` |
| README with student name and group | this file |

Queries worth explaining in the viva:

* **Profit per batch:** `SELECT b.id, b.date, c.name, s.name, b.quantity, (b.sellPrice - b.buyPrice) * b.quantity FROM Batch b JOIN b.customer c JOIN b.supplier s ORDER BY (b.sellPrice - b.buyPrice) * b.quantity DESC`
* **Customer balance:** value of the chicks sold to the customer (`SUM(b.sellPrice * b.quantity)` grouped by customer) minus the money he paid (`SUM(p.amount)` grouped by customer).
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
3. Run `com.katakeet.Main` (console) or `com.katakeet.ui.MainFrame` (GUI).
   IntelliJ runs the ObjectDB enhancer automatically through the `-javaagent`, so the build scripts are not needed.

### First run

The program creates `katakeet.odb` next to the project and fills it with demo data
(4 customers, 3 suppliers, 5 batches, 4 delivery notes, 6 payments) the first time only.
To start with an empty database, delete `katakeet.odb` and run again.

The console run prints, in order: CRUD (create / read / update / delete), then every
query with its real rows - named queries, named parameters, ordinal parameters,
profit per batch, customer balances, COUNT / SUM / AVG / MIN / MAX and the top customer.

---

## 4. Project structure

```
is421-katakeet/
├── build.sh, run.sh, gui.sh        # Linux / macOS scripts
├── build.bat, run.bat, gui.bat     # Windows scripts
├── katakeet.odb                    # the ObjectDB database (with demo data)
├── lib/
│   ├── objectdb.jar
│   └── javax.persistence-api-2.2.jar
├── docs/
│   └── شرح-الكلاسات.pdf            # one page in Arabic: what each class does
└── src/main/
    ├── java/com/katakeet/
    │   ├── Main.java               # console entry point (CRUD + all queries)
    │   ├── KatakeetService.java    # EntityManager, transactions, CRUD, JPQL
    │   ├── entity/                 # Customer, Supplier, Batch, Payment, DeliveryNote, PaymentType
    │   └── ui/MainFrame.java       # Swing GUI
    └── resources/META-INF/persistence.xml
```

---

## 5. If something goes wrong

* `javac: command not found` - you have a JRE, not a JDK. Install a JDK 11 or newer.
* `ObjectDB ... database is locked` - another copy of the program is still running (close it),
  or the `.odb` file is open in ObjectDB Explorer.
* `Class ... is not enhanced` - run the enhancer step (`build.sh` / `build.bat`) again.
* Arabic letters appear as boxes in the GUI - the code picks a font that can draw both
  Arabic and Latin; on Windows it uses Segoe UI / Tahoma automatically.

---

## 6. بالعربي: إزاي تشغل المشروع

1. نزّل الريبو، وفك الضغط لو كان zip.
2. اتأكد إن عندك JDK 11 أو أحدث: افتح CMD واكتب `javac -version`. لو مش موجود نزّل JDK من oracle أو adoptium.
3. افتح CMD جوه فولدر المشروع واكتب:
   ```
   build.bat
   ```
   ده بيترجم الكود ويجهّز الكلاسز لـ ObjectDB.
4. بعد كده:
   ```
   run.bat
   ```
   هيطبع على الشاشة كل عمليات الإضافة والتعديل والحذف، وبعدها نتيجة كل الكويريز بالأرقام الحقيقية.
5. عايز تشوف الواجهة؟
   ```
   gui.bat
   ```
   فيها 5 تابات: العملاء، الشركات، الدفعات، الفلوس، التقارير.
6. ملف قاعدة البيانات اسمه `katakeet.odb` في فولدر المشروع. لو مسحته وشغّلت تاني، البرنامج
   ينشئه من جديد ويحط فيه بيانات تجريبية.
