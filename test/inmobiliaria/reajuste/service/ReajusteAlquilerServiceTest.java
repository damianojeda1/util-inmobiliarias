package inmobiliaria.reajuste.service;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.reajuste.dao.ReajusteAlquilerDAO;
import inmobiliaria.reajuste.dto.EstadoReajusteDTO;
import inmobiliaria.reajuste.dto.PropuestaReajusteDTO;
import inmobiliaria.reajuste.dto.ReajusteConfirmadoDTO;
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

/** Pruebas unitarias del calculo y de la frontera transaccional. */
public final class ReajusteAlquilerServiceTest {
    public static void main(String[] args) throws Exception {
        proposesEffectiveDatesAndDecimalAmounts();
        appliesConfirmedSeriesAtomically();
        rollsBackCompleteSeriesWhenOneInsertFails();
        createsMissingInitialHistoryWithoutRewritingExistingRows();
        System.out.println("ReajusteAlquilerServiceTest: OK");
    }

    private static void proposesEffectiveDatesAndDecimalAmounts() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(stateWithHistory(), -1);
        List<PropuestaReajusteDTO> result = service(dao, connection).proponer(7);
        assertEquals(3, result.size(), "cantidad");
        assertEquals(LocalDate.of(2026, 4, 1), result.get(0).getFechaVigencia(), "vigencia");
        assertEquals(new BigDecimal("110.00"), result.get(0).getImporteSugerido(), "primer importe");
        assertEquals(new BigDecimal("133.10"), result.get(2).getImporteSugerido(), "redondeo acumulado");
        assertTrue(connection.committed, "consulta consistente");
    }

    private static void appliesConfirmedSeriesAtomically() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(stateWithHistory(), -1);
        service(dao, connection).aplicar(7, confirmedSeries());
        assertEquals(Arrays.asList("find:true", "insert:2026-04-01", "insert:2026-07-01",
                "insert:2026-10-01", "update:139.15"), dao.calls, "orden atomico");
        assertTrue(connection.committed, "debe confirmar una vez");
        assertFalse(connection.rolledBack, "no debe revertir");
    }

    private static void rollsBackCompleteSeriesWhenOneInsertFails() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(stateWithHistory(), 2);
        try {
            service(dao, connection).aplicar(7, confirmedSeries());
            throw new AssertionError("Se esperaba un fallo simulado");
        } catch (ReajusteAlquilerException expected) {
            assertTrue(connection.rolledBack, "debe revertir toda la serie");
            assertFalse(connection.committed, "no debe confirmar parcialmente");
            assertFalse(dao.calls.contains("update:139.15"), "no actualiza cabecera tras fallo");
        }
    }

    private static void createsMissingInitialHistoryWithoutRewritingExistingRows() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        EstadoReajusteDTO noHistory = new EstadoReajusteDTO(7, new BigDecimal("100.00"),
                new BigDecimal("10"), 3, LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 1), null, null, null);
        DaoSpy dao = new DaoSpy(noHistory, -1);
        service(dao, connection).aplicar(7, Collections.<ReajusteConfirmadoDTO>emptyList());
        assertEquals(Arrays.asList("find:true", "initial", "update:100.00"), dao.calls,
                "alta historica faltante");
    }

    private static EstadoReajusteDTO stateWithHistory() {
        return new EstadoReajusteDTO(7, new BigDecimal("100.00"), new BigDecimal("10"), 3,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                LocalDate.of(2026, 10, 1), new BigDecimal("100.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 1));
    }

    private static List<ReajusteConfirmadoDTO> confirmedSeries() {
        return Arrays.asList(
                item("2026-04-01", "2026-07-01", "115.00"),
                item("2026-07-01", "2026-10-01", "126.50"),
                item("2026-10-01", "2027-01-01", "139.15"));
    }

    private static ReajusteConfirmadoDTO item(String date, String next, String amount) {
        return new ReajusteConfirmadoDTO(LocalDate.parse(date), LocalDate.parse(next),
                new BigDecimal(amount));
    }

    private static ReajusteAlquilerService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new ReajusteAlquilerService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoSpy implements ReajusteAlquilerDAO {
        private final EstadoReajusteDTO state;
        private final int failAt;
        private int inserts;
        private final List<String> calls = new ArrayList<String>();
        DaoSpy(EstadoReajusteDTO state, int failAt) { this.state = state; this.failAt = failAt; }
        @Override public EstadoReajusteDTO findEstado(Connection c, int id, boolean lock) {
            calls.add("find:" + lock); return state;
        }
        @Override public void insertImporteInicial(Connection c, EstadoReajusteDTO e) {
            calls.add("initial");
        }
        @Override public void insertReajuste(Connection c, int id, ReajusteConfirmadoDTO r)
                throws SQLException {
            inserts++;
            calls.add("insert:" + r.getFechaVigencia());
            if (inserts == failAt) throw new SQLException("fallo simulado");
        }
        @Override public void updateEstadoActual(Connection c, int id, ReajusteConfirmadoDTO last) {
            calls.add("update:" + last.getImporte());
        }
    }

    private static final class ConnectionSpy implements InvocationHandler {
        boolean autoCommit = true;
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
