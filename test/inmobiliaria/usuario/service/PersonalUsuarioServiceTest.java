package inmobiliaria.usuario.service;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.usuario.dao.PersonalUsuarioDAO;
import inmobiliaria.usuario.dto.PersonalUsuarioDTO;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.Arrays;
import java.util.List;

public final class PersonalUsuarioServiceTest {
    public static void main(String[]args)throws Exception{
        listsAndCommits();findsByPersonId();checksPermission();rejectsInvalidIdBeforeConnecting();
        System.out.println("PersonalUsuarioServiceTest: OK");
    }
    private static void listsAndCommits()throws Exception{DaoSpy d=new DaoSpy();ConnectionSpy c=new ConnectionSpy();eq(1,service(d,c).listarActivos().size(),"lista");ok(c.commit,"commit");}
    private static void findsByPersonId()throws Exception{DaoSpy d=new DaoSpy();ConnectionSpy c=new ConnectionSpy();eq(5,service(d,c).buscarActivo(5).getIdPersona(),"id");eq(5,d.requestedId,"delegación");}
    private static void checksPermission()throws Exception{DaoSpy d=new DaoSpy();d.admin=true;ConnectionSpy c=new ConnectionSpy();ok(service(d,c).puedeAdministrar(8),"permiso");eq(8,d.requestedId,"id permiso");}
    private static void rejectsInvalidIdBeforeConnecting()throws Exception{ConnectionSpy c=new ConnectionSpy();try{service(new DaoSpy(),c).buscarActivo(0);throw new AssertionError();}catch(PersonalUsuarioException expected){ok(!c.requested,"sin conexión");}}
    private static PersonalUsuarioService service(DaoSpy d,final ConnectionSpy c){return new PersonalUsuarioService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){c.requested=true;return c.proxy();}public boolean closeAfterUse(){return false;}}));}
    private static final class DaoSpy implements PersonalUsuarioDAO{int requestedId;boolean admin;PersonalUsuarioDTO dto=new PersonalUsuarioDTO(5,"Empleado","Ana","1","a@b","ana","clave");public List<PersonalUsuarioDTO> findActiveStaff(Connection c){return Arrays.asList(dto);}public PersonalUsuarioDTO findActiveStaffByPersonId(Connection c,int id){requestedId=id;return dto;}public boolean hasAdministrationRole(Connection c,int id){requestedId=id;return admin;}}
    private static final class ConnectionSpy implements InvocationHandler{boolean auto=true,requested,commit;Connection proxy(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")||n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}}
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
