package com.hospital.gui;

import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class AppointmentPanel extends JPanel {

    private AppointmentService service = new AppointmentService();
    private PatientService pService = new PatientService();
    private DoctorService dService = new DoctorService();
    
    private JTable table;
    private DefaultTableModel tableModel;

    public AppointmentPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setOpaque(false);
        
        JButton addBtn = createStyledButton("Schedule New Appointment", new Color(60, 180, 120), true);
        JButton refreshBtn = createStyledButton("Refresh", new Color(80, 80, 100), false);
        
        toolbar.add(addBtn);
        toolbar.add(refreshBtn);
        add(toolbar, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Patient", "Doctor", "Date", "Time", "Status", "Notes"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(40);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Custom Status Renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                l.setHorizontalAlignment(CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String status = (String) value;
                if ("Scheduled".equals(status)) l.setForeground(new Color(255, 190, 50));
                else if ("Completed".equals(status)) l.setForeground(new Color(100, 220, 100));
                else if ("Cancelled".equals(status)) l.setForeground(new Color(220, 100, 100));
                return l;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 70)));
        add(scrollPane, BorderLayout.CENTER);
        
        // Hints
        JLabel hint = new JLabel("💡 Double-click any row to update its status or cancel.");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hint.setForeground(new Color(150, 150, 170));
        hint.setBorder(new EmptyBorder(10, 0, 0, 0));
        add(hint, BorderLayout.SOUTH);

        // Actions
        addBtn.addActionListener(e -> showAddDialog());
        refreshBtn.addActionListener(e -> loadData());
        
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(e.getClickCount() == 2) updateStatus();
            }
        });
        
        loadData();
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        List<Appointment> list = service.getAllAppointments();
        for (Appointment a : list) {
            String pName = a.getPatientName() != null ? a.getPatientName() : "ID: " + a.getPatientId();
            String dName = a.getDoctorName() != null ? a.getDoctorName() : "ID: " + a.getDoctorId();
            tableModel.addRow(new Object[]{
                a.getId(), pName, dName, a.getDate(), a.getTime(), a.getStatus(), a.getNotes()
            });
        }
    }
    
    private void showAddDialog() {
        List<Patient> listP = pService.getAllPatients();
        List<Doctor> listD = dService.getAllDoctors();
        if (listP.isEmpty() || listD.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Need at least 1 patient and 1 doctor registered.");
            return;
        }

        JDialog dialog = createStyledDialog("Schedule Appointment", 450, 450);
        JPanel form = createFormPanel(6, 2);
        
        JComboBox<String> pCombo = new JComboBox<>();
        for(Patient p : listP) pCombo.addItem(p.getId() + " - " + p.getName());
        
        JComboBox<String> dCombo = new JComboBox<>();
        for(Doctor d : listD) dCombo.addItem(d.getId() + " - " + d.getName());
        
        JTextField dateField = new JTextField("2026-04-10");
        JTextField timeField = new JTextField("10:00");
        JTextField notesArea = new JTextField();
        
        addFormField(form, "Select Patient", pCombo);
        addFormField(form, "Assign Doctor", dCombo);
        addFormField(form, "Date (YYYY-MM-DD)", dateField);
        addFormField(form, "Time (HH:MM)", timeField);
        addFormField(form, "Notes / Symptoms", notesArea);
        
        JButton btn = createStyledButton("Confirm Booking", new Color(60, 180, 120), true);
        btn.addActionListener(e -> {
            int pid = listP.get(pCombo.getSelectedIndex()).getId();
            int did = listD.get(dCombo.getSelectedIndex()).getId();
            Appointment a = new Appointment(0, pid, did, dateField.getText().trim(), timeField.getText().trim(), "Scheduled", notesArea.getText().trim());
            String msg = service.addAppointment(a);
            JOptionPane.showMessageDialog(dialog, msg);
            if (!msg.contains("conflict") && !msg.contains("error")) { dialog.dispose(); loadData(); }
        });
        
        dialog.add(form, BorderLayout.CENTER);
        JPanel ft = new JPanel(); ft.setOpaque(false); ft.add(btn);
        dialog.add(ft, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void updateStatus() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(row, 0);
        String curr = (String) tableModel.getValueAt(row, 5);
        
        String[] opts = {"Scheduled", "Completed", "Cancelled"};
        String res = (String) JOptionPane.showInputDialog(this, "Set new status for Appt #" + id, "Status Update",
                JOptionPane.QUESTION_MESSAGE, null, opts, curr);
                
        if (res != null) {
            JOptionPane.showMessageDialog(this, service.updateStatus(id, res));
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
