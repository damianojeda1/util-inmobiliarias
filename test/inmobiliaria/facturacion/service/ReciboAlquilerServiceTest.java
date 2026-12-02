package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ReciboAlquilerDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboAlquilerDTO;
import inmobiliaria.facturacion.dto.ServicioComprobanteDTO;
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

/** Pruebas unitarias de emision sin base de datos. */
public final class ReciboAlquilerServiceTest {
    public static void main(String[] args) throws Exception {
        emitsHeaderDetailsBalanceAndPeriodInOneTransaction();
        rollsBackWhenAServiceFails();
        rejectsUnbalancedItemsBeforeOpeningTransaction();
        rejectsPaymentsDifferentFromPositiveTotal();
        System.out.println("ReciboAlquilerServiceTest: OK");
    }

    private static void emitsHeaderDetailsBalanceAndPeriodInOneTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false);
        int id = service(dao, connection).emitir(validReceipt());
        assertEquals(91, id, "id generado");
        assertEquals(Arrays.asList("lockIssue", "exists", "lockContract", "header",
                "item:Alquiler", "item:Bonificacion saldo anterior", "payment:Efectivo",
                "service:1", "service:2", "service:3", "balanceAdd:-20.00", "advance"),
                dao.calls, "orden de escritura");
        assertTrue(connection.committed, "commit");
        assertFalse(connection.rolledBack, "sin rollback");
    }

    private static void rollsBackWhenAServiceFails() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(true);
        try {
            service(dao, connection).emitir(validReceipt());
            throw new AssertionError("Se esperaba fallo simulado");
        } catch (FacturacionException expected) {
            assertTrue(connection.rolledBack, "rollback total");
            assertFalse(connection.committed, "sin commit parcial");
            assertFalse(dao.calls.contains("advance"), "no avanza periodo");
        }
    }

    private static void rejectsUnbalancedItemsBeforeOpeningTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        ReciboAlquilerDTO invalid = receipt(new BigDecimal("99.99"),
                Collections.singletonList(new PagoComprobanteDTO("Efectivo", new BigDecimal("99.99"))));
        try {
            service(new DaoSpy(false), connection).emitir(invalid);
            throw new AssertionError("Se esperaba rechazo de items");
        } catch (FacturacionException expected) {
            assertFalse(connection.requested, "validacion previa");
        }
    }

    private static void rejectsPaymentsDifferentFromPositiveTotal() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        ReciboAlquilerDTO invalid = receipt(new BigDecimal("100.00"),
                Collections.singletonList(new PagoComprobanteDTO("Efectivo", new BigDecimal("90.00"))));
        try {
            service(new DaoSpy(false), connection).emitir(invalid);
            throw new AssertionError("Se esperaba rechazo de pagos");
        } catch (FacturacionException expected) {
            assertFalse(connection.requested, "validacion previa");
        }
    }

    private static ReciboAlquilerDTO validReceipt() {
        return receipt(new BigDecimal("100.00"),
                Collections.singletonList(new PagoComprobanteDTO("Efectivo", new BigDecimal("100.00"))));
    }

    private static ReciboAlquilerDTO receipt(BigDecimal total, List<PagoComprobanteDTO> payments) {
        List<ItemComprobanteDTO> items = Arrays.asList(
                new ItemComprobanteDTO("Alquiler", LocalDate.of(2026, 1, 1),
                        new BigDecimal("120.00")),
                new ItemComprobanteDTO("Bonificacion saldo anterior", LocalDate.of(2026, 1, 1),
                        new BigDecimal("-20.00")));
        List<ServicioComprobanteDTO> services = Arrays.asList(
                new ServicioComprobanteDTO(1, 1), new ServicioComprobanteDTO(2, 0),
                new ServicioComprobanteDTO(3, 1));
        return new ReciboAlquilerDTO(500, LocalDate.of(2026, 1, 2), total, 7, 3,
                "prueba", items, payments, services);
    }

    private static ReciboAlquilerService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { spy.requested = true; return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new ReciboAlquilerService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoSpy implements ReciboAlquilerDAO {
        final List<String> calls = new ArrayList<String>();
        final boolean failService;
        DaoSpy(boolean failService) { this.failService = failService; }
        @Override public void lockForIssue(Connection c) { calls.add("lockIssue"); }
        @Override public boolean existsNumber(Connection c, int n) { calls.add("exists"); return false; }
        @Override public void lockContract(Connection c, int id) { calls.add("lockContract"); }
        @Override public int insertReceipt(Connection c, ReciboAlquilerDTO r) { calls.add("header"); return 91; }
        @Override public void insertItem(Connection c, int id, ItemComprobanteDTO i) {
            calls.add("item:" + i.getDescripcion());
        }
        @Override public void insertPayment(Connection c, int id, LocalDate d, PagoComprobanteDTO p) {
            calls.add("payment:" + p.getTipo());
        }
        @Override public void insertService(Connection c, int id, ServicioComprobanteDTO s)
                throws SQLException {
            calls.add("service:" + s.getIdServicio());
            if (failService && s.getIdServicio() == 2) throw new SQLException("fallo simulado");
        }
        @Override public void replaceBalanceForNegativeReceipt(Connection c, int id, BigDecimal b) {
            calls.add("balanceSet:" + b);
        }
        @Override public void addBalanceAdjustment(Connection c, int id, BigDecimal a) {
            calls.add("balanceAdd:" + a);
        }
        @Override public void advanceCollectionPeriod(Connection c, int id) { calls.add("advance"); }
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
