
package ryf.tienda.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoDetalleResponseDTO(
        Long idPedido,
        LocalDateTime fecha,
        String estado,
        BigDecimal total,

        String nombreDestinatario,
        String apellidosDestinatario,
        String telefonoContacto,
        String direccion,
        String codigoPostal,
        String localidad,
        String provincia,
        String pais,

        List<DetallePedidoResponseDTO> productos
) {}
