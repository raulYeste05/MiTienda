package ryf.tienda.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import ryf.tienda.DTO.ValoracionRequestDTO;
import ryf.tienda.DTO.ValoracionResponseDTO;
import ryf.tienda.Services.ValoracionService;


@RestController
@RequestMapping ("api/valoracion")
public class ValoracionController {

    private final ValoracionService valoracionService;

    public ValoracionController(ValoracionService valoracionService) {
        this.valoracionService = valoracionService;
    }

    // Crear valoracion
    @PostMapping
    public ResponseEntity<ValoracionResponseDTO> crearValoracion(
            @Valid @RequestBody ValoracionRequestDTO request) {

        ValoracionResponseDTO valoracion = valoracionService.crearValoracion(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(valoracion);
    }

    // Actualizar valoracion
    @PutMapping("/{id}")
    public ResponseEntity<ValoracionResponseDTO> actualizarValoracion(
            @PathVariable Long id,
            @Valid @RequestBody ValoracionRequestDTO request) {

        ValoracionResponseDTO valoracion = valoracionService.actualizarValoracion(id, request);

        return ResponseEntity.ok(valoracion);
    }

    // Eliminar valoracion
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarValoracion(
            @PathVariable Long id) {

        valoracionService.eliminarValoracion(id);

        return ResponseEntity.noContent().build();
    }

    // Obtener valoracion
    @GetMapping("/{id}")
    public ResponseEntity<ValoracionResponseDTO> obtenerValoracion(
            @PathVariable Long id) {

        ValoracionResponseDTO valoracion = valoracionService.obtenerValoracion(id);

        return ResponseEntity.ok(valoracion);
    }

    // Obtener todos los valoraciones
    @GetMapping
    public ResponseEntity<List<ValoracionResponseDTO>> obtenerTodosLosValoraciones() {

        List<ValoracionResponseDTO> valoraciones = valoracionService.obtenerTodosLosValoraciones();

        return ResponseEntity.ok(valoraciones);
    }
    
}
