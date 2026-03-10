package mpp2025.Repository;

public interface Repository<ID, T> {
    void add(T elem);
    void update(ID id, T elem);
    void delete(ID id);
    T findById(ID id);
    Iterable<T> findAll();
}
