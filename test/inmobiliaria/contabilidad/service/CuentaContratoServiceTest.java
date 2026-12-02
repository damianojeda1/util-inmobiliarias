package inmobiliaria.contabilidad.service;

import inmobiliaria.contabilidad.dao.CuentaContratoDAO;
import inmobiliaria.contabilidad.dto.CabeceraCuentaContratoDTO;
import inmobiliaria.contabilidad.dto.CuentaContratoDTO;
import inmobiliaria.contabilidad.dto.MovimientoContratoDTO;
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

public final class CuentaContratoServiceTest {
    public static void main(String[] args) throws Exception {
        returnsHeaderAndMovementsInOneTransaction();
        rejectsInvalidRangeBeforeConnection();
        rejectsMissingContractWithRollback();
        System.out.println("CuentaContratoServiceTest: OK");
    }

    private static void returnsHeaderAndMovementsInOneTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoStub dao = new DaoStub();
        CuentaContratoDTO result = service(dao, connection).consultar(14,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1));
        assertEquals("Casa", result.getCabecera().getTipoInmueble(), "cabecera");
        assertEquals(2, result.getMovimientos().size(), "movimientos");
        assertEquals(LocalDate.of(2026, 1, 1), dao.from, "desde");
        assertEquals(LocalDate.of(2026, 2, 1), dao.to, "hasta");
        assertTrue(connection.committed, "commit lectura");
    }

    private static void rejectsInvalidRangeBeforeConnection() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        try {
            service(new DaoStub(), connection).consultar(14,
                    LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1));
            throw new AssertionError("Se esperaba rango invalido");
        } catch (CuentaContratoException expected) {
            assertFalse(connection.requested, "sin conexion");
        }
    }

    private static void rejectsMissingContractWithRollback() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoStub dao = new DaoStub();
        dao.header = null;
        try {
            service(dao, connection).consultar(14, null, null);
            throw new AssertionError("Se esperaba contrato inexistente");
        } catch (CuentaContratoException expected) {
            assertTrue(connection.rolledBack, "rollback");
        }
    }

    private static CuentaContratoService service(DaoStub dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { spy.requested = true; return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new CuentaContratoService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoStub implements CuentaContratoDAO {
        CabeceraCuentaContratoDTO header = new CabeceraCuentaContratoDTO("Casa", "Calle 1",
                "Propietario", "DNI", "1", "2", "Inquilino", "3");
        LocalDate from, to;
        @Override public CabeceraCuentaContratoDTO findHeader(Connection c, int number) {
            return header;
        }
        @Override public List<MovimientoContratoDTO> findMovements(Connection c, int number,
                LocalDate from, LocalDate to) {
            this.from = from;
            this.to = to;
            return Arrays.asList(
                    new MovimientoContratoDTO(1, "Recibo de Alquiler",
                            LocalDate.of(2026, 1, 1), "Alquiler", new BigDecimal("100.00")),
                    new MovimientoContratoDTO(2, "Liquidacion",
                            LocalDate.of(2026, 2, 1), "Pago", new BigDecimal("-10.00")));
        }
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
