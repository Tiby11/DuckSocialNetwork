package domain.flock;

import domain.user.Duck;
import domain.user.Flyer;
import domain.user.FlyingDuck;

public class FlyingFlock extends Flock<FlyingDuck> {
    public FlyingFlock(Long flockId, String flockName) {
        super(flockId, flockName);
    }

    @Override
    public boolean canAcceptDuck(Duck duck){
        return duck instanceof FlyingDuck;
    }

    @Override
    public String toString() {
        return "FlyingFlock" + super.toString();
    }
}
