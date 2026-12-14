package ryf.tienda.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter

public class UsuarioResponseDTO {
    
    private Long id;

    private String rol;

    private String nombre;
    
    private String apellido1;

    private String apellido2;

    private String email;

    private String telefono;

    private String fotoPerfil;

    private String provincia;

    private String localidad;
    
}
