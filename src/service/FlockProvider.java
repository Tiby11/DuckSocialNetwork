package service;

import domain.flock.Flock;
import domain.user.Duck;
import repository.Page;     // Import nou
import repository.Pageable; // Import nou
import java.util.List;

public interface FlockProvider {
    List<Flock<? extends Duck>> getAllFlocks();
    Page<Flock<? extends Duck>> getAllFlocks(Pageable pageable);
}