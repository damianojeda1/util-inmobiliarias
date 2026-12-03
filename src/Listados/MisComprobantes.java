package Listados;

import Datos.Instancias;
import Datos.Procedimientos;
import Facturacion.Facturacion;
import Facturacion.Impresion.ImpresionComprobante;
import Objetos.Tripla;
import ProcedimientosSQL.SqlMetodo;
import inmobiliaria.facturacion.dao.jdbc.JdbcAnulacionComprobanteDAO;
import inmobiliaria.facturacion.dao.jdbc.JdbcListadoComprobanteDAO;
import inmobiliaria.facturacion.dto.ComprobanteListadoDTO;
import inmobiliaria.facturacion.service.AnulacionComprobanteService;
import inmobiliaria.facturacion.service.FacturacionException;
import inmobiliaria.facturacion.service.ListadoComprobanteException;
import inmobiliaria.facturacion.service.ListadoComprobanteService;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import org.jdesktop.swingx.JXDatePicker;

public class MisComprobantes extends javax.swing.JFrame {

    private final AnulacionComprobanteService anulacionService =
            new AnulacionComprobanteService(new JdbcAnulacionComprobanteDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    private final ListadoComprobanteService listadoService =
            new ListadoComprobanteService(new JdbcListadoComprobanteDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public MisComprobantes() {

        initComponents();

        this.setIconImage(
                new ImageIcon(
                        getClass().getResource(
                                "/Recursos/Imagenes/Iconos/DG.png"))
                        .getImage());

        filtroComps =
                new TableRowSorter<>(tblComprobantes.getModel());

        tblComprobantes.setRowSorter(filtroComps);

        filtroComps.setRowFilter(null);

        tblComprobantes.setDefaultEditor(Float.class, null);

        // Nueva estética
        estilizarPantalla();
    }
    
    private void estilizarPantalla() {

        estilizarTablaComprobantes();

        estilizarFiltros();

        estilizarBoton(btnImprimirComprobante, 1);
        estilizarBoton(btnCompartirWhatsApp, 3);
        estilizarBoton(btnAnularComp, 2);
        estilizarBoton(btnVerAnulados, 3);

        revalidate();
        repaint();
    }
    
    private void estilizarTablaComprobantes() {

        final Color verdeOscuro = new Color(27, 65, 51);
        final Color texto = new Color(40, 48, 45);
        final Color textoSecundario = new Color(90, 103, 96);

        final Color fondoPar = Color.WHITE;
        final Color fondoImpar = new Color(245, 248, 247);
        final Color seleccion = new Color(207, 232, 218);
        final Color separador = new Color(229, 234, 231);

        final Font fuente =
                new Font("Segoe UI", Font.PLAIN, 14);

        final Font fuenteNegrita =
                new Font("Segoe UI", Font.BOLD, 14);

        final NumberFormat formatoImporte =
                NumberFormat.getNumberInstance(
                        new Locale("es", "AR"));

        formatoImporte.setMinimumFractionDigits(2);
        formatoImporte.setMaximumFractionDigits(2);

        // =========================================
        // CONFIGURACIÓN GENERAL
        // =========================================

        tblComprobantes.setFont(fuente);
        tblComprobantes.setRowHeight(34);
        tblComprobantes.setBackground(Color.WHITE);
        tblComprobantes.setForeground(texto);

        tblComprobantes.setSelectionBackground(seleccion);
        tblComprobantes.setSelectionForeground(verdeOscuro);

        tblComprobantes.setShowVerticalLines(false);
        tblComprobantes.setShowHorizontalLines(true);
        tblComprobantes.setGridColor(separador);

        tblComprobantes.setIntercellSpacing(
                new Dimension(0, 1));

        tblComprobantes.setFillsViewportHeight(true);
        tblComprobantes.setRowSelectionAllowed(true);
        tblComprobantes.setColumnSelectionAllowed(false);

        tblComprobantes.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        // =========================================
        // RENDERER DE CELDAS
        // =========================================

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column);

                int col = table.convertColumnIndexToModel(column);

                setOpaque(true);
                setFont(fuente);
                setForeground(texto);

                setHorizontalAlignment(SwingConstants.LEFT);

                setBorder(
                        BorderFactory.createEmptyBorder(
                                0, 12, 0, 12));

                setBackground(isSelected
                        ? seleccion
                        : row % 2 == 0
                                ? fondoPar
                                : fondoImpar);

                switch (col) {

                    case 0: // Fecha

                        setHorizontalAlignment(
                                SwingConstants.CENTER);

                        setForeground(textoSecundario);

                        if (value instanceof Tripla) {

                            Object fecha =
                                    ((Tripla) value).getTercero();

                            setText(fecha == null
                                    ? ""
                                    : fecha.toString());
                        }

                        break;

                    case 1: // Nombre

                        setFont(fuente);

                        break;

                    case 2: // Comprobante

                        setFont(fuenteNegrita);

                        int filaModelo =
                                table.convertRowIndexToModel(row);

                        Object referencia =
                                table.getModel().getValueAt(
                                        filaModelo, 0);

                        if (referencia instanceof Tripla) {

                            Object tipoObjeto =
                                    ((Tripla) referencia).getSegundo();

                            String tipo = tipoObjeto == null
                                    ? ""
                                    : tipoObjeto.toString().trim();

                            switch (tipo) {

                                case "Recibo de Alquiler":

                                    setForeground(
                                            new Color(39, 103, 73));
                                    break;

                                case "Liquidacion":

                                    setForeground(
                                            new Color(54, 95, 142));
                                    break;

                                case "Recibo X":

                                    setForeground(
                                            new Color(83, 97, 110));
                                    break;
                            }
                        }

                        break;

                    case 3: // Importe

                        setHorizontalAlignment(
                                SwingConstants.RIGHT);

                        setFont(fuenteNegrita);
                        setForeground(verdeOscuro);

                        if (value instanceof Number) {

                            Number importe = (Number) value;

                            setText("$ " +
                                    formatoImporte.format(importe));

                            if (importe.doubleValue() < 0) {

                                setForeground(
                                        new Color(170, 45, 45));
                            }
                        }

                        break;
                }

                // Tooltip si el texto no entra
                setToolTipText(
                        getPreferredSize().width
                        > table.getColumnModel()
                               .getColumn(column).getWidth()
                        ? getText()
                        : null);

                return this;
            }
        };

