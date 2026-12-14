package ryf.tienda.Services;

import org.springframework.stereotype.Service;

import ryf.tienda.Mapper.UsuarioMapper;
import ryf.tienda.Repository.UsuarioRepository;
import ryf.tienda.DTO.EditarPerfilRequestDTO;
import ryf.tienda.DTO.UsuarioRequestDTO;
import ryf.tienda.DTO.UsuarioResponseDTO;
import ryf.tienda.Model.Usuario;
import ryf.tienda.Model.ENUM.Rol;

import java.util.List;

@Service 
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          UsuarioMapper usuarioMapper) {

        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
    }

    // Crear usuario
    public UsuarioResponseDTO crearUsuario(UsuarioRequestDTO request) {

        Usuario usuario = usuarioMapper.toEntity(request);

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return usuarioMapper.toResponseDTO(usuarioGuardado);
    }

    // Actualizar usuario
    public UsuarioResponseDTO actualizarUsuario(Long id, UsuarioRequestDTO request) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow();

        usuario.setRol(Rol.valueOf(request.getRol()));
        usuario.setNombre(request.getNombre());
        usuario.setApellido1(request.getApellido1());
        usuario.setApellido2(request.getApellido2());
        usuario.setEmail(request.getEmail());
        usuario.setTelefono(request.getTelefono());
        usuario.setFotoPerfil(request.getFotoPerfil());
        usuario.setProvincia(request.getProvincia());
        usuario.setLocalidad(request.getLocalidad());

        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        return usuarioMapper.toResponseDTO(usuarioActualizado);
    }

    // Eliminar usuario
    public void eliminarUsuario(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow();

        usuarioRepository.delete(usuario);
    }

    // Obtener usuario
    public UsuarioResponseDTO obtenerUsuario(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow();

        return usuarioMapper.toResponseDTO(usuario);
    }

    // Obtener todos los usuarios
    public List<UsuarioResponseDTO> obtenerTodosLosUsuarios() {

        List<Usuario> usuarios = usuarioRepository.findAll();

        return usuarioMapper.toResponseDTOList(usuarios);
    }

    // Obtener el usuario mediante su correo electrónico autenticado
    public UsuarioResponseDTO obtenerUsuarioPorEmail(String email) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return usuarioMapper.toResponseDTO(usuario);
    }


    // Actualizar el perfil del usuario autenticado
    public UsuarioResponseDTO actualizarMiPerfil(
            String email,
            EditarPerfilRequestDTO request) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("Usuario no encontrado"));

        usuario.setNombre(request.getNombre());
        usuario.setApellido1(request.getApellido1());
        usuario.setApellido2(request.getApellido2());
        usuario.setTelefono(request.getTelefono());
        usuario.setProvincia(request.getProvincia());
        usuario.setLocalidad(request.getLocalidad());

        Usuario usuarioActualizado = usuarioRepository.save(usuario);

        return usuarioMapper.toResponseDTO(usuarioActualizado);
    }

    
}
