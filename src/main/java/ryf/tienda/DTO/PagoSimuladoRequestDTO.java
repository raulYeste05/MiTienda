package ryf.tienda.DTO;

import jakarta.validation.constraints.NotNull;

public record PagoSimuladoRequestDTO(

    @NotNull(message = "Debes indicar el resultado del pago")
    ResultadoPago resultado

) {

    public enum ResultadoPago {
        ACEPTADO,
        RECHAZADO
    }
}