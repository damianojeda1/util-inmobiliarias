/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Reportes;

import static Datos.Procedimientos.escribirEnLog;
import Objetos.Tripla;
import ProcedimientosSQL.SqlMetodo;
import Reportes.RowCopy;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import inmobiliaria.contabilidad.dao.jdbc.JdbcBalanceCajaDAO;
import inmobiliaria.contabilidad.dto.BalanceCajaDTO;
import inmobiliaria.contabilidad.service.BalanceCajaService;
import inmobiliaria.contabilidad.service.CajaDiariaException;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;
import inmobiliaria.facturacion.dao.jdbc.JdbcResumenVentaDAO;
import inmobiliaria.facturacion.dto.PagoImpresionDTO;
import inmobiliaria.facturacion.dto.ResumenVentaDTO;
import inmobiliaria.facturacion.service.ResumenVentaService;
import inmobiliaria.facturacion.dao.jdbc.JdbcEstadisticaProductoDAO;
import inmobiliaria.facturacion.dto.CategoriaVendidaDTO;
import inmobiliaria.facturacion.dto.EstadisticaProductoDTO;
import inmobiliaria.facturacion.dto.ProductoVendidoDTO;
import inmobiliaria.facturacion.service.EstadisticaProductoService;
import inmobiliaria.facturacion.service.FacturacionException;
import java.awt.Cursor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.LinkedList;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import java.text.NumberFormat;
import java.util.Locale;
import java.io.File;

/**
 *
 * @author Damian
 */
