package ryf.tienda.DTO;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class DetallePedidoResponseDTO {

    private Long id;

    private BigDecimal precio;

    private Integer cantidad;

    private String descripcion;

    private Long idPedido;

    private Long idProducto;
    
}
