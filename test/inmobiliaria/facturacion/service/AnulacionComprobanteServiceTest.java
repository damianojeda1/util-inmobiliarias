package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.AnulacionComprobanteDAO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class AnulacionComprobanteServiceTest {
    public static void main(String[] args) throws Exception {
        annulsRentalReceiptAtomically();
        rejectsLinkedRentalReceiptAndRollsBack();
        annulsLiquidationAndUnlinksSource();
        rollsBackLiquidationWithAmbiguousSources();
        annulsGeneralReceipt();
        System.out.println("AnulacionComprobanteServiceTest: OK");
    }

    private static void annulsRentalReceiptAtomically() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        service(dao, connection).anularReciboAlquiler(8);
        assertEquals(Arrays.asList("lockReceipt", "later", "linked", "annulReceipt", "period"),
                dao.calls, "orden recibo");
        assertTrue(connection.committed, "commit recibo");
    }

    private static void rejectsLinkedRentalReceiptAndRollsBack() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        dao.linked = true;
        expectFailure(new Work() { @Override public void run() throws Exception {
            service(dao, connection).anularReciboAlquiler(8);
        }});
        assertTrue(connection.rolledBack, "rollback vinculo");
        assertFalse(dao.calls.contains("annulReceipt"), "sin cambio parcial");
    }

    private static void annulsLiquidationAndUnlinksSource() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        service(dao, connection).anularLiquidacion(9);
        assertEquals(Arrays.asList("lockLiquidation", "countLinks", "unlink", "annulLiquidation"),
                dao.calls, "orden liquidacion");
        assertTrue(connection.committed, "commit liquidacion");
    }

    private static void rollsBackLiquidationWithAmbiguousSources() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        dao.linkCount = 2;
        expectFailure(new Work() { @Override public void run() throws Exception {
            service(dao, connection).anularLiquidacion(9);
        }});
        assertTrue(connection.rolledBack, "rollback relaciones ambiguas");
        assertFalse(dao.calls.contains("unlink"), "sin desvincular ambiguo");
    }

    private static void annulsGeneralReceipt() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        service(dao, connection).anularReciboGeneral(10);
        assertEquals(Arrays.asList("lockGeneral", "annulGeneral"), dao.calls, "orden general");
        assertTrue(connection.committed, "commit general");
    }

    private static AnulacionComprobanteService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new AnulacionComprobanteService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoSpy implements AnulacionComprobanteDAO {
        final List<String> calls = new ArrayList<String>();
        boolean linked;
        int linkCount = 1;
        @Override public int lockApprovedRentalReceipt(Connection c, int id) { calls.add("lockReceipt"); return 31; }
        @Override public boolean hasLaterApprovedRentalReceipt(Connection c, int id, int contract) { calls.add("later"); return false; }
        @Override public boolean hasLiquidationLink(Connection c, int id) { calls.add("linked"); return linked; }
        @Override public void annulRentalReceipt(Connection c, int id) { calls.add("annulReceipt"); }
        @Override public void moveNextCollectionBackOneMonth(Connection c, int id) { calls.add("period"); }
        @Override public boolean lockApprovedLiquidation(Connection c, int id) { calls.add("lockLiquidation"); return true; }
        @Override public int countLinkedRentalReceipts(Connection c, int id) { calls.add("countLinks"); return linkCount; }
        @Override public void unlinkRentalReceipt(Connection c, int id) { calls.add("unlink"); }
        @Override public void annulLiquidation(Connection c, int id) { calls.add("annulLiquidation"); }
        @Override public boolean lockApprovedGeneralReceipt(Connection c, int id) { calls.add("lockGeneral"); return true; }
        @Override public void annulGeneralReceipt(Connection c, int id) { calls.add("annulGeneral"); }
    }

    private static final class ConnectionSpy implements InvocationHandler {
        boolean autoCommit = true, committed, rolledBack;
        Connection proxy() { return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[]{Connection.class}, this); }
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("getAutoCommit".equals(name)) return autoCommit;
            if ("setAutoCommit".equals(name)) { autoCommit = ((Boolean) args[0]).booleanValue(); return null; }
            if ("commit".equals(name)) { committed = true; return null; }
            if ("rollback".equals(name)) { rolledBack = true; return null; }
            if ("isClosed".equals(name)) return false;
            if ("close".equals(name)) return null;
            throw new UnsupportedOperationException(name);
        }
    }

    private interface Work { void run() throws Exception; }
    private static void expectFailure(Work work) throws Exception {
        try { work.run(); throw new AssertionError("Se esperaba rechazo"); }
        catch (FacturacionException expected) { }
    }
    private static void assertTrue(boolean value, String message) { if (!value) throw new AssertionError(message); }
    private static void assertFalse(boolean value, String message) { assertTrue(!value, message); }
    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
    }
}
