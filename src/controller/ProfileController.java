package controller;

import domain.ProfilePage;
import domain.user.Duck;
import domain.user.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

public class ProfileController {
    @FXML private Label lblUsername;
    @FXML private Label lblEmail;
    @FXML private Label lblType;
    @FXML private Label lblFriendsCount;
    @FXML private ListView<User> listFriends;

    public void setProfileData(ProfilePage page) {
        User user = page.getUser();
        lblUsername.setText("Username: " + user.getUsername());
        lblEmail.setText("Email: " + user.getEmail());

        if (user instanceof Duck) {
            lblType.setText("Tip: Rata (" + ((Duck) user).getType() + ")");
        } else {
            lblType.setText("Tip: Persoana");
        }

        listFriends.getItems().setAll(page.getFriends());
        lblFriendsCount.setText("Numar prieteni: " + page.getFriends().size());

        listFriends.setCellFactory(param -> new javafx.scene.control.ListCell<>() {
            @Override protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.getUsername());
            }
        });
    }

    @FXML public void handleClose() {
        Stage stage = (Stage) lblUsername.getScene().getWindow();
        stage.close();
    }
}