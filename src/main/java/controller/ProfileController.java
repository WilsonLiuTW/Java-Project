package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import model.Model;
import model.User;

public class ProfileController {
    @FXML
    private TextField change_firstname;

    @FXML
    private TextField change_lastname;

    @FXML
    private TextField change_password;

    @FXML
    private Button save;

    private Model model;
    private DashBoard dashBoard;

    // Method to set the model from outside
    public void setModel(Model model, DashBoard dashBoard) {
        this.model = model;
        this.dashBoard =dashBoard;
        // Initialize UI components once the model is set
        initializeUI();
    }

    @FXML
    public void initialize() {
        // This method can remain empty as we handle initialization in setModel
    }

    // Method to initialize UI elements with current user's data
    private void initializeUI() {
        // Ensure the model is not null before proceeding
        if (model != null) {
            User currentUser = model.getCurrentUser();
//            if (currentUser != null) {
                change_firstname.setText(currentUser.getFirstname());
                change_lastname.setText(currentUser.getLastname());
                change_password.setText(currentUser.getPassword());

        } else {
            System.out.println("Model is not initialized.");
        }

        // Set the action for the save button
        save.setOnAction(event -> saveProfile());
    }

    // Method to handle saving the profile
    private void saveProfile() {
        // Ensure the model is not null
        if (model != null) {
            // Get the current user object
            User user = model.getCurrentUser();

            // Update the user's fields based on the text fields
            if (user != null) {
                if (!change_firstname.getText().isEmpty()) {
                    user.setFirstname(change_firstname.getText());
                }
                if (!change_lastname.getText().isEmpty()) {
                    user.setLastname(change_lastname.getText());
                }
                if (!change_password.getText().isEmpty()) {
                    user.setPassword(change_password.getText());
                }

                // Update the user in the database
                try {
                    model.getUserDao().updateUser(user); // Calls the updateUser method in UserDaoImpl
                    System.out.println("Profile updated successfully!");
                    dashBoard.updateGreeting();

                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("Failed to update profile!");
                }
            } else {
                System.out.println("No current user found.");
            }
        } else {
            System.out.println("Model is not initialized.");
        }
    }
}
