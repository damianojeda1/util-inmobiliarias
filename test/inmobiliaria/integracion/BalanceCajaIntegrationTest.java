package inmobiliaria.integracion;

import inmobiliaria.contabilidad.dao.jdbc.JdbcBalanceCajaDAO;
import inmobiliaria.contabilidad.dto.BalanceCajaDTO;
import inmobiliaria.contabilidad.service.BalanceCajaService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public final class BalanceCajaIntegrationTest {
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException();
        final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);return c;}public boolean closeAfterUse(){return true;}};
        BalanceCajaService service=new BalanceCajaService(new JdbcBalanceCajaDAO(),new JdbcTransactionManager(provider));
        try{service.consultar(LocalDate.of(2026,1,1),LocalDate.of(2026,12,31));throw new AssertionError("El esquema no debería declarar cajadiaria");}
        catch(inmobiliaria.contabilidad.service.CajaDiariaException expected){if(expected.getMessage().indexOf("no contiene el historial")<0)throw expected;}
        System.out.println("BalanceCajaIntegrationTest: OK");
    }
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void equal(Object e,Object a,String m){if(!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
