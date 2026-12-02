package inmobiliaria.contrato.dto;

public final class AlquilerSeleccionDTO {
    private final int contratoId;
    private final String direccion;
    private final String inquilino;

    public AlquilerSeleccionDTO(int contratoId, String direccion, String inquilino) {
        this.contratoId = contratoId;
        this.direccion = direccion;
        this.inquilino = inquilino;
    }

    public int getContratoId() { return contratoId; }
    public String getDireccion() { return direccion; }
    public String getInquilino() { return inquilino; }
}
