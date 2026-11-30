package Principal;

import Datos.Instancias;
import Datos.Macros;
import ProcedimientosSQL.SqlMetodo;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

public class PantallaLogin extends javax.swing.JFrame {
    public static SqlMetodo sql= new SqlMetodo();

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

        String where = " recordar_usuario = 'true' limit 1";

        try {
            ResultSet rs = sql.getByWhere("inmobiliaria.usuario", where);

            if (rs.next()) {
                tfPassword.setText(rs.getString("clave_usuario"));
                tfUsuario.setText(rs.getString("nombre_usuario"));
                chbRecordar.setSelected(true);
            }

        } catch (SQLException ex) {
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
                ResultSet tipoUsuario = SqlMetodo.runQuery("SELECT tipo_persona\n" +
                                          "FROM inmobiliaria.persona WHERE id_persona = '"+Macros.getID_PERSONA()+"'"); 
                if (tipoUsuario.next()){
                    if (tipoUsuario.getString(1).equals("Administrador") || tipoUsuario.getString(1).equals("Empresa"))
                        Macros.setTIPO_USUARIO("Titular");
                    else
                        Macros.setTIPO_USUARIO(tipoUsuario.getString(1));
                }
                this.dispose();
            }
        } catch (SQLException ex) {
            Datos.Procedimientos.escribirEnLog("Error en la linea 242 en la pantallaLogin: "+ex.toString());
        }
        this.btnContinuar.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
    }
    
    private boolean controlarUsuario( String user, String pass) throws SQLException{
        boolean control = false;
        String [] columna = {"recordar_usuario"};
        String [] valor = {"true"};
        String where=" nombre_usuario = '" + user + "' and clave_usuario = '" + pass + "'";
        ResultSet rs = sql.getByWhere("inmobiliaria.usuario", where);
        if (rs.next()){
            control = user.equals(rs.getString("nombre_usuario")) && pass.equals(rs.getString("clave_usuario"));
            if (control == true){
                Macros.setID_USUARIO(rs.getInt("id_usuario"));
                Macros.setID_PERSONA(rs.getInt("id_persona_usuario"));
            }
            llenarMacros(control,rs);
            if (control && chbRecordar.isSelected() && (rs.getString("recordar_usuario").equals("f")))
                sql.update("inmobiliaria.usuario", columna, valor, where);  
            String [] value = {"false"};
            if (control && !chbRecordar.isSelected() && (rs.getString("recordar_usuario").equals("t")))
                sql.update("inmobiliaria.usuario", columna, value, where);  
        }
        else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos");
        }
            
        return control;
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
    
    private void llenarMacros(boolean control, ResultSet rsUsuario) throws SQLException {   
        String consulta="SELECT id_persona, razonsocial_persona, tipodoc_persona, nrodoc_persona, \n" +
                        "mail_persona, telefono_persona, direccion_persona, estado_persona, \n" +
                        "tipo_persona, id_ciudad_persona, nombre_ciudad, nombre_provincia\n" +
                        " FROM inmobiliaria.persona INNER JOIN inmobiliaria.ciudad ON id_ciudad_persona = id_ciudad "+
                        "INNER JOIN inmobiliaria.provincia ON id_provincia_ciudad =  id_provincia "+ 
                        "WHERE tipo_persona = 'Titular'";
        System.out.println(rsUsuario.getInt("id_persona_usuario"));
        ResultSet pers= SqlMetodo.runQuery(consulta);
        if (pers.next() == true){
            Macros.setCUIT_PROPIO(pers.getString("nrodoc_persona"));
            Macros.setRazonSocial(pers.getString("razonsocial_persona"));
            Macros.setCalle(pers.getString("direccion_persona"));
            Macros.setCiudad(pers.getString("nombre_ciudad"));
            Macros.setProvincia(pers.getString("nombre_provincia")); 
            Macros.setTelefono(pers.getString("telefono_persona"));
            Macros.setTIPO_USUARIO(pers.getString("tipo_persona"));
        }      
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
