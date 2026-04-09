package com.hospital.gui;

import com.hospital.model.Appointment;
import com.hospital.model.Bill;
import com.hospital.model.Patient;
import com.hospital.service.AppointmentService;
import com.hospital.service.BillingService;
import com.hospital.service.PatientService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class BillingPanel extends JPanel {

    private BillingService service = new BillingService();
    private PatientService pService = new PatientService();
    private AppointmentService aService = new AppointmentService();
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;

    public BillingPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setOpaque(false);
        
        JButton addBtn = createStyledButton("Generate New Bill", new Color(60, 180, 120), true);
        JButton paidBtn = createStyledButton("Confirm Payment", new Color(60, 120, 240), true);
        JButton unpaidBtn = createStyledButton("Show Pending", new Color(220, 150, 50), false);
        JButton allBtn = createStyledButton("Show All", new Color(100, 100, 120), false);
        JButton delBtn = createStyledButton("Delete", new Color(220, 80, 80), false);
        
        toolbar.add(addBtn);
        toolbar.add(new JSeparator(SwingConstants.VERTICAL));
        toolbar.add(paidBtn);
        toolbar.add(unpaidBtn);
        toolbar.add(allBtn);
        toolbar.add(delBtn);
        add(toolbar, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Patient", "Appt ID", "Amount (₹)", "Status", "Bill Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Status Column Styling
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                l.setHorizontalAlignment(CENTER);
                String s = (String) value;
                if ("PAID".equals(s)) l.setForeground(new Color(100, 220, 100));
                else l.setForeground(new Color(220, 100, 100));
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                return l;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 70)));
        add(scrollPane, BorderLayout.CENTER);
        
        // Summary Footer
        summaryLabel = new JLabel(" Total Revenue: ₹0.00  |  Unpaid Due: ₹0.00 ");
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        summaryLabel.setForeground(Color.WHITE);
        summaryLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        summaryLabel.setBorder(new EmptyBorder(15, 10, 10, 10));
        add(summaryLabel, BorderLayout.SOUTH);
        
        // Actions
        addBtn.addActionListener(e -> showAddDialog());
        paidBtn.addActionListener(e -> markPaid());
        unpaidBtn.addActionListener(e -> loadUnpaidData());
        allBtn.addActionListener(e -> loadData());
        delBtn.addActionListener(e -> deleteBill());
        
        loadData();
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        List<Bill> list = service.getAllBills();
        double revenue = 0; double unpaid = 0;
        for (Bill b : list) {
            String pName = b.getPatientName() != null ? b.getPatientName() : "P-ID: " + b.getPatientId();
            String st = b.isPaid() ? "PAID" : "PENDING";
            tableModel.addRow(new Object[]{ b.getId(), pName, (b.getAppointmentId()>0?b.getAppointmentId():"N/A"), b.getTotalAmount(), st, b.getBillDate() });
            if (b.isPaid()) revenue += b.getTotalAmount(); else unpaid += b.getTotalAmount();
        }
        summaryLabel.setText(String.format("Total Revenue: ₹%.2f  |  Pending Collections: ₹%.2f ", revenue, unpaid));
    }
    
    private void loadUnpaidData() {
        tableModel.setRowCount(0);
        List<Bill> list = service.getUnpaidBills();
        double unpaid = 0;
        for (Bill b : list) {
            String pName = b.getPatientName() != null ? b.getPatientName() : "P-ID: " + b.getPatientId();
            tableModel.addRow(new Object[]{ b.getId(), pName, (b.getAppointmentId()>0?b.getAppointmentId():"N/A"), b.getTotalAmount(), "PENDING", b.getBillDate() });
            unpaid += b.getTotalAmount();
        }
        summaryLabel.setText(String.format("Viewing Pending Only  |  Total Outstanding: ₹%.2f ", unpaid));
    }
    
    private void showAddDialog() {
        List<Patient> lp = pService.getAllPatients();
        List<Appointment> la = aService.getAllAppointments();
        if (lp.isEmpty()) { JOptionPane.showMessageDialog(this, "No patients found."); return; }
        
        JDialog d = createStyledDialog("Create Invoice", 400, 400);
        JPanel f = createFormPanel(5, 2);
        
        JComboBox<String> pC = new JComboBox<>();
        for(Patient p : lp) pC.addItem(p.getId() + " - " + p.getName());
        
        JComboBox<String> aC = new JComboBox<>();
        aC.addItem("None (General Invoice)");
        for(Appointment a : la) aC.addItem("Appt ID: " + a.getId() + " (" + a.getDate() + ")");
        
        JTextField amtF = new JTextField();
        JTextField dtF = new JTextField(LocalDate.now().toString());
        
        addFormField(f, "Patient", pC);
        addFormField(f, "Appointment Ref.", aC);
        addFormField(f, "Total Amount (₹)", amtF);
        addFormField(f, "Billing Date", dtF);
        
        JButton btn = createStyledButton("Generate Bill", new Color(60, 180, 120), true);
        btn.addActionListener(e -> {
            try {
                int pid = lp.get(pC.getSelectedIndex()).getId();
                int aid = (aC.getSelectedIndex() > 0) ? la.get(aC.getSelectedIndex()-1).getId() : 0;
                double amt = Double.parseDouble(amtF.getText().trim());
                JOptionPane.showMessageDialog(d, service.addBill(new Bill(0, pid, aid, amt, false, dtF.getText().trim())));
                d.dispose(); loadData();
            } catch (Exception ex) { JOptionPane.showMessageDialog(d, "Invalid amount."); }
        });
        
        d.add(f, BorderLayout.CENTER);
        JPanel ft = new JPanel(); ft.setOpaque(false); ft.add(btn);
        d.add(ft, BorderLayout.SOUTH);
        d.setVisible(true);
    }
    
    private void markPaid() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(row, 0);
        JOptionPane.showMessageDialog(this, service.markAsPaid(id));
        loadData();
    }
    
    private void deleteBill() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete Invoice #" + id + "?", "Verify", 0) == 0) {
            JOptionPane.showMessageDialog(this, service.deleteBill(id));
            loadData();
        }
    }

    // Common UI Helpers
    private JButton createStyledButton(String text, Color bg, boolean solid) {
        JButton btn = new JButton(text);
        btn.putClientProperty("JButton.buttonType", "roundRect");
        if (solid) { btn.setBackground(bg); btn.setForeground(Color.WHITE); } else { btn.setForeground(bg); }
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        return btn;
    }

    private JDialog createStyledDialog(String title, int w, int h) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        d.setSize(w, h); d.setLocationRelativeTo(this); d.setLayout(new BorderLayout());
        ((JPanel)d.getContentPane()).setBorder(new EmptyBorder(20,20,20,20));
        return d;
    }

    private JPanel createFormPanel(int r, int c) {
        JPanel p = new JPanel(new GridLayout(r, c, 10, 15)); p.setOpaque(false); return p;
    }

    private void addFormField(JPanel p, String label, JComponent comp) {
        JLabel l = new JLabel(label); l.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        p.add(l); p.add(comp);
    }
}
