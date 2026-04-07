package domain.flock;

import domain.user.Duck;
import exceptions.FlockException;

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;

public abstract class Flock<T extends Duck> {
    private Long flockId;
    private List<Duck> members;
    private String flockName;

    public Flock(Long flockId, String flockName) {
        this.flockId = flockId;
        this.members = new ArrayList<>();
        this.flockName = flockName;
    }

    public abstract boolean canAcceptDuck(Duck duck);

    public Long getFlockId() {
        return flockId;
    }

    public void addMember(Duck duck){
        if(!canAcceptDuck(duck)){
            throw new FlockException("Invalide duck!");
        }
        this.members.add(duck);
    }

    public void removeMember(Duck duck) {
        if (this.members.contains(duck)){
            this.members.remove(duck);
        }
    }


    public List<Duck> getMembers() {
        return members;
    }

    public String getFlockName() {
        return flockName;
    }

    public SimpleEntry<Double, Double> getAveragePerformance(){
        double totalResistance = 0;
        double totalSpeed = 0;
        double numberOfDucks = 0;
        for(Duck duck : members){
            totalResistance += duck.getResistance();
            totalSpeed += duck.getSpeed();
            numberOfDucks++;
        }
        return new SimpleEntry<>(totalResistance/numberOfDucks, totalSpeed/numberOfDucks);
    }

    @Override
    public String toString() {
        return "{" +
                "flockId=" + flockId +
                ", members=" + members +
                ", flockName='" + flockName + '\'' +
                '}';
    }
}
