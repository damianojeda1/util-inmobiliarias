package inmobiliaria.usuario.service;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.usuario.dao.AutenticacionDAO;
import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import inmobiliaria.usuario.dto.SesionUsuarioDTO;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;

public final class AutenticacionServiceTest {
    public static void main(String[]args)throws Exception{loadsRememberedUser();authenticatesAndUpdatesPreferenceAtomically();doesNotUpdateInvalidLogin();acceptsEmptyInputWithoutConnecting();rollsBackPreferenceFailure();System.out.println("AutenticacionServiceTest: OK");}
    private static void loadsRememberedUser()throws Exception{DaoSpy d=new DaoSpy();ConnectionSpy c=new ConnectionSpy();eq("recordado",service(d,c).obtenerRecordado().getNombre(),"recordado");ok(c.commit,"commit");}
    private static void authenticatesAndUpdatesPreferenceAtomically()throws Exception{DaoSpy d=new DaoSpy();ConnectionSpy c=new ConnectionSpy();SesionUsuarioDTO x=service(d,c).autenticar(" usuario ","clave",true);eq(3,x.getIdUsuario(),"id");eq("usuario",d.user,"normaliza usuario");ok(d.remember,"recordar");ok(c.commit,"commit");}
    private static void doesNotUpdateInvalidLogin()throws Exception{DaoSpy d=new DaoSpy();d.session=null;ConnectionSpy c=new ConnectionSpy();ok(service(d,c).autenticar("x","y",false)==null,"rechazo");ok(!d.updated,"sin preferencia");}
    private static void acceptsEmptyInputWithoutConnecting()throws Exception{ConnectionSpy c=new ConnectionSpy();ok(service(new DaoSpy(),c).autenticar("","x",false)==null,"vacío");ok(!c.requested,"sin conexión");}
    private static void rollsBackPreferenceFailure()throws Exception{DaoSpy d=new DaoSpy();d.updateCount=0;ConnectionSpy c=new ConnectionSpy();try{service(d,c).autenticar("x","y",true);throw new AssertionError();}catch(AutenticacionException expected){ok(c.rollback,"rollback");}}
    private static AutenticacionService service(DaoSpy d,final ConnectionSpy c){return new AutenticacionService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){c.requested=true;return c.proxy();}public boolean closeAfterUse(){return false;}}));}
    private static final class DaoSpy implements AutenticacionDAO{SesionUsuarioDTO session=new SesionUsuarioDTO(3,4,"Empleado","cuit","razón","calle","ciudad","provincia","tel");String user;boolean remember,updated;int updateCount=1;public CredencialUsuarioDTO findRemembered(Connection c){return new CredencialUsuarioDTO(1,"recordado","clave");}public SesionUsuarioDTO authenticate(Connection c,String u,String p){user=u;return session;}public int updateRemembered(Connection c,int id,boolean r){updated=true;remember=r;return updateCount;}}
    private static final class ConnectionSpy implements InvocationHandler{boolean auto=true,requested,commit,rollback;Connection proxy(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")){rollback=true;return null;}if(n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}}
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
