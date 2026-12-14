package ryf.tienda.Model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Collection;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import ryf.tienda.Model.ENUM.Rol;


@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor
@Builder 
@Entity 
@Table (name = "Usuario")

public class Usuario implements UserDetails {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private Rol rol;
        
        @Column (nullable = false)
        private String nombre;
        
        private String apellido1;

        private String apellido2;
        
        @Column (nullable = false, unique = true)
        private String email;
        @Column (nullable = false)
        private String password;
        
        private String telefono;
        
        private String fotoPerfil;

        private String provincia;

        private String localidad;


        
        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
        }


        @Override
        public String getUsername() {
                return email;
        }

        @Override
        public String getPassword() {
        return password;
        }

        @Override
        public boolean isAccountNonExpired() {
                return true;
        }

        @Override
        public boolean isAccountNonLocked() {
                return true;
        }

        @Override
        public boolean isCredentialsNonExpired() {
                return true;
        }

        @Override
        public boolean isEnabled() {
                return true;
        }



}
