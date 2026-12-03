package ABM;

import Consulta.ElegirCliente;
import Datos.Instancias;
import Objetos.Tripla;
import java.awt.Desktop;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import inmobiliaria.contrato.dao.JdbcContratoAlquilerDAO;
import inmobiliaria.contrato.dto.ContratoAlquilerActualizarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerEdicionDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerGuardarDTO;
import inmobiliaria.contrato.dto.PersonaContratoDTO;
import inmobiliaria.contrato.dto.PreparacionAltaContratoDTO;
import inmobiliaria.contrato.service.ContratoAlquilerException;
import inmobiliaria.contrato.service.ContratoAlquilerService;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider;
import inmobiliaria.reajuste.dao.JdbcReajusteAlquilerDAO;
import inmobiliaria.reajuste.dto.PropuestaReajusteDTO;
import inmobiliaria.reajuste.dto.ReajusteConfirmadoDTO;
import inmobiliaria.reajuste.service.ReajusteAlquilerException;
import inmobiliaria.reajuste.service.ReajusteAlquilerService;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileSystemView;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Rectangle;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JSeparator;


public class ABMContratoA1 extends javax.swing.JFrame {
    
    private static final Color VERDE_OSCURO =
            new Color(23, 60, 45);

    private static final Color VERDE_PRINCIPAL =
            new Color(36, 107, 72);

    private static final Color FONDO_PANEL =
            new Color(250, 252, 250);

    private static final Color TEXTO =
            new Color(24, 37, 30);

    private static final Color TEXTO_SECUNDARIO =
            new Color(52, 72, 61);

    private static final Color BORDE =
            new Color(166, 184, 173);

    private static final Color FONDO_SELECCION =
            new Color(197, 226, 209);

    private static final Font FUENTE_CAMPO =
            new Font("Segoe UI", Font.PLAIN, 14);

    private static final Font FUENTE_LABEL =
            new Font("Segoe UI", Font.BOLD, 13);

    private java.util.Date fechaProximoCobro;
    private boolean editado=false;
    private int id = -1;
    
    public enum ResultadoReajuste {
        COMPLETADO,
        POSTERGADO,
        CANCELADO,
        ERROR
    }
    
    private Tripla inmueble;
    private final ContratoAlquilerService contratoAlquilerService = new ContratoAlquilerService(
            new JdbcContratoAlquilerDAO(),
            new JdbcTransactionManager(new LegacyConnectionProvider()));
    private static final ReajusteAlquilerService REAJUSTE_SERVICE = new ReajusteAlquilerService(
            new JdbcReajusteAlquilerDAO(),
            new JdbcTransactionManager(new LegacyConnectionProvider()));

    public ABMContratoA1() {
        initComponents();
        configurarEstadosContrato();
        estilizarPantalla();
        setIconImage(new ImageIcon(getClass().getResource("/Recursos/Imagenes/Iconos/DG.png")).getImage());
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
    }

    private void estilizarPantalla() {

        setTitle("Contrato de alquiler");

        estilizarPaneles();
        estilizarEtiquetas();
        estilizarCampos();
        estilizarSelectores();
        estilizarBotones();
        estilizarObservaciones();

        estilizarTablaPersonas(tblInquilino, jScrollPane2);
        estilizarTablaPersonas(tblGarante, jScrollPane1);

        reorganizarFormulario();
        ajustarTamanioVentana();

        revalidate();
        repaint();
    } 
    
    private void estilizarPaneles() {

        estilizarPanel(pnlInmueble, "Inmueble");

        estilizarPanel(pnlInquilino, "Inquilinos");

        estilizarPanel(pnlGarante, "Garantes");

        estilizarPanel(pnlDatosContrato, "Datos del contrato");

        estilizarPanel(
                pnlCondicionesEconomicas,
                "Condiciones económicas");

        estilizarPanel(
                pnlDocumentacion,
                "Observaciones y documentación");
    }    

