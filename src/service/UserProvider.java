package service;

import domain.user.Duck;
import domain.user.Person;
import domain.user.User;
import repository.Page;     // Import nou
import repository.Pageable; // Import nou
import java.util.List;

public interface UserProvider {
    User getUserById(Long id);
    List<User> getAllUsers();
    Page<User> getAllUsers(Pageable pageable);
    List<Person> getAllPersons();
    List<Duck> getAllDucks();
    List<Duck> getAllFlyingDucks();
    List<Duck> getAllSwimmingDucks();
    List<Duck> getAllFlyingAndSwimmingDucks();
}