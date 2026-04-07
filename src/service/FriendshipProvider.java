package service;

import domain.friendship.Friendship;
import repository.Page;     // Import nou
import repository.Pageable; // Import nou
import java.util.List;

public interface FriendshipProvider {
    List<Friendship> getAllFriendships();
    Page<Friendship> getAllFriendships(Pageable pageable);
    void removeUsersFriendships(Long id);
}