package uz.home.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import uz.home.database.DatabaseManager;
import uz.home.model.Sale;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class StatisticsController {
    
    @FXML private Button backButton;
    @FXML private Button refreshButton;
    
    // Statistika kartalar
    @FXML private Label totalSalesLabel;
    @FXML private Label totalMedicinesLabel;
    @FXML private Label totalCustomersLabel;
    @FXML private Label todaySalesLabel;
    
    // Grafiklar
    @FXML private LineChart<String, Number> monthlySalesChart;
    @FXML private CategoryAxis monthAxis;
    @FXML private NumberAxis salesAxis;
    
    @FXML private BarChart<String, Number> topMedicinesChart;
    @FXML private CategoryAxis medicineAxis;
    @FXML private NumberAxis quantityAxis;
    
    @FXML private PieChart categorySalesChart;
    
    @FXML private AreaChart<String, Number> weeklySalesChart;
    @FXML private CategoryAxis weekAxis;
    @FXML private NumberAxis weekSalesAxis;
    
    // Jadval
    @FXML private TableView<SalesReportItem> salesReportTable;
    @FXML private TableColumn<SalesReportItem, String> dateColumn;
    @FXML private TableColumn<SalesReportItem, String> medicineNameColumn;
    @FXML private TableColumn<SalesReportItem, String> customerNameColumn;
    @FXML private TableColumn<SalesReportItem, Integer> quantityColumn;
    @FXML private TableColumn<SalesReportItem, Double> priceColumn;
    @FXML private TableColumn<SalesReportItem, Double> totalColumn;
    
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    
    private DatabaseManager dbManager;
    
    @FXML
    private void initialize() {
        dbManager = DatabaseManager.getInstance();
        setupTableColumns();
        setupChartStyles();
        loadAllStatistics();
        
        // Default sanalar
        fromDatePicker.setValue(LocalDate.now().minusMonths(1));
        toDatePicker.setValue(LocalDate.now());
    }
    
    private void setupChartStyles() {
        // Chart'lar uchun stil sozlamalari
        monthlySalesChart.setAnimated(true);
        monthlySalesChart.setCreateSymbols(true);
        monthlySalesChart.setLegendVisible(true);
        
        topMedicinesChart.setAnimated(true);
        topMedicinesChart.setLegendVisible(true);
        
        categorySalesChart.setAnimated(true);
        categorySalesChart.setLegendVisible(true);
        categorySalesChart.setLabelsVisible(true);
        
        weeklySalesChart.setAnimated(true);
        weeklySalesChart.setCreateSymbols(true);
        weeklySalesChart.setLegendVisible(true);
        
        // Axis matnlari uchun stil
        monthAxis.setTickLabelFill(javafx.scene.paint.Color.web("#333333"));
        salesAxis.setTickLabelFill(javafx.scene.paint.Color.web("#333333"));
        medicineAxis.setTickLabelFill(javafx.scene.paint.Color.web("#333333"));
        quantityAxis.setTickLabelFill(javafx.scene.paint.Color.web("#333333"));
        weekAxis.setTickLabelFill(javafx.scene.paint.Color.web("#333333"));
        weekSalesAxis.setTickLabelFill(javafx.scene.paint.Color.web("#333333"));
    }
    
    private void setupTableColumns() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        medicineNameColumn.setCellValueFactory(new PropertyValueFactory<>("medicineName"));
        customerNameColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("total"));
        
        // Narx formatlash
        priceColumn.setCellFactory(column -> new TableCell<SalesReportItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f so'm", item));
                }
            }
        });
        
        totalColumn.setCellFactory(column -> new TableCell<SalesReportItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f so'm", item));
                }
            }
        });
    }
    
    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uz/home/main-view.fxml"));
            Parent mainView = loader.load();
            
            backButton.getScene().setRoot(mainView);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Xatolik", "Asosiy sahifaga qaytishda xatolik yuz berdi!");
        }
    }
    
    @FXML
    private void refreshData() {
        loadAllStatistics();
        showAlert("Ma'lumot", "Ma'lumotlar muvaffaqiyatli yangilandi!");
    }
    
    @FXML
    private void filterSales() {
        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();
        
        if (fromDate == null || toDate == null) {
            showAlert("Xatolik", "Iltimos, sanalar oralig'ini tanlang!");
            return;
        }
        
        if (fromDate.isAfter(toDate)) {
            showAlert("Xatolik", "Boshlanish sanasi tugash sanasidan katta bo'lmasligi kerak!");
            return;
        }
        
        loadSalesReport(fromDate, toDate);
    }
    
    private void loadAllStatistics() {
        loadBasicStatistics();
        loadMonthlySalesChart();
        loadTopMedicinesChart();
        loadCategorySalesChart();
        loadWeeklySalesChart();
        
        // DatePicker'lar null bo'lsa, default qiymatlar berish
        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();
        if (fromDate == null) fromDate = LocalDate.now().minusMonths(1);
        if (toDate == null) toDate = LocalDate.now();
        
        loadSalesReport(fromDate, toDate);
    }
    
    private void loadBasicStatistics() {
        try (Connection conn = dbManager.getPublicConnection()) {
            // Umumiy sotuvlar
            String totalSalesQuery = "SELECT COALESCE(SUM(umumiy_narx), 0) FROM sales";
            try (PreparedStatement stmt = conn.prepareStatement(totalSalesQuery);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalSalesLabel.setText(String.format("%.0f so'm", rs.getDouble(1)));
                }
            }
            
            // Jami dorilar
            String totalMedicinesQuery = "SELECT COUNT(*) FROM medicines";
            try (PreparedStatement stmt = conn.prepareStatement(totalMedicinesQuery);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalMedicinesLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }
            
            // Jami mijozlar
            String totalCustomersQuery = "SELECT COUNT(*) FROM customers";
            try (PreparedStatement stmt = conn.prepareStatement(totalCustomersQuery);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalCustomersLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }
            
            // Bugungi sotuvlar
            String todaySalesQuery = "SELECT COALESCE(SUM(umumiy_narx), 0) FROM sales WHERE DATE(sotuv_vaqti) = DATE('now')";
            try (PreparedStatement stmt = conn.prepareStatement(todaySalesQuery);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    todaySalesLabel.setText(String.format("%.0f so'm", rs.getDouble(1)));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Xatolik", "Statistika ma'lumotlarini yuklashda xatolik!");
        }
    }
    
    private void loadMonthlySalesChart() {
        monthlySalesChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Oylik sotuvlar");
        
        try (Connection conn = dbManager.getPublicConnection()) {
            String query = """
                SELECT strftime('%Y-%m', sotuv_vaqti) as month, 
                       SUM(umumiy_narx) as total
                FROM sales 
                WHERE sotuv_vaqti >= date('now', '-12 months')
                GROUP BY strftime('%Y-%m', sotuv_vaqti)
                ORDER BY month
                """;
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    String month = rs.getString("month");
                    double total = rs.getDouble("total");
                    series.getData().add(new XYChart.Data<>(month, total));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        monthlySalesChart.getData().add(series);
    }
    
    private void loadTopMedicinesChart() {
        topMedicinesChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Eng ko'p sotiladigan dorilar");
        
        try (Connection conn = dbManager.getPublicConnection()) {
            String query = """
                SELECT m.name, SUM(s.miqdori) as total_quantity
                FROM sales s
                JOIN medicines m ON s.medicine_id = m.id
                GROUP BY m.id, m.name
                ORDER BY total_quantity DESC
                LIMIT 10
                """;
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    String medicineName = rs.getString("name");
                    int quantity = rs.getInt("total_quantity");
                    series.getData().add(new XYChart.Data<>(medicineName, quantity));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        topMedicinesChart.getData().add(series);
    }
    
    private void loadCategorySalesChart() {
        categorySalesChart.getData().clear();
        
        try (Connection conn = dbManager.getPublicConnection()) {
            String query = """
                SELECT m.category, SUM(s.umumiy_narx) as total
                FROM sales s
                JOIN medicines m ON s.medicine_id = m.id
                GROUP BY m.category
                ORDER BY total DESC
                """;
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    String category = rs.getString("category");
                    double total = rs.getDouble("total");
                    
                    PieChart.Data slice = new PieChart.Data(category, total);
                    categorySalesChart.getData().add(slice);
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadWeeklySalesChart() {
        weeklySalesChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Haftalik sotuvlar");
        
        try (Connection conn = dbManager.getPublicConnection()) {
            String query = """
                SELECT 
                    CASE strftime('%w', sotuv_vaqti)
                        WHEN '0' THEN 'Yakshanba'
                        WHEN '1' THEN 'Dushanba'
                        WHEN '2' THEN 'Seshanba'
                        WHEN '3' THEN 'Chorshanba'
                        WHEN '4' THEN 'Payshanba'
                        WHEN '5' THEN 'Juma'
                        WHEN '6' THEN 'Shanba'
                    END as day_name,
                    strftime('%w', sotuv_vaqti) as day_num,
                    SUM(umumiy_narx) as total
                FROM sales 
                WHERE sotuv_vaqti >= date('now', '-7 days')
                GROUP BY strftime('%w', sotuv_vaqti)
                ORDER BY day_num
                """;
            
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    String dayName = rs.getString("day_name");
                    double total = rs.getDouble("total");
                    series.getData().add(new XYChart.Data<>(dayName, total));
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        weeklySalesChart.getData().add(series);
    }
    
    private void loadSalesReport(LocalDate fromDate, LocalDate toDate) {
        ObservableList<SalesReportItem> reportData = FXCollections.observableArrayList();
        
        try (Connection conn = dbManager.getPublicConnection()) {
            String query = """
                SELECT s.sotuv_vaqti, m.name as medicine_name, 
                       COALESCE(c.ismi || ' ' || c.familiyasi, 'Noma''lum') as customer_name,
                       s.miqdori, s.narxi, s.umumiy_narx
                FROM sales s
                JOIN medicines m ON s.medicine_id = m.id
                LEFT JOIN customers c ON s.customer_id = c.id
                WHERE DATE(s.sotuv_vaqti) BETWEEN ? AND ?
                ORDER BY s.sotuv_vaqti DESC
                """;
            
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, fromDate.toString());
                stmt.setString(2, toDate.toString());
                
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        SalesReportItem item = new SalesReportItem(
                            rs.getString("sotuv_vaqti"),
                            rs.getString("medicine_name"),
                            rs.getString("customer_name"),
                            rs.getInt("miqdori"),
                            rs.getDouble("narxi"),
                            rs.getDouble("umumiy_narx")
                        );
                        reportData.add(item);
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        salesReportTable.setItems(reportData);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Hisobot elementi sinfi
    public static class SalesReportItem {
        private String date;
        private String medicineName;
        private String customerName;
        private int quantity;
        private double price;
        private double total;
        
        public SalesReportItem(String date, String medicineName, String customerName, 
                              int quantity, double price, double total) {
            this.date = date;
            this.medicineName = medicineName;
            this.customerName = customerName;
            this.quantity = quantity;
            this.price = price;
            this.total = total;
        }
        
        // Getters
        public String getDate() { return date; }
        public String getMedicineName() { return medicineName; }
        public String getCustomerName() { return customerName; }
        public int getQuantity() { return quantity; }
        public double getPrice() { return price; }
        public double getTotal() { return total; }
        
        // Setters
        public void setDate(String date) { this.date = date; }
        public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public void setPrice(double price) { this.price = price; }
        public void setTotal(double total) { this.total = total; }
    }
}