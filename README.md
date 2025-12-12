# 💊 Dorixona Boshqaruv Tizimi

JavaFX da yaratilgan to'liq funksional dorixona sotuvlarini boshqarish tizimi.

## 🎯 Xususiyatlar

### 🔐 Xavfsizlik
- BCrypt bilan parol shifrlash
- Session boshqaruvi
- Admin va oddiy foydalanuvchi rollari

### 💊 Dorilar Boshqaruvi
- Dori qo'shish, tahrirlash, o'chirish
- Qidiruv funksiyasi
- Kategoriya, ishlab chiqaruvchi, narx, miqdor
- Yaroqlilik muddati nazorati
- Retsept talab qilish belgisi
  

### 👥 Mijozlar Boshqaruvi
- Mijoz ma'lumotlarini saqlash
- To'liq ism, telefon, email, manzil
- Tug'ilgan sana va jinsi

### 💰 Sotuvlar Tizimi
- Sotuv operatsiyalari
- Avtomatik inventar yangilanishi
- Sotuv tarixi
- Mijoz va dori tanlash

### 👤 Foydalanuvchilar (Admin)
- Yangi foydalanuvchi qo'shish
- Foydalanuvchi rollari: ADMIN, SOTUVCHI, OMBOR
- Foydalanuvchi ma'lumotlarini tahrirlash

## 🎨 Dizayn

- **Ranglar**: Qora (#1a1a2e), Pushti (#e91e63), Ko'k (#2196f3)
- **Card-based Dashboard**: Zamonaviy va intuitiv interfeys
- **Responsive**: Barcha ekran o'lchamlari uchun moslashgan
- **Animatsiyalar**: Hover effektlari va shadow'lar

  <img width="1280" height="853" alt="image" src="https://github.com/user-attachments/assets/444d71ca-d5dc-4d41-901a-731f0c3f174e" />
  <img width="1280" height="853" alt="image" src="https://github.com/user-attachments/assets/806568b8-3ce4-476d-b417-54336cdc981a" />



## 🚀 Ishga Tushirish

### Talablar
- Java 21 yoki yuqori
- Maven

### Ishga tushirish
```bash
# Compile
.\mvnw.cmd clean compile

# Run
.\mvnw.cmd javafx:run
```

### Login Ma'lumotlari
- **Username**: admin
- **Password**: admin

## 📁 Loyiha Strukturasi

```
src/
├── main/
│   ├── java/uz/home/
│   │   ├── controller/          # Controller klaslar
│   │   │   ├── LoginController.java
│   │   │   ├── MainController.java
│   │   │   ├── MedicineController.java
│   │   │   ├── CustomerController.java
│   │   │   ├── SalesController.java
│   │   │   └── UserController.java
│   │   ├── database/            # Database boshqaruv
│   │   │   └── DatabaseManager.java
│   │   ├── model/               # Model klaslar
│   │   │   ├── User.java
│   │   │   ├── Medicine.java
│   │   │   ├── Customer.java
│   │   │   └── Sale.java
│   │   ├── util/                # Utility klaslar
│   │   │   └── SessionManager.java
│   │   └── HelloApplication.java
│   └── resources/uz/home/
│       ├── *.fxml               # FXML fayllar
│       ├── styles.css           # CSS stillar
│       └── images/              # Rasmlar
└── dorixona.db                  # SQLite database
```

## 💾 Database

- **SQLite**: Offline ishlash uchun
- **Jadvallar**: users, medicines, customers, sales
- **Avtomatik yaratiladi**: Birinchi ishga tushirishda

## 🛠️ Texnologiyalar

- **JavaFX 21**: UI framework
- **SQLite**: Database
- **BCrypt**: Parol shifrlash
- **Maven**: Build tool

## 📝 Foydalanish

1. **Login**: admin/admin bilan kiring
2. **Dashboard**: Kerakli bo'limni tanlang
3. **Dorilar**: Dori qo'shing va boshqaring
4. **Mijozlar**: Mijoz ma'lumotlarini kiriting
5. **Sotuvlar**: Sotuv amalga oshiring
6. **Foydalanuvchilar**: Yangi foydalanuvchi qo'shing (faqat admin)

## 📄 Litsenziya

© 2025 Barcha huquqlar himoyalangan.
