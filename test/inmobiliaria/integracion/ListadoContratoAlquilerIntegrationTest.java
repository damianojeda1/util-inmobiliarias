package inmobiliaria.integracion;

import inmobiliaria.contrato.dao.jdbc.JdbcListadoContratoAlquilerDAO;import inmobiliaria.contrato.dto.ContratoAlquilerListadoDTO;import inmobiliaria.contrato.service.ListadoContratoAlquilerService;import inmobiliaria.infraestructura.jdbc.*;import java.io.*;import java.sql.*;import java.util.*;

public final class ListadoContratoAlquilerIntegrationTest{
 public static void main(String[]a)throws Exception{if(a.length!=2)throw new IllegalArgumentException();final String pw=new BufferedReader(new InputStreamReader(System.in)).readLine();Class.forName("org.postgresql.Driver");ConnectionProvider p=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(a[0],a[1],pw);guard(c);return c;}public boolean closeAfterUse(){return true;}};ListadoContratoAlquilerService s=new ListadoContratoAlquilerService(new JdbcListadoContratoAlquilerDAO(),new JdbcTransactionManager(p));List<ContratoAlquilerListadoDTO> all=s.listar("",true),active=s.listar("",false),literal=s.listar("%",true);try(Connection c=p.getConnection()){eq(count(c,"SELECT COUNT(*) FROM inmobiliaria.contratoalquiler"),all.size(),"todos");eq(count(c,"SELECT COUNT(*) FROM inmobiliaria.contratoalquiler WHERE estado_contratoalquiler='Vigente'"),active.size(),"vigentes");eq(0,literal.size(),"porcentaje literal");}System.out.println("ListadoContratoAlquilerIntegrationTest: OK");}
 private static int count(Connection c,String q)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery(q)){r.next();return r.getInt(1);}}
 private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base invalida");}}
 private static void eq(Object e,Object a,String m){if(!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
