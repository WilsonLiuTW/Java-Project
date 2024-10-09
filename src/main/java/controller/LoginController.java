package controller;

import java.io.IOException;
import java.sql.SQLException;

import dao.CartDao;
import dao.CartDaoImpl;
import dao.OrderDao;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.BookModel;
import model.Model;
import model.User;

public class LoginController {
	@FXML
	private TextField name;
	@FXML
	private PasswordField password;
	@FXML
	private Label message;
	@FXML
	private Button login;
	@FXML
	private Button signup;

	private Model model;
	private Stage stage;
	private BookModel bookModel;
	private CartDao cartDao;
	private OrderDao orderDao;

	public LoginController(Stage stage, Model model, BookModel bookModel,CartDao cartDao,OrderDao orderDao) {
		this.stage = stage;
		this.model = model;
		this.bookModel = bookModel;
		this.cartDao = cartDao;
		this.orderDao =orderDao;
	}

	@FXML
	public void initialize() {
		login.setOnAction(event -> {
			String username = name.getText();
			String pass = password.getText();

			if (!username.isEmpty() && !pass.isEmpty()) {
				// Check if the username and password are both "a" for admin login
				if (username.equals("a") && pass.equals("a")) {
					try {
						// Load the AdminView using FXML
						FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/AdminView.fxml"));
						AdminController adminController = new AdminController(stage,bookModel);
						loader.setController(adminController);
						AnchorPane root = loader.load();

						adminController.showStage(root);
						message.setText("");
						name.clear();
						password.clear();
						stage.close();

					} catch (IOException e) {
						message.setText("Error loading AdminView: " + e.getMessage());
					}
				} else {
					// Normal user login flow
					User user;
					try {
						user = model.getUserDao().getUser(username, pass);
						if (user != null) {
							model.setCurrentUser(user);
							try {
								FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Dashboard.fxml"));

								DashBoard dashBoard = new DashBoard(stage, model,bookModel,cartDao,orderDao);
								loader.setController(dashBoard);
								StackPane root = loader.load();

								dashBoard.showStage(root);
								stage.close();
							} catch (IOException e) {
								message.setText(e.getMessage());
							}
						} else {
							message.setText("Wrong username or password");
							message.setTextFill(Color.RED);
						}
					} catch (SQLException e) {
						message.setText(e.getMessage());
						message.setTextFill(Color.RED);
					}
				}
			} else {
				message.setText("Empty username or password");
				message.setTextFill(Color.RED);
			}
			name.clear();
			password.clear();
		});

		signup.setOnAction(event -> {
			try {
				FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/SignupView.fxml"));
				SignupController signupController = new SignupController(stage, model);
				loader.setController(signupController);
				VBox root = loader.load();

				signupController.showStage(root);
				message.setText("");
				name.clear();
				password.clear();
				stage.close();
			} catch (IOException e) {
				message.setText(e.getMessage());
			}
		});
	}

	public void showStage(Pane root) {
		Scene scene = new Scene(root, 800, 500);
		stage.setScene(scene);
		stage.setResizable(false);
		stage.setTitle("Welcome");
		stage.show();
	}
}
