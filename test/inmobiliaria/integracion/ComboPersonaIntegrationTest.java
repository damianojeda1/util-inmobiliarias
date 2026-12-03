package inmobiliaria.integracion;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.persona.dao.jdbc.JdbcSelectorPersonaDAO;
import inmobiliaria.persona.dto.PersonaSeleccionDTO;
import inmobiliaria.persona.service.SelectorPersonaService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class ComboPersonaIntegrationTest {
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("URL y usuario obligatorios");
        final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);c.setReadOnly(true);return c;}public boolean closeAfterUse(){return true;}};
        SelectorPersonaService service=new SelectorPersonaService(new JdbcSelectorPersonaDAO(),new JdbcTransactionManager(provider));
        for(String type:new String[]{"Cliente","Empleado","Titular","Administrador"}){
            List<PersonaSeleccionDTO> rows=service.listarTodosDelTipo(type);
            try(Connection c=provider.getConnection()){eq(count(c,type),rows.size(),type);}
        }
        System.out.println("ComboPersonaIntegrationTest: OK (solo lectura)");
    }
    private static int count(Connection c,String type)throws SQLException{try(PreparedStatement s=c.prepareStatement("SELECT COUNT(*) FROM inmobiliaria.persona WHERE tipo_persona=?")){s.setString(1,type);try(ResultSet r=s.executeQuery()){r.next();return r.getInt(1);}}}
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
