package inmobiliaria.infraestructura.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

public interface TransactionalWork<T> {
    T execute(Connection connection) throws SQLException;
}
