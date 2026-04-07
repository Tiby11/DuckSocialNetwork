package domain.flock;

import domain.user.Duck;
import domain.user.Swimmer;
import domain.user.SwimmingDuck;

public class SwimmingFlock extends Flock<SwimmingDuck>{
    public SwimmingFlock(Long flockId, String flockName) {
        super(flockId, flockName);
    }

    @Override
    public boolean canAcceptDuck(Duck duck){
        return duck instanceof SwimmingDuck;
    }

    @Override
    public String toString() {
        return "SwimmingFlock" + super.toString();
    }
}
