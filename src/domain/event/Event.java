package domain.event;

import observer.Observer;
import observer.Observable;
import java.util.ArrayList;
import java.util.List;

public class Event implements Observable {
    protected Long id;
    protected String name;
    protected String description;
    protected List<Observer> subscribers;

    public Event(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.subscribers = new ArrayList<>();
    }

    @Override
    public void subscribe(Observer observer) {
        // Acum contains va functiona corect datorita lui equals din ObserverUser
        if (!subscribers.contains(observer)) {
            subscribers.add(observer);
        }
    }

    @Override
    public void unsubscribe(Observer observer) {
        subscribers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (Observer observer : subscribers) {
            observer.update(name, message);
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<Observer> getSubscribers() { return subscribers; }

    @Override
    public String toString() {
        return name;
    }
}