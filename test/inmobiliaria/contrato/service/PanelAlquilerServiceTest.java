package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.PanelAlquilerDAO;
import inmobiliaria.contrato.dto.AlquilerPanelDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public final class PanelAlquilerServiceTest {
    public static void main(String[] args) throws Exception {
        delegatesPendingDate();
        delegatesNullForAllCurrent();
        rejectsNullDateBeforeConnecting();
        System.out.println("PanelAlquilerServiceTest: OK");
    }

    private static void delegatesPendingDate() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        LocalDate date = LocalDate.of(2026, 12, 1);
        service(dao, connection).listarPendientes(date);
        eq(date, dao.before, "fecha pendiente");
        ok(connection.commit, "commit pendientes");
    }

    private static void delegatesNullForAllCurrent() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        service(dao, connection).listarVigentes();
        eq(null, dao.before, "sin limite para vigentes");
        ok(connection.commit, "commit vigentes");
    }

    private static void rejectsNullDateBeforeConnecting() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        try {
            service(new DaoSpy(), connection).listarPendientes(null);
            throw new AssertionError("Debia rechazar fecha nula");
        } catch (ContratoAlquilerException expected) {
            ok(!connection.requested, "sin conexion para fecha invalida");
        }
    }

    private static PanelAlquilerService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() {
                spy.requested = true;
                return spy.proxy();
            }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new PanelAlquilerService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoSpy implements PanelAlquilerDAO {
        private LocalDate before;
        @Override public List<AlquilerPanelDTO> findCurrent(Connection connection, LocalDate value) {
            before = value;
            return Collections.emptyList();
        }
    }

    private static final class ConnectionSpy implements InvocationHandler {
        private boolean autoCommit = true;
        private boolean requested;
        private boolean commit;

        private Connection proxy() {
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[] {Connection.class}, this);
        }

        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if (name.equals("getAutoCommit")) return autoCommit;
            if (name.equals("setAutoCommit")) { autoCommit = (Boolean) args[0]; return null; }
            if (name.equals("commit")) { commit = true; return null; }
            if (name.equals("rollback") || name.equals("close")) return null;
            if (name.equals("isClosed")) return false;
            throw new UnsupportedOperationException(name);
        }
    }

    private static void ok(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void eq(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + ": " + expected + " != " + actual);
        }
    }
}
