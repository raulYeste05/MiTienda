package ryf.tienda.DTO;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class MensajeResponseDTO {

    private Long id;

    private String contenido;

    private LocalDateTime fecha;
    
}
