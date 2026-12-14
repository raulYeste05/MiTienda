package ryf.tienda.Model;

import java.time.LocalDateTime;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;



@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor
@Builder 
@Table (name = "Valoracion")

@Entity
public class Valoracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer puntuacion;

    private String comentario;

    private LocalDateTime fecha;


    @ManyToOne
    @JoinColumn (name = "id_usuario" , nullable = false)
    private Usuario autor;

    @ManyToOne
    @JoinColumn (name = "id_usuario_valorado" , nullable = false)
    private Usuario valorado;

    @ManyToOne
    @JoinColumn (name = "id_producto" , nullable = false)
    private Producto producto;

    @ManyToOne
    @JoinColumn (name = "id_pedido" , nullable = false)
    private Pedido pedido;
    
}
