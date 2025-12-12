package uz.home.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import uz.home.database.DatabaseManager;
import uz.home.model.User;
import uz.home.util.SessionManager;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    private DatabaseManager dbManager = DatabaseManager.getInstance();

    @FXML
    private void initialize() {
        loginButton.setOnAction(e -> handleLogin());
        
        // Enter tugmasi bosilganda login qilish
        usernameField.setOnAction(e -> handleLogin());
        passwordField.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Foydalanuvchi nomi va parolni kiriting!");
            return;
        }

        User user = dbManager.authenticateUser(username, password);
        if (user != null) {
            SessionManager.setCurrentUser(user);
            openMainWindow();
        } else {
            showError("Noto'g'ri foydalanuvchi nomi yoki parol!");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void openMainWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uz/home/main-view.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/uz/home/styles.css").toExternalForm());
            
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setTitle("Dorixona Boshqaruv Tizimi");
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Asosiy oyna ochishda xatolik yuz berdi!");
        }
    }
}