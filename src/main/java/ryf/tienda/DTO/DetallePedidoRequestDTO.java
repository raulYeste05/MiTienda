package ryf.tienda.DTO;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter

public class DetallePedidoRequestDTO {

    @NotNull(message = "El precio del producto es obligatorio")
    @PositiveOrZero (message = "El precio del producto debe ser mayor que cero")
    private BigDecimal precio;

    @NotNull(message = "La cantidad del producto es obligatorio")
    @Positive (message = "La cantidad del producto debe mayor que cero")
    private Integer cantidad;

    private String descripcion;

    private Long idPedido;

    private Long idProducto;
    
}
