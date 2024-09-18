package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import model.Model;
import model.User;

import java.io.IOException;

public class DashBoard {
	@FXML
	private Button cart_btn;
	@FXML
	private Button home_btn;
	@FXML
	private Button logout_btn;
	@FXML
	private Label greeting;
	@FXML
	private Button profile_btn;
	@FXML
	private Button vieworder_btn;

	@FXML
	private BorderPane mainPane;

	private Model model;
	private Stage stage;
	private Stage parentStage;

	public DashBoard(Stage parentStage, Model model) {
		this.stage = new Stage();
		this.parentStage = parentStage;
		this.model = model;
	}

	@FXML
	public void initialize() {
		// Set up event handlers for buttons
		home_btn.setOnAction(event -> loadView("/view/HomeView.fxml"));
		profile_btn.setOnAction(event -> loadView("/view/ProfileView.fxml"));
		cart_btn.setOnAction(event -> loadView("/view/CartView.fxml"));
		vieworder_btn.setOnAction(event -> loadView("/view/OrderView.fxml"));
		logout_btn.setOnAction(event -> handleLogout());

		// Show home by default
		loadView("/view/HomeView.fxml");
		setGreeting();
	}

	private void loadView(String fxmlPath) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
			Pane view = loader.load();
			mainPane.setCenter(view);
		} catch (IOException e) {
			e.printStackTrace(); // Handle exceptions appropriately
		}
	}

	private void setGreeting() {
		if (greeting != null && model != null) {
			User currentUser = model.getCurrentUser();
			if (currentUser != null) {
				String firstName = currentUser.getFirstname() != null ? currentUser.getFirstname() : "";
				String lastName = currentUser.getLastname() != null ? currentUser.getLastname() : "";
				greeting.setText("Hello, " + firstName + " " + lastName + "!");
			}
		}
	}

	private void handleLogout() {
		model.setCurrentUser(null);
		parentStage.show();
		Stage stage = (Stage) mainPane.getScene().getWindow();
		stage.close();
	}

	public void showStage(Pane root) {
		Scene scene = new Scene(root, 800, 500);
		Stage stage = new Stage();
		stage.setScene(scene);
		stage.setResizable(false);
		stage.setTitle("Dashboard");
		stage.show();
	}
}
