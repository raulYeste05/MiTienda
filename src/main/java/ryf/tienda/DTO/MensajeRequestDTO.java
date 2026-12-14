package ryf.tienda.DTO;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class MensajeRequestDTO {
    

    @NotBlank (message = "El contenido del mensaje es obligatorio")
    private String contenido;

    private LocalDateTime fecha;

}
