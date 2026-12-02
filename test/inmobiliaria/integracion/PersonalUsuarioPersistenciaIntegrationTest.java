package inmobiliaria.integracion;

import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.usuario.dao.jdbc.JdbcPersonalUsuarioPersistenciaDAO;
import inmobiliaria.usuario.dto.PersonalUsuarioPersistenciaDTO;
import inmobiliaria.usuario.service.PersonalUsuarioException;
import inmobiliaria.usuario.service.PersonalUsuarioPersistenciaService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class PersonalUsuarioPersistenciaIntegrationTest {
    public static void main(String[]args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("URL y usuario obligatorios");final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);return c;}public boolean closeAfterUse(){return true;}};
        int city;try(Connection c=provider.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT id_ciudad FROM inmobiliaria.ciudad ORDER BY id_ciudad LIMIT 1")){if(!r.next())throw new AssertionError("Sin ciudad");city=r.getInt(1);}
        String suffix=String.valueOf(System.currentTimeMillis());String user="codex_"+suffix;int id=0;PersonalUsuarioPersistenciaService service=new PersonalUsuarioPersistenciaService(new JdbcPersonalUsuarioPersistenciaDAO(),new JdbcTransactionManager(provider));
        try{
            PersonalUsuarioPersistenciaDTO created=new PersonalUsuarioPersistenciaDTO("Codex Temporal O'Neil",suffix.substring(Math.max(0,suffix.length()-18)),"temp@local",user,"clave","Empleado","2",city);
            id=service.crear(created);assertStored(provider,id,user,"Codex Temporal O'Neil");
            PersonalUsuarioPersistenciaDTO changed=new PersonalUsuarioPersistenciaDTO("Codex Temporal Editado","DOC2","edit@local",user+"x","nueva","Empleado","2",city);
            service.actualizar(id,changed);assertStored(provider,id,user+"x","Codex Temporal Editado");
            try{service.crear(changed);throw new AssertionError("duplicado aceptado");}catch(PersonalUsuarioException expected){}
            System.out.println("PersonalUsuarioPersistenciaIntegrationTest: OK (fixture temporal)");
        }finally{if(id>0)cleanup(provider,id);}
    }
    private static void assertStored(ConnectionProvider p,int id,String user,String name)throws Exception{try(Connection c=p.getConnection();PreparedStatement s=c.prepareStatement("SELECT p.razonsocial_persona,u.nombre_usuario FROM inmobiliaria.persona p JOIN inmobiliaria.usuario u ON u.id_persona_usuario=p.id_persona WHERE p.id_persona=?")){s.setInt(1,id);try(ResultSet r=s.executeQuery()){if(!r.next())throw new AssertionError("fixture inexistente");eq(name,r.getString(1),"nombre");eq(user,r.getString(2),"usuario");}}}
    private static void cleanup(ConnectionProvider p,int id)throws Exception{try(Connection c=p.getConnection()){c.setAutoCommit(false);try(PreparedStatement u=c.prepareStatement("DELETE FROM inmobiliaria.usuario WHERE id_persona_usuario=?");PreparedStatement x=c.prepareStatement("DELETE FROM inmobiliaria.persona WHERE id_persona=?")){u.setInt(1,id);u.executeUpdate();x.setInt(1,id);x.executeUpdate();c.commit();}catch(Exception ex){c.rollback();throw ex;}}}
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
