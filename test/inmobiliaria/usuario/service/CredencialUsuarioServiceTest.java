package inmobiliaria.usuario.service;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.usuario.dao.CredencialUsuarioDAO;
import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;

public final class CredencialUsuarioServiceTest {
    public static void main(String[] args) throws Exception {
        loadsCredentialAndCommits();
        changesCredentialUsingCurrentPassword();
        rejectsDuplicateAndRollsBack();
        rejectsStalePasswordAndRollsBack();
        validatesBeforeConnecting();
        System.out.println("CredencialUsuarioServiceTest: OK");
    }

    private static void loadsCredentialAndCommits()throws Exception{DaoSpy d=new DaoSpy();ConnectionSpy c=new ConnectionSpy();CredencialUsuarioDTO x=service(d,c).obtener(7);eq("damian",x.getNombre(),"nombre");ok(c.commit,"commit");}
    private static void changesCredentialUsingCurrentPassword()throws Exception{DaoSpy d=new DaoSpy();ConnectionSpy c=new ConnectionSpy();service(d,c).cambiar(7,"anterior"," nuevo ","nueva");eq("nuevo",d.name,"usuario normalizado");eq("anterior",d.current,"clave actual");eq("nueva",d.replacement,"clave nueva");ok(c.commit,"commit");}
    private static void rejectsDuplicateAndRollsBack()throws Exception{DaoSpy d=new DaoSpy();d.duplicate=true;ConnectionSpy c=new ConnectionSpy();try{service(d,c).cambiar(7,"a","otro","b");throw new AssertionError();}catch(CredencialUsuarioException expected){ok(c.rollback,"rollback");ok(!d.updated,"sin update");}}
    private static void rejectsStalePasswordAndRollsBack()throws Exception{DaoSpy d=new DaoSpy();d.updateCount=0;ConnectionSpy c=new ConnectionSpy();try{service(d,c).cambiar(7,"vieja","user","nueva");throw new AssertionError();}catch(CredencialUsuarioException expected){ok(c.rollback,"rollback");}}
    private static void validatesBeforeConnecting()throws Exception{ConnectionSpy c=new ConnectionSpy();try{service(new DaoSpy(),c).cambiar(0,"a","b","c");throw new AssertionError();}catch(CredencialUsuarioException expected){ok(!c.requested,"sin conexion");}}
    private static CredencialUsuarioService service(DaoSpy d,final ConnectionSpy c){return new CredencialUsuarioService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){c.requested=true;return c.proxy();}public boolean closeAfterUse(){return false;}}));}
    private static final class DaoSpy implements CredencialUsuarioDAO{boolean duplicate,updated;int updateCount=1;String current,name,replacement;public CredencialUsuarioDTO findById(Connection c,int id){return new CredencialUsuarioDTO(id,"damian","secreta");}public boolean existsOtherByName(Connection c,int id,String n){return duplicate;}public int updateIfCurrentPassword(Connection c,int id,String p,String n,String r){updated=true;current=p;name=n;replacement=r;return updateCount;}}
    private static final class ConnectionSpy implements InvocationHandler{boolean auto=true,requested,commit,rollback;Connection proxy(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")){rollback=true;return null;}if(n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}}
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
