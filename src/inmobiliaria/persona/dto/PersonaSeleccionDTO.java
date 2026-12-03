package inmobiliaria.persona.dto;

public final class PersonaSeleccionDTO {
    private final int id;
    private final String nombre;
    private final String documento,mail,telefono,direccion,localidad;

    public PersonaSeleccionDTO(int id, String nombre) {
        this(id,nombre,"","","","","");
    }
    public PersonaSeleccionDTO(int id,String nombre,String documento,String mail,String telefono,String direccion,String localidad){this.id=id;this.nombre=nombre;this.documento=documento;this.mail=mail;this.telefono=telefono;this.direccion=direccion;this.localidad=localidad;}

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDocumento(){return documento;}public String getMail(){return mail;}public String getTelefono(){return telefono;}public String getDireccion(){return direccion;}public String getLocalidad(){return localidad;}
}
