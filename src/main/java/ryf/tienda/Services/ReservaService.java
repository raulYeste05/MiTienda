
package ryf.tienda.Services;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ryf.tienda.Model.Producto;
import ryf.tienda.Model.Reserva;
import ryf.tienda.Model.Usuario;
import ryf.tienda.Model.ENUM.EstadoProducto;
import ryf.tienda.Model.ENUM.EstadoReserva;
import ryf.tienda.Repository.ProductoRepository;
import ryf.tienda.Repository.ReservaRepository;
import ryf.tienda.Repository.UsuarioRepository;


@Service
public class ReservaService {

    private final ProductoRepository productoRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaService(
            ProductoRepository productoRepository,
            ReservaRepository reservaRepository,
            UsuarioRepository usuarioRepository) {

        this.productoRepository = productoRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Duración de la reserva: 15 minutos
    private static final int DURACION_RESERVA = 15;

    
   // Crear una reserva temporal
    @Transactional
    public Reserva crearReserva(Long idProducto) {

        Producto producto = productoRepository.findByIdForUpdate(idProducto)
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado"));

        if (producto.getEstado() != EstadoProducto.DISPONIBLE) {
            throw new RuntimeException(
                    "Este producto ya no está disponible");
        }

        String token = UUID.randomUUID().toString();
        LocalDateTime ahora = LocalDateTime.now();

        Reserva reserva = Reserva.builder()
                .tokenReserva(token)
                .fechaCreacion(ahora)
                .fechaExpiracion(ahora.plusMinutes(DURACION_RESERVA))
                .estado(EstadoReserva.ACTIVA)
                .producto(producto)
                .usuario(null)
                .build();

        producto.setEstado(EstadoProducto.RESERVADO);

        productoRepository.save(producto);

        return reservaRepository.save(reserva);
    }

    // Comprobar y liberar las reservas caducadas
@Transactional
public void liberarReservasCaducadas() {

    LocalDateTime ahora = LocalDateTime.now();

    List<Reserva> reservasCaducadas =
            reservaRepository.findByEstadoAndFechaExpiracionLessThanEqual(
                    EstadoReserva.ACTIVA, ahora);

    for (Reserva reservaCaducada : reservasCaducadas) {

        Long idProducto = reservaCaducada.getProducto().getId();

        // Bloquear primero el producto
        Producto producto = productoRepository.findByIdForUpdate(idProducto)
                .orElse(null);

        if (producto == null) {
            continue;
        }

        // Bloquear después la reserva
        Reserva reserva = reservaRepository
                .findByTokenReservaForUpdate(
                        reservaCaducada.getTokenReserva())
                .orElse(null);

        if (reserva == null) {
            continue;
        }

        ahora = LocalDateTime.now();

        // Comprobar que sigue activa y ha caducado
        if (reserva.getEstado() != EstadoReserva.ACTIVA
                || reserva.getFechaExpiracion().isAfter(ahora)) {
            continue;
        }

        // Marcar como expirada
        reserva.setEstado(EstadoReserva.EXPIRADA);

        // Comprobar si existe otra reserva activa y vigente
        boolean tieneReservaVigente =
                reservaRepository.existsByProductoIdAndEstadoAndFechaExpiracionAfter(
                        idProducto,
                        EstadoReserva.ACTIVA,
                        ahora
                );

        // Liberar el producto solamente si no tiene otra reserva vigente
        if (!tieneReservaVigente
                && producto.getEstado() == EstadoProducto.RESERVADO) {

            producto.setEstado(EstadoProducto.DISPONIBLE);
        }
    }
}

    // Recuperar una reserva después de iniciar sesión
    
     // Recuperar una reserva después de iniciar sesión
    @Transactional
    public Reserva recuperarReserva(
            String tokenReserva, String emailUsuario) {

        // Primero bloquear el producto
        Reserva reservaInicial = reservaRepository
                .findByTokenReserva(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        Long idProducto = reservaInicial.getProducto().getId();

        Producto producto = productoRepository.findByIdForUpdate(idProducto)
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado"));

        // Después bloquear la reserva
        Reserva reserva = reservaRepository
                .findByTokenReservaForUpdate(tokenReserva)
                .orElseThrow(() ->
                        new RuntimeException("Reserva no encontrada"));

        if (!reserva.getProducto().getId().equals(idProducto)) {
            throw new RuntimeException("La reserva ha cambiado de producto");
        }

        if (reserva.getEstado() != EstadoReserva.ACTIVA) {
            throw new RuntimeException("La reserva ya no está activa");
        }

        if (!reserva.getFechaExpiracion().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("La reserva ha caducado");
        }

        if (reserva.getUsuario() != null
                && !reserva.getUsuario().getEmail().equals(emailUsuario)) {
            throw new RuntimeException(
                    "Esta reserva pertenece a otro usuario");
        }

        if (producto.getEstado() != EstadoProducto.RESERVADO) {
            throw new RuntimeException(
                    "El producto ya no está reservado");
        }

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        reserva.setUsuario(usuario);

        return reserva;
    }

}
