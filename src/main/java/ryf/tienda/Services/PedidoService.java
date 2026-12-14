
package ryf.tienda.Services;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ryf.tienda.DTO.CompraRequestDTO;
import ryf.tienda.DTO.FinalizarCompraRequestDTO;
import ryf.tienda.DTO.CompraFinalizarResponseDTO;
import ryf.tienda.Model.DetallePedido;
import ryf.tienda.Model.Pedido;
import ryf.tienda.Model.Producto;
import ryf.tienda.Model.Reserva;
import ryf.tienda.Model.Usuario;
import ryf.tienda.Model.ENUM.EstadoPedido;
import ryf.tienda.Model.ENUM.EstadoProducto;
import ryf.tienda.Model.ENUM.EstadoReserva;
import ryf.tienda.Repository.ProductoRepository;
import ryf.tienda.Repository.ReservaRepository;
import ryf.tienda.Repository.UsuarioRepository;
import ryf.tienda.Repository.PedidoRepository;
import ryf.tienda.Repository.DetallePedidoRepository;

@Service
public class PedidoService {

    private final ProductoRepository productoRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    public PedidoService(
            ProductoRepository productoRepository,
            ReservaRepository reservaRepository,
            UsuarioRepository usuarioRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository) {

        this.productoRepository = productoRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    // Preparar el resumen de compra
    @Transactional
    public Pedido prepararCompra(
            String tokenReserva,
            String emailUsuario,
            CompraRequestDTO request) {

        Reserva reservaInicial = reservaRepository
                .findByTokenReserva(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        Long idProducto = reservaInicial.getProducto().getId();

        Producto producto = productoRepository.findByIdForUpdate(idProducto)
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado"));

        Reserva reserva = reservaRepository
                .findByTokenReservaForUpdate(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        validarReserva(reserva, producto, emailUsuario);

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        BigDecimal total = producto.getPrecio();

        return Pedido.builder()
                .fecha(LocalDateTime.now())
                .estado(EstadoPedido.PENDIENTE)
                .total(total)
                .usuario(usuario)
                .nombreDestinatario(request.nombreDestinatario())
                .apellidosDestinatario(request.apellidosDestinatario())
                .telefonoContacto(request.telefonoContacto())
                .direccion(request.direccion())
                .codigoPostal(request.codigoPostal())
                .localidad(request.localidad())
                .provincia(request.provincia())
                .pais(request.pais())
                .build();
    }

    // Finalizar compra con pago simulado
    @Transactional
    public CompraFinalizarResponseDTO finalizarCompra(
            String tokenReserva,
            String emailUsuario,
            FinalizarCompraRequestDTO request) {

        Reserva reservaInicial = reservaRepository
                .findByTokenReserva(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        Long idProducto = reservaInicial.getProducto().getId();

        // Bloqueamos primero el producto
        Producto producto = productoRepository.findByIdForUpdate(idProducto)
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado"));

        // Después bloqueamos la reserva
        Reserva reserva = reservaRepository
                .findByTokenReservaForUpdate(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        validarReserva(reserva, producto, emailUsuario);

        // Simulación de pago rechazado
        if (request.resultadoPago()
                == ryf.tienda.DTO.PagoSimuladoRequestDTO.ResultadoPago.RECHAZADO) {

            reserva.setEstado(EstadoReserva.CANCELADA);
            producto.setEstado(EstadoProducto.DISPONIBLE);

            return new CompraFinalizarResponseDTO(
                    null,
                    "RECHAZADO",
                    producto.getPrecio(),
                    "El pago simulado ha sido rechazado. No se ha creado el pedido."
            );
        }

        // Buscar usuario autenticado
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        // Obtener los datos de entrega
        CompraRequestDTO datos = request.datosEntrega();

        // El precio siempre se obtiene del producto en la base de datos
        BigDecimal total = producto.getPrecio();

        // Crear pedido
        Pedido pedido = Pedido.builder()
                .fecha(LocalDateTime.now())
                .estado(EstadoPedido.CONFIRMADO)
                .total(total)
                .usuario(usuario)
                .nombreDestinatario(datos.nombreDestinatario())
                .apellidosDestinatario(datos.apellidosDestinatario())
                .telefonoContacto(datos.telefonoContacto())
                .direccion(datos.direccion())
                .codigoPostal(datos.codigoPostal())
                .localidad(datos.localidad())
                .provincia(datos.provincia())
                .pais(datos.pais())
                .build();

        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        // Crear detalle del pedido
        DetallePedido detalle = DetallePedido.builder()
                .precio(producto.getPrecio())
                .cantidad(1)
                .descripcion(producto.getDescripcion())
                .pedido(pedidoGuardado)
                .producto(producto)
                .build();

        detallePedidoRepository.save(detalle);

        // Actualizar estados
        reserva.setEstado(EstadoReserva.COMPLETADA);
        producto.setEstado(EstadoProducto.VENDIDO);

        return new CompraFinalizarResponseDTO(
                pedidoGuardado.getId(),
                pedidoGuardado.getEstado().name(),
                pedidoGuardado.getTotal(),
                "Compra realizada correctamente."
        );
    }

    // Cancelar una compra antes de finalizarla
    @Transactional
    public CompraFinalizarResponseDTO cancelarCompra(
            String tokenReserva,
            String emailUsuario) {

        Reserva reservaInicial = reservaRepository
                .findByTokenReserva(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        Long idProducto = reservaInicial.getProducto().getId();

        Producto producto = productoRepository.findByIdForUpdate(idProducto)
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado"));

        Reserva reserva = reservaRepository
                .findByTokenReservaForUpdate(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        validarReserva(reserva, producto, emailUsuario);

        reserva.setEstado(EstadoReserva.CANCELADA);
        producto.setEstado(EstadoProducto.DISPONIBLE);

        return new CompraFinalizarResponseDTO(
                null,
                "CANCELADO",
                producto.getPrecio(),
                "La compra se ha cancelado y el producto vuelve a estar disponible."
        );
    }

    // Comprobaciones comunes de la reserva
    private void validarReserva(
            Reserva reserva,
            Producto producto,
            String emailUsuario) {

        if (!reserva.getProducto().getId().equals(producto.getId())) {
            throw new RuntimeException(
                    "La reserva no corresponde al producto");
        }

        if (reserva.getEstado() != EstadoReserva.ACTIVA) {
            throw new RuntimeException(
                    "La reserva ya no está activa");
        }

        if (!reserva.getFechaExpiracion().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("La reserva ha caducado");
        }

        if (reserva.getUsuario() == null
                || !reserva.getUsuario().getEmail().equals(emailUsuario)) {
            throw new RuntimeException(
                    "La reserva no pertenece a este usuario");
        }

        if (producto.getEstado() != EstadoProducto.RESERVADO) {
            throw new RuntimeException(
                    "El producto ya no está reservado");
        }
    }
}
