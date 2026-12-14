
package ryf.tienda.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoCompraResponseDTO(
        Long idPedido,
        LocalDateTime fecha,
        String estado,
        BigDecimal total
) {}
