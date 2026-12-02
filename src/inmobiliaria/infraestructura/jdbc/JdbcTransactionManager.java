package inmobiliaria.infraestructura.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

/** Ejecuta un caso de uso completo con commit o rollback. */
public final class JdbcTransactionManager {

    private final ConnectionProvider connectionProvider;

    public JdbcTransactionManager(ConnectionProvider connectionProvider) {
        if (connectionProvider == null) {
            throw new IllegalArgumentException("connectionProvider es obligatorio");
        }
        this.connectionProvider = connectionProvider;
    }

    public <T> T execute(TransactionalWork<T> work) throws SQLException {
        if (work == null) {
            throw new IllegalArgumentException("work es obligatorio");
        }

        Connection connection = connectionProvider.getConnection();
        boolean originalAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            T result = work.execute(connection);
            connection.commit();
            return result;
        } catch (SQLException ex) {
            rollback(connection, ex);
            throw ex;
        } catch (RuntimeException ex) {
            rollback(connection, ex);
            throw ex;
        } finally {
            restoreAutoCommit(connection, originalAutoCommit);
            if (connectionProvider.closeAfterUse()) {
                connection.close();
            }
        }
    }

    private void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

    private void restoreAutoCommit(Connection connection, boolean originalAutoCommit) throws SQLException {
        if (!connection.isClosed() && connection.getAutoCommit() != originalAutoCommit) {
            connection.setAutoCommit(originalAutoCommit);
        }
    }
}
