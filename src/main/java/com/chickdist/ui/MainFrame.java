package com.chickdist.ui;

import com.chickdist.ChickDistService;
import com.chickdist.entity.Batch;
import com.chickdist.entity.Customer;
import com.chickdist.entity.Supplier;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * Bonus: a small Swing GUI over the same service class.
 * Four tabs: customers, suppliers, batches and reports.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final ChickDistService service = new ChickDistService();

    // customers
    private final DefaultTableModel customerModel = new DefaultTableModel(
            new Object[] { "ID", "Name", "Phone", "Governorate", "Min quantity" }, 0);
    private final JTable customerTable = new JTable(customerModel);
    private final JTextField custName = new JTextField();
    private final JTextField custPhone = new JTextField();
    private final JTextField custGov = new JTextField();
    private final JTextField custMin = new JTextField();

    // suppliers
    private final DefaultTableModel supplierModel = new DefaultTableModel(
            new Object[] { "ID", "Name", "Today price", "Weight (g)" }, 0);
    private final JTable supplierTable = new JTable(supplierModel);
    private final JTextField supName = new JTextField();
    private final JTextField supPrice = new JTextField();
    private final JTextField supWeight = new JTextField();

    // batches
    private final DefaultTableModel batchModel = readOnlyModel(new Object[] {
            "ID", "Date", "Quantity", "Sell price", "Buy price", "Customer", "Supplier", "Profit" });
    private final JTable batchTable = new JTable(batchModel);
    private final JTextField batDate = new JTextField();
    private final JTextField batQty = new JTextField();
    private final JTextField batSell = new JTextField();
    private final JTextField batBuy = new JTextField();
    private final JComboBox<Customer> batCustomer = new JComboBox<Customer>();
    private final JComboBox<Supplier> batSupplier = new JComboBox<Supplier>();

    // reports
    private final DefaultTableModel reportModel = readOnlyModel(new Object[] { "Report" });
    private final JTable reportTable = new JTable(reportModel);
    private final JTextField reportFrom = new JTextField(9);
    private final JTextField reportTo = new JTextField(9);
    private final JTextField reportPrice = new JTextField(6);

    private final JLabel statusLabel = new JLabel(" ");

    public MainFrame() {
        super("Chick Distribution - ObjectDB");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Customers", buildCustomerTab());
        tabs.addTab("Suppliers", buildSupplierTab());
        tabs.addTab("Batches", buildBatchTab());
        tabs.addTab("Reports", buildReportTab());

        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                service.close();
            }
        });

        refreshAll();
    }

    // ------------------------------------------------------------------
    // tabs
    // ------------------------------------------------------------------

    private JPanel buildCustomerTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(8, 8));
        south.add(formPanel(new Object[][] {
                { "Name", custName },
                { "Phone", custPhone },
                { "Governorate", custGov },
                { "Min quantity", custMin } }), BorderLayout.WEST);

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");
        add.addActionListener(e -> addCustomer());
        update.addActionListener(e -> updateCustomer());
        delete.addActionListener(e -> deleteCustomer());
        clear.addActionListener(e -> clearCustomerForm());
        south.add(buttonPanel(add, update, delete, clear), BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);

        customerTable.getSelectionModel().addListSelectionListener(e -> fillCustomerForm());
        return panel;
    }

    private JPanel buildSupplierTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JScrollPane(supplierTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(8, 8));
        south.add(formPanel(new Object[][] {
                { "Name", supName },
                { "Today price", supPrice },
                { "Weight (g)", supWeight } }), BorderLayout.WEST);

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");
        add.addActionListener(e -> addSupplier());
        update.addActionListener(e -> updateSupplier());
        delete.addActionListener(e -> deleteSupplier());
        clear.addActionListener(e -> clearSupplierForm());
        south.add(buttonPanel(add, update, delete, clear), BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);

        supplierTable.getSelectionModel().addListSelectionListener(e -> fillSupplierForm());
        return panel;
    }

    private JPanel buildBatchTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JScrollPane(batchTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(8, 8));
        south.add(formPanel(new Object[][] {
                { "Date (yyyy-mm-dd)", batDate },
                { "Quantity", batQty },
                { "Sell price", batSell },
                { "Buy price", batBuy },
                { "Customer", batCustomer },
                { "Supplier", batSupplier } }), BorderLayout.WEST);

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");
        add.addActionListener(e -> addBatch());
        update.addActionListener(e -> updateBatch());
        delete.addActionListener(e -> deleteBatch());
        clear.addActionListener(e -> clearBatchForm());
        south.add(buttonPanel(add, update, delete, clear), BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);

        batchTable.getSelectionModel().addListSelectionListener(e -> fillBatchForm());
        return panel;
    }

    private JPanel buildReportTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        JButton profit = new JButton("Profit per batch");
        JButton perCustomer = new JButton("Sales per customer");
        JButton stats = new JButton("Statistics");
        JButton between = new JButton("Batches between");
        JButton upToPrice = new JButton("Suppliers up to price");

        profit.addActionListener(e -> showProfitReport());
        perCustomer.addActionListener(e -> showSalesPerCustomer());
        stats.addActionListener(e -> showStatsReport());
        between.addActionListener(e -> showBatchesBetween());
        upToPrice.addActionListener(e -> showSuppliersUpToPrice());

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        row1.add(profit);
        row1.add(perCustomer);
        row1.add(stats);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        row2.add(between);
        row2.add(new JLabel("from"));
        row2.add(reportFrom);
        row2.add(new JLabel("to"));
        row2.add(reportTo);
        row2.add(upToPrice);
        row2.add(new JLabel("max price"));
        row2.add(reportPrice);

        JPanel top = new JPanel(new GridLayout(0, 1));
        top.add(row1);
        top.add(row2);

        panel.add(top, BorderLayout.NORTH);
        return panel;
    }

    // ------------------------------------------------------------------
    // customers
    // ------------------------------------------------------------------

    private void addCustomer() {
        try {
            service.createCustomer(requireText(custName.getText(), "Customer name"),
                    custPhone.getText().trim(), custGov.getText().trim(),
                    requireInt(custMin.getText(), 0));
            refreshCustomers();
            clearCustomerForm();
            status("Customer added.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void updateCustomer() {
        try {
            long id = selectedId(customerTable);
            service.updateCustomer(id, requireText(custName.getText(), "Customer name"),
                    custPhone.getText().trim(), custGov.getText().trim(),
                    requireInt(custMin.getText(), 0));
            refreshCustomers();
            status("Customer " + id + " updated.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deleteCustomer() {
        try {
            long id = selectedId(customerTable);
            service.deleteCustomer(id);
            refreshAll();
            clearCustomerForm();
            status("Customer " + id + " deleted.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void fillCustomerForm() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        custName.setText(String.valueOf(customerModel.getValueAt(row, 1)));
        custPhone.setText(String.valueOf(customerModel.getValueAt(row, 2)));
        custGov.setText(String.valueOf(customerModel.getValueAt(row, 3)));
        custMin.setText(String.valueOf(customerModel.getValueAt(row, 4)));
    }

    private void clearCustomerForm() {
        custName.setText("");
        custPhone.setText("");
        custGov.setText("");
        custMin.setText("");
        customerTable.clearSelection();
    }

    // ------------------------------------------------------------------
    // suppliers
    // ------------------------------------------------------------------

    private void addSupplier() {
        try {
            service.createSupplier(requireText(supName.getText(), "Supplier name"),
                    requireDouble(supPrice.getText(), 0),
                    requireDouble(supWeight.getText(), 0));
            refreshSuppliers();
            clearSupplierForm();
            status("Supplier added.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void updateSupplier() {
        try {
            long id = selectedId(supplierTable);
            service.updateSupplier(id, requireText(supName.getText(), "Supplier name"),
                    requireDouble(supPrice.getText(), 0),
                    requireDouble(supWeight.getText(), 0));
            refreshSuppliers();
            status("Supplier " + id + " updated.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deleteSupplier() {
        try {
            long id = selectedId(supplierTable);
            service.deleteSupplier(id);
            refreshAll();
            clearSupplierForm();
            status("Supplier " + id + " deleted.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void fillSupplierForm() {
        int row = supplierTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        supName.setText(String.valueOf(supplierModel.getValueAt(row, 1)));
        supPrice.setText(String.valueOf(supplierModel.getValueAt(row, 2)));
        supWeight.setText(String.valueOf(supplierModel.getValueAt(row, 3)));
    }

    private void clearSupplierForm() {
        supName.setText("");
        supPrice.setText("");
        supWeight.setText("");
        supplierTable.clearSelection();
    }

    // ------------------------------------------------------------------
    // batches
    // ------------------------------------------------------------------

    private void addBatch() {
        try {
            Customer customer = (Customer) batCustomer.getSelectedItem();
            Supplier supplier = (Supplier) batSupplier.getSelectedItem();
            if (customer == null || supplier == null) {
                throw new IllegalStateException("Add a customer and a supplier first");
            }
            service.createBatch(requireDate(batDate.getText()),
                    requireInt(batQty.getText(), 0),
                    requireDouble(batSell.getText(), 0),
                    requireDouble(batBuy.getText(), 0),
                    customer.getId(), supplier.getId());
            refreshBatches();
            clearBatchForm();
            status("Batch added.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void updateBatch() {
        try {
            long id = selectedId(batchTable);
            service.updateBatch(id, requireDate(batDate.getText()),
                    requireInt(batQty.getText(), 0),
                    requireDouble(batSell.getText(), 0),
                    requireDouble(batBuy.getText(), 0));
            refreshBatches();
            status("Batch " + id + " updated.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deleteBatch() {
        try {
            long id = selectedId(batchTable);
            service.deleteBatch(id);
            refreshBatches();
            clearBatchForm();
            status("Batch " + id + " deleted.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void fillBatchForm() {
        int row = batchTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        batDate.setText(String.valueOf(batchModel.getValueAt(row, 1)));
        batQty.setText(String.valueOf(batchModel.getValueAt(row, 2)));
        batSell.setText(String.valueOf(batchModel.getValueAt(row, 3)));
        batBuy.setText(String.valueOf(batchModel.getValueAt(row, 4)));
        selectCustomerByName(String.valueOf(batchModel.getValueAt(row, 5)));
        selectSupplierByName(String.valueOf(batchModel.getValueAt(row, 6)));
    }

    private void clearBatchForm() {
        batDate.setText("");
        batQty.setText("");
        batSell.setText("");
        batBuy.setText("");
        batchTable.clearSelection();
    }

    private void selectCustomerByName(String name) {
        for (int i = 0; i < batCustomer.getItemCount(); i++) {
            Customer customer = batCustomer.getItemAt(i);
            if (customer.getName().equals(name)) {
                batCustomer.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectSupplierByName(String name) {
        for (int i = 0; i < batSupplier.getItemCount(); i++) {
            Supplier supplier = batSupplier.getItemAt(i);
            if (supplier.getName().equals(name)) {
                batSupplier.setSelectedIndex(i);
                return;
            }
        }
    }

    // ------------------------------------------------------------------
    // reports
    // ------------------------------------------------------------------

    private void showProfitReport() {
        List<Object[]> rows = service.profitPerBatch();
        Object[][] data = new Object[rows.size()][6];
        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            data[i] = new Object[] { row[0], row[1], row[2], row[3], row[4],
                    String.format("%.2f", ((Number) row[5]).doubleValue()) };
        }
        setReport(new Object[] { "Batch", "Date", "Customer", "Supplier", "Quantity", "Profit" }, data);
        status("Profit per batch: " + rows.size() + " rows.");
    }

    private void showSalesPerCustomer() {
        List<String[]> rows = service.customerSummary();
        Object[][] data = new Object[rows.size()][4];
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            data[i] = new Object[] { row[0], row[1], row[2], row[3] };
        }
        setReport(new Object[] { "Customer", "Batches", "Value sold", "Profit" }, data);
        status("Sales per customer: " + rows.size() + " rows.");
    }

    private void showStatsReport() {
        double[] minMax = service.minMaxBuyPrice();
        Object[][] data = new Object[][] {
                { "Batches (COUNT)", String.valueOf(service.countBatches()) },
                { "Customers (COUNT)", String.valueOf(service.countCustomers()) },
                { "Suppliers (COUNT)", String.valueOf(service.countSuppliers()) },
                { "Value sold (SUM)", String.format("%.2f", service.totalSold()) },
                { "Average sell price (AVG)", String.format("%.2f", service.averageSellPrice()) },
                { "Lowest buy price (MIN)", String.format("%.2f", minMax[0]) },
                { "Highest buy price (MAX)", String.format("%.2f", minMax[1]) } };
        setReport(new Object[] { "Statistic", "Value" }, data);

        Object[] top = service.topCustomer();
        if (top != null) {
            status("Top customer: " + top[0] + " with " + top[1] + " batches.");
        }
    }

    private void showBatchesBetween() {
        List<Batch> rows = service.findBatchesBetween(requireDate(reportFrom.getText()),
                requireDate(reportTo.getText()));
        Object[][] data = new Object[rows.size()][5];
        for (int i = 0; i < rows.size(); i++) {
            Batch batch = rows.get(i);
            data[i] = new Object[] { batch.getId(), batch.getDate(), batch.getQuantity(),
                    batch.getCustomer() == null ? "-" : batch.getCustomer().getName(),
                    batch.getSupplier() == null ? "-" : batch.getSupplier().getName() };
        }
        setReport(new Object[] { "Batch", "Date", "Quantity", "Customer", "Supplier" }, data);
        status("Batches between the two dates: " + rows.size() + " rows.");
    }

    private void showSuppliersUpToPrice() {
        List<Supplier> rows = service.findSuppliersUpToPrice(requireDouble(reportPrice.getText(), 0));
        Object[][] data = new Object[rows.size()][3];
        for (int i = 0; i < rows.size(); i++) {
            Supplier supplier = rows.get(i);
            data[i] = new Object[] { supplier.getName(), supplier.getTodayPrice(), supplier.getWeight() };
        }
        setReport(new Object[] { "Supplier", "Today price", "Weight (g)" }, data);
        status("Suppliers up to that price: " + rows.size() + " rows.");
    }

    private void setReport(Object[] columns, Object[][] data) {
        reportModel.setDataVector(data, columns);
    }

    // ------------------------------------------------------------------
    // refresh
    // ------------------------------------------------------------------

    private void refreshAll() {
        refreshCustomers();
        refreshSuppliers();
        refreshBatches();
        refreshCombos();
    }

    private void refreshCustomers() {
        customerModel.setRowCount(0);
        for (Customer customer : service.findAllCustomers()) {
            customerModel.addRow(new Object[] { customer.getId(), customer.getName(),
                    customer.getPhone(), customer.getGovernorate(), customer.getMinQuantity() });
        }
    }

    private void refreshSuppliers() {
        supplierModel.setRowCount(0);
        for (Supplier supplier : service.findAllSuppliers()) {
            supplierModel.addRow(new Object[] { supplier.getId(), supplier.getName(),
                    supplier.getTodayPrice(), supplier.getWeight() });
        }
    }

    private void refreshBatches() {
        batchModel.setRowCount(0);
        for (Batch batch : service.findAllBatchesByDateDesc()) {
            batchModel.addRow(new Object[] { batch.getId(), batch.getDate(), batch.getQuantity(),
                    batch.getSellPrice(), batch.getBuyPrice(),
                    batch.getCustomer() == null ? "-" : batch.getCustomer().getName(),
                    batch.getSupplier() == null ? "-" : batch.getSupplier().getName(),
                    String.format("%.2f", batch.getProfit()) });
        }
    }

    private void refreshCombos() {
        Object customer = batCustomer.getSelectedItem();
        Object supplier = batSupplier.getSelectedItem();
        batCustomer.removeAllItems();
        for (Customer c : service.findAllCustomers()) {
            batCustomer.addItem(c);
        }
        batSupplier.removeAllItems();
        for (Supplier s : service.findAllSuppliers()) {
            batSupplier.addItem(s);
        }
        if (customer != null) {
            batCustomer.setSelectedItem(customer);
        }
        if (supplier != null) {
            batSupplier.setSelectedItem(supplier);
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static JPanel formPanel(Object[][] rows) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
        for (Object[] row : rows) {
            panel.add(new JLabel(String.valueOf(row[0])));
            panel.add((java.awt.Component) row[1]);
        }
        return panel;
    }

    private static JPanel buttonPanel(JButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (JButton button : buttons) {
            panel.add(button);
        }
        return panel;
    }

    private static long selectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select a row in the table first");
        }
        return Long.parseLong(String.valueOf(table.getValueAt(row, 0)));
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message + " is required");
        }
        return value.trim();
    }

    private static int requireInt(String value, int defaultValue) {
        String text = value == null ? "" : value.trim();
        return text.isEmpty() ? defaultValue : Integer.parseInt(text);
    }

    private static double requireDouble(String value, double defaultValue) {
        String text = value == null ? "" : value.trim();
        return text.isEmpty() ? defaultValue : Double.parseDouble(text);
    }

    private static LocalDate requireDate(String value) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Date is required (yyyy-mm-dd)");
        }
        return LocalDate.parse(text);
    }

    private void status(String message) {
        statusLabel.setText(" " + message);
    }

    private void showError(Throwable ex) {
        String message = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        statusLabel.setText(" " + message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static DefaultTableModel readOnlyModel(Object[] columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void launch() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look and feel is fine
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Font font = new Font("SansSerif", Font.PLAIN, 13);
                UIManager.put("Label.font", font);
                UIManager.put("Button.font", font);
                UIManager.put("Table.font", font);
                new MainFrame().setVisible(true);
            }
        });
    }
}
