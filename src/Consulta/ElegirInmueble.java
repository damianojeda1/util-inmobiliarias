package Consulta;

import Objetos.Tripla;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;
import inmobiliaria.inmueble.dao.jdbc.JdbcSelectorInmuebleDAO;
import inmobiliaria.inmueble.dto.InmuebleSeleccionDTO;
import inmobiliaria.inmueble.service.SelectorInmuebleException;
import inmobiliaria.inmueble.service.SelectorInmuebleService;
import java.util.List;
import javax.swing.JOptionPane;


public class ElegirInmueble extends javax.swing.JDialog {

    String estado;
    public Tripla seleccionado;
    private final SelectorInmuebleService selectorInmuebleService =
            new SelectorInmuebleService(new JdbcSelectorInmuebleDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    
    public ElegirInmueble(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), "Cancel");
        
        getRootPane().getActionMap().put("Cancel", new javax.swing.AbstractAction(){
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e)
            {
                dispose();
            }
        });
    }
    
    public void mostrar(String tipo){
        this.estado = tipo;
        seleccionado = null;
        listarInmuebles();
        setVisible(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new org.edisoncor.gui.panel.Panel();
        tfInmueble = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblViaje = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Elegir Inmueble");

        panel1.setColorPrimario(new java.awt.Color(0, 102, 102));
        panel1.setColorSecundario(new java.awt.Color(255, 255, 255));
        panel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/fondo2.jpg"))); // NOI18N

        tfInmueble.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        tfInmueble.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tfInmuebleKeyReleased(evt);
            }
        });

        tblViaje.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        tblViaje.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Inmueble", "Dirección"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblViaje.getTableHeader().setReorderingAllowed(false);
        tblViaje.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                tblViajeMousePressed(evt);
            }
        });
        tblViaje.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tblViajeKeyPressed(evt);
            }
        });
        jScrollPane2.setViewportView(tblViaje);
        if (tblViaje.getColumnModel().getColumnCount() > 0) {
            tblViaje.getColumnModel().getColumn(1).setPreferredWidth(300);
        }

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 376, Short.MAX_VALUE)
                    .addComponent(tfInmueble))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tfInmueble, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 552, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void tfInmuebleKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfInmuebleKeyReleased
        listarInmuebles();
    }//GEN-LAST:event_tfInmuebleKeyReleased

    private void tblViajeMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblViajeMousePressed
        if (tblViaje.getSelectedRow()>=0){
            seleccionado = (Tripla) tblViaje.getValueAt(tblViaje.getSelectedRow(), 0);
            dispose();
        }
    }//GEN-LAST:event_tblViajeMousePressed

    private void tblViajeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblViajeKeyPressed
        listarInmuebles();
    }//GEN-LAST:event_tblViajeKeyPressed


    public void listarInmuebles(){
        try {
            List<InmuebleSeleccionDTO> inmuebles =
                    selectorInmuebleService.listar(estado, tfInmueble.getText());
            javax.swing.table.DefaultTableModel model =
                    (javax.swing.table.DefaultTableModel) tblViaje.getModel();
            model.setRowCount(0);
            for (InmuebleSeleccionDTO inmueble : inmuebles) {
                String direccion = inmueble.getDireccionPresentacion();
                model.addRow(new Object[] {
                    new Tripla(inmueble.getId(), direccion, inmueble.getTipo()), direccion
                });
            }
        } catch (SelectorInmuebleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Inmuebles",
                    JOptionPane.WARNING_MESSAGE);
            Datos.Procedimientos.escribirEnLog("Error al listar inmuebles: " + ex);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane2;
    private org.edisoncor.gui.panel.Panel panel1;
    private javax.swing.JTable tblViaje;
    private javax.swing.JTextField tfInmueble;
    // End of variables declaration//GEN-END:variables
}
