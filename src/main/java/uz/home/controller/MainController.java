package uz.home.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import uz.home.model.User;
import uz.home.util.SessionManager;

import java.util.Optional;

public class MainController {
    @FXML
    private Label welcomeLabel;
    @FXML
    private VBox contentArea;

    @FXML
    private void initialize() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("👤 " + currentUser.getFullName());
        }
    }

    @FXML
    private void showMedicineManagement() {
        loadView("/uz/home/medicine-view.fxml");
    }

    @FXML
    private void showCustomerManagement() {
        loadView("/uz/home/customer-view.fxml");
    }

    @FXML
    private void showSalesManagement() {
        loadView("/uz/home/sales-view.fxml");
    }

    @FXML
    private void showUserManagement() {
        if (!SessionManager.isAdmin()) {
            showAlert("Xatolik", "Sizda bu bo'limga kirish huquqi yo'q!");
            return;
        }
        loadView("/uz/home/user-view.fxml");
    }

    @FXML
    private void showStatistics() {
        loadView("/uz/home/statistics-view.fxml");
    }

    @FXML
    private void showHelp() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Yordam");
        alert.setHeaderText("Dorixona Boshqaruv Tizimi");
        alert.setContentText(
                "Bu dastur dorixona sotuvlarini boshqarish uchun mo'ljallangan.\n\n" +
                        "Asosiy funksiyalar:\n" +
                        "• Dorilar - Dorilarni qo'shish, tahrirlash va o'chirish\n" +
                        "• Mijozlar - Mijozlar ma'lumotlarini boshqarish\n" +
                        "• Sotuvlar - Sotuv operatsiyalarini amalga oshirish\n" +
                        "• Foydalanuvchilar - Tizim foydalanuvchilarini boshqarish (faqat admin)\n\n" +
                        "Ishlab chiqilgan: 2025\n\n" +
                        "© 2025 Barcha huquqlar himoyalangan."
        );
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Chiqish");
        alert.setHeaderText("Tizimdan chiqishni xohlaysizmi?");
        alert.setContentText("Barcha o'zgarishlar saqlandi.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            SessionManager.logout();

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/uz/home/login-view.fxml"));
                Parent root = loader.load();

                Scene scene = new Scene(root, 400, 500);
                scene.getStylesheets().add(getClass().getResource("/uz/home/styles.css").toExternalForm());

                Stage stage = (Stage) contentArea.getScene().getWindow();
                stage.setTitle("Dorixona - Kirish");
                stage.setScene(scene);
                stage.setMaximized(false);
                stage.centerOnScreen();
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Xatolik", "Sahifani yuklashda xatolik yuz berdi!");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}