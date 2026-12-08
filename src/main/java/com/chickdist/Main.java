package com.chickdist;

import com.chickdist.entity.Batch;
import com.chickdist.entity.Customer;
import com.chickdist.entity.Supplier;

import java.time.LocalDate;
import java.util.List;

/**
 * Console entry point.
 *
 *   java -cp ... com.chickdist.Main          -> seeds the database (first run) and runs the full demo
 *   java -cp ... com.chickdist.Main seed     -> only seeds demo data
 *   java -cp ... com.chickdist.Main gui      -> opens the GUI
 */
public class Main {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "demo";
        if ("gui".equals(mode)) {
            com.chickdist.ui.MainFrame.launch();
            return;
        }
        ChickDistService service = new ChickDistService();
        try {
            if (service.countBatches() == 0) {
                System.out.println("Database is empty - inserting demo data ...");
                seed(service);
            }
            if ("seed".equals(mode)) {
                System.out.println("Demo data ready. Batches in database: " + service.countBatches());
                return;
            }
            runCrudDemo(service);
            runQueries(service);
        } finally {
            service.close();
        }
    }

    // ------------------------------------------------------------------
    // demo data
    // ------------------------------------------------------------------

    private static void seed(ChickDistService service) {
        Customer ahmed = service.createCustomer("Ahmed Abdel Rahman", "01001234567", "Minufiya", 3000);
        Customer nour = service.createCustomer("Al Nour Farm", "01112345678", "Beheira", 5000);
        Customer delta = service.createCustomer("Delta Poultry Company", "01223456789", "Gharbiya", 8000);
        Customer hussein = service.createCustomer("Hussein El Shimi", "01034567890", "Sharqia", 2000);

        Supplier watania = service.createSupplier("National Poultry", 12.50, 38);
        Supplier cairo = service.createSupplier("Cairo Chicks", 13.20, 40);
        Supplier amal = service.createSupplier("Al Amal Poultry", 11.90, 36);

        ahmed.addPreferredSupplier(watania);
        nour.addPreferredSupplier(watania);
        delta.addPreferredSupplier(cairo);

        service.createBatch(LocalDate.of(2026, 11, 10), 5000, 15.50, 12.50,
                ahmed.getId(), watania.getId());
        service.createBatch(LocalDate.of(2026, 11, 18), 6000, 16.00, 13.20,
                nour.getId(), cairo.getId());
        service.createBatch(LocalDate.of(2026, 11, 25), 4000, 14.75, 11.90,
                hussein.getId(), amal.getId());
        service.createBatch(LocalDate.of(2026, 12, 2), 8000, 15.90, 12.50,
                delta.getId(), watania.getId());
        service.createBatch(LocalDate.of(2026, 12, 6), 3000, 16.25, 13.20,
                ahmed.getId(), cairo.getId());

        System.out.println("Demo data inserted: " + service.countCustomers() + " customers, "
                + service.countSuppliers() + " suppliers, " + service.countBatches() + " batches.");
    }

    // ------------------------------------------------------------------
    // CRUD demo (create, read, update, delete inside transactions)
    // ------------------------------------------------------------------

    private static void runCrudDemo(ChickDistService service) {
        System.out.println();
        System.out.println("=== 1) CRUD through EntityManager ===");

        Customer temp = service.createCustomer("Test Customer", "01000000000", "Cairo", 3000);
        System.out.println("CREATE : persisted Customer id=" + temp.getId() + " name=" + temp.getName());

        Customer found = service.findCustomer(temp.getId());
        System.out.println("READ   : find(Customer.class, " + temp.getId() + ") -> " + found.getName()
                + " / " + found.getGovernorate());

        Customer updated = service.updateCustomer(temp.getId(), "Test Customer", "01000000000", "Giza", 4000);
        System.out.println("UPDATE : governorate=" + updated.getGovernorate()
                + ", minQuantity=" + updated.getMinQuantity());

        service.deleteCustomer(temp.getId());
        System.out.println("DELETE : find after remove -> "
                + (service.findCustomer(temp.getId()) == null ? "null (deleted)" : "still there"));

        Batch batch = service.findAllBatchesByDateDesc().get(0);
        double oldSell = batch.getSellPrice();
        service.updateBatch(batch.getId(), batch.getDate(), batch.getQuantity(), oldSell + 0.5, batch.getBuyPrice());
        System.out.println("UPDATE : batch#" + batch.getId() + " sell price " + oldSell
                + " -> " + service.findBatch(batch.getId()).getSellPrice());
        service.updateBatch(batch.getId(), batch.getDate(), batch.getQuantity(), oldSell, batch.getBuyPrice());
        System.out.println("UPDATE : batch#" + batch.getId() + " sell price restored to " + oldSell);
    }

    // ------------------------------------------------------------------
    // all JPQL queries
    // ------------------------------------------------------------------

    private static void runQueries(ChickDistService service) {
        System.out.println();
        System.out.println("=== 2) Named query, no parameter: all customers ===");
        for (Customer customer : service.findAllCustomers()) {
            System.out.printf("   #%d  %-25s %-12s min=%d%n",
                    customer.getId(), customer.getName(), customer.getGovernorate(),
                    customer.getMinQuantity());
        }

        System.out.println();
        System.out.println("=== 3) Named query with named parameter :gov (Minufiya) ===");
        for (Customer customer : service.findCustomersByGovernorate("Minufiya")) {
            System.out.println("   " + customer.getName() + " - " + customer.getPhone());
        }

        System.out.println();
        System.out.println("=== 4) Named query with named parameter :price (suppliers <= 12.50) ===");
        for (Supplier supplier : service.findSuppliersUpToPrice(12.50)) {
            System.out.printf("   %-25s price=%.2f weight=%.0fg%n",
                    supplier.getName(), supplier.getTodayPrice(), supplier.getWeight());
        }

        System.out.println();
        System.out.println("=== 5) Plain Query with ordinal parameters ?1 ?2 (qty >= 4000, sell >= 15.00) ===");
        for (Batch batch : service.findBatchesWithMinQuantity(4000, 15.00)) {
            System.out.printf("   batch#%d %s qty=%d sell=%.2f customer=%s%n",
                    batch.getId(), batch.getDate(), batch.getQuantity(), batch.getSellPrice(),
                    batch.getCustomer().getName());
        }

        System.out.println();
        System.out.println("=== 6) Named query with two parameters: batches between two dates ===");
        List<Batch> between = service.findBatchesBetween(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
        for (Batch batch : between) {
            System.out.printf("   batch#%d %s qty=%d supplier=%s%n",
                    batch.getId(), batch.getDate(), batch.getQuantity(), batch.getSupplier().getName());
        }

        System.out.println();
        System.out.println("=== 7) TypedQuery: profit per batch (sell - buy) * quantity ===");
        for (Object[] row : service.profitPerBatch()) {
            System.out.printf("   batch#%-3s %s  %-22s <- %-22s qty=%-5s profit=%10.2f%n",
                    row[0], row[1], row[2], row[3], row[4], ((Number) row[5]).doubleValue());
        }

        System.out.println();
        System.out.println("=== 8) GROUP BY + SUM: value sold per customer ===");
        for (String[] row : service.customerSummary()) {
            System.out.printf("   %-25s batches=%-3s sold=%12s profit=%12s%n",
                    row[0], row[1], row[2], row[3]);
        }

        System.out.println();
        System.out.println("=== 9) Aggregates ===");
        double[] minMax = service.minMaxBuyPrice();
        System.out.printf("   COUNT(batches)       = %d%n", service.countBatches());
        System.out.printf("   COUNT(customers)     = %d%n", service.countCustomers());
        System.out.printf("   COUNT(suppliers)     = %d%n", service.countSuppliers());
        System.out.printf("   SUM(sellPrice * qty) = %.2f%n", service.totalSold());
        System.out.printf("   AVG(batch.sellPrice) = %.2f%n", service.averageSellPrice());
        System.out.printf("   MIN(batch.buyPrice)  = %.2f%n", minMax[0]);
        System.out.printf("   MAX(batch.buyPrice)  = %.2f%n", minMax[1]);

        Object[] top = service.topCustomer();
        if (top != null) {
            System.out.println();
            System.out.println("=== 10) GROUP BY + COUNT: top customer ===");
            System.out.printf("   %s with %s batches%n", top[0], top[1]);
        }

        System.out.println();
        System.out.println("Done. The database file is chickdist.odb in the project folder.");
    }
}
