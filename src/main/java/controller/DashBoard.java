package controller;

import dao.CartDao;
import dao.OrderDao;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.BookModel;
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
	private Button viewOrder_btn;
	@FXML
	private Label viewName;

	@FXML
	private BorderPane mainPane;

	private Model model;
	private Stage stage;
	private Stage parentStage;
	private BookModel bookModel;
	private CartDao cartDao;
	private OrderDao orderDao;

	public DashBoard(Stage parentStage, Model model,BookModel bookModel,CartDao cartDao,OrderDao orderDao) {
		this.stage = new Stage();
		this.parentStage = parentStage;
		this.model = model;
		this.bookModel =bookModel;
		this.cartDao =cartDao;
		this.orderDao = orderDao;


	}

	@FXML
	public void initialize() {
		// Set up event handlers for buttons
		home_btn.setOnAction(event -> loadHome("/view/HomeView.fxml"));
		profile_btn.setOnAction(event -> loadProfile("/view/ProfileView.fxml"));
		cart_btn.setOnAction(event -> loadCart("/view/CartView.fxml"));
		viewOrder_btn.setOnAction(event -> loadOrder("/view/OrderView.fxml"));
		logout_btn.setOnAction(event -> handleLogout());

		// Show home by default
		loadHome("/view/HomeView.fxml");
		setGreeting();

	}
	private void loadHome(String fxmlPath){
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
			Pane view = loader.load();

			// Get the controller and set the model
			HomeController homeView = loader.getController();
			homeView.setBookModel(bookModel);
			mainPane.setCenter(view);

			Pane topPane = (Pane) mainPane.getTop();  // Get the top pane after setting it
			topPane.setStyle("-fx-background-color:  #C9DECF;");
			viewName.setText("HOME");

		} catch (IOException e) {
			e.printStackTrace(); // Handle exceptions appropriately
		}

	}
	private void loadProfile(String fxmlPath) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
			Pane view = loader.load();

			// Get the controller and set the model
			ProfileController profileController = loader.getController();
			profileController.setModel(model,this);
			mainPane.setCenter(view);

			Pane topPane = (Pane) mainPane.getTop();  // Get the top pane after setting it
			topPane.setStyle("-fx-background-color: #C9DECF;");
			viewName.setText("PROFILE");



		} catch (IOException e) {
			e.printStackTrace(); // Handle exceptions appropriately
		}
	}
	private void loadCart(String fxmlPath){
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
			CartController cartController = new CartController(bookModel, model.getCurrentUser().getUsername(),cartDao,orderDao);
			loader.setController(cartController);
			Pane view = loader.load();
			mainPane.setCenter(view);

			Pane topPane = (Pane) mainPane.getTop();  // Get the top pane after setting it
			topPane.setStyle("-fx-background-color:#C9DECF;");
			viewName.setText("CART");



		} catch (IOException e) {
			e.printStackTrace(); // Handle exceptions appropriately
		}

	}



	private void loadOrder(String fxmlPath) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
			OrderController orderController = new OrderController(orderDao, model.getCurrentUser().getUsername());
			loader.setController(orderController);
			Pane view = loader.load();
			mainPane.setCenter(view);
			Pane topPane = (Pane) mainPane.getTop();
			topPane.setStyle("-fx-background-color:#C9DECF;");
			viewName.setText("ORDER");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void setGreeting() {
		if (greeting != null && model != null) {
			User currentUser = model.getCurrentUser();
			if (currentUser != null) {
				String firstName = currentUser.getFirstname() != null ? currentUser.getFirstname() : "";
				String lastName = currentUser.getLastname() != null ? currentUser.getLastname() : "";
				greeting.setText( firstName + " " + lastName + "!");
			}
		}
	}
	public void updateGreeting() {
		setGreeting(); // This will set the greeting based on the current user
	}


	private void handleLogout() {
		model.setCurrentUser(null);
		parentStage.show();
		Stage stage = (Stage) mainPane.getScene().getWindow();
		stage.close();
	}

	public void showStage(Pane root) {
		Scene scene = new Scene(root);
		Stage stage = new Stage();
		stage.setScene(scene);
		stage.setResizable(false);
		stage.setTitle("Dashboard");
		stage.show();
	}
}
