package domain.user;

import observer.Observer;
import java.util.Objects;

public class ObserverUser implements Observer {
    private User user;

    public ObserverUser(User user){
        this.user = user;
    }

    @Override
    public void update(String eventName, String message){
        System.out.println("[Notification for " + user.getUsername() + "] Event " + eventName + ": " + message);
    }

    public User getUser(){
        return user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ObserverUser that = (ObserverUser) o;
        return Objects.equals(user.getId(), that.user.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(user.getId());
    }
}