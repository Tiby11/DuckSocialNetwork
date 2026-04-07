package controller;

import domain.friendship.FriendRequest;
import domain.message.Message;
import domain.user.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import observer.MessageObserver;
import service.FriendRequestService; // Serviciu nou pentru cereri
import service.MessageService;
import service.UserService;
import java.util.List;

public class UserChatController implements MessageObserver {
    private UserService userService;
    private MessageService messageService;
    private FriendRequestService friendRequestService; // Adăugat
    private User currentUser;
    private User selectedUser;
    private Message replyMessage = null;
    private int lastRequestCount = 0;

    @FXML private ListView<User> listUsers;
    @FXML private ListView<Message> listMessages;
    @FXML private TextField txtMessage;
    @FXML private Label lblChatWith;
    @FXML private Label lblReplyStatus;
    @FXML private Button btnCancelReply;
    @FXML private Label lblLoggedUser;
    @FXML private ListView<FriendRequest> listFriendRequests;
    @FXML private TextField txtTargetFriendId;

    public void setServices(UserService u, MessageService m, FriendRequestService fr, User loggedUser) {
        this.userService = u;
        this.messageService = m;
        this.friendRequestService = fr;
        this.currentUser = loggedUser;

        messageService.addObserver(this);
        friendRequestService.addObserver(this);

        initData();
        loadFriendRequests();
    }

    @Override
    public void conversationChanged() {
        Platform.runLater(() -> {
            int currentCount = listFriendRequests.getItems().size();
            loadConversation();
            loadFriendRequests();

            if (listFriendRequests.getItems().size() > currentCount) {
                showNotificationPopUp();
            }
        });
    }

    private void showNotificationPopUp() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notificare Social Network");
        alert.setHeaderText("Cerere de prietenie noua!");
        alert.setContentText("Cineva doreste sa fie prieten cu tine. Verifica tab-ul Friend Requests pentru a accepta sau respinge invitatia.");
        alert.show();
    }

    private void initData() {
        lblLoggedUser.setText(currentUser.getUsername() + " (" + currentUser.getEmail() + ")");
        updateUserList();
        listUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedUser = newVal;
                lblChatWith.setText("Conversatie cu: " + newVal.getUsername());
                loadConversation();
            }
        });

        listMessages.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                replyMessage = newVal;
                lblReplyStatus.setText("Reply la: " + newVal.getMessage());
                btnCancelReply.setVisible(true);
            }
        });

        listUsers.setCellFactory(param -> new ListCell<>() {
            @Override protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null); else setText(item.getUsername());
            }
        });

        listFriendRequests.setCellFactory(param -> new ListCell<>() {
            @Override protected void updateItem(FriendRequest item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText("De la: " + item.getFrom().getUsername() + " (" + item.getStatus() + ")");
            }
        });

        listMessages.setCellFactory(param -> new ListCell<>() {
            @Override protected void updateItem(Message item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); }
                else {
                    String sender = item.getFrom().getId().equals(currentUser.getId()) ? "EU" : selectedUser.getUsername();
                    String rep = item.getReply() != null ? " (Reply: " + item.getReply().getMessage() + ")" : "";
                    setText(sender + ": " + item.getMessage() + rep);
                }
            }
        });

        lblReplyStatus.setText("");
        btnCancelReply.setVisible(false);
    }

    private void loadFriendRequests() {
        List<FriendRequest> requests = friendRequestService.getPendingRequests(currentUser.getId());
        listFriendRequests.getItems().setAll(requests);
    }

    private void updateUserList() {
        List<User> all = userService.getAllUsers();
        listUsers.getItems().clear();
        for (User u : all) {
            if (!u.getId().equals(currentUser.getId())) listUsers.getItems().add(u);
        }
    }

    @FXML public void handleSendRequestFromList() {
        User selected = listUsers.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                friendRequestService.sendFriendRequest(currentUser.getId(), selected.getId());
                showAlert("Succes", "Cerere de prietenie trimisa catre " + selected.getUsername(), Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                showAlert("Eroare", e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML public void handleSendRequestManual() {
        try {
            Long toId = Long.parseLong(txtTargetFriendId.getText());
            friendRequestService.sendFriendRequest(currentUser.getId(), toId);
            showAlert("Succes", "Cerere trimisa!", Alert.AlertType.INFORMATION);
            txtTargetFriendId.clear();
        } catch (NumberFormatException e) {
            showAlert("Eroare", "ID-ul trebuie sa fie un numar!", Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Eroare", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML public void handleAcceptRequest() {
        FriendRequest selected = listFriendRequests.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("Acceptare cerere ID: " + selected.getId()); // Adaugă asta pentru test
            friendRequestService.acceptRequest(selected.getId());
            loadFriendRequests();
        } else {
            System.out.println("Nicio cerere selectată în listă!");
        }
    }

    @FXML
    public void handleOpenProfile() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/profile_view.fxml"));
            javafx.scene.Parent root = loader.load();

            ProfileController controller = loader.getController();

            domain.ProfilePage page = userService.getProfilePage(currentUser.getId());

            controller.setProfileData(page);

            Stage stage = new Stage();
            stage.setTitle("Profil: " + currentUser.getUsername());
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Nu s-a putut deschide profilul: " + e.getMessage());
            alert.show();
        }
    }

    @FXML public void handleRejectRequest() {
        FriendRequest selected = listFriendRequests.getSelectionModel().getSelectedItem();
        if (selected != null) {
            friendRequestService.rejectRequest(selected.getId());
            loadFriendRequests();
        }
    }

    private void loadConversation() {
        if (selectedUser == null) return;
        List<Message> msgs = messageService.getConversation(currentUser.getId(), selectedUser.getId());
        listMessages.getItems().setAll(msgs);
        handleCancelReply();
    }

    @FXML public void handleSendMessage() {
        String text = txtMessage.getText();
        if (text.isEmpty() || selectedUser == null) return;

        if (replyMessage == null) {
            messageService.sendMessage(currentUser, selectedUser, text);
        } else {
            messageService.sendReply(currentUser, selectedUser, text, replyMessage);
            handleCancelReply();
        }
        txtMessage.clear();
    }

    @FXML public void handleCancelReply() {
        replyMessage = null;
        lblReplyStatus.setText("");
        btnCancelReply.setVisible(false);
        listMessages.getSelectionModel().clearSelection();
    }

    @FXML public void handleLogout() {
        messageService.removeObserver(this);
        Stage stage = (Stage) lblLoggedUser.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}