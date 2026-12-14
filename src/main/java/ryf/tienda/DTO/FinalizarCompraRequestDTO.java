package ryf.tienda.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record FinalizarCompraRequestDTO(

    @Valid
    @NotNull(message = "Los datos de entrega son obligatorios")
    CompraRequestDTO datosEntrega,

    @NotNull(message = "Debes indicar el resultado del pago")
    PagoSimuladoRequestDTO.ResultadoPago resultadoPago

) {}