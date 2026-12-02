package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.ListadoContratoVentaDAO;
import inmobiliaria.contrato.dto.ContratoVentaListadoDTO;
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

public final class ListadoContratoVentaServiceTest {
    public static void main(String[] args) throws Exception {
        final Dao dao = new Dao();
        final Spy spy = new Spy();
        ListadoContratoVentaService service = new ListadoContratoVentaService(dao,
                new JdbcTransactionManager(new ConnectionProvider() {
            public Connection getConnection() { return spy.connection(); }
            public boolean closeAfterUse() { return false; }
        }));
        List<ContratoVentaListadoDTO> contratos = service.listar("  casa  ");
        equal("casa", dao.filtro, "filtro");
        equal(1, contratos.size(), "cantidad");
        equal(new BigDecimal("150000.25"), contratos.get(0).getMonto(), "monto");
        equal(LocalDate.of(2026, 3, 4), contratos.get(0).getFecha(), "fecha");
        if (!spy.committed) throw new AssertionError("sin commit");
        System.out.println("ListadoContratoVentaServiceTest: OK");
    }

    private static final class Dao implements ListadoContratoVentaDAO {
        String filtro;
        public List<ContratoVentaListadoDTO> findAll(Connection c, String value) {
            filtro = value;
            return Collections.singletonList(new ContratoVentaListadoDTO(4, "Casa",
                    "Comprador", "Vigente", new BigDecimal("150000.25"),
                    LocalDate.of(2026, 3, 4)));
        }
    }
    private static final class Spy implements InvocationHandler {
        boolean auto = true, committed;
        Connection connection() { return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(), new Class<?>[] {Connection.class}, this); }
        public Object invoke(Object p, Method m, Object[] a) {
            String n = m.getName();
            if ("getAutoCommit".equals(n)) return auto;
            if ("setAutoCommit".equals(n)) { auto = (Boolean) a[0]; return null; }
            if ("commit".equals(n)) { committed = true; return null; }
            if ("rollback".equals(n) || "close".equals(n)) return null;
            if ("isClosed".equals(n)) return false;
            throw new UnsupportedOperationException(n);
        }
    }
    private static void equal(Object e, Object a, String m) {
        if (!e.equals(a)) throw new AssertionError(m + ": " + e + " != " + a);
    }
}
