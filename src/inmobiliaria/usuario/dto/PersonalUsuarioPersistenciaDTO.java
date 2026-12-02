package inmobiliaria.usuario.dto;

public final class PersonalUsuarioPersistenciaDTO {
    private final String nombre;
    private final String numeroDocumento;
    private final String correo;
    private final String usuario;
    private final String clave;
    private final String tipoPersona;
    private final String tipoDocumento;
    private final int idCiudad;

    public PersonalUsuarioPersistenciaDTO(String nombre,String numeroDocumento,String correo,
            String usuario,String clave,String tipoPersona,String tipoDocumento,int idCiudad){
        this.nombre=nombre;this.numeroDocumento=numeroDocumento;this.correo=correo;
        this.usuario=usuario;this.clave=clave;this.tipoPersona=tipoPersona;
        this.tipoDocumento=tipoDocumento;this.idCiudad=idCiudad;
    }
    public String getNombre(){return nombre;}
    public String getNumeroDocumento(){return numeroDocumento;}
    public String getCorreo(){return correo;}
    public String getUsuario(){return usuario;}
    public String getClave(){return clave;}
    public String getTipoPersona(){return tipoPersona;}
    public String getTipoDocumento(){return tipoDocumento;}
    public int getIdCiudad(){return idCiudad;}
}