public class Estadisticas extends javax.swing.JDialog {
    int tipo;
    private final BalanceCajaService balanceCajaService = new BalanceCajaService(
            new JdbcBalanceCajaDAO(),
            new JdbcTransactionManager(new LegacyConnectionProvider()));
    private final ResumenVentaService resumenVentaService = new ResumenVentaService(
            new JdbcResumenVentaDAO(),
            new JdbcTransactionManager(new LegacyConnectionProvider()));
    private final EstadisticaProductoService estadisticaProductoService =
            new EstadisticaProductoService(new JdbcEstadisticaProductoDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /**
     * Creates new form FechasResumenVentas
     */
    public Estadisticas(java.awt.Frame parent, boolean modal, int tipo) {
        super(parent, modal);
        initComponents();
        this.setIconImage(new ImageIcon(getClass().getResource("/Recursos/Imagenes/Iconos/DG.png")).getImage());
        this.dtFechaDesde.setDate(new java.util.Date());
        this.dtFechaHasta.setDate(new java.util.Date()); 
        this.tipo = tipo;
    }

    private void estadisticasDeProds(){
        try {
            btnGenerar.setCursor(new Cursor(Cursor.WAIT_CURSOR));
            int row=0;
            HSSFWorkbook workbook=new HSSFWorkbook(new FileInputStream(
                    "src/Reportes/estadisticas/productos.xls"));
            HSSFSheet sheet=workbook.getSheetAt(0);
            LocalDate desde=new java.sql.Date(dtFechaDesde.getDate().getTime()).toLocalDate();
            LocalDate hasta=new java.sql.Date(dtFechaHasta.getDate().getTime()).toLocalDate();
            sheet.getRow(row).getCell(1).setCellValue("ESTADISTICAS EN VENTAS DESDE "
                    +DATE_FORMAT.format(desde)+" HASTA "+DATE_FORMAT.format(hasta));
            EstadisticaProductoDTO estadistica=estadisticaProductoService.consultar(desde,hasta);
            row+=3;
            for(ProductoVendidoDTO producto:estadistica.getProductos()){
                RowCopy.copyRow(workbook,sheet,row,row+1);
                HSSFRow fila=sheet.getRow(row);
                fila.getCell(1).setCellValue(producto.getDescripcion());
                fila.getCell(2).setCellValue(producto.getCantidad().toPlainString());
                row++;
            }
            row+=4;
            BigDecimal total=BigDecimal.ZERO;
            for(CategoriaVendidaDTO categoria:estadistica.getCategorias()){
                RowCopy.copyRow(workbook,sheet,row,row+1);
                HSSFRow fila=sheet.getRow(row);
                fila.getCell(1).setCellValue(categoria.getNombre());
                fila.getCell(2).setCellValue(categoria.getCantidad().toPlainString());
                fila.getCell(3).setCellValue("$"+categoria.getTotal().toPlainString());
                total=total.add(categoria.getTotal());
                row++;
            }
            row+=2;
            sheet.getRow(row).getCell(2).setCellValue("$"+total.setScale(2,
                    java.math.RoundingMode.HALF_UP).toPlainString());
            String fechaDesde=desde.format(DateTimeFormatter.ofPattern("ddMMyyyy"));
            String fechaHasta=hasta.format(DateTimeFormatter.ofPattern("ddMMyyyy"));
            guardarXLS(workbook,"Ventas","EstadisticasProds"+fechaDesde+"-"+fechaHasta+".xls");
        } catch(FacturacionException ex){
            Datos.Procedimientos.escribirEnLog("Estadísticas de productos no disponibles: "+ex);
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Estadísticas de productos",
                    JOptionPane.WARNING_MESSAGE);
        } catch(Exception ex){
            Datos.Procedimientos.escribirEnLog("Impresion estads de prods!! \n"+ex);
        } finally {
            btnGenerar.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }
    
    public static void imprimirMovimientos(String datos, JTable tbl) {

        final BaseColor verdeOscuro = new BaseColor(27, 65, 51);
        final BaseColor texto = new BaseColor(40, 48, 45);
        final BaseColor gris = new BaseColor(90, 103, 96);
        final BaseColor borde = new BaseColor(221, 229, 224);
        final BaseColor alternado = new BaseColor(245, 248, 247);
        final BaseColor liquidacion = new BaseColor(232, 242, 236);
        final BaseColor rojo = new BaseColor(170, 45, 45);
        final BaseColor azul = new BaseColor(54, 95, 142);

        final Font fuenteTitulo = FontFactory.getFont(
                FontFactory.HELVETICA, 17, Font.BOLD, verdeOscuro);

        final Font fuenteCabecera = FontFactory.getFont(
                FontFactory.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);

        final Font fuenteDatos = FontFactory.getFont(
                FontFactory.HELVETICA, 11, Font.NORMAL, texto);

        final Font fuenteNormal = FontFactory.getFont(
                FontFactory.HELVETICA, 9, Font.NORMAL, texto);

        final Font fuenteFecha = FontFactory.getFont(
                FontFactory.HELVETICA, 9, Font.NORMAL, gris);

        final Font fuenteImporte = FontFactory.getFont(
                FontFactory.HELVETICA, 9, Font.BOLD, verdeOscuro);

        final Font fuenteNegativo = FontFactory.getFont(
                FontFactory.HELVETICA, 9, Font.BOLD, rojo);

        final Font fuenteLiquidacion = FontFactory.getFont(
                FontFactory.HELVETICA, 9, Font.BOLD, azul);

        final NumberFormat formatoImporte =
                NumberFormat.getNumberInstance(new Locale("es", "AR"));

        formatoImporte.setMinimumFractionDigits(2);
        formatoImporte.setMaximumFractionDigits(2);

        Document documento = new Document(
                PageSize.A4, 30, 30, 30, 30);

        try {

            if (tbl.getColumnCount() != 4) {
                throw new IllegalArgumentException(
                        "El reporte requiere cuatro columnas.");
            }

            if (tbl.getRowCount() == 0) {
                JOptionPane.showMessageDialog(null,
                        "No hay movimientos para imprimir.");
                return;
            }

            File folder = new File(
                    System.getProperty("user.home")
                    + "/Reportes/Movimientos/");

            if (!folder.isDirectory() && !folder.mkdirs()) {
                throw new IOException(
                        "No se pudo crear la carpeta de reportes.");
            }

            String fechaArchivo =
                    new SimpleDateFormat("yyyyMMdd_HHmmss_SSS")
                            .format(new Date());

            String fecha =
                    new SimpleDateFormat("dd/MM/yyyy")
                            .format(new Date());

            File archivo = new File(
                    folder,
                    "Movimientos_" + fechaArchivo + ".pdf");

            try (FileOutputStream salida =
                    new FileOutputStream(archivo)) {

                PdfWriter.getInstance(documento, salida);

                documento.open();

                try {

                    // =========================================
                    // TÍTULO
                    // =========================================

                    Paragraph titulo = new Paragraph(
                            "MOVIMIENTOS DEL CONTRATO",
                            fuenteTitulo);

                    titulo.setSpacingAfter(4);
                    documento.add(titulo);

                    Paragraph fechaReporte = new Paragraph(
                            "Fecha de emisión: " + fecha,
                            fuenteFecha);

                    fechaReporte.setSpacingAfter(12);
                    documento.add(fechaReporte);

                    // =========================================
                    // INFORMACIÓN DEL CONTRATO
                    // =========================================

                    PdfPTable ficha = new PdfPTable(1);
                    ficha.setWidthPercentage(100);

                    PdfPCell celdaDatos = new PdfPCell(
                            new Phrase(datos, fuenteDatos));

                    celdaDatos.setBackgroundColor(
                            new BaseColor(241, 245, 243));

                    celdaDatos.setBorderColor(borde);
                    celdaDatos.setPadding(12);

                    ficha.addCell(celdaDatos);
                    ficha.setSpacingAfter(14);

                    documento.add(ficha);

                    // =========================================
                    // TABLA DE MOVIMIENTOS
                    // =========================================

                    PdfPTable tabla = new PdfPTable(4);

                    tabla.setWidths(new float[]{
                        0.85f, // Fecha
                        1.35f, // Comprobante
                        2.40f, // Detalle
                        1.20f  // Importe
                    });

                    tabla.setWidthPercentage(100);

                    String[] encabezados = {
                        "Fecha",
                        "Comprobante",
                        "Detalle",
                        "Importe"
                    };

                    for (String encabezado : encabezados) {

                        PdfPCell celda = new PdfPCell(
                                new Phrase(encabezado, fuenteCabecera));

                        celda.setBackgroundColor(verdeOscuro);
                        celda.setBorderColor(verdeOscuro);
                        celda.setPadding(8);

                        celda.setHorizontalAlignment(
                                Element.ALIGN_CENTER);

                        tabla.addCell(celda);
                    }

                    // Repetir encabezados en cada página
                    tabla.setHeaderRows(1);

                    // =========================================
                    // MOVIMIENTOS
                    // =========================================

                    for (int i = 0; i < tbl.getRowCount(); i++) {

                        int filaModelo = tbl.convertRowIndexToModel(i);

                        Object valorFecha =
                                tbl.getModel().getValueAt(filaModelo, 0);

                        Object valorComprobante =
                                tbl.getModel().getValueAt(filaModelo, 1);

                        Object valorDetalle =
                                tbl.getModel().getValueAt(filaModelo, 2);

                        Object valorImporte =
                                tbl.getModel().getValueAt(filaModelo, 3);

                        String fechaMovimiento =
                                valorFecha == null
                                        ? ""
                                        : valorFecha.toString();

                        String tipoComprobante =
                                valorComprobante == null
                                        ? ""
                                        : valorComprobante.toString();

                        String detalle =
                                valorDetalle == null
                                        ? ""
                                        : valorDetalle.toString();

                        BigDecimal importe =
                                obtenerImporteMovimiento(valorImporte);

                        boolean esLiquidacion =
                                "Liquidacion".equalsIgnoreCase(
                                        tipoComprobante)
                                || "Liquidación".equalsIgnoreCase(
                                        tipoComprobante);

                        BaseColor fondo = esLiquidacion
                                ? liquidacion
                                : i % 2 == 0
                                        ? BaseColor.WHITE
                                        : alternado;

                        // Fecha
                        tabla.addCell(crearCeldaMovimiento(
                                fechaMovimiento,
                                fuenteFecha,
                                fondo,
                                borde,
                                Element.ALIGN_CENTER));

                        // Comprobante
                        tabla.addCell(crearCeldaMovimiento(
                                esLiquidacion
                                        ? "Liquidación"
                                        : tipoComprobante,
                                esLiquidacion
                                        ? fuenteLiquidacion
                                        : fuenteNormal,
                                fondo,
                                borde,
                                Element.ALIGN_LEFT));

                        // Detalle
                        tabla.addCell(crearCeldaMovimiento(
                                detalle,
                                fuenteNormal,
                                fondo,
                                borde,
                                Element.ALIGN_LEFT));

                        // Importe
                        tabla.addCell(crearCeldaMovimiento(
                                "$ " + formatoImporte.format(importe),
                                importe.signum() < 0
                                        ? fuenteNegativo
                                        : fuenteImporte,
                                fondo,
                                borde,
                                Element.ALIGN_RIGHT));
                    }

                    documento.add(tabla);

                    // =========================================
                    // PIE DEL REPORTE
                    // =========================================

                    Paragraph pie = new Paragraph(
                            "Util - Gestión Inmobiliaria"
                            + "  |  Movimientos: " + tbl.getRowCount(),
                            fuenteFecha);

                    pie.setSpacingBefore(12);
                    pie.setAlignment(Element.ALIGN_RIGHT);

                    documento.add(pie);

                } finally {

                    documento.close();
                }
            }

            java.awt.Desktop.getDesktop().open(archivo);

        } catch (Exception ex) {

            ex.printStackTrace();

            Datos.Procedimientos.escribirEnLog(
                    "Error al imprimir movimientos: " + ex);

            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo generar el reporte.\n"
                    + ex.getMessage(),
                    "Error de impresión",
                    JOptionPane.ERROR_MESSAGE);
        }
    }   
    
