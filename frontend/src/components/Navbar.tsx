
import { Link, useNavigate} from 'react-router-dom';
import { cerrarSesion } from '../services/logoutService';

import '../styles/Navbar.css';

function Navbar() {

    const navigate = useNavigate();

    // Comprobamos si existe un token JWT.
    // useLocation permite actualizar la Navbar al cambiar de ruta.
    const token = sessionStorage.getItem('token');

    // Cerrar sesión
    function handleCerrarSesion() {

        cerrarSesion();

        navigate('/');
    }

    return (
        <header className="navbar">

            {/* Logo */}
            <Link to="/" className="logo">
                MiTienda
            </Link>

            {/* Navegación */}
            <nav className="nav-links">

                <Link to="/">Inicio</Link>

                <Link to="/productos">Comprar</Link>

                {token ? (
                    <>
                        <Link to="/vender">Vender</Link>

                        <Link to="/perfil">Mi perfil</Link>

                        <Link to="/mis-productos">Mis productos</Link>

                        <button
                            type="button"
                            onClick={handleCerrarSesion}
                            className="logout-button"
                        >
                            Cerrar sesión
                        </button>
                    </>
                ) : (
                    <>
                        <Link to="/login">Iniciar sesión</Link>

                        <Link
                            to="/registro"
                            className="register-button"
                        >
                            Crear cuenta
                        </Link>
                    </>
                )}

            </nav>

        </header>
    );
}

export default Navbar;
