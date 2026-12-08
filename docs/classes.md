# The three entity classes

The project uses exactly three entity classes. All of them live in
`src/main/java/com/chickdist/entity`.

| Class | Fields | Annotations |
|---|---|---|
| `Customer` | id, name, phone, governorate, minQuantity | `@Entity`, `@Id @GeneratedValue`, `@OneToMany batches`, `@ManyToMany preferredSuppliers` |
| `Batch` | id, date, quantity, sellPrice, buyPrice | `@Entity`, `@Id @GeneratedValue`, `@ManyToOne customer`, `@ManyToOne supplier` |
| `Supplier` | id, name, todayPrice, weight | `@Entity`, `@Id @GeneratedValue`, `@OneToMany batches` |

Relations:

* `Customer` 1 .. * `Batch`
* `Batch` * .. 1 `Supplier`
* `Customer` * .. * `Supplier` (the suppliers a customer prefers)

Each class has an empty constructor, a parameterized constructor, getters and setters.
`Batch` also has two derived values:

* `getProfit()` = (sellPrice - buyPrice) * quantity
* `getTotalSell()` = sellPrice * quantity

## Fields used in the demo database

* `Customer`: name, phone, governorate, minQuantity (minimum order)
* `Batch`: date, quantity, sellPrice, buyPrice -> `getProfit()`
* `Supplier`: name, todayPrice, weight (average chick weight in grams)

## Demo data

4 customers, 3 suppliers and 5 batches. The database file `chickdist.odb` in the project
root already contains this data; delete the file and run the program again to rebuild it.
