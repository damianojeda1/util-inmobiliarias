package inmobiliaria.integracion;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.usuario.dao.jdbc.JdbcPersonalUsuarioDAO;
import inmobiliaria.usuario.dto.PersonalUsuarioDTO;
import inmobiliaria.usuario.service.PersonalUsuarioService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class PersonalUsuarioIntegrationTest {
    public static void main(String[]args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("URL y usuario obligatorios");
        final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);return c;}public boolean closeAfterUse(){return true;}};
        PersonalUsuarioService service=new PersonalUsuarioService(new JdbcPersonalUsuarioDAO(),new JdbcTransactionManager(provider));
        List<PersonalUsuarioDTO> rows=service.listarActivos();
        try(Connection c=provider.getConnection()){
            eq(scalar(c,"SELECT COUNT(*) FROM inmobiliaria.persona p INNER JOIN inmobiliaria.usuario u ON u.id_persona_usuario=p.id_persona WHERE p.tipo_persona IN ('Empleado','Titular') AND p.estado_persona=TRUE AND u.estado_usuario=TRUE"),rows.size(),"cantidad activa");
            if(!rows.isEmpty()){PersonalUsuarioDTO first=rows.get(0);PersonalUsuarioDTO detail=service.buscarActivo(first.getIdPersona());eq(first.getNombre(),detail.getNombre(),"detalle");}
            try(PreparedStatement s=c.prepareStatement("SELECT id_persona,tipo_persona IN ('Titular','Administrador') AND estado_persona=TRUE FROM inmobiliaria.persona ORDER BY id_persona LIMIT 1");ResultSet r=s.executeQuery()){if(r.next())eq(r.getBoolean(2),service.puedeAdministrar(r.getInt(1)),"permiso");}
        }
        System.out.println("PersonalUsuarioIntegrationTest: OK (solo lectura)");
    }
    private static int scalar(Connection c,String sql)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){r.next();return r.getInt(1);}}
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": valores distintos");}
}
