package domain;

import domain.user.User;
import java.util.List;

public class ProfilePage {
    private User user;
    private List<User> friends;
    private List<String> recentActivities;

    public ProfilePage(User user, List<User> friends, List<String> recentActivities) {
        this.user = user;
        this.friends = friends;
        this.recentActivities = recentActivities;
    }

    public User getUser() { return user; }
    public List<User> getFriends() { return friends; }
    public List<String> getRecentActivities() { return recentActivities; }
}