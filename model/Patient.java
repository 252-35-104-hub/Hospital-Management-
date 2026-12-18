package model;

public class Patient extends Person {
    private String disease;

    public Patient(String id, String name, int age, String phone, String disease) {
        super(id, name, age, phone);
        this.disease = disease;
    }

    @Override
    public String getRole() { return "Patient"; }

    public String getDisease() { return disease; }
    public void setDisease(String disease) { this.disease = disease; }

    @Override
    public String toString() { return getId() + " - " + getName(); }
}
