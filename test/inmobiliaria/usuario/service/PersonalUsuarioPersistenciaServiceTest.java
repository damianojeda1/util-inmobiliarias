package inmobiliaria.usuario.service;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.usuario.dao.PersonalUsuarioPersistenciaDAO;
import inmobiliaria.usuario.dto.PersonalUsuarioPersistenciaDTO;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;

public final class PersonalUsuarioPersistenciaServiceTest {
    public static void main(String[]args)throws Exception{createsBothRecordsInOneTransaction();rollsBackWhenUserCreationFails();updatesBothRecords();rejectsDuplicateUserOnUpdate();validatesBeforeConnecting();System.out.println("PersonalUsuarioPersistenciaServiceTest: OK");}
    private static void createsBothRecordsInOneTransaction()throws Exception{DaoSpy d=new DaoSpy();ConnectionSpy c=new ConnectionSpy();eq(41,service(d,c).crear(data()),"id");eq(41,d.userPersonId,"fk");ok(c.commit,"commit");}
    private static void rollsBackWhenUserCreationFails()throws Exception{DaoSpy d=new DaoSpy();d.userInsert=0;ConnectionSpy c=new ConnectionSpy();try{service(d,c).crear(data());throw new AssertionError();}catch(PersonalUsuarioException expected){ok(c.rollback,"rollback");}}
    private static void updatesBothRecords()throws Exception{DaoSpy d=new DaoSpy();ConnectionSpy c=new ConnectionSpy();service(d,c).actualizar(8,data());eq(8,d.updatedPersonId,"persona");ok(c.commit,"commit");}
    private static void rejectsDuplicateUserOnUpdate()throws Exception{DaoSpy d=new DaoSpy();d.otherUser=true;ConnectionSpy c=new ConnectionSpy();try{service(d,c).actualizar(8,data());throw new AssertionError();}catch(PersonalUsuarioException expected){ok(c.rollback,"rollback");ok(d.updatedPersonId==0,"sin update");}}
    private static void validatesBeforeConnecting()throws Exception{ConnectionSpy c=new ConnectionSpy();try{service(new DaoSpy(),c).crear(new PersonalUsuarioPersistenciaDTO("","","","u","p","Empleado","2",1));throw new AssertionError();}catch(PersonalUsuarioException expected){ok(!c.requested,"sin conexión");}}
    private static PersonalUsuarioPersistenciaDTO data(){return new PersonalUsuarioPersistenciaDTO(" Ana "," 12 "," a@b "," ana ","clave","Empleado","2",26317);}
    private static PersonalUsuarioPersistenciaService service(DaoSpy d,final ConnectionSpy c){return new PersonalUsuarioPersistenciaService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){c.requested=true;return c.proxy();}public boolean closeAfterUse(){return false;}}));}
    private static final class DaoSpy implements PersonalUsuarioPersistenciaDAO{boolean duplicate,otherUser;int userInsert=1,userPersonId,updatedPersonId;public boolean existsForCreate(Connection c,String n,String u){return duplicate;}public boolean existsOtherUserName(Connection c,int id,String u){return otherUser;}public int insertPerson(Connection c,PersonalUsuarioPersistenciaDTO d){eq("Ana",d.getNombre(),"normaliza nombre");return 41;}public int insertUser(Connection c,int id,PersonalUsuarioPersistenciaDTO d){userPersonId=id;return userInsert;}public int updatePerson(Connection c,int id,PersonalUsuarioPersistenciaDTO d){updatedPersonId=id;return 1;}public int updateUsers(Connection c,int id,PersonalUsuarioPersistenciaDTO d){return 1;}}
    private static final class ConnectionSpy implements InvocationHandler{boolean auto=true,requested,commit,rollback;Connection proxy(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")){rollback=true;return null;}if(n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}}
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
