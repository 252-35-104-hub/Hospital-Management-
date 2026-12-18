package model;

public class Doctor extends Person {
    private String specialization;

    public Doctor(String id, String name, int age, String phone, String specialization) {
        super(id, name, age, phone);
        this.specialization = specialization;
    }

    @Override
    public String getRole() { return "Doctor"; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    @Override
    public String toString() { return getId() + " - " + getName() + " (" + specialization + ")"; }
}
