package ABM;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.Cursor;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;

public class SeleccionarTipoReajuste extends javax.swing.JDialog {
    public boolean ok;
    public double importeAnterior;
    public double importeCalculado;
    public double importe;
    private BigDecimal importeDecimal;
    public boolean ajustarLuego = false;

    public SeleccionarTipoReajuste(
            java.awt.Frame parent,
            boolean modal,
            java.util.Date fecha,
            double importeAnterior,
            double importeCalculado) {

        this(
                parent,
                modal,
                fecha,
                BigDecimal.valueOf(importeAnterior),
                BigDecimal.valueOf(importeCalculado));
    }
    
    public SeleccionarTipoReajuste(
            java.awt.Frame parent,
            boolean modal,
            java.util.Date fecha,
            BigDecimal importeAnterior,
            BigDecimal importeCalculado) {

        super(parent, modal);

        initComponents();

        this.importeAnterior = importeAnterior.doubleValue();
        this.importeCalculado = importeCalculado.doubleValue();

        ok = false;
        ajustarLuego = false;
        importeDecimal = null;

        lbNuevo.setText(
                "Actualización de alquiler - "
                + new SimpleDateFormat("MM/yyyy").format(fecha));

        tfNuevoImporte.setText(
                importeCalculado
                        .setScale(
                                2,
                                java.math.RoundingMode.HALF_UP)
                        .toPlainString());

        estilizarPantalla(importeAnterior);
        configurarAtajos();
    }  
    

    public BigDecimal getImporteDecimal() {
        return importeDecimal;
    }
    
    private void estilizarPantalla(BigDecimal importeAnterior) {

        final Color verde = new Color(27, 65, 51);
        final Color borde = new Color(205, 215, 210);

        NumberFormat formato = NumberFormat.getNumberInstance(
                new Locale("es", "AR"));

        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);

        setTitle("Actualización de alquiler");
        setResizable(false);

        // Extraer el período del título original
        String periodo = lbNuevo.getText()
                .replace("Actualización de alquiler - ", "");

        // Cabecera compacta
        lbNuevo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbNuevo.setForeground(Color.WHITE);

        lbNuevo.setText(
                "<html>"
                + "<span style='font-size:17px;'>"
                + "<b>Actualización de alquiler</b></span>"
                + "<br>"
                + "<span style='color:#C3D5C9;font-size:12px;'>"
                + "Período " + periodo + "</span>"
                + "<br><br>"
                + "<span style='color:#C3D5C9;font-size:12px;'>"
                + "Importe anterior</span>"
                + "<br>"
                + "<span style='font-size:19px;'>"
                + "<b>$ " + formato.format(importeAnterior) + "</b>"
                + "</span>"
                + "<br><br>"
                + "<span style='color:#C3D5C9;font-size:12px;'>"
                + "Nuevo importe</span>"
                + "</html>");

        // Símbolo monetario
        jLabel21.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        jLabel21.setForeground(Color.WHITE);

        // Campo del nuevo importe
        tfNuevoImporte.setFont(
                new Font("Segoe UI", Font.BOLD, 20));

        tfNuevoImporte.setForeground(verde);
        tfNuevoImporte.setBackground(Color.WHITE);
        tfNuevoImporte.setCaretColor(verde);

        tfNuevoImporte.setHorizontalAlignment(
                SwingConstants.RIGHT);

        tfNuevoImporte.setSelectionColor(
                new Color(207, 232, 218));

        tfNuevoImporte.setSelectedTextColor(verde);

