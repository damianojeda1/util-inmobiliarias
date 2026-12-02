package Principal;

import Datos.Instancias;
import Datos.Macros;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

public class PantallaLogin extends javax.swing.JFrame {
    private final inmobiliaria.usuario.service.AutenticacionService autenticacionService =
            new inmobiliaria.usuario.service.AutenticacionService(
                    new inmobiliaria.usuario.dao.jdbc.JdbcAutenticacionDAO(),
                    new inmobiliaria.infraestructura.jdbc.JdbcTransactionManager(
                            new inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider()));

    public PantallaLogin() {
        initComponents();

        tfUsuario.setUI(new HintTextFieldUI("Usuario", false));
        tfPassword.setUI(new HintPasswordFieldUI("Contraseña", false));

        personalizarCampo(tfUsuario);
        personalizarCampo(tfPassword);

        tfPassword.setEchoChar('\u2022');

        chbRecordar.setOpaque(false);

        this.setIconImage(new ImageIcon(
                getClass().getResource("/Recursos/Imagenes/Iconos/DG.png")
        ).getImage());

        try {
            inmobiliaria.usuario.dto.CredencialUsuarioDTO recordado=autenticacionService.obtenerRecordado();
            if (recordado!=null) {
                tfPassword.setText(recordado.getClave());
                tfUsuario.setText(recordado.getNombre());
                chbRecordar.setSelected(true);
            }
        } catch (inmobiliaria.usuario.service.AutenticacionException ex) {
            Datos.Procedimientos.escribirEnLog(
                    "Error en PantallaLogin: " + ex.toString());
        }

        pack();
        setLocationRelativeTo(null);
    }
    
    private void personalizarCampo(javax.swing.JTextField campo) {

        campo.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.PLAIN, 16));

        campo.setBackground(new java.awt.Color(245, 248, 246));
        campo.setForeground(new java.awt.Color(24, 61, 50));
        campo.setCaretColor(new java.awt.Color(24, 61, 50));

        campo.setSelectionColor(new java.awt.Color(164, 206, 89));
        campo.setSelectedTextColor(new java.awt.Color(4, 45, 32));

        campo.setBorder(
                javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );

        campo.setPreferredSize(new java.awt.Dimension(268, 38));
        campo.setOpaque(true);
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnContinuar = new javax.swing.JButton();
        chbRecordar = new javax.swing.JCheckBox();
        tfUsuario = new javax.swing.JTextField();
        tfPassword = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema de Gestión");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(4, 45, 32));

        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Recursos/Imagenes/logoOrig2.png"))); // NOI18N

        btnContinuar.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnContinuar.setForeground(new java.awt.Color(164, 206, 89));
        btnContinuar.setText("Ingresar >");
        btnContinuar.setBorderPainted(false);
        btnContinuar.setContentAreaFilled(false);
        btnContinuar.setFocusable(false);
        btnContinuar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                btnContinuarMousePressed(evt);
            }
        });

        chbRecordar.setBackground(new java.awt.Color(0, 0, 0));
        chbRecordar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chbRecordar.setForeground(new java.awt.Color(224, 233, 228));
        chbRecordar.setText("Recordarme");
        chbRecordar.setBorder(null);

        tfUsuario.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        tfUsuario.setForeground(new java.awt.Color(24, 61, 50));
        tfUsuario.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tfUsuarioKeyReleased(evt);
            }
        });

        tfPassword.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        tfPassword.setForeground(new java.awt.Color(24, 61, 50));
        tfPassword.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tfPasswordKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(jLabel1))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(chbRecordar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnContinuar)
                                .addGap(16, 16, 16))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(169, 169, 169)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(tfUsuario, javax.swing.GroupLayout.DEFAULT_SIZE, 268, Short.MAX_VALUE)
                            .addComponent(tfPassword))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnContinuar)
                    .addComponent(chbRecordar))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnContinuarMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnContinuarMousePressed
        iniciarSesion();
    }//GEN-LAST:event_btnContinuarMousePressed

    private void tfUsuarioKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfUsuarioKeyReleased
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER)
            iniciarSesion();
    }//GEN-LAST:event_tfUsuarioKeyReleased

    private void tfPasswordKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tfPasswordKeyReleased
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER)
            iniciarSesion();
    }//GEN-LAST:event_tfPasswordKeyReleased

    private void iniciarSesion(){
        this.btnContinuar.setCursor(new java.awt.Cursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            if (!this.getUser().isEmpty() && !this.getPassword().isEmpty() && controlarUsuario(this.getUser(),this.getPassword())){
                if (Instancias.getInstance().pantallaPrincipal == null)
                    Instancias.getInstance().pantallaPrincipal = new PantallaPrincipal(); 
                Instancias.getInstance().pantallaPrincipal.refrezcarListas("Cliente");
                Instancias.getInstance().pantallaPrincipal.refrezcarListas("Inmueble");  
                Instancias.getInstance().pantallaPrincipal.refrezcarListas("Alquiler");  
                Instancias.getInstance().pantallaPrincipal.refrezcarListas("AlquilerTodos");  
                Instancias.getInstance().pantallaPrincipal.setVisible(true);
                this.dispose();
            }
        } catch (inmobiliaria.usuario.service.AutenticacionException ex) {
            Datos.Procedimientos.escribirEnLog("Error en la linea 242 en la pantallaLogin: "+ex.toString());
            JOptionPane.showMessageDialog(this,ex.getMessage());
        }
        this.btnContinuar.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
    }
    
    private boolean controlarUsuario(String user,String pass)throws inmobiliaria.usuario.service.AutenticacionException{
        inmobiliaria.usuario.dto.SesionUsuarioDTO sesion=autenticacionService.autenticar(user,pass,chbRecordar.isSelected());
        if(sesion==null){
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos");
            return false;
        }
        Macros.setID_USUARIO(sesion.getIdUsuario());Macros.setID_PERSONA(sesion.getIdPersona());
        Macros.setCUIT_PROPIO(sesion.getCuitPropio());Macros.setRazonSocial(sesion.getRazonSocial());
        Macros.setCalle(sesion.getCalle());Macros.setCiudad(sesion.getCiudad());
        Macros.setProvincia(sesion.getProvincia());Macros.setTelefono(sesion.getTelefono());
        Macros.setTIPO_USUARIO(sesion.getTipoUsuario());return true;
    }
    
    private String getUser(){
     return tfUsuario.getText();
    }
    
    private String getPassword() {
        return new String(tfPassword.getPassword());
    }
    
    public void setUser(String user){
      tfUsuario.setText(user);
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnContinuar;
    public static javax.swing.JCheckBox chbRecordar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField tfPassword;
    private javax.swing.JTextField tfUsuario;
    // End of variables declaration//GEN-END:variables
}
