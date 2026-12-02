package inmobiliaria.contabilidad.service;

import inmobiliaria.contabilidad.dao.MovimientoCajaDAO;
import inmobiliaria.contabilidad.dto.MovimientoCajaDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;

public final class MovimientoCajaServiceTest {
    public static void main(String[] args) throws Exception {
        registersIncomeWithDecimalAndDate();
        reversesExpenseWithoutDeletingOriginal();
        rejectsSecondReversalWithRollback();
        rejectsInvalidInputBeforeConnection();
        System.out.println("MovimientoCajaServiceTest: OK");
    }

    private static void registersIncomeWithDecimalAndDate() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        int id = service(dao, connection).registrarAporte("Capital inicial", "Responsable",
                new BigDecimal("10.126"), LocalDate.of(2026, 11, 30), 3);
        assertEquals(71, id, "id");
        assertEquals("Aporte - Capital inicial", dao.inserted.getDescripcion(), "descripcion");
        assertEquals("Ingreso", dao.inserted.getTipo(), "tipo");
        assertEquals(new BigDecimal("10.13"), dao.inserted.getMonto(), "redondeo");
        assertEquals(LocalDate.of(2026, 11, 30), dao.inserted.getFecha(), "fecha");
        assertTrue(connection.committed, "commit");
    }

    private static void reversesExpenseWithoutDeletingOriginal() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        dao.original = new MovimientoCajaDTO(8, "Egreso - Reparacion", "Egreso", "Juan",
                new BigDecimal("25.00"), LocalDate.of(2026, 11, 29), 2);
        service(dao, connection).anular(8, 4);
        assertEquals("Ingreso", dao.inserted.getTipo(), "tipo opuesto");
        assertEquals(new BigDecimal("25.00"), dao.inserted.getMonto(), "mismo monto");
        assertEquals(LocalDate.of(2026, 11, 29), dao.inserted.getFecha(), "misma fecha");
        assertTrue(dao.inserted.getDescripcion().startsWith("Anulacion movimiento #8 - "),
                "referencia original");
        assertTrue(connection.committed, "commit anulacion");
    }

    private static void rejectsSecondReversalWithRollback() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy();
        dao.reversed = true;
        try {
            service(dao, connection).anular(8, 4);
            throw new AssertionError("Se esperaba rechazo de doble anulacion");
        } catch (MovimientoCajaException expected) {
            assertTrue(connection.rolledBack, "rollback");
            assertTrue(dao.inserted == null, "sin segundo contramovimiento");
        }
    }

    private static void rejectsInvalidInputBeforeConnection() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        try {
            service(new DaoSpy(), connection).registrarEgreso("", "Responsable",
                    BigDecimal.ONE, LocalDate.now(), 1);
            throw new AssertionError("Se esperaba validacion");
        } catch (MovimientoCajaException expected) {
            assertFalse(connection.requested, "validacion previa");
        }
    }

    private static MovimientoCajaService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { spy.requested = true; return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new MovimientoCajaService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoSpy implements MovimientoCajaDAO {
        MovimientoCajaDTO inserted;
        MovimientoCajaDTO original = new MovimientoCajaDTO(8, "Aporte - Capital", "Ingreso",
                "Ana", new BigDecimal("30.00"), LocalDate.of(2026, 11, 30), 2);
        boolean reversed;
        @Override public int insert(Connection c, MovimientoCajaDTO movement) {
            inserted = movement;
            return 71;
        }
        @Override public MovimientoCajaDTO lockById(Connection c, int id) { return original; }
        @Override public boolean hasReversal(Connection c, int id) { return reversed; }
    }

    private static final class ConnectionSpy implements InvocationHandler {
        boolean autoCommit = true, requested, committed, rolledBack;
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

    private static void assertTrue(boolean value, String message) { if (!value) throw new AssertionError(message); }
    private static void assertFalse(boolean value, String message) { assertTrue(!value, message); }
    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
    }
}