        tfNuevoImporte.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borde),
                        BorderFactory.createEmptyBorder(
                                6, 10, 6, 10)
                )
        );

        tfNuevoImporte.setPreferredSize(
                new Dimension(300, 42));

        // Botones
        btnCambiarDespues.setText("Ajustar luego");
        btnAjustar.setText("Ajustar");

        estilizarBoton(btnCambiarDespues, false);
        estilizarBoton(btnAjustar, true);

        configurarLayoutReajuste();

        pack();
        setLocationRelativeTo(getOwner());

        revalidate();
        repaint();
    }
    
    private void configurarLayoutReajuste() {

        panel1.removeAll();

        panel1.setLayout(
                new java.awt.BorderLayout(0, 14));

        panel1.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 18, 16, 18));

        // Cabecera
        panel1.add(
                lbNuevo,
                java.awt.BorderLayout.NORTH);

        // Campo de importe
        javax.swing.JPanel pnlImporte =
                new javax.swing.JPanel(
                        new java.awt.BorderLayout(8, 0));

        pnlImporte.setOpaque(false);

        pnlImporte.add(
                jLabel21,
                java.awt.BorderLayout.WEST);

        pnlImporte.add(
                tfNuevoImporte,
                java.awt.BorderLayout.CENTER);

        panel1.add(
                pnlImporte,
                java.awt.BorderLayout.CENTER);

        // Botones inferiores
        javax.swing.JPanel pnlBotones =
                new javax.swing.JPanel(
                        new java.awt.GridLayout(1, 2, 12, 0));

        pnlBotones.setOpaque(false);

        pnlBotones.add(btnCambiarDespues);
        pnlBotones.add(btnAjustar);

        panel1.add(
                pnlBotones,
                java.awt.BorderLayout.SOUTH);

        // Asegurar un ancho suficiente
        Dimension preferido = panel1.getPreferredSize();

        panel1.setPreferredSize(
                new Dimension(
                        Math.max(400, preferido.width),
                        preferido.height));

        panel1.revalidate();
    }    
    
    private void estilizarBoton(
            JButton boton, boolean principal) {

        final Color verde = new Color(27, 65, 51);

        final Color fondo = principal
                ? verde
                : new Color(232, 242, 236);

        final Color hover = principal
                ? new Color(39, 88, 69)
                : new Color(207, 232, 218);

        final Color pressed = principal
                ? new Color(18, 48, 37)
                : new Color(180, 210, 192);

        final Color texto = principal
                ? Color.WHITE
                : verde;

        boton.setUI(new BasicButtonUI());

        boton.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        boton.setForeground(texto);
        boton.setBackground(fondo);

        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setFocusPainted(false);
        boton.setBorderPainted(true);
        boton.setRolloverEnabled(true);

        boton.setMargin(new Insets(0, 0, 0, 0));

        boton.setBorder(
                BorderFactory.createLineBorder(
                        principal
                                ? verde
                                : new Color(180, 205, 190)));

        boton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        boton.getModel().addChangeListener(e -> {

            if (!boton.isEnabled()) {

                boton.setBackground(
                        new Color(220, 225, 222));

                boton.setForeground(
                        new Color(130, 140, 135));

            } else {

                boton.setForeground(texto);

                if (boton.getModel().isPressed()) {
                    boton.setBackground(pressed);

                } else if (boton.getModel().isRollover()) {
                    boton.setBackground(hover);

                } else {
                    boton.setBackground(fondo);
                }
            }
        });

        Dimension tamanio = new Dimension(140, 34);

        boton.setMinimumSize(tamanio);
        boton.setPreferredSize(tamanio);
        boton.setMaximumSize(tamanio);
    }    

    private void configurarAtajos() {

        tfNuevoImporte.addActionListener(
                e -> confirmarAjuste());

        getRootPane().getInputMap(
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(
                        javax.swing.KeyStroke.getKeyStroke(
                                java.awt.event.KeyEvent.VK_ESCAPE, 0),
                        "Cancelar");

        getRootPane().getActionMap().put(
                "Cancelar",
                new javax.swing.AbstractAction() {

            @Override
            public void actionPerformed(
                    java.awt.event.ActionEvent e) {

                ok = false;
                ajustarLuego = false;

                importeDecimal = null;

                dispose();
            }
        });
    }    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new org.edisoncor.gui.panel.Panel();
        jLabel21 = new javax.swing.JLabel();
        tfNuevoImporte = new javax.swing.JTextField();
        lbNuevo = new javax.swing.JLabel();
        btnCambiarDespues = new javax.swing.JButton();
        btnAjustar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Actualizar ALQUILER!");

        panel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/fondo1.jpg"))); // NOI18N

        jLabel21.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(255, 255, 255));
        jLabel21.setText("$");

        tfNuevoImporte.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfNuevoImporte.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                tfNuevoImporteFocusGained(evt);
            }
        });

        lbNuevo.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lbNuevo.setForeground(new java.awt.Color(255, 255, 255));
        lbNuevo.setText("Ingrese nuevo importe alquiler");

        btnCambiarDespues.setText("Cambiar despues");
        btnCambiarDespues.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnCambiarDespuesMousePressed(evt);
            }
        });

        btnAjustar.setText("Ajustar");
        btnAjustar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnContinuarMousePressed(evt);
            }
        });

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbNuevo, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 308, Short.MAX_VALUE)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(jLabel21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tfNuevoImporte, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(btnCambiarDespues)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnAjustar)))
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbNuevo)
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tfNuevoImporte, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21))
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCambiarDespues)
                    .addComponent(btnAjustar))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnContinuarMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnContinuarMousePressed
         if (btnAjustar.isEnabled()) {
            confirmarAjuste();
        }
    }//GEN-LAST:event_btnContinuarMousePressed

    private void tfNuevoImporteFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_tfNuevoImporteFocusGained
        tfNuevoImporte.setSelectionStart(0);
        tfNuevoImporte.setSelectionEnd(tfNuevoImporte.getText().length());
    }//GEN-LAST:event_tfNuevoImporteFocusGained

    private void btnCambiarDespuesMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCambiarDespuesMousePressed
        if (!btnCambiarDespues.isEnabled()) {
            return;
        }

        ajustarLuego = true;
        ok = false;

        importeDecimal = null;

        dispose();
    }//GEN-LAST:event_btnCambiarDespuesMousePressed

    private void confirmarAjuste() {

        try {

            BigDecimal nuevoImporte = new BigDecimal(
                    tfNuevoImporte.getText()
                            .trim()
                            .replace(",", "."));

            nuevoImporte = nuevoImporte.setScale(
                    2, java.math.RoundingMode.HALF_UP);

            if (nuevoImporte.signum() <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "El importe debe ser mayor a cero.");

                tfNuevoImporte.requestFocusInWindow();
                tfNuevoImporte.selectAll();

                return;
            }

            importeDecimal = nuevoImporte;
            importe = nuevoImporte.doubleValue();

            ajustarLuego = false;
            ok = true;

            dispose();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese un importe válido.");

            tfNuevoImporte.requestFocusInWindow();
            tfNuevoImporte.selectAll();
        }
    }    
    
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAjustar;
    private javax.swing.JButton btnCambiarDespues;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel lbNuevo;
    private org.edisoncor.gui.panel.Panel panel1;
    private javax.swing.JTextField tfNuevoImporte;
    // End of variables declaration//GEN-END:variables
}
