
package ryf.tienda.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import ryf.tienda.DTO.CompraRequestDTO;
import ryf.tienda.DTO.CompraResumenResponseDTO;
import ryf.tienda.DTO.CompraFinalizarResponseDTO;
import ryf.tienda.DTO.FinalizarCompraRequestDTO;
import ryf.tienda.Model.Pedido;
import ryf.tienda.Model.Producto;
import ryf.tienda.Model.Reserva;
import ryf.tienda.Services.PedidoService;
import ryf.tienda.Repository.ProductoRepository;
import ryf.tienda.Repository.ReservaRepository;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ReservaRepository reservaRepository;
    private final ProductoRepository productoRepository;

    public PedidoController(
            PedidoService pedidoService,
            ReservaRepository reservaRepository,
            ProductoRepository productoRepository) {

        this.pedidoService = pedidoService;
        this.reservaRepository = reservaRepository;
        this.productoRepository = productoRepository;
    }

    // Preparar resumen de compra
    @PostMapping("/resumen")
    public ResponseEntity<CompraResumenResponseDTO> prepararCompra(
            @RequestParam String tokenReserva,
            @Valid @RequestBody CompraRequestDTO request,
            Authentication authentication) {

        String emailUsuario = authentication.getName();

        Pedido pedido = pedidoService.prepararCompra(
                tokenReserva,
                emailUsuario,
                request);

        Reserva reserva = reservaRepository
                .findByTokenReserva(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        Producto producto = productoRepository
                .findById(reserva.getProducto().getId())
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado"));

        CompraResumenResponseDTO respuesta =
                new CompraResumenResponseDTO(
                        producto.getId(),
                        producto.getTitulo(),
                        producto.getDescripcion(),
                        producto.getPrecio(),
                        pedido.getNombreDestinatario(),
                        pedido.getApellidosDestinatario(),
                        pedido.getTelefonoContacto(),
                        pedido.getDireccion(),
                        pedido.getCodigoPostal(),
                        pedido.getLocalidad(),
                        pedido.getProvincia(),
                        pedido.getPais(),
                        pedido.getTotal()
                );

        return ResponseEntity.ok(respuesta);
    }

    // Finalizar compra
    @PostMapping("/finalizar")
    public ResponseEntity<CompraFinalizarResponseDTO> finalizarCompra(
            @RequestParam String tokenReserva,
            @Valid @RequestBody FinalizarCompraRequestDTO request,
            Authentication authentication) {

        String emailUsuario = authentication.getName();

        CompraFinalizarResponseDTO respuesta =
                pedidoService.finalizarCompra(
                        tokenReserva,
                        emailUsuario,
                        request);

        return ResponseEntity.ok(respuesta);
    }

    // Cancelar compra
    @PostMapping("/cancelar")
    public ResponseEntity<CompraFinalizarResponseDTO> cancelarCompra(
            @RequestParam String tokenReserva,
            Authentication authentication) {

        String emailUsuario = authentication.getName();

        CompraFinalizarResponseDTO respuesta =
                pedidoService.cancelarCompra(
                        tokenReserva,
                        emailUsuario);

        return ResponseEntity.ok(respuesta);
    }
}
