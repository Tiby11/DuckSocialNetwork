package service;

import domain.friendship.FriendRequest;
import domain.user.User;
import observer.MessageObserver;
import repository.FriendRequestDbRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FriendRequestService {
    private FriendRequestDbRepository requestRepo;
    private FriendshipService friendshipService;
    private UserService userService;
    private List<MessageObserver> observers = new ArrayList<>();

    public FriendRequestService(FriendRequestDbRepository requestRepo,
                                FriendshipService friendshipService,
                                UserService userService) {
        this.requestRepo = requestRepo;
        this.friendshipService = friendshipService;
        this.userService = userService;
    }

    public void sendFriendRequest(Long fromId, Long toId) {
        User from = userService.getUserById(fromId);
        User to = userService.getUserById(toId);

        if (from == null || to == null) throw new RuntimeException("Utilizator inexistent!");

        Long id = requestRepo.getNextId();
        FriendRequest request = new FriendRequest(id, from, to, "pending", LocalDateTime.now());
        requestRepo.addEntity(request);

        notifyObservers();
    }

    public void acceptRequest(Long requestId) {
        FriendRequest request = requestRepo.getEntityById(requestId);
        if (request != null && request.getStatus().equals("pending")) {
            requestRepo.updateStatus(requestId, "approved");

            friendshipService.addFriendship(request.getFrom().getId(), request.getTo().getId());

            notifyObservers();
        }
    }

    public void rejectRequest(Long requestId) {
        requestRepo.updateStatus(requestId, "rejected");
        notifyObservers();
    }

    public List<FriendRequest> getPendingRequests(Long userId) {
        return requestRepo.getRequestsForUser(userId);
    }

    public void addObserver(MessageObserver obs) {
        observers.add(obs);
    }

    private void notifyObservers() {
        observers.forEach(MessageObserver::conversationChanged);
    }
}