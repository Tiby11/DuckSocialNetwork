package domain.event;

import domain.user.Duck;
import domain.user.DuckType;
import exceptions.RaceEventException;
import java.util.ArrayList;
import java.util.List;

public class RaceEvent extends Event {
    private List<Duck> participants;
    private int numberOfLanes = 0;

    public RaceEvent(Long id, String name, String description, int numberOfLanes) {
        super(id, name, description);
        this.participants = new ArrayList<>();
        this.numberOfLanes = numberOfLanes;
    }

    public void addParticipant(Duck duck) {
        if (duck.getType() == DuckType.SWIMMING || duck.getType() == DuckType.FLYING_AND_SWIMMING) {
            if(participants.stream().noneMatch(p -> p.getId().equals(duck.getId()))){
                participants.add(duck);
            }
        } else {
            throw new RaceEventException("Aceasta rata nu poate inota (Tip incorect)!");
        }
    }

    public void validateRace() {
        if (participants.isEmpty()) {
            throw new RaceEventException("Nu sunt inscrisi participanti!");
        }
        if (numberOfLanes == 0) {
            throw new RaceEventException("Numarul de culoare este 0!");
        }
        if (participants.size() != numberOfLanes) {
            throw new RaceEventException("Ai nevoie de exact " + numberOfLanes + " rate pentru a incepe! (Ai inscris: " + participants.size() + ")");
        }
    }

    public List<Duck> getParticipants() { return participants; }
    public int getNumberOfLanes(){ return numberOfLanes; }
}