package inmobiliaria.inmueble.dto;

public final class SectorDTO {
    private final int id;
    private final String nombre;

    public SectorDTO(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
}
