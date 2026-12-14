package ryf.tienda.Controller;

import ryf.tienda.Services.MensajeService;
import ryf.tienda.DTO.MensajeRequestDTO;
import ryf.tienda.DTO.MensajeResponseDTO;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;


@RestController 
@RequestMapping ("api/mensaje")

public class MensajeController {

    private final MensajeService mensajeService;

    public MensajeController(MensajeService mensajeService) {
        this.mensajeService = mensajeService;
    }

    // Crear mensaje

    @PostMapping
    public ResponseEntity<MensajeResponseDTO> crearMensaje(
            @Valid @RequestBody MensajeRequestDTO request) {

        MensajeResponseDTO mensaje = mensajeService.crearMensaje(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(mensaje);
    }

    // Actualizar mensaje
    @PutMapping("/{id}")
    public ResponseEntity<MensajeResponseDTO> actualizarMensaje(
            @PathVariable Long id,
            @Valid @RequestBody MensajeRequestDTO request) {

        MensajeResponseDTO mensaje = mensajeService.actualizarMensaje(id, request);

        return ResponseEntity.ok(mensaje);
    }

    // Eliminar mensaje
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMensaje(
            @PathVariable Long id) {

        mensajeService.eliminarMensaje(id);

        return ResponseEntity.noContent().build();
    }
    
}
