package Listados;

import ProcedimientosSQL.SqlMetodo;
import inmobiliaria.contrato.dao.jdbc.JdbcListadoContratoAlquilerDAO;
import inmobiliaria.contrato.dao.jdbc.JdbcListadoContratoVentaDAO;
import inmobiliaria.contrato.dao.jdbc.JdbcEliminacionContratoDAO;
import inmobiliaria.contrato.dto.ContratoAlquilerListadoDTO;
import inmobiliaria.contrato.dto.ContratoVentaListadoDTO;
import inmobiliaria.contrato.service.ContratoAlquilerException;
import inmobiliaria.contrato.service.ListadoContratoAlquilerService;
import inmobiliaria.contrato.service.ListadoContratoVentaService;
import inmobiliaria.contrato.service.EliminacionContratoException;
import inmobiliaria.contrato.service.EliminacionContratoService;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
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
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeParseException;


public class ListaContratos extends javax.swing.JFrame {
    private final ListadoContratoAlquilerService listadoAlquilerService =
            new ListadoContratoAlquilerService(new JdbcListadoContratoAlquilerDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    private final ListadoContratoVentaService listadoVentaService =
            new ListadoContratoVentaService(new JdbcListadoContratoVentaDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    private final EliminacionContratoService eliminacionContratoService =
            new EliminacionContratoService(new JdbcEliminacionContratoDAO(),
                    new JdbcTransactionManager(new LegacyConnectionProvider()));
    private static final DateTimeFormatter MONTH_FORMAT=DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter DATE_FORMAT=DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ListaContratos() {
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
        
        configurarModeloTablaVenta();
        estilizarPantalla();        
    }
    
    public void mostrar(){
        llenarTablaContratosA();
        listarContratosV("");
        this.setVisible(true);        
    }
    
    private void estilizarPantalla() {

        estilizarTablaContratos(tblAlquiler, true);
        estilizarTablaContratos(tblVenta, false);

        estilizarBarraInferior();

        estilizarBoton(btnNuevo, true);
        estilizarBoton(btnMovimientos, false);
        estilizarBoton(btnServicios, false);

        igualarAlturaBoton(btnNuevo);
        igualarAlturaBoton(btnMovimientos);
        igualarAlturaBoton(btnServicios);

        tabbedPaneHeader1.setFont(
                new Font("Segoe UI", Font.BOLD, 14));

        revalidate();
        repaint();
    }
    
    private void estilizarTablaContratos(
        JTable tabla, boolean alquiler) {

        final Color verdeOscuro = new Color(27, 65, 51);
        final Color texto = new Color(40, 48, 45);
        final Color fondoPar = Color.WHITE;
        final Color fondoImpar = new Color(245, 248, 247);
        final Color seleccion = new Color(207, 232, 218);
        final Color separador = new Color(229, 234, 231);

        final Color verdeEstado = new Color(39, 103, 73);
        final Color rojoEstado = new Color(170, 55, 55);
        final Color grisEstado = new Color(115, 125, 120);

        final Font fuente = new Font(
                "Segoe UI", Font.PLAIN, 14);

        final Font fuenteNegrita = new Font(
                "Segoe UI", Font.BOLD, 14);

        final NumberFormat formatoImporte =
                NumberFormat.getNumberInstance(
                        new Locale("es", "AR"));

        formatoImporte.setMinimumFractionDigits(2);
        formatoImporte.setMaximumFractionDigits(2);

        // Configuración general
        tabla.setFont(fuente);
        tabla.setRowHeight(32);
        tabla.setBackground(Color.WHITE);
        tabla.setForeground(texto);

        tabla.setSelectionBackground(seleccion);
        tabla.setSelectionForeground(verdeOscuro);

        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(separador);

        tabla.setIntercellSpacing(new Dimension(0, 1));

        tabla.setFillsViewportHeight(true);
        tabla.setRowSelectionAllowed(true);
        tabla.setColumnSelectionAllowed(false);

        tabla.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Renderer de las celdas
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

                setBorder(BorderFactory.createEmptyBorder(
                        0, 8, 0, 8));

                setBackground(isSelected
                        ? seleccion
                        : row % 2 == 0
                                ? fondoPar
                                : fondoImpar);

                // Número de contrato
                if (col == 0) {

                    setHorizontalAlignment(
                            SwingConstants.CENTER);

                    setFont(fuenteNegrita);
                    setForeground(verdeOscuro);
                }

                // Estado del contrato
                if (col == 3 && value != null) {

                    setHorizontalAlignment(
                            SwingConstants.CENTER);

                    setFont(fuenteNegrita);

                    String estado = value.toString().trim();

                    switch (estado) {

                        case "Vigente":
                            setForeground(verdeEstado);
                            break;

                        case "Rescindido":
                            setForeground(rojoEstado);
                            break;

                        case "Finalizado":
                            setForeground(grisEstado);
                            break;
                    }
                }

                // Columnas monetarias
                boolean columnaImporte = alquiler
                        ? col == 5 || col == 7
                        : col == 4;

                if (columnaImporte) {

                    setHorizontalAlignment(
                            SwingConstants.RIGHT);

                    setFont(fuenteNegrita);
                    setForeground(verdeOscuro);

                    if (value instanceof Number) {

                        Number monto = (Number) value;

                        setText("$ " + formatoImporte.format(monto));

                        if (monto.doubleValue() < 0) {
                            setForeground(rojoEstado);
                        }
                    }
                }

                if (alquiler) {

                    // Próximo período pendiente
                    if (col == 4) {

                        setHorizontalAlignment(
                                SwingConstants.CENTER);

                        setFont(fuenteNegrita);
                    }

                    // Estado de servicios
                    if (col == 6 && value != null) {

                        setHorizontalAlignment(
                                SwingConstants.CENTER);

                        setFont(fuenteNegrita);

                        String estado = value.toString().trim();

                        if ("DEBE".equalsIgnoreCase(estado)) {

                            setForeground(rojoEstado);

                            if (!isSelected) {
                                setBackground(
                                        new Color(253, 235, 235));
                            }

                        } else if ("OK".equalsIgnoreCase(estado)) {

                            setForeground(verdeEstado);

                            if (!isSelected) {
                                setBackground(
                                        new Color(232, 245, 236));
                            }
                        }
                    }

                    // Fechas
                    if (col == 8 || col == 9) {

                        setHorizontalAlignment(
                                SwingConstants.CENTER);

                        setForeground(grisEstado);
                    }

                } else if (col == 5) {

                    // Fecha de contrato de venta
                    setHorizontalAlignment(
                            SwingConstants.CENTER);

                    setForeground(grisEstado);
                }

                // Colores especiales de contratos de alquiler
                if (alquiler) {

                    aplicarColoresContrato(
                            this,
                            table,
                            row,
                            col,
                            isSelected);
                }
                
                // Tooltip para textos que no entran
                setToolTipText(
                        getPreferredSize().width
                        > table.getColumnModel()
                               .getColumn(column).getWidth()
                        ? getText()
                        : null);

                return this;
            }
        };

        tabla.setDefaultRenderer(Object.class, renderer);
        tabla.setDefaultRenderer(String.class, renderer);
        tabla.setDefaultRenderer(Number.class, renderer);
        tabla.setDefaultRenderer(Integer.class, renderer);
        tabla.setDefaultRenderer(Float.class, renderer);
        tabla.setDefaultRenderer(Double.class, renderer);
        tabla.setDefaultRenderer(
                java.math.BigDecimal.class, renderer);

        // Cabecera
        JTableHeader header = tabla.getTableHeader();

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

                int col = table.convertColumnIndexToModel(column);

                setOpaque(true);
                setBackground(verdeOscuro);
                setForeground(Color.WHITE);
                setFont(header.getFont());

                setBorder(BorderFactory.createEmptyBorder(
                        0, 8, 0, 8));

                setHorizontalAlignment(SwingConstants.LEFT);

                if (col == 0 || col == 3) {

                    setHorizontalAlignment(
                            SwingConstants.CENTER);
                }

                if (alquiler) {

                    if (col == 4 || col == 6
                            || col == 8 || col == 9) {

                        setHorizontalAlignment(
                                SwingConstants.CENTER);
                    }

                    if (col == 5 || col == 7) {

                        setHorizontalAlignment(
                                SwingConstants.RIGHT);
                    }

                } else {

                    if (col == 4) {

                        setHorizontalAlignment(
                                SwingConstants.RIGHT);
                    }

                    if (col == 5) {

                        setHorizontalAlignment(
                                SwingConstants.CENTER);
                    }
                }

                return this;
            }
        });

        configurarColumnasContratos(tabla, alquiler);

        tabla.revalidate();
        tabla.repaint();
    }
    
    private void configurarColumnasContratos(
        JTable tabla, boolean alquiler) {

        TableColumnModel columnas = tabla.getColumnModel();

        if (alquiler && columnas.getColumnCount() == 10) {

            int[] anchos = {
                65,     // Número
                230,    // Inmueble
                220,    // Inquilino
                100,    // Estado
                75,     // Debe
                115,    // Importe inicial
                75,     // Servicios
                125,    // Importe actual
                100,    // Fecha creación
                100     // Fin contrato
            };

            for (int i = 0; i < anchos.length; i++) {

                columnas.getColumn(i)
                        .setPreferredWidth(anchos[i]);
            }

            // Mejorar algunos encabezados
            columnas.getColumn(0).setHeaderValue("N.º");
            columnas.getColumn(5).setHeaderValue("Importe inicial");
            columnas.getColumn(7).setHeaderValue("Importe actual");
            columnas.getColumn(8).setHeaderValue("Inicio");
            columnas.getColumn(9).setHeaderValue("Fin contrato");

        } else if (!alquiler
                && columnas.getColumnCount() == 6) {

            int[] anchos = {
                80,     // Número
                350,    // Inmueble
                300,    // Comprador
                120,    // Estado
                180,    // Importe
                120     // Fecha
            };

            for (int i = 0; i < anchos.length; i++) {

                columnas.getColumn(i)
                        .setPreferredWidth(anchos[i]);
            }
        }

        tabla.getTableHeader().repaint();
    }
    
    private void estilizarBoton(
        JButton boton, boolean principal) {

        Dimension minimo = new Dimension(
                boton.getMinimumSize());

        Dimension preferido = new Dimension(
                boton.getPreferredSize());

        Dimension maximo = new Dimension(
                boton.getMaximumSize());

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

        boton.setBackground(fondo);
        boton.setForeground(texto);

        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(true);
        boton.setFocusPainted(false);
        boton.setRolloverEnabled(true);

        boton.setMargin(new Insets(0, 0, 0, 0));

        boton.setHorizontalAlignment(
                SwingConstants.CENTER);

        boton.setVerticalAlignment(
                SwingConstants.CENTER);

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

        // Conservar las dimensiones originales
        boton.setMinimumSize(minimo);
        boton.setPreferredSize(preferido);
        boton.setMaximumSize(maximo);

        boton.repaint();
    }
    
    private void estilizarBarraInferior() {

        Color fondo = new Color(241, 245, 243);
        Color verde = new Color(27, 65, 51);
        Color texto = new Color(40, 48, 45);
        Color borde = new Color(205, 215, 210);

        // Quitar imagen de fondo
        panel1.setIcon(null);
        panel1.setColorPrimario(fondo);
        panel1.setColorSecundario(fondo);
        panel1.setBackground(fondo);

        panel2.setColorPrimario(Color.WHITE);
        panel2.setColorSecundario(Color.WHITE);

        panel3.setColorPrimario(Color.WHITE);
        panel3.setColorSecundario(Color.WHITE);

        // Etiqueta del buscador
        jLabel1.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        jLabel1.setForeground(Color.WHITE);

        // Campo de búsqueda
        tfBuscar.setFont(
                new Font("Segoe UI", Font.PLAIN, 14));

        tfBuscar.setForeground(texto);
        tfBuscar.setBackground(Color.WHITE);
        tfBuscar.setCaretColor(verde);

        tfBuscar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borde),
                        BorderFactory.createEmptyBorder(
                                4, 8, 4, 8)
                )
        );

        // Checkbox
        chkVerTodos.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        chkVerTodos.setForeground(Color.WHITE);
        chkVerTodos.setOpaque(false);
        chkVerTodos.setFocusPainted(false);

        chkVerTodos.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        // Scroll de las tablas
        jScrollPane1.setBorder(
                BorderFactory.createLineBorder(borde));

        jScrollPane2.setBorder(
                BorderFactory.createLineBorder(borde));

        jScrollPane1.getViewport()
                .setBackground(Color.WHITE);

        jScrollPane2.getViewport()
                .setBackground(Color.WHITE);
    }
    
    private void igualarAlturaBoton(JButton boton) {

        int altura = tfBuscar.getPreferredSize().height;

        Dimension minimo = boton.getMinimumSize();
        Dimension preferido = boton.getPreferredSize();
        Dimension maximo = boton.getMaximumSize();

        boton.setMinimumSize(
                new Dimension(minimo.width, altura));

        boton.setPreferredSize(
                new Dimension(preferido.width, altura));

        boton.setMaximumSize(
                new Dimension(maximo.width, altura));
    }

    private void configurarModeloTablaVenta() {

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "N.º",
                    "Inmueble",
                    "Comprador",
                    "Estado",
                    "Importe",
                    "Fecha"
                }) {

            @Override
            public boolean isCellEditable(
                    int rowIndex, int columnIndex) {

                return false;
            }
        };

        tblVenta.setModel(modelo);
    }
        
    private void aplicarColoresContrato(
        DefaultTableCellRenderer renderer,
        JTable tabla,
        int fila,
        int columnaModelo,
        boolean seleccionado) {

    if (tabla.getModel().getColumnCount() != 10) {
        return;
    }

        final Color fondoVencido = new Color(251, 225, 225);
        final Color fondoProximo = new Color(255, 240, 213);
        final Color fondoCerrado = new Color(237, 240, 238);

        final Color fondoDebe = new Color(245, 204, 204);
        final Color fondoOk = new Color(224, 240, 229);

        final Color rojo = new Color(165, 45, 45);
        final Color naranja = new Color(152, 96, 12);
        final Color verde = new Color(39, 103, 73);

        LocalDate hoy = LocalDate.now();

        String estado = obtenerTextoCelda(tabla, fila, 3);

        boolean vigente =
                "Vigente".equalsIgnoreCase(estado);

        LocalDate fechaFin = obtenerFechaContrato(
                obtenerTextoCelda(tabla, fila, 9));

        // =========================================
        // VENCIMIENTO DEL CONTRATO
        // =========================================

        if (vigente && fechaFin != null) {

            long diasRestantes =
                    ChronoUnit.DAYS.between(hoy, fechaFin);

            if (diasRestantes < 0) {

                // Contrato vencido
                if (!seleccionado) {
                    renderer.setBackground(fondoVencido);
                }

                if (columnaModelo == 9) {
                    renderer.setForeground(rojo);
                    renderer.setFont(
                            renderer.getFont().deriveFont(Font.BOLD));
                }

            } else if (diasRestantes < 31) {

                // Contrato próximo a vencer
                if (!seleccionado) {
                    renderer.setBackground(fondoProximo);
                }

                if (columnaModelo == 9) {
                    renderer.setForeground(naranja);
                    renderer.setFont(
                            renderer.getFont().deriveFont(Font.BOLD));
                }
            }

        } else if (!vigente) {

            // Contratos cerrados: fondo neutro
            if (!seleccionado) {
                renderer.setBackground(fondoCerrado);
            }
        }

        // =========================================
        // PERÍODO PENDIENTE DE COBRO
        // =========================================

        if (columnaModelo == 4 && vigente) {

            YearMonth periodoPendiente =
                    obtenerPeriodoContrato(
                            obtenerTextoCelda(tabla, fila, 4));

            YearMonth periodoActual = YearMonth.now();

            if (periodoPendiente != null
                    && !periodoPendiente.isAfter(periodoActual)) {

                if (!seleccionado) {
                    renderer.setBackground(fondoDebe);
                }

                renderer.setForeground(rojo);

                renderer.setFont(
                        renderer.getFont().deriveFont(Font.BOLD));
            }
        }

        // =========================================
        // SERVICIOS PENDIENTES
        // =========================================

        if (columnaModelo == 6) {

            String servicios =
                    obtenerTextoCelda(tabla, fila, 6);

            if ("DEBE".equalsIgnoreCase(servicios)) {

                if (!seleccionado) {
                    renderer.setBackground(fondoDebe);
                }

                renderer.setForeground(rojo);

            } else if ("OK".equalsIgnoreCase(servicios)) {

                if (!seleccionado) {
                    renderer.setBackground(fondoOk);
                }

                renderer.setForeground(verde);
            }

            renderer.setFont(
                    renderer.getFont().deriveFont(Font.BOLD));
        }
    }
    
    private String obtenerTextoCelda(
        JTable tabla, int fila, int columnaModelo) {

        int filaModelo = tabla.convertRowIndexToModel(fila);

        Object valor = tabla.getModel().getValueAt(
                filaModelo, columnaModelo);

        return valor == null
                ? ""
                : valor.toString().trim();
    }

    private LocalDate obtenerFechaContrato(String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(texto.trim(), DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private YearMonth obtenerPeriodoContrato(String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }

        try {
            return YearMonth.parse(texto.trim(), MONTH_FORMAT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new org.edisoncor.gui.panel.Panel();
        tabbedPaneHeader1 = new org.edisoncor.gui.tabbedPane.TabbedPaneHeader();
        panel2 = new org.edisoncor.gui.panel.Panel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblAlquiler = new javax.swing.JTable();
        panel3 = new org.edisoncor.gui.panel.Panel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVenta = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        tfBuscar = new javax.swing.JTextField();
        chkVerTodos = new javax.swing.JCheckBox();
        btnNuevo = new javax.swing.JButton();
        btnMovimientos = new javax.swing.JButton();
        btnServicios = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Contratos");

        panel1.setColorPrimario(new java.awt.Color(0, 102, 102));
        panel1.setColorSecundario(new java.awt.Color(255, 255, 255));
        panel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/fondo2.jpg"))); // NOI18N

        tabbedPaneHeader1.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                tabbedPaneHeader1StateChanged(evt);
            }
        });

        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
        jScrollPane2.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane2.setAutoscrolls(true);

        tblAlquiler.setBackground(new java.awt.Color(254, 254, 254));
        tblAlquiler.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tblAlquiler.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Número", "Inmueble", "Inquilino", "Estado", "Debe", "Importe", "Servicios", "Importe Actual", "Fecha Creación", "Fin Contrato"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAlquiler.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        tblAlquiler.setGridColor(new java.awt.Color(26, 42, 37));
        tblAlquiler.getTableHeader().setReorderingAllowed(false);
        tblAlquiler.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblAlquilerMouseClicked(evt);
            }
        });
        tblAlquiler.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tblAlquilerKeyPressed(evt);
            }
        });
        jScrollPane2.setViewportView(tblAlquiler);
        if (tblAlquiler.getColumnModel().getColumnCount() > 0) {
            tblAlquiler.getColumnModel().getColumn(1).setPreferredWidth(200);
            tblAlquiler.getColumnModel().getColumn(2).setPreferredWidth(200);
        }

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 1180, Short.MAX_VALUE)
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 598, Short.MAX_VALUE)
        );

        tabbedPaneHeader1.addTab("Contratos Alquiler", panel2);
        panel2.getAccessibleContext().setAccessibleName("");

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
        jScrollPane1.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane1.setAutoscrolls(true);

        tblVenta.setBackground(new java.awt.Color(254, 254, 254));
        tblVenta.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tblVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {}
            },
            new String [] {

            }
        ));
        tblVenta.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        tblVenta.setGridColor(new java.awt.Color(26, 42, 37));
        tblVenta.getTableHeader().setReorderingAllowed(false);
        tblVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tblVentaKeyPressed(evt);
            }
        });
        jScrollPane1.setViewportView(tblVenta);

        javax.swing.GroupLayout panel3Layout = new javax.swing.GroupLayout(panel3);
        panel3.setLayout(panel3Layout);
        panel3Layout.setHorizontalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 1180, Short.MAX_VALUE)
        );
        panel3Layout.setVerticalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 598, Short.MAX_VALUE)
        );

        tabbedPaneHeader1.addTab("Contratos Venta", panel3);

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Buscar: ");

        tfBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tfBuscarKeyReleased(evt);
            }
        });

        chkVerTodos.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        chkVerTodos.setForeground(new java.awt.Color(255, 255, 255));
        chkVerTodos.setText("Incluir rescindidos y finalizados");
        chkVerTodos.setContentAreaFilled(false);
        chkVerTodos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                chkVerTodosMouseReleased(evt);
            }
        });

        btnNuevo.setText("Nuevo");
        btnNuevo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnNuevoMousePressed(evt);
            }
        });

        btnMovimientos.setText("Ver Movimientos");
        btnMovimientos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnMovimientosMousePressed(evt);
            }
        });

        btnServicios.setText("Pres. Servicios");
        btnServicios.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnServiciosMousePressed(evt);
            }
        });

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tabbedPaneHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(4, 4, 4)
                        .addComponent(btnMovimientos, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnServicios, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(chkVerTodos)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(tfBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tabbedPaneHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(tfBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkVerTodos)
                    .addComponent(btnNuevo)
                    .addComponent(btnMovimientos)
                    .addComponent(btnServicios))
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

    private void btnNuevoMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnNuevoMousePressed
        if (this.tabbedPaneHeader1.getSelectedIndex()==0){
            if (Datos.Instancias.getInstance().abmContratoA == null)
               Datos.Instancias.getInstance().abmContratoA = new ABM.ABMContratoA1();    
            Datos.Instancias.getInstance().abmContratoA.mostrar();
        } else {
            if (Datos.Instancias.getInstance().abmContratoV == null)
               Datos.Instancias.getInstance().abmContratoV = new ABM.ABMContratoV();    
            Datos.Instancias.getInstance().abmContratoV.mostrar();
        }
    }//GEN-LAST:event_btnNuevoMousePressed

    private void tblAlquilerMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblAlquilerMouseClicked
        if (evt.getClickCount() == 2) {
            if (Datos.Instancias.getInstance().abmContratoA == null)
                Datos.Instancias.getInstance().abmContratoA = new ABM.ABMContratoA1();
            Datos.Instancias.getInstance().abmContratoA.editarPorNumero(Integer.parseInt(tblAlquiler.getValueAt(tblAlquiler.getSelectedRow(), 0).toString()));
        }
    }//GEN-LAST:event_tblAlquilerMouseClicked

    
    private void tblAlquilerKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblAlquilerKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DELETE && tblAlquiler.getSelectedRow()>=0)
            JOptionPane.showMessageDialog(this, "Los contratos se conservan como historial y no pueden eliminarse. Utilice el estado Rescindido o Finalizado.");
    }//GEN-LAST:event_tblAlquilerKeyPressed

    private void tblVentaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblVentaKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DELETE && tblVenta.getSelectedRow()>=0)
            JOptionPane.showMessageDialog(this, "Los contratos se conservan como historial y no pueden eliminarse.");
        
    }//GEN-LAST:event_tblVentaKeyPressed

    private void btnMovimientosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnMovimientosMousePressed
        int fila = tblAlquiler.getSelectedRow();
        if (fila > -1){
            int id = Integer.parseInt(tblAlquiler.getValueAt(fila, 0).toString());
            if (Datos.Instancias.getInstance().cuentaCorriente == null)
                Datos.Instancias.getInstance().cuentaCorriente = new Contabilidad.CuentaCorriente();
            Datos.Instancias.getInstance().cuentaCorriente.mostrar(id,tblAlquiler.getValueAt(fila, 3).toString());
        }            
    }//GEN-LAST:event_btnMovimientosMousePressed

    private void tfBuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfBuscarKeyReleased
        // TODO add your handling code here:
        if (this.tabbedPaneHeader1.getSelectedIndex()==0)
            llenarTablaContratosA();
        else
            listarContratosV(this.tfBuscar.getText());
    }//GEN-LAST:event_tfBuscarKeyReleased

    private void tabbedPaneHeader1StateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabbedPaneHeader1StateChanged
        if(tabbedPaneHeader1.getSelectedIndex() == 1){
            btnMovimientos.setVisible(false);
            btnServicios.setVisible(false);
        } else {
            btnMovimientos.setVisible(true);
            btnServicios.setVisible(true);
        }
    }//GEN-LAST:event_tabbedPaneHeader1StateChanged

    private void chkVerTodosMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_chkVerTodosMouseReleased
        llenarTablaContratosA();
    }//GEN-LAST:event_chkVerTodosMouseReleased

    private void btnServiciosMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnServiciosMousePressed
        int fila = tblAlquiler.getSelectedRow();
        if (fila > -1){
            int id = Integer.parseInt(tblAlquiler.getValueAt(fila, 0).toString());
            if (Datos.Instancias.getInstance().presentacionServicios == null)
                Datos.Instancias.getInstance().presentacionServicios = new Listados.PresentacionServicios();
            Datos.Instancias.getInstance().presentacionServicios.mostrar(id);
        }         
    }//GEN-LAST:event_btnServiciosMousePressed

    private void eliminarContratoA(){
        int fila=tblAlquiler.getSelectedRow();
        if(fila<0)return;
        int numero=Integer.parseInt(tblAlquiler.getValueAt(fila,0).toString());
        try {
            if(eliminacionContratoService.eliminarAlquiler(numero)){
                JOptionPane.showMessageDialog(this,"Contrato de alquiler Nro.: "+numero+" eliminado exitosamente.");
                llenarTablaContratosA();
            }else JOptionPane.showMessageDialog(this,"El contrato de alquiler ya no existe.");
        } catch (EliminacionContratoException ex) {
            Datos.Procedimientos.escribirEnLog("Error al eliminar contrato de alquiler: "+ex.toString());
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Eliminar contrato",JOptionPane.WARNING_MESSAGE);
        }
    }
    private void eliminarContratoV(){
        int fila=tblVenta.getSelectedRow();
        if(fila<0)return;
        int numero=Integer.parseInt(tblVenta.getValueAt(fila,0).toString());
        try{
            if(eliminacionContratoService.eliminarVenta(numero)){
                JOptionPane.showMessageDialog(this,"Contrato de venta Nro.: "+numero+" eliminado exitosamente.");
                listarContratosV("");
            }else JOptionPane.showMessageDialog(this,"El contrato de venta ya no existe.");
        }catch(EliminacionContratoException ex){
            Datos.Procedimientos.escribirEnLog("Error al eliminar contrato de venta: "+ex.toString());
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Eliminar contrato",JOptionPane.WARNING_MESSAGE);
        }
    }

    public void listarContratosV(String filtro){
        DefaultTableModel modelo=(DefaultTableModel)tblVenta.getModel();
        modelo.setRowCount(0);
        try {
            for(ContratoVentaListadoDTO contrato:listadoVentaService.listar(filtro)){
                modelo.addRow(new Object[]{contrato.getNumero(),contrato.getDireccion(),
                    contrato.getComprador(),contrato.getEstado(),contrato.getMonto(),
                    contrato.getFecha()==null?"":DATE_FORMAT.format(contrato.getFecha())});
            }
        } catch (ContratoAlquilerException ex) {
            Datos.Procedimientos.escribirEnLog("Error al listar contratos de venta: "+ex);
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Contratos",JOptionPane.WARNING_MESSAGE);
        }
    }
    
    public void llenarTablaContratosA(){
        try {
            javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblAlquiler.getModel();
            modelo.setRowCount(0);
            List<ContratoAlquilerListadoDTO> contratos=listadoAlquilerService.listar(
                    tfBuscar.getText(),chkVerTodos.isSelected());
            for(ContratoAlquilerListadoDTO contrato:contratos){
                modelo.addRow(new Object[]{contrato.getNumero(),contrato.getDireccion(),
                    contrato.getInquilino(),contrato.getEstado(),
                    contrato.getProximoCobro()==null?"":MONTH_FORMAT.format(contrato.getProximoCobro()),
                    contrato.getMontoInicial(),contrato.isServiciosPendientes()?"DEBE":"OK",
                    contrato.getMontoActual(),contrato.getFechaInicio()==null?"":DATE_FORMAT.format(contrato.getFechaInicio()),
                    contrato.getFechaFin()==null?"":DATE_FORMAT.format(contrato.getFechaFin())});
            }
        } catch (ContratoAlquilerException ex) {
            Datos.Procedimientos.escribirEnLog("Error al listar contratos de alquiler: "+ex);
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Contratos",JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void construirTablaContrato(String [] nombCabecera, final boolean[] cantEdit ,String consulta,javax.swing.JTable tblListados){
        ResultSet rs = SqlMetodo.runQuery(consulta);
        DefaultTableModel modelo= new javax.swing.table.DefaultTableModel(new Object [][] {},nombCabecera) {
           boolean[] canEdit = cantEdit;
           public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
           }
        };
        modelo.setColumnCount(nombCabecera.length);
        int i = 0;
        tblListados.setModel(modelo);
        try {
            while(rs.next()){                  
                  modelo.setNumRows(i + 1);
                  tblListados.setModel(modelo);
                  for(int j=0; j < nombCabecera.length; j++){
                    tblListados.setValueAt(rs.getObject(j + 1), i, j);
                  }
                  i++;
              }
            
          } catch (SQLException ex) {
                Datos.Procedimientos.escribirEnLog("Error en linea 367 en construirTablaContrato de la ListaContratos: "+ex.toString());
          }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnMovimientos;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnServicios;
    private javax.swing.JCheckBox chkVerTodos;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private org.edisoncor.gui.panel.Panel panel1;
    private org.edisoncor.gui.panel.Panel panel2;
    private org.edisoncor.gui.panel.Panel panel3;
    private org.edisoncor.gui.tabbedPane.TabbedPaneHeader tabbedPaneHeader1;
    private javax.swing.JTable tblAlquiler;
    private javax.swing.JTable tblVenta;
    private javax.swing.JTextField tfBuscar;
    // End of variables declaration//GEN-END:variables
}
