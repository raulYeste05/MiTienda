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
import ryf.tienda.DTO.CategoriaRequestDTO;
import ryf.tienda.DTO.CategoriaResponseDTO;
import ryf.tienda.Services.CategoriaService;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Crear categoria
    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> crearCategoria(
            @Valid @RequestBody CategoriaRequestDTO request) {

        CategoriaResponseDTO categoria = categoriaService.crearCategoria(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    // Obtener todas las categorias
    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> obtenerTodasLasCategorias() {

        List<CategoriaResponseDTO> categorias =
                categoriaService.obtenerTodasLasCategorias();

        return ResponseEntity.ok(categorias);
    }

    // Obtener una categoria por ID
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> obtenerCategoria(
            @PathVariable Long id) {

        CategoriaResponseDTO categoria =
                categoriaService.obtenerCategoria(id);

        return ResponseEntity.ok(categoria);
    }

    // Actualizar categoria
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> actualizarCategoria(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequestDTO request) {

        CategoriaResponseDTO categoria =
                categoriaService.actualizarCategoria(id, request);

        return ResponseEntity.ok(categoria);
    }

    // Eliminar categoria
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(
            @PathVariable Long id) {

        categoriaService.eliminarCategoria(id);

        return ResponseEntity.noContent().build();
    }
}