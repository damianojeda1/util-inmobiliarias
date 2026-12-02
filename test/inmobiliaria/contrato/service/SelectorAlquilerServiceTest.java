package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.SelectorAlquilerDAO;
import inmobiliaria.contrato.dto.AlquilerSeleccionDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.Collections;
import java.util.List;

public final class SelectorAlquilerServiceTest {
    public static void main(String[] args) throws Exception {
        delegatesCurrentSearch();
        delegatesLiquidationSearch();
        rejectsLongSearchBeforeConnecting();
        System.out.println("SelectorAlquilerServiceTest: OK");
    }

    private static void delegatesCurrentSearch() throws Exception {
        DaoSpy dao = new DaoSpy();
        ConnectionSpy connection = new ConnectionSpy();
        service(dao, connection).listar("  Ana  ", false);
        eq("Ana", dao.search, "busqueda vigente");
        eq("current", dao.method, "metodo vigente");
        ok(connection.commit, "commit vigente");
    }

    private static void delegatesLiquidationSearch() throws Exception {
        DaoSpy dao = new DaoSpy();
        ConnectionSpy connection = new ConnectionSpy();
        service(dao, connection).listar(" Calle ", true);
        eq("Calle", dao.search, "busqueda liquidacion");
        eq("liquidation", dao.method, "metodo liquidacion");
    }

    private static void rejectsLongSearchBeforeConnecting() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 101; i++) text.append('a');
        try {
            service(new DaoSpy(), connection).listar(text.toString(), false);
            throw new AssertionError("Debia rechazar busqueda larga");
        } catch (ContratoAlquilerException expected) {
            ok(!connection.requested, "sin conexion para entrada invalida");
        }
    }

    private static SelectorAlquilerService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() {
                spy.requested = true;
                return spy.proxy();
            }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new SelectorAlquilerService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoSpy implements SelectorAlquilerDAO {
        private String search;
        private String method;
        @Override public List<AlquilerSeleccionDTO> findCurrent(Connection c, String value) {
            search = value; method = "current"; return Collections.emptyList();
        }
        @Override public List<AlquilerSeleccionDTO> findWithPendingReceipts(
                Connection c, String value) {
            search = value; method = "liquidation"; return Collections.emptyList();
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
