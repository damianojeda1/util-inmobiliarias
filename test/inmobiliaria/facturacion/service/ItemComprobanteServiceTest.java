package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ItemComprobanteDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public final class ItemComprobanteServiceTest {
    public static void main(String[] args) throws Exception {
        final Spy spy = new Spy();
        ItemComprobanteService service = new ItemComprobanteService(serviceDao,
                new JdbcTransactionManager(new ConnectionProvider() {
            public Connection getConnection() { return spy.connection(); }
            public boolean closeAfterUse() { return false; }
        }));
        List<ItemComprobanteDTO> items = service.listar(12);
        equal(1, items.size(), "cantidad");
        equal(LocalDate.of(2026, 2, 1), items.get(0).getFecha(), "fecha");
        equal(new BigDecimal("1234.56"), items.get(0).getMonto(), "monto");
        equal(12, serviceDao.lastId, "id");
        if (!spy.committed) throw new AssertionError("sin commit");
        try {
            service.listar(0);
            throw new AssertionError("debió validar el ID");
        } catch (FacturacionException expected) { }
        System.out.println("ItemComprobanteServiceTest: OK");
    }

    private static final Dao serviceDao = new Dao();

    private static final class Dao implements ItemComprobanteDAO {
        int lastId;
        public List<ItemComprobanteDTO> findByComprobanteAlquiler(Connection c, int id) {
            lastId = id;
            return Collections.singletonList(new ItemComprobanteDTO("Alquiler",
                    LocalDate.of(2026, 2, 1), new BigDecimal("1234.56")));
        }
    }

    private static final class Spy implements InvocationHandler {
        boolean autoCommit = true;
        boolean committed;
        Connection connection() {
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[] {Connection.class}, this);
        }
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("getAutoCommit".equals(name)) return autoCommit;
            if ("setAutoCommit".equals(name)) { autoCommit = (Boolean) args[0]; return null; }
            if ("commit".equals(name)) { committed = true; return null; }
            if ("rollback".equals(name) || "close".equals(name)) return null;
            if ("isClosed".equals(name)) return false;
            throw new UnsupportedOperationException(name);
        }
    }

    private static void equal(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) throw new AssertionError(message + ": "
                + expected + " != " + actual);
    }
}
