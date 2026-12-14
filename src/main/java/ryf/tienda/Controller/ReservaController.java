
package ryf.tienda.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ryf.tienda.Model.Reserva;
import ryf.tienda.Services.ReservaService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // Crear una reserva temporal
    @PostMapping("/{idProducto}")
    public ResponseEntity<ReservaResponse> crearReserva(
            @PathVariable Long idProducto) {

        Reserva reserva = reservaService.crearReserva(idProducto);

        ReservaResponse respuesta = new ReservaResponse(
                reserva.getTokenReserva(),
                reserva.getFechaExpiracion(),
                reserva.getProducto().getId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    // DTO sencillo para devolver los datos de la reserva
    public record ReservaResponse(
            String tokenReserva,
            java.time.LocalDateTime fechaExpiracion,
            Long idProducto
    ) {}

    // Recuperar una reserva después de iniciar sesión
    @PostMapping("/recuperar")
    public ResponseEntity<ReservaResponse> recuperarReserva(
            @RequestBody RecuperarReservaRequest request,
            Authentication authentication) {

        // Obtener el email del usuario autenticado mediante JWT
        String emailUsuario = authentication.getName();

        // Recuperar y asociar la reserva al usuario
        Reserva reserva = reservaService.recuperarReserva(
                request.tokenReserva(),
                emailUsuario
        );

        ReservaResponse respuesta = new ReservaResponse(
                reserva.getTokenReserva(),
                reserva.getFechaExpiracion(),
                reserva.getProducto().getId()
        );

        return ResponseEntity.ok(respuesta);
    }

    // DTO para recibir el token de reserva
    public record RecuperarReservaRequest(String tokenReserva) {}
}
