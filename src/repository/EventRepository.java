package repository;

import domain.event.Event;
import domain.event.RaceEvent;
import domain.user.Duck;
import domain.user.User;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventRepository {
    private Map<Long, Event> events;

    public EventRepository() {
        this.events = new HashMap<>();
    }

    public void addEvent(Event event) {
        events.put(event.getId(), event);
    }

    public void removeEventById(Long eventId){
        events.remove(eventId);
    }

    public Event getEventById(Long id) {
        return events.get(id);
    }

    public List<Event> getAllEvents() {
        return new ArrayList<>(events.values());
    }
}
