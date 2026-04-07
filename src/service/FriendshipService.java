package service;

import domain.friendship.Friendship;
import domain.user.User;
import exceptions.FriendshipException;
import factory.FriendshipFactory;
import repository.FriendshipDbRepository;
import repository.Page;
import repository.Pageable;

import java.util.*;
import java.util.stream.Collectors;

public class FriendshipService implements FriendshipProvider{
    private FriendshipDbRepository repo;
    private UserProvider userProvider;

    public FriendshipService(FriendshipDbRepository repo, UserProvider userProvider) {
        this.repo = repo;
        this.userProvider = userProvider;
    }

    public void addFriendship(Long id1, Long id2) {
        User user1 = userProvider.getUserById(id1);
        User user2 = userProvider.getUserById(id2);
        if (user1 == null || user2 == null) {
            throw new FriendshipException("User does not exist!");
        }
        Long id = repo.getNextId();
        Friendship friendship = FriendshipFactory.createFriendship(id, user1, user2);
        repo.addEntity(friendship);
    }

    public void removeFriendship(Long id1, Long id2) {
        Friendship friendship = repo.getAllEntities().stream()
                .filter(f -> (f.getUser1().getId().equals(id1) && f.getUser2().getId().equals(id2)) ||
                        (f.getUser1().getId().equals(id2) && f.getUser2().getId().equals(id1)))
                .findFirst()
                .orElse(null);

        if (friendship == null) {
            throw new FriendshipException("Friendship does not exist!");
        }
        repo.removeEntityById(friendship.getId());
    }

    public List<Friendship> getAllFriendships() {
        return repo.getAllEntities();
    }

    @Override
    public Page<Friendship> getAllFriendships(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public List<User> getUserFriends(Long id) {
        List<Friendship> allFriendships = repo.getAllEntities();
        List<User> friends = new ArrayList<>();

        for (Friendship friendship : allFriendships) {
            if (friendship.getUser1().getId().equals(id)) {
                friends.add(friendship.getUser2());
            } else if (friendship.getUser2().getId().equals(id)) {
                friends.add(friendship.getUser1());
            }
        }
        return friends;
    }

    public Map<Long, List<User>> getAllCommunities() {
        Map<Long, List<User>> components = new LinkedHashMap<>();
        long idCounter = 1L;

        Set<Long> visitedIds = new HashSet<>();
        List<User> allUsers = userProvider.getAllUsers();

        for (User user : allUsers) {
            if (!visitedIds.contains(user.getId())) {
                List<User> component = bfs(user, visitedIds);
                components.put(idCounter++, component);
            }
        }
        return components;
    }

    public List<User> getLargestCommunity() {
        Map<Long, List<User>> allComponents = getAllCommunities();
        return allComponents.values().stream()
                .max(Comparator.comparingInt(List::size))
                .orElse(Collections.emptyList());
    }

    private List<User> bfs(User start, Set<Long> visitedIds) {
        List<User> component = new ArrayList<>();
        Queue<User> queue = new LinkedList<>();

        queue.add(start);
        visitedIds.add(start.getId());

        while (!queue.isEmpty()) {
            User current = queue.poll();
            component.add(current);

            for (User friend : this.getUserFriends(current.getId())) {
                if (!visitedIds.contains(friend.getId())) {
                    visitedIds.add(friend.getId());
                    queue.add(friend);
                }
            }
        }
        return component;
    }

    public void removeUsersFriendships(Long id){
        List<Friendship> friendshipsToBeRemoved = repo.getAllEntities().stream()
                .filter(f -> f.getUser1().getId().equals(id) || f.getUser2().getId().equals(id))
                .toList();
        for (Friendship f : friendshipsToBeRemoved){
            repo.removeEntityById(f.getId());
        }
    }
}