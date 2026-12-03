package inmobiliaria.integracion;

import inmobiliaria.geografia.dao.jdbc.JdbcGeografiaDAO;
import inmobiliaria.geografia.dto.GeografiaItemDTO;
import inmobiliaria.geografia.service.GeografiaService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class GeografiaIntegrationTest {
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("URL y usuario obligatorios");
        final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);c.setReadOnly(true);return c;}public boolean closeAfterUse(){return true;}};
        GeografiaService service=new GeografiaService(new JdbcGeografiaDAO(),new JdbcTransactionManager(provider));
        List<GeografiaItemDTO> provincias=service.listarProvincias();
        try(Connection c=provider.getConnection()){
            eq(count(c,"SELECT COUNT(*) FROM inmobiliaria.provincia"),provincias.size(),"provincias");
            for(GeografiaItemDTO p:provincias){List<GeografiaItemDTO> localidades=service.listarLocalidades(p.getId());eq(count(c,"SELECT COUNT(*) FROM inmobiliaria.ciudad WHERE id_provincia_ciudad=?",p.getId()),localidades.size(),"localidades "+p.getId());if(!localidades.isEmpty()){GeografiaItemDTO l=localidades.get(0);eq(l.getId(),service.buscarLocalidad(l.getId()).getId(),"localidad");eq(p.getId(),service.buscarProvinciaDeLocalidad(l.getId()).getId(),"provincia");}}
        }
        System.out.println("GeografiaIntegrationTest: OK (solo lectura)");
    }
    private static int count(Connection c,String sql,Object...v)throws SQLException{try(PreparedStatement s=c.prepareStatement(sql)){for(int i=0;i<v.length;i++)s.setObject(i+1,v[i]);try(ResultSet r=s.executeQuery()){r.next();return r.getInt(1);}}}
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
