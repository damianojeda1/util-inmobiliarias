package inmobiliaria.contrato.dto;

public final class PersonaContratoDTO {
    private final int id;
    private final String nombre;

    public PersonaContratoDTO(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
}
