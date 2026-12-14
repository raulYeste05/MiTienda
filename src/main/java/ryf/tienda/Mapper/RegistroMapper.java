
package ryf.tienda.Mapper;

import org.springframework.stereotype.Component;

import ryf.tienda.DTO.RegistroRequestDTO;
import ryf.tienda.DTO.RegistroResponseDTO;
import ryf.tienda.Model.Usuario;

@Component
public class RegistroMapper {

    public Usuario toEntity(
            RegistroRequestDTO request,
            String passwordCifrada) {

        Usuario usuario = new Usuario();

        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordCifrada);
        usuario.setNombre(request.getNombre());
        usuario.setApellido1(request.getApellido1());
        usuario.setApellido2(request.getApellido2());
        usuario.setTelefono(request.getTelefono());
        usuario.setProvincia(request.getProvincia());
        usuario.setLocalidad(request.getLocalidad());

        return usuario;
    }

    public RegistroResponseDTO toResponseDTO(Usuario usuario) {

        return new RegistroResponseDTO(
                usuario.getId(),
                usuario.getRol().name(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getApellido1(),
                usuario.getProvincia(),
                usuario.getLocalidad()
        );
    }
}
