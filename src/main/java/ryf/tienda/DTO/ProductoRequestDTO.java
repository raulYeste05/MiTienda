
package ryf.tienda.DTO;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductoRequestDTO {

    @NotBlank(message = "El título del producto es obligatorio")
    private String titulo;

    private String descripcion;

    @NotNull(message = "El precio del producto es obligatorio")
    @PositiveOrZero(message = "El precio no puede ser negativo")
    private BigDecimal precio;

    private String ubicacion;

    @NotNull(message = "Debes seleccionar una categoría")
    private Long idCategoria;
}
