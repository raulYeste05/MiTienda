
package ryf.tienda.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RegistroResponseDTO {

    private Long id;
    private String rol;
    private String email;
    private String nombre;
    private String apellido1;
    private String provincia;
    private String localidad;
}
