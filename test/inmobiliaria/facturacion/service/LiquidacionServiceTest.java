package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.LiquidacionDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.LiquidacionDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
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
import java.util.Collections;
import java.util.List;

public final class LiquidacionServiceTest {
    public static void main(String[] args) throws Exception {
        emitsAndAssociatesAtomically();
        rejectsUnavailableSourceBeforeInsert();
        rollsBackAssociationWhenDetailFails();
        rejectsUnbalancedLiquidationBeforeTransaction();
        System.out.println("LiquidacionServiceTest: OK");
    }

    private static void emitsAndAssociatesAtomically() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(true, false);
        int id = service(dao, connection).emitir(valid());
        assertEquals(92, id, "id");
        assertEquals(Arrays.asList("lockIssue", "exists", "source", "header", "associate",
                "item:Alquiler", "item:Administracion", "payment:Efectivo"), dao.calls, "orden");
        assertTrue(connection.committed, "commit");
    }

    private static void rejectsUnavailableSourceBeforeInsert() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false, false);
        try {
            service(dao, connection).emitir(valid());
            throw new AssertionError("Se esperaba origen no disponible");
        } catch (FacturacionException expected) {
            assertTrue(connection.rolledBack, "rollback");
            assertFalse(dao.calls.contains("header"), "sin liquidacion huerfana");
        }
    }

    private static void rollsBackAssociationWhenDetailFails() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(true, true);
        try {
            service(dao, connection).emitir(valid());
            throw new AssertionError("Se esperaba fallo de detalle");
        } catch (FacturacionException expected) {
            assertTrue(dao.calls.contains("associate"), "asociacion ejecutada en transaccion");
            assertTrue(connection.rolledBack, "asociacion y cabecera revertidas");
            assertFalse(connection.committed, "sin commit parcial");
        }
    }

    private static void rejectsUnbalancedLiquidationBeforeTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        LiquidacionDTO invalid = new LiquidacionDTO(8, LocalDate.of(2026, 1, 2),
                new BigDecimal("91.00"), 7, 3, 20, "",
                valid().getItems(), Collections.singletonList(
                        new PagoComprobanteDTO("Efectivo", new BigDecimal("91.00"))));
        try {
            service(new DaoSpy(true, false), connection).emitir(invalid);
            throw new AssertionError("Se esperaba total invalido");
        } catch (FacturacionException expected) {
            assertFalse(connection.requested, "validacion antes de conexion");
        }
    }

    private static LiquidacionDTO valid() {
        return new LiquidacionDTO(8, LocalDate.of(2026, 1, 2), new BigDecimal("90.00"),
                7, 3, 20, "prueba",
                Arrays.asList(
                        new ItemComprobanteDTO("Alquiler", LocalDate.of(2026, 1, 1),
                                new BigDecimal("100.00")),
                        new ItemComprobanteDTO("Administracion", LocalDate.of(2026, 1, 1),
                                new BigDecimal("-10.00"))),
                Collections.singletonList(
                        new PagoComprobanteDTO("Efectivo", new BigDecimal("90.00"))));
    }

    private static LiquidacionService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { spy.requested = true; return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new LiquidacionService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoSpy implements LiquidacionDAO {
        final boolean sourceAvailable;
        final boolean failItem;
        final List<String> calls = new ArrayList<String>();
        DaoSpy(boolean sourceAvailable, boolean failItem) {
            this.sourceAvailable = sourceAvailable; this.failItem = failItem;
        }
        @Override public void lockForIssue(Connection c) { calls.add("lockIssue"); }
        @Override public boolean existsNumber(Connection c, int n) { calls.add("exists"); return false; }
        @Override public boolean lockAvailableSource(Connection c, int receipt, int contract) {
            calls.add("source"); return sourceAvailable;
        }
        @Override public int insertLiquidation(Connection c, LiquidacionDTO l) {
            calls.add("header"); return 92;
        }
        @Override public void associateSource(Connection c, int receipt, int contract, int liquidation) {
            calls.add("associate");
        }
        @Override public void insertItem(Connection c, int id, ItemComprobanteDTO item)
                throws SQLException {
            calls.add("item:" + item.getDescripcion());
            if (failItem) throw new SQLException("fallo simulado");
        }
        @Override public void insertPayment(Connection c, int id, LocalDate date,
                PagoComprobanteDTO payment) { calls.add("payment:" + payment.getTipo()); }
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
