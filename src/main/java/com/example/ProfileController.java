package com.example;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ProfileController {

    @FXML
    private Label nameLabel;
    @FXML
    private Label emailLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private Label companyLabel;
    @FXML
    private Label addressLabel;
    
    @FXML
    public void initialize() {
        // Get current logged-in user
        User currentUser = LoginController.getCurrentUser();
        
        if (currentUser != null) {
            // Fetch complete user profile from database
            User profile = DatabaseManager.getUserProfile(currentUser.getUserId());
            
            if (profile != null) {
                displayUserProfile(profile);
            } else {
                displayUserProfile(currentUser);
            }
        }
    }
    
    private void displayUserProfile(User user) {
        if (nameLabel != null) {
            nameLabel.setText(user.getFullName());
        }
        
        if (emailLabel != null) {
            emailLabel.setText(user.getEmail());
        }
        
        if (phoneLabel != null) {
            String phone = "";
            if (user.getAreaCode() != null && user.getPhoneNumber() != null) {
                phone = "(" + user.getAreaCode() + ") " + user.getPhoneNumber();
            } else if (user.getPhoneNumber() != null) {
                phone = user.getPhoneNumber();
            } else {
                phone = "Not provided";
            }
            phoneLabel.setText(phone);
        }
        
        if (companyLabel != null) {
            companyLabel.setText(user.getCompanyName() != null ? user.getCompanyName() : "Not provided");
        }
        
        if (addressLabel != null) {
            StringBuilder address = new StringBuilder();
            if (user.getStreetAddress() != null) {
                address.append(user.getStreetAddress());
                if (user.getStreetAddress2() != null && !user.getStreetAddress2().isEmpty()) {
                    address.append(", ").append(user.getStreetAddress2());
                }
                if (user.getCity() != null) {
                    address.append("\n").append(user.getCity());
                }
                if (user.getState() != null) {
                    address.append(", ").append(user.getState());
                }
                if (user.getPostalCode() != null) {
                    address.append(" ").append(user.getPostalCode());
                }
                if (user.getCountry() != null) {
                    address.append("\n").append(user.getCountry());
                }
            } else {
                address.append("Not provided");
            }
            addressLabel.setText(address.toString());
        }
    }

    @FXML
    private void handleLogout() throws IOException {
        LoginController.setCurrentUser(null);
        App.setRoot("login");
    }
}
