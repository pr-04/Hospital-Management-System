package com.hospital.gui;

import com.hospital.model.Doctor;
import com.hospital.service.DoctorService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DoctorPanel extends JPanel {

    private DoctorService service = new DoctorService();
    private JTable table;
    private DefaultTableModel tableModel;

    public DoctorPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setOpaque(false);
        
        JButton addBtn = createStyledButton("Register Doctor", new Color(60, 180, 120), true);
        JButton editBtn = createStyledButton("Edit", new Color(100, 100, 120), false);
        JButton delBtn = createStyledButton("Remove", new Color(220, 80, 80), false);
        JButton refreshBtn = createStyledButton("Refresh", new Color(80, 80, 100), false);
        
        JTextField searchField = new JTextField(15);
        searchField.putClientProperty("JTextField.placeholderText", "Specialization...");
        JButton searchBtn = createStyledButton("Search", new Color(60, 120, 240), true);
        
        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(delBtn);
        toolbar.add(refreshBtn);
        toolbar.add(new JSeparator(SwingConstants.VERTICAL));
        toolbar.add(searchField);
        toolbar.add(searchBtn);
        add(toolbar, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Name", "Specialization", "Phone", "Email", "Salary"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 70)));
        add(scrollPane, BorderLayout.CENTER);
        
        // Actions
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        delBtn.addActionListener(e -> deleteDoctor());
        refreshBtn.addActionListener(e -> loadData());
        searchBtn.addActionListener(e -> searchData(searchField.getText().trim()));
        
        loadData();
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        List<Doctor> list = service.getAllDoctors();
        for (Doctor d : list) {
            tableModel.addRow(new Object[]{
                d.getId(), d.getName(), d.getSpecialization(),
                d.getPhone(), d.getEmail(), d.getSalary()
            });
        }
    }
    
    private void searchData(String keyword) {
        if (keyword.isEmpty()) { loadData(); return; }
        tableModel.setRowCount(0);
        List<Doctor> list = service.searchBySpecialization(keyword);
        for (Doctor d : list) {
            tableModel.addRow(new Object[]{
                d.getId(), d.getName(), d.getSpecialization(),
                d.getPhone(), d.getEmail(), d.getSalary()
            });
        }
    }
    
    private void showAddDialog() {
        JDialog dialog = createStyledDialog("Doctor Registration", 400, 400);
        JPanel form = createFormPanel(6, 2);
        
        JTextField nameField = new JTextField();
        JTextField specField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField salaryField = new JTextField();
        
        addFormField(form, "Doctor Name", nameField);
        addFormField(form, "Specialization", specField);
        addFormField(form, "Phone", phoneField);
        addFormField(form, "Email", emailField);
        addFormField(form, "Monthly Salary", salaryField);
        
        JButton btn = createStyledButton("Save Doctor info", new Color(60, 180, 120), true);
        btn.addActionListener(e -> {
            try {
                Doctor d = new Doctor();
                d.setName(nameField.getText().trim());
                d.setSpecialization(specField.getText().trim());
                d.setPhone(phoneField.getText().trim());
                d.setEmail(emailField.getText().trim());
                d.setSalary(Double.parseDouble(salaryField.getText().trim()));
                JOptionPane.showMessageDialog(dialog, service.addDoctor(d));
                dialog.dispose();
                loadData();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Check salary numeric value."); }
        });
        
        dialog.add(form, BorderLayout.CENTER);
        JPanel ft = new JPanel(); ft.setOpaque(false); ft.add(btn);
        dialog.add(ft, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a doctor."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        Doctor exi = service.getById(id);
        
        JDialog dialog = createStyledDialog("Modify Doctor Record", 400, 400);
        JPanel form = createFormPanel(6, 2);
        
        JTextField nameField = new JTextField(exi.getName());
        JTextField specField = new JTextField(exi.getSpecialization());
        JTextField phoneField = new JTextField(exi.getPhone());
        JTextField emailField = new JTextField(exi.getEmail());
        JTextField salaryField = new JTextField(String.valueOf(exi.getSalary()));
        
        addFormField(form, "Name", nameField);
        addFormField(form, "Spec.", specField);
        addFormField(form, "Phone", phoneField);
        addFormField(form, "Email", emailField);
        addFormField(form, "Salary", salaryField);
        
        JButton btn = createStyledButton("Update Database", new Color(60, 120, 240), true);
        btn.addActionListener(e -> {
            try {
                Doctor d = new Doctor(); d.setId(id);
                d.setName(nameField.getText().trim()); d.setSpecialization(specField.getText().trim());
                d.setPhone(phoneField.getText().trim()); d.setEmail(emailField.getText().trim());
                d.setSalary(Double.parseDouble(salaryField.getText().trim()));
                JOptionPane.showMessageDialog(dialog, service.updateDoctor(d));
                dialog.dispose(); loadData();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Error in salary."); }
        });
        
        dialog.add(form, BorderLayout.CENTER);
        JPanel ft = new JPanel(); ft.setOpaque(false); ft.add(btn);
        dialog.add(ft, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deleteDoctor() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Remove Doctor " + id + "?", "Confirm", 0) == 0) {
            JOptionPane.showMessageDialog(this, service.deleteDoctor(id));
            loadData();
        }
    }

    // Reuse helper methods...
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
