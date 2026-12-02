package inmobiliaria.integracion;

import inmobiliaria.facturacion.dao.jdbc.JdbcListadoComprobanteDAO;
import inmobiliaria.facturacion.dto.ComprobanteListadoDTO;
import inmobiliaria.facturacion.service.ListadoComprobanteService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/** Comparación de solo lectura; únicamente admite una base cuyo nombre termine en _pruebas. */
public final class ListadoComprobanteIntegrationTest {
    public static void main(String[] args) throws Exception {
        if(args.length!=2) throw new IllegalArgumentException("Uso: <jdbc-url> <usuario>");
        final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){
            @Override public Connection getConnection() throws SQLException{
                Connection c=DriverManager.getConnection(args[0],args[1],password); assertTestDatabase(c); return c;
            }
            @Override public boolean closeAfterUse(){return true;}
        };
        LocalDate from=LocalDate.of(2023,1,1),to=LocalDate.of(2023,12,31);
        ListadoComprobanteService service=new ListadoComprobanteService(new JdbcListadoComprobanteDAO(),new JdbcTransactionManager(provider));
        List<ComprobanteListadoDTO> active=service.listarActivos(from,to);
        List<ComprobanteListadoDTO> annulled=service.listarAnulados(from,to);
        try(Connection connection=provider.getConnection()){
            Totals expectedActive=totals(connection,from,to,false);
            Totals expectedAnnulled=totals(connection,from,to,true);
            assertEquals(expectedActive.count,active.size(),"activos");
            assertMoney(expectedActive.total,sum(active),"total activos");
            assertEquals(expectedAnnulled.count,annulled.size(),"anulados por rango");
            assertMoney(expectedAnnulled.total,sum(annulled),"total anulados");
        }
        System.out.println("ListadoComprobanteIntegrationTest: OK");
    }

    private static Totals totals(Connection c,LocalDate from,LocalDate to,boolean annulled) throws SQLException{
        String op=annulled?"= 'Anulado'":"<> 'Anulado'";
        String sql="SELECT COUNT(*),COALESCE(SUM(total),0) FROM (SELECT total_comprobante total FROM inmobiliaria.comprobante WHERE fecha_comprobante>=? AND fecha_comprobante<=? AND estado_comprobante "+op+" UNION ALL SELECT total_comprobantealquiler FROM inmobiliaria.comprobantealquiler WHERE fecha_comprobantealquiler>=? AND fecha_comprobantealquiler<=? AND estado_comprobantealquiler "+op+") x";
        try(PreparedStatement s=c.prepareStatement(sql)){
            Date d1=Date.valueOf(from),d2=Date.valueOf(to); s.setDate(1,d1);s.setDate(2,d2);s.setDate(3,d1);s.setDate(4,d2);
            try(ResultSet r=s.executeQuery()){r.next();return new Totals(r.getInt(1),r.getBigDecimal(2));}
        }
    }
    private static BigDecimal sum(List<ComprobanteListadoDTO> list){BigDecimal total=BigDecimal.ZERO;for(ComprobanteListadoDTO d:list)total=total.add(d.getTotal());return total;}
    private static void assertTestDatabase(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Prueba bloqueada fuera de *_pruebas");}}
    private static final class Totals{final int count;final BigDecimal total;Totals(int count,BigDecimal total){this.count=count;this.total=total;}}
    private static void assertMoney(BigDecimal e,BigDecimal a,String m){if(e.compareTo(a)!=0)throw new AssertionError(m+": esperado="+e+", actual="+a);}
    private static void assertEquals(Object e,Object a,String m){if(!e.equals(a))throw new AssertionError(m+": esperado="+e+", actual="+a);}
}
