package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ReciboGeneralDAO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboGeneralDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ReciboGeneralServiceTest {
    public static void main(String[] args) throws Exception {
        emitsHeaderAndPaymentsAtomically();
        rollsBackHeaderWhenPaymentFails();
        rejectsUnbalancedPaymentsBeforeTransaction();
        System.out.println("ReciboGeneralServiceTest: OK");
    }

    private static void emitsHeaderAndPaymentsAtomically() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false);
        int id = service(dao, connection).emitir(valid());
        assertEquals(93, id, "id");
        assertEquals(Arrays.asList("lock", "exists", "header", "payment:Efectivo",
                "payment:Cheque"), dao.calls, "orden");
        assertTrue(connection.committed, "commit");
    }

    private static void rollsBackHeaderWhenPaymentFails() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(true);
        try {
            service(dao, connection).emitir(valid());
            throw new AssertionError("Se esperaba fallo de pago");
        } catch (FacturacionException expected) {
            assertTrue(connection.rolledBack, "rollback");
            assertFalse(connection.committed, "sin commit parcial");
        }
    }

    private static void rejectsUnbalancedPaymentsBeforeTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        ReciboGeneralDTO invalid = new ReciboGeneralDTO(9, LocalDate.of(2026, 1, 1),
                new BigDecimal("100.00"), 1, 2, "concepto",
                Arrays.asList(new PagoComprobanteDTO("Efectivo", new BigDecimal("99.00"))));
        try {
            service(new DaoSpy(false), connection).emitir(invalid);
            throw new AssertionError("Se esperaba rechazo");
        } catch (FacturacionException expected) {
            assertFalse(connection.requested, "validacion previa");
        }
    }

    private static ReciboGeneralDTO valid() {
        return new ReciboGeneralDTO(9, LocalDate.of(2026, 1, 1), new BigDecimal("100.00"),
                1, 2, "concepto", Arrays.asList(
                        new PagoComprobanteDTO("Efectivo", new BigDecimal("60.00")),
                        new PagoComprobanteDTO("Cheque", new BigDecimal("40.00"))));
    }

    private static ReciboGeneralService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { spy.requested = true; return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new ReciboGeneralService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoSpy implements ReciboGeneralDAO {
        final boolean failPayment;
        final List<String> calls = new ArrayList<String>();
        DaoSpy(boolean failPayment) { this.failPayment = failPayment; }
        @Override public void lockForIssue(Connection c) { calls.add("lock"); }
        @Override public boolean existsNumber(Connection c, int n) { calls.add("exists"); return false; }
        @Override public int insertReceipt(Connection c, ReciboGeneralDTO r) { calls.add("header"); return 93; }
        @Override public void insertPayment(Connection c, int id, LocalDate date,
                PagoComprobanteDTO payment) throws SQLException {
            calls.add("payment:" + payment.getTipo());
            if (failPayment) throw new SQLException("fallo simulado");
        }
    }

    private static final class ConnectionSpy implements InvocationHandler {
        boolean autoCommit = true;
        boolean requested;
        boolean committed;
        boolean rolledBack;
        Connection proxy() {
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, this);
        }
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("getAutoCommit".equals(name)) return autoCommit;
            if ("setAutoCommit".equals(name)) { autoCommit = ((Boolean) args[0]).booleanValue(); return null; }
            if ("commit".equals(name)) { committed = true; return null; }
            if ("rollback".equals(name)) { rolledBack = true; return null; }
            if ("isClosed".equals(name)) return false;
            if ("close".equals(name)) return null;
            if ("toString".equals(name)) return "ConnectionSpy";
            throw new UnsupportedOperationException(name);
        }
    }

    private static void assertTrue(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    private static void assertFalse(boolean value, String message) { assertTrue(!value, message); }
    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
        }
    }
}
