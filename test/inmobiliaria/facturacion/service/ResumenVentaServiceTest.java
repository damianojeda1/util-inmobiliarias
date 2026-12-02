package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ResumenVentaDAO;
import inmobiliaria.facturacion.dto.*;
import inmobiliaria.infraestructura.jdbc.*;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.*;

public final class ResumenVentaServiceTest {
 public static void main(String[]a)throws Exception{final Dao d=new Dao();final Spy s=new Spy();ResumenVentaService v=new ResumenVentaService(d,new JdbcTransactionManager(new ConnectionProvider(){public Connection getConnection(){return s.c();}public boolean closeAfterUse(){return false;}}));LocalDate x=LocalDate.of(2026,1,1),y=LocalDate.of(2026,1,31);List<ResumenVentaDTO> r=v.consultar(x,y);eq(x,d.x,"desde");eq(y,d.y,"hasta");eq(new BigDecimal("10.25"),r.get(0).getTotal(),"total");eq(1,r.get(0).getPagos().size(),"pagos");if(!s.commit)throw new AssertionError("sin commit");try{v.consultar(y,x);throw new AssertionError();}catch(FacturacionException e){}System.out.println("ResumenVentaServiceTest: OK");}
 static final class Dao implements ResumenVentaDAO{LocalDate x,y;public List<ResumenVentaDTO> findApprovedBetween(Connection c,LocalDate a,LocalDate b){x=a;y=b;return Collections.singletonList(new ResumenVentaDTO(1,2,"Recibo X",new BigDecimal("10.25"),a,Collections.singletonList(new PagoImpresionDTO("Efectivo",new BigDecimal("10.25")))));}}
 static final class Spy implements InvocationHandler{boolean auto=true,commit;Connection c(){return(Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},this);}public Object invoke(Object p,Method m,Object[]a){String n=m.getName();if(n.equals("getAutoCommit"))return auto;if(n.equals("setAutoCommit")){auto=(Boolean)a[0];return null;}if(n.equals("commit")){commit=true;return null;}if(n.equals("rollback")||n.equals("close"))return null;if(n.equals("isClosed"))return false;throw new UnsupportedOperationException(n);}}
 static void eq(Object e,Object a,String m){if(!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
