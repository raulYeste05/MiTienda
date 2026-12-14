package ryf.tienda.DTO;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter


public class ValoracionRequestDTO {

    @NotNull
    @Min(1)
    @Max(5)
    private Integer puntuacion;

    @NotBlank (message = "El comentario es obligatorio")
    private String comentario;

    private LocalDateTime fecha;
    
    private Long idAutor;
    private Long idValorado;
    private Long idProducto;
    private Long idPedido;
}
