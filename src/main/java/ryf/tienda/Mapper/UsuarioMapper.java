package ryf.tienda.Mapper;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import ryf.tienda.DTO.UsuarioRequestDTO;
import ryf.tienda.DTO.UsuarioResponseDTO;
import ryf.tienda.Model.Usuario;
import ryf.tienda.Model.ENUM.Rol;

@Component 
public class UsuarioMapper {

    public Usuario toEntity(UsuarioRequestDTO requestDTO) {
        Usuario usuario = new Usuario();
        usuario.setRol(Rol.valueOf(requestDTO.getRol()));
        usuario.setNombre(requestDTO.getNombre());
        usuario.setApellido1(requestDTO.getApellido1());
        usuario.setApellido2(requestDTO.getApellido2());
        usuario.setEmail(requestDTO.getEmail());
        usuario.setTelefono(requestDTO.getTelefono());
        usuario.setFotoPerfil(requestDTO.getFotoPerfil());
        usuario.setProvincia(requestDTO.getProvincia());
        usuario.setLocalidad(requestDTO.getLocalidad());
        return usuario;
    }

    public UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        UsuarioResponseDTO responseDTO = new UsuarioResponseDTO();
        responseDTO.setId(usuario.getId());
        responseDTO.setRol(usuario.getRol().toString());
        responseDTO.setNombre(usuario.getNombre());
        responseDTO.setApellido1(usuario.getApellido1());
        responseDTO.setApellido2(usuario.getApellido2());
        responseDTO.setEmail(usuario.getEmail());
        responseDTO.setTelefono(usuario.getTelefono());
        responseDTO.setFotoPerfil(usuario.getFotoPerfil());
        responseDTO.setProvincia(usuario.getProvincia());
        responseDTO.setLocalidad(usuario.getLocalidad());
        return responseDTO;
    }

    // Obtener todos los usuarios
    public List<UsuarioResponseDTO> toResponseDTOList(List<Usuario> usuarios) {

        List<UsuarioResponseDTO> responses = new ArrayList<>();

        for (Usuario usuario : usuarios) {
            responses.add(toResponseDTO(usuario));
        }

        return responses;
    }
    
}
