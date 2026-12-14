
import { useEffect, useState } from 'react';

import { useNavigate } from 'react-router-dom';

import { API_URL } from '../services/api';
import type { ProductoResponse } from '../types/Producto';
import { crearReserva, recuperarReserva } from '../services/ReservaService';


import '../styles/ProductoPage.css';

interface ProductCardProps {
    producto: ProductoResponse;
}

function ProductCard({ producto }: ProductCardProps) {

    const [modalAbierto, setModalAbierto] = useState(false);
    const [imagenSeleccionada, setImagenSeleccionada] = useState(0);

    const imagenes = producto.imagenes ?? [];

    const abrirModal = () => {
        setImagenSeleccionada(0);
        setModalAbierto(true);
    };

    const cerrarModal = () => {
        setModalAbierto(false);
    };

    const navigate = useNavigate();

    const [comprando, setComprando] = useState(false);
    const [errorCompra, setErrorCompra] = useState('');

    const manejarCompra = async () => {
        try {
            setComprando(true);
            setErrorCompra('');

            // 1. Creamos la reserva temporal del producto.
            const reserva = await crearReserva(producto.id);

            // 2. Guardamos el token para no perder la reserva al ir al login.
            sessionStorage.setItem('tokenReserva', reserva.tokenReserva);

            // 3. Si hay sesión iniciada, asociamos la reserva al usuario.
            const tokenUsuario = sessionStorage.getItem('token');

            if (tokenUsuario) {
                await recuperarReserva(reserva.tokenReserva);
                navigate('/checkout');
            } else {
                // Si no hay sesión, primero debe iniciar sesión.
                navigate('/login');
            }

        } catch (error) {
            setErrorCompra(
                error instanceof Error
                    ? error.message
                    : 'No se ha podido iniciar la compra.'
            );
        } finally {
            setComprando(false);
        }
    };

    // Permitir cerrar el modal pulsando Escape
    useEffect(() => {

        function manejarTecla(e: KeyboardEvent) {
            if (e.key === 'Escape') {
                cerrarModal();
            }
        }

        if (modalAbierto) {
            window.addEventListener('keydown', manejarTecla);
        }

        return () => {
            window.removeEventListener('keydown', manejarTecla);
        };

    }, [modalAbierto]);

    return (
        <>
            {/* TARJETA DEL PRODUCTO */}
            <article className="product-card">

                <button
                    type="button"
                    className="product-card-image-button"
                    onClick={abrirModal}
                    aria-label={`Ver detalles de ${producto.titulo}`}
                >
                    {imagenes.length > 0 ? (
                        <img
                            className="product-image"
                            src={`${API_URL}${imagenes[imagenSeleccionada].url}`}
                            alt={producto.titulo}
                        />
                    ) : (
                        <div className="product-image product-no-image">
                            Sin fotografía
                        </div>
                    )}
                </button>

                <div className="product-info">

                    <span className={`product-status ${producto.estado.toLowerCase()}`}>
                        {producto.estado}
                    </span>

                    <h3>{producto.titulo}</h3>

                    <p className="product-price">
                        {producto.precio.toLocaleString('es-ES', {
                            style: 'currency',
                            currency: 'EUR',
                        })}
                    </p>

                    <p className="product-location">
                        {producto.ubicacion || 'Ubicación no indicada'}
                    </p>

                    <button
                        type="button"
                        className="btn-ver-producto"
                        onClick={abrirModal}
                    >
                        Ver detalles
                    </button>


                    {/**Boton de comprar */}
                    <button
                        type="button"
                        className="btn-comprar"
                        onClick={manejarCompra}
                        disabled={comprando || producto.estado !== 'DISPONIBLE'}
                    >
                        {comprando ? 'Preparando compra...' : 'Comprar'}
                    </button>

                    {errorCompra && (
                        <p className="error-compra">{errorCompra}</p>
                    )}

                </div>

            </article>

            {/* VENTANA MODAL */}
            {modalAbierto && (

                <div
                    className="modal-overlay"
                    onClick={cerrarModal}
                >

                    <div
                        className="product-modal"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby={`producto-titulo-${producto.id}`}
                        onClick={(e) => e.stopPropagation()}
                    >

                        <button
                            type="button"
                            className="modal-close"
                            onClick={cerrarModal}
                            aria-label="Cerrar ventana"
                        >
                            &times;
                        </button>

                        <div className="modal-content">

                            {/* GALERÍA DE FOTOGRAFÍAS */}
                            <div className="modal-gallery">

                                <div className="modal-main-image">

                                    {imagenes.length > 0 ? (

                                        <img
                                            src={`${API_URL}${imagenes[imagenSeleccionada].url}`}
                                            alt={`${producto.titulo} - fotografía ${imagenSeleccionada + 1}`}
                                        />

                                    ) : (

                                        <div className="product-no-image">
                                            Sin fotografías disponibles
                                        </div>

                                    )}

                                </div>

                                {imagenes.length > 1 && (

                                    <div className="modal-thumbnails">

                                        {imagenes.map((imagen, index) => (
                                            <button
                                                type="button"
                                                key={imagen.id}
                                                className={
                                                    imagenSeleccionada === index
                                                        ? 'thumbnail active'
                                                        : 'thumbnail'
                                                }
                                                onClick={() => setImagenSeleccionada(index)}
                                            >
                                                <img
                                                    src={`${API_URL}${imagen.url}`}
                                                    alt={`Fotografía ${index + 1}`}
                                                />
                                            </button>
                                        ))}

                                    </div>

                                )}

                            </div>

                            {/* INFORMACIÓN DEL PRODUCTO */}
                            <div className="modal-product-info">

                                <span className={`product-status ${producto.estado.toLowerCase()}`}>
                                    {producto.estado}
                                </span>

                                <h2 id={`producto-titulo-${producto.id}`}>
                                    {producto.titulo}
                                </h2>

                                <p className="modal-price">
                                    {producto.precio.toLocaleString('es-ES', {
                                        style: 'currency',
                                        currency: 'EUR',
                                    })}
                                </p>

                                <div className="modal-divider"></div>

                                <h3>Descripción</h3>

                                <p className="modal-description">
                                    {producto.descripcion || 'Este producto no tiene descripción.'}
                                </p>

                                <div className="modal-extra-info">

                                    <p>
                                        <strong>Ubicación:</strong> {producto.ubicacion || 'No indicada'}
                                    </p>

                                    <p>
                                        <strong>Estado:</strong> {producto.estado}
                                    </p>

                                    <p>
                                        <strong>Publicado:</strong>{' '}
                                        {new Date(producto.fechaPublicacion).toLocaleDateString('es-ES')}
                                    </p>

                                    <p>
                                        <strong>Fotografías:</strong> {imagenes.length}
                                    </p>

                                    

                                </div>

                                

                            </div>

                            <button
                                        type="button"
                                        className="btn-comprar"
                                        onClick={manejarCompra}
                                        disabled={comprando || producto.estado !== 'DISPONIBLE'}
                                    >
                                        {comprando ? 'Preparando compra...' : 'Comprar'}
                                    </button>

                                    {errorCompra && (
                                        <p className="error-compra">{errorCompra}</p>
                                    )}

                        </div>

                    </div>

                </div>

            )}

        </>
    );
}

export default ProductCard;
