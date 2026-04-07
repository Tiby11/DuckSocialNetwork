package controller;

import domain.event.Event;
import domain.event.RaceEvent;
import domain.flock.Flock;
import domain.friendship.Friendship;
import domain.user.Duck;
import domain.user.DuckType;
import domain.user.Person;
import domain.user.User;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import repository.Page;
import repository.Pageable;
import service.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MainController {

    private UserService userService;
    private FriendshipService friendshipService;
    private FlockService flockService;
    private EventService eventService;
    private MessageService messageService;
    private FriendRequestService friendRequestService;

    private static final int PAGE_SIZE = 5;

    @FXML private TableView<Person> tablePersons;
    @FXML private TableColumn<Person, Long> colPersonId;
    @FXML private TableColumn<Person, String> colPersonUser;
    @FXML private TableColumn<Person, String> colPersonName;
    @FXML private TableColumn<Person, String> colPersonEmail;
    @FXML private TableColumn<Person, Integer> colPersonEmp;
    @FXML private Pagination pagPersons;

    @FXML private TableView<Duck> tableDucks;
    @FXML private TableColumn<Duck, Long> colDuckId;
    @FXML private TableColumn<Duck, String> colDuckUser;
    @FXML private TableColumn<Duck, String> colDuckType;
    @FXML private TableColumn<Duck, Double> colDuckSpeed;
    @FXML private Pagination pagDucks;

    @FXML private TextField txtPUser, txtPEmail, txtPPass, txtPNume, txtPPrenume, txtPOcc, txtPBirth, txtPEmp;
    @FXML private TextField txtDUser, txtDEmail, txtDPass, txtDSpeed, txtDRes;
    @FXML private ComboBox<DuckType> comboDType;

    @FXML private TableView<Friendship> tableFriends;
    @FXML private TableColumn<Friendship, Long> colFrId;
    @FXML private TableColumn<Friendship, String> colFrU1;
    @FXML private TableColumn<Friendship, String> colFrU2;
    @FXML private Pagination pagFriends;
    @FXML private TextField txtFrId1, txtFrId2;
    @FXML private TextArea txtAreaCommunity;

    @FXML private TableView<Flock<? extends Duck>> tableFlocks;
    @FXML private TableColumn<Flock<?>, Long> colFlockId;
    @FXML private TableColumn<Flock<?>, String> colFlockName;
    @FXML private TableColumn<Flock<?>, String> colFlockType;
    @FXML private TableColumn<Flock<?>, String> colFlockMembers;
    @FXML private Pagination pagFlocks;
    @FXML private TextField txtFlockName, txtFlockIdTarget, txtDuckIdTarget;
    @FXML private ComboBox<String> comboFlockType;

    @FXML private TableView<Event> tableEvents;
    @FXML private TableColumn<Event, Long> colEvId;
    @FXML private TableColumn<Event, String> colEvName;
    @FXML private TableColumn<Event, String> colEvDesc;
    @FXML private TableColumn<Event, String> colEvLanes;
    @FXML private Pagination pagEvents;
    @FXML private TextField txtEvName, txtEvDesc, txtEvLanes, txtEvTargetId, txtUserTargetId;
    @FXML private CheckBox checkIsRace;


    public void setServices(UserService u, FriendshipService f, FlockService fl, EventService e, MessageService m, FriendRequestService fr) {
        this.userService = u;
        this.friendshipService = f;
        this.flockService = fl;
        this.eventService = e;
        this.messageService = m;
        this.friendRequestService = fr;
        refreshAll();
    }

    @FXML public void initialize() {
        initTables();
        initCombos();
        initPagination();
    }

    private void initTables() {
        colPersonId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPersonUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colPersonName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colPersonEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPersonEmp.setCellValueFactory(new PropertyValueFactory<>("empathyLevel"));

        colDuckId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDuckUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colDuckType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colDuckSpeed.setCellValueFactory(new PropertyValueFactory<>("speed"));

        colFrId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFrU1.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUser1().getUsername()));
        colFrU2.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUser2().getUsername()));

        colFlockId.setCellValueFactory(new PropertyValueFactory<>("flockId"));
        colFlockName.setCellValueFactory(new PropertyValueFactory<>("flockName"));
        colFlockType.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getClass().getSimpleName()));
        colFlockMembers.setCellValueFactory(cell -> {
            String members = cell.getValue().getMembers().stream()
                    .map(Duck::getUsername).collect(Collectors.joining(", "));
            return new SimpleStringProperty(members);
        });

        colEvId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEvName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEvDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colEvLanes.setCellValueFactory(cell -> {
            if (cell.getValue() instanceof RaceEvent)
                return new SimpleStringProperty(String.valueOf(((RaceEvent) cell.getValue()).getNumberOfLanes()));
            return new SimpleStringProperty("-");
        });
    }

    private void initCombos() {
        comboDType.getItems().addAll(DuckType.values());
        comboFlockType.getItems().addAll("SwimmingFlock", "FlyingFlock", "FlyingAndSwimmingFlock");
    }

    private void initPagination() {
        pagPersons.setPageFactory(this::updatePersonTable);
        pagDucks.setPageFactory(this::updateDuckTable);
        pagFriends.setPageFactory(this::updateFriendTable);
        pagFlocks.setPageFactory(this::updateFlockTable);
        pagEvents.setPageFactory(this::updateEventTable);
    }

    private void refreshAll() {
        if (userService == null) return;
        updatePersonTable(pagPersons.getCurrentPageIndex());
        updateDuckTable(pagDucks.getCurrentPageIndex());
        updateFriendTable(pagFriends.getCurrentPageIndex());
        updateFlockTable(pagFlocks.getCurrentPageIndex());
        updateEventTable(pagEvents.getCurrentPageIndex());
    }

    private javafx.scene.Node updatePersonTable(int pageIndex) {
        if(userService == null) return new Label("Loading...");

        Page<Person> page = userService.getAllPersonsPaged(new Pageable(pageIndex, PAGE_SIZE));

        tablePersons.setItems(FXCollections.observableArrayList(page.getElements()));

        int totalPages = (int) Math.ceil((double) page.getTotalElementCount() / PAGE_SIZE);
        pagPersons.setPageCount(totalPages == 0 ? 1 : totalPages);

        return new Label("");
    }

    private javafx.scene.Node updateDuckTable(int pageIndex) {
        if(userService == null) return new Label("Loading...");

        Page<Duck> page = userService.getAllDucksPaged(new Pageable(pageIndex, PAGE_SIZE));

        tableDucks.setItems(FXCollections.observableArrayList(page.getElements()));

        int totalPages = (int) Math.ceil((double) page.getTotalElementCount() / PAGE_SIZE);
        pagDucks.setPageCount(totalPages == 0 ? 1 : totalPages);

        return new Label("");
    }

    private javafx.scene.Node updateFriendTable(int pageIndex) {
        if(friendshipService == null) return new Label("Loading...");
        Page<Friendship> page = friendshipService.getAllFriendships(new Pageable(pageIndex, PAGE_SIZE));
        tableFriends.setItems(FXCollections.observableArrayList(page.getElements()));
        int totalPages = (int) Math.ceil((double) page.getTotalElementCount() / PAGE_SIZE);
        pagFriends.setPageCount(totalPages == 0 ? 1 : totalPages);
        return new Label("");
    }

    private javafx.scene.Node updateFlockTable(int pageIndex) {
        if(flockService == null) return new Label("Loading...");
        Page<Flock<? extends Duck>> page = flockService.getAllFlocks(new Pageable(pageIndex, PAGE_SIZE));
        tableFlocks.setItems(FXCollections.observableArrayList(page.getElements()));
        int totalPages = (int) Math.ceil((double) page.getTotalElementCount() / PAGE_SIZE);
        pagFlocks.setPageCount(totalPages == 0 ? 1 : totalPages);
        return new Label("");
    }

    private javafx.scene.Node updateEventTable(int pageIndex) {
        if(eventService == null) return new Label("Loading...");
        Page<Event> page = eventService.getAllEvents(new Pageable(pageIndex, PAGE_SIZE));
        tableEvents.setItems(FXCollections.observableArrayList(page.getElements()));
        int totalPages = (int) Math.ceil((double) page.getTotalElementCount() / PAGE_SIZE);
        pagEvents.setPageCount(totalPages == 0 ? 1 : totalPages);
        return new Label("");
    }

    @FXML public void handleAddPerson() {
        try {
            userService.createPerson(
                    txtPUser.getText(), txtPEmail.getText(), txtPPass.getText(),
                    txtPNume.getText(), txtPPrenume.getText(), txtPBirth.getText(),
                    txtPOcc.getText(), Integer.parseInt(txtPEmp.getText())
            );
            refreshAll();
            clearFieldsPerson();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleDeletePerson() {
        Person selected = tablePersons.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Selecteaza o persoana!"); return; }
        try { userService.removeUser(selected.getUsername()); refreshAll(); } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleAddDuck() {
        try {
            userService.createDuck(
                    txtDUser.getText(), txtDEmail.getText(), txtDPass.getText(),
                    comboDType.getValue(), Double.parseDouble(txtDSpeed.getText()), Double.parseDouble(txtDRes.getText())
            );
            refreshAll();
            clearFieldsDuck();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleDeleteDuck() {
        Duck selected = tableDucks.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Selecteaza o rata!"); return; }
        try { userService.removeUser(selected.getUsername()); refreshAll(); } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleAddFriendship() {
        try {
            friendshipService.addFriendship(Long.parseLong(txtFrId1.getText()), Long.parseLong(txtFrId2.getText()));
            refreshAll();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleDeleteFriendship() {
        Friendship f = tableFriends.getSelectionModel().getSelectedItem();
        if (f == null) { showError("Selecteaza o prietenie!"); return; }
        try { friendshipService.removeFriendship(f.getUser1().getId(), f.getUser2().getId()); refreshAll(); } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleBiggestCommunity() {
        var community = friendshipService.getLargestCommunity();
        if (community.isEmpty()) txtAreaCommunity.setText("Nu exista comunitati.");
        else txtAreaCommunity.setText("Cea mai mare (" + community.size() + "):\n" + community.stream().map(User::getUsername).collect(Collectors.joining("\n")));
    }

    @FXML public void handleAddFlock() {
        try {
            String name = txtFlockName.getText();
            String type = comboFlockType.getValue();
            if (type == null) throw new RuntimeException("Selecteaza tipul!");
            switch (type) {
                case "SwimmingFlock" -> flockService.createSwimmingFlock(name);
                case "FlyingFlock" -> flockService.createFlyingFlock(name);
                case "FlyingAndSwimmingFlock" -> flockService.createFlyingAndSwimmingFlock(name);
            }
            refreshAll();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleAddMemberToFlock() {
        try {
            flockService.addDuckToFlockById(Long.parseLong(txtFlockIdTarget.getText()), Long.parseLong(txtDuckIdTarget.getText()));
            refreshAll();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleDeleteFlock() {
        Flock<?> f = tableFlocks.getSelectionModel().getSelectedItem();
        if (f == null) { showError("Selecteaza un stol!"); return; }
        try { flockService.removeFlockById(f.getFlockId()); refreshAll(); } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleAddEvent() {
        try {
            if (checkIsRace.isSelected()) eventService.createRaceEvent(txtEvName.getText(), txtEvDesc.getText(), Integer.parseInt(txtEvLanes.getText()));
            else eventService.createGeneralEvent(txtEvName.getText(), txtEvDesc.getText());
            refreshAll();
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleDeleteEvent() {
        Event e = tableEvents.getSelectionModel().getSelectedItem();
        if (e == null) { showError("Selecteaza un eveniment!"); return; }
        try {
            eventService.removeEvent(e.getId()); refreshAll();
        } catch (Exception e1) {
            showError(e1.getMessage());
        }
    }

    @FXML public void handleSubscribe() {
        try { eventService.subscribeUserToEvent(Long.parseLong(txtEvTargetId.getText()), Long.parseLong(txtUserTargetId.getText())); showInfo("Succes", "User abonat!"); } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleUnsubscribe() {
        try { eventService.unsubscribeUserFromEvent(Long.parseLong(txtEvTargetId.getText()), Long.parseLong(txtUserTargetId.getText())); showInfo("Succes", "User dezabonat!"); } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleAddToRace() {
        try {
            Event ev = eventService.getEventById(Long.parseLong(txtEvTargetId.getText()));
            if (ev instanceof RaceEvent) {
                eventService.addParticipantToRace((RaceEvent) ev, Long.parseLong(txtUserTargetId.getText()));
                showInfo("Succes", "Rata adaugata!");
            } else showError("Nu e cursa!");
        } catch (Exception e) { showError(e.getMessage()); }
    }

    @FXML public void handleOpenLogin() {
        Dialog<User> loginDialog = new Dialog<>();
        loginDialog.setTitle("Login Utilizator");
        loginDialog.setHeaderText("Introdu credentialele");
        ButtonType loginButtonType = new ButtonType("Login", ButtonBar.ButtonData.OK_DONE);
        loginDialog.getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        TextField username = new TextField(); username.setPromptText("Username");
        PasswordField password = new PasswordField(); password.setPromptText("Password");
        grid.add(new Label("Username:"), 0, 0); grid.add(username, 1, 0);
        grid.add(new Label("Password:"), 0, 1); grid.add(password, 1, 1);
        loginDialog.getDialogPane().setContent(grid);

        loginDialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) return userService.login(username.getText(), password.getText());
            return null;
        });

        Optional<User> result = loginDialog.showAndWait();
        result.ifPresent(this::openUserWindow);
    }

    @FXML public void handleRunRace() {
        Event selected = tableEvents.getSelectionModel().getSelectedItem();

        if (selected != null) {
            Event freshEvent = eventService.getEventById(selected.getId());

            if (freshEvent instanceof RaceEvent) {
                RaceEvent race = (RaceEvent) freshEvent;
                try {
                    eventService.validateRace(race);

                    List<User> participants = race.getParticipants().stream()
                            .map(duck -> (User) duck)
                            .collect(Collectors.toList());

                    eventService.runRace(participants);
                    showInfo("Succes", "Cursa a inceput!");
                } catch (Exception e) {
                    showError(e.getMessage());
                }
            } else {
                showError("Evenimentul selectat nu este o cursa!");
            }
        } else {
            showError("Selecteaza o cursa din tabel!");
        }
    }

    private void openUserWindow(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/user_view.fxml"));
            Parent root = loader.load();
            UserChatController controller = loader.getController();
            controller.setServices(userService, messageService, friendRequestService, user);
            Stage stage = new Stage();
            stage.setTitle("Chat - Logged as: " + user.getUsername());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Eroare"); alert.setContentText(message); alert.showAndWait();
    }
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title); alert.setContentText(message); alert.showAndWait();
    }
    private void clearFieldsPerson() { txtPUser.clear(); txtPEmail.clear(); txtPPass.clear(); txtPNume.clear(); txtPPrenume.clear(); txtPBirth.clear(); txtPOcc.clear(); txtPEmp.clear(); }
    private void clearFieldsDuck() { txtDUser.clear(); txtDEmail.clear(); txtDPass.clear(); txtDSpeed.clear(); txtDRes.clear(); comboDType.getSelectionModel().clearSelection(); }
}