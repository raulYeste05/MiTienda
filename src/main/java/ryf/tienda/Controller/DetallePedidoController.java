package ryf.tienda.Controller;

import ryf.tienda.DTO.DetallePedidoRequestDTO;
import ryf.tienda.DTO.DetallePedidoResponseDTO;
import ryf.tienda.Services.DetallePedidoService;

import org.springframework.web.bind.annotation.PathVariable;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController 
@RequestMapping("/api/detallepedido")

public class DetallePedidoController {

    private final DetallePedidoService detallepedido;

    public DetallePedidoController(DetallePedidoService detallepedido) {
        this.detallepedido = detallepedido;
    }

    // Crear detalle pedido
    @PostMapping
    public ResponseEntity<DetallePedidoResponseDTO> crearDetallePedido(
            @Valid @RequestBody DetallePedidoRequestDTO request) {

        DetallePedidoResponseDTO detallePedido = detallepedido.crearDetallePedido(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(detallePedido);
    }


    // Obtener detalle pedido
    @GetMapping("/{id}")
    public ResponseEntity<DetallePedidoResponseDTO> obtenerDetallePedido(
            @PathVariable Long id) {

        DetallePedidoResponseDTO detallePedido = detallepedido.obtenerDetallePedido(id);

        return ResponseEntity.ok(detallePedido);
    }

    // Obtener todos los detalles pedidos
    @GetMapping
    public ResponseEntity<List<DetallePedidoResponseDTO>> obtenerTodosLosDetallesPedidos() {

        List<DetallePedidoResponseDTO> detallesPedidos = detallepedido.obtenerTodosLosDetallesPedidos();

        return ResponseEntity.ok(detallesPedidos);
    }
    

    // Actualizar detalle pedido
    @PutMapping("/{id}")
    public ResponseEntity<DetallePedidoResponseDTO> actualizarDetallePedido(
            @PathVariable Long id,
            @Valid @RequestBody DetallePedidoRequestDTO request) {

        DetallePedidoResponseDTO detallePedido = detallepedido.actualizarDetallePedido(id, request);

        return ResponseEntity.ok(detallePedido);
    }

    // Eliminar detalle pedido
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDetallePedido(
            @PathVariable Long id) {

        detallepedido.eliminarDetallePedido(id);

        return ResponseEntity.noContent().build();
    }

    

    

    
}
