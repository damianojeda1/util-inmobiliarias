package inmobiliaria.inmueble.service;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.inmueble.dao.SelectorInmuebleDAO;
import inmobiliaria.inmueble.dto.InmuebleSeleccionDTO;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.Collections;
import java.util.List;

public final class SelectorInmuebleServiceTest {
    public static void main(String[] args) throws Exception {
        delegatesNormalizedValues();
        formatsDepartmentAddress();
        rejectsInvalidStateBeforeConnecting();
        System.out.println("SelectorInmuebleServiceTest: OK");
    }

    private static void delegatesNormalizedValues() throws Exception {
        DaoSpy dao=new DaoSpy(); ConnectionSpy connection=new ConnectionSpy();
        service(dao,connection).listar(" Alquiler "," Casa ");
        eq("Alquiler",dao.state,"estado");eq("Casa",dao.search,"busqueda");ok(connection.commit,"commit");
    }
    private static void formatsDepartmentAddress(){InmuebleSeleccionDTO dto=new InmuebleSeleccionDTO(1,"Mitre 1","Departamento","2","B");eq("Mitre 1 Piso:2-B",dto.getDireccionPresentacion(),"direccion");}
    private static void rejectsInvalidStateBeforeConnecting()throws Exception{ConnectionSpy c=new ConnectionSpy();try{service(new DaoSpy(),c).listar(null,"");throw new AssertionError();}catch(SelectorInmuebleException expected){ok(!c.requested,"sin conexion");}}
    private static SelectorInmuebleService service(DaoSpy d,final ConnectionSpy s){return new SelectorInmuebleService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){s.requested=true;return s.proxy();}public boolean closeAfterUse(){return false;}}));}
    private static final class DaoSpy implements SelectorInmuebleDAO{String state,search;public List<InmuebleSeleccionDTO> findAvailable(Connection c,String e,String b){state=e;search=b;return Collections.emptyList();}}
    private static final class ConnectionSpy implements InvocationHandler{boolean auto=true,requested,commit;Connection proxy(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")||n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}}
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
