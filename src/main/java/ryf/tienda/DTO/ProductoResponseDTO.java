package ryf.tienda.DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ProductoResponseDTO {

    private Long id;

    private String titulo;

    private String descripcion;

    private BigDecimal precio;

    private LocalDateTime fechaPublicacion;

    private String estado;

    private String ubicacion;

    private Long idUsuario;

    private Long idCategoria;

    private List<ImagenProductoResponseDTO> imagenes;
    
}
