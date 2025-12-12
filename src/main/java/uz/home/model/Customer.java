package uz.home.model;

import java.time.LocalDate;

public class Customer {
    private int id;
    private String ismi;
    private String familiyasi;
    private String telefon;
    private String email;
    private String manzil;
    private LocalDate tugulganSana;
    private String jinsi;

    public Customer() {}

    public Customer(String ismi, String familiyasi, String telefon, String manzil, String jinsi) {
        this.ismi = ismi;
        this.familiyasi = familiyasi;
        this.telefon = telefon;
        this.manzil = manzil;
        this.jinsi = jinsi;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIsmi() { return ismi; }
    public void setIsmi(String ismi) { this.ismi = ismi; }

    public String getFamiliyasi() { return familiyasi; }
    public void setFamiliyasi(String familiyasi) { this.familiyasi = familiyasi; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getManzil() { return manzil; }
    public void setManzil(String manzil) { this.manzil = manzil; }

    public LocalDate getTugulganSana() { return tugulganSana; }
    public void setTugulganSana(LocalDate tugulganSana) { this.tugulganSana = tugulganSana; }

    public String getJinsi() { return jinsi; }
    public void setJinsi(String jinsi) { this.jinsi = jinsi; }

    public String getToliqIsmi() {
        return ismi + " " + familiyasi;
    }
}