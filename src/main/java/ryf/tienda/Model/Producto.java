package ryf.tienda.Model;

import ryf.tienda.Model.ENUM.EstadoProducto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;
import java.util.List;
import java.util.ArrayList;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.Column;



@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor
@Builder 
@Entity 
@Table (name = "Producto")


public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false)
    private String titulo;

    private String descripcion;

    @Column (nullable = false)
    private BigDecimal precio;

    private LocalDateTime fechaPublicacion;

    @Enumerated(EnumType.STRING)
    @Column (nullable = false)
    private EstadoProducto estado;

    private String ubicacion;

    @ManyToOne
    @JoinColumn (name = "id_usuario" , nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn (name = "id_categoria" , nullable = false)
    private Categoria categoria;

    //Si borrar el producto, se borran todas las imagenes asociadas
    @Builder.Default
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ImagenProducto> imagenes = new ArrayList<>();

}
