import console.Console;
import repository.*;
import service.*;
import validator.UserValidator;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
class Main {
    public static void main(String[] args){
        UserDbRepository userRepository = new UserDbRepository();
        EventDbRepository eventRepository = new EventDbRepository(userRepository);
        FlockDbRepository flockRepository = new FlockDbRepository(userRepository);
        FriendshipDbRepository friendshipRepository = new FriendshipDbRepository(userRepository);
        UserValidator validator = new UserValidator();
        UserService userService = new UserService(userRepository, validator);
        FriendshipService friendshipService = new FriendshipService(friendshipRepository, (UserProvider) userService);
        FlockService flockService = new FlockService(flockRepository, (UserProvider) userService);
        userService.setFlockProvider((FlockProvider) flockService);
        userService.setFriendshipProvider((FriendshipProvider) friendshipService);
        EventService eventService = new EventService(eventRepository, (UserProvider) userService);
        Console console = new Console(userService, friendshipService, flockService, eventService);
        console.run();
    }
}
