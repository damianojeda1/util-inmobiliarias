
package Facturacion.Impresion;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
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
import com.itextpdf.text.pdf.draw.LineSeparator;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import inmobiliaria.facturacion.dao.jdbc.JdbcImpresionComprobanteDAO;
import inmobiliaria.facturacion.dto.*;
import inmobiliaria.facturacion.service.ImpresionComprobanteService;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author Damian
 */
public class ImpresionComprobante {
    private final ImpresionComprobanteService impresionService =
            new ImpresionComprobanteService(new JdbcImpresionComprobanteDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    public void imprimirDB(int idComprobante) {
        try {
            java.awt.Desktop.getDesktop().open(generarPdfAlquiler(idComprobante));
        } catch (Exception ex) {
            Datos.Procedimientos.escribirEnLog("Error al imprimir comprobante de alquiler: " + ex);
        }
    }

    public File generarPdfAlquiler(int idComprobante) throws Exception {
        ComprobanteAlquilerImpresionDTO comprobante =
                impresionService.obtenerAlquiler(idComprobante);
        String numero = "Nº 0001-" + Datos.Procedimientos.completaConCero(
                String.valueOf(comprobante.getNumero()), 8);
        String fechaVisible = comprobante.getFecha().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String fechaArchivo = comprobante.getFecha().format(
                DateTimeFormatter.ofPattern("ddMMyyyy"));
        String prefijo = "Liquidacion".equals(comprobante.getTipo())
                ? "Liquidacion" : "ReciboAlquiler";
        String imagen = "Liquidacion".equals(comprobante.getTipo())
                ? "liquidacion" : "titular";
        String nombre = prefijo + "-" + comprobante.getNumero() + "-"
                + fechaArchivo + ".pdf";
        String subCarpeta = comprobante.getFecha().format(
                DateTimeFormatter.ofPattern("MM-yyyy"));
        File folder = new File(System.getProperty("user.home")
                + "/Reportes/Comprobantes/" + subCarpeta);
        Files.createDirectories(folder.toPath());
        File archivo = new File(folder, nombre);
        Document documento = new Document(PageSize.A4, 36f, 36f, 10f, 36f);
        try (FileOutputStream salida = new FileOutputStream(archivo)) {
            PdfWriter.getInstance(documento, salida).setInitialLeading(20);
            documento.open();
            escribirCopiaAlquiler(documento, "ORIGINAL", imagen, numero,
                    fechaVisible, comprobante);
            LineSeparator separador = new LineSeparator();
            documento.add(new Chunk(separador));
            escribirCopiaAlquiler(documento, "DUPLICADO", imagen, numero,
                    fechaVisible, comprobante);
            documento.close();
        }
        return archivo;
    }

    private void escribirCopiaAlquiler(Document documento, String copia, String imagen,
            String numero, String fechaVisible, ComprobanteAlquilerImpresionDTO comprobante)
            throws Exception {
        Paragraph titulo = new Paragraph(copia);
        titulo.setAlignment(Element.ALIGN_CENTER);
        documento.add(titulo);
        Image foto = Image.getInstance(ImpresionComprobante.class.getResource(imagen + ".png"));
        foto.scaleToFit(524, 100);
        documento.add(foto);
        Paragraph nroFecha = new Paragraph(numero + "                    " + fechaVisible,
                FontFactory.getFont("arial", 12, Font.BOLD, BaseColor.BLACK));
        nroFecha.setAlignment(Element.ALIGN_RIGHT);
        documento.add(nroFecha);
        documento.add(new Paragraph(datosPersonales(comprobante),
                FontFactory.getFont("arial", 11)));
        documento.add(new Paragraph(" "));
        PdfPTable tabla = new PdfPTable(3);
        tabla.setWidths(new float[] {0.6f, 1.5f, 1f});
        tabla.addCell(celdaCabecera("Fecha")); tabla.addCell(celdaCabecera("Descripción"));
        tabla.addCell(celdaCabecera("Monto"));
        for (LineaImpresionDTO item : comprobante.getItems()) {
            tabla.addCell(new Phrase(item.getFecha().toString(), FontFactory.getFont("arial", 11)));
            tabla.addCell(new Phrase(item.getDescripcion(), FontFactory.getFont("arial", 11)));
            PdfPCell monto = new PdfPCell(new Phrase(item.getMonto().toPlainString(),
                    FontFactory.getFont("arial", 11)));
            monto.setHorizontalAlignment(Element.ALIGN_RIGHT); tabla.addCell(monto);
        }
        tabla.setWidthPercentage(100); documento.add(tabla);
        Paragraph totales = new Paragraph(totales(comprobante),
                FontFactory.getFont("arial", 11, Font.NORMAL, BaseColor.BLACK));
        totales.setAlignment(Element.ALIGN_RIGHT); documento.add(totales);
        if (comprobante.getObservacion() != null
                && !comprobante.getObservacion().trim().isEmpty()
                && !"null".equals(comprobante.getObservacion())) {
            documento.add(new Paragraph("OBS: " + comprobante.getObservacion(),
                    FontFactory.getFont("arial", 9)));
        }
        documento.add(new Paragraph(" ")); documento.add(new Paragraph(" "));
        Paragraph firma = new Paragraph("_________________\nFIRMA");
        firma.setAlignment(Element.ALIGN_CENTER); documento.add(firma);
    }

    private PdfPCell celdaCabecera(String texto) {
        PdfPCell cell = new PdfPCell(new Phrase(texto,
                FontFactory.getFont("arial", 11, Font.BOLD, BaseColor.BLACK)));
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    private String datosPersonales(ComprobanteAlquilerImpresionDTO c) {
        PersonaImpresionDTO persona = "Liquidacion".equals(c.getTipo())
                ? c.getPropietario() : c.getInquilino();
        String base = c.getInmueble() + "\n" + persona.getNombre().replace("|", "").trim()
                + " " + persona.getTipoDocumento() + ": " + persona.getNumeroDocumento();
        return "Liquidacion".equals(c.getTipo())
                ? base + "\n" + persona.getCiudad() + " " + persona.getProvincia()
                : base + "\nA cuenta y orden de "
                + c.getPropietario().getNombre().replace("|", "").trim() + " "
                + c.getPropietario().getTipoDocumento() + ": "
                + c.getPropietario().getNumeroDocumento();
    }

    private String totales(ComprobanteAlquilerImpresionDTO c) {
        StringBuilder text = new StringBuilder("Total: $")
                .append(c.getTotal().toPlainString()).append(" - \n");
        BigDecimal paid = BigDecimal.ZERO; boolean currentAccount = false;
        for (PagoImpresionDTO pago : c.getPagos()) {
            if ("Cuenta Corriente".equals(pago.getTipo())) currentAccount = true;
            else { text.append(pago.getTipo()).append(": $")
                    .append(pago.getMonto().toPlainString()).append(" - ");
                paid = paid.add(pago.getMonto()); }
        }
        if (currentAccount) text.append("Cuenta Corriente: $")
                .append(c.getTotal().subtract(paid).toPlainString());
        return text.toString();
    }

    public void imprimirReciboDB(int idComprobante) {
        try {
            java.awt.Desktop.getDesktop().open(generarPdfGeneral(idComprobante));
        } catch (Exception ex) {
            Datos.Procedimientos.escribirEnLog("Error al imprimir recibo general: " + ex);
        }
    }

    public File generarPdfGeneral(int idComprobante) throws Exception {
        ComprobanteGeneralImpresionDTO comprobante =
                impresionService.obtenerGeneral(idComprobante);
        String fechaVisible = comprobante.getFecha().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String fechaArchivo = comprobante.getFecha().format(
                DateTimeFormatter.ofPattern("ddMMyyyy"));
        String nombre = "Recibo-" + comprobante.getNumero() + "-"
                + fechaArchivo + ".pdf";
        File folder = new File(System.getProperty("user.home")
                + "/Reportes/Comprobantes/" + fechaArchivo);
        Files.createDirectories(folder.toPath());
        File archivo = new File(folder, nombre);
        Document documento = new Document(PageSize.A4, 36f, 36f, 16f, 36f);
        try (FileOutputStream salida = new FileOutputStream(archivo)) {
            PdfWriter.getInstance(documento, salida).setInitialLeading(20);
            documento.open();
            escribirReciboGeneral(documento, "ORIGINAL", fechaVisible, comprobante);
            int lineas = comprobante.getConcepto().length() / 79;
            for (int i = 0; i < 3 - lineas; i++) documento.add(new Paragraph(" "));
            documento.add(new Chunk(new LineSeparator()));
            escribirReciboGeneral(documento, "DUPLICADO", fechaVisible, comprobante);
            documento.close();
        }
        return archivo;
    }

    private void escribirReciboGeneral(Document documento, String copia,
            String fechaVisible, ComprobanteGeneralImpresionDTO comprobante)
            throws Exception {
        Paragraph titulo = new Paragraph(copia);
        titulo.setAlignment(Element.ALIGN_CENTER);
        documento.add(titulo);
        Image foto = Image.getInstance(ImpresionComprobante.class.getResource("recibo.png"));
        foto.scaleToFit(524, 100);
        documento.add(foto);
        Paragraph nroFecha = new Paragraph(comprobante.getNumero()
                + "                    " + fechaVisible,
                FontFactory.getFont("arial", 12, Font.BOLD, BaseColor.BLACK));
        nroFecha.setAlignment(Element.ALIGN_RIGHT);
        documento.add(nroFecha);
        String importeLetras = Datos.NumeroALetra.NumeroALetra(
                comprobante.getTotal().toPlainString());
        if (comprobante.getIdCliente() == 1) {
            documento.add(new Paragraph("Recibí la suma de " + importeLetras));
        } else {
            documento.add(new Paragraph("Recibí de " + comprobante.getNombreCliente()
                    + "  DNI/CUIT: " + comprobante.getDocumentoCliente() + "\n"
                    + comprobante.getDireccionCliente(), FontFactory.getFont("arial", 11)));
            documento.add(new Paragraph("La suma de " + importeLetras));
        }
        documento.add(new Paragraph("En concepto de:"));
        documento.add(new Paragraph("               " + comprobante.getConcepto()));
        Paragraph totales = new Paragraph(totalesGeneral(comprobante),
                FontFactory.getFont("arial", 11, Font.NORMAL, BaseColor.BLACK));
        totales.setAlignment(Element.ALIGN_RIGHT);
        documento.add(totales);
        documento.add(new Paragraph(" "));
        documento.add(new Paragraph(" "));
        documento.add(new Paragraph(" "));
        Paragraph firma = new Paragraph("_________________\nFIRMA");
        firma.setAlignment(Element.ALIGN_CENTER);
        documento.add(firma);
    }

    private String totalesGeneral(ComprobanteGeneralImpresionDTO comprobante) {
        StringBuilder texto = new StringBuilder("Total: $")
                .append(comprobante.getTotal().toPlainString()).append(" - \n");
        BigDecimal pagado = BigDecimal.ZERO;
        boolean cuentaCorriente = false;
        for (PagoImpresionDTO pago : comprobante.getPagos()) {
            if ("Cuenta Corriente".equals(pago.getTipo())) {
                cuentaCorriente = true;
            } else {
                texto.append(pago.getTipo()).append(": $")
                        .append(pago.getMonto().toPlainString()).append(" - ");
                pagado = pagado.add(pago.getMonto());
            }
        }
        if (cuentaCorriente) texto.append("Cuenta Corriente: $")
                .append(comprobante.getTotal().subtract(pagado).toPlainString());
        return texto.toString();
    }

}
