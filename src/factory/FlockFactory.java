package factory;

import domain.flock.FlyingAndSwimmingFlock;
import domain.flock.FlyingFlock;
import domain.flock.SwimmingFlock;

public class FlockFactory {
    public static FlyingFlock createFlyingFlock(Long id, String name){
        return new FlyingFlock(id, name);
    }

    public static SwimmingFlock createSwimmingFlock(Long id, String name){
        return new SwimmingFlock(id, name);
    }

    public static FlyingAndSwimmingFlock createFlyingAndSwimmingFlock(Long id, String name){
        return new FlyingAndSwimmingFlock(id, name);
    }
}
