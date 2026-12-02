package inmobiliaria.integracion;

import inmobiliaria.infraestructura.jdbc.*;
import inmobiliaria.inmueble.dao.jdbc.JdbcSelectorInmuebleDAO;
import inmobiliaria.inmueble.service.SelectorInmuebleService;
import inmobiliaria.persona.dao.jdbc.JdbcSelectorPersonaDAO;
import inmobiliaria.persona.service.SelectorPersonaService;
import java.io.*;import java.sql.*;

public final class SelectoresAuxiliaresIntegrationTest {
 public static void main(String[]a)throws Exception{if(a.length!=2)throw new IllegalArgumentException();final String pw=new BufferedReader(new InputStreamReader(System.in)).readLine();Class.forName("org.postgresql.Driver");ConnectionProvider p=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(a[0],a[1],pw);guard(c);return c;}public boolean closeAfterUse(){return true;}};SelectorPersonaService ps=new SelectorPersonaService(new JdbcSelectorPersonaDAO(),new JdbcTransactionManager(p));SelectorInmuebleService is=new SelectorInmuebleService(new JdbcSelectorInmuebleDAO(),new JdbcTransactionManager(p));try(Connection c=p.getConnection()){eq(scalar(c,"SELECT COUNT(*) FROM inmobiliaria.persona WHERE tipo_persona='Cliente' AND estado_persona=TRUE AND tipo_persona<>'Titular' AND tipo_persona<>'Administrador'"),ps.listar("Cliente","").size(),"clientes");eq(scalar(c,propertySql("Alquiler")),is.listar("Alquiler","").size(),"inmuebles alquiler");eq(scalar(c,propertySql("Venta")),is.listar("Venta","").size(),"inmuebles venta");eq(scalar(c,"SELECT COUNT(*) FROM inmobiliaria.persona WHERE tipo_persona='Cliente' AND estado_persona=TRUE AND position('%' in razonsocial_persona)>0"),ps.listar("Cliente","%").size(),"porcentaje persona");eq(scalar(c,propertyPercentSql("Alquiler")),is.listar("Alquiler","%").size(),"porcentaje inmueble");}System.out.println("SelectoresAuxiliaresIntegrationTest: OK");}
 private static String propertySql(String state){return "SELECT COUNT(*) FROM inmobiliaria.inmueble i WHERE NOT EXISTS (SELECT 1 FROM inmobiliaria.contratoalquiler ca WHERE ca.id_inmueble_contratoalquiler=i.id_inmueble AND ca.estado_contratoalquiler='Vigente') AND (i.estado_inmueble='Alquiler-Venta' OR i.estado_inmueble='Finalizado' OR i.estado_inmueble='Alquiler' OR i.estado_inmueble='"+state+"')";}
 private static String propertyPercentSql(String state){return propertySql(state)+" AND (position('%' in i.direccion_inmueble)>0 OR position('%' in i.tipo_inmueble)>0)";}
 private static int scalar(Connection c,String q)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery(q)){r.next();return r.getInt(1);}}
 private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base invalida");}}
 private static void eq(Object e,Object a,String m){if(!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
