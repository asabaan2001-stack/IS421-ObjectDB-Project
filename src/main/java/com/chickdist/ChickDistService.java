package com.chickdist;

import com.chickdist.entity.Batch;
import com.chickdist.entity.Customer;
import com.chickdist.entity.Supplier;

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
public class ChickDistService implements AutoCloseable {

    public static final String PERSISTENCE_UNIT = "chickdist-pu";

    private final EntityManagerFactory emf;
    private final EntityManager em;

    public ChickDistService() {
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
            if (!customer.getBatches().isEmpty()) {
                rollback();
                throw new IllegalStateException("Cannot delete a customer who still has batches");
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
                             long customerId, long supplierId) {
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
            em.remove(batch);
            commit();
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

    /** @NamedQuery Supplier.findByMaxPrice - named parameter :price */
    public List<Supplier> findSuppliersUpToPrice(double maxPrice) {
        return em.createNamedQuery("Supplier.findByMaxPrice", Supplier.class)
                .setParameter("price", maxPrice)
                .getResultList();
    }

    /** @NamedQuery Batch.findAll */
    public List<Batch> findAllBatches() {
        return em.createNamedQuery("Batch.findAll", Batch.class).getResultList();
    }

    /** @NamedQuery Batch.findBetweenDates - two named parameters */
    public List<Batch> findBatchesBetween(LocalDate from, LocalDate to) {
        return em.createNamedQuery("Batch.findBetweenDates", Batch.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    /** TypedQuery with no parameters. */
    public List<Batch> findAllBatchesByDateDesc() {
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

    /** TypedQuery returning rows of (batch id, date, customer, supplier, quantity, profit). */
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

    /** Aggregate: COUNT on customers. */
    public long countCustomers() {
        return em.createQuery("SELECT COUNT(c) FROM Customer c", Long.class).getSingleResult();
    }

    /** Aggregate: COUNT on suppliers. */
    public long countSuppliers() {
        return em.createQuery("SELECT COUNT(s) FROM Supplier s", Long.class).getSingleResult();
    }

    /** Aggregate: SUM - total value of all chicks sold. */
    public double totalSold() {
        Double sum = em.createQuery("SELECT SUM(b.sellPrice * b.quantity) FROM Batch b", Double.class)
                .getSingleResult();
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

    /** GROUP BY + SUM with a plain Query: value of chicks sold per customer. */
    @SuppressWarnings("unchecked")
    public List<Object[]> soldPerCustomer() {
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
     * One row per customer: batches, value sold and total profit.
     * Built from a grouped query plus the batches of each customer.
     */
    public List<String[]> customerSummary() {
        Map<String, Double> sold = new LinkedHashMap<String, Double>();
        for (Object[] row : soldPerCustomer()) {
            sold.put((String) row[0], ((Number) row[1]).doubleValue());
        }
        Map<String, Integer> count = new LinkedHashMap<String, Integer>();
        Map<String, Double> profit = new LinkedHashMap<String, Double>();
        for (Batch batch : findAllBatchesByDateDesc()) {
            String name = batch.getCustomer() == null ? "-" : batch.getCustomer().getName();
            Integer current = count.get(name);
            count.put(name, current == null ? 1 : current + 1);
            Double total = profit.get(name);
            profit.put(name, (total == null ? 0 : total) + batch.getProfit());
        }
        List<String[]> result = new ArrayList<String[]>();
        for (Map.Entry<String, Double> entry : sold.entrySet()) {
            String name = entry.getKey();
            result.add(new String[] {
                    name,
                    String.valueOf(count.containsKey(name) ? count.get(name) : 0),
                    String.format("%.2f", entry.getValue()),
                    String.format("%.2f", profit.containsKey(name) ? profit.get(name) : 0)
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
