
package ryf.tienda.Model;

import java.time.LocalDateTime;

import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import ryf.tienda.Model.ENUM.EstadoReserva;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "Reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identificador temporal para recuperar la reserva
    @Column(nullable = false, unique = true)
    private String tokenReserva;

    // Fecha de creación de la reserva
    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    // Fecha en la que caduca la reserva
    @Column(nullable = false)
    private LocalDateTime fechaExpiracion;

    // Estado actual de la reserva
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReserva estado;

    // Producto que se está reservando
    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    // Usuario que realiza la reserva.
    // Puede ser null si todavía no se ha registrado.
    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = true)
    private Usuario usuario;
}
