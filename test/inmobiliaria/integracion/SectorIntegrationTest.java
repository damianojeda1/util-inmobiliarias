package inmobiliaria.integracion;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.inmueble.dao.jdbc.JdbcSectorDAO;
import inmobiliaria.inmueble.dto.SectorDTO;
import inmobiliaria.inmueble.service.SectorService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class SectorIntegrationTest {
    public static void main(String[] args) throws Exception {
        if(args.length!=2)throw new IllegalArgumentException("URL y usuario obligatorios");
        final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);return c;}public boolean closeAfterUse(){return true;}};
        SectorService service=new SectorService(new JdbcSectorDAO(),new JdbcTransactionManager(provider));
        List<SectorDTO> sectors=service.listar();
        try(Connection connection=provider.getConnection()){
            eq(count(connection,"SELECT COUNT(*) FROM inmobiliaria.sector"),sectors.size(),"cantidad");
            for(SectorDTO sector:sectors)eq(count(connection,"SELECT COUNT(*) FROM inmobiliaria.inmueble WHERE id_sector_inmueble = ?",sector.getId()),countProperties(connection,sector.getId()),"referencias "+sector.getId());
        }
        System.out.println("SectorIntegrationTest: OK (solo lectura)");
    }
    private static int countProperties(Connection c,int id)throws SQLException{return count(c,"SELECT COUNT(*) FROM inmobiliaria.inmueble WHERE id_sector_inmueble = ?",id);}
    private static int count(Connection c,String sql,Object... values)throws SQLException{try(PreparedStatement s=c.prepareStatement(sql)){for(int i=0;i<values.length;i++)s.setObject(i+1,values[i]);try(ResultSet r=s.executeQuery()){r.next();return r.getInt(1);}}}
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void eq(Object e,Object a,String m){if(!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
