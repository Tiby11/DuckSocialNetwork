package repository;

import java.util.List;

public interface Repository<ID, E> {
    void addEntity(E entity);
    void removeEntityById(ID id);
    E getEntityById(ID id);
    List<E> getAllEntities();
}