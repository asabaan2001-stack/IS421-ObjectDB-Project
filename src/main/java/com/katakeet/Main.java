package com.katakeet;

import com.katakeet.entity.Batch;
import com.katakeet.entity.Customer;
import com.katakeet.entity.Payment;
import com.katakeet.entity.PaymentType;
import com.katakeet.entity.Supplier;

import java.time.LocalDate;
import java.util.List;

/**
 * Console entry point.
 *
 *   java -cp ... com.katakeet.Main          -> seeds the database (first run) and runs the full demo
 *   java -cp ... com.katakeet.Main seed     -> only seeds demo data
 *   java -cp ... com.katakeet.Main gui      -> opens the GUI
 */
public class Main {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "demo";
        if ("gui".equals(mode)) {
            com.katakeet.ui.MainFrame.launch();
            return;
        }
        KatakeetService service = new KatakeetService();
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

    private static void seed(KatakeetService service) {
        Customer ahmed = service.createCustomer("أحمد عبد الرحمن", "01001234567", "المنوفية", 3000);
        Customer nour = service.createCustomer("مزارع النور", "01112345678", "البحيرة", 5000);
        Customer delta = service.createCustomer("شركة الدلتا للدواجن", "01223456789", "الغربية", 8000);
        Customer hussein = service.createCustomer("حسين الشيمي", "01034567890", "الشرقية", 2000);

        Supplier watania = service.createSupplier("الوطنية للدواجن", 12.50, 38);
        Supplier cairo = service.createSupplier("القاهرة للكتاكيت", 13.20, 40);
        Supplier amal = service.createSupplier("الأمل للدواجن", 11.90, 36);

        ahmed.addPreferredSupplier(watania);
        nour.addPreferredSupplier(watania);
        delta.addPreferredSupplier(cairo);

        Batch b1 = service.createBatch(LocalDate.of(2026, 11, 10), 5000, 15.50, 12.50,
                ahmed.getId(), watania.getId(), "محمد سعيد", "ط ن ر 4521");
        Batch b2 = service.createBatch(LocalDate.of(2026, 11, 18), 6000, 16.00, 13.20,
                nour.getId(), cairo.getId(), "سيد عبد الله", "ط ع ب 8877");
        Batch b3 = service.createBatch(LocalDate.of(2026, 11, 25), 4000, 14.75, 11.90,
                hussein.getId(), amal.getId(), "رمضان فتحي", "ط م ن 1203");
        Batch b4 = service.createBatch(LocalDate.of(2026, 12, 2), 8000, 15.90, 12.50,
                delta.getId(), watania.getId(), "محمد سعيد", "ط ن ر 4521");
        Batch b5 = service.createBatch(LocalDate.of(2026, 12, 6), 3000, 16.25, 13.20,
                ahmed.getId(), cairo.getId(), "علاء حسن", "ط ق ل 3390");

        // the older deliveries already arrived
        service.markDelivered(b1.getId(), true);
        service.markDelivered(b2.getId(), true);
        service.markDelivered(b3.getId(), true);
        service.markDelivered(b4.getId(), true);

        // money: some customers paid in full, some paid the deposit only, the newest batch is unpaid
        pay(service, b1, 0.30, 0.70);
        pay(service, b2, 0.30, 0.50);
        pay(service, b3, 0.30, 0.00);
        pay(service, b4, 0.50, 0.00);

        System.out.println("Demo data inserted: 4 customers, 3 suppliers, 5 batches, "
                + "4 delivery notes and " + service.countPayments() + " payments (batch #" + b5.getId()
                + " is still unpaid).");
    }

