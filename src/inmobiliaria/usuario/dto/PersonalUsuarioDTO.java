package inmobiliaria.usuario.dto;

public final class PersonalUsuarioDTO {
    private final int idPersona;
    private final String tipoPersona;
    private final String nombre;
    private final String numeroDocumento;
    private final String correo;
    private final String usuario;
    private final String clave;

    public PersonalUsuarioDTO(int idPersona,String tipoPersona,String nombre,
            String numeroDocumento,String correo,String usuario,String clave){
        this.idPersona=idPersona;this.tipoPersona=tipoPersona;this.nombre=nombre;
        this.numeroDocumento=numeroDocumento;this.correo=correo;
        this.usuario=usuario;this.clave=clave;
    }
    public int getIdPersona(){return idPersona;}
    public String getTipoPersona(){return tipoPersona;}
    public String getNombre(){return nombre;}
    public String getNumeroDocumento(){return numeroDocumento;}
    public String getCorreo(){return correo;}
    public String getUsuario(){return usuario;}
    public String getClave(){return clave;}
}
