package inmobiliaria.geografia.service;

import inmobiliaria.geografia.dao.GeografiaDAO;
import inmobiliaria.geografia.dto.GeografiaItemDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.Arrays;
import java.util.List;

public final class GeografiaServiceTest {
    public static void main(String[] args)throws Exception{
        listsAndResolvesItems();rejectsInvalidIdsBeforeConnecting();
        System.out.println("GeografiaServiceTest: OK");
    }
    private static void listsAndResolvesItems()throws Exception{
        DaoSpy d=new DaoSpy();ConnSpy c=new ConnSpy();GeografiaService s=service(d,c);
        eq(1,s.listarProvincias().size(),"provincias");
        eq(7,s.listarLocalidades(3).get(0).getId(),"localidad");eq(3,d.provincia,"filtro");
        eq("Ciudad",s.buscarLocalidad(7).getNombre(),"nombre ciudad");
        eq("Provincia",s.buscarProvinciaDeLocalidad(7).getNombre(),"nombre provincia");
        ok(c.commit,"commit");
    }
    private static void rejectsInvalidIdsBeforeConnecting()throws Exception{
        ConnSpy c=new ConnSpy();try{service(new DaoSpy(),c).listarLocalidades(0);throw new AssertionError();}
        catch(GeografiaException expected){ok(!c.requested,"sin conexión");}
    }
    private static GeografiaService service(GeografiaDAO d,final ConnSpy c){return new GeografiaService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){c.requested=true;return c.proxy();}public boolean closeAfterUse(){return false;}}));}
    private static final class DaoSpy implements GeografiaDAO{
        int provincia;
        public List<GeografiaItemDTO> findProvincias(Connection c){return Arrays.asList(new GeografiaItemDTO(3,"Provincia"));}
        public List<GeografiaItemDTO> findLocalidades(Connection c,int p){provincia=p;return Arrays.asList(new GeografiaItemDTO(7,"Ciudad"));}
        public GeografiaItemDTO findLocalidadById(Connection c,int id){return new GeografiaItemDTO(id,"Ciudad");}
        public GeografiaItemDTO findProvinciaByLocalidadId(Connection c,int id){return new GeografiaItemDTO(3,"Provincia");}
    }
    private static final class ConnSpy implements InvocationHandler{
        boolean auto=true,requested,commit;Connection proxy(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}
        public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")||n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}
    }
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
