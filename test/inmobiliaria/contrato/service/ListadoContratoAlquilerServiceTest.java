package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.ListadoContratoAlquilerDAO;
import inmobiliaria.contrato.dto.ContratoAlquilerListadoDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.*;import java.sql.Connection;import java.util.*;

public final class ListadoContratoAlquilerServiceTest{
 public static void main(String[]a)throws Exception{delegatesCleanSearch();rejectsLongSearch();System.out.println("ListadoContratoAlquilerServiceTest: OK");}
 private static void delegatesCleanSearch()throws Exception{Spy c=new Spy();Dao d=new Dao();service(d,c).listar("  ANA  ",false);eq("ANA",d.search,"busqueda");ok(!d.all,"vigentes");ok(c.commit,"commit");}
 private static void rejectsLongSearch()throws Exception{Spy c=new Spy();char[]x=new char[101];Arrays.fill(x,'a');try{service(new Dao(),c).listar(new String(x),true);throw new AssertionError();}catch(ContratoAlquilerException e){ok(!c.requested,"sin conexion");}}
 private static ListadoContratoAlquilerService service(Dao d,final Spy s){return new ListadoContratoAlquilerService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){s.requested=true;return s.proxy();}public boolean closeAfterUse(){return false;}}));}
 private static final class Dao implements ListadoContratoAlquilerDAO{String search;boolean all;public List<ContratoAlquilerListadoDTO> find(Connection c,String s,boolean a){search=s;all=a;return Collections.emptyList();}}
 private static final class Spy implements InvocationHandler{boolean auto=true,requested,commit;Connection proxy(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")||n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}}
 private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);}private static void eq(Object e,Object a,String m){if(!e.equals(a))throw new AssertionError(m);}
}
