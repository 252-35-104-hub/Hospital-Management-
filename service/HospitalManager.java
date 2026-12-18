package service;

import model.Appointment;
import model.Doctor;
import model.Patient;
import java.util.ArrayList;

public class HospitalManager {
    private final ArrayList<Patient> patients = new ArrayList<>();
    private final ArrayList<Doctor> doctors = new ArrayList<>();
    private final ArrayList<Appointment> appointments = new ArrayList<>();

    public void addPatient(Patient patient) {
        if (findPatient(patient.getId()) != null) throw new IllegalArgumentException("Patient ID already exists.");
        patients.add(patient);
    }
    public ArrayList<Patient> getPatients() { return new ArrayList<>(patients); }
    public Patient findPatient(String id) {
        for (Patient p : patients) if (p.getId().equalsIgnoreCase(id)) return p;
        return null;
    }
    public void updatePatient(String id, String name, int age, String phone, String disease) {
        Patient p = requirePatient(id); validatePerson(name, age, phone);
        p.setName(name); p.setAge(age); p.setPhone(phone); p.setDisease(disease);
    }
    public void deletePatient(String id) {
        Patient p = requirePatient(id);
        for (Appointment a : appointments) if (a.getPatient() == p)
            throw new IllegalArgumentException("This patient has appointments. Remove those appointments first.");
        patients.remove(p);
    }

    public void addDoctor(Doctor doctor) {
        if (findDoctor(doctor.getId()) != null) throw new IllegalArgumentException("Doctor ID already exists.");
        doctors.add(doctor);
    }
    public ArrayList<Doctor> getDoctors() { return new ArrayList<>(doctors); }
    public Doctor findDoctor(String id) {
        for (Doctor d : doctors) if (d.getId().equalsIgnoreCase(id)) return d;
        return null;
    }
    public void updateDoctor(String id, String name, int age, String phone, String specialization) {
        Doctor d = requireDoctor(id); validatePerson(name, age, phone);
        d.setName(name); d.setAge(age); d.setPhone(phone); d.setSpecialization(specialization);
    }
    public void deleteDoctor(String id) {
        Doctor d = requireDoctor(id);
        for (Appointment a : appointments) if (a.getDoctor() == d)
            throw new IllegalArgumentException("This doctor has appointments. Remove those appointments first.");
        doctors.remove(d);
    }

    public void addAppointment(Appointment appointment) {
        for (Appointment a : appointments) if (a.getId().equalsIgnoreCase(appointment.getId()))
            throw new IllegalArgumentException("Appointment ID already exists.");
        appointments.add(appointment);
    }
    public ArrayList<Appointment> getAppointments() { return new ArrayList<>(appointments); }
    public Appointment findAppointment(String id) {
        for (Appointment a : appointments) if (a.getId().equalsIgnoreCase(id)) return a;
        return null;
    }
    public void cancelAppointment(String id) {
        Appointment a = findAppointment(id);
        if (a == null) throw new IllegalArgumentException("Appointment not found.");
        a.setStatus("Cancelled");
    }
    public void deleteAppointment(String id) {
        Appointment a = findAppointment(id);
        if (a == null) throw new IllegalArgumentException("Appointment not found.");
        appointments.remove(a);
    }
    private Patient requirePatient(String id) {
        Patient p = findPatient(id); if (p == null) throw new IllegalArgumentException("Patient not found."); return p;
    }
    private Doctor requireDoctor(String id) {
        Doctor d = findDoctor(id); if (d == null) throw new IllegalArgumentException("Doctor not found."); return d;
    }
    private void validatePerson(String name, int age, String phone) {
        if (name == null || name.isBlank() || age <= 0 || phone == null || phone.isBlank())
            throw new IllegalArgumentException("Enter valid name, age and phone number.");
    }
}
