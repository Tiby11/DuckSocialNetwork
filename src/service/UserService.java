package service;

import domain.ProfilePage;
import domain.flock.Flock;
import domain.friendship.Friendship;
import domain.user.*;
import exceptions.UserException;
import factory.UserFactory;
import repository.*;
import validator.UserValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class UserService implements UserProvider {
    private UserDbRepository repo;
    private FriendshipDbRepository friendshipRepo; // Asigură-te că îl setezi din Main!
    private UserValidator validator;
    private FlockProvider flockProvider;
    private FriendshipProvider friendshipProvider;

    public UserService(UserDbRepository repo, UserValidator validator){
        this.repo = repo;
        this.validator = validator;
    }

    // Setter necesar pentru a injecta repository-ul de prietenii din GuiMain/Main
    public void setFriendshipRepo(FriendshipDbRepository friendshipRepo) {
        this.friendshipRepo = friendshipRepo;
    }

    public void setFlockProvider(FlockProvider flockProvider) {
        this.flockProvider = flockProvider;
    }

    public void setFriendshipProvider(FriendshipProvider friendshipProvider) {
        this.friendshipProvider = friendshipProvider;
    }

    private String hashPassword(String password) {
        StringBuilder sb = new StringBuilder();
        for (char c : password.toCharArray()) {
            sb.append((char) (c + 1));
        }
        return sb.toString();
    }

    public ProfilePage getProfilePage(Long userId) {
        User user = repo.getEntityById(userId);

        List<Friendship> allFriendships = friendshipRepo.getAllEntities();

        List<User> friends = allFriendships.stream()
                .filter(f -> f.getUser1().getId().equals(userId) || f.getUser2().getId().equals(userId))
                .map(f -> {
                    if (f.getUser1().getId().equals(userId)) {
                        return f.getUser2();
                    } else {
                        return f.getUser1();
                    }
                })
                .collect(Collectors.toList());

        List<String> activities = Collections.singletonList("Account created successfully.");

        return new ProfilePage(user, friends, activities);
    }

    public User login(String username, String password) {
        User user = repo.getUserByUsername(username);
        if (user == null) return null;
        String inputEncrypted = hashPassword(password);
        if (user.getPassword().equals(inputEncrypted)) {
            return user;
        }
        return null;
    }

    public void createPerson(String username, String email, String password,
                             String firstName, String lastName, String birthDate,
                             String occupation, int empathyLevel) {
        Long id = repo.getNextId();
        String encryptedPass = hashPassword(password);
        User user = UserFactory.createUser("PERSON", id, username, email, encryptedPass,
                firstName, lastName, birthDate, occupation, empathyLevel);
        validator.validate(user);
        repo.addEntity(user);
    }

    public void createDuck(String username, String email, String password,
                           DuckType duckType, double speed, double resistance) {
        Long id = repo.getNextId();
        String encryptedPass = hashPassword(password);
        User user = UserFactory.createUser("DUCK", id, username, email, encryptedPass,
                duckType, speed, resistance);
        validator.validate(user);
        repo.addEntity(user);
    }

    public void removeUser(String username){
        User user = repo.getAllEntities().stream().filter(u -> Objects.equals(u.getUsername(), username))
                .findFirst().orElse(null);
        if(user == null) throw new UserException("User does not exist!");

        if(user instanceof Duck && flockProvider != null){
            for(Flock<? extends Duck> flock : flockProvider.getAllFlocks()){
                flock.removeMember((Duck)user);
            }
        }
        if (friendshipProvider != null) {
            for(Friendship friendship : friendshipProvider.getAllFriendships()){
                if(friendship.getUser1().equals(user) || friendship.getUser2().equals(user)){
                    friendshipProvider.removeUsersFriendships(user.getId());
                }
            }
        }
        repo.removeEntityById(user.getId());
    }

    @Override public User getUserById(Long id){
        return repo.getEntityById(id);
    }
    @Override public List<User> getAllUsers() {
        return repo.getAllEntities();
    }
    @Override public Page<User> getAllUsers(Pageable pageable) {
        return repo.findAll(pageable);
    }

    @Override public List<Person> getAllPersons(){
        List<Person> persons = new ArrayList<>();
        for(User user : repo.getAllEntities()) if(user instanceof Person) persons.add((Person) user);
        return persons;
    }
    @Override public List<Duck> getAllDucks(){
        List<Duck> ducks = new ArrayList<>();
        for(User user : repo.getAllEntities()) if(user instanceof Duck) ducks.add((Duck) user);
        return ducks;
    }
    public List<Duck> getAllFlyingDucks(){
        return getDucksByType(DuckType.FLYING);
    }
    public List<Duck> getAllSwimmingDucks(){
        return getDucksByType(DuckType.SWIMMING);
    }
    public List<Duck> getAllFlyingAndSwimmingDucks(){
        return getDucksByType(DuckType.FLYING_AND_SWIMMING);
    }

    private List<Duck> getDucksByType(DuckType type) {
        return repo.getAllEntities().stream()
                .filter(user -> user instanceof Duck duck && duck.getType() == type)
                .map(user -> (Duck) user).toList();
    }

    public Page<Person> getAllPersonsPaged(Pageable pageable) {
        Page<User> page = repo.findAllFiltered(pageable, "PERSON");
        List<Person> persons = page.getElements().stream()
                .filter(u -> u instanceof Person)
                .map(u -> (Person) u)
                .toList();
        return new Page<>(persons, page.getTotalElementCount());
    }

    public Page<Duck> getAllDucksPaged(Pageable pageable) {
        Page<User> page = repo.findAllFiltered(pageable, "DUCK");
        List<Duck> ducks = page.getElements().stream()
                .filter(u -> u instanceof Duck)
                .map(u -> (Duck) u)
                .toList();
        return new Page<>(ducks, page.getTotalElementCount());
    }
}