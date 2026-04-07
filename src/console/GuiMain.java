package console;

import controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import repository.*;
import service.*;
import validator.UserValidator;
import java.io.IOException;
import java.net.URL;

public class GuiMain extends Application {

    @Override
    public void start(Stage stage) {
        try {
            UserDbRepository userRepo = new UserDbRepository();
            FriendshipDbRepository friendshipRepo = new FriendshipDbRepository(userRepo);
            FlockDbRepository flockRepo = new FlockDbRepository(userRepo);
            EventDbRepository eventRepo = new EventDbRepository(userRepo);
            MessageDbRepository messageRepo = new MessageDbRepository(userRepo);
            FriendRequestDbRepository friendRequestRepo = new FriendRequestDbRepository(userRepo);
            UserValidator userValidator = new UserValidator();

            UserService userService = new UserService(userRepo, userValidator);
            userService.setFriendshipRepo(friendshipRepo);
            FriendshipService friendshipService = new FriendshipService(friendshipRepo, userService);
            FlockService flockService = new FlockService(flockRepo, userService);
            EventService eventService = new EventService(eventRepo, userService);
            MessageService messageService = new MessageService(messageRepo);
            FriendRequestService friendRequestService = new FriendRequestService(friendRequestRepo, friendshipService, userService);

            userService.setFriendshipProvider(friendshipService);
            userService.setFlockProvider(flockService);

            FXMLLoader fxmlLoader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/main_view.fxml");
            if (fxmlLocation == null) fxmlLocation = getClass().getResource("main_view.fxml");
            if (fxmlLocation == null) throw new IOException("Lipsa fisier main_view.fxml!");

            fxmlLoader.setLocation(fxmlLocation);
            VBox root = fxmlLoader.load();

            MainController controller = fxmlLoader.getController();
            controller.setServices(userService, friendshipService, flockService, eventService, messageService, friendRequestService);

            Scene scene = new Scene(root, 1000, 700);
            stage.setTitle("Duck Social Network - Admin Panel");
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Eroare critica: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}