    private static BigDecimal obtenerImporteMovimiento(Object valor) {

        if (valor == null) {
            throw new IllegalArgumentException(
                    "El movimiento no tiene un importe válido.");
        }

        if (valor instanceof BigDecimal) {
            return (BigDecimal) valor;
        }

        if (valor instanceof Number || valor instanceof String) {

            return new BigDecimal(valor.toString().trim());
        }

        throw new IllegalArgumentException(
                "Tipo de importe no reconocido: "
                + valor.getClass().getName());
    }    
    
    public void resumenVentas(){     
        try {
            
            btnGenerar.setCursor(new Cursor(Cursor.WAIT_CURSOR));
            int row = 0;
            HSSFWorkbook workbook = new HSSFWorkbook(new FileInputStream("src/Reportes/estadisticas/resumenventas.xls"));
            HSSFSheet sheet = workbook.getSheetAt(0);           
            
            //FECHA
            String fechaD = new SimpleDateFormat("dd/MM/yyyy").format(this.dtFechaDesde.getDate());
            String fechaH = new SimpleDateFormat("dd/MM/yyyy").format(this.dtFechaHasta.getDate());
            
            sheet.getRow(row).getCell(1).setCellValue("RESUMEN DE VENTAS DESDE "+fechaD+" HASTA "+fechaH);           
            
            row += 2;
            LocalDate desde = new java.sql.Date(dtFechaDesde.getDate().getTime()).toLocalDate();
            LocalDate hasta = new java.sql.Date(dtFechaHasta.getDate().getTime()).toLocalDate();
            BigDecimal totalF = BigDecimal.ZERO;
            BigDecimal totalR = BigDecimal.ZERO;
            for (ResumenVentaDTO venta : resumenVentaService.consultar(desde, hasta)) {
                    RowCopy.copyRow(workbook, sheet, row, row+1);
                    HSSFRow fila = sheet.getRow(row);
                    fila.getCell(1).setCellValue(venta.getTipo());
                    fila.getCell(2).setCellValue(String.valueOf(venta.getNumero()));
                    
                    for (PagoImpresionDTO pago : venta.getPagos()) {
                        if (pago.getTipo().equals("Efectivo"))
                            fila.getCell(4).setCellValue("$"+pago.getMonto().toPlainString());
                        if (pago.getTipo().equals("Cheque"))
                            fila.getCell(5).setCellValue("$"+pago.getMonto().toPlainString());
                        if (pago.getTipo().equals("Tarjeta De Debito"))
                            fila.getCell(6).setCellValue("$"+pago.getMonto().toPlainString());
                        if (pago.getTipo().equals("Tarjeta De Credito"))
                            fila.getCell(7).setCellValue("$"+pago.getMonto().toPlainString());
                        if (pago.getTipo().equals("Cuenta Corriente"))
                            fila.getCell(8).setCellValue("$"+pago.getMonto().toPlainString());
                    }
                    
                    if (venta.getTipo().equals("Recibo X")){
                        fila.getCell(9).setCellValue("$"+venta.getTotal().toPlainString());
                        totalF=totalF.add(venta.getTotal());
                    } else {
                        fila.getCell(9).setCellValue("$-"+venta.getTotal().toPlainString());
                        totalR=totalR.add(venta.getTotal());
                    }
                    fila.getCell(3).setCellValue(DATE_FORMAT.format(venta.getFecha()));
                    row++;
            }
            row += 2;
                
            sheet.getRow(row).getCell(8).setCellValue("$"+totalF.setScale(2,java.math.RoundingMode.HALF_UP).toPlainString());
            row++;
            sheet.getRow(row).getCell(8).setCellValue("$"+totalR.setScale(2,java.math.RoundingMode.HALF_UP).toPlainString());
            row++;
            sheet.getRow(row).getCell(8).setCellValue("$"+totalF.subtract(totalR).setScale(2,java.math.RoundingMode.HALF_UP).toPlainString());

            //GUARDAR
            String fechaDesde = new SimpleDateFormat("ddMMyyyy").format(this.dtFechaDesde.getDate());
            String fechaHasta = new SimpleDateFormat("ddMMyyyy").format(this.dtFechaHasta.getDate());  
                   
            guardarXLS(workbook,"Ventas","ResumenVentas"+fechaDesde+"-"+fechaHasta+".xls");
        }  catch (Exception ex){
            ex.printStackTrace();
            Datos.Procedimientos.escribirEnLog("Impresion resumen ventas!! \n"+ex.toString());
        }  
        btnGenerar.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    }    
    
