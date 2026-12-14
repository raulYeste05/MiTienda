
package ryf.tienda.Services;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

import ryf.tienda.DTO.RegistroRequestDTO;
import ryf.tienda.DTO.RegistroResponseDTO;
import ryf.tienda.Mapper.RegistroMapper;
import ryf.tienda.Model.Usuario;
import ryf.tienda.Model.ENUM.Rol;
import ryf.tienda.Repository.UsuarioRepository;
import ryf.tienda.Security.JwtUtil;
import ryf.tienda.Security.LoginRequest;
import ryf.tienda.Security.TokenResponse;

@Service
public class AuthService {

        private final UsuarioRepository usuarioRepository;
        private final RegistroMapper registroMapper;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authenticationManager;
        private final JwtUtil jwtUtil;
        private final ImagenPerfilService imagenPerfilService;

        public AuthService(
                        UsuarioRepository usuarioRepository,
                        RegistroMapper registroMapper,
                        PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager,
                        JwtUtil jwtUtil,
                        ImagenPerfilService imagenPerfilService) {

                this.usuarioRepository = usuarioRepository;
                this.registroMapper = registroMapper;
                this.passwordEncoder = passwordEncoder;
                this.authenticationManager = authenticationManager;
                this.jwtUtil = jwtUtil;
                this.imagenPerfilService = imagenPerfilService;
        }

        @Transactional
        public RegistroResponseDTO registrar(
                        RegistroRequestDTO request,
                        MultipartFile imagen) {

                if (usuarioRepository.existsByEmail(request.getEmail())) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "El email ya está registrado");
                }

                String passwordCifrada = passwordEncoder.encode(request.getPassword());

                Usuario usuario = registroMapper.toEntity(
                                request,
                                passwordCifrada);

                usuario.setRol(Rol.CLIENTE);

                // Guardar primero el usuario para obtener su ID
                Usuario guardado = usuarioRepository.save(usuario);

                try {

                        if (imagen != null && !imagen.isEmpty()) {

                                // Guardar la fotografía con el ID del usuario
                                String rutaImagen = imagenPerfilService.guardarImagen(
                                                imagen,
                                                guardado.getId());

                                guardado.setFotoPerfil(rutaImagen);

                        } else {

                                // Utilizar la imagen predeterminada
                                guardado.setFotoPerfil("null");
                        }

                        // Actualizar la fotografía en MySQL
                        guardado = usuarioRepository.save(guardado);

                } catch (IOException e) {

                        throw new ResponseStatusException(
                                        HttpStatus.INTERNAL_SERVER_ERROR,
                                        "Error al guardar la fotografía del usuario",
                                        e);
                }

                return registroMapper.toResponseDTO(guardado);
        }

        public TokenResponse login(LoginRequest request) {

                Authentication authentication = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getEmail(),
                                                request.getPassword()));

                UserDetails userDetails = (UserDetails) authentication.getPrincipal();

                Usuario usuario = usuarioRepository
                                .findByEmail(userDetails.getUsername())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Usuario no encontrado"));

                String token = jwtUtil.generarToken(
                                userDetails,
                                usuario.getId());

                return new TokenResponse(
                                token,
                                usuario.getRol().name());
        }
}
