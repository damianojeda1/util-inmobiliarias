package inmobiliaria.integracion;

import inmobiliaria.facturacion.dao.jdbc.JdbcPreparacionReciboAlquilerDAO;
import inmobiliaria.facturacion.dto.PreparacionReciboAlquilerDTO;
import inmobiliaria.facturacion.service.PreparacionReciboAlquilerService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class PreparacionReciboAlquilerIntegrationTest {
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException();final String password=new BufferedReader(new InputStreamReader(System.in)).readLine();Class.forName("org.postgresql.Driver");
        ConnectionProvider provider=new ConnectionProvider(){public Connection getConnection()throws SQLException{Connection c=DriverManager.getConnection(args[0],args[1],password);guard(c);return c;}public boolean closeAfterUse(){return true;}};
        int id;String tipo,direccion;int expectedItems;
        String sql="SELECT c.id_contratoalquiler,i.tipo_inmueble,i.direccion_inmueble,"
                +"1+(CASE WHEN (CASE WHEN c.tipo_recargo_contratoalquiler=1 THEN (c.montoactual_contratoalquiler*c.recargo_contratoalquiler/100)*date_part('day',current_date-(c.proximocobro_contratoalquiler+(c.diavencimiento_contratoalquiler-1||' day')::interval)) WHEN c.tipo_recargo_contratoalquiler=2 THEN c.recargo_contratoalquiler*date_part('day',current_date-(c.proximocobro_contratoalquiler+(c.diavencimiento_contratoalquiler-1||' day')::interval)) END)>0 THEN 1 ELSE 0 END)+"
                +"(CASE WHEN COALESCE(i.montoExpensas_inmueble,0)>0 THEN 1 ELSE 0 END)+(CASE WHEN COALESCE(i.montoMunicipal_inmueble,0)>0 THEN 1 ELSE 0 END)+(CASE WHEN COALESCE(i.montoEMOS_inmueble,0)>0 THEN 1 ELSE 0 END)+(CASE WHEN COALESCE(c.saldo_contratoalquiler,0)>0 THEN 1 ELSE 0 END) "
                +"FROM inmobiliaria.contratoalquiler c JOIN inmobiliaria.inmueble i ON i.id_inmueble=c.id_inmueble_contratoalquiler WHERE c.proximocobro_contratoalquiler IS NOT NULL ORDER BY c.id_contratoalquiler LIMIT 1";
        try(Connection c=provider.getConnection();Statement s=c.createStatement();ResultSet r=s.executeQuery(sql)){if(!r.next())throw new SQLException("Sin contrato de prueba");id=r.getInt(1);tipo=r.getString(2);direccion=r.getString(3);expectedItems=r.getInt(4);}
        PreparacionReciboAlquilerDTO result=new PreparacionReciboAlquilerService(new JdbcPreparacionReciboAlquilerDAO(),new JdbcTransactionManager(provider)).preparar(id);
        equal(id,result.getIdContrato(),"contrato");equal(tipo,result.getTipoInmueble(),"tipo");if(!result.getDireccion().startsWith(direccion))throw new AssertionError("dirección");equal(expectedItems,result.getItems().size(),"ítems");
        for(int i=0;i<result.getItems().size();i++){BigDecimal amount=result.getItems().get(i).getMonto();if(amount==null)throw new AssertionError("Monto nulo");}
        System.out.println("PreparacionReciboAlquilerIntegrationTest: OK (solo lectura)");
    }
    private static void guard(Connection c)throws SQLException{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT current_database()")){r.next();if(!r.getString(1).endsWith("_pruebas"))throw new SQLException("Base inválida");}}
    private static void equal(Object expected,Object actual,String label){if(!expected.equals(actual))throw new AssertionError(label+": "+expected+" != "+actual);}
}
