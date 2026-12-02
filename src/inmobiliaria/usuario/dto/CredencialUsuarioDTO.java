package inmobiliaria.usuario.dto;

public final class CredencialUsuarioDTO {
    private final int id;
    private final String nombre;
    private final String clave;

    public CredencialUsuarioDTO(int id, String nombre, String clave) {
        this.id = id;
        this.nombre = nombre;
        this.clave = clave;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getClave() { return clave; }
}
