package factory;

import domain.friendship.Friendship;
import domain.user.User;

public class FriendshipFactory {
    public static Friendship createFriendship(Long id, User user1, User user2){
        return new Friendship(id, user1, user2);
    }
}
