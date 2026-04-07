package repository;

import domain.friendship.Friendship;
import domain.user.User;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FriendshipRepository {
    private Map<Long, Friendship> friendships;
    private Long friendshipIdCounter;
    private String fileName;

    public FriendshipRepository(String fileName, UserDbRepository userRepository){
        this.friendships = new HashMap<>();
        this.friendshipIdCounter = 1L;
        this.fileName = fileName;
        this.loadFromFile(userRepository);
    }

    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Friendship friendship : friendships.values()) {
                writer.write(friendship.getId() + "," + friendship.getUser1().getId() + "," + friendship.getUser2().getId());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error at saving to file:" + e.getMessage());
        }
    }

    public void loadFromFile(UserDbRepository userRepo) {
        friendships.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                long id = Long.parseLong(parts[0]);
                long user1Id = Long.parseLong(parts[1]);
                long user2Id = Long.parseLong(parts[2]);

                User u1 = userRepo.getEntityById(user1Id);
                User u2 = userRepo.getEntityById(user2Id);

                if (u1 != null && u2 != null) {
                    friendships.put(id, new Friendship(id, u1, u2));
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load friendships: " + e.getMessage());
        }
    }

    public void addFriendship(Friendship friendship) {
        friendships.put(friendshipIdCounter, friendship);
        friendshipIdCounter++;
        saveToFile();
    }

    public void removeFriendship(Long friendshipId){
        friendships.remove(friendshipId);
        saveToFile();
    }

    public List<Friendship> getAllFriendships(){
        return new ArrayList<>(friendships.values());
    }
}
