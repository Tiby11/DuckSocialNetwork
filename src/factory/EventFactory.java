package factory;

import domain.event.Event;
import domain.event.RaceEvent;

public class EventFactory {
    public static Event createEvent(Long id, String name, String description){
        return new Event(id, name, description);
    }

    public static RaceEvent createRaceEvent(Long id, String name, String description, int numberOfLanes){
        return new RaceEvent(id, name, description, numberOfLanes);
    }
}
