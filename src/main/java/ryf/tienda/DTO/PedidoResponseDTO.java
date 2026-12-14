package ryf.tienda.DTO;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class PedidoResponseDTO {

    private Long id;

    private LocalDateTime fecha;

    private String estado;

    private BigDecimal total;

    private Long idUsuario;
    
}
