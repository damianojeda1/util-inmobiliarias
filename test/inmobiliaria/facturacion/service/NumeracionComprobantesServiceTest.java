package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.NumeracionComprobantesDAO;
import inmobiliaria.facturacion.dto.NumeracionComprobantesDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;

public final class NumeracionComprobantesServiceTest {
    public static void main(String[] args) throws Exception {
        Dao dao = new Dao();
        ConnectionSpy connection = new ConnectionSpy();
        NumeracionComprobantesService service = new NumeracionComprobantesService(
                dao, new JdbcTransactionManager(new Provider(connection)));
        NumeracionComprobantesDTO result = service.obtenerSiguientes();
        equal(11, result.getReciboAlquiler(), "recibo alquiler");
        equal(22, result.getReciboGeneral(), "recibo general");
        equal(33, result.getLiquidacion(), "liquidación");
        if (!connection.committed) throw new AssertionError("Sin commit");
        System.out.println("NumeracionComprobantesServiceTest: OK");
    }

    private static final class Dao implements NumeracionComprobantesDAO {
        @Override public NumeracionComprobantesDTO findNextNumbers(Connection c) {
            return new NumeracionComprobantesDTO(11, 22, 33);
        }
    }
    private static final class Provider implements ConnectionProvider {
        private final ConnectionSpy spy;
        Provider(ConnectionSpy spy) { this.spy = spy; }
        @Override public Connection getConnection() { return spy.connection(); }
        @Override public boolean closeAfterUse() { return false; }
    }
    private static final class ConnectionSpy implements InvocationHandler {
        boolean autoCommit = true;
        boolean committed;
        Connection connection() { return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(), new Class<?>[]{Connection.class}, this); }
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("getAutoCommit".equals(name)) return autoCommit;
            if ("setAutoCommit".equals(name)) { autoCommit = (Boolean) args[0]; return null; }
            if ("commit".equals(name)) { committed = true; return null; }
            if ("rollback".equals(name) || "close".equals(name)) return null;
            if ("isClosed".equals(name)) return false;
            throw new UnsupportedOperationException(name);
        }
    }
    private static void equal(int expected, int actual, String label) {
        if (expected != actual) throw new AssertionError(label + ": " + actual);
    }
}