    /** Pay a deposit and/or a settlement for one batch (ratios of the batch total). */
    private static void pay(KatakeetService service, Batch batch, double depositRatio, double settlementRatio) {
        double total = batch.getTotalSell();
        long customerId = batch.getCustomer().getId();
        double deposit = Math.round(total * depositRatio * 100.0) / 100.0;
        if (deposit > 0) {
            service.createPayment(batch.getDate().plusDays(1), deposit, PaymentType.DEPOSIT,
                    customerId, batch.getId());
        }
        double settlement = Math.round(total * settlementRatio * 100.0) / 100.0;
        if (settlement > 0) {
            service.createPayment(batch.getDate().plusDays(6), settlement, PaymentType.SETTLEMENT,
                    customerId, batch.getId());
        }
    }

    // ------------------------------------------------------------------
    // CRUD demo (create, read, update, delete inside transactions)
    // ------------------------------------------------------------------

    private static void runCrudDemo(KatakeetService service) {
        System.out.println();
        System.out.println("=== 1) CRUD through EntityManager ===");

        Customer temp = service.createCustomer("عميل تجربة", "01000000000", "القاهرة", 3000);
        System.out.println("CREATE : persisted Customer id=" + temp.getId() + " name=" + temp.getName());

        Customer found = service.findCustomer(temp.getId());
        System.out.println("READ   : find(Customer.class, " + temp.getId() + ") -> " + found.getName()
                + " / " + found.getGovernorate());

        Customer updated = service.updateCustomer(temp.getId(), "عميل تجربة", "01000000000", "الجيزة", 4000);
        System.out.println("UPDATE : governorate=" + updated.getGovernorate()
                + ", minQuantity=" + updated.getMinQuantity());

        service.deleteCustomer(temp.getId());
        System.out.println("DELETE : find after remove -> "
                + (service.findCustomer(temp.getId()) == null ? "null (deleted)" : "still there"));

        Batch batch = service.findAllBatches().get(0);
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

    private static void runQueries(KatakeetService service) {
        System.out.println();
        System.out.println("=== 2) Named query, no parameter: all customers ===");
        for (Customer customer : service.findAllCustomers()) {
            System.out.printf("   #%d  %-25s %-12s min=%d%n",
                    customer.getId(), customer.getName(), customer.getGovernorate(),
                    customer.getMinQuantity());
        }

        System.out.println();
        System.out.println("=== 3) Named query with named parameter :gov (المنوفية) ===");
        for (Customer customer : service.findCustomersByGovernorate("المنوفية")) {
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
        System.out.println("=== 8) Customer balances (bought - paid) ===");
        for (String[] row : service.customerBalances()) {
            System.out.printf("   %-25s bought=%10s paid=%10s remaining=%10s%n",
                    row[0], row[1], row[2], row[3]);
        }

        System.out.println();
        System.out.println("=== 9) Aggregates ===");
        double[] minMax = service.minMaxBuyPrice();
        System.out.printf("   COUNT(batches)      = %d%n", service.countBatches());
        System.out.printf("   SUM(payments)       = %.2f%n", service.totalPayments());
        System.out.printf("   AVG(batch.sellPrice)= %.2f%n", service.averageSellPrice());
        System.out.printf("   MIN(batch.buyPrice) = %.2f%n", minMax[0]);
        System.out.printf("   MAX(batch.buyPrice) = %.2f%n", minMax[1]);

        Object[] top = service.topCustomer();
        if (top != null) {
            System.out.println();
            System.out.println("=== 10) GROUP BY + COUNT: top customer ===");
            System.out.printf("   %s with %s batches%n", top[0], top[1]);
        }

        Payment lastPayment = service.em()
                .createQuery("SELECT p FROM Payment p ORDER BY p.date DESC", Payment.class)
                .setMaxResults(1).getSingleResult();
        System.out.println();
        System.out.println("=== 11) Delivery notes (1:1 with batch) ===");
        for (Batch batch : service.findAllBatches()) {
            if (batch.getDeliveryNote() != null) {
                System.out.printf("   batch#%d %s -> %s%n", batch.getId(), batch.getDate(),
                        batch.getDeliveryNote());
            }
        }
        System.out.println();
        System.out.println("Last payment in the database: " + lastPayment);
        System.out.println();
        System.out.println("Done. The database file is katakeet.odb in the project folder.");
    }
}
