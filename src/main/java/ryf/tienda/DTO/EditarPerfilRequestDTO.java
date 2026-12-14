package ryf.tienda.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EditarPerfilRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String apellido1;

    private String apellido2;

    private String telefono;

    @NotBlank(message = "La provincia es obligatoria")
    private String provincia;

    @NotBlank(message = "La localidad es obligatoria")
    private String localidad;

}

