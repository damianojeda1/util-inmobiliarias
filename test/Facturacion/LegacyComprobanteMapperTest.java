package Facturacion;

import Objetos.Comprobante;import Objetos.Tripla;import inmobiliaria.facturacion.dto.*;import java.math.BigDecimal;import java.sql.Date;import java.time.LocalDate;import java.util.LinkedList;
public final class LegacyComprobanteMapperTest{
 public static void main(String[]a){mapsRentalWithoutFloatDrift();mapsGeneral();mapsLiquidationSource();System.out.println("LegacyComprobanteMapperTest: OK");}
 static void mapsRentalWithoutFloatDrift(){Comprobante c=base();LinkedList<Tripla> items=new LinkedList<Tripla>();items.add(new Tripla(Date.valueOf("2026-12-01"),"Alquiler","10.50"));c.setItemComprobante(items);LinkedList<Tripla> services=new LinkedList<Tripla>();services.add(new Tripla(1,3,null));c.setServicios(services);ReciboAlquilerDTO d=new LegacyComprobanteMapper().reciboAlquiler(c,7);eq(new BigDecimal("10.5"),d.getTotal(),"total");eq(LocalDate.of(2026,12,1),d.getItems().get(0).getFecha(),"fecha");eq(3,d.getServicios().get(0).getIdServicio(),"servicio");eq(1,d.getServicios().get(0).getEstado(),"estado");}
 static void mapsGeneral(){ReciboGeneralDTO d=new LegacyComprobanteMapper().reciboGeneral(base(),7);eq(4,d.getIdCliente(),"cliente");eq("Efectivo",d.getPagos().get(0).getTipo(),"pago");}
 static void mapsLiquidationSource(){LiquidacionDTO d=new LegacyComprobanteMapper().liquidacion(base(),7,19);eq(19,d.getIdReciboOrigen(),"origen");}
 static Comprobante base(){Comprobante c=new Comprobante();c.setNumeroComprobante(2);c.setFechaComprobante(Date.valueOf("2026-12-02"));c.setTotalComprobante(10.5f);c.setClienteComprobante(4);c.setTipoComprobante("Recibo X");c.setObservacion("Concepto");LinkedList<Tripla> p=new LinkedList<Tripla>();p.add(new Tripla("Efectivo","10.50",null));c.setPagoComprobante(p);LinkedList<Tripla> i=new LinkedList<Tripla>();i.add(new Tripla(Date.valueOf("2026-12-02"),"Concepto","10.50"));c.setItemComprobante(i);c.setServicios(new LinkedList<Tripla>());return c;}
 static void eq(Object e,Object a,String m){if(e==null?a!=null:!e.equals(a))throw new AssertionError(m+": "+e+" != "+a);}
}
