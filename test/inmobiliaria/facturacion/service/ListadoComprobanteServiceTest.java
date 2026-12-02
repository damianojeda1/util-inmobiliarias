package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ListadoComprobanteDAO;
import inmobiliaria.facturacion.dto.ComprobanteListadoDTO;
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

public final class ListadoComprobanteServiceTest {
    public static void main(String[] args) throws Exception {
        delegatesActiveRangeInTransaction();
        allowsUnboundedAnnulledList();
        rejectsInvalidRangeBeforeConnection();
        System.out.println("ListadoComprobanteServiceTest: OK");
    }

    private static void delegatesActiveRangeInTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoStub dao = new DaoStub();
        LocalDate from = LocalDate.of(2026, 1, 1), to = LocalDate.of(2026, 12, 31);
        List<ComprobanteListadoDTO> result = service(dao, connection).listarActivos(from, to);
        assertEquals(1, result.size(), "resultado");
        assertEquals(from, dao.from, "desde");
        assertEquals(to, dao.to, "hasta");
        assertTrue(connection.committed, "commit lectura");
    }

    private static void allowsUnboundedAnnulledList() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoStub dao = new DaoStub();
        service(dao, connection).listarAnulados(null, null);
        assertTrue(dao.annulled, "consulta anulados");
    }

    private static void rejectsInvalidRangeBeforeConnection() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        try {
            service(new DaoStub(), connection).listarActivos(
                    LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1));
            throw new AssertionError("Se esperaba rango invalido");
        } catch (ListadoComprobanteException expected) {
            assertFalse(connection.requested, "sin conexion");
        }
    }

    private static ListadoComprobanteService service(DaoStub dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() { spy.requested = true; return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new ListadoComprobanteService(dao, new JdbcTransactionManager(provider));
    }

    private static final class DaoStub implements ListadoComprobanteDAO {
        LocalDate from, to; boolean annulled;
        private List<ComprobanteListadoDTO> result() {
            return Arrays.asList(new ComprobanteListadoDTO(1, LocalDate.of(2026, 1, 2),
                    "Persona", "1", "Recibo X", 3, new BigDecimal("10.00")));
        }
        @Override public List<ComprobanteListadoDTO> findActive(Connection c, LocalDate from,
                LocalDate to) { this.from=from; this.to=to; return result(); }
        @Override public List<ComprobanteListadoDTO> findAnnulled(Connection c, LocalDate from,
                LocalDate to) { this.annulled=true; this.from=from; this.to=to; return result(); }
    }

    private static final class ConnectionSpy implements InvocationHandler {
        boolean autoCommit=true, requested, committed;
        Connection proxy(){ return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class<?>[]{Connection.class}, this); }
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            String name=method.getName();
            if("getAutoCommit".equals(name)) return autoCommit;
            if("setAutoCommit".equals(name)){ autoCommit=((Boolean)args[0]).booleanValue(); return null; }
            if("commit".equals(name)){ committed=true; return null; }
            if("rollback".equals(name)||"close".equals(name)) return null;
            if("isClosed".equals(name)) return false;
            throw new UnsupportedOperationException(name);
        }
    }
    private static void assertTrue(boolean value,String message){ if(!value)throw new AssertionError(message); }
    private static void assertFalse(boolean value,String message){ assertTrue(!value,message); }
    private static void assertEquals(Object expected,Object actual,String message){ if(expected==null?actual!=null:!expected.equals(actual))throw new AssertionError(message+": esperado="+expected+", actual="+actual); }
}
