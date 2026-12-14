package ryf.tienda.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter 
@Setter


public class ValoracionResponseDTO {

    private Long id;

    private Integer puntuacion;

    private String comentario;

    private LocalDateTime fecha;

    private Long idAutor;
    private Long idValorado;
    private Long idProducto;
    private Long idPedido;
    
}
