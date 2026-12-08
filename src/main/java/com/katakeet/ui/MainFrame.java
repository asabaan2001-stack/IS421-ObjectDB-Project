package com.katakeet.ui;

import com.katakeet.KatakeetService;
import com.katakeet.entity.Batch;
import com.katakeet.entity.Customer;
import com.katakeet.entity.Payment;
import com.katakeet.entity.PaymentType;
import com.katakeet.entity.Supplier;

import java.awt.BorderLayout;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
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
 * Simple Swing GUI (the bonus part of the project).
 * Five tabs: customers, suppliers, batches, payments and reports.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final KatakeetService service = new KatakeetService();

    // customers
    private final DefaultTableModel customerModel =
            readOnlyModel(new Object[] { "#", "الاسم", "التليفون", "المحافظة", "أقل كمية" });
    private final JTable customerTable = new JTable(customerModel);
    private final JTextField custName = new JTextField();
    private final JTextField custPhone = new JTextField();
    private final JTextField custGov = new JTextField();
    private final JTextField custMin = new JTextField();

    // suppliers
    private final DefaultTableModel supplierModel =
            readOnlyModel(new Object[] { "#", "الشركة", "سعر النهاردة", "الوزن (جرام)" });
    private final JTable supplierTable = new JTable(supplierModel);
    private final JTextField supName = new JTextField();
    private final JTextField supPrice = new JTextField();
    private final JTextField supWeight = new JTextField();

    // batches
    private final DefaultTableModel batchModel = readOnlyModel(new Object[] {
            "#", "التاريخ", "الكمية", "سعر البيع", "سعر الشراء", "العميل", "الشركة", "الربح", "التسليم" });
    private final JTable batchTable = new JTable(batchModel);
    private final JTextField batDate = new JTextField();
    private final JTextField batQty = new JTextField();
    private final JTextField batSell = new JTextField();
    private final JTextField batBuy = new JTextField();
    private final JTextField batDriver = new JTextField();
    private final JTextField batPlate = new JTextField();
    private final JComboBox<Customer> batCustomer = new JComboBox<Customer>();
    private final JComboBox<Supplier> batSupplier = new JComboBox<Supplier>();

    // payments
    private final DefaultTableModel paymentModel =
            readOnlyModel(new Object[] { "#", "التاريخ", "المبلغ", "النوع", "العميل", "الدفعة" });
    private final JTable paymentTable = new JTable(paymentModel);
    private final JTextField payDate = new JTextField();
    private final JTextField payAmount = new JTextField();
    private final JTextField payBatchId = new JTextField();
    private final JComboBox<String> payType =
            new JComboBox<String>(new String[] { "عربون (DEPOSIT)", "سداد (SETTLEMENT)" });
    private final JComboBox<Customer> payCustomer = new JComboBox<Customer>();

    // reports
    private final DefaultTableModel reportModel = readOnlyModel(new Object[] { "التقرير" });
    private final JTable reportTable = new JTable(reportModel);
    private final JTextField reportFrom = new JTextField(9);
    private final JTextField reportTo = new JTextField(9);
    private final JTextField reportPrice = new JTextField(6);

    private final JLabel statusLabel = new JLabel(" ");

    public MainFrame() {
        super("كتاكيت - إدارة العملاء والدفعات (IS421 ObjectDB)");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                service.close();
                dispose();
                System.exit(0);
            }
        });
        setSize(1150, 720);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("العملاء", buildCustomerTab());
        tabs.addTab("الشركات", buildSupplierTab());
        tabs.addTab("الدفعات", buildBatchTab());
        tabs.addTab("الفلوس", buildPaymentTab());
        tabs.addTab("التقارير", buildReportTab());
        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        batDate.setText(LocalDate.now().toString());
        payDate.setText(LocalDate.now().toString());
        reportFrom.setText(LocalDate.now().minusMonths(1).toString());
        reportTo.setText(LocalDate.now().toString());
        refreshAll();
        status("جاهز - قاعدة البيانات: katakeet.odb");
    }

    // ------------------------------------------------------------------
    // customers tab
    // ------------------------------------------------------------------

    private JPanel buildCustomerTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        customerTable.setRowHeight(24);
        customerTable.getSelectionModel().addListSelectionListener(e -> fillCustomerForm());
        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("بيانات العميل"));
        form.add(new JLabel("الاسم:"));
        form.add(custName);
        form.add(new JLabel("التليفون:"));
        form.add(custPhone);
        form.add(new JLabel("المحافظة:"));
        form.add(custGov);
        form.add(new JLabel("أقل كمية:"));
        form.add(custMin);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("إضافة عميل");
        add.addActionListener(e -> addCustomer());
        JButton update = new JButton("تعديل المحدد");
        update.addActionListener(e -> updateCustomer());
        JButton delete = new JButton("حذف المحدد");
        delete.addActionListener(e -> deleteCustomer());
        JButton clear = new JButton("تفريغ الحقول");
        clear.addActionListener(e -> clearCustomerForm());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void addCustomer() {
        try {
            String name = requireText(custName.getText(), "اكتب اسم العميل");
            service.createCustomer(name, custPhone.getText().trim(), custGov.getText().trim(),
                    requireInt(custMin.getText(), 0));
            refreshCustomers();
            clearCustomerForm();
            status("تم إضافة العميل: " + name);
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void updateCustomer() {
        long id = selectedId(customerTable);
        if (id < 0) {
            status("اختار عميل من الجدول الأول");
            return;
        }
        try {
            String name = requireText(custName.getText(), "اكتب اسم العميل");
            service.updateCustomer(id, name, custPhone.getText().trim(), custGov.getText().trim(),
                    requireInt(custMin.getText(), 0));
            refreshCustomers();
            status("تم تعديل العميل #" + id);
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deleteCustomer() {
        long id = selectedId(customerTable);
        if (id < 0) {
            status("اختار عميل من الجدول الأول");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "متأكد إنك عايز تحذف العميل #" + id + "؟",
                "تأكيد الحذف", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteCustomer(id);
            refreshAll();
            clearCustomerForm();
            status("تم حذف العميل #" + id);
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
    // suppliers tab
    // ------------------------------------------------------------------

    private JPanel buildSupplierTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        supplierTable.setRowHeight(24);
        supplierTable.getSelectionModel().addListSelectionListener(e -> fillSupplierForm());
        panel.add(new JScrollPane(supplierTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("بيانات الشركة"));
        form.add(new JLabel("اسم الشركة:"));
        form.add(supName);
        form.add(new JLabel("سعر النهاردة:"));
        form.add(supPrice);
        form.add(new JLabel("الوزن (جرام):"));
        form.add(supWeight);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("إضافة شركة");
        add.addActionListener(e -> addSupplier());
        JButton update = new JButton("تعديل المحدد");
        update.addActionListener(e -> updateSupplier());
        JButton delete = new JButton("حذف المحدد");
        delete.addActionListener(e -> deleteSupplier());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void addSupplier() {
        try {
            String name = requireText(supName.getText(), "اكتب اسم الشركة");
            service.createSupplier(name, requireDouble(supPrice.getText(), 0), requireDouble(supWeight.getText(), 0));
            refreshSuppliers();
            refreshCombos();
            supName.setText("");
            supPrice.setText("");
            supWeight.setText("");
            status("تم إضافة الشركة: " + name);
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void updateSupplier() {
        long id = selectedId(supplierTable);
        if (id < 0) {
            status("اختار شركة من الجدول الأول");
            return;
        }
        try {
            service.updateSupplier(id, requireText(supName.getText(), "اكتب اسم الشركة"),
                    requireDouble(supPrice.getText(), 0), requireDouble(supWeight.getText(), 0));
            refreshSuppliers();
            refreshCombos();
            status("تم تعديل الشركة #" + id);
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deleteSupplier() {
        long id = selectedId(supplierTable);
        if (id < 0) {
            status("اختار شركة من الجدول الأول");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "متأكد إنك عايز تحذف الشركة #" + id + "؟",
                "تأكيد الحذف", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteSupplier(id);
            refreshSuppliers();
            refreshCombos();
            status("تم حذف الشركة #" + id);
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

    // ------------------------------------------------------------------
    // batches tab
    // ------------------------------------------------------------------

    private JPanel buildBatchTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        batchTable.setRowHeight(24);
        batchTable.getSelectionModel().addListSelectionListener(e -> fillBatchForm());
        panel.add(new JScrollPane(batchTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("بيانات الدفعة"));
        form.add(new JLabel("التاريخ (سنة-شهر-يوم):"));
        form.add(batDate);
        form.add(new JLabel("الكمية:"));
        form.add(batQty);
        form.add(new JLabel("سعر البيع:"));
        form.add(batSell);
        form.add(new JLabel("سعر الشراء:"));
        form.add(batBuy);
        form.add(new JLabel("العميل:"));
        form.add(batCustomer);
        form.add(new JLabel("الشركة:"));
        form.add(batSupplier);
        form.add(new JLabel("اسم السواق:"));
        form.add(batDriver);
        form.add(new JLabel("رقم العربية:"));
        form.add(batPlate);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("إضافة دفعة");
        add.addActionListener(e -> addBatch());
        JButton update = new JButton("تعديل المحدد");
        update.addActionListener(e -> updateBatch());
        JButton delivered = new JButton("تغيير حالة التسليم");
        delivered.addActionListener(e -> toggleDelivered());
        JButton delete = new JButton("حذف المحدد");
        delete.addActionListener(e -> deleteBatch());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delivered);
        buttons.add(delete);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void addBatch() {
        try {
            Customer customer = (Customer) batCustomer.getSelectedItem();
            Supplier supplier = (Supplier) batSupplier.getSelectedItem();
            if (customer == null || supplier == null) {
                status("لازم يكون فيه عميل وشركة الأول");
                return;
            }
            service.createBatch(requireDate(batDate.getText()), requireInt(batQty.getText(), 0),
                    requireDouble(batSell.getText(), 0), requireDouble(batBuy.getText(), 0),
                    customer.getId(), supplier.getId(), batDriver.getText(), batPlate.getText());
            refreshBatches();
            refreshPayments();
            batQty.setText("");
            batSell.setText("");
            batBuy.setText("");
            batDriver.setText("");
            batPlate.setText("");
            status("تم إضافة دفعة جديدة للعميل: " + customer.getName());
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void updateBatch() {
        long id = selectedId(batchTable);
        if (id < 0) {
            status("اختار دفعة من الجدول الأول");
            return;
        }
        try {
            service.updateBatch(id, requireDate(batDate.getText()), requireInt(batQty.getText(), 0),
                    requireDouble(batSell.getText(), 0), requireDouble(batBuy.getText(), 0));
            refreshBatches();
            status("تم تعديل الدفعة #" + id);
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void toggleDelivered() {
        long id = selectedId(batchTable);
        if (id < 0) {
            status("اختار دفعة من الجدول الأول");
            return;
        }
        try {
            Batch batch = service.findBatch(id);
            boolean now = batch.getDeliveryNote() != null && batch.getDeliveryNote().isDelivered();
            service.markDelivered(id, !now);
            refreshBatches();
            status("الدفعة #" + id + " بقت " + (!now ? "متسلمة" : "مش متسلمة"));
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deleteBatch() {
        long id = selectedId(batchTable);
        if (id < 0) {
            status("اختار دفعة من الجدول الأول");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "متأكد إنك عايز تحذف الدفعة #" + id + "؟",
                "تأكيد الحذف", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteBatch(id);
            refreshBatches();
            refreshPayments();
            status("تم حذف الدفعة #" + id);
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

    private void selectCustomerByName(String name) {
        for (int i = 0; i < batCustomer.getItemCount(); i++) {
            if (batCustomer.getItemAt(i).getName().equals(name)) {
                batCustomer.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectSupplierByName(String name) {
        for (int i = 0; i < batSupplier.getItemCount(); i++) {
            if (batSupplier.getItemAt(i).getName().equals(name)) {
                batSupplier.setSelectedIndex(i);
                return;
            }
        }
    }

    // ------------------------------------------------------------------
    // payments tab
    // ------------------------------------------------------------------

    private JPanel buildPaymentTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        paymentTable.setRowHeight(24);
        paymentTable.getSelectionModel().addListSelectionListener(e -> fillPaymentForm());
        panel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("بيانات الدفعة المالية"));
        form.add(new JLabel("التاريخ (سنة-شهر-يوم):"));
        form.add(payDate);
        form.add(new JLabel("المبلغ:"));
        form.add(payAmount);
        form.add(new JLabel("النوع:"));
        form.add(payType);
        form.add(new JLabel("العميل:"));
        form.add(payCustomer);
        form.add(new JLabel("رقم الدفعة (اختياري):"));
        form.add(payBatchId);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("إضافة دفعة فلوس");
        add.addActionListener(e -> addPayment());
        JButton update = new JButton("تعديل المحدد");
        update.addActionListener(e -> updatePayment());
        JButton delete = new JButton("حذف المحدد");
        delete.addActionListener(e -> deletePayment());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void addPayment() {
        try {
            Customer customer = (Customer) payCustomer.getSelectedItem();
            if (customer == null) {
                status("لازم يكون فيه عميل الأول");
                return;
            }
            service.createPayment(requireDate(payDate.getText()), requireDouble(payAmount.getText(), 0),
                    selectedType(), customer.getId(), requireInt(payBatchId.getText(), 0));
            refreshPayments();
            payAmount.setText("");
            status("تم تسجيل دفعة للعميل: " + customer.getName());
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void updatePayment() {
        long id = selectedId(paymentTable);
        if (id < 0) {
            status("اختار دفعة من الجدول الأول");
            return;
        }
        try {
            service.updatePayment(id, requireDate(payDate.getText()),
                    requireDouble(payAmount.getText(), 0), selectedType());
            refreshPayments();
            status("تم تعديل الدفعة #" + id);
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deletePayment() {
        long id = selectedId(paymentTable);
        if (id < 0) {
            status("اختار دفعة من الجدول الأول");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "متأكد إنك عايز تحذف الدفعة #" + id + "؟",
                "تأكيد الحذف", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deletePayment(id);
            refreshPayments();
            status("تم حذف الدفعة #" + id);
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private PaymentType selectedType() {
        return payType.getSelectedIndex() == 0 ? PaymentType.DEPOSIT : PaymentType.SETTLEMENT;
    }

    private void fillPaymentForm() {
        int row = paymentTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        payDate.setText(String.valueOf(paymentModel.getValueAt(row, 1)));
        payAmount.setText(String.valueOf(paymentModel.getValueAt(row, 2)));
        String type = String.valueOf(paymentModel.getValueAt(row, 3));
        payType.setSelectedIndex(type.startsWith("عربون") ? 0 : 1);
    }

    // ------------------------------------------------------------------
    // reports tab
    // ------------------------------------------------------------------

    private JPanel buildReportTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        reportTable.setRowHeight(24);
        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton profit = new JButton("أرباح الدفعات");
        profit.addActionListener(e -> showProfitReport());
        JButton balances = new JButton("أرصدة العملاء");
        balances.addActionListener(e -> showBalanceReport());
        JButton stats = new JButton("إحصائيات");
        stats.addActionListener(e -> showStatsReport());
        JButton between = new JButton("دفعات بين تاريخين");
        between.addActionListener(e -> showBatchesBetween());
        JButton cheap = new JButton("شركات حتى سعر");
        cheap.addActionListener(e -> showSuppliersUpToPrice());

        buttons.add(profit);
        buttons.add(balances);
        buttons.add(stats);

        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        inputs.add(between);
        inputs.add(new JLabel("من:"));
        inputs.add(reportFrom);
        inputs.add(new JLabel("إلى:"));
        inputs.add(reportTo);
        inputs.add(cheap);
        inputs.add(new JLabel("أقصى سعر:"));
        inputs.add(reportPrice);

        JPanel south = new JPanel(new GridLayout(0, 1));
        south.add(buttons);
        south.add(inputs);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void showProfitReport() {
        List<Object[]> rows = new ArrayList<Object[]>();
        for (Object[] row : service.profitPerBatch()) {
            rows.add(new Object[] { row[0], row[1], row[2], row[3], row[4],
                    String.format("%.2f", ((Number) row[5]).doubleValue()) });
        }
        setReport(new Object[] { "رقم الدفعة", "التاريخ", "العميل", "الشركة", "الكمية", "الربح" }, rows);
        status("تقرير أرباح الدفعات - " + rows.size() + " دفعة");
    }

    private void showBalanceReport() {
        List<Object[]> rows = new ArrayList<Object[]>();
        for (String[] row : service.customerBalances()) {
            rows.add(new Object[] { row[0], row[1], row[2], row[3] });
        }
        setReport(new Object[] { "العميل", "إجمالي المشتريات", "إجمالي المدفوع", "المتبقي" }, rows);
        status("تقرير أرصدة العملاء - " + rows.size() + " عميل");
    }

    private void showStatsReport() {
        double[] minMax = service.minMaxBuyPrice();
        Object[] top = service.topCustomer();
        List<Object[]> rows = new ArrayList<Object[]>();
        rows.add(new Object[] { "عدد الدفعات", service.countBatches() });
        rows.add(new Object[] { "عدد دفعات الفلوس", service.countPayments() });
        rows.add(new Object[] { "إجمالي المدفوعات", String.format("%.2f", service.totalPayments()) });
        rows.add(new Object[] { "متوسط سعر البيع", String.format("%.2f", service.averageSellPrice()) });
        rows.add(new Object[] { "أقل سعر شراء", String.format("%.2f", minMax[0]) });
        rows.add(new Object[] { "أعلى سعر شراء", String.format("%.2f", minMax[1]) });
        rows.add(new Object[] { "أكبر عميل", top == null ? "-" : top[0] + " (" + top[1] + " دفعة)" });
        setReport(new Object[] { "البند", "القيمة" }, rows);
        status("تقرير الإحصائيات (COUNT / SUM / AVG / MIN / MAX)");
    }

    private void showBatchesBetween() {
        try {
            List<Batch> batches = service.findBatchesBetween(
                    requireDate(reportFrom.getText()), requireDate(reportTo.getText()));
            List<Object[]> rows = new ArrayList<Object[]>();
            for (Batch batch : batches) {
                rows.add(new Object[] { batch.getId(), batch.getDate(), batch.getQuantity(),
                        batch.getSellPrice(), batch.getCustomer().getName(), batch.getSupplier().getName() });
            }
            setReport(new Object[] { "رقم الدفعة", "التاريخ", "الكمية", "سعر البيع", "العميل", "الشركة" }, rows);
            status("دفعات بين تاريخين - " + rows.size() + " دفعة");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void showSuppliersUpToPrice() {
        try {
            List<Supplier> suppliers = service.findSuppliersUpToPrice(requireDouble(reportPrice.getText(), 0));
            List<Object[]> rows = new ArrayList<Object[]>();
            for (Supplier supplier : suppliers) {
                rows.add(new Object[] { supplier.getName(), supplier.getTodayPrice(), supplier.getWeight() });
            }
            setReport(new Object[] { "الشركة", "سعر النهاردة", "الوزن (جرام)" }, rows);
            status("شركات حتى سعر " + reportPrice.getText());
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void setReport(Object[] columns, List<Object[]> rows) {
        reportModel.setDataVector(rows.toArray(new Object[0][]), columns);
    }

    // ------------------------------------------------------------------
    // refresh + helpers
    // ------------------------------------------------------------------

    private void refreshAll() {
        refreshCustomers();
        refreshSuppliers();
        refreshBatches();
        refreshPayments();
        refreshCombos();
    }

    private void refreshCustomers() {
        customerModel.setRowCount(0);
        for (Customer customer : service.findAllCustomers()) {
            customerModel.addRow(new Object[] { customer.getId(), customer.getName(), customer.getPhone(),
                    customer.getGovernorate(), customer.getMinQuantity() });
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
        for (Batch batch : service.findAllBatches()) {
            String delivered = batch.getDeliveryNote() == null ? "-"
                    : (batch.getDeliveryNote().isDelivered() ? "متسلمة" : "مش متسلمة");
            batchModel.addRow(new Object[] { batch.getId(), batch.getDate(), batch.getQuantity(),
                    batch.getSellPrice(), batch.getBuyPrice(), batch.getCustomer().getName(),
                    batch.getSupplier().getName(), String.format("%.2f", batch.getProfit()), delivered });
        }
    }

    private void refreshPayments() {
        paymentModel.setRowCount(0);
        for (Payment payment : service.findAllPayments()) {
            String type = payment.getType() == PaymentType.DEPOSIT ? "عربون" : "سداد";
            paymentModel.addRow(new Object[] { payment.getId(), payment.getDate(), payment.getAmount(), type,
                    payment.getCustomer().getName(),
                    payment.getBatch() == null ? "-" : "#" + payment.getBatch().getId() });
        }
    }

    private void refreshCombos() {
        Object selectedCustomer = batCustomer.getSelectedItem();
        Object selectedSupplier = batSupplier.getSelectedItem();
        batCustomer.removeAllItems();
        payCustomer.removeAllItems();
        for (Customer customer : service.findAllCustomers()) {
            batCustomer.addItem(customer);
            payCustomer.addItem(customer);
        }
        batSupplier.removeAllItems();
        for (Supplier supplier : service.findAllSuppliers()) {
            batSupplier.addItem(supplier);
        }
        if (selectedCustomer != null) {
            batCustomer.setSelectedItem(selectedCustomer);
        }
        if (selectedSupplier != null) {
            batSupplier.setSelectedItem(selectedSupplier);
        }
    }

    private static long selectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return Long.parseLong(String.valueOf(table.getModel().getValueAt(row, 0)));
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static int requireInt(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("رقم غلط: " + value);
        }
    }

    private static double requireDouble(String value, double defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("رقم غلط: " + value);
        }
    }

    private static LocalDate requireDate(String value) {
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new IllegalArgumentException("التاريخ لازم يكون بالشكل 2026-12-08");
        }
    }

    private void status(String message) {
        statusLabel.setText("  " + message);
    }

    private void showError(Throwable ex) {
        String message = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        JOptionPane.showMessageDialog(this, message, "خطأ", JOptionPane.ERROR_MESSAGE);
        status("خطأ: " + message);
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

    /**
     * Pick a font that can draw Arabic letters and Latin letters/digits,
     * so the tables never show empty boxes.
     */
    private static Font uiFont() {
        String[] candidates = { "Segoe UI", "Tahoma", "DejaVu Sans", "Noto Sans Arabic", "Dialog" };
        for (String name : candidates) {
            Font font = new Font(name, Font.PLAIN, 14);
            boolean installed = font.getFamily().equalsIgnoreCase(name);
            boolean complete = font.canDisplay('\u0623') && font.canDisplay('\u0643')
                    && font.canDisplay('A') && font.canDisplay('#') && font.canDisplay('-');
            if (installed && complete) {
                return font;
            }
        }
        return new Font(Font.DIALOG, Font.PLAIN, 14);
    }

    public static void launch() {
        Font font = uiFont();
        String[] keys = { "Label.font", "Button.font", "TextField.font", "TextArea.font", "Table.font",
                "TableHeader.font", "ComboBox.font", "TabbedPane.font", "OptionPane.messageFont",
                "OptionPane.buttonFont", "TitledBorder.font" };
        for (String key : keys) {
            UIManager.put(key, font);
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look and feel is fine
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }
}
