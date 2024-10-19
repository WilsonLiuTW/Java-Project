//GitHub Link
// https://github.com/FurtherJavaProgramming/assignment2-WilsonLiuTW.git

import java.io.IOException;
import java.sql.SQLException;
import dao.CartDao;
import dao.CartDaoImpl;
import dao.OrderDao;
import dao.OrderDaoImpl;
import javafx.application.Application;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.fxml.FXMLLoader;

import model.BookModel;
import model.Model;
import controller.LoginController;
import model.Order;

public class Main extends Application {
	private Model model;
	private BookModel bookModel;
	private CartDao cartDao;
	private OrderDao orderDao;



	@Override
	public void init() throws SQLException {
		model = new Model();
		bookModel =new BookModel();
		cartDao = new CartDaoImpl(bookModel.getBookDao());
		orderDao = new OrderDaoImpl();
		orderDao.setup();

	}

	@Override
	public void start(Stage primaryStage) {
		try {
			bookModel.setup();
			model.setup();
			cartDao.setup();
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoginView.fxml"));
			
			// Customize controller instance
			LoginController loginController = new LoginController(primaryStage, model,bookModel,cartDao,orderDao);

			loader.setController(loginController);

			BorderPane root = loader.load();

			loginController.showStage(root);
		} catch (IOException | SQLException | RuntimeException e) {
			Scene scene = new Scene(new Label(e.getMessage()), 200, 100);
			primaryStage.setTitle("Error");
			primaryStage.setScene(scene);
			primaryStage.show();
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}
