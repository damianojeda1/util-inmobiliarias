package inmobiliaria.inmueble.service;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.inmueble.dao.SectorDAO;
import inmobiliaria.inmueble.dto.SectorDTO;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

public final class SectorServiceTest {
    public static void main(String[] args) throws Exception {
        createsNormalizedSectorAndCommits();
        rejectsDuplicateAndRollsBack();
        protectsReferencedSector();
        listsSectors();
        rejectsLongNameBeforeConnecting();
        System.out.println("SectorServiceTest: OK");
    }

    private static void createsNormalizedSectorAndCommits() throws Exception {
        DaoSpy dao=new DaoSpy(); ConnectionSpy connection=new ConnectionSpy();
        SectorDTO result=service(dao,connection).crear("  Centro  ");
        eq("Centro",dao.inserted,"nombre");eq(9,result.getId(),"id");ok(connection.commit,"commit");
    }
    private static void rejectsDuplicateAndRollsBack() throws Exception {
        DaoSpy dao=new DaoSpy();dao.exists=true;ConnectionSpy connection=new ConnectionSpy();
        try{service(dao,connection).crear("Centro");throw new AssertionError("duplicado aceptado");}
        catch(SectorException expected){ok(connection.rollback,"rollback");ok(dao.inserted==null,"sin insert");}
    }
    private static void protectsReferencedSector() throws Exception {
        DaoSpy dao=new DaoSpy();dao.properties=3;ConnectionSpy connection=new ConnectionSpy();
        try{service(dao,connection).eliminar(4);throw new AssertionError("baja aceptada");}
        catch(SectorException expected){ok(connection.rollback,"rollback");ok(!dao.deleted,"sin delete");}
    }
    private static void listsSectors() throws Exception {DaoSpy dao=new DaoSpy();ConnectionSpy c=new ConnectionSpy();eq(1,service(dao,c).listar().size(),"lista");}
    private static void rejectsLongNameBeforeConnecting() throws Exception {ConnectionSpy c=new ConnectionSpy();try{service(new DaoSpy(),c).crear("1234567890123456789012345678901");throw new AssertionError();}catch(SectorException expected){ok(!c.requested,"sin conexion");}}
    private static SectorService service(DaoSpy d,final ConnectionSpy s){return new SectorService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){s.requested=true;return s.proxy();}public boolean closeAfterUse(){return false;}}));}
    private static final class DaoSpy implements SectorDAO{boolean exists,deleted;int properties;String inserted;public List<SectorDTO> findAll(Connection c){return Arrays.asList(new SectorDTO(1,"Norte"));}public boolean existsByName(Connection c,String n){return exists;}public SectorDTO insert(Connection c,String n){inserted=n;return new SectorDTO(9,n);}public boolean lockById(Connection c,int id){return true;}public int countProperties(Connection c,int id){return properties;}public int delete(Connection c,int id){deleted=true;return 1;}}
    private static final class ConnectionSpy implements InvocationHandler{boolean auto=true,requested,commit,rollback;Connection proxy(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")){rollback=true;return null;}if(n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}}
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
