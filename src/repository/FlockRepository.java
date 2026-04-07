package repository;

import domain.flock.Flock;
import domain.flock.FlyingAndSwimmingFlock;
import domain.flock.FlyingFlock;
import domain.flock.SwimmingFlock;
import domain.user.Duck;
import domain.user.User;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlockRepository {
    private Map<Long, Flock<? extends Duck>> flocks;
    private Long flockIdCounter;

    public FlockRepository(){
        this.flocks = new HashMap<>();
        this.flockIdCounter = 1L;
    }


    public List<Flock<? extends Duck>> getAllFlocks() {
        return new ArrayList<>(flocks.values());
    }

    public Flock<? extends Duck> getFlockById(Long flockId){
        return flocks.get(flockId);
    }

    public void addFlock(Flock<? extends Duck> flock){
        flocks.put(flockIdCounter, flock);
        flockIdCounter++;
    }

    public void removeFlockById(Long flockId){
        flocks.remove(flockId);
    }
}
