package repository;

import domain.user.Duck;
import domain.user.DuckType;
import domain.user.Person;
import domain.user.User;
import factory.UserFactory;

import java.io.*;
import java.util.*;

public class UserRepository {
    private Map<Long, User> users;
    private String fileName;

    public UserRepository(String fileName){
        this.users = new HashMap<>();
        this.fileName = fileName;
        this.loadUsersFromCSV();
    }

    public User getById(Long id){
        return users.get(id);
    }

    public void addUser(User user){
        users.put(user.getId(), user);
        this.saveUsersToCSV();
    }

    public void removeUserById(Long userId){
        users.remove(userId);
        this.saveUsersToCSV();
    }

    public User getUserByUsername(String username){
        for(User user : users.values()){
            if (Objects.equals(user.getUsername(), username)){
                return user;
            }
        }
        return null;
    }

    public List<User> getAllUsers(){
        return new ArrayList<>(users.values());
    }

    public void loadUsersFromCSV() {

        try (BufferedReader br = new BufferedReader(new FileReader(this.fileName))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length < 4) continue;

                String type = parts[0].trim();
                Long id = Long.parseLong(parts[1].trim());
                String username = parts[2].trim();
                String email = parts[3].trim();
                String password = parts[4].trim();

                User user = null;

                if (type.equalsIgnoreCase("PERSON") && parts.length >= 9) {
                    String firstName = parts[5].trim();
                    String lastName = parts[6].trim();
                    String birthDate = parts[7].trim();
                    String occupation = parts[8].trim();
                    int empathyLevel = Integer.parseInt(parts[9].trim());

                    user = UserFactory.createUser("PERSON",id, username, email, password,
                            firstName, lastName, birthDate, occupation, empathyLevel);

                } else if (type.equalsIgnoreCase("DUCK") && parts.length >= 7) {
                    DuckType duckType = DuckType.valueOf(parts[4].trim());
                    double speed = Double.parseDouble(parts[5].trim());
                    double resistance = Double.parseDouble(parts[6].trim());

                    user = UserFactory.createUser("DUCK",id, username, email, password,
                            duckType, speed, resistance);
                }

                if (user != null) {
                    users.put(user.getId(), user);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading CSV file: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error parsing CSV data: " + e.getMessage());
        }
    }

    public void saveUsersToCSV() {
        List<User> users = this.getAllUsers();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(this.fileName))) {
            bw.write("type,username,email,password,param1,param2,param3,param4,param5");
            bw.newLine();

            for (User user : users) {
                StringBuilder line = new StringBuilder();

                if (user instanceof Person) {
                    Person person = (Person) user;
                    line.append("PERSON,");
                    line.append(person.getUsername()).append(",");
                    line.append(person.getEmail()).append(",");
                    line.append(person.getPassword()).append(",");
                    line.append(person.getFirstName()).append(",");
                    line.append(person.getLastName()).append(",");
                    line.append(person.getBirthDate()).append(",");
                    line.append(person.getOccupation()).append(",");
                    line.append(person.getEmpathyLevel());

                } else if (user instanceof Duck) {
                    Duck duck = (Duck) user;
                    line.append("DUCK,");
                    line.append(duck.getUsername()).append(",");
                    line.append(duck.getEmail()).append(",");
                    line.append(duck.getPassword()).append(",");
                    line.append(duck.getType().name()).append(",");
                    line.append(duck.getSpeed()).append(",");
                    line.append(duck.getResistance());
                }

                bw.write(line.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving CSV file: " + e.getMessage());
        }
    }
}
