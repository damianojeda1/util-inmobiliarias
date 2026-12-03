package inmobiliaria.persona.service;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.persona.dao.SelectorPersonaDAO;
import inmobiliaria.persona.dto.PersonaSeleccionDTO;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.Collections;
import java.util.List;

public final class SelectorPersonaServiceTest {
    public static void main(String[] args) throws Exception {
        delegatesNormalizedValues();
        listsEveryPersonOfType();
        rejectsInvalidTypeBeforeConnecting();
        System.out.println("SelectorPersonaServiceTest: OK");
    }

    private static void listsEveryPersonOfType() throws Exception {
        DaoSpy dao=new DaoSpy();ConnectionSpy connection=new ConnectionSpy();
        service(dao,connection).listarTodosDelTipo(" Cliente ");
        eq("Cliente",dao.allType,"tipo completo");ok(connection.commit,"commit completo");
    }

    private static void delegatesNormalizedValues() throws Exception {
        DaoSpy dao = new DaoSpy(); ConnectionSpy connection = new ConnectionSpy();
        service(dao, connection).listar(" Cliente ", " Ana ");
        eq("Cliente", dao.type, "tipo"); eq("Ana", dao.search, "busqueda");
        ok(connection.commit, "commit");
    }

    private static void rejectsInvalidTypeBeforeConnecting() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        try { service(new DaoSpy(), connection).listar("", ""); throw new AssertionError(); }
        catch (SelectorPersonaException expected) { ok(!connection.requested, "sin conexion"); }
    }

    private static SelectorPersonaService service(DaoSpy dao, final ConnectionSpy spy) {
        return new SelectorPersonaService(dao, new JdbcTransactionManager(new ConnectionProvider() {
            @Override public Connection getConnection() { spy.requested=true; return spy.proxy(); }
            @Override public boolean closeAfterUse() { return false; }
        }));
    }

    private static final class DaoSpy implements SelectorPersonaDAO {
        String type, search, allType;
        @Override public List<PersonaSeleccionDTO> findByType(Connection c,String t){allType=t;return Collections.emptyList();}
        @Override public List<PersonaSeleccionDTO> findActive(Connection c, String t, String s) {
            type=t; search=s; return Collections.emptyList();
        }
    }
    private static final class ConnectionSpy implements InvocationHandler {
        boolean auto=true, requested, commit;
        Connection proxy(){return (Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}
        @Override public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")||n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}
    }
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}
    private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
