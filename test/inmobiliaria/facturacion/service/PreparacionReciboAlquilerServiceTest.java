package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.PreparacionReciboAlquilerDAO;
import inmobiliaria.facturacion.dto.DatosPreparacionReciboAlquilerDTO;
import inmobiliaria.facturacion.dto.PreparacionReciboAlquilerDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;

public final class PreparacionReciboAlquilerServiceTest {
    public static void main(String[] args) throws Exception {
        final Spy spy=new Spy(); PreparacionReciboAlquilerDAO dao=new PreparacionReciboAlquilerDAO(){
            public DatosPreparacionReciboAlquilerDTO findByContract(Connection c,int id){
                return new DatosPreparacionReciboAlquilerDTO(id,"Departamento","San Martín 1","2","B",
                        "Ana","123",new BigDecimal("100.50"),new BigDecimal("5.25"),
                        new BigDecimal("10"),new BigDecimal("20"),new BigDecimal("30"),
                        new BigDecimal("4"),LocalDate.of(2026,2,1),3,24);
            }};
        PreparacionReciboAlquilerService service=new PreparacionReciboAlquilerService(dao,
                new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){return spy.connection();}public boolean closeAfterUse(){return false;}}));
        PreparacionReciboAlquilerDTO result=service.preparar(7);
        equal("San Martín 1 Piso:2-B",result.getDireccion(),"dirección");
        equal(6,result.getItems().size(),"ítems");
        equal("Alquiler del mes 2 del 2026  3/24",result.getItems().get(0).getDescripcion(),"alquiler");
        equal(new BigDecimal("-4"),result.getItems().get(5).getMonto(),"saldo");
        if(!spy.commit)throw new AssertionError("Sin commit");
        try{service.preparar(0);throw new AssertionError("Aceptó ID inválido");}catch(FacturacionException expected){}
        System.out.println("PreparacionReciboAlquilerServiceTest: OK");
    }
    private static final class Spy implements InvocationHandler{
        boolean auto=true,commit;Connection connection(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}
        public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if("getAutoCommit".equals(n))return auto;if("setAutoCommit".equals(n)){auto=(Boolean)a[0];return null;}if("commit".equals(n)){commit=true;return null;}if("rollback".equals(n)||"close".equals(n))return null;if("isClosed".equals(n))return false;throw new UnsupportedOperationException(n);}
    }
    private static void equal(Object expected,Object actual,String label){if(!expected.equals(actual))throw new AssertionError(label+": "+expected+" != "+actual);}
}
