package inmobiliaria.usuario.dto;

public final class SesionUsuarioDTO {
    private final int idUsuario,idPersona;private final String tipoUsuario,cuitPropio,razonSocial,calle,ciudad,provincia,telefono;
    public SesionUsuarioDTO(int idUsuario,int idPersona,String tipoUsuario,String cuitPropio,
            String razonSocial,String calle,String ciudad,String provincia,String telefono){
        this.idUsuario=idUsuario;this.idPersona=idPersona;this.tipoUsuario=tipoUsuario;
        this.cuitPropio=cuitPropio;this.razonSocial=razonSocial;this.calle=calle;
        this.ciudad=ciudad;this.provincia=provincia;this.telefono=telefono;
    }
    public int getIdUsuario(){return idUsuario;}public int getIdPersona(){return idPersona;}
    public String getTipoUsuario(){return tipoUsuario;}public String getCuitPropio(){return cuitPropio;}
    public String getRazonSocial(){return razonSocial;}public String getCalle(){return calle;}
    public String getCiudad(){return ciudad;}public String getProvincia(){return provincia;}
    public String getTelefono(){return telefono;}
}
