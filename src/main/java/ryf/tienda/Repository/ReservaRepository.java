
package ryf.tienda.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import ryf.tienda.Model.Reserva;
import ryf.tienda.Model.ENUM.EstadoReserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByTokenReserva(String tokenReserva);

    List<Reserva> findByProductoIdAndEstado(
            Long productoId, EstadoReserva estado);

    List<Reserva> findByUsuarioIdAndEstado(
            Long usuarioId, EstadoReserva estado);

    List<Reserva> findByEstadoAndFechaExpiracionLessThanEqual(
            EstadoReserva estado, LocalDateTime fecha);



    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reserva r WHERE r.tokenReserva = :token")
    Optional<Reserva> findByTokenReservaForUpdate(
            @Param("token") String token);



    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM Reserva r
        WHERE r.producto.id = :idProducto
        AND r.estado = :estado
        """)
    List<Reserva> findByProductoAndEstadoForUpdate(
            @Param("idProducto") Long idProducto,
            @Param("estado") EstadoReserva estado);


    boolean existsByProductoIdAndEstadoAndFechaExpiracionAfter(
    Long productoId,
    EstadoReserva estado,
    LocalDateTime fecha
);
}
