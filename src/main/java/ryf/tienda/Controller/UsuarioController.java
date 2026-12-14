package ryf.tienda.Controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import ryf.tienda.Services.UsuarioService;
import ryf.tienda.DTO.EditarPerfilRequestDTO;
import ryf.tienda.DTO.UsuarioRequestDTO;
import ryf.tienda.DTO.UsuarioResponseDTO;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController 
@RequestMapping ("api/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Crear usuario
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crearUsuario(
            @Valid @RequestBody UsuarioRequestDTO request) {

        UsuarioResponseDTO usuario = usuarioService.crearUsuario(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    // Actualizar usuario
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestDTO request) {

        UsuarioResponseDTO usuario = usuarioService.actualizarUsuario(id, request);

        return ResponseEntity.ok(usuario);
    }

    // Eliminar usuario
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @PathVariable Long id) {

        usuarioService.eliminarUsuario(id);

        return ResponseEntity.noContent().build();
    }

    // Obtener usuario
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerUsuario(
            @PathVariable Long id) {

        UsuarioResponseDTO usuario = usuarioService.obtenerUsuario(id);

        return ResponseEntity.ok(usuario);
    }

    // Obtener todos los usuarios
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> obtenerTodosLosUsuarios() {

        List<UsuarioResponseDTO> usuarios = usuarioService.obtenerTodosLosUsuarios();

        return ResponseEntity.ok(usuarios);
    }

    // Obtener el usuario mediante su correo electrónico autenticado
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> obtenerMiPerfil(
            Authentication authentication) {

        String email = authentication.getName();

        UsuarioResponseDTO usuario =
                usuarioService.obtenerUsuarioPorEmail(email);

        return ResponseEntity.ok(usuario);
    }


    // Actualizar el perfil del usuario autenticado
    @PutMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> actualizarMiPerfil(
            Authentication authentication,
            @Valid @RequestBody EditarPerfilRequestDTO request) {

        String email = authentication.getName();

        UsuarioResponseDTO usuario =
                usuarioService.actualizarMiPerfil(email, request);

        return ResponseEntity.ok(usuario);
    }

    
}
