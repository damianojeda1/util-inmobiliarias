package inmobiliaria.contrato.dto;

/** Distingue la clave interna estable del numero comercial visible. */
public final class ContratoAlquilerIdentidadDTO {
    private final int idContrato;
    private final int numeroContrato;

    public ContratoAlquilerIdentidadDTO(int idContrato, int numeroContrato) {
        this.idContrato = idContrato;
        this.numeroContrato = numeroContrato;
    }

    public int getIdContrato() { return idContrato; }
    public int getNumeroContrato() { return numeroContrato; }
}
