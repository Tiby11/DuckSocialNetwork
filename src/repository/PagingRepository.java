package repository;


public interface PagingRepository<ID, E> extends Repository<ID, E> {
    Page<E> findAll(Pageable pageable);
}
