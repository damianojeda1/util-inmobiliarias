package Listados;

import Datos.Procedimientos;
import Objetos.Tripla;
import ProcedimientosSQL.SqlMetodo;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;
import inmobiliaria.servicio.dao.jdbc.JdbcServicioComprobanteDAO;
import inmobiliaria.servicio.dto.ComprobanteServiciosDTO;
import inmobiliaria.servicio.service.ServicioComprobanteException;
import inmobiliaria.servicio.service.ServicioComprobanteService;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class PresentacionServicios extends javax.swing.JFrame {
    private final ServicioComprobanteService servicioService=new ServicioComprobanteService(
            new JdbcServicioComprobanteDAO(),new JdbcTransactionManager(new LegacyConnectionProvider()));
    private List<ComprobanteServiciosDTO> comprobantes=new ArrayList<ComprobanteServiciosDTO>();
    private static final DateTimeFormatter DATE_FORMAT=DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PresentacionServicios() {
        initComponents();
        setIconImage(new ImageIcon(getClass().getResource("/Recursos/Imagenes/Iconos/DG.png")).getImage());
    }
    
    int idContrato;
    
    public void mostrar(Integer idContrato){
        this.idContrato = idContrato;
        llenarTabla();
        setVisible(true);
    }
    
        
    private void llenarTabla(){
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblComprobantes.getModel();         
        while(modelo.getRowCount()>0)modelo.removeRow(0);              
        
        try {
            comprobantes=servicioService.listar(idContrato);
            for(ComprobanteServiciosDTO comprobante:comprobantes){
                modelo.addRow(new Object[]{new Tripla(comprobante.getIdComprobante(),comprobante.getTipo(),comprobante.getFecha()==null?"":DATE_FORMAT.format(comprobante.getFecha())),comprobante.getTipo()+"  0001-"+Procedimientos.completaConCero(Integer.toString(comprobante.getNumero()),8),new Tripla(comprobante.getCantidadPendiente(),null,comprobante.getResumen())});
            }
            limpiarChecks();
        } catch (ServicioComprobanteException ex) {
            Datos.Procedimientos.escribirEnLog("Error al listar servicios: "+ex);
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Servicios",JOptionPane.WARNING_MESSAGE);
        } 
    }
    
    private Tripla servicios(int id){
        for(ComprobanteServiciosDTO c:comprobantes)if(c.getIdComprobante()==id){chkMunicipal.setSelected(c.estado(1));chkEmos.setSelected(c.estado(2));chkExpensas.setSelected(c.estado(3));return new Tripla(c.getCantidadPendiente(),null,c.getResumen());}
        limpiarChecks();return null;
    }

    private void limpiarChecks(){chkMunicipal.setSelected(false);chkEmos.setSelected(false);chkExpensas.setSelected(false);}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new org.edisoncor.gui.panel.Panel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblComprobantes = new javax.swing.JTable();
        btnServicios = new org.edisoncor.gui.button.ButtonAction();
        chkExpensas = new javax.swing.JCheckBox();
        chkMunicipal = new javax.swing.JCheckBox();
        chkEmos = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Presentación de servicios");
        setResizable(false);

        panel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/fondo1.jpg"))); // NOI18N

        tblComprobantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Fecha", "Comprobante", "Debe"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblComprobantes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                tblComprobantesMouseReleased(evt);
            }
        });
        jScrollPane2.setViewportView(tblComprobantes);
        if (tblComprobantes.getColumnModel().getColumnCount() > 0) {
            tblComprobantes.getColumnModel().getColumn(1).setPreferredWidth(150);
            tblComprobantes.getColumnModel().getColumn(2).setPreferredWidth(300);
        }

        btnServicios.setText("Presentar Servicios");
        btnServicios.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnServiciosMousePressed(evt);
            }
        });

        chkExpensas.setForeground(new java.awt.Color(255, 255, 255));
        chkExpensas.setSelected(true);
        chkExpensas.setText("EXPENSAS");
        chkExpensas.setOpaque(false);

        chkMunicipal.setForeground(new java.awt.Color(255, 255, 255));
        chkMunicipal.setSelected(true);
        chkMunicipal.setText("MUNICIPAL");
        chkMunicipal.setOpaque(false);

        chkEmos.setForeground(new java.awt.Color(255, 255, 255));
        chkEmos.setSelected(true);
        chkEmos.setText("EMOS");
        chkEmos.setOpaque(false);

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 651, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(chkExpensas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(chkMunicipal)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(chkEmos)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnServicios, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 338, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnServicios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkExpensas)
                    .addComponent(chkMunicipal)
                    .addComponent(chkEmos))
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

    private void btnServiciosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnServiciosMousePressed
        int fila = tblComprobantes.getSelectedRow();
        if (fila > -1){            
            int id = (Integer) (((Tripla) tblComprobantes.getValueAt(tblComprobantes.getSelectedRow(), 0)).getPrimero());
            try{servicioService.actualizar(id,chkMunicipal.isSelected(),chkEmos.isSelected(),chkExpensas.isSelected());JOptionPane.showMessageDialog(this,"Presentacion de servicios actualizada");llenarTabla();Datos.Instancias.getInstance().listaContratos.llenarTablaContratosA();}
            catch(ServicioComprobanteException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Servicios",JOptionPane.WARNING_MESSAGE);}
        }
    }//GEN-LAST:event_btnServiciosMousePressed

    private void tblComprobantesMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprobantesMouseReleased
        if (tblComprobantes.getSelectedRow()>=0){
            int id = (Integer) (((Tripla) tblComprobantes.getValueAt(tblComprobantes.getSelectedRow(), 0)).getPrimero());
            servicios(id);
        }
    }//GEN-LAST:event_tblComprobantesMouseReleased

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private org.edisoncor.gui.button.ButtonAction btnServicios;
    private javax.swing.JCheckBox chkEmos;
    private javax.swing.JCheckBox chkExpensas;
    private javax.swing.JCheckBox chkMunicipal;
    private javax.swing.JScrollPane jScrollPane2;
    private org.edisoncor.gui.panel.Panel panel1;
    private javax.swing.JTable tblComprobantes;
    // End of variables declaration//GEN-END:variables
}