    private void estilizarPanel(JPanel panel, String titulo) {
        panel.setOpaque(true);
        panel.setBackground(FONDO_PANEL);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12)
                )
        );
    }
    private JLabel crearTituloSeccion(String texto) {

        JLabel titulo = new JLabel(texto);

        titulo.setFont(
                new Font("Segoe UI", Font.BOLD, 15));

        titulo.setForeground(VERDE_OSCURO);

        return titulo;
    }  
    private void estilizarEtiquetas() {

        JLabel[] etiquetas = {

            // Inmueble
            jLabel2,

            // Datos del contrato
            jLabel3,
            jLabel4,
            jLabel5,
            jLabel6,
            jLabel18,
            jLabel21,
            jLabel22,

            // Condiciones económicas
            jLabel7,
            jLabel8,
            jLabel10,
            jLabel13,
            jLabel15
        };

        for (JLabel etiqueta : etiquetas) {

            etiqueta.setFont(FUENTE_LABEL);
            etiqueta.setForeground(TEXTO_SECUNDARIO);
            etiqueta.setOpaque(false);
        }

        // Textos más descriptivos
        jLabel2.setText("Tipo");
        jLabel3.setText("N.º de contrato");
        jLabel5.setText("Inicio del contrato");
        jLabel6.setText("Fin del contrato");
        jLabel7.setText("Importe inicial");
        jLabel15.setText("Meses de reajuste");

        // Indicadores de ayuda
        estilizarEtiquetaAyuda(jLabel9);
        estilizarEtiquetaAyuda(jLabel11);
    }
    private void estilizarEtiquetaAyuda(JLabel etiqueta) {

        etiqueta.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        etiqueta.setForeground(VERDE_PRINCIPAL);

        etiqueta.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));
    }
    private void estilizarCampos() {

        JTextField[] campos = {

            tfTipo,
            tfDireccion,
            tfNro,
            tfDeposito,
            tfComision,
            tfMonto,
            tfRecargo,
            tfReajusteAlq
        };

        for (JTextField campo : campos) {

            estilizarCampo(campo);

            campo.addPropertyChangeListener(
                    "editable",
                    e -> actualizarColorCampo(campo));

            campo.addPropertyChangeListener(
                    "enabled",
                    e -> actualizarColorCampo(campo));
        }

        // Destacar el importe inicial
        tfMonto.setFont(
                new Font("Segoe UI", Font.BOLD, 15));

        tfDireccion.setFont(
                new Font("Segoe UI", Font.BOLD, 14));

        tfTipo.setHorizontalAlignment(
                SwingConstants.LEFT);

        tfDireccion.setHorizontalAlignment(
                SwingConstants.LEFT);
    }
    private void estilizarCampo(JTextField campo) {

        campo.setFont(FUENTE_CAMPO);

        campo.setCaretColor(VERDE_OSCURO);
        campo.setSelectionColor(FONDO_SELECCION);
        campo.setSelectedTextColor(VERDE_OSCURO);

        campo.setDisabledTextColor(TEXTO_SECUNDARIO);

        campo.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE),
                        BorderFactory.createEmptyBorder(
                                2, 7, 2, 7)
                )
        );

        Dimension preferido = campo.getPreferredSize();

        campo.setPreferredSize(
                new Dimension(preferido.width, 28));

        actualizarColorCampo(campo);
    }
    private void actualizarColorCampo(JTextField campo) {

        if (!campo.isEnabled()) {

            campo.setBackground(new Color(231, 236, 233));
            campo.setForeground(TEXTO_SECUNDARIO);
            campo.setDisabledTextColor(TEXTO_SECUNDARIO);

        } else if (!campo.isEditable()) {

            campo.setBackground(new Color(232, 241, 235));
            campo.setForeground(VERDE_OSCURO);

        } else {

            campo.setBackground(Color.WHITE);
            campo.setForeground(TEXTO);
        }
    }
    private void estilizarSelectores() {

        estilizarFecha(FechaContrato, "MM/yyyy");

        estilizarFecha(
                fechaFinContrato, "dd/MM/yyyy");

        // Estado del contrato
        cbEstado.setFont(FUENTE_CAMPO);
        cbEstado.setForeground(VERDE_OSCURO);
        cbEstado.setBackground(Color.WHITE);

        cbEstado.setBorder(
                BorderFactory.createLineBorder(BORDE));

        cbEstado.setPreferredSize(
                new Dimension(
                        cbEstado.getPreferredSize().width,
                        28));

        // Selectores numéricos
        estilizarSpinner(jsDia);
        estilizarSpinner(jsMesesReajuste);

        // Tipos de honorarios y recargos
        JRadioButton[] opciones = {

            rbtnHonorariosEfe,
            rbtnHonorariosPorc,
            rbtnRecargoEfe,
            rbtnRecargoPorc
        };

        for (JRadioButton opcion : opciones) {

            opcion.setFont(FUENTE_LABEL);
            opcion.setForeground(VERDE_OSCURO);
            opcion.setOpaque(false);
            opcion.setFocusPainted(false);

            opcion.setMargin(
                    new Insets(0, 0, 0, 0));

            opcion.setCursor(
                    Cursor.getPredefinedCursor(
                            Cursor.HAND_CURSOR));
        }
    }
    private void estilizarFecha(
            JDateChooser selector, String formato) {

        selector.setDateFormatString(formato);
        selector.setFont(FUENTE_CAMPO);
        selector.setOpaque(false);

        Component editor =
                selector.getDateEditor().getUiComponent();

        if (editor instanceof JTextField) {

            JTextField campo = (JTextField) editor;

            estilizarCampo(campo);

            campo.setHorizontalAlignment(
                    SwingConstants.CENTER);
        }

        selector.setPreferredSize(
                new Dimension(
                        selector.getPreferredSize().width,
                        28));
    }
    private void estilizarSpinner(JSpinner spinner) {

        spinner.setFont(FUENTE_CAMPO);

        spinner.setBorder(
                BorderFactory.createLineBorder(BORDE));

        spinner.setPreferredSize(
                new Dimension(
                        spinner.getPreferredSize().width,
                        28));

        if (spinner.getEditor()
                instanceof JSpinner.DefaultEditor) {

            JSpinner.DefaultEditor editor =
                    (JSpinner.DefaultEditor)
                            spinner.getEditor();

            JTextField campo = editor.getTextField();

            campo.setFont(FUENTE_CAMPO);
            campo.setForeground(VERDE_OSCURO);
            campo.setBackground(Color.WHITE);

            campo.setHorizontalAlignment(
                    SwingConstants.RIGHT);

            campo.setBorder(
                    BorderFactory.createEmptyBorder(
                            2, 6, 2, 6));
        }
    }
    private void estilizarTablaPersonas(
            JTable tabla,
            JScrollPane scroll) {

        tabla.setFont(FUENTE_CAMPO);

        tabla.setRowHeight(28);

        tabla.setBackground(Color.WHITE);
        tabla.setForeground(TEXTO);

        tabla.setSelectionBackground(FONDO_SELECCION);
        tabla.setSelectionForeground(VERDE_OSCURO);

        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);

        tabla.setGridColor(
                new Color(229, 234, 231));

        tabla.setIntercellSpacing(
                new Dimension(0, 1));

        tabla.setFillsViewportHeight(true);

        tabla.setDefaultRenderer(
                Object.class,
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean seleccionado,
                    boolean foco,
                    int fila,
                    int columna) {

                super.getTableCellRendererComponent(
                        table, value, seleccionado,
                        foco, fila, columna);

                setOpaque(true);

                boolean titular =
                        table == tblInquilino
                        && table.convertRowIndexToModel(fila) == 0;

                setFont(titular
                        ? new Font("Segoe UI", Font.BOLD, 14)
                        : FUENTE_CAMPO);

                setForeground(titular
                        ? VERDE_OSCURO
                        : TEXTO);

                setBackground(seleccionado
                        ? FONDO_SELECCION
                        : fila % 2 == 0
                                ? Color.WHITE
                                : new Color(245, 248, 247));

                setBorder(
                        BorderFactory.createEmptyBorder(
                                0, 10, 0, 10));

                setHorizontalAlignment(
                        SwingConstants.LEFT);

                if (value instanceof Tripla) {

                    Tripla persona = (Tripla) value;

                    setText(
                            persona.getTercero() == null
                                    ? ""
                                    : persona.getTercero().toString());
                }

                setToolTipText(getText());

                return this;
            }
        });

        // Encabezado
        JTableHeader header = tabla.getTableHeader();

        header.setFont(FUENTE_LABEL);

        header.setPreferredSize(
                new Dimension(0, 30));

        header.setReorderingAllowed(false);

        header.setDefaultRenderer(
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean seleccionado, boolean foco,
                    int fila, int columna) {

                super.getTableCellRendererComponent(
                        table, value, seleccionado,
                        foco, fila, columna);

                setOpaque(true);

                setBackground(VERDE_OSCURO);
                setForeground(Color.WHITE);
                setFont(FUENTE_LABEL);

                setHorizontalAlignment(
                        SwingConstants.LEFT);

                setBorder(
                        BorderFactory.createEmptyBorder(
                                0, 10, 0, 10));

                return this;
            }
        });

        tabla.getColumnModel()
                .getColumn(0)
                .setHeaderValue("Nombre y apellido");

        scroll.setBorder(
                BorderFactory.createLineBorder(BORDE));

        scroll.getViewport().setBackground(Color.WHITE);
    }
    private void estilizarBotones() {

        JButton[] secundarios = {

            btnInmueble,
            btnVerInmueble,
            btnInquilino,
            btnAgregarInquilino,
            btnGarante,
            btnAgregarGarante,
            btnActualizarImportes,
            btnAdjuntarArchivos,
            btnVerArchivos
        };

        for (JButton boton : secundarios) {

            estilizarBoton(boton, false);
        }

        estilizarBoton(btnGuardar, true);

        btnGuardar.setText("Guardar contrato");

        btnVerInmueble.setText("Ver inmueble");

        btnActualizarImportes.setText(
                "Actualizar importes");
    }
    private void estilizarBoton(
            JButton boton, boolean principal) {

        Dimension original = boton.getPreferredSize();

        final Color fondo = principal
                ? VERDE_PRINCIPAL
                : new Color(216, 235, 223);

        final Color hover = principal
                ? new Color(28, 88, 58)
                : new Color(193, 222, 204);

        final Color pressed = principal
                ? VERDE_OSCURO
                : new Color(169, 204, 182);

        final Color texto = principal
                ? Color.WHITE
                : VERDE_OSCURO;

        boton.setUI(new BasicButtonUI());

        boton.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        principal ? 14 : 13));

        boton.setOpaque(true);
        boton.setContentAreaFilled(true);

        boton.setFocusPainted(false);
        boton.setBorderPainted(true);
        boton.setRolloverEnabled(true);

        boton.setMargin(
                new Insets(0, 0, 0, 0));

        boton.setBorder(
                BorderFactory.createLineBorder(
                        principal
                                ? VERDE_OSCURO
                                : new Color(145, 179, 158)));

        boton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        boton.getModel().addChangeListener(e -> {

            actualizarColorBoton(
                    boton, fondo, hover, pressed, texto);
        });

        boton.addPropertyChangeListener(
                "enabled",
                e -> actualizarColorBoton(
                        boton, fondo, hover, pressed, texto));

        boton.setPreferredSize(
                new Dimension(
                        original.width,
                        principal ? 35 : 30));

        actualizarColorBoton(
                boton, fondo, hover, pressed, texto);
    }
    private void actualizarColorBoton(
        JButton boton,
        Color fondo,
        Color hover,
        Color pressed,
        Color texto) {

        if (!boton.isEnabled()) {

            boton.setBackground(new Color(225, 230, 227));
            boton.setForeground(new Color(100, 113, 105));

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
    }
    private void estilizarObservaciones() {

        taObs.setFont(FUENTE_CAMPO);

        taObs.setForeground(TEXTO);
        taObs.setBackground(Color.WHITE);

        taObs.setCaretColor(VERDE_OSCURO);

        taObs.setSelectionColor(FONDO_SELECCION);
        taObs.setSelectedTextColor(VERDE_OSCURO);

        taObs.setLineWrap(true);
        taObs.setWrapStyleWord(true);

        taObs.setBorder(
                BorderFactory.createEmptyBorder(
                        6, 8, 6, 8));

        jscroll.setBorder(
                BorderFactory.createLineBorder(BORDE));

        jscroll.getViewport()
                .setBackground(Color.WHITE);
    }
    private void reorganizarInmueble() {

        pnlInmueble.removeAll();

        pnlInmueble.setLayout(
                new BorderLayout(0, 6));

        pnlInmueble.add(
                crearTituloSeccion("Inmueble"),
                BorderLayout.NORTH);

        JPanel fila = new JPanel(
                new BorderLayout(6, 0));

        fila.setOpaque(false);

        JPanel campos = new JPanel(
                new BorderLayout(6, 0));

        campos.setOpaque(false);

        tfTipo.setPreferredSize(
                new Dimension(145, 28));

        tfDireccion.setPreferredSize(
                new Dimension(280, 28));

        tfTipo.setForeground(TEXTO);
        tfDireccion.setForeground(VERDE_OSCURO);

        campos.add(tfTipo, BorderLayout.WEST);
        campos.add(tfDireccion, BorderLayout.CENTER);

        btnInmueble.setPreferredSize(
                new Dimension(85, 28));

        btnVerInmueble.setPreferredSize(
                new Dimension(110, 28));

        fila.add(btnInmueble, BorderLayout.WEST);
        fila.add(campos, BorderLayout.CENTER);
        fila.add(btnVerInmueble, BorderLayout.EAST);

        pnlInmueble.add(fila, BorderLayout.CENTER);
    }    
    private void reorganizarPanelPersonas(
            JPanel panel,
            String titulo,
            JButton buscar,
            JButton nuevo,
            JScrollPane scroll,
            JTable tabla) {

        panel.removeAll();

        panel.setLayout(
                new BorderLayout(0, 6));

        JPanel cabecera = new JPanel(
                new BorderLayout(6, 0));

        cabecera.setOpaque(false);

        cabecera.add(
                crearTituloSeccion(titulo),
                BorderLayout.WEST);

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 5, 0));

        botones.setOpaque(false);

        buscar.setPreferredSize(
                new Dimension(70, 26));

        nuevo.setPreferredSize(
                new Dimension(70, 26));

        botones.add(buscar);
        botones.add(nuevo);

        cabecera.add(botones, BorderLayout.EAST);

        tabla.setRowHeight(25);

        tabla.getTableHeader().setPreferredSize(
                new Dimension(0, 26));

        scroll.setPreferredSize(
                new Dimension(300, 82));

        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
    }
    private JPanel crearGrillaCampos() {
        JPanel grilla = new JPanel(
                new GridBagLayout());

        grilla.setOpaque(false);

        return grilla;
    }
    private void agregarFilaCampo(
        JPanel panel,
        int fila,
        JLabel etiqueta,
        JComponent campo) {

        GridBagConstraints c =
                new GridBagConstraints();

        c.gridy = fila;
        c.gridx = 0;

        c.weightx = 0;

        c.anchor = GridBagConstraints.WEST;

        c.fill = GridBagConstraints.NONE;

        c.insets = new Insets(3, 0, 3, 12);

        panel.add(etiqueta, c);

        c.gridx = 1;

        c.weightx = 1;

        c.fill = GridBagConstraints.HORIZONTAL;

        c.insets = new Insets(3, 0, 3, 0);

        panel.add(campo, c);
    }
    private JPanel crearCampoConOpciones(
            JTextField campo,
            JRadioButton opcion1,
            JRadioButton opcion2) {

        JPanel panel = new JPanel(
                new BorderLayout(6, 0));

        panel.setOpaque(false);

        JPanel opciones = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 0));

        opciones.setOpaque(false);

        opciones.add(opcion1);
        opciones.add(opcion2);

        campo.setPreferredSize(
                new Dimension(95, 27));

        panel.add(opciones, BorderLayout.WEST);
        panel.add(campo, BorderLayout.CENTER);

        return panel;
    }    
    private void reorganizarDatosContrato() {

        pnlDatosContrato.removeAll();

        pnlDatosContrato.setLayout(
                new BorderLayout(0, 6));

        pnlDatosContrato.add(
                crearTituloSeccion("Datos del contrato"),
                BorderLayout.NORTH);

        JPanel campos = crearGrillaCampos();

        jLabel3.setText("N.º de contrato");
        jLabel5.setText("Inicio del contrato");
        jLabel6.setText("Fin del contrato");
        jLabel21.setText("Depósito ($)");

        agregarFilaCampo(
                campos, 0, jLabel3, tfNro);

        agregarFilaCampo(
                campos, 1, jLabel5, FechaContrato);

        agregarFilaCampo(
                campos, 2, jLabel6, fechaFinContrato);

        agregarFilaCampo(
                campos, 3, jLabel4, cbEstado);

        agregarFilaCampo(
                campos, 4, jLabel21, tfDeposito);

        agregarFilaCampo(
                campos, 5, jLabel18,
                crearCampoConOpciones(
                        tfComision,
                        rbtnHonorariosEfe,
                        rbtnHonorariosPorc));

        pnlDatosContrato.add(
                campos, BorderLayout.CENTER);
    }    
    private void reorganizarCondicionesEconomicas() {

        pnlCondicionesEconomicas.removeAll();

        pnlCondicionesEconomicas.setLayout(
                new BorderLayout(0, 6));

        pnlCondicionesEconomicas.add(
                crearTituloSeccion(
                        "Condiciones económicas"),
                BorderLayout.NORTH);

        JPanel campos = crearGrillaCampos();

        jLabel7.setText("Importe inicial");
        jLabel8.setText("Día de vencimiento");
        jLabel10.setText("Recargo diario");
        jLabel15.setText("Meses de reajuste");
        jLabel13.setText("Reajuste (%)");

        // Conservar las ayudas originales
        jLabel8.setToolTipText(jLabel9.getToolTipText());
        jLabel10.setToolTipText(jLabel11.getToolTipText());

        agregarFilaCampo(
                campos, 0, jLabel7, tfMonto);

        agregarFilaCampo(
                campos, 1, jLabel8, jsDia);

        agregarFilaCampo(
                campos, 2, jLabel10,
                crearCampoConOpciones(
                        tfRecargo,
                        rbtnRecargoPorc,
                        rbtnRecargoEfe));

        agregarFilaCampo(
                campos, 3, jLabel15, jsMesesReajuste);

        agregarFilaCampo(
                campos, 4, jLabel13, tfReajusteAlq);

        btnActualizarImportes.setPreferredSize(
                new Dimension(150, 28));

        GridBagConstraints c =
                new GridBagConstraints();

        c.gridx = 0;
        c.gridy = 5;
        c.gridwidth = 2;
        c.weightx = 1;

        c.fill = GridBagConstraints.HORIZONTAL;

        c.insets = new Insets(3, 0, 3, 0);

        campos.add(btnActualizarImportes, c);

        pnlCondicionesEconomicas.add(
                campos, BorderLayout.CENTER);
    }    
    private void reorganizarDocumentacion() {

        pnlDocumentacion.removeAll();

        pnlDocumentacion.setLayout(
                new BorderLayout(0, 6));

        JPanel cabecera = new JPanel(
                new BorderLayout(6, 0));

        cabecera.setOpaque(false);

        cabecera.add(
                crearTituloSeccion(
                        "Observaciones y documentación"),
                BorderLayout.WEST);

        btnAdjuntarArchivos.setPreferredSize(
                new Dimension(150, 28));
        btnVerArchivos.setPreferredSize(
                new Dimension(120, 28));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        acciones.add(btnAdjuntarArchivos);
        acciones.add(btnVerArchivos);
        cabecera.add(acciones, BorderLayout.EAST);

        jscroll.setPreferredSize(
                new Dimension(300, 56));

        pnlDocumentacion.add(
                cabecera, BorderLayout.NORTH);

        pnlDocumentacion.add(
                jscroll, BorderLayout.CENTER);
    }    
    private void reorganizarFormulario() {

        reorganizarInmueble();

        reorganizarPanelPersonas(
                pnlInquilino,
                "Inquilinos",
                btnInquilino,
                btnAgregarInquilino,
                jScrollPane2,
                tblInquilino);

        reorganizarPanelPersonas(
                pnlGarante,
                "Garantes",
                btnGarante,
                btnAgregarGarante,
                jScrollPane1,
                tblGarante);

        reorganizarDatosContrato();
        reorganizarCondicionesEconomicas();
        reorganizarDocumentacion();

        // ====================================
        // CONTENEDOR PRINCIPAL
        // ====================================

        panel1.removeAll();

        panel1.setLayout(
                new BoxLayout(panel1, BoxLayout.Y_AXIS));

        panel1.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 10, 10, 10));

        // Fila de personas
        JPanel personas = new JPanel(
                new GridLayout(1, 2, 8, 0));

        personas.setOpaque(false);

        personas.add(pnlInquilino);
        personas.add(pnlGarante);

        // Fila de condiciones contractuales
        JPanel condiciones = new JPanel(
                new GridLayout(1, 2, 8, 0));

        condiciones.setOpaque(false);

        condiciones.add(pnlDatosContrato);
        condiciones.add(pnlCondicionesEconomicas);

        agregarSeccionFormulario(pnlInmueble);

        panel1.add(Box.createVerticalStrut(8));

        agregarSeccionFormulario(personas);

        panel1.add(Box.createVerticalStrut(8));

        agregarSeccionFormulario(condiciones);

        panel1.add(Box.createVerticalStrut(8));

        agregarSeccionFormulario(pnlDocumentacion);

        panel1.add(Box.createVerticalGlue());

        // ====================================
        // PIE FIJO
        // ====================================

        JPanel pie = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 8));

        pie.setBackground(new Color(16, 39, 29));

        btnGuardar.setPreferredSize(
                new Dimension(214, 34));

        pie.add(btnGuardar);

        // ====================================
        // SCROLL GENERAL
        // ====================================

        JScrollPane scrollPrincipal =
                new JScrollPane(panel1);

        scrollPrincipal.setBorder(null);

        scrollPrincipal.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        scrollPrincipal.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        scrollPrincipal.getVerticalScrollBar()
                .setUnitIncrement(20);

        scrollPrincipal.getViewport().setBackground(
                new Color(16, 39, 29));

        getContentPane().removeAll();

        getContentPane().setLayout(
                new BorderLayout());

        getContentPane().add(
                scrollPrincipal, BorderLayout.CENTER);

        getContentPane().add(
                pie, BorderLayout.SOUTH);
    }    
    private void agregarSeccionFormulario(
            JComponent componente) {

        componente.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        Dimension preferido =
                componente.getPreferredSize();

        componente.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        preferido.height));

        panel1.add(componente);
    }    
    private void ajustarTamanioVentana() {

        setResizable(true);

        pack();

        Rectangle pantalla =
                java.awt.GraphicsEnvironment
                        .getLocalGraphicsEnvironment()
                        .getMaximumWindowBounds();

        int ancho = Math.max(830, getWidth());
        int alto = getHeight();

        ancho = Math.min(ancho, pantalla.width - 20);
        alto = Math.min(alto, pantalla.height - 20);

        setSize(ancho, alto);

        setMinimumSize(
                new Dimension(
                        Math.min(700, ancho),
                        Math.min(480, alto)));

        setLocationRelativeTo(null);
    }    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grupoHonorarios = new javax.swing.ButtonGroup();
        grupoRecargo = new javax.swing.ButtonGroup();
        panel1 = new org.edisoncor.gui.panel.Panel();
        btnGuardar = new javax.swing.JButton();
        pnlDatosContrato = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        fechaFinContrato = new com.toedter.calendar.JDateChooser();
        jLabel22 = new javax.swing.JLabel();
        FechaContrato = new com.toedter.calendar.JDateChooser();
        jLabel5 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cbEstado = new javax.swing.JComboBox();
        tfNro = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        tfDeposito = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        tfComision = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        rbtnHonorariosEfe = new javax.swing.JRadioButton();
        rbtnHonorariosPorc = new javax.swing.JRadioButton();
        pnlCondicionesEconomicas = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        tfMonto = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jsDia = new javax.swing.JSpinner();
        jLabel13 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        tfRecargo = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        btnActualizarImportes = new javax.swing.JButton();
        rbtnRecargoEfe = new javax.swing.JRadioButton();
        jsMesesReajuste = new javax.swing.JSpinner();
        rbtnRecargoPorc = new javax.swing.JRadioButton();
        tfReajusteAlq = new javax.swing.JTextField();
        pnlInmueble = new javax.swing.JPanel();
        btnInmueble = new javax.swing.JButton();
        tfTipo = new javax.swing.JTextField();
        tfDireccion = new javax.swing.JTextField();
        btnVerInmueble = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        pnlInquilino = new javax.swing.JPanel();
        btnInquilino = new javax.swing.JButton();
        btnAgregarInquilino = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblInquilino = new javax.swing.JTable();
        pnlGarante = new javax.swing.JPanel();
        btnGarante = new javax.swing.JButton();
        btnAgregarGarante = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblGarante = new javax.swing.JTable();
        pnlDocumentacion = new javax.swing.JPanel();
        btnAdjuntarArchivos = new javax.swing.JButton();
        jscroll = new javax.swing.JScrollPane();
        taObs = new javax.swing.JTextArea();
        btnVerArchivos = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Contrato Alquiler");
        setResizable(false);

        panel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/fondo1.jpg"))); // NOI18N

        btnGuardar.setText("Guardar Contrato");
        btnGuardar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnGuardarMousePressed(evt);
            }
        });

        pnlDatosContrato.setOpaque(false);

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Fin Contrato");

        fechaFinContrato.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel22.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(255, 255, 255));
        jLabel22.setText("$");
        jLabel22.setToolTipText("");

        FechaContrato.setDateFormatString("MM/yyyy");
        FechaContrato.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Fecha Contrato");

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Estado");

        cbEstado.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        cbEstado.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Vigente ", "Rescindido ", "Finalizado" }));

        tfNro.setEditable(false);
        tfNro.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfNro.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Nro. Contrato");

        tfDeposito.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfDeposito.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

        jLabel21.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(255, 255, 255));
        jLabel21.setText("Depósito");

        tfComision.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfComision.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

        jLabel18.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("Honorarios");

        grupoHonorarios.add(rbtnHonorariosEfe);
        rbtnHonorariosEfe.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        rbtnHonorariosEfe.setForeground(new java.awt.Color(255, 255, 255));
        rbtnHonorariosEfe.setText("$");

        grupoHonorarios.add(rbtnHonorariosPorc);
        rbtnHonorariosPorc.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        rbtnHonorariosPorc.setForeground(new java.awt.Color(255, 255, 255));
        rbtnHonorariosPorc.setSelected(true);
        rbtnHonorariosPorc.setText("%");

        javax.swing.GroupLayout pnlDatosContratoLayout = new javax.swing.GroupLayout(pnlDatosContrato);
        pnlDatosContrato.setLayout(pnlDatosContratoLayout);
        pnlDatosContratoLayout.setHorizontalGroup(
            pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosContratoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel4)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlDatosContratoLayout.createSequentialGroup()
                        .addComponent(jLabel21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel22))
                    .addComponent(jLabel18))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tfNro)
                    .addComponent(fechaFinContrato, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbEstado, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(FechaContrato, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tfDeposito)
                    .addGroup(pnlDatosContratoLayout.createSequentialGroup()
                        .addComponent(rbtnHonorariosEfe)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(rbtnHonorariosPorc)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tfComision))))
        );
        pnlDatosContratoLayout.setVerticalGroup(
            pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosContratoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tfNro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(FechaContrato, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(fechaFinContrato, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cbEstado)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tfDeposito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21)
                    .addComponent(jLabel22))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlDatosContratoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tfComision, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18)
                    .addComponent(rbtnHonorariosEfe)
                    .addComponent(rbtnHonorariosPorc))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlCondicionesEconomicas.setOpaque(false);

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Importe Inicial");

        tfMonto.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfMonto.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Día de vencimiento");
        jLabel8.setToolTipText("");

        jsDia.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jsDia.setModel(new javax.swing.SpinnerNumberModel(10, 1, 31, 1));

        jLabel13.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Reajuste (%)");

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 51));
        jLabel9.setText("?");
        jLabel9.setToolTipText("Día de vencimiento de pago de alquiler");

        tfRecargo.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfRecargo.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        tfRecargo.setText("1");

        jLabel11.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 0));
        jLabel11.setText("?");
        jLabel11.setToolTipText("Recargo por día de retraso en pago de alquier");

        jLabel10.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Recargo diario");

        jLabel15.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel15.setText("Meses de Reajuste");

        btnActualizarImportes.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnActualizarImportes.setText("Actualizar Importes");
        btnActualizarImportes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnActualizarImportesMousePressed(evt);
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                btnActualizarImportesMouseReleased(evt);
            }
        });

        grupoRecargo.add(rbtnRecargoEfe);
        rbtnRecargoEfe.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        rbtnRecargoEfe.setForeground(new java.awt.Color(255, 255, 255));
        rbtnRecargoEfe.setText("$");

        jsMesesReajuste.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jsMesesReajuste.setModel(new javax.swing.SpinnerNumberModel(6, 1, 12, 1));

        grupoRecargo.add(rbtnRecargoPorc);
        rbtnRecargoPorc.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        rbtnRecargoPorc.setForeground(new java.awt.Color(255, 255, 255));
        rbtnRecargoPorc.setSelected(true);
        rbtnRecargoPorc.setText("%");

        tfReajusteAlq.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfReajusteAlq.setHorizontalAlignment(javax.swing.JTextField.RIGHT);

        javax.swing.GroupLayout pnlCondicionesEconomicasLayout = new javax.swing.GroupLayout(pnlCondicionesEconomicas);
        pnlCondicionesEconomicas.setLayout(pnlCondicionesEconomicasLayout);
        pnlCondicionesEconomicasLayout.setHorizontalGroup(
            pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCondicionesEconomicasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnActualizarImportes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlCondicionesEconomicasLayout.createSequentialGroup()
                        .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addGroup(pnlCondicionesEconomicasLayout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel9))
                            .addGroup(pnlCondicionesEconomicasLayout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel11))
                            .addComponent(jLabel13)
                            .addComponent(jLabel15))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jsDia, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tfMonto, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlCondicionesEconomicasLayout.createSequentialGroup()
                                .addComponent(rbtnRecargoPorc, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(rbtnRecargoEfe)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(tfRecargo))
                            .addComponent(jsMesesReajuste, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tfReajusteAlq))))
                .addGap(0, 0, 0))
        );
        pnlCondicionesEconomicasLayout.setVerticalGroup(
            pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCondicionesEconomicasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tfMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jsDia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(tfRecargo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(rbtnRecargoEfe)
                        .addComponent(rbtnRecargoPorc))
                    .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel11)
                        .addComponent(jLabel10)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jsMesesReajuste, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlCondicionesEconomicasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(tfReajusteAlq, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnActualizarImportes, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(7, Short.MAX_VALUE))
        );

        btnInmueble.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnInmueble.setText("Buscar");
        btnInmueble.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnInmuebleMousePressed(evt);
            }
        });

        tfTipo.setEditable(false);
        tfTipo.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfTipo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tfTipoKeyPressed(evt);
            }
        });

        tfDireccion.setEditable(false);
        tfDireccion.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tfDireccion.setMinimumSize(new java.awt.Dimension(64, 28));
        tfDireccion.setPreferredSize(new java.awt.Dimension(64, 28));

        btnVerInmueble.setText("Ver Inmueble");
        btnVerInmueble.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnVerInmuebleMousePressed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Inmueble");

        javax.swing.GroupLayout pnlInmuebleLayout = new javax.swing.GroupLayout(pnlInmueble);
        pnlInmueble.setLayout(pnlInmuebleLayout);
        pnlInmuebleLayout.setHorizontalGroup(
            pnlInmuebleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInmuebleLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInmuebleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlInmuebleLayout.createSequentialGroup()
                        .addComponent(btnInmueble, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tfTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tfDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 390, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnVerInmueble))
                    .addComponent(jLabel2))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlInmuebleLayout.setVerticalGroup(
            pnlInmuebleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInmuebleLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlInmuebleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnInmueble, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tfTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVerInmueble, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        btnInquilino.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnInquilino.setText("Buscar");
        btnInquilino.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnInquilinoMousePressed(evt);
            }
        });

        btnAgregarInquilino.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnAgregarInquilino.setText("Nuevo");
        btnAgregarInquilino.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnAgregarInquilinoMousePressed(evt);
            }
        });

        tblInquilino.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tblInquilino.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Inquilino"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblInquilino.setRowHeight(18);
        tblInquilino.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tblInquilinoKeyPressed(evt);
            }
        });
        jScrollPane2.setViewportView(tblInquilino);

        javax.swing.GroupLayout pnlInquilinoLayout = new javax.swing.GroupLayout(pnlInquilino);
        pnlInquilino.setLayout(pnlInquilinoLayout);
        pnlInquilinoLayout.setHorizontalGroup(
            pnlInquilinoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInquilinoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInquilinoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlInquilinoLayout.createSequentialGroup()
                        .addComponent(btnInquilino, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnAgregarInquilino, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlInquilinoLayout.setVerticalGroup(
            pnlInquilinoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInquilinoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInquilinoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnInquilino, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAgregarInquilino, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnGarante.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnGarante.setText("Buscar");
        btnGarante.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnGaranteMousePressed(evt);
            }
        });

        btnAgregarGarante.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnAgregarGarante.setText("Nuevo");
        btnAgregarGarante.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnAgregarGaranteMousePressed(evt);
            }
        });

        tblGarante.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tblGarante.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Garantes"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblGarante.setRowHeight(18);
        tblGarante.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tblGaranteKeyPressed(evt);
            }
        });
        jScrollPane1.setViewportView(tblGarante);

        javax.swing.GroupLayout pnlGaranteLayout = new javax.swing.GroupLayout(pnlGarante);
        pnlGarante.setLayout(pnlGaranteLayout);
        pnlGaranteLayout.setHorizontalGroup(
            pnlGaranteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlGaranteLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlGaranteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(pnlGaranteLayout.createSequentialGroup()
                        .addComponent(btnGarante, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnAgregarGarante, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        pnlGaranteLayout.setVerticalGroup(
            pnlGaranteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlGaranteLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlGaranteLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGarante, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAgregarGarante, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnAdjuntarArchivos.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnAdjuntarArchivos.setText("Adjuntar archivos");
        btnAdjuntarArchivos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAdjuntarArchivosActionPerformed(evt);
            }
        });

        jscroll.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        taObs.setColumns(20);
        taObs.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        taObs.setLineWrap(true);
        taObs.setRows(5);
        jscroll.setViewportView(taObs);

        btnVerArchivos.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnVerArchivos.setText("Ver Archivos");
        btnVerArchivos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerArchivosActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDocumentacionLayout = new javax.swing.GroupLayout(pnlDocumentacion);
        pnlDocumentacion.setLayout(pnlDocumentacionLayout);
        pnlDocumentacionLayout.setHorizontalGroup(
            pnlDocumentacionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDocumentacionLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDocumentacionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDocumentacionLayout.createSequentialGroup()
                        .addComponent(btnAdjuntarArchivos, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnVerArchivos, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jscroll))
                .addContainerGap())
        );
        pnlDocumentacionLayout.setVerticalGroup(
            pnlDocumentacionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDocumentacionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jscroll, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDocumentacionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdjuntarArchivos, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVerArchivos, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlDocumentacion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlInmueble, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(pnlInquilino, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlGarante, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(pnlDatosContrato, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pnlCondicionesEconomicas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlInmueble, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlInquilino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlGarante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlDatosContrato, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCondicionesEconomicas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlDocumentacion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnGuardar)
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

    private void btnInquilinoMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnInquilinoMousePressed
        if (btnInquilino.isEnabled()){
            ElegirCliente ec = new ElegirCliente(this, true);
            ec.mostrar("Cliente");
            if (ec.seleccionado!=null){
                if (Datos.Procedimientos.perteneceATabla(ec.seleccionado, this.tblInquilino, 0) > -1){
                    JOptionPane.showMessageDialog(this, "Ya cargó ese cliente");
                } else if (Datos.Procedimientos.perteneceATabla(ec.seleccionado, this.tblGarante, 0) > -1){ 
                    JOptionPane.showMessageDialog(this, "No se puede seleccionar como inquilino un garante");               
                } else {
                    javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) this.tblInquilino.getModel();
                    modelo.setNumRows(this.tblInquilino.getModel().getRowCount() + 1);
                    this.tblInquilino.setModel(modelo);
                    this.tblInquilino.setValueAt(ec.seleccionado, this.tblInquilino.getModel().getRowCount()-1, 0);
                } 
            }
        }
    }//GEN-LAST:event_btnInquilinoMousePressed

    private void btnInmuebleMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnInmuebleMousePressed
        if(btnInmueble.isEnabled()){
            Consulta.ElegirInmueble ec = new Consulta.ElegirInmueble(this, true);
            ec.mostrar("Alquiler");
            if (ec.seleccionado!=null){
                inmueble = ec.seleccionado;
                try {
                    PreparacionAltaContratoDTO preparacion =
                            contratoAlquilerService.prepararAlta(idDeTripla(inmueble));
                    tfMonto.setText(preparacion.getValorAlquiler().toPlainString());
                    tfNro.setText(Integer.toString(preparacion.getProximoNumeroSugerido()));
                    tfTipo.setText(inmueble.getTercero().toString());
                    tfDireccion.setText(inmueble.getSegundo().toString());
                    editable(true);
                    tfMonto.requestFocusInWindow();
                    tfMonto.selectAll();
                } catch (ContratoAlquilerException ex) {
                    mostrarErrorConsulta(ex);
                }

            }
        }
    }//GEN-LAST:event_btnInmuebleMousePressed

    private void btnGaranteMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnGaranteMousePressed
        if (btnGarante.isEnabled()){
            ElegirCliente ec = new ElegirCliente(this, true);
            ec.mostrar("Cliente");
            if (ec.seleccionado!=null){
                if (Datos.Procedimientos.perteneceATabla(ec.seleccionado, this.tblGarante, 0) > -1){
                    JOptionPane.showMessageDialog(this, "Ya cargó ese garante");
                } else if (Datos.Procedimientos.perteneceATabla(ec.seleccionado, this.tblInquilino, 0) > -1){ 
                    JOptionPane.showMessageDialog(this, "No se puede seleccionar el inquilino como garante");
                } else {
                    javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) this.tblGarante.getModel();
                    modelo.setNumRows(this.tblGarante.getModel().getRowCount() + 1);
                    this.tblGarante.setModel(modelo);
                    this.tblGarante.setValueAt(ec.seleccionado, this.tblGarante.getModel().getRowCount()-1, 0);
                } 
            }
        }
    }//GEN-LAST:event_btnGaranteMousePressed

    private void btnGuardarMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnGuardarMousePressed
        almacenar();
    }//GEN-LAST:event_btnGuardarMousePressed

    private void tfTipoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfTipoKeyPressed
  
    }//GEN-LAST:event_tfTipoKeyPressed

    private void btnAgregarGaranteMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAgregarGaranteMousePressed
        AltaPersona ap = new AltaPersona(this, true);
        ap.mostrar("");
        if (ap.idPersona>0){
            Tripla nuevo = new Tripla(""+ap.idPersona, "", ap.tfNombre.getText());
            if (Datos.Procedimientos.perteneceATabla(nuevo, this.tblGarante, 0) > -1){
                JOptionPane.showMessageDialog(this, "Ya cargó ese garante");
            } else if (Datos.Procedimientos.perteneceATabla(nuevo, this.tblInquilino, 0) > -1) {
                JOptionPane.showMessageDialog(this, "No se puede seleccionar un inquilino como garante");
            } else {                
                javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) this.tblGarante.getModel();
                modelo.setNumRows(this.tblGarante.getModel().getRowCount() + 1);
                this.tblGarante.setModel(modelo);
                this.tblGarante.setValueAt(nuevo, this.tblGarante.getModel().getRowCount()-1, 0);

            }
        }
    }//GEN-LAST:event_btnAgregarGaranteMousePressed

    private void tblGaranteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblGaranteKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DELETE)
            if(tblGarante.getSelectedRow()>=0)
                eliminarGarante();
    }//GEN-LAST:event_tblGaranteKeyPressed

    private void btnAgregarInquilinoMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAgregarInquilinoMousePressed
        AltaPersona ap = new AltaPersona(this, true);
        ap.mostrar("");
        if (ap.idPersona>0){
            Tripla nuevo = new Tripla(""+ap.idPersona, "", ap.tfNombre.getText());
            if (Datos.Procedimientos.perteneceATabla(nuevo, this.tblInquilino, 0) > -1){
                JOptionPane.showMessageDialog(this, "Ya cargó ese cliente");
            } else if (Datos.Procedimientos.perteneceATabla(nuevo, this.tblGarante, 0) > -1) {
                JOptionPane.showMessageDialog(this, "No se puede seleccionar un garante como inquilino");
            } else {
                javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) this.tblInquilino.getModel();
                modelo.setNumRows(this.tblInquilino.getModel().getRowCount() + 1);
                this.tblInquilino.setModel(modelo);
                this.tblInquilino.setValueAt(nuevo, this.tblInquilino.getModel().getRowCount()-1, 0);
            }
        }
    }//GEN-LAST:event_btnAgregarInquilinoMousePressed

    private void tblInquilinoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblInquilinoKeyPressed
        // TODO add your handling code here:
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_DELETE)
            if(tblInquilino.getSelectedRow()>=0)
                eliminarInquilino();
    }//GEN-LAST:event_tblInquilinoKeyPressed

    private void btnVerInmuebleMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnVerInmuebleMousePressed
        if (inmueble!=null){
            if (Datos.Instancias.getInstance().abmInmuebles == null){
                Datos.Instancias.getInstance().abmInmuebles = new ABMInmuebles();
            }
            Datos.Instancias.getInstance().abmInmuebles.editar(inmueble.getPrimero().toString());
        }
    }//GEN-LAST:event_btnVerInmuebleMousePressed

    private void btnActualizarImportesMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnActualizarImportesMousePressed
        if (editado){
            ajustarImporteAlquiler(this, id);
        }
    }//GEN-LAST:event_btnActualizarImportesMousePressed

    private void btnActualizarImportesMouseReleased(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnActualizarImportesMouseReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_btnActualizarImportesMouseReleased

    private void btnAdjuntarArchivosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdjuntarArchivosActionPerformed
        if (!editado) {
            JOptionPane.showMessageDialog(this, "Guarde el contrato y vuelva a abrirlo para adjuntar archivos.");
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Adjuntar archivos al contrato");
        selector.setFileSelectionMode(JFileChooser.FILES_ONLY);
        selector.setMultiSelectionEnabled(true);
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File[] archivos = selector.getSelectedFiles();
        Path carpeta = carpetaArchivosContrato();
        btnAdjuntarArchivos.setEnabled(false);
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws IOException {
                Files.createDirectories(carpeta);
                List<String> errores = new ArrayList<>();
                for (File archivo : archivos) {
                    try {
                        if (!archivo.isFile()) {
                            throw new IOException("Seleccione un archivo");
                        }
                        Files.copy(archivo.toPath(), carpeta.resolve(archivo.getName()));
                    } catch (FileAlreadyExistsException ex) {
                        errores.add(archivo.getName() + " (ya existe en la carpeta)");
                    } catch (IOException ex) {
                        errores.add(archivo.getName() + " (" + ex.getMessage() + ")");
                    }
                }
                return errores;
            }

            @Override
            protected void done() {
                try {
                    List<String> errores = get();
                    String mensaje = "Archivos copiados: " + (archivos.length - errores.size())
                            + "\nCarpeta: " + carpeta;
                    if (!errores.isEmpty()) {
                        mensaje += "\n\nArchivos que no se copiaron:\n" + String.join("\n", errores);
                    }
                    JOptionPane.showMessageDialog(ABMContratoA1.this, mensaje, "Adjuntar archivos",
                            errores.isEmpty() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
                } catch (ExecutionException ex) {
                    JOptionPane.showMessageDialog(ABMContratoA1.this,
                            "No se pudo completar la copia en " + carpeta + "\n" + ex.getCause().getMessage(),
                            "Adjuntar archivos", JOptionPane.ERROR_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    btnAdjuntarArchivos.setEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAdjuntarArchivosActionPerformed

    private void btnVerArchivosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerArchivosActionPerformed
        if (!editado) {
            JOptionPane.showMessageDialog(this, "Guarde el contrato y vuelva a abrirlo para ver su carpeta de archivos.");
            return;
        }

        try {
            Path carpeta = Files.createDirectories(carpetaArchivosContrato());
            Desktop.getDesktop().open(carpeta.toFile());
        } catch (IOException | UnsupportedOperationException | SecurityException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo abrir la carpeta de archivos.\n" + ex.getMessage(),
                    "Ver archivos", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnVerArchivosActionPerformed

    private Path carpetaArchivosContrato() {
        return FileSystemView.getFileSystemView().getDefaultDirectory().toPath()
                .resolve("Util Inmobiliaria").resolve(tfNro.getText().trim());
    }
    
    private void eliminarGarante(){
        int fila = tblGarante.getSelectedRow();
        DefaultTableModel modelo = (DefaultTableModel)tblGarante.getModel();
        modelo.removeRow(fila);
        tblGarante.setModel(modelo);    
        
    }

    private void eliminarInquilino(){
        int fila = tblInquilino.getSelectedRow();
        if (fila == 0) {
            JOptionPane.showMessageDialog(this,
                    "El inquilino titular no puede eliminarse desde la edición del contrato");
            return;
        }
        DefaultTableModel modelo = (DefaultTableModel)tblInquilino.getModel();
        modelo.removeRow(fila);
        tblInquilino.setModel(modelo);        
    }
    
    private void almacenar(){
        if (!editado){
            if ( controles()){
                try {
                    int idContrato = contratoAlquilerService.crear(crearDTOAlta());
                    ajustarImporteAlquiler(this, idContrato);

                    JOptionPane.showMessageDialog(this, "Contrato almacenado exitosamente");
                    Instancias.getInstance().listaContratos.llenarTablaContratosA();
                    Instancias.getInstance().pantallaPrincipal.refrezcarListas("Inmueble");
                    Instancias.getInstance().pantallaPrincipal.refrezcarListas("Alquiler");
                    Instancias.getInstance().pantallaPrincipal.refrezcarListas("AlquilerTodos");
                    limpiar();
                    editable(false);
                    btnInmueble.setEnabled(true);
                } catch (ContratoAlquilerException | RuntimeException ex) {
                    Datos.Procedimientos.escribirEnLog("Error al guardar contrato de alquiler: " + ex.toString());
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo guardar el contrato", JOptionPane.ERROR_MESSAGE);
                }
            }   
        }
        else {
            if ( controles()){
                try {
                    contratoAlquilerService.actualizar(crearDTOActualizacion());
                    JOptionPane.showMessageDialog(this, "Contrato modificado exitosamente");
                    dispose();
                    Instancias.getInstance().listaContratos.llenarTablaContratosA();
                    Instancias.getInstance().pantallaPrincipal.refrezcarListas("Alquiler");
                    Instancias.getInstance().pantallaPrincipal.refrezcarListas("AlquilerTodos");
                    limpiar();
                    editable(false);
                    btnInmueble.setEnabled(true);
                } catch (ContratoAlquilerException | RuntimeException ex) {
                    Datos.Procedimientos.escribirEnLog("Error al modificar contrato de alquiler: " + ex.toString());
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo modificar el contrato", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        
    }

    private ContratoAlquilerActualizarDTO crearDTOActualizacion() {
        List<Integer> idsGarantes = new ArrayList<Integer>();
        for (int i = 0; i < tblGarante.getRowCount(); i++) {
            idsGarantes.add(idDeTripla((Tripla) tblGarante.getValueAt(i, 0)));
        }
        List<Integer> idsInquilinosAdicionales = new ArrayList<Integer>();
        for (int i = 1; i < tblInquilino.getRowCount(); i++) {
            idsInquilinosAdicionales.add(
                    idDeTripla((Tripla) tblInquilino.getValueAt(i, 0)));
        }
        return new ContratoAlquilerActualizarDTO(id, obtenerEstadoContrato(),
                ((Number) jsDia.getValue()).intValue(), decimal(tfMonto.getText()),
                decimal(tfRecargo.getText()), decimal(tfReajusteAlq.getText()),
                ((Number) jsMesesReajuste.getValue()).intValue(), decimal(tfComision.getText()),
                decimal(tfDeposito.getText()), localDate(FechaContrato.getDate()),
                localDate(fechaFinContrato.getDate()), taObs.getText(),
                rbtnHonorariosPorc.isSelected() ? 1 : 2,
                rbtnRecargoPorc.isSelected() ? 1 : 2,
                idDeTripla((Tripla) tblInquilino.getValueAt(0, 0)),
                idsGarantes, idsInquilinosAdicionales);
    }

    private ContratoAlquilerGuardarDTO crearDTOAlta() {
        List<Integer> idsGarantes = new ArrayList<Integer>();
        for (int i = 0; i < tblGarante.getRowCount(); i++) {
            idsGarantes.add(idDeTripla((Tripla) tblGarante.getValueAt(i, 0)));
        }

        List<Integer> idsInquilinosAdicionales = new ArrayList<Integer>();
        for (int i = 1; i < tblInquilino.getRowCount(); i++) {
            idsInquilinosAdicionales.add(idDeTripla((Tripla) tblInquilino.getValueAt(i, 0)));
        }

        return new ContratoAlquilerGuardarDTO(
                Integer.parseInt(tfNro.getText().trim()),
                taObs.getText(),
                cbEstado.getSelectedItem().toString().trim(),
                ((Number) jsDia.getValue()).intValue(),
                decimal(tfMonto.getText()),
                decimal(tfRecargo.getText()),
                decimal(tfReajusteAlq.getText()),
                ((Number) jsMesesReajuste.getValue()).intValue(),
                decimal(tfComision.getText()),
                localDate(FechaContrato.getDate()),
                localDate(fechaFinContrato.getDate()),
                idDeTripla(inmueble),
                idDeTripla((Tripla) tblInquilino.getValueAt(0, 0)),
                decimal(tfDeposito.getText()),
                localDate(fechaProximoCobro),
                rbtnHonorariosPorc.isSelected() ? 1 : 2,
                rbtnRecargoPorc.isSelected() ? 1 : 2,
                idsGarantes,
                idsInquilinosAdicionales);
    }

    private static BigDecimal decimal(String value) {
        return new BigDecimal(value.trim());
    }

    private static LocalDate localDate(Date value) {
        return value.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static int idDeTripla(Tripla tripla) {
        return Integer.parseInt(tripla.getPrimero().toString());
    }
    
    public static boolean ajustarImporteAlquiler(
        Frame parent, int idContrato) {

        return procesarReajusteAlquiler(parent, idContrato) == ResultadoReajuste.COMPLETADO;
    }
    
    public static ResultadoReajuste procesarReajusteAlquiler(
            Frame parent, int idContrato) {

        try {

            List<PropuestaReajusteDTO> propuestas =
                    REAJUSTE_SERVICE.proponer(idContrato);

            List<ReajusteConfirmadoDTO> confirmados =
                    new ArrayList<>();

            BigDecimal anteriorAceptado = null;

            for (PropuestaReajusteDTO propuesta : propuestas) {

                BigDecimal sugerido =
                        propuesta.getImporteSugerido();

                if (anteriorAceptado != null) {

                    BigDecimal factor =
                            propuesta.getImporteSugerido().divide(
                                    propuesta.getImporteAnterior(),
                                    10,
                                    RoundingMode.HALF_UP);

                    sugerido = anteriorAceptado
                            .multiply(factor)
                            .setScale(2, RoundingMode.HALF_UP);
                }

                Date fecha = Date.from(
                        propuesta.getFechaVigencia()
                                .atStartOfDay(ZoneId.systemDefault())
                                .toInstant());

                SeleccionarTipoReajuste dialogo =
                        new SeleccionarTipoReajuste(
                                parent,
                                true,
                                fecha,
                                anteriorAceptado == null
                                        ? propuesta.getImporteAnterior()
                                        : anteriorAceptado,
                                sugerido);

                dialogo.setVisible(true);

                // Postergación voluntaria
                if (dialogo.ajustarLuego) {

                    return ResultadoReajuste.POSTERGADO;
                }

                // Cancelación mediante Escape o X
                if (!dialogo.ok) {

                    return ResultadoReajuste.CANCELADO;
                }

                anteriorAceptado = dialogo.getImporteDecimal();

                if (anteriorAceptado == null
                        || anteriorAceptado.signum() <= 0) {

                    throw new IllegalArgumentException(
                            "El importe del reajuste no es válido.");
                }

                confirmados.add(
                        new ReajusteConfirmadoDTO(
                                propuesta.getFechaVigencia(),
                                propuesta.getProximoAjuste(),
                                anteriorAceptado));
            }

            REAJUSTE_SERVICE.aplicar(idContrato, confirmados);

            return ResultadoReajuste.COMPLETADO;

        } catch (ReajusteAlquilerException | RuntimeException ex) {

            Datos.Procedimientos.escribirEnLog(
                    "Error al reajustar alquiler: " + ex);

            JOptionPane.showMessageDialog(
                    parent,
                    ex.getMessage(),
                    "No se pudo actualizar el alquiler",
                    JOptionPane.ERROR_MESSAGE);

            return ResultadoReajuste.ERROR;
        }
    }    
    
    /** Compatibilidad legacy: este argumento historicamente fue el numero comercial. */
    public void editar(int numeroContrato){
        editarPorNumero(numeroContrato);
    }

    public void editarPorNumero(int numeroContrato) {
        try {
            cargarEdicion(contratoAlquilerService.obtenerEdicionPorNumero(numeroContrato));
        } catch (ContratoAlquilerException ex) {
            mostrarErrorConsulta(ex);
        }
    }

    public void editarPorId(int idContrato) {
        try {
            cargarEdicion(contratoAlquilerService.obtenerEdicionPorId(idContrato));
        } catch (ContratoAlquilerException ex) {
            mostrarErrorConsulta(ex);
        }
    }

    private void mostrarErrorConsulta(ContratoAlquilerException ex) {
        Datos.Procedimientos.escribirEnLog("Error al consultar contrato de alquiler: " + ex.toString());
        JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo abrir el contrato", JOptionPane.ERROR_MESSAGE);
    }

    private void cargarEdicion(ContratoAlquilerEdicionDTO contrato){
        limpiar();
        id = contrato.getIdContrato();
        editable(false);
        editado = true;
        inmueble = new Tripla(contrato.getIdInmueble(), contrato.getDireccionInmueble(),
                contrato.getTipoInmueble());
        taObs.setText(contrato.getObservacion());
        tfComision.setText(contrato.getComision().toPlainString());
        tfDireccion.setText(contrato.getDireccionInmueble());
        tfMonto.setText(contrato.getMontoInicial().toPlainString());
        tfNro.setText(String.valueOf(contrato.getNumeroContrato()));
        tfReajusteAlq.setText(contrato.getReajuste().toPlainString());
        tfRecargo.setText(contrato.getRecargo().toPlainString());
        tfDeposito.setText(contrato.getDeposito().toPlainString());
        tfTipo.setText(contrato.getTipoInmueble());
        jsDia.setValue(contrato.getDiaVencimiento());
        jsMesesReajuste.setValue(contrato.getMesesReajuste());
        cbEstado.setSelectedItem(contrato.getEstado());
        Date inicio = date(contrato.getFechaInicio());
        FechaContrato.setDate(inicio);
        fechaFinContrato.setDate(date(contrato.getFechaFin()));
        rbtnHonorariosPorc.setSelected(contrato.getTipoComision() == 1);
        rbtnHonorariosEfe.setSelected(contrato.getTipoComision() != 1);
        rbtnRecargoPorc.setSelected(contrato.getTipoRecargo() == 1);
        rbtnRecargoEfe.setSelected(contrato.getTipoRecargo() != 1);

        DefaultTableModel inquilinos = (DefaultTableModel) tblInquilino.getModel();
        inquilinos.setRowCount(0);
        inquilinos.addRow(new Object[] {tripla(contrato.getTitular())});
        for (PersonaContratoDTO adicional : contrato.getInquilinosAdicionales()) {
            inquilinos.addRow(new Object[] {tripla(adicional)});
        }
        DefaultTableModel garantes = (DefaultTableModel) tblGarante.getModel();
        garantes.setRowCount(0);
        for (PersonaContratoDTO garante : contrato.getGarantes()) {
            garantes.addRow(new Object[] {tripla(garante)});
        }
        editableEdicion();
        setVisible(true);
    }

    private static Tripla tripla(PersonaContratoDTO persona) {
        return new Tripla(persona.getId(), null, persona.getNombre());
    }

    private static Date date(LocalDate value) {
        return Date.from(value.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
    
    private boolean controles(){
        if (tfDireccion.getText().isEmpty()){
            JOptionPane.showMessageDialog(this, "Ingrese un inmueble");
            btnInmueble.grabFocus();
            return false;
        }
        if (this.tblInquilino.getRowCount()==0){
            JOptionPane.showMessageDialog(this, "Ingrese al menos un inquilino");
            btnInquilino.grabFocus();
            return false;
        }
        if (this.tblGarante.getRowCount()==0){
            JOptionPane.showMessageDialog(this, "Ingrese al menos un garante");
            btnGarante.grabFocus();
            return false;
        }
        if (tfNro.getText().isEmpty()){
            JOptionPane.showMessageDialog(this, "Ingrese el número de contrato");
            tfNro.grabFocus();
            return false;
        }else
            if (!Datos.Procedimientos.isNumber(tfNro.getText())){
                JOptionPane.showMessageDialog(this, "Ingrese un valor válido para número de contrato");
                tfNro.grabFocus();
                return false;
            }else if (!editado) {
                try {
                    if (contratoAlquilerService.existeNumero(
                            Integer.parseInt(tfNro.getText().trim()))) {
                    JOptionPane.showMessageDialog(this, "Número de contrato existente.");
                    tfNro.grabFocus();
                    return false;
                    }
                } catch (ContratoAlquilerException ex) {
                    mostrarErrorConsulta(ex);
                    return false;
                }
            }
        if (fechaFinContrato.getDate().compareTo(FechaContrato.getDate()) <=0){
            JOptionPane.showMessageDialog(this, "Fecha Fin de contrato es menor o igual a fecha de inicio de contrato.");
            fechaFinContrato.grabFocus();
            return false;
        }
        if (tfMonto.getText().isEmpty()){
            JOptionPane.showMessageDialog(this, "Ingrese el monto inicial");
            tfMonto.grabFocus();
            return false;
        }else
            if (!Datos.Procedimientos.isNumber(tfMonto.getText())){
                JOptionPane.showMessageDialog(this, "Ingrese un valor válido para monto");
                tfMonto.grabFocus();
                return false;
            }
        
        if (tfDeposito.getText().isEmpty())            
            tfDeposito.setText("0");

        if (!Datos.Procedimientos.isNumber(tfDeposito.getText())){
            JOptionPane.showMessageDialog(this, "Ingrese un valor válido para el depósito");
            tfDeposito.grabFocus();
            return false;
        }        
        
        if (tfRecargo.getText().isEmpty()){
            JOptionPane.showMessageDialog(this, "Ingrese el recargo");
            tfRecargo.grabFocus();
            return false;
        }else
            if (!Datos.Procedimientos.isNumber(tfRecargo.getText())){
                JOptionPane.showMessageDialog(this, "Ingrese un valor válido para recargo");
                tfRecargo.grabFocus();
                return false;
            }
        if (tfReajusteAlq.getText().isEmpty()){
            JOptionPane.showMessageDialog(this, "Ingrese el reajuste");
            tfReajusteAlq.grabFocus();
            return false;
        }else
            if (!Datos.Procedimientos.isNumber(tfReajusteAlq.getText())){
                JOptionPane.showMessageDialog(this, "Ingrese un valor válido para reajuste");
                tfReajusteAlq.grabFocus();
                return false;
            }
        if (tfComision.getText().isEmpty()){
            JOptionPane.showMessageDialog(this, "Ingrese la comisión");
            tfComision.grabFocus();
            return false;
        }else
            if (!Datos.Procedimientos.isNumber(tfComision.getText())){
                JOptionPane.showMessageDialog(this, "Ingrese un valor válido para comisión");
                tfComision.grabFocus();
                return false;
            }
        if (!editado){
            ABM.FechaProximoCobro fpc = new ABM.FechaProximoCobro(this, true);
            fpc.setVisible(true);       
            if (!fpc.ok)
                return false;
            else
                fechaProximoCobro = fpc.dtFecha.getDate();
        }
            
        return true;
    }
    
    public void mostrar(){
        limpiar();
        editable(false);
        btnInmueble.setEnabled(true);
        setVisible(true);
    }
    
    private void limpiar(){
        editado = false;
        inmueble = null;
        tfComision.setText("");
        tfDireccion.setText("");
        tfMonto.setText("");
        tfNro.setText("");
        tfReajusteAlq.setText("");
        tfDeposito.setText("");
        tfRecargo.setText("1");
        tfTipo.setText("");
        limpiarTabla(this.tblGarante);
        limpiarTabla(this.tblInquilino);
        jsDia.setValue(10);
        jsMesesReajuste.setValue(6);
        cbEstado.setSelectedIndex(0);
        FechaContrato.setDate(Calendar.getInstance().getTime());
        fechaFinContrato.setDate(Calendar.getInstance().getTime());
        rbtnHonorariosPorc.setSelected(true);
        rbtnRecargoPorc.setSelected(true);
        taObs.setText("");
        
    }
    
    private void editable(boolean habilitado) {

        // Datos del inmueble: se cargan mediante búsqueda
        tfDireccion.setEditable(false);
        tfTipo.setEditable(false);

        // Datos del contrato
        tfNro.setEditable(habilitado);
        tfDeposito.setEditable(habilitado);
        tfMonto.setEditable(habilitado);
        tfComision.setEditable(habilitado);
        tfReajusteAlq.setEditable(habilitado);
        tfRecargo.setEditable(habilitado);
        taObs.setEditable(habilitado);

        // Fechas y condiciones
        FechaContrato.setEnabled(habilitado);
        fechaFinContrato.setEnabled(habilitado);
        cbEstado.setEnabled(habilitado);

        jsDia.setEnabled(habilitado);
        jsMesesReajuste.setEnabled(habilitado);

        rbtnHonorariosPorc.setEnabled(habilitado);
        rbtnHonorariosEfe.setEnabled(habilitado);
        rbtnRecargoPorc.setEnabled(habilitado);
        rbtnRecargoEfe.setEnabled(habilitado);

        // Personas
        btnInquilino.setEnabled(habilitado);
        btnAgregarInquilino.setEnabled(habilitado);

        btnGarante.setEnabled(habilitado);
        btnAgregarGarante.setEnabled(habilitado);

        tblInquilino.setEnabled(habilitado);
        tblGarante.setEnabled(habilitado);

        // Inmueble
        btnInmueble.setEnabled(true);
        btnVerInmueble.setEnabled(inmueble != null);

        // Acciones
        btnGuardar.setEnabled(habilitado);

        btnActualizarImportes.setEnabled(
                habilitado && editado);
    }

    private void editableEdicion() {
        editable(true);
        tfNro.setEditable(false);
        btnInmueble.setEnabled(false);
        btnActualizarImportes.setEnabled(false);
    }
    
    private void limpiarTabla(javax.swing.JTable tabla){
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tabla.getModel();
        while(modelo.getRowCount()>0)modelo.removeRow(0);
    }  

    private void configurarEstadosContrato() {
        cbEstado.setModel(
            new javax.swing.DefaultComboBoxModel<>(
                new String[]{
                    "Vigente",
                    "Rescindido",
                    "Finalizado"
                }
            )
        );
    }
    
    private String obtenerEstadoContrato() {
        Object estado = cbEstado.getSelectedItem();
        return estado == null
                ? ""
                : estado.toString().trim();
    }
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser FechaContrato;
    private javax.swing.JButton btnActualizarImportes;
    private javax.swing.JButton btnAdjuntarArchivos;
    private javax.swing.JButton btnAgregarGarante;
    private javax.swing.JButton btnAgregarInquilino;
    private javax.swing.JButton btnGarante;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnInmueble;
    private javax.swing.JButton btnInquilino;
    private javax.swing.JButton btnVerArchivos;
    private javax.swing.JButton btnVerInmueble;
    private javax.swing.JComboBox cbEstado;
    private com.toedter.calendar.JDateChooser fechaFinContrato;
    private javax.swing.ButtonGroup grupoHonorarios;
    private javax.swing.ButtonGroup grupoRecargo;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSpinner jsDia;
    private javax.swing.JSpinner jsMesesReajuste;
    private javax.swing.JScrollPane jscroll;
    private org.edisoncor.gui.panel.Panel panel1;
    private javax.swing.JPanel pnlCondicionesEconomicas;
    private javax.swing.JPanel pnlDatosContrato;
    private javax.swing.JPanel pnlDocumentacion;
    private javax.swing.JPanel pnlGarante;
    private javax.swing.JPanel pnlInmueble;
    private javax.swing.JPanel pnlInquilino;
    private javax.swing.JRadioButton rbtnHonorariosEfe;
    private javax.swing.JRadioButton rbtnHonorariosPorc;
    private javax.swing.JRadioButton rbtnRecargoEfe;
    private javax.swing.JRadioButton rbtnRecargoPorc;
    private javax.swing.JTextArea taObs;
    private javax.swing.JTable tblGarante;
    private javax.swing.JTable tblInquilino;
    private javax.swing.JTextField tfComision;
    private javax.swing.JTextField tfDeposito;
    private javax.swing.JTextField tfDireccion;
    private javax.swing.JTextField tfMonto;
    private javax.swing.JTextField tfNro;
    private javax.swing.JTextField tfReajusteAlq;
    private javax.swing.JTextField tfRecargo;
    private javax.swing.JTextField tfTipo;
    // End of variables declaration//GEN-END:variables
}
