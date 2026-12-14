
package ryf.tienda.Controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;

import org.springframework.security.core.Authentication;

import jakarta.validation.Valid;

import ryf.tienda.DTO.ProductoRequestDTO;
import ryf.tienda.DTO.ProductoResponseDTO;
import ryf.tienda.Services.ProductoService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // Crear producto
    @PostMapping
    public ResponseEntity<ProductoResponseDTO> crearProducto(
            @Valid @RequestBody ProductoRequestDTO request,
            Authentication authentication) {

        ProductoResponseDTO producto = productoService.crearProducto(
                request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(producto);
    }

    // Actualizar producto
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> actualizarProducto(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequestDTO request,
            Authentication authentication) {

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        ProductoResponseDTO producto = productoService.actualizarProducto(
                id, request, authentication.getName(), esAdmin);

        return ResponseEntity.ok(producto);
    }

    // Eliminar producto
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @PathVariable Long id,
            Authentication authentication) {

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        productoService.eliminarProducto(
                id, authentication.getName(), esAdmin);

        return ResponseEntity.noContent().build();
    }

    // Obtener producto
    @GetMapping("/{id}")
    public ProductoResponseDTO obtenerProducto(@PathVariable Long id) {

        return productoService.obtenerProducto(id);
    }

    // Obtener todos los productos
    @GetMapping
    public List<ProductoResponseDTO> obtenerTodosLosProductos() {

        return productoService.obtenerTodosLosProductos();
    }

    //Otener los producto de un cliente en concreto
    @GetMapping("/mis-productos")
    public ResponseEntity<List<ProductoResponseDTO>> obtenerMisProductos(
            Authentication authentication) {

        List<ProductoResponseDTO> productos =
                productoService.obtenerMisProductos(authentication.getName());

        return ResponseEntity.ok(productos);
    }
}
