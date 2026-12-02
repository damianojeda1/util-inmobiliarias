package inmobiliaria.contabilidad.service;

import inmobiliaria.contabilidad.dao.BalanceCajaDAO;
import inmobiliaria.contabilidad.dto.BalanceCajaDTO;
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

public final class BalanceCajaServiceTest {
    public static void main(String[] args) throws Exception {
        final Dao dao = new Dao(); final Spy spy = new Spy();
        BalanceCajaService service = new BalanceCajaService(dao,
                new JdbcTransactionManager(new ConnectionProvider() {
            public Connection getConnection() { return spy.connection(); }
            public boolean closeAfterUse() { return false; }
        }));
        LocalDate desde = LocalDate.of(2026, 1, 1), hasta = LocalDate.of(2026, 1, 31);
        List<BalanceCajaDTO> balances = service.consultar(desde, hasta);
        equal(desde, dao.desde, "desde"); equal(hasta, dao.hasta, "hasta");
        equal(new BigDecimal("50.15"), balances.get(0).getDiferencia(), "diferencia");
        if (!spy.committed) throw new AssertionError("sin commit");
        try { service.consultar(hasta, desde); throw new AssertionError("rango inválido"); }
        catch (CajaDiariaException expected) { }
        System.out.println("BalanceCajaServiceTest: OK");
    }
    private static final class Dao implements BalanceCajaDAO {
        LocalDate desde, hasta;
        public boolean isSupported(Connection c) { return true; }
        public List<BalanceCajaDTO> findBetween(Connection c, LocalDate d, LocalDate h) {
            desde=d; hasta=h; return Collections.singletonList(new BalanceCajaDTO(d,
                    new BigDecimal("100.10"), new BigDecimal("150.25")));
        }
    }
    private static final class Spy implements InvocationHandler {
        boolean auto=true,committed;
        Connection connection(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}
        public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if("getAutoCommit".equals(n))return auto;if("setAutoCommit".equals(n)){auto=(Boolean)a[0];return null;}if("commit".equals(n)){committed=true;return null;}if("rollback".equals(n)||"close".equals(n))return null;if("isClosed".equals(n))return false;throw new UnsupportedOperationException(n);}
    }
    private static void equal(Object e,Object a,String m){if(!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
