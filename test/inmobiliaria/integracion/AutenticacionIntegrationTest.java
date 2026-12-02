package inmobiliaria.integracion;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.usuario.dao.jdbc.JdbcAutenticacionDAO;
import inmobiliaria.usuario.dto.SesionUsuarioDTO;
import inmobiliaria.usuario.service.AutenticacionService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class AutenticacionIntegrationTest {
    public static void main(String[]args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("URL y usuario obligatorios");final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);return c;}public boolean closeAfterUse(){return true;}};
        String suffix=String.valueOf(System.currentTimeMillis()),user="login_"+suffix,key="c'"+suffix;int personId=0,userId=0;
        try{
            try(Connection c=provider.getConnection()){c.setAutoCommit(false);try{int city=scalar(c,"SELECT id_ciudad FROM inmobiliaria.ciudad ORDER BY id_ciudad LIMIT 1");try(PreparedStatement p=c.prepareStatement("INSERT INTO inmobiliaria.persona(razonsocial_persona,tipodoc_persona,tipo_persona,id_ciudad_persona) VALUES (?,'2','Empleado',?) RETURNING id_persona")){p.setString(1,"Codex Login Temporal");p.setInt(2,city);try(ResultSet r=p.executeQuery()){r.next();personId=r.getInt(1);}}try(PreparedStatement u=c.prepareStatement("INSERT INTO inmobiliaria.usuario(nombre_usuario,clave_usuario,id_persona_usuario) VALUES (?,?,?) RETURNING id_usuario")){u.setString(1,user);u.setString(2,key);u.setInt(3,personId);try(ResultSet r=u.executeQuery()){r.next();userId=r.getInt(1);}}c.commit();}catch(Exception ex){c.rollback();throw ex;}}
            AutenticacionService service=new AutenticacionService(new JdbcAutenticacionDAO(),new JdbcTransactionManager(provider));SesionUsuarioDTO session=service.autenticar(user,key,true);eq(userId,session.getIdUsuario(),"usuario");eq(personId,session.getIdPersona(),"persona");eq(true,remembered(provider,userId),"recordado");
            try(Connection c=provider.getConnection();PreparedStatement s=c.prepareStatement("UPDATE inmobiliaria.usuario SET estado_usuario=FALSE WHERE id_usuario=?")){s.setInt(1,userId);s.executeUpdate();}
            eq(null,service.autenticar(user,key,false),"usuario inactivo");System.out.println("AutenticacionIntegrationTest: OK (fixture temporal)");
        }finally{cleanup(provider,userId,personId);}
    }
    private static boolean remembered(ConnectionProvider p,int id)throws Exception{try(Connection c=p.getConnection();PreparedStatement s=c.prepareStatement("SELECT recordar_usuario FROM inmobiliaria.usuario WHERE id_usuario=?")){s.setInt(1,id);try(ResultSet r=s.executeQuery()){r.next();return r.getBoolean(1);}}}
    private static int scalar(Connection c,String sql)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){if(!r.next())throw new SQLException("Sin datos");return r.getInt(1);}}
    private static void cleanup(ConnectionProvider p,int userId,int personId)throws Exception{try(Connection c=p.getConnection()){c.setAutoCommit(false);try{if(userId>0)try(PreparedStatement s=c.prepareStatement("DELETE FROM inmobiliaria.usuario WHERE id_usuario=?")){s.setInt(1,userId);s.executeUpdate();}if(personId>0)try(PreparedStatement s=c.prepareStatement("DELETE FROM inmobiliaria.persona WHERE id_persona=?")){s.setInt(1,personId);s.executeUpdate();}c.commit();}catch(Exception ex){c.rollback();throw ex;}}}
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
