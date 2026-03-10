package agency.persistence;

public interface IRepository<ID, T> {
    void add(T elem);
    void update(ID id, T elem);
    void delete(ID id);
    T findById(ID id);
    Iterable<T> findAll();
}