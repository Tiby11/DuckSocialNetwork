package controller;

import domain.user.Duck;
import domain.user.User;
import service.UserService;
import java.util.List;
import java.util.stream.Collectors;

public class DuckController {
    private final UserService userService;

    public DuckController(UserService userService) {
        this.userService = userService;
    }

    public List<Duck> getAllDucks() {
        return userService.getAllUsers().stream()
                .filter(u -> u instanceof Duck)
                .map(u -> (Duck) u)
                .collect(Collectors.toList());
    }

    public List<Duck> getDucksByType(String type) {
        List<Duck> allDucks = getAllDucks();

        if (type == null || type.equals("TOATE")) {
            return allDucks;
        }

        return allDucks.stream()
                .filter(d -> d.getType().toString().equals(type))
                .collect(Collectors.toList());
    }
}