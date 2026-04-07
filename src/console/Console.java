package console;

import domain.event.Event;
import domain.event.RaceEvent;
import domain.user.Duck;
import domain.user.DuckType;
import exceptions.EventException;
import exceptions.FlockException;
import exceptions.UserFactoryException;
import exceptions.ValidationException;
import service.EventService;
import service.FlockService;
import service.FriendshipService;
import service.UserService;
import domain.user.User;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Console {
    private UserService userService;
    private FriendshipService friendshipService;
    private FlockService flockService;
    private EventService eventService;
    private Scanner scanner;

    public Console(UserService userService, FriendshipService friendshipService, FlockService flockService, EventService eventService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.scanner = new Scanner(System.in);
        this.flockService = flockService;
        this.eventService = eventService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Alege o optiune: ");
            String option = scanner.nextLine();

            switch (option) {
                case "1" -> addPerson();
                case "2" -> addDuck();
                case "3" -> removeUser();
                case "4" -> addFriendship();
                case "5" -> removeFriendship();
                case "6" -> showCommunities();
                case "7" -> showBiggestCommunity();
                case "8" -> showAllUsers();
                case "9" -> flockManagementRun();
                case "10" -> eventManagement();
                case "0" -> {
                    System.out.println("Iesire");
                    running = false;
                }
                default -> System.out.println("Optiune invalida!");
            }
        }
    }

    private void printEventMenu(){
        System.out.println("\n=== Meniu gestionare eveniment ===");
        System.out.println("1. Adauga eveniment normal");
        System.out.println("2. Adauga eveniment de tip cursa");
        System.out.println("3. Sterge eveniment");
        System.out.println("4. Afiseaza evenimentele");
        System.out.println("5. Abonare la eveniment");
        System.out.println("6. Dezabonare de la eveniment");
        System.out.println("7. Trimite notificare de la event catre abonati");
        System.out.println("0. Inapoi la meniul principal");
    }

    private void eventManagement(){
        boolean running = true;
        while (running) {
        printEventMenu();
            System.out.print("Alege o optiune: ");
            String option = scanner.nextLine();

            switch (option) {
                case "1" -> addNormalEvent();
                case "2" -> addRaceEvent();
                case "4" -> showAllEvents();
                case "3" -> removeEvent();
                case "5" -> subscribeToEvent();
                case "6" -> unsubscribeFromEvent();
                case "7" -> notifyEvent();
                case "0" -> {
                    System.out.println("Iesire");
                    running = false;
                }
                default -> System.out.println("Optiune invalida!");
            }
        }
    }

    private void addNormalEvent(){
        System.out.print("Event Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        try{
            Event event = eventService.createGeneralEvent(name, description);
            System.out.println("Event created successfully");
        }
        catch (EventException e){
            System.out.println(e.getMessage());
        }
    }

    private void addRaceEvent(){
        System.out.print("Event Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        System.out.println("Number of lanes: ");
        int numberOfLanes = scanner.nextInt();
        scanner.nextLine();

        try{
            RaceEvent race = eventService.createRaceEvent(name, description, numberOfLanes);

            List<Duck> availableDucks = eventService.getAvailableDucks();

            System.out.println("\nAvailable ducks:");
            if (availableDucks.isEmpty()) {
                System.out.println("Nu exista rate inotatoare disponibile!");
                return;
            }

            for (int i = 0; i < availableDucks.size(); i++) {
                System.out.println((i + 1) + ". " + availableDucks.get(i));
            }

            for (int i = 0; i < numberOfLanes; i++) {
                System.out.print("Select duck index (1-" + availableDucks.size() + ") for lane #" + (i + 1) + ": ");
                int inputIndex = scanner.nextInt();
                int duckIndex = inputIndex - 1;
                scanner.nextLine();

                if (duckIndex >= 0 && duckIndex < availableDucks.size()) {
                    Long selectedDuckId = availableDucks.get(duckIndex).getId();
                    eventService.addParticipantToRace(race, selectedDuckId);
                    System.out.println("Rata adaugata pe culoarul " + (i+1));
                } else {
                    System.out.println("Optiune invalida! Te rog alege un numar din lista (ex: 1).");
                    i--;
                }
            }

            eventService.validateRace(race);
            System.out.println("Evenimentul de tip cursa a fost creat si validat cu succes!");

        }
        catch (EventException | exceptions.RaceEventException e){
            System.out.println("Eroare la crearea cursei: " + e.getMessage());
        }
    }

    private void removeEvent(){
        System.out.print("Enter event ID to remove: ");
        Long eventId = Long.parseLong(scanner.nextLine());
        try{
            eventService.removeEvent(eventId);
        }
        catch (EventException e){
            System.out.println("Error: " + e.getMessage());
            return;
        }
        System.out.println("Event removed: " + eventId);
    }

    private void showAllEvents(){
        List<Event> events = eventService.getAllEvents();
        if (events.isEmpty()) {
            System.out.println("No events found.");
        } else {
            for (Event event : events) {
                System.out.println(event.toString());
            }
        }
    }

    private void subscribeToEvent() {
        System.out.println("Enter event ID to subscribe to: ");
        Long eventId= scanner.nextLong();
        scanner.nextLine();
        System.out.print("Enter ID to subscribe: ");
        Long userId = scanner.nextLong();
        scanner.nextLine();
        try{
            eventService.subscribeUserToEvent(eventId, userId);
            System.out.println("Subscribed successfully!");
        }
        catch (EventException e){
            System.out.println(e.getMessage());
        }
    }

    private void unsubscribeFromEvent() {
        System.out.println("Enter event ID to unsubscribe to: ");
        Long eventId = scanner.nextLong();
        scanner.nextLine();
        System.out.print("Enter id to unsubscribe: ");
        Long userId= scanner.nextLong();
        scanner.nextLine();
        try{
            eventService.unsubscribeUserFromEvent(eventId, userId);
            System.out.println("Unsubscribed successfully!");
        }
        catch (EventException e){
            System.out.println(e.getMessage());
        }
    }

    private void notifyEvent() {
        System.out.println("Enter event ID to notify subscribers: ");
        Long eventId = scanner.nextLong();
        scanner.nextLine();
        System.out.print("Notification message: ");
        String message = scanner.nextLine();
        try{
            eventService.notifyEventSubscribers(eventId, message);
            System.out.println("Notification sent!");
        }
        catch (EventException e){
            System.out.println(e.getMessage());
        }
    }

    private void flockManagementRun(){
        boolean running = true;
        while (running) {
            printFlockManagementMenu();
            System.out.print("Alege o optiune: ");
            String option = scanner.nextLine();

            switch (option) {
                case "1" -> addFlyingFlock();
                case "2" -> addSwimmingFlock();
                case "3" -> addFlyingAndSwimmingFlock();
                case "4" -> removeFlock();
                case "5" -> showAllFlocks();
                case "6" -> addDuckToFlock();
                case "0" -> {
                    System.out.println("Iesire");
                    running = false;
                }
                default -> System.out.println("Optiune invalida!");
            }
        }
    }

    private void addFlyingFlock() {
        System.out.print("Enter flock name: ");
        String name = scanner.nextLine();
        try{
            flockService.createFlyingFlock(name);
        }
        catch (FlockException flockException){
            System.out.println("Error: " + flockException.getMessage());
            return;
        }
        System.out.println("Flying Flock created: " + name);
    }

    private void addSwimmingFlock() {
        System.out.print("Enter flock name: ");
        String name = scanner.nextLine();
        try{
            flockService.createSwimmingFlock(name);
        }
        catch (FlockException flockException){
            System.out.println("Error: " + flockException.getMessage());
            return;
        }
        System.out.println("Swimming Flock created: " + name);
    }

    private void addFlyingAndSwimmingFlock() {
        System.out.print("Enter flock name: ");
        String name = scanner.nextLine();
        try{
            flockService.createFlyingAndSwimmingFlock(name);
        }
        catch (FlockException flockException){
            System.out.println("Error: " + flockException.getMessage());
            return;
        }
        System.out.println("FlyingAndSwimming Flock created: " + name);
    }

    private void addDuckToFlock() {
        System.out.print("Enter flock ID: ");
        Long flockId = scanner.nextLong();
        scanner.nextLine();
        System.out.print("Enter duck ID: ");
        Long id = scanner.nextLong();
        scanner.nextLine();
        try{
            flockService.addDuckToFlockById(flockId, id);
        }
        catch (FlockException flockException){
            System.out.println("Error: " + flockException.getMessage());
            return;
        }
        System.out.println("Duck " + id + " added to flock " + flockId);
    }

    private void removeFlock() {
        System.out.print("Enter flock ID to remove: ");
        Long flockId = Long.parseLong(scanner.nextLine());
        try{
            flockService.removeFlockById(flockId);
        }
        catch (FlockException flockException){
            System.out.println("Error: " + flockException.getMessage());
            return;
        }
        System.out.println("Flock removed: " + flockId);
    }

    private void showAllFlocks() {
        List<?> flocks = flockService.getAllFlocks();
        System.out.println("\nAll Flocks:");
        for (Object f : flocks) {
            System.out.println(f.toString());
        }
    }

    private void printMenu() {
        System.out.println("\n=== Meniu principal ===");
        System.out.println("1. Adauga persoana");
        System.out.println("2. Adauga rata");
        System.out.println("3. Sterge utilizator");
        System.out.println("4. Adauga prietenie");
        System.out.println("5. Sterge prietenie");
        System.out.println("6. Afiseaza toate comunitatile");
        System.out.println("7. Afiseaza cea mai mare comunitate");
        System.out.println("8. Afiseaza utilizatori");
        System.out.println("9. Gestionare card");
        System.out.println("10. Gestionare eveniment");
        System.out.println("0. Iesire");
    }

    private void printFlockManagementMenu(){
        System.out.println("\n=== Meniu gestionare card ===");
        System.out.println("1. Adauga card zburator");
        System.out.println("2. Adauga card inotator");
        System.out.println("3. Adauga card zburator si inotator");
        System.out.println("4. Sterge card");
        System.out.println("5. Afiseaza cardurile");
        System.out.println("6. Adauga rata in card");
        System.out.println("0. Inapoi la meniul principal");
    }

    private void addPerson() {
        System.out.print("Introdu username: ");
        String username = scanner.nextLine();
        System.out.print("Introdu nume: ");
        String firstName = scanner.nextLine();
        System.out.print("Introdu prenume: ");
        String lastName = scanner.nextLine();
        System.out.print("Introdu email: ");
        String email = scanner.nextLine();
        System.out.print("Introdu parola: ");
        String password = scanner.nextLine();
        System.out.print("Introdu ziua nasterii: ");
        String birthDate = scanner.nextLine();
        System.out.print("Introdu ocupatia: ");
        String occupation = scanner.nextLine();
        System.out.print("Introdu nivelul de empatie: ");
        int empathyLevel= scanner.nextInt();
        scanner.nextLine();

        try {
            userService.createPerson(username, email, password, firstName, lastName, birthDate, occupation, empathyLevel);
            System.out.println("Utilizator adaugat cu succes!");
        } catch (UserFactoryException | ValidationException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void addDuck() {
        System.out.print("Introdu username: ");
        String username = scanner.nextLine();
        System.out.print("Introdu email: ");
        String email = scanner.nextLine();
        System.out.print("Introdu parola: ");
        String password = scanner.nextLine();
        System.out.print("Introdu tipul de rata (FLYING, SWIMMING, FLYING_AND_SWIMMING): ");
        String input = scanner.nextLine().trim().toUpperCase();
        DuckType duckType = null;
        try {
            duckType = DuckType.valueOf(input);
        } catch (IllegalArgumentException e) {
            System.out.println("Tip invalid! Valorile posibile sunt: FLYING, SWIMMING, FLYING_AND_SWIMMING");
            return;
        }
        System.out.print("Introdu viteza: ");
        double speed = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Introdu rezistenta: ");
        double resistance = scanner.nextDouble();
        scanner.nextLine();
        try {
            userService.createDuck(username, email, password, duckType, speed, resistance);
            System.out.println("Utilizator adaugat cu succes!");
        } catch (UserFactoryException | ValidationException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void removeUser() {
        System.out.print("Introdu username-ul utilizatorului de sters: ");
        String username = scanner.nextLine();

        try {
            userService.removeUser(username);
            System.out.println("Utilizator sters cu succes!");
        } catch (Exception e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void showAllUsers() {
        for (User user : userService.getAllUsers()) {
            System.out.println(user.toString());
        }
    }
    private void addFriendship() {
        System.out.print("Introdu ID-ul primului utilizator: ");
        Long id1 = scanner.nextLong();
        scanner.nextLine();
        System.out.print("Introdu ID-ul celui de-al doilea utilizator: ");
        Long id2 = scanner.nextLong();
        scanner.nextLine();

        try {
            friendshipService.addFriendship(id1, id2);
            System.out.println("Prieteni adaugati cu succes!");
        } catch (Exception e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void removeFriendship() {
        System.out.print("Introdu ID-ul primului utilizator: ");
        Long id1 = scanner.nextLong();
        scanner.nextLine();
        System.out.print("Introdu ID-ul celui de-al doilea utilizator: ");
        Long id2 = scanner.nextLong();
        scanner.nextLine();

        try {
            friendshipService.removeFriendship(id1, id2);
            System.out.println("Prieteni stersi cu succes!");
        } catch (Exception e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void showCommunities() {
        Map<Long, List<User>> communities = friendshipService.getAllCommunities();
        System.out.println("Toate comunitatile:");

        int index = 1;
        for (List<User> community : communities.values()) {
            System.out.println("Comunitatea #" + index++ + ":");
            for (User u : community) {
                System.out.println("   - " + u.getUsername());
            }
        }
    }

    private void showBiggestCommunity() {
        List<User> biggest = friendshipService.getLargestCommunity();
        System.out.println("Cea mai mare comunitate:");

        for (User u : biggest) {
            System.out.println("   - " + u.getUsername());
        }
    }
}
