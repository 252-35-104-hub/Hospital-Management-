package gui;

import model.*;
import service.HospitalManager;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class HospitalGUI extends JFrame {
    private final HospitalManager manager = new HospitalManager();
    private final DefaultTableModel patientModel = model("Patient ID", "Name", "Age", "Phone", "Disease");
    private final DefaultTableModel doctorModel = model("Doctor ID", "Name", "Age", "Phone", "Specialization");
    private final DefaultTableModel appointmentModel = model("Appointment ID", "Patient", "Doctor", "Date", "Time", "Status");
    private final JTable patientTable = new JTable(patientModel);
    private final JTable doctorTable = new JTable(doctorModel);
    private final JTable appointmentTable = new JTable(appointmentModel);

    public HospitalGUI() {
        setTitle("Hospital Management System"); setSize(950, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        JLabel title = new JLabel("Hospital Management System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(16, 5, 8, 5)); add(title, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Patients", patientPanel()); tabs.addTab("Doctors", doctorPanel());
        tabs.addTab("Appointments", appointmentPanel()); add(tabs, BorderLayout.CENTER);
        seedData(); refreshAll();
    }

    private DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) { public boolean isCellEditable(int r, int c) { return false; } };
    }
    private JPanel basePanel(JTable table) {
        table.setRowHeight(25); JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); p.add(new JScrollPane(table), BorderLayout.CENTER); return p;
    }
    private void button(JPanel panel, String text, Runnable action) {
        JButton b = new JButton(text); b.addActionListener(e -> action.run()); panel.add(b);
    }
    private JPanel patientPanel() {
        JPanel p = basePanel(patientTable), actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        button(actions, "Add Patient", this::addPatient); button(actions, "Update", this::updatePatient);
        button(actions, "Delete", this::deletePatient); button(actions, "Refresh", this::refreshPatients);
        p.add(actions, BorderLayout.SOUTH); return p;
    }
    private JPanel doctorPanel() {
        JPanel p = basePanel(doctorTable), actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        button(actions, "Add Doctor", this::addDoctor); button(actions, "Update", this::updateDoctor);
        button(actions, "Delete", this::deleteDoctor); button(actions, "Refresh", this::refreshDoctors);
        p.add(actions, BorderLayout.SOUTH); return p;
    }
    private JPanel appointmentPanel() {
        JPanel p = basePanel(appointmentTable), actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        button(actions, "Book Appointment", this::bookAppointment);
        button(actions, "Cancel Appointment", this::cancelAppointment);
        button(actions, "Delete", this::deleteAppointment); button(actions, "Refresh", this::refreshAppointments);
        p.add(actions, BorderLayout.SOUTH); return p;
    }
    private String[] personInput(String title, String nameValue, String ageValue, String phoneValue, String extraLabel, String extraValue) {
        JTextField name = new JTextField(nameValue), age = new JTextField(ageValue), phone = new JTextField(phoneValue), extra = new JTextField(extraValue);
        Object[] fields = {"Name", name, "Age", age, "Phone", phone, extraLabel, extra};
        if (JOptionPane.showConfirmDialog(this, fields, title, JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return null;
        return new String[]{name.getText().trim(), age.getText().trim(), phone.getText().trim(), extra.getText().trim()};
    }
    private int age(String s) { int n = Integer.parseInt(s); if (n <= 0) throw new IllegalArgumentException("Age must be greater than zero."); return n; }
    private void addPatient() {
        String[] v = personInput("Add Patient", "", "", "", "Disease", "");
        if (v == null) return;
        // Ask for the ID separately to keep the form simple.
        String patientId = JOptionPane.showInputDialog(this, "Patient ID:"); if (patientId == null) return;
        try { if (patientId.isBlank() || v[0].isBlank() || v[2].isBlank() || v[3].isBlank()) throw new IllegalArgumentException("All fields are required.");
            manager.addPatient(new Patient(patientId.trim(), v[0], age(v[1]), v[2], v[3])); refreshAll();
        } catch (Exception ex) { error(ex); }
    }
    private Patient selectedPatient() { int r = patientTable.getSelectedRow(); if (r < 0) { message("Select a patient first."); return null; } return manager.findPatient(patientModel.getValueAt(r, 0).toString()); }
    private void updatePatient() {
        Patient p = selectedPatient(); if (p == null) return;
        String[] v = personInput("Update Patient", p.getName(), String.valueOf(p.getAge()), p.getPhone(), "Disease", p.getDisease()); if (v == null) return;
        try { manager.updatePatient(p.getId(), v[0], age(v[1]), v[2], v[3]); refreshAll(); } catch (Exception ex) { error(ex); }
    }
    private void deletePatient() { Patient p = selectedPatient(); if (p == null) return; if (confirm("Delete patient " + p.getName() + "?")) try { manager.deletePatient(p.getId()); refreshAll(); } catch (Exception ex) { error(ex); } }
    private void addDoctor() {
        String[] v = personInput("Add Doctor", "", "", "", "Specialization", ""); if (v == null) return;
        String id = JOptionPane.showInputDialog(this, "Doctor ID:"); if (id == null) return;
        try { if (id.isBlank() || v[0].isBlank() || v[2].isBlank() || v[3].isBlank()) throw new IllegalArgumentException("All fields are required.");
            manager.addDoctor(new Doctor(id.trim(), v[0], age(v[1]), v[2], v[3])); refreshAll();
        } catch (Exception ex) { error(ex); }
    }
    private Doctor selectedDoctor() { int r = doctorTable.getSelectedRow(); if (r < 0) { message("Select a doctor first."); return null; } return manager.findDoctor(doctorModel.getValueAt(r, 0).toString()); }
    private void updateDoctor() {
        Doctor d = selectedDoctor(); if (d == null) return;
        String[] v = personInput("Update Doctor", d.getName(), String.valueOf(d.getAge()), d.getPhone(), "Specialization", d.getSpecialization()); if (v == null) return;
        try { manager.updateDoctor(d.getId(), v[0], age(v[1]), v[2], v[3]); refreshAll(); } catch (Exception ex) { error(ex); }
    }
    private void deleteDoctor() { Doctor d = selectedDoctor(); if (d == null) return; if (confirm("Delete doctor " + d.getName() + "?")) try { manager.deleteDoctor(d.getId()); refreshAll(); } catch (Exception ex) { error(ex); } }
    private void bookAppointment() {
        if (manager.getPatients().isEmpty() || manager.getDoctors().isEmpty()) { message("Add at least one patient and one doctor first."); return; }
        JComboBox<Patient> patients = new JComboBox<>(manager.getPatients().toArray(new Patient[0]));
        JComboBox<Doctor> doctors = new JComboBox<>(manager.getDoctors().toArray(new Doctor[0]));
        JTextField id = new JTextField(), date = new JTextField("2026-12-15"), time = new JTextField("10:00 AM");
        Object[] fields = {"Appointment ID", id, "Patient", patients, "Doctor", doctors, "Date (YYYY-MM-DD)", date, "Time", time};
        if (JOptionPane.showConfirmDialog(this, fields, "Book Appointment", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try { if (id.getText().isBlank() || date.getText().isBlank() || time.getText().isBlank()) throw new IllegalArgumentException("All fields are required.");
            manager.addAppointment(new Appointment(id.getText().trim(), (Patient) patients.getSelectedItem(), (Doctor) doctors.getSelectedItem(), date.getText().trim(), time.getText().trim())); refreshAll();
        } catch (Exception ex) { error(ex); }
    }
    private Appointment selectedAppointment() { int r = appointmentTable.getSelectedRow(); if (r < 0) { message("Select an appointment first."); return null; } return manager.findAppointment(appointmentModel.getValueAt(r, 0).toString()); }
    private void cancelAppointment() { Appointment a = selectedAppointment(); if (a == null) return; try { manager.cancelAppointment(a.getId()); refreshAll(); } catch (Exception ex) { error(ex); } }
    private void deleteAppointment() { Appointment a = selectedAppointment(); if (a == null) return; if (confirm("Delete this appointment?")) try { manager.deleteAppointment(a.getId()); refreshAll(); } catch (Exception ex) { error(ex); } }
    private boolean confirm(String s) { return JOptionPane.showConfirmDialog(this, s, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION; }
    private void message(String s) { JOptionPane.showMessageDialog(this, s); }
    private void error(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    private void refreshAll() { refreshPatients(); refreshDoctors(); refreshAppointments(); }
    private void refreshPatients() { patientModel.setRowCount(0); for (Patient p : manager.getPatients()) patientModel.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getPhone(), p.getDisease()}); }
    private void refreshDoctors() { doctorModel.setRowCount(0); for (Doctor d : manager.getDoctors()) doctorModel.addRow(new Object[]{d.getId(), d.getName(), d.getAge(), d.getPhone(), d.getSpecialization()}); }
    private void refreshAppointments() { appointmentModel.setRowCount(0); for (Appointment a : manager.getAppointments()) appointmentModel.addRow(new Object[]{a.getId(), a.getPatient().getName(), a.getDoctor().getName(), a.getDate(), a.getTime(), a.getStatus()}); }
    private void seedData() {
        manager.addPatient(new Patient("P101", "Rahim Ahmed", 28, "01700000001", "Fever"));
        manager.addPatient(new Patient("P102", "Nusrat Jahan", 35, "01700000002", "Headache"));
        manager.addDoctor(new Doctor("D101", "Dr. Karim", 45, "01800000001", "Medicine"));
        manager.addDoctor(new Doctor("D102", "Dr. Sultana", 39, "01800000002", "Cardiology"));
        manager.addAppointment(new Appointment("A101", manager.findPatient("P101"), manager.findDoctor("D101"), "2026-12-16", "10:00 AM"));
    }
}
