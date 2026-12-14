package ryf.tienda.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter


public class UsuarioRequestDTO {
    
    private String rol;

    @NotBlank (message = "El nombre del usuario es obligatorio")
    private String nombre;
    
    private String apellido1;

    private String apellido2;

    @NotBlank (message = "El email del usuario es obligatorio")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    private String telefono;

    private String fotoPerfil;

    private String provincia;

    private String localidad;


}
