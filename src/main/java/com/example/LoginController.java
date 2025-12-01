package com.example;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class LoginController {

    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    private static User currentUser = null;
    private int loginAttempts = 0;
    private static final int MAX_LOGIN_ATTEMPTS = 5;

    @FXML
    private void handleLogin() throws IOException {
        String email = ValidationUtils.sanitizeInput(emailField.getText());
        String password = passwordField.getText();
        
        // Validate input fields
        StringBuilder errors = new StringBuilder();
        
        // Check for empty fields
        if (!ValidationUtils.isNotEmpty(email)) {
            errors.append("• Email is required\n");
        } else if (!ValidationUtils.isValidEmail(email)) {
            errors.append("• Invalid email format\n");
        }
        
        if (!ValidationUtils.isNotEmpty(password)) {
            errors.append("• Password is required\n");
        }
        
        // If validation fails, show errors
        if (errors.length() > 0) {
            showAlert("Validation Error", errors.toString(), AlertType.ERROR);
            return;
        }
        
        // Check login attempts
        if (loginAttempts >= MAX_LOGIN_ATTEMPTS) {
            showAlert("Account Locked", 
                     "Too many failed login attempts. Please try again later or contact support.", 
                     AlertType.ERROR);
            return;
        }
        
        // Authenticate user with database
        User user = DatabaseManager.loginUser(email, password);
        
        if (user != null) {
            currentUser = user;
            loginAttempts = 0; // Reset attempts on successful login
            showAlert("Success", "Welcome back, " + user.getFullName() + "!", AlertType.INFORMATION);
            
            // Clear password field for security
            passwordField.clear();
            
            App.setRoot("profile");
        } else {
            loginAttempts++;
            int remaining = MAX_LOGIN_ATTEMPTS - loginAttempts;
            
            String message = "Invalid email or password.\n";
            if (remaining > 0) {
                message += "Attempts remaining: " + remaining;
            } else {
                message += "Account temporarily locked due to multiple failed attempts.";
            }
            
            showAlert("Login Failed", message, AlertType.ERROR);
            
            // Clear password field
            passwordField.clear();
        }
    }
    
    @FXML
    private void switchToRegister() throws IOException {
        App.setRoot("register");
    }
    
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static void setCurrentUser(User user) {
        currentUser = user;
    }
    
    private void showAlert(String title, String content, AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
