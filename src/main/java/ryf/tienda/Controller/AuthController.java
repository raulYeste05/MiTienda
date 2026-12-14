
package ryf.tienda.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestPart;

import jakarta.validation.Valid;
import ryf.tienda.DTO.RegistroRequestDTO;
import ryf.tienda.DTO.RegistroResponseDTO;
import ryf.tienda.Security.LoginRequest;
import ryf.tienda.Security.TokenResponse;
import ryf.tienda.Services.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    //Poder registrar las datos de la fotos 
    @PostMapping(value = "/registro", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RegistroResponseDTO> registrar(

            @Valid @RequestPart("datos") RegistroRequestDTO request,

            @RequestPart(value = "imagen", required = false) MultipartFile imagen) {

        RegistroResponseDTO respuesta = authService.registrar(request, imagen);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody LoginRequest request) {

        TokenResponse respuesta = authService.login(request);

        return ResponseEntity.ok(respuesta);
    }
}
