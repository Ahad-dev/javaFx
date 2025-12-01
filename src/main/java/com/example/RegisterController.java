package com.example;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.collections.FXCollections;

public class RegisterController {

    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField areaCodeField;
    @FXML
    private TextField phoneNumberField;
    @FXML
    private TextField companyField;
    @FXML
    private TextField streetAddressField;
    @FXML
    private TextField streetAddress2Field;
    @FXML
    private TextField cityField;
    @FXML
    private TextField stateField;
    @FXML
    private TextField postalCodeField;
    @FXML
    private ComboBox<String> countryComboBox;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    public void initialize() {
        // Populate country dropdown
        countryComboBox.setItems(FXCollections.observableArrayList(
            "United States", "Canada", "United Kingdom", "Australia", 
            "Germany", "France", "India", "China", "Japan", "Pakistan"
        ));
    }

    @FXML
    private void handleSubmit() throws IOException {
        // Get and sanitize input values
        String firstName = ValidationUtils.sanitizeInput(firstNameField.getText());
        String lastName = ValidationUtils.sanitizeInput(lastNameField.getText());
        String email = ValidationUtils.sanitizeInput(emailField.getText());
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        System.out.println("Attempting to register user with password: " + password+ " "+confirmPassword);
        // Validate required fields
        StringBuilder errors = new StringBuilder();
        
        // Validate First Name
        if (!ValidationUtils.isValidName(firstName)) {
            errors.append("• First Name is required and must be 2-50 characters (letters only)\n");
        }
        
        // Validate Last Name
        if (!ValidationUtils.isValidName(lastName)) {
            errors.append("• Last Name is required and must be 2-50 characters (letters only)\n");
        }
        
        // Validate Email
        if (!ValidationUtils.isValidEmail(email)) {
            errors.append("• Invalid email format. Please enter a valid email address\n");
        } else {
            // Check if email already exists
            if (DatabaseManager.emailExists(email)) {
                errors.append("• Email already registered. Please use a different email\n");
            }
        }
        
        // Validate Password
        if (!ValidationUtils.isValidPassword(password)) {
            errors.append("• Password does not meet requirements:\n");
            errors.append("  - At least 8 characters long\n");
            errors.append("  - Contains uppercase letter (A-Z)\n");
            errors.append("  - Contains lowercase letter (a-z)\n");
            errors.append("  - Contains digit (0-9)\n");
            errors.append("  - Contains special character (@$!%*?&)\n");
        }
        
        // Validate Confirm Password
        if (!ValidationUtils.passwordsMatch(password, confirmPassword)) {
            errors.append("• Passwords do not match\n");
        }
        
        // Validate optional phone fields (if provided)
        String areaCode = ValidationUtils.sanitizeInput(areaCodeField.getText());
        String phoneNumber = ValidationUtils.sanitizeInput(phoneNumberField.getText());
        
        if (ValidationUtils.isNotEmpty(areaCode) || ValidationUtils.isNotEmpty(phoneNumber)) {
            if (!ValidationUtils.isValidAreaCode(areaCode)) {
                errors.append("• Area Code must be 2-5 digits\n");
            }
            if (!ValidationUtils.isValidPhoneNumber(phoneNumber)) {
                errors.append("• Phone Number must be 7-15 digits\n");
            }
        }
        
        // Validate optional postal code (if provided)
        String postalCode = ValidationUtils.sanitizeInput(postalCodeField.getText());
        if (ValidationUtils.isNotEmpty(postalCode) && !ValidationUtils.isValidPostalCode(postalCode)) {
            errors.append("• Invalid Postal/Zip Code format\n");
        }
        
        // If there are validation errors, show them and return
        if (errors.length() > 0) {
            showAlert("Validation Error", errors.toString(), AlertType.ERROR);
            return;
        }
        
        // Get optional fields
        String company = ValidationUtils.sanitizeInput(companyField.getText());
        String streetAddress = ValidationUtils.sanitizeInput(streetAddressField.getText());
        String streetAddress2 = ValidationUtils.sanitizeInput(streetAddress2Field.getText());
        String city = ValidationUtils.sanitizeInput(cityField.getText());
        String state = ValidationUtils.sanitizeInput(stateField.getText());
        String country = countryComboBox.getValue();
        
        // Register user in database
        boolean success = DatabaseManager.registerUser(
            firstName, lastName, email, password,
            areaCode, phoneNumber, company,
            streetAddress, streetAddress2, city, state, postalCode, country
        );
        
        if (success) {
            showAlert("Success", "Registration successful! Please login with your credentials.", AlertType.INFORMATION);
            // Clear all fields
            clearFields();
            App.setRoot("login");
        } else {
            showAlert("Error", "Registration failed. Please try again or contact support.", AlertType.ERROR);
        }
    }
    
    @FXML
    private void switchToLogin() throws IOException {
        App.setRoot("login");
    }
    
    private void clearFields() {
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        areaCodeField.clear();
        phoneNumberField.clear();
        companyField.clear();
        streetAddressField.clear();
        streetAddress2Field.clear();
        cityField.clear();
        stateField.clear();
        postalCodeField.clear();
        countryComboBox.setValue(null);
        passwordField.clear();
        confirmPasswordField.clear();
    }
    
    private void showAlert(String title, String content, AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
