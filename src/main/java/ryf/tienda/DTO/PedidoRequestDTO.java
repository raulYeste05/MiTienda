package ryf.tienda.DTO;

import java.time.LocalDateTime;
import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter

public class PedidoRequestDTO {

    private LocalDateTime fecha;

    @NotBlank (message = "El estado del pedido es obligatorio")
    private String estado;

    private BigDecimal total;

    private Long idUsuario;
    
}
