package com.hospital.gui;

import com.hospital.model.Patient;
import com.hospital.service.PatientService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PatientPanel extends JPanel {

    private PatientService service = new PatientService();
    private JTable table;
    private DefaultTableModel tableModel;

    public PatientPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setOpaque(false);
        
        JButton addBtn = createStyledButton("Add New Patient", new Color(60, 180, 120), true);
        JButton editBtn = createStyledButton("Edit", new Color(100, 100, 120), false);
        JButton delBtn = createStyledButton("Delete", new Color(220, 80, 80), false);
        JButton refreshBtn = createStyledButton("Refresh", new Color(80, 80, 100), false);
        
        JTextField searchField = new JTextField(15);
        searchField.putClientProperty("JTextField.placeholderText", "Search by name...");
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
        String[] columns = {"ID", "Name", "Age", "Gender", "Phone", "Address", "Blood Group"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setIntercellSpacing(new Dimension(10, 5));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Alternate row colors and centring for some columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 70)));
        add(scrollPane, BorderLayout.CENTER);
        
        // Actions
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        delBtn.addActionListener(e -> deletePatient());
        refreshBtn.addActionListener(e -> loadData());
        searchBtn.addActionListener(e -> searchData(searchField.getText().trim()));
        
        loadData();
    }
    
    private JButton createStyledButton(String text, Color bg, boolean solid) {
        JButton btn = new JButton(text);
        btn.putClientProperty("JButton.buttonType", "roundRect");
        if (solid) {
            btn.setBackground(bg);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setForeground(bg);
        }
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        return btn;
    }
    
    // ... Logic remains largely same as before but uses improved Dialogs ...
    // (Porting the logic from previous PatientPanel but with UI tweaks)
    
    private void loadData() {
        tableModel.setRowCount(0);
        List<Patient> list = service.getAllPatients();
        for (Patient p : list) {
            tableModel.addRow(new Object[]{
                p.getId(), p.getName(), p.getAge(), p.getGender(),
                p.getPhone(), p.getAddress(), p.getBloodGroup()
            });
        }
    }
    
    private void searchData(String keyword) {
        if (keyword.isEmpty()) { loadData(); return; }
        tableModel.setRowCount(0);
        List<Patient> list = service.searchByName(keyword);
        for (Patient p : list) {
            tableModel.addRow(new Object[]{
                p.getId(), p.getName(), p.getAge(), p.getGender(),
                p.getPhone(), p.getAddress(), p.getBloodGroup()
            });
        }
    }
    
    private void showAddDialog() {
        JDialog dialog = createStyledDialog("Add New Patient", 400, 450);
        JPanel form = createFormPanel(7, 2);
        
        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField phoneField = new JTextField();
        JTextField addrField = new JTextField();
        JTextField bloodField = new JTextField();
        
        addFormField(form, "Full Name", nameField);
        addFormField(form, "Age", ageField);
        addFormField(form, "Gender", genderCombo);
        addFormField(form, "Phone Number", phoneField);
        addFormField(form, "Full Address", addrField);
        addFormField(form, "Blood Group", bloodField);
        
        JButton btn = createStyledButton("Save Patient Record", new Color(60, 180, 120), true);
        btn.addActionListener(e -> {
            try {
                Patient p = new Patient();
                p.setName(nameField.getText().trim());
                p.setAge(Integer.parseInt(ageField.getText().trim()));
                p.setGender((String) genderCombo.getSelectedItem());
                p.setPhone(phoneField.getText().trim());
                p.setAddress(addrField.getText().trim());
                p.setBloodGroup(bloodField.getText().trim());
                JOptionPane.showMessageDialog(dialog, service.addPatient(p));
                dialog.dispose();
                loadData();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Invalid data entry."); }
        });
        
        dialog.add(form, BorderLayout.CENTER);
        JPanel footer = new JPanel(); footer.setOpaque(false); footer.add(btn);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a patient first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        Patient existing = service.getById(id);
        
        JDialog dialog = createStyledDialog("Edit Patient Record", 400, 450);
        JPanel form = createFormPanel(7, 2);
        
        JTextField nameField = new JTextField(existing.getName());
        JTextField ageField = new JTextField(String.valueOf(existing.getAge()));
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderCombo.setSelectedItem(existing.getGender());
        JTextField phoneField = new JTextField(existing.getPhone());
        JTextField addrField = new JTextField(existing.getAddress());
        JTextField bloodField = new JTextField(existing.getBloodGroup());
        
        addFormField(form, "Full Name", nameField);
        addFormField(form, "Age", ageField);
        addFormField(form, "Gender", genderCombo);
        addFormField(form, "Phone Number", phoneField);
        addFormField(form, "Full Address", addrField);
        addFormField(form, "Blood Group", bloodField);
        
        JButton btn = createStyledButton("Update Record", new Color(60, 120, 240), true);
        btn.addActionListener(e -> {
            try {
                Patient p = new Patient();
                p.setId(id);
                p.setName(nameField.getText().trim());
                p.setAge(Integer.parseInt(ageField.getText().trim()));
                p.setGender((String) genderCombo.getSelectedItem());
                p.setPhone(phoneField.getText().trim());
                p.setAddress(addrField.getText().trim());
                p.setBloodGroup(bloodField.getText().trim());
                JOptionPane.showMessageDialog(dialog, service.updatePatient(p));
                dialog.dispose();
                loadData();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Invalid data."); }
        });
        
        dialog.add(form, BorderLayout.CENTER);
        JPanel footer = new JPanel(); footer.setOpaque(false); footer.add(btn);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deletePatient() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a record."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete patient " + id + "?", "Verify", JOptionPane.YES_NO_OPTION) == 0) {
            JOptionPane.showMessageDialog(this, service.deletePatient(id));
            loadData();
        }
    }

    // Helper UI methods
    private JDialog createStyledDialog(String title, int w, int h) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        d.setSize(w, h);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());
        ((JPanel)d.getContentPane()).setBorder(new EmptyBorder(20,20,20,20));
        return d;
    }

    private JPanel createFormPanel(int r, int c) {
        JPanel p = new JPanel(new GridLayout(r, c, 10, 15));
        p.setOpaque(false);
        return p;
    }

    private void addFormField(JPanel p, String label, JComponent comp) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        p.add(l);
        p.add(comp);
    }
}
