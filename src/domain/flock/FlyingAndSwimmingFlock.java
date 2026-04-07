package domain.flock;

import domain.user.Duck;
import domain.user.Flyer;
import domain.user.FlyingAndSwimmingDuck;
import domain.user.Swimmer;

public class FlyingAndSwimmingFlock extends Flock<FlyingAndSwimmingDuck>{
    public FlyingAndSwimmingFlock(Long flockId, String flockName) {
        super(flockId, flockName);
    }

    @Override
    public boolean canAcceptDuck(Duck duck){
        return duck instanceof FlyingAndSwimmingDuck;
    }

    @Override
    public String toString() {
        return "FlyingAndSwimmingFlock" + super.toString();
    }
}