    private static PdfPCell crearCeldaMovimiento(
            String contenido,
            Font fuente,
            BaseColor fondo,
            BaseColor borde,
            int alineacion) {

        PdfPCell celda = new PdfPCell(
                new Phrase(contenido, fuente));

        celda.setBackgroundColor(fondo);
        celda.setBorderColor(borde);

        celda.setBorderWidth(0.5f);

        celda.setPaddingTop(6);
        celda.setPaddingBottom(6);
        celda.setPaddingLeft(7);
        celda.setPaddingRight(7);

        celda.setHorizontalAlignment(alineacion);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);

        return celda;
    }    
    
    public static void planillaCaja(Date dtCajaDiaria, JTable tblI, JTable tblE, String totalI, String totalE, String total){              
        try {       
            int row = 0;            
            HSSFWorkbook workbook = new HSSFWorkbook(new FileInputStream("src/Reportes/estadisticas/caja.xls"));
            HSSFSheet sheet = workbook.getSheetAt(0);                 

            //FECHA
            String fechaG = new SimpleDateFormat("ddMMyyyy").format(dtCajaDiaria);
            String fecha = new SimpleDateFormat("dd/MM/yyyy").format(dtCajaDiaria);
            sheet.getRow(row).getCell(0).setCellValue("CIERRE DE CAJA DE "+fecha);
            
            row += 4;
            
            //INGRESOS
            for (int i=0; i<tblI.getRowCount(); i++){
                RowCopy.copyRow(workbook, sheet, row, row+1);
                HSSFRow fila = sheet.getRow(row);
                fila.getCell(0).setCellValue(""+tblI.getValueAt(i, 0));
                fila.getCell(4).setCellValue(""+(Float)tblI.getValueAt(i, 2));
                row++;
            }
            
            row += 4;
            
            //EGRESOS
            for (int i=0; i<tblE.getRowCount(); i++){
                RowCopy.copyRow(workbook, sheet, row, row+1);
                HSSFRow fila = sheet.getRow(row);
                fila.getCell(0).setCellValue(""+tblE.getValueAt(i, 1));
                fila.getCell(4).setCellValue(""+(String)((Objetos.Tripla)tblE.getValueAt(i, 0)).getTercero());
                row++;
            }
            
            row += 3;            
            sheet.getRow(row).getCell(4).setCellValue(totalI);
            sheet.getRow(row+1).getCell(4).setCellValue(totalE);
            float tot = Float.parseFloat(total);
            sheet.getRow(row+2).getCell(4).setCellValue(""+tot);              
            
            guardarXLS(workbook,"Caja","ResumenCaja"+fechaG+".xls");

        } catch (Exception e){
            e.printStackTrace();
            escribirEnLog("REPORTE -> planillaCaja - "+e.getMessage());
        }
    }   
    
    private void balanceCaja(){     
        try {
            btnGenerar.setCursor(new Cursor(Cursor.WAIT_CURSOR));
            int row = 0;
            HSSFWorkbook workbook = new HSSFWorkbook(new FileInputStream("src/Reportes/estadisticas/balanceCaja.xls"));
            HSSFSheet sheet = workbook.getSheetAt(0);  
            //FECHA
            String fechaD = new SimpleDateFormat("dd/MM/yyyy").format(this.dtFechaDesde.getDate());
            String fechaH = new SimpleDateFormat("dd/MM/yyyy").format(this.dtFechaHasta.getDate());
            sheet.getRow(row).getCell(1).setCellValue("BALANCE DE CAJAS DESDE "+fechaD+" HASTA "+fechaH);        
            row += 2;
            LocalDate desde = new java.sql.Date(dtFechaDesde.getDate().getTime()).toLocalDate();
            LocalDate hasta = new java.sql.Date(dtFechaHasta.getDate().getTime()).toLocalDate();
            BigDecimal total=BigDecimal.ZERO;
            for (BalanceCajaDTO balance : balanceCajaService.consultar(desde, hasta)) {
                RowCopy.copyRow(workbook, sheet, row, row+1);
                HSSFRow fila = sheet.getRow(row);
                fila.getCell(1).setCellValue(DATE_FORMAT.format(balance.getFecha()));
                fila.getCell(2).setCellValue(balance.getApertura().toPlainString());
                fila.getCell(3).setCellValue(balance.getCierre().toPlainString());
                total = total.add(balance.getDiferencia());
                fila.getCell(4).setCellValue(balance.getDiferencia().toPlainString());
                row++;
            }
            row += 2;
  
            sheet.getRow(row).getCell(4).setCellValue("$"+total.setScale(2,
                    java.math.RoundingMode.HALF_UP).toPlainString());

            //GUARDAR
            String fechaDesde = new SimpleDateFormat("ddMMyyyy").format(this.dtFechaDesde.getDate());
            String fechaHasta = new SimpleDateFormat("ddMMyyyy").format(this.dtFechaHasta.getDate());            
            guardarXLS(workbook,"Balances","BalanceCaja"+fechaDesde+"-"+fechaHasta+".xls");
            btnGenerar.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        } catch (CajaDiariaException ex) {
            Datos.Procedimientos.escribirEnLog("Balance de caja no disponible: " + ex.toString());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Balance de cajas",
                    JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex){
            ex.printStackTrace();
            Datos.Procedimientos.escribirEnLog("Impresion balance caja!! \n"+ex.toString());
        }    
    }    
    
    private static void guardarXLS(HSSFWorkbook libro, String carpeta, String nombre) {
        try  {
            java.io.File folder = new java.io.File(System.getProperty("user.home") + "/Reportes/"+carpeta);
            if (!folder.isDirectory())
                folder.mkdirs(); 

            FileOutputStream elFichero = new FileOutputStream(System.getProperty("user.home") + "/Reportes/"+carpeta+"/"+nombre);
            libro.write(elFichero);

            elFichero.close();  
            

            java.io.File miArchivo = new java.io.File (System.getProperty("user.home") + "/Reportes/"+carpeta+"/"+nombre);
            java.awt.Desktop.getDesktop().open(miArchivo);
            //miArchivo.setReadOnly();
        
        }catch(Exception ex){
            escribirEnLog(ex.toString());
             JOptionPane.showMessageDialog(null, "Su archivo no se ha guardado",
               "Advertencia",JOptionPane.WARNING_MESSAGE);
        }
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jXDatePicker1 = new org.jdesktop.swingx.JXDatePicker();
        panel1 = new org.edisoncor.gui.panel.Panel();
        dtFechaDesde = new org.jdesktop.swingx.JXDatePicker();
        dtFechaHasta = new org.jdesktop.swingx.JXDatePicker();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnGenerar = new org.edisoncor.gui.button.ButtonColoredAction();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Seleccione las fechas");
        setResizable(false);

        panel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/fondo2.jpg"))); // NOI18N

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Indique el intérvalo de fechas que desee");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("*");

        btnGenerar.setText("Generar");
        btnGenerar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnGenerarMousePressed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("para el reporte");

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnGenerar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panel1Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(dtFechaDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(dtFechaHasta, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel1)
                            .addComponent(jLabel4))
                        .addGap(0, 4, Short.MAX_VALUE)))
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 11, Short.MAX_VALUE)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dtFechaDesde, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dtFechaHasta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnGenerar, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnGenerarMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnGenerarMousePressed
        // TODO add your handling code here:
        switch (tipo){
            case 1:  estadisticasDeProds(); break;
            case 2:  resumenVentas(); break;
            case 3:  balanceCaja(); break;
        }
        this.dispose();
    }//GEN-LAST:event_btnGenerarMousePressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private org.edisoncor.gui.button.ButtonColoredAction btnGenerar;
    private org.jdesktop.swingx.JXDatePicker dtFechaDesde;
    private org.jdesktop.swingx.JXDatePicker dtFechaHasta;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private org.jdesktop.swingx.JXDatePicker jXDatePicker1;
    private org.edisoncor.gui.panel.Panel panel1;
    // End of variables declaration//GEN-END:variables
}
