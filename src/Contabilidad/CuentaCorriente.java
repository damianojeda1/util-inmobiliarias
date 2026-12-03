
package Contabilidad;

import Objetos.Tripla;
import ProcedimientosSQL.SqlMetodo;
import Reportes.CuentaCorrienteReport;
import inmobiliaria.contabilidad.dao.jdbc.JdbcCuentaContratoDAO;
import inmobiliaria.contabilidad.dto.CabeceraCuentaContratoDTO;
import inmobiliaria.contabilidad.dto.CuentaContratoDTO;
import inmobiliaria.contabilidad.dto.MovimientoContratoDTO;
import inmobiliaria.contabilidad.service.CuentaContratoException;
import inmobiliaria.contabilidad.service.CuentaContratoService;
import inmobiliaria.facturacion.dao.jdbc.JdbcAnulacionComprobanteDAO;
import inmobiliaria.facturacion.service.AnulacionComprobanteService;
import inmobiliaria.facturacion.service.FacturacionException;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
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
import com.toedter.calendar.JDateChooser;

public class CuentaCorriente extends javax.swing.JFrame {

    private Integer inmueble;
    private final AnulacionComprobanteService anulacionService =
            new AnulacionComprobanteService(new JdbcAnulacionComprobanteDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    private final CuentaContratoService cuentaService = new CuentaContratoService(
            new JdbcCuentaContratoDAO(),
            new JdbcTransactionManager(new LegacyConnectionProvider()));
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Color VERDE_OSCURO = new Color(27, 65, 51);
    private static final Color FONDO_CLARO = new Color(241, 245, 243);
    private static final Color TEXTO = new Color(40, 48, 45);
    private static final Color TEXTO_SECUNDARIO = new Color(90, 103, 96);
    private static final Color BORDE = new Color(205, 215, 210);    

    public CuentaCorriente() {
        initComponents();
        this.setIconImage(new ImageIcon(getClass().getResource("/Recursos/Imagenes/Iconos/DG.png")).getImage());
        //cerrar ventana con esc
        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), "Cancel");
        
