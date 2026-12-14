
import { Route, Routes, Link } from 'react-router-dom';

import './styles/App.css';

import Navbar from './components/Navbar';
import RutaProtegida from './components/RutaProtegida';

import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import PerfilPage from './pages/PerfilPage';
import VenderPage from './pages/VenderPage';
import ProductosPage from './pages/ProductoPage';
import MisProductosPage from './pages/MisProductosPage';
import CheckoutPage from './pages/CheckoutPage';
import ResultadoCompraPage from './pages/ResultadoCompraPage';


function App() {

    return (
        <div className="app">

            <Navbar />

            <Routes>

                {/* Páginas públicas */}
                <Route path="/" element={<HomePage />} />

                <Route path="/login" element={<LoginPage />} />

                <Route path="/registro" element={<RegisterPage />} />

                <Route
                    path="/productos"
                    element={<ProductosPage />}
                />

                {/* Páginas protegidas */}
                <Route element={<RutaProtegida />}>

                    <Route
                        path="/perfil"
                        element={<PerfilPage />}
                    />

                    <Route
                        path="/vender"
                        element={<VenderPage />}
                    />

                    <Route
                        path="/mis-productos"
                        element={<MisProductosPage />}
                    />

                    <Route 
                        path="/checkout" 
                        element={<CheckoutPage />} 
                    />

                    <Route 
                        path="/resultado-compra" 
                        element={<ResultadoCompraPage />} 
                    />

                </Route>

            </Routes>

        </div>
    );
}

// Página principal
function HomePage() {

    return (
        <>
            <main>

                <section className="hero">

                    <p className="hero-label">TU MARKETPLACE</p>

                    <h1>Compra y vende lo que quieras</h1>

                    <p className="hero-description">
                        Encuentra productos interesantes o publica los tuyos
                        de forma sencilla.
                    </p>

                    <div className="search-box">

                        <input
                            type="text"
                            placeholder="¿Qué producto estás buscando?"
                            aria-label="Buscar productos"
                        />

                        <Link to="/productos">
                            <button type="button">
                                Buscar
                            </button>
                        </Link>

                    </div>

                </section>

                {/* Acceso al catálogo */}
                <section className="products-section">

                    <h2>Descubre nuestros productos</h2>

                    <p>
                        Explora los productos que otros usuarios han publicado
                        en MiTienda.
                    </p>

                    <div className="compra-venta-botones">

                        <Link to="/productos">
                            Comprar productos
                        </Link>

                    </div>

                </section>

                {/* Sección informativa de compra y venta */}
                <section className="compra-venta-section">

                    <h2>Compra y vende en MiTienda</h2>

                    <p>
                        Encuentra productos que te interesan o dales una
                        segunda vida vendiendo aquello que ya no necesitas.
                    </p>

                    <p>
                        En MiTienda puedes descubrir productos de otros
                        usuarios, comprar de forma sencilla y publicar
                        tus propios artículos para llegar a nuevos compradores.
                    </p>

                    <h3>¿Tienes algo que vender?</h3>

                    <p>
                        Publica tus productos, añade fotografías,
                        establece tu precio y empieza a llegar a otros usuarios.
                    </p>

                    <div className="compra-venta-botones">

                        <Link to="/productos">
                            Comprar productos
                        </Link>

                        <Link to="/vender">
                            Vender productos
                        </Link>

                    </div>

                </section>

            </main>

            <footer className="footer">
                <p>© 2026 MiTienda. Todos los derechos reservados.</p>
            </footer>
        </>
    );
}


export default App;
