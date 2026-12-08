package com.katakeet;

import com.katakeet.entity.Batch;
import com.katakeet.entity.Customer;
import com.katakeet.entity.DeliveryNote;
import com.katakeet.entity.Payment;
import com.katakeet.entity.PaymentType;
import com.katakeet.entity.Supplier;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

/**
 * All database work of the project goes through this class:
 * CRUD through EntityManager inside transactions, plus the JPQL queries.
 */
public class KatakeetService implements AutoCloseable {

    public static final String PERSISTENCE_UNIT = "katakeet-pu";

    private final EntityManagerFactory emf;
    private final EntityManager em;

    public KatakeetService() {
        emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
        em = emf.createEntityManager();
    }

    public EntityManager em() {
        return em;
    }

    // ------------------------------------------------------------------
    // transaction helpers
    // ------------------------------------------------------------------

    private void begin() {
        em.getTransaction().begin();
    }

    private void commit() {
        em.getTransaction().commit();
    }

    private void rollback() {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }

    // ------------------------------------------------------------------
    // CRUD - Customer
    // ------------------------------------------------------------------

    public Customer createCustomer(String name, String phone, String governorate, int minQuantity) {
        Customer customer = new Customer(name, phone, governorate, minQuantity);
        try {
            begin();
            em.persist(customer);
            commit();
            return customer;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    public Customer findCustomer(long id) {
        return em.find(Customer.class, id);
    }

    public Customer updateCustomer(long id, String name, String phone, String governorate, int minQuantity) {
        try {
            begin();
            Customer customer = em.find(Customer.class, id);
            if (customer == null) {
                rollback();
                return null;
            }
            customer.setName(name);
            customer.setPhone(phone);
            customer.setGovernorate(governorate);
            customer.setMinQuantity(minQuantity);
            commit();
            return customer;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    public void deleteCustomer(long id) {
        try {
            begin();
            Customer customer = em.find(Customer.class, id);
            if (customer == null) {
                rollback();
                throw new IllegalArgumentException("Customer " + id + " does not exist");
            }
            if (!customer.getBatches().isEmpty() || !customer.getPayments().isEmpty()) {
                rollback();
                throw new IllegalStateException("Cannot delete a customer who still has batches or payments");
            }
            em.remove(customer);
            commit();
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    // ------------------------------------------------------------------
    // CRUD - Supplier
    // ------------------------------------------------------------------

    public Supplier createSupplier(String name, double todayPrice, double weight) {
        Supplier supplier = new Supplier(name, todayPrice, weight);
        try {
            begin();
            em.persist(supplier);
            commit();
            return supplier;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    public Supplier findSupplier(long id) {
        return em.find(Supplier.class, id);
    }

    public Supplier updateSupplier(long id, String name, double todayPrice, double weight) {
        try {
            begin();
            Supplier supplier = em.find(Supplier.class, id);
            if (supplier == null) {
                rollback();
                return null;
            }
            supplier.setName(name);
            supplier.setTodayPrice(todayPrice);
            supplier.setWeight(weight);
            commit();
            return supplier;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    public void deleteSupplier(long id) {
        try {
            begin();
            Supplier supplier = em.find(Supplier.class, id);
            if (supplier == null) {
                rollback();
                throw new IllegalArgumentException("Supplier " + id + " does not exist");
            }
            if (!supplier.getBatches().isEmpty()) {
                rollback();
                throw new IllegalStateException("Cannot delete a supplier who still has batches");
            }
            em.remove(supplier);
            commit();
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    // ------------------------------------------------------------------
    // CRUD - Batch
    // ------------------------------------------------------------------

    public Batch createBatch(LocalDate date, int quantity, double sellPrice, double buyPrice,
                             long customerId, long supplierId, String driverName, String plateNumber) {
        Customer customer = em.find(Customer.class, customerId);
        Supplier supplier = em.find(Supplier.class, supplierId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer " + customerId + " does not exist");
        }
        if (supplier == null) {
            throw new IllegalArgumentException("Supplier " + supplierId + " does not exist");
        }
        Batch batch = new Batch(date, quantity, sellPrice, buyPrice);
        batch.setCustomer(customer);
        batch.setSupplier(supplier);
        if (driverName != null && !driverName.trim().isEmpty()) {
            batch.setDeliveryNote(new DeliveryNote(driverName.trim(), plateNumber, false));
        }
        try {
            begin();
            em.persist(batch);
            commit();
            return batch;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    public Batch findBatch(long id) {
        return em.find(Batch.class, id);
    }

    public Batch updateBatch(long id, LocalDate date, int quantity, double sellPrice, double buyPrice) {
        try {
            begin();
            Batch batch = em.find(Batch.class, id);
            if (batch == null) {
                rollback();
                return null;
            }
            batch.setDate(date);
            batch.setQuantity(quantity);
            batch.setSellPrice(sellPrice);
            batch.setBuyPrice(buyPrice);
            commit();
            return batch;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    public void deleteBatch(long id) {
        try {
            begin();
            Batch batch = em.find(Batch.class, id);
            if (batch == null) {
                rollback();
                throw new IllegalArgumentException("Batch " + id + " does not exist");
            }
            if (!batch.getPayments().isEmpty()) {
                rollback();
                throw new IllegalStateException("Cannot delete a batch that already has payments");
            }
            DeliveryNote note = batch.getDeliveryNote();
            batch.setDeliveryNote(null);
            if (note != null) {
                em.remove(note);
            }
            em.remove(batch);
            commit();
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    // ------------------------------------------------------------------
    // CRUD - Payment
    // ------------------------------------------------------------------

    public Payment createPayment(LocalDate date, double amount, PaymentType type, long customerId, long batchId) {
        Customer customer = em.find(Customer.class, customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer " + customerId + " does not exist");
        }
        Payment payment = new Payment(date, amount, type);
        payment.setCustomer(customer);
        if (batchId > 0) {
            Batch batch = em.find(Batch.class, batchId);
            if (batch == null) {
                throw new IllegalArgumentException("Batch " + batchId + " does not exist");
            }
            payment.setBatch(batch);
        }
        try {
            begin();
            em.persist(payment);
            commit();
            return payment;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    public Payment findPayment(long id) {
        return em.find(Payment.class, id);
    }

    public Payment updatePayment(long id, LocalDate date, double amount, PaymentType type) {
        try {
            begin();
            Payment payment = em.find(Payment.class, id);
            if (payment == null) {
                rollback();
                return null;
            }
            payment.setDate(date);
            payment.setAmount(amount);
            payment.setType(type);
            commit();
            return payment;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    public void deletePayment(long id) {
        try {
            begin();
            Payment payment = em.find(Payment.class, id);
            if (payment == null) {
                rollback();
                throw new IllegalArgumentException("Payment " + id + " does not exist");
            }
            em.remove(payment);
            commit();
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    /** Mark a batch delivery as arrived (or not) - a small update inside a transaction. */
    public Batch markDelivered(long batchId, boolean delivered) {
        try {
            begin();
            Batch batch = em.find(Batch.class, batchId);
            if (batch == null || batch.getDeliveryNote() == null) {
                rollback();
                return null;
            }
            batch.getDeliveryNote().setDelivered(delivered);
            commit();
            return batch;
        } catch (RuntimeException ex) {
            rollback();
            throw ex;
        }
    }

    // ------------------------------------------------------------------
    // JPQL - named queries with named parameters
    // ------------------------------------------------------------------

    /** @NamedQuery Customer.findAll */
    public List<Customer> findAllCustomers() {
        return em.createNamedQuery("Customer.findAll", Customer.class).getResultList();
    }

    /** @NamedQuery Customer.findByGovernorate - named parameter :gov */
    public List<Customer> findCustomersByGovernorate(String governorate) {
        return em.createNamedQuery("Customer.findByGovernorate", Customer.class)
                .setParameter("gov", governorate)
                .getResultList();
    }

    /** @NamedQuery Supplier.findAll */
    public List<Supplier> findAllSuppliers() {
        return em.createNamedQuery("Supplier.findAll", Supplier.class).getResultList();
    }

    /** @NamedQuery Payment.findAll */
    public List<Payment> findAllPayments() {
        return em.createNamedQuery("Payment.findAll", Payment.class).getResultList();
    }

    /** @NamedQuery Supplier.findByMaxPrice - named parameter :price */
    public List<Supplier> findSuppliersUpToPrice(double maxPrice) {
        return em.createNamedQuery("Supplier.findByMaxPrice", Supplier.class)
                .setParameter("price", maxPrice)
                .getResultList();
    }

    /** @NamedQuery Batch.findBetweenDates - two named parameters */
    public List<Batch> findBatchesBetween(LocalDate from, LocalDate to) {
        return em.createNamedQuery("Batch.findBetweenDates", Batch.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    /** TypedQuery with no parameters. */
    public List<Batch> findAllBatches() {
        TypedQuery<Batch> query = em.createQuery("SELECT b FROM Batch b ORDER BY b.date DESC", Batch.class);
        return query.getResultList();
    }

    /** Plain Query with ordinal (positional) parameters ?1 and ?2. */
    @SuppressWarnings("unchecked")
    public List<Batch> findBatchesWithMinQuantity(int minQuantity, double minSellPrice) {
        Query query = em.createQuery(
                "SELECT b FROM Batch b WHERE b.quantity >= ?1 AND b.sellPrice >= ?2 ORDER BY b.date DESC");
        query.setParameter(1, minQuantity);
        query.setParameter(2, minSellPrice);
        return query.getResultList();
    }

    /** TypedQuery returning rows of (batch, customer name, supplier name, profit). */
    public List<Object[]> profitPerBatch() {
        TypedQuery<Object[]> query = em.createQuery(
                "SELECT b.id, b.date, c.name, s.name, b.quantity, "
              + "(b.sellPrice - b.buyPrice) * b.quantity "
              + "FROM Batch b JOIN b.customer c JOIN b.supplier s "
              + "ORDER BY (b.sellPrice - b.buyPrice) * b.quantity DESC",
                Object[].class);
        return query.getResultList();
    }

    /** Aggregate: COUNT. */
    public long countBatches() {
        return em.createQuery("SELECT COUNT(b) FROM Batch b", Long.class).getSingleResult();
    }

    /** Aggregate: COUNT on payments. */
    public long countPayments() {
        return em.createQuery("SELECT COUNT(p) FROM Payment p", Long.class).getSingleResult();
    }

    /** Aggregate: SUM. */
    public double totalPayments() {
        Double sum = em.createQuery("SELECT SUM(p.amount) FROM Payment p", Double.class).getSingleResult();
        return sum == null ? 0 : sum;
    }

    /** Aggregate: AVG. */
    public double averageSellPrice() {
        Double avg = em.createQuery("SELECT AVG(b.sellPrice) FROM Batch b", Double.class).getSingleResult();
        return avg == null ? 0 : avg;
    }

    /** Aggregates: MIN and MAX in one query. */
    public double[] minMaxBuyPrice() {
        Object[] row = (Object[]) em.createQuery(
                "SELECT MIN(b.buyPrice), MAX(b.buyPrice) FROM Batch b").getSingleResult();
        double min = row[0] == null ? 0 : ((Number) row[0]).doubleValue();
        double max = row[1] == null ? 0 : ((Number) row[1]).doubleValue();
        return new double[] { min, max };
    }

    /** GROUP BY + SUM with a plain Query: money paid per customer. */
    @SuppressWarnings("unchecked")
    public List<Object[]> paidPerCustomer() {
        Query query = em.createQuery(
                "SELECT c.name, SUM(p.amount) FROM Payment p JOIN p.customer c "
              + "GROUP BY c.name ORDER BY c.name");
        return query.getResultList();
    }

    /** GROUP BY + SUM: value of chicks sold per customer. */
    @SuppressWarnings("unchecked")
    public List<Object[]> purchasedPerCustomer() {
        Query query = em.createQuery(
                "SELECT c.name, SUM(b.sellPrice * b.quantity) FROM Batch b JOIN b.customer c "
              + "GROUP BY c.name ORDER BY c.name");
        return query.getResultList();
    }

    /** GROUP BY + COUNT, ordered, limited: the customer with most batches. */
    @SuppressWarnings("unchecked")
    public Object[] topCustomer() {
        Query query = em.createQuery(
                "SELECT c.name, COUNT(b) FROM Batch b JOIN b.customer c "
              + "GROUP BY c.name ORDER BY COUNT(b) DESC");
        query.setMaxResults(1);
        List<Object[]> rows = query.getResultList();
        return rows.isEmpty() ? null : rows.get(0);
    }

    /**
     * Customer balances: value bought - money paid = what is still owed.
     * Built from two grouped queries and joined in memory by customer name.
     */
    public List<String[]> customerBalances() {
        Map<String, Double> bought = new LinkedHashMap<String, Double>();
        for (Object[] row : purchasedPerCustomer()) {
            bought.put((String) row[0], ((Number) row[1]).doubleValue());
        }
        Map<String, Double> paid = new LinkedHashMap<String, Double>();
        for (Object[] row : paidPerCustomer()) {
            paid.put((String) row[0], ((Number) row[1]).doubleValue());
        }
        List<String[]> result = new ArrayList<String[]>();
        for (Map.Entry<String, Double> entry : bought.entrySet()) {
            double totalBought = entry.getValue();
            double totalPaid = paid.containsKey(entry.getKey()) ? paid.get(entry.getKey()) : 0;
            result.add(new String[] {
                    entry.getKey(),
                    String.format("%.2f", totalBought),
                    String.format("%.2f", totalPaid),
                    String.format("%.2f", totalBought - totalPaid)
            });
        }
        return result;
    }

    @Override
    public void close() {
        if (em.isOpen()) {
            em.close();
        }
        if (emf.isOpen()) {
            emf.close();
        }
    }
}