        getRootPane().getActionMap().put("Cancel", new javax.swing.AbstractAction(){
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e)
            {
                dispose();
            }
        });
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent evt) {
                dispose();
            }
        });
        
        estilizarPantalla();
    }
    
    private void estilizarPantalla() {

        estilizarCabecera();
        estilizarFiltros();
        estilizarTablaOperaciones();

        estilizarBoton(btnAnular, true);
        estilizarBoton(btnImprimir, false);

        // Permitir redimensionar la ventana
        setResizable(true);

        // Limitar el tamaño al espacio disponible
        java.awt.Rectangle pantalla =
                java.awt.GraphicsEnvironment
                        .getLocalGraphicsEnvironment()
                        .getMaximumWindowBounds();

        setSize(
                Math.min(850, pantalla.width - 30),
                Math.min(720, pantalla.height - 30)
        );

        setLocationRelativeTo(null);

        revalidate();
        repaint();
    } 
    
    private void estilizarCabecera() {

        pnlCabecera.setOpaque(true);
        pnlCabecera.setBackground(FONDO_CLARO);

        pnlCabecera.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
                )
        );

        pnlPropietario.setOpaque(false);
        pnlInquilino.setOpaque(false);

        pnlPropietario.setBorder(null);
        pnlInquilino.setBorder(null);

        // Tipo y dirección
        estilizarLabel(lblTipoInmueble, 10,
                Font.BOLD, TEXTO_SECUNDARIO);

        estilizarLabel(lblDireccion, 20,
                Font.BOLD, VERDE_OSCURO);

        // Títulos
        estilizarLabel(jLabel1, 10,
                Font.BOLD, TEXTO_SECUNDARIO);

        estilizarLabel(jLabel4, 10,
                Font.BOLD, TEXTO_SECUNDARIO);

        // Nombres
        estilizarLabel(lblPropietario, 14,
                Font.BOLD, VERDE_OSCURO);

        estilizarLabel(lblInquilino, 14,
                Font.BOLD, VERDE_OSCURO);

        // Información secundaria
        estilizarLabel(lblDocumentoPropietario, 12,
                Font.PLAIN, TEXTO_SECUNDARIO);

        estilizarLabel(lblDocumnetoInquilino, 12,
                Font.PLAIN, TEXTO_SECUNDARIO);

        estilizarLabel(lblTelPropietario, 12,
                Font.PLAIN, TEXTO_SECUNDARIO);

        jSeparator1.setForeground(BORDE);
        jSeparator1.setBackground(FONDO_CLARO);

        // Distribución compacta de los datos personales
        configurarPanelPersona(
                pnlPropietario,
                jLabel1,
                lblPropietario,
                lblDocumentoPropietario,
                lblTelPropietario);

        configurarPanelPersona(
                pnlInquilino,
                jLabel4,
                lblInquilino,
                lblDocumnetoInquilino);

        // Reorganizar solamente la cabecera
        pnlCabecera.removeAll();

        pnlCabecera.setLayout(
                new java.awt.BorderLayout(0, 6));

        javax.swing.JPanel encabezado =
                new javax.swing.JPanel();

        encabezado.setOpaque(false);

        encabezado.setLayout(
                new javax.swing.BoxLayout(
                        encabezado,
                        javax.swing.BoxLayout.Y_AXIS));

        encabezado.add(lblTipoInmueble);
        encabezado.add(lblDireccion);

        encabezado.add(
                javax.swing.Box.createVerticalStrut(4));

        encabezado.add(jSeparator1);

        javax.swing.JPanel personas =
                new javax.swing.JPanel(
                        new java.awt.GridLayout(1, 2, 16, 0));

        personas.setOpaque(false);

        personas.add(pnlPropietario);
        personas.add(pnlInquilino);

        pnlCabecera.add(
                encabezado, java.awt.BorderLayout.NORTH);

        pnlCabecera.add(
                personas, java.awt.BorderLayout.CENTER);
    }
    
    private void configurarPanelPersona(
            javax.swing.JPanel panel,
            JLabel... etiquetas) {

        panel.removeAll();

        panel.setLayout(
                new javax.swing.BoxLayout(
                        panel,
                        javax.swing.BoxLayout.Y_AXIS));

        panel.setOpaque(false);

        for (int i = 0; i < etiquetas.length; i++) {

            JLabel etiqueta = etiquetas[i];

            etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

            panel.add(etiqueta);

            if (i < etiquetas.length - 1) {

                panel.add(
                        javax.swing.Box.createVerticalStrut(2));
            }
        }
    }    
    
    private void estilizarLabel(
            JLabel label,
            int tamanio,
            int estilo,
            Color color) {

        label.setFont(
                new Font("Segoe UI", estilo, tamanio));

        label.setForeground(color);
        label.setOpaque(false);
    }    
    
    private void estilizarFiltros() {

        estilizarLabel(
                jLabel2, 13, Font.BOLD, Color.WHITE);

        estilizarLabel(
                jLabel3, 13, Font.BOLD, Color.WHITE);

        estilizarSelectorFecha(fecDesde);
        estilizarSelectorFecha(fecHasta);

        chkTodo.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        chkTodo.setForeground(Color.WHITE);
        chkTodo.setOpaque(false);
        chkTodo.setContentAreaFilled(false);
        chkTodo.setBorderPainted(false);
        chkTodo.setFocusPainted(false);

        chkTodo.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        // Mensajes de error
        lbError.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        lbError.setForeground(
                new Color(255, 180, 180));
    }    
    
    private void estilizarSelectorFecha(JDateChooser selector) {

        Dimension original = selector.getPreferredSize();

        selector.setDateFormatString("dd/MM/yyyy");

        selector.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));

        selector.setOpaque(false);

        Component componente =
                selector.getDateEditor().getUiComponent();

        if (componente instanceof JTextField) {

            JTextField editor = (JTextField) componente;

            editor.setFont(
                    new Font("Segoe UI", Font.PLAIN, 13));

            editor.setForeground(TEXTO);
            editor.setBackground(Color.WHITE);
            editor.setCaretColor(VERDE_OSCURO);

            editor.setHorizontalAlignment(
                    SwingConstants.CENTER);

            editor.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BORDE),
                            BorderFactory.createEmptyBorder(
                                    3, 4, 3, 4)
                    )
            );
        }

        selector.setPreferredSize(
                new Dimension(original.width, 30));
    }    
    
    private void estilizarTablaOperaciones() {

        final Color alternado = new Color(245, 248, 247);
        final Color seleccion = new Color(207, 232, 218);
        final Color liquidacion = new Color(232, 242, 236);
        final Color rojo = new Color(170, 45, 45);
        final Color azul = new Color(54, 95, 142);

        final Font fuente =
                new Font("Segoe UI", Font.PLAIN, 13);

        final Font negrita =
                new Font("Segoe UI", Font.BOLD, 13);

        final NumberFormat formato =
                NumberFormat.getNumberInstance(
                        new Locale("es", "AR"));

        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);

        // Configuración general
        tblOperaciones.setFont(fuente);
        tblOperaciones.setRowHeight(30);

        tblOperaciones.setBackground(Color.WHITE);
        tblOperaciones.setForeground(TEXTO);

        tblOperaciones.setSelectionBackground(seleccion);
        tblOperaciones.setSelectionForeground(VERDE_OSCURO);

        tblOperaciones.setShowVerticalLines(false);
        tblOperaciones.setShowHorizontalLines(true);

        tblOperaciones.setGridColor(
                new Color(229, 234, 231));

        tblOperaciones.setIntercellSpacing(
                new Dimension(0, 1));

        tblOperaciones.setFillsViewportHeight(true);

        tblOperaciones.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Renderer de celdas
        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focused,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(
                        table, value, selected,
                        focused, row, column);

                int col =
                        table.convertColumnIndexToModel(column);

                int fila =
                        table.convertRowIndexToModel(row);

                Object comprobante =
                        table.getModel().getValueAt(fila, 1);

                String tipo = comprobante == null
                        ? ""
                        : comprobante.toString();

                boolean esLiquidacion =
                        "Liquidacion".equalsIgnoreCase(tipo)
                        || "Liquidación".equalsIgnoreCase(tipo);

                setOpaque(true);
                setFont(fuente);
                setForeground(TEXTO);

                setHorizontalAlignment(
                        SwingConstants.LEFT);

                setBorder(
                        BorderFactory.createEmptyBorder(
                                0, 8, 0, 8));

                setBackground(selected
                        ? seleccion
                        : esLiquidacion
                                ? liquidacion
                                : row % 2 == 0
                                        ? Color.WHITE
                                        : alternado);

                switch (col) {

                    case 0: // Fecha

                        setHorizontalAlignment(
                                SwingConstants.CENTER);

                        setForeground(TEXTO_SECUNDARIO);

                        break;

                    case 1: // Comprobante

                        setFont(negrita);

                        setForeground(esLiquidacion
                                ? azul
                                : VERDE_OSCURO);

                        if (esLiquidacion) {
                            setText("Liquidación");
                        }

                        break;

                    case 2: // Detalle

                        setForeground(TEXTO);

                        break;

                    case 3: // Importe

                        setHorizontalAlignment(
                                SwingConstants.RIGHT);

                        setFont(negrita);
                        setForeground(VERDE_OSCURO);

                        if (value instanceof Number) {

                            Number importe = (Number) value;

                            setText("$ " + formato.format(importe));

                            if (importe.doubleValue() < 0) {
                                setForeground(rojo);
                            }
                        }

                        break;
                }

                // Tooltip para textos recortados
                setToolTipText(
                        getPreferredSize().width
                        > table.getColumnModel()
                               .getColumn(column).getWidth()
                        ? getText()
                        : null);

                return this;
            }
        };

        tblOperaciones.setDefaultRenderer(
                Object.class, renderer);

        tblOperaciones.setDefaultRenderer(
                String.class, renderer);

        tblOperaciones.setDefaultRenderer(
                Number.class, renderer);

        tblOperaciones.setDefaultRenderer(
                Float.class, renderer);

        tblOperaciones.setDefaultRenderer(
                Double.class, renderer);

        tblOperaciones.setDefaultRenderer(
                BigDecimal.class, renderer);

        // Cabecera
        JTableHeader header =
                tblOperaciones.getTableHeader();

        header.setFont(negrita);
        header.setBackground(VERDE_OSCURO);
        header.setForeground(Color.WHITE);

        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focused,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(
                        table, value, selected,
                        focused, row, column);

                setOpaque(true);
                setBackground(VERDE_OSCURO);
                setForeground(Color.WHITE);
                setFont(negrita);

                setBorder(
                        BorderFactory.createEmptyBorder(
                                0, 8, 0, 8));

                int col =
                        table.convertColumnIndexToModel(column);

                setHorizontalAlignment(
                        col == 0
                                ? SwingConstants.CENTER
                                : col == 3
                                        ? SwingConstants.RIGHT
                                        : SwingConstants.LEFT);

                return this;
            }
        });

        configurarColumnasOperaciones();

        jScrollPane1.setBorder(
                BorderFactory.createLineBorder(BORDE));

        jScrollPane1.getViewport()
                .setBackground(Color.WHITE);

        tblOperaciones.revalidate();
        tblOperaciones.repaint();
    }  
    
    private void configurarColumnasOperaciones() {

       TableColumnModel columnas =
               tblOperaciones.getColumnModel();

       int[] preferidos = {100, 155, 350, 140};
       int[] minimos = {90, 135, 100, 125};
       int[] maximos = {110, 175, Integer.MAX_VALUE, 165};

       for (int i = 0; i < 4; i++) {

           columnas.getColumn(i)
                   .setMaxWidth(Integer.MAX_VALUE);

           columnas.getColumn(i)
                   .setMinWidth(minimos[i]);

           columnas.getColumn(i)
                   .setPreferredWidth(preferidos[i]);

           columnas.getColumn(i)
                   .setMaxWidth(maximos[i]);
       }
   }
    
    private void estilizarBoton(
            JButton boton, boolean peligro) {

        Dimension minimo =
                new Dimension(boton.getMinimumSize());

        Dimension preferido =
                new Dimension(boton.getPreferredSize());

        Dimension maximo =
                new Dimension(boton.getMaximumSize());

        final Color fondo = peligro
                ? new Color(245, 228, 228)
                : VERDE_OSCURO;

        final Color hover = peligro
                ? new Color(238, 207, 207)
                : new Color(39, 88, 69);

        final Color pressed = peligro
                ? new Color(222, 180, 180)
                : new Color(18, 48, 37);

        final Color texto = peligro
                ? new Color(150, 59, 59)
                : Color.WHITE;

        final Color borde = peligro
                ? new Color(215, 180, 180)
                : VERDE_OSCURO;

        boton.setUI(new BasicButtonUI());

        boton.setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        boton.setBackground(fondo);
        boton.setForeground(texto);

        boton.setOpaque(true);
        boton.setContentAreaFilled(true);

        boton.setFocusPainted(false);
        boton.setBorderPainted(true);
        boton.setRolloverEnabled(true);

        boton.setMargin(new Insets(0, 0, 0, 0));

        boton.setBorder(
                BorderFactory.createLineBorder(borde));

        boton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        boton.setHorizontalAlignment(
                SwingConstants.CENTER);

        boton.setVerticalAlignment(
                SwingConstants.CENTER);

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

        // Conservar anchos y unificar altura
        int altura = 30;

        boton.setMinimumSize(
                new Dimension(minimo.width, altura));

        boton.setPreferredSize(
                new Dimension(preferido.width, altura));

        boton.setMaximumSize(
                new Dimension(maximo.width, altura));
    }    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new org.edisoncor.gui.panel.Panel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblOperaciones = new javax.swing.JTable();
        fecDesde = new com.toedter.calendar.JDateChooser();
        fecHasta = new com.toedter.calendar.JDateChooser();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        chkTodo = new javax.swing.JCheckBox();
        lbError = new javax.swing.JLabel();
        btnAnular = new javax.swing.JButton();
        btnImprimir = new javax.swing.JButton();
        pnlCabecera = new javax.swing.JPanel();
        lblTipoInmueble = new javax.swing.JLabel();
        lblDireccion = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        pnlInquilino = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblDocumnetoInquilino = new javax.swing.JLabel();
        lblInquilino = new javax.swing.JLabel();
        pnlPropietario = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblPropietario = new javax.swing.JLabel();
        lblDocumentoPropietario = new javax.swing.JLabel();
        lblTelPropietario = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Resumen De Cuenta Corriente");
        setResizable(false);

        panel1.setColorPrimario(new java.awt.Color(255, 255, 255));
        panel1.setColorSecundario(new java.awt.Color(51, 102, 255));
        panel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/fondo1.jpg"))); // NOI18N

        tblOperaciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Fecha", "Comprobante", "Detalle", "Importe"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Object.class, java.lang.String.class, java.lang.Float.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblOperaciones.setGridColor(new java.awt.Color(204, 204, 204));
        tblOperaciones.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(tblOperaciones);
        if (tblOperaciones.getColumnModel().getColumnCount() > 0) {
            tblOperaciones.getColumnModel().getColumn(0).setMinWidth(90);
            tblOperaciones.getColumnModel().getColumn(0).setPreferredWidth(90);
            tblOperaciones.getColumnModel().getColumn(0).setMaxWidth(90);
            tblOperaciones.getColumnModel().getColumn(1).setMinWidth(100);
            tblOperaciones.getColumnModel().getColumn(1).setPreferredWidth(100);
            tblOperaciones.getColumnModel().getColumn(1).setMaxWidth(100);
            tblOperaciones.getColumnModel().getColumn(3).setMinWidth(100);
            tblOperaciones.getColumnModel().getColumn(3).setPreferredWidth(100);
            tblOperaciones.getColumnModel().getColumn(3).setMaxWidth(100);
        }

        fecDesde.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                fecDesdePropertyChange(evt);
            }
        });

        fecHasta.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                fecHastaPropertyChange(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Hasta:");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Desde:");

        chkTodo.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        chkTodo.setForeground(new java.awt.Color(255, 255, 255));
        chkTodo.setSelected(true);
        chkTodo.setText("Todas las operaciones");
        chkTodo.setFocusable(false);
        chkTodo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                chkTodoItemStateChanged(evt);
            }
        });

        lbError.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lbError.setForeground(new java.awt.Color(255, 0, 0));

        btnAnular.setText("Anular ultimo comprobante");
        btnAnular.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnAnularMousePressed(evt);
            }
        });

        btnImprimir.setText("Imprimir");
        btnImprimir.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnImprimirMousePressed(evt);
            }
        });

        lblTipoInmueble.setText("Tipo Inmueble");

        lblDireccion.setText("Direccion");

        jLabel4.setText("INQUILINO");

        lblDocumnetoInquilino.setText("Inq2");

        lblInquilino.setText("Inq1");

        javax.swing.GroupLayout pnlInquilinoLayout = new javax.swing.GroupLayout(pnlInquilino);
        pnlInquilino.setLayout(pnlInquilinoLayout);
        pnlInquilinoLayout.setHorizontalGroup(
            pnlInquilinoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInquilinoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInquilinoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(lblInquilino)
                    .addComponent(lblDocumnetoInquilino))
                .addContainerGap(257, Short.MAX_VALUE))
        );
        pnlInquilinoLayout.setVerticalGroup(
            pnlInquilinoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInquilinoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblInquilino)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDocumnetoInquilino)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel1.setText("PROPIETARIO");

        lblPropietario.setText("PROPIETARIO");

        lblDocumentoPropietario.setText("PROPIETARIO");

        lblTelPropietario.setText("PROPIETARIO");

        javax.swing.GroupLayout pnlPropietarioLayout = new javax.swing.GroupLayout(pnlPropietario);
        pnlPropietario.setLayout(pnlPropietarioLayout);
        pnlPropietarioLayout.setHorizontalGroup(
            pnlPropietarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPropietarioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlPropietarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(lblPropietario)
                    .addComponent(lblDocumentoPropietario)
                    .addComponent(lblTelPropietario))
                .addContainerGap(305, Short.MAX_VALUE))
        );
        pnlPropietarioLayout.setVerticalGroup(
            pnlPropietarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPropietarioLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPropietario)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDocumentoPropietario)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTelPropietario)
                .addContainerGap(7, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlCabeceraLayout = new javax.swing.GroupLayout(pnlCabecera);
        pnlCabecera.setLayout(pnlCabeceraLayout);
        pnlCabeceraLayout.setHorizontalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator1)
                    .addComponent(lblTipoInmueble)
                    .addComponent(lblDireccion)
                    .addGroup(pnlCabeceraLayout.createSequentialGroup()
                        .addComponent(pnlPropietario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(pnlInquilino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        pnlCabeceraLayout.setVerticalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTipoInmueble)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDireccion)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlInquilino, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlPropietario, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(pnlCabecera, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panel1Layout.createSequentialGroup()
                        .addComponent(btnAnular)
                        .addGap(165, 165, 165)
                        .addComponent(lbError, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnImprimir))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panel1Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(fecDesde, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(fecHasta, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(chkTodo)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlCabecera, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fecHasta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fecDesde, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(chkTodo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 424, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbError, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAnular)
                    .addComponent(btnImprimir))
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

    private void fecHastaPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_fecHastaPropertyChange
        if ("date".equals(evt.getPropertyName()) && !chkTodo.isSelected()) {
            aplicarFiltroFechas();
        }
    }//GEN-LAST:event_fecHastaPropertyChange

    private void chkTodoItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_chkTodoItemStateChanged
        aplicarFiltroFechas();
    }//GEN-LAST:event_chkTodoItemStateChanged

    private void fecDesdePropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_fecDesdePropertyChange
        if ("date".equals(evt.getPropertyName()) && !chkTodo.isSelected()) {
            aplicarFiltroFechas();
        }
    }//GEN-LAST:event_fecDesdePropertyChange

    private void btnImprimirMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnImprimirMousePressed
        String cabecera =
                lblTipoInmueble.getText()
                + " - "
                + lblDireccion.getText()
                + "\n"
                + "PROPIETARIO: "
                + lblPropietario.getText()
                + "   "
                + lblDocumentoPropietario.getText()
                + "\n"
                + "INQUILINO: "
                + lblInquilino.getText()
                + "   "
                + lblDocumnetoInquilino.getText();

        Reportes.Estadisticas.imprimirMovimientos(cabecera, tblOperaciones);
    }//GEN-LAST:event_btnImprimirMousePressed

    private void btnAnularMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAnularMousePressed
        if (tblOperaciones.getRowCount()>0){
            anularUltimoComp();            
        }
    }//GEN-LAST:event_btnAnularMousePressed
    
    private void aplicarFiltroFechas() {

        if (inmueble == null) {
            return;
        }

        lbError.setText("");

        if (chkTodo.isSelected()) {

            refrescarCuenta();
            return;
        }

        LocalDate desde = toLocalDate(fecDesde.getDate());
        LocalDate hasta = toLocalDate(fecHasta.getDate());

        if (desde == null || hasta == null) {

            lbError.setText("Debe seleccionar ambas fechas.");
            return;
        }

        if (desde.isAfter(hasta)) {

            lbError.setText("Rango de fechas inválido.");
            return;
        }

        refrescarCuenta();
    }
    
    private void anularUltimoComp(){
        try {
            Tripla comp = (Tripla) tblOperaciones.getValueAt(tblOperaciones.getRowCount()-1, 1);
            switch(comp.toString()){
                case "Recibo de Alquiler":
                if (JOptionPane.showConfirmDialog(rootPane, "¿Está seguro que desea anular el ultimo recibo de alquiler realizado?", "Sistema", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION){ 
                    anulacionService.anularReciboAlquiler((Integer) comp.getPrimero());
                    refrescarCuenta();
                }                    
                break;
                case "Liquidacion":
                if (JOptionPane.showConfirmDialog(rootPane, "¿Está seguro que desea anular la ultima liquidacion realizada?", "Sistema", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION){ 
                    anulacionService.anularLiquidacion((Integer) comp.getPrimero());
                    refrescarCuenta();
                }
                break;
            }           
        } catch (FacturacionException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo anular",
                    JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo anular el comprobante.",
                    "Sistema", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refrescarCuenta() {
        if (inmueble == null) return;
        try {
            LocalDate desde = chkTodo.isSelected() ? null : toLocalDate(fecDesde.getDate());
            LocalDate hasta = chkTodo.isSelected() ? null : toLocalDate(fecHasta.getDate());
            CuentaContratoDTO cuenta = cuentaService.consultar(inmueble, desde, hasta);
            llenarCabecera(cuenta.getCabecera());
            DefaultTableModel modelo = (DefaultTableModel) tblOperaciones.getModel();
            modelo.setRowCount(0);
            for (MovimientoContratoDTO movimiento : cuenta.getMovimientos()) {
                modelo.addRow(new Object[]{
                    movimiento.getFechaItem() == null ? "" : DATE_FORMAT.format(movimiento.getFechaItem()),
                    new Tripla(movimiento.getIdComprobante(), null,
                            movimiento.getTipoComprobante()),
                    movimiento.getDescripcion(), movimiento.getMonto()});
            }
            lbError.setText("");
        } catch (CuentaContratoException ex) {
            Datos.Procedimientos.escribirEnLog("Error al consultar Cuenta Corriente: " + ex);
            lbError.setText(ex.getMessage());
        }
    }

    private void llenarCabecera(CabeceraCuentaContratoDTO cabecera) {

        lblTipoInmueble.setText(
                text(cabecera.getTipoInmueble()).toUpperCase());

        lblDireccion.setText(
                text(cabecera.getDireccion()));

        // Propietario
        lblPropietario.setText(
                text(cabecera.getPropietario()));

        lblDocumentoPropietario.setText(
                text(cabecera.getTipoDocumentoPropietario()).toUpperCase()
                + ": "
                + text(cabecera.getNumeroDocumentoPropietario()));

        String telefono =
                text(cabecera.getTelefonoPropietario()).trim();

        lblTelPropietario.setText("Teléfono: " + telefono);
        lblTelPropietario.setVisible(!telefono.isEmpty());

        // Inquilino
        lblInquilino.setText(
                text(cabecera.getInquilino()));

        lblDocumnetoInquilino.setText(
                "DNI: " + text(cabecera.getNumeroDocumentoInquilino()));

        // Mostrar el contenido completo si no entra
        lblDireccion.setToolTipText(lblDireccion.getText());
        lblPropietario.setToolTipText(lblPropietario.getText());
        lblInquilino.setToolTipText(lblInquilino.getText());

        pnlCabecera.revalidate();
        pnlCabecera.repaint();
    }

    private LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private String text(String value) { return value == null ? "" : value; }
    
    public void mostrar(Integer inm, String tipoEstado){
        if (tipoEstado.equals("Vigente"))
            btnAnular.setVisible(true);
        else
            btnAnular.setVisible(false);
        inmueble = inm;
        limpiar();
        refrescarCuenta();
        this.setVisible(true);
    }
    
    private void limpiar() {

        limpiarSinCheck();

        DefaultTableModel modelo =
                (DefaultTableModel) tblOperaciones.getModel();

        modelo.setRowCount(0);

        lbError.setText("");

        chkTodo.setSelected(true);

        Date hoy = new Date();

        fecDesde.setDate(hoy);
        fecHasta.setDate(hoy);
    }

    private void limpiarSinCheck() {

        lblTipoInmueble.setText("");
        lblDireccion.setText("");

        lblPropietario.setText("");
        lblDocumentoPropietario.setText("");
        lblTelPropietario.setText("");

        lblInquilino.setText("");
        lblDocumnetoInquilino.setText("");

        lblTelPropietario.setVisible(false);

        lblDireccion.setToolTipText(null);
        lblPropietario.setToolTipText(null);
        lblInquilino.setToolTipText(null);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnular;
    private javax.swing.JButton btnImprimir;
    private javax.swing.JCheckBox chkTodo;
    private com.toedter.calendar.JDateChooser fecDesde;
    private com.toedter.calendar.JDateChooser fecHasta;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lbError;
    private javax.swing.JLabel lblDireccion;
    private javax.swing.JLabel lblDocumentoPropietario;
    private javax.swing.JLabel lblDocumnetoInquilino;
    private javax.swing.JLabel lblInquilino;
    private javax.swing.JLabel lblPropietario;
    private javax.swing.JLabel lblTelPropietario;
    private javax.swing.JLabel lblTipoInmueble;
    private org.edisoncor.gui.panel.Panel panel1;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlInquilino;
    private javax.swing.JPanel pnlPropietario;
    private javax.swing.JTable tblOperaciones;
    // End of variables declaration//GEN-END:variables
   
}
