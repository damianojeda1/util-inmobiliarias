package inmobiliaria.integracion;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.usuario.dao.jdbc.JdbcCredencialUsuarioDAO;
import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import inmobiliaria.usuario.service.CredencialUsuarioService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class CredencialUsuarioIntegrationTest {
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("URL y usuario obligatorios");
        final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);return c;}public boolean closeAfterUse(){return true;}};
        int id;String name,key;
        try(Connection c=provider.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT id_usuario,nombre_usuario,clave_usuario FROM inmobiliaria.usuario ORDER BY id_usuario LIMIT 1")){
            if(!r.next())throw new AssertionError("No existen usuarios para la prueba de lectura");id=r.getInt(1);name=r.getString(2);key=r.getString(3);
        }
        CredencialUsuarioDTO dto=new CredencialUsuarioService(new JdbcCredencialUsuarioDAO(),new JdbcTransactionManager(provider)).obtener(id);
        eq(id,dto.getId(),"id");eq(name,dto.getNombre(),"nombre");eq(key,dto.getClave(),"clave");
        System.out.println("CredencialUsuarioIntegrationTest: OK (solo lectura)");
    }
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": valores distintos");}
}
