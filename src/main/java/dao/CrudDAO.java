package dao;

import java.sql.SQLException;
import java.util.List;

public interface CrudDAO<E, K> {

    int create(E entity) throws SQLException;

    int update(E entity) throws SQLException;

    List<E> findAll() throws SQLException;

    E findById(K id) throws SQLException;
}
