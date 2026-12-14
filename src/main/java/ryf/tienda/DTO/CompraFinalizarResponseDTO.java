package ryf.tienda.DTO;

import java.math.BigDecimal;

public record CompraFinalizarResponseDTO(
    Long idPedido,
    String estado,
    BigDecimal total,
    String mensaje
) {}