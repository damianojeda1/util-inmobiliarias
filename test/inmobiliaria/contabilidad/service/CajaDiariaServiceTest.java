package inmobiliaria.contabilidad.service;

import inmobiliaria.contabilidad.dao.CajaDiariaDAO;
import inmobiliaria.contabilidad.dto.LineaAdministracionDTO;
import inmobiliaria.contabilidad.dto.LineaCajaDTO;
import inmobiliaria.contabilidad.dto.ResumenCajaDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public final class CajaDiariaServiceTest {
    public static void main(String[] args) throws Exception {
        classifiesAndTotalsWithBigDecimal();
        rejectsMissingDateBeforeConnection();
        System.out.println("CajaDiariaServiceTest: OK");
    }

    private static void classifiesAndTotalsWithBigDecimal() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoStub dao = new DaoStub();
        ResumenCajaDTO result = service(dao, connection).consultar(LocalDate.of(2026, 11, 30));
        assertEquals(2, result.getIngresos().size(), "ingresos");
        assertEquals(1, result.getEgresos().size(), "egresos");
        assertEquals(new BigDecimal("130.25"), result.getTotalIngresos(), "total ingresos");
        assertEquals(new BigDecimal("30.10"), result.getTotalEgresos(), "total egresos");
        assertEquals(new BigDecimal("100.15"), result.getTotalCaja(), "total caja");
        assertEquals(new BigDecimal("12.50"), result.getTotalAdministracion(), "administracion");
        assertTrue(connection.committed, "lectura consistente confirmada");
    }

    private static void rejectsMissingDateBeforeConnection() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        try {
            service(new DaoStub(), connection).consultar(null);
            throw new AssertionError("Se esperaba fecha obligatoria");
        } catch (CajaDiariaException expected) {
            assertFalse(connection.requested, "sin conexion");
        }
    }

    private static CajaDiariaService service(DaoStub dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { spy.requested = true; return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new CajaDiariaService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoStub implements CajaDiariaDAO {
        @Override public List<LineaCajaDTO> findLines(Connection c, LocalDate date) {
            return Arrays.asList(
                    new LineaCajaDTO(1, "Aporte", "Ingreso", new BigDecimal("30.25"), "Ana"),
                    new LineaCajaDTO(0, "Recibo", "Pago", new BigDecimal("100.00"), "Luis"),
                    new LineaCajaDTO(0, "Liquidacion", "Egreso", new BigDecimal("30.10"), "Luis"));
        }
        @Override public List<LineaAdministracionDTO> findAdministrationLines(Connection c,
                LocalDate date) {
            return Arrays.asList(new LineaAdministracionDTO(4, "Cliente",
                    new BigDecimal("12.50")));
        }
    }

    private static final class ConnectionSpy implements InvocationHandler {
        boolean autoCommit = true, requested, committed;
        Connection proxy() { return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[]{Connection.class}, this); }
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("getAutoCommit".equals(name)) return autoCommit;
            if ("setAutoCommit".equals(name)) { autoCommit = ((Boolean) args[0]).booleanValue(); return null; }
            if ("commit".equals(name)) { committed = true; return null; }
            if ("rollback".equals(name) || "close".equals(name)) return null;
            if ("isClosed".equals(name)) return false;
            throw new UnsupportedOperationException(name);
        }
    }

    private static void assertTrue(boolean value, String message) { if (!value) throw new AssertionError(message); }
    private static void assertFalse(boolean value, String message) { assertTrue(!value, message); }
    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
    }
}