        tblComprobantes.setDefaultRenderer(
                Object.class, renderer);

        tblComprobantes.setDefaultRenderer(
                String.class, renderer);

        tblComprobantes.setDefaultRenderer(
                Number.class, renderer);

        tblComprobantes.setDefaultRenderer(
                Float.class, renderer);

        tblComprobantes.setDefaultRenderer(
                Double.class, renderer);

        tblComprobantes.setDefaultRenderer(
                java.math.BigDecimal.class, renderer);

        // =========================================
        // CABECERA
        // =========================================

        JTableHeader header =
                tblComprobantes.getTableHeader();

        header.setFont(fuenteNegrita);
        header.setBackground(verdeOscuro);
        header.setForeground(Color.WHITE);

        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column);

                setOpaque(true);
                setBackground(verdeOscuro);
                setForeground(Color.WHITE);
                setFont(header.getFont());

                setBorder(
                        BorderFactory.createEmptyBorder(
                                0, 12, 0, 12));

                int col =
                        table.convertColumnIndexToModel(column);

                switch (col) {

                    case 0:

                        setHorizontalAlignment(
                                SwingConstants.CENTER);
                        break;

                    case 3:

                        setHorizontalAlignment(
                                SwingConstants.RIGHT);
                        break;

                    default:

                        setHorizontalAlignment(
                                SwingConstants.LEFT);
                        break;
                }

                return this;
            }
        });

        configurarColumnasComprobantes();

        jScrollPane2.setBorder(
                BorderFactory.createLineBorder(
                        new Color(205, 215, 210)));

        jScrollPane2.getViewport()
                .setBackground(Color.WHITE);

        tblComprobantes.revalidate();
        tblComprobantes.repaint();
    }
    
    private void estilizarFiltros() {

        Color verde = new Color(27, 65, 51);

        // Etiquetas
        JLabel[] etiquetas = {
            jLabel1,  // Hasta
            jLabel7,  // Desde
            jLabel2   // Buscar
        };

        for (JLabel etiqueta : etiquetas) {

            etiqueta.setFont(
                    new Font("Segoe UI", Font.BOLD, 13));

            etiqueta.setForeground(Color.WHITE);
        }

        // Buscador
        estilizarCampoTexto(tfBuscar);

        // Selectores de fechas
        estilizarSelectorFecha(fechaDesde);
        estilizarSelectorFecha(fechaHasta);
    } 
    
    private void estilizarCampoTexto(JTextField campo) {

        Color verde = new Color(27, 65, 51);
        Color borde = new Color(205, 215, 210);
        Color texto = new Color(40, 48, 45);

        campo.setFont(
                new Font("Segoe UI", Font.PLAIN, 14));

        campo.setForeground(texto);
        campo.setBackground(Color.WHITE);
        campo.setCaretColor(verde);

        campo.setSelectionColor(
                new Color(207, 232, 218));

        campo.setSelectedTextColor(verde);

        campo.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borde),
                        BorderFactory.createEmptyBorder(
                                4, 8, 4, 8)
                )
        );
    }    
    
    private void estilizarSelectorFecha(JXDatePicker selector) {

        selector.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));

        selector.setFormats("dd/MM/yyyy");

        selector.setOpaque(false);

        JTextField editor = selector.getEditor();

        if (editor != null) {

            estilizarCampoTexto(editor);

            editor.setHorizontalAlignment(
                    SwingConstants.CENTER);

            editor.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(205, 215, 210)),
                            BorderFactory.createEmptyBorder(
                                    4, 3, 4, 3)
                    )
            );
        }

        selector.revalidate();
        selector.repaint();
    }
    
    private void estilizarBoton(JButton boton, int tipo) {

        // Conservar los tamaños originales
        Dimension minimo = new Dimension(
                boton.getMinimumSize());

        Dimension preferido = new Dimension(
                boton.getPreferredSize());

        Dimension maximo = new Dimension(
                boton.getMaximumSize());

        final Color fondo;
        final Color hover;
        final Color pressed;
        final Color texto;
        final Color borde;

        switch (tipo) {

            case 2: // Acción de anulación

                fondo = new Color(245, 228, 228);
                hover = new Color(238, 207, 207);
                pressed = new Color(222, 180, 180);
                texto = new Color(150, 59, 59);
                borde = new Color(215, 180, 180);

                break;

            case 3: // Acción secundaria

                fondo = new Color(232, 242, 236);
                hover = new Color(207, 232, 218);
                pressed = new Color(180, 210, 192);
                texto = new Color(27, 65, 51);
                borde = new Color(180, 205, 190);

                break;

            default: // Acción principal

                fondo = new Color(27, 65, 51);
                hover = new Color(39, 88, 69);
                pressed = new Color(18, 48, 37);
                texto = Color.WHITE;
                borde = new Color(27, 65, 51);

                break;
        }

        boton.setUI(new BasicButtonUI());

        boton.setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        boton.setBackground(fondo);
        boton.setForeground(texto);

        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(true);
        boton.setFocusPainted(false);
        boton.setRolloverEnabled(true);

        boton.setHorizontalAlignment(
                SwingConstants.CENTER);

        boton.setVerticalAlignment(
                SwingConstants.CENTER);

        boton.setMargin(new Insets(0, 0, 0, 0));

        boton.setBorder(
                BorderFactory.createLineBorder(borde));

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

        // Igualar altura con la caja de búsqueda,
        // conservando los anchos originales.
        int altura = tfBuscar.getPreferredSize().height;

        boton.setMinimumSize(
                new Dimension(minimo.width, altura));

        boton.setPreferredSize(
                new Dimension(preferido.width, altura));

        boton.setMaximumSize(
                new Dimension(maximo.width, altura));

        boton.repaint();
    }    
    
    private void configurarColumnasComprobantes() {
        TableColumnModel columnas =
                tblComprobantes.getColumnModel();

        if (columnas.getColumnCount() != 4) {
            return;
        }

        // Fecha
        columnas.getColumn(0).setMinWidth(110);
        columnas.getColumn(0).setPreferredWidth(115);
        columnas.getColumn(0).setMaxWidth(125);

        // Nombre
        columnas.getColumn(1).setMinWidth(180);
        columnas.getColumn(1).setPreferredWidth(300);

        // Comprobante
        columnas.getColumn(2).setMinWidth(230);
        columnas.getColumn(2).setPreferredWidth(330);

        // Importe
        columnas.getColumn(3).setMinWidth(145);
        columnas.getColumn(3).setPreferredWidth(165);
        columnas.getColumn(3).setMaxWidth(210);
    }
    
    private TableRowSorter<TableModel> filtroComps;

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        listar = new javax.swing.ButtonGroup();
        panel1 = new org.edisoncor.gui.panel.Panel();
        jLabel7 = new javax.swing.JLabel();
        fechaDesde = new org.jdesktop.swingx.JXDatePicker();
        jLabel1 = new javax.swing.JLabel();
        fechaHasta = new org.jdesktop.swingx.JXDatePicker();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblComprobantes = new javax.swing.JTable();
        tfBuscar = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        btnAnularComp = new javax.swing.JButton();
        btnVerAnulados = new javax.swing.JButton();
        btnImprimirComprobante = new javax.swing.JButton();
        btnCompartirWhatsApp = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Listado de Comprobantes");

        panel1.setColorPrimario(new java.awt.Color(0, 102, 102));
        panel1.setColorSecundario(new java.awt.Color(255, 255, 255));
        panel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/fondo1.jpg"))); // NOI18N

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Desde:");

        fechaDesde.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fechaDesdeActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Hasta:");

        fechaHasta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fechaHastaActionPerformed(evt);
            }
        });

        tblComprobantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Fecha", "Nombre", "Comprobante", "Importe"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Float.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblComprobantes);
        if (tblComprobantes.getColumnModel().getColumnCount() > 0) {
            tblComprobantes.getColumnModel().getColumn(1).setPreferredWidth(250);
            tblComprobantes.getColumnModel().getColumn(2).setPreferredWidth(250);
        }

        tfBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tfBuscarKeyReleased(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Buscar:");

        btnAnularComp.setText("Anular comprobante");
        btnAnularComp.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnAnularMousePressed(evt);
            }
        });

        btnVerAnulados.setText("Ver comprobantes anulados");
        btnVerAnulados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnAnular1MousePressed(evt);
            }
        });

        btnImprimirComprobante.setText("Imprimir comprobante");
        btnImprimirComprobante.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnImprimirReportePressed(evt);
            }
        });

        btnCompartirWhatsApp.setText("Compartir por WhatsApp");
        btnCompartirWhatsApp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCompartirWhatsAppActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(btnImprimirComprobante)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCompartirWhatsApp)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnAnularComp)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnVerAnulados)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane2)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(fechaDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(fechaHasta, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 153, Short.MAX_VALUE)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tfBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel7)
                    .addComponent(fechaHasta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fechaDesde, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 559, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnImprimirComprobante)
                    .addComponent(btnCompartirWhatsApp)
                    .addComponent(btnAnularComp)
                    .addComponent(btnVerAnulados))
                .addGap(10, 10, 10))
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
    
    private void btnImprimirReportePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnImprimirReportePressed
        int row = tblComprobantes.getSelectedRow();
        if (row>=0){
            Tripla comp = (Tripla) this.tblComprobantes.getValueAt(row, 0);
            String tipo = comp.getSegundo().toString();
            ImpresionComprobante ic = new ImpresionComprobante();
            switch (tipo){
                case "Recibo X":                      
                    ic.imprimirReciboDB((Integer) comp.getPrimero());
                break;
                case "Liquidacion":                              
                    ic.imprimirDB((Integer) comp.getPrimero());
                break;                
                case "Recibo de Alquiler": 
                    ic.imprimirDB((Integer) comp.getPrimero());
                break;
            }
        }
    }//GEN-LAST:event_btnImprimirReportePressed

    private void btnCompartirWhatsAppActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompartirWhatsAppActionPerformed
        int fila = tblComprobantes.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccioná el comprobante que querés compartir.");
            return;
        }

        Tripla comprobante = (Tripla) tblComprobantes.getValueAt(fila, 0);
        String tipo = comprobante.getSegundo().toString();
        int id = (Integer) comprobante.getPrimero();
        File pdf;
        try {
            ImpresionComprobante impresion = new ImpresionComprobante();
            switch (tipo) {
                case "Recibo X":
                    pdf = impresion.generarPdfGeneral(id);
                    break;
                case "Liquidacion":
                case "Recibo de Alquiler":
                    pdf = impresion.generarPdfAlquiler(id);
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "El tipo de comprobante no tiene un PDF disponible.");
                    return;
            }
        } catch (Exception ex) {
            Procedimientos.escribirEnLog("Error al preparar comprobante para WhatsApp", ex);
            JOptionPane.showMessageDialog(this, "No se pudo generar el PDF del comprobante.",
                    "Compartir por WhatsApp", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String ruta = pdf.getAbsolutePath();
        javax.swing.JTextField campoRuta = new javax.swing.JTextField(ruta, 42);
        campoRuta.setEditable(false);
        Object[] indicaciones = {
            "Si ya tenés WhatsApp abierto, arrastrá este PDF al chat:",
            adjuntoArrastrable(pdf),
            "También podés pegar la ruta en + → Documento.",
            campoRuta
        };
        Object[] opciones = {"Copiar ruta y abrir WhatsApp Web", "Cerrar"};
        if (JOptionPane.showOptionDialog(this, indicaciones, "Compartir por WhatsApp",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                opciones, opciones[0]) != 0) {
            return;
        }

        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(ruta), null);
            Desktop.getDesktop().browse(URI.create("https://web.whatsapp.com/"));
        } catch (IOException | IllegalStateException | UnsupportedOperationException | SecurityException ex) {
            Procedimientos.escribirEnLog("Error al abrir WhatsApp Web", ex);
            JOptionPane.showMessageDialog(this, new Object[]{"El PDF quedó guardado en:", campoRuta},
                    "No se pudo abrir WhatsApp Web", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnCompartirWhatsAppActionPerformed

    private static javax.swing.JLabel adjuntoArrastrable(File pdf) {
        javax.swing.JLabel adjunto = new javax.swing.JLabel(pdf.getName(),
                javax.swing.UIManager.getIcon("FileView.fileIcon"), SwingConstants.LEADING);
        adjunto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 215, 210)),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        adjunto.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adjunto.setToolTipText("Arrastrá el PDF al chat de WhatsApp");
        adjunto.setTransferHandler(new javax.swing.TransferHandler() {
            @Override
            public int getSourceActions(javax.swing.JComponent componente) {
                return COPY;
            }

            @Override
            protected Transferable createTransferable(javax.swing.JComponent componente) {
                return new Transferable() {
                    @Override
                    public DataFlavor[] getTransferDataFlavors() {
                        return new DataFlavor[]{DataFlavor.javaFileListFlavor};
                    }

                    @Override
                    public boolean isDataFlavorSupported(DataFlavor formato) {
                        return DataFlavor.javaFileListFlavor.equals(formato);
                    }

                    @Override
                    public Object getTransferData(DataFlavor formato) throws UnsupportedFlavorException {
                        if (!isDataFlavorSupported(formato)) {
                            throw new UnsupportedFlavorException(formato);
                        }
                        return Collections.singletonList(pdf);
                    }
                };
            }
        });
        adjunto.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent evento) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(evento)) {
                    adjunto.getTransferHandler().exportAsDrag(adjunto, evento, javax.swing.TransferHandler.COPY);
                }
            }
        });
        return adjunto;
    }

    private void btnAnularMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAnularMousePressed
        int row = tblComprobantes.getSelectedRow();
        if (row>=0){
            anular(row);                      
        }
    }//GEN-LAST:event_btnAnularMousePressed

    private void btnAnular1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAnular1MousePressed
        Anulados a = new Anulados(fechaDesde.getDate(),fechaHasta.getDate());
        a.setVisible(true);
    }//GEN-LAST:event_btnAnular1MousePressed

    private void fechaDesdeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fechaDesdeActionPerformed
        llenarTabla();
    }//GEN-LAST:event_fechaDesdeActionPerformed

    private void fechaHastaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fechaHastaActionPerformed
        llenarTabla();
    }//GEN-LAST:event_fechaHastaActionPerformed

    private void tfBuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfBuscarKeyReleased
        String text = tfBuscar.getText().toUpperCase().trim();
        tblComprobantes.clearSelection();
        if (text.length() > 1) {                
            List<RowFilter<Object, Object>> listaFiltros = new ArrayList<>();
            String[] aux = text.replace("*", "").split(" ");
            for (int i = 0; i < aux.length; i++) {
                // El string que esta al principio, es para que no joda el case sensitive
                listaFiltros.add(RowFilter.regexFilter("(?i)" + Pattern.quote(aux[i]), 0, 1));
            }
            filtroComps.setRowFilter(RowFilter.andFilter(listaFiltros));            
        } else {
            filtroComps.setRowFilter(null);            
        }
    }//GEN-LAST:event_tfBuscarKeyReleased
        
    private void llenarTabla(){
        tfBuscar.setText("");
        filtroComps.setRowFilter(null);
        DefaultTableModel modelo = (DefaultTableModel) tblComprobantes.getModel();
        modelo.setRowCount(0);
        try {
            List<ComprobanteListadoDTO> comprobantes = listadoService.listarActivos(
                    toLocalDate(fechaDesde.getDate()), toLocalDate(fechaHasta.getDate()));
            for (ComprobanteListadoDTO comprobante : comprobantes) {
                modelo.addRow(new Object[]{
                    new Tripla(comprobante.getId(), comprobante.getTipo(),
                            comprobante.getFecha() == null ? "" : DATE_FORMAT.format(comprobante.getFecha())),
                    comprobante.getPersona(),
                    comprobante.getTipo() + "  0001-" + Procedimientos.completaConCero(
                            Integer.toString(comprobante.getNumero()), 8),
                    comprobante.getTotal()});
            }
        } catch (ListadoComprobanteException ex) {
            Datos.Procedimientos.escribirEnLog("Error al listar comprobantes: " + ex);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Comprobantes",
                    JOptionPane.WARNING_MESSAGE);
        } 
    }

    private LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    
    private void anular(int row){
        Tripla comp = (Tripla) this.tblComprobantes.getValueAt(row, 0);
        String tipo = comp.getSegundo().toString();
        try {
          switch (tipo){
            case "Recibo X": 
                if (JOptionPane.showConfirmDialog(rootPane, 
                    "¿Está seguro que desea anular el comprobante nro "+(String) this.tblComprobantes.getValueAt(row, 2)+"?", 
                    "Sistema", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION){ 
                    anulacionService.anularReciboGeneral((Integer) comp.getPrimero());
                    llenarTabla();
                }                    
                break;
            case "Liquidacion":
                if (JOptionPane.showConfirmDialog(rootPane, 
                    "¿Está seguro que desea anular la liquidacion nro "+(String) this.tblComprobantes.getValueAt(row, 2)+"?", 
                    "Sistema", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION){ 
                    anulacionService.anularLiquidacion((Integer) comp.getPrimero());
                    llenarTabla();
                }
                break;
            case "Recibo de Alquiler":
                JOptionPane.showMessageDialog(this, "Para anular un Recibo de alquiler debe ir movimientos del contrato, desde el menú 'Contratos'");                    
                break;

          }
        } catch (FacturacionException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo anular",
                    JOptionPane.WARNING_MESSAGE);
            llenarTabla();
        }
    }
    
    public void mostrar(){
        Calendar principio = Calendar.getInstance();
        principio.set(Calendar.MONTH, 0);
        principio.set(Calendar.DAY_OF_YEAR, 1);
        fechaDesde.setDate(principio.getTime());
        fechaHasta.setDate(new java.util.Date());
        llenarTabla();
        setVisible(true);
    }
     

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnularComp;
    private javax.swing.JButton btnImprimirComprobante;
    private javax.swing.JButton btnCompartirWhatsApp;
    private javax.swing.JButton btnVerAnulados;
    private org.jdesktop.swingx.JXDatePicker fechaDesde;
    private org.jdesktop.swingx.JXDatePicker fechaHasta;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.ButtonGroup listar;
    private org.edisoncor.gui.panel.Panel panel1;
    private javax.swing.JTable tblComprobantes;
    private javax.swing.JTextField tfBuscar;
    // End of variables declaration//GEN-END:variables
}
