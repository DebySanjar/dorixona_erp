package uz.home.model;

import java.time.LocalDateTime;

public class Sale {
    private int id;
    private int customerId;
    private int medicineId;
    private int miqdori;
    private double narxi;
    private double umumiyNarx;
    private LocalDateTime sotuvVaqti;
    private int userId;
    private String customerIsmi;
    private String medicineNomi;
    private String userIsmi;

    public Sale() {}

    public Sale(int customerId, int medicineId, int miqdori, double narxi, 
               double umumiyNarx, LocalDateTime sotuvVaqti, int userId) {
        this.customerId = customerId;
        this.medicineId = medicineId;
        this.miqdori = miqdori;
        this.narxi = narxi;
        this.umumiyNarx = umumiyNarx;
        this.sotuvVaqti = sotuvVaqti;
        this.userId = userId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    public int getMiqdori() { return miqdori; }
    public void setMiqdori(int miqdori) { this.miqdori = miqdori; }

    public double getNarxi() { return narxi; }
    public void setNarxi(double narxi) { this.narxi = narxi; }

    public double getUmumiyNarx() { return umumiyNarx; }
    public void setUmumiyNarx(double umumiyNarx) { this.umumiyNarx = umumiyNarx; }

    public LocalDateTime getSotuvVaqti() { return sotuvVaqti; }
    public void setSotuvVaqti(LocalDateTime sotuvVaqti) { this.sotuvVaqti = sotuvVaqti; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCustomerIsmi() { return customerIsmi; }
    public void setCustomerIsmi(String customerIsmi) { this.customerIsmi = customerIsmi; }

    public String getMedicineNomi() { return medicineNomi; }
    public void setMedicineNomi(String medicineNomi) { this.medicineNomi = medicineNomi; }

    public String getUserIsmi() { return userIsmi; }
    public void setUserIsmi(String userIsmi) { this.userIsmi = userIsmi; }
}