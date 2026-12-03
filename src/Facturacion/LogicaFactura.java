package Facturacion;

import Objetos.Comprobante;
import inmobiliaria.facturacion.dao.JdbcLiquidacionDAO;
import inmobiliaria.facturacion.dao.JdbcReciboAlquilerDAO;
import inmobiliaria.facturacion.dao.JdbcReciboGeneralDAO;
import inmobiliaria.facturacion.service.FacturacionException;
import inmobiliaria.facturacion.service.LiquidacionService;
import inmobiliaria.facturacion.service.ReciboAlquilerService;
import inmobiliaria.facturacion.service.ReciboGeneralService;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;

/** Fachada compatible; las emisiones se ejecutan en Services transaccionales. */
public class LogicaFactura {
    private final Comprobante comprobante;
    private final LegacyComprobanteMapper mapper;
    private final ReciboAlquilerService reciboAlquilerService;
    private final ReciboGeneralService reciboGeneralService;
    private final LiquidacionService liquidacionService;

    public LogicaFactura(Comprobante objetoComprobante) {
        this(objetoComprobante,new LegacyComprobanteMapper(),
                new ReciboAlquilerService(new JdbcReciboAlquilerDAO(),tx()),
                new ReciboGeneralService(new JdbcReciboGeneralDAO(),tx()),
                new LiquidacionService(new JdbcLiquidacionDAO(),tx()));
    }
    LogicaFactura(Comprobante c,LegacyComprobanteMapper m,ReciboAlquilerService a,
            ReciboGeneralService g,LiquidacionService l){
        if(c==null||m==null||a==null||g==null||l==null)throw new IllegalArgumentException();
        comprobante=c;mapper=m;reciboAlquilerService=a;reciboGeneralService=g;liquidacionService=l;
    }
    private static JdbcTransactionManager tx(){return new JdbcTransactionManager(new LegacyConnectionProvider());}
    public void guardarFactura(){try{comprobante.setIdComprobante(reciboAlquilerService.emitir(mapper.reciboAlquiler(comprobante,vendedor())));}catch(FacturacionException|RuntimeException e){throw failure("recibo de alquiler",e);}}
    public void guardarRecibo(){try{comprobante.setIdComprobante(reciboGeneralService.emitir(mapper.reciboGeneral(comprobante,vendedor())));}catch(FacturacionException|RuntimeException e){throw failure("Recibo X",e);}}
    public void guardarLiquidacion(int idCompAlquiler,int idCompRelacionado){try{comprobante.setIdComprobante(liquidacionService.emitir(mapper.liquidacion(comprobante,vendedor(),idCompRelacionado)));}catch(FacturacionException|RuntimeException e){throw failure("liquidación",e);}}
    private int vendedor(){Integer id=Datos.Macros.getID_PERSONA();if(id==null||id.intValue()<=0)throw new LegacyFacturacionException("No hay un vendedor identificado");return id.intValue();}
    private LegacyFacturacionException failure(String type,Throwable cause){return cause instanceof LegacyFacturacionException?(LegacyFacturacionException)cause:new LegacyFacturacionException("No se pudo emitir "+type+". No se aplicaron cambios.",cause);}
}
