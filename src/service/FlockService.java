package service;

import domain.flock.Flock;
import domain.flock.FlyingAndSwimmingFlock;
import domain.flock.FlyingFlock;
import domain.flock.SwimmingFlock;
import domain.user.Duck;
import domain.user.User;
import exceptions.FlockException;
import factory.FlockFactory;
import repository.FlockDbRepository;
import repository.Page;
import repository.Pageable;

import java.util.AbstractMap.SimpleEntry;
import java.util.List;

public class FlockService implements FlockProvider {
    private FlockDbRepository flockRepository;
    private UserProvider userProvider;

    public FlockService(FlockDbRepository flockRepository, UserProvider userProvider){
        this.flockRepository = flockRepository;
        this.userProvider = userProvider;
    }

    public void createFlyingFlock(String flockName){
        Long id = flockRepository.getNextId();
        FlyingFlock flyingFlock = FlockFactory.createFlyingFlock(id, flockName);
        flockRepository.addEntity(flyingFlock);
    }

    public void createSwimmingFlock(String flockName){
        Long id = flockRepository.getNextId();
        SwimmingFlock swimmingFlock = FlockFactory.createSwimmingFlock(id, flockName);
        flockRepository.addEntity(swimmingFlock);
    }

    public void createFlyingAndSwimmingFlock(String flockName){
        Long id = flockRepository.getNextId();
        FlyingAndSwimmingFlock flyingAndSwimmingFlock = FlockFactory.createFlyingAndSwimmingFlock(id, flockName);
        flockRepository.addEntity(flyingAndSwimmingFlock);
    }

    public SimpleEntry<Double, Double> getAveragePerfomanceById(Long flockId){
        Flock<? extends Duck> flock = flockRepository.getEntityById(flockId);
        if (flock == null) {
            throw new FlockException("Flock does not exist!");
        }
        return flock.getAveragePerformance();
    }

    public void addDuckToFlockById(Long flockId, Long duckId){
        User user = userProvider.getUserById(duckId);

        if(!(user instanceof Duck)){
            throw new FlockException("Can't add person to flock!");
        }

        Flock flock = flockRepository.getEntityById(flockId);
        if(flock == null){
            throw new FlockException("Flock does not exist!");
        }

        if (!flock.canAcceptDuck((Duck)user)) {
            throw new FlockException("This flock cannot accept this type of duck!");
        }

        flockRepository.addMemberToFlock(flockId, duckId);
        flock.addMember((Duck) user);
    }

    public void removeFlockById(Long flockId){
        Flock<? extends Duck> flock = flockRepository.getEntityById(flockId);
        if (flock == null) {
            throw new FlockException("Flock does not exist!");
        }
        flockRepository.removeEntityById(flockId);
    }

    public List<Flock<? extends Duck>> getAllFlocks(){
        return flockRepository.getAllEntities();
    }

    @Override
    public Page<Flock<? extends Duck>> getAllFlocks(Pageable pageable) {
        return flockRepository.findAll(pageable);
    }
}