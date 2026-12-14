
import { useEffect, useState, type FormEvent, type ChangeEvent } from 'react';
import { useNavigate } from 'react-router-dom';

import type {
    CompraRequest,
    CompraResumenResponse,
    FinalizarCompraRequest,
    CompraFinalizarResponse,
    ResultadoPago
} from '../types/Pedido';

import {
    obtenerResumenCompra,
    finalizarCompra,
    cancelarCompra
} from '../services/PedidoService';

import '../styles/CheckoutPage.css';

function CheckoutPage() {
    const navigate = useNavigate();

    const [tokenReserva, setTokenReserva] = useState('');

    const [formulario, setFormulario] = useState<CompraRequest>({
        nombreDestinatario: '',
        apellidosDestinatario: '',
        telefonoContacto: '',
        direccion: '',
        codigoPostal: '',
        localidad: '',
        provincia: '',
        pais: 'España'
    });

    const [resumen, setResumen] = useState<CompraResumenResponse | null>(null);

    const [cargando, setCargando] = useState(false);
    const [error, setError] = useState('');

    // Comprobar que existe una reserva al entrar en el checkout.
    useEffect(() => {
        const token = sessionStorage.getItem('tokenReserva');

        if (!token) {
            navigate('/productos', { replace: true });
            return;
        }

        setTokenReserva(token);
    }, [navigate]);

    // Actualizar los campos del formulario.
    function handleChange(event: ChangeEvent<HTMLInputElement>) {
        const { name, value } = event.target;

        setFormulario((anterior) => ({
            ...anterior,
            [name]: value
        }));
    }

    // Preparar el resumen de compra.
    async function handlePrepararCompra(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        if (!tokenReserva) {
            setError('No se ha encontrado una reserva válida.');
            return;
        }

        setCargando(true);
        setError('');

        try {
            const respuesta = await obtenerResumenCompra(
                tokenReserva,
                formulario
            );

            setResumen(respuesta);

        } catch (error) {
            setError(
                error instanceof Error
                    ? error.message
                    : 'No se ha podido preparar el resumen de compra.'
            );
        } finally {
            setCargando(false);
        }
    }

    // Finalizar la compra con el resultado del pago simulado.
    async function handleFinalizarCompra(resultadoPago: ResultadoPago) {
        if (!tokenReserva) {
            setError('No se ha encontrado una reserva válida.');
            return;
        }

        setCargando(true);
        setError('');

        try {
            const datos: FinalizarCompraRequest = {
                datosEntrega: formulario,
                resultadoPago
            };

            const respuesta: CompraFinalizarResponse =
                await finalizarCompra(tokenReserva, datos);

            // Guardar el resultado para mostrarlo en la siguiente página.
            sessionStorage.setItem(
                'resultadoCompra',
                JSON.stringify(respuesta)
            );

            // La reserva ya se ha procesado.
            sessionStorage.removeItem('tokenReserva');

            navigate('/resultado-compra');

        } catch (error) {
            setError(
                error instanceof Error
                    ? error.message
                    : 'No se ha podido finalizar la compra.'
            );
        } finally {
            setCargando(false);
        }
    }

    // Cancelar la compra y liberar la reserva.
    async function handleCancelarCompra() {
        if (!tokenReserva) {
            navigate('/productos');
            return;
        }

        const confirmar = window.confirm(
            '¿Seguro que quieres cancelar esta compra?'
        );

        if (!confirmar) {
            return;
        }

        setCargando(true);
        setError('');

        try {
            const respuesta = await cancelarCompra(tokenReserva);

            sessionStorage.setItem(
                'resultadoCompra',
                JSON.stringify(respuesta)
            );

            sessionStorage.removeItem('tokenReserva');

            navigate('/resultado-compra');

        } catch (error) {
            setError(
                error instanceof Error
                    ? error.message
                    : 'No se ha podido cancelar la compra.'
            );
        } finally {
            setCargando(false);
        }
    }

    return (
        <main className="checkout-page">

            <section className="checkout-container">

                <header className="checkout-header">
                    <h1>Finalizar compra</h1>

                    <p>
                        Completa tus datos de entrega para continuar
                        con tu compra en MiTienda.
                    </p>
                </header>

                {/* FORMULARIO DE ENTREGA */}
                {!resumen && (

                    <section className="checkout-card">

                        <h2>Datos de entrega</h2>

                        <form onSubmit={handlePrepararCompra}>

                            <div className="checkout-form-grid">

                                <div className="checkout-form-group">
                                    <label htmlFor="nombreDestinatario">
                                        Nombre
                                    </label>

                                    <input
                                        id="nombreDestinatario"
                                        type="text"
                                        name="nombreDestinatario"
                                        value={formulario.nombreDestinatario}
                                        onChange={handleChange}
                                        required
                                        maxLength={100}
                                    />
                                </div>

                                <div className="checkout-form-group">
                                    <label htmlFor="apellidosDestinatario">
                                        Apellidos
                                    </label>

                                    <input
                                        id="apellidosDestinatario"
                                        type="text"
                                        name="apellidosDestinatario"
                                        value={formulario.apellidosDestinatario}
                                        onChange={handleChange}
                                        required
                                        maxLength={150}
                                    />
                                </div>

                                <div className="checkout-form-group">
                                    <label htmlFor="telefonoContacto">
                                        Teléfono
                                    </label>

                                    <input
                                        id="telefonoContacto"
                                        type="tel"
                                        name="telefonoContacto"
                                        value={formulario.telefonoContacto}
                                        onChange={handleChange}
                                        required
                                        maxLength={20}
                                    />
                                </div>

                                <div className="checkout-form-group checkout-full-width">
                                    <label htmlFor="direccion">
                                        Dirección
                                    </label>

                                    <input
                                        id="direccion"
                                        type="text"
                                        name="direccion"
                                        placeholder="Calle, número, piso..."
                                        value={formulario.direccion}
                                        onChange={handleChange}
                                        required
                                        maxLength={255}
                                    />
                                </div>

                                <div className="checkout-form-group">
                                    <label htmlFor="codigoPostal">
                                        Código postal
                                    </label>

                                    <input
                                        id="codigoPostal"
                                        type="text"
                                        name="codigoPostal"
                                        value={formulario.codigoPostal}
                                        onChange={handleChange}
                                        required
                                        maxLength={10}
                                    />
                                </div>

                                <div className="checkout-form-group">
                                    <label htmlFor="localidad">
                                        Localidad
                                    </label>

                                    <input
                                        id="localidad"
                                        type="text"
                                        name="localidad"
                                        value={formulario.localidad}
                                        onChange={handleChange}
                                        required
                                        maxLength={100}
                                    />
                                </div>

                                <div className="checkout-form-group">
                                    <label htmlFor="provincia">
                                        Provincia
                                    </label>

                                    <input
                                        id="provincia"
                                        type="text"
                                        name="provincia"
                                        value={formulario.provincia}
                                        onChange={handleChange}
                                        required
                                        maxLength={100}
                                    />
                                </div>

                                <div className="checkout-form-group">
                                    <label htmlFor="pais">
                                        País
                                    </label>

                                    <input
                                        id="pais"
                                        type="text"
                                        name="pais"
                                        value={formulario.pais}
                                        onChange={handleChange}
                                        required
                                        maxLength={100}
                                    />
                                </div>

                            </div>

                            {error && (
                                <p className="checkout-error" role="alert">
                                    {error}
                                </p>
                            )}

                            <div className="checkout-actions">

                                <button
                                    type="button"
                                    className="checkout-button-secondary"
                                    onClick={handleCancelarCompra}
                                    disabled={cargando}
                                >
                                    Cancelar compra
                                </button>

                                <button
                                    type="submit"
                                    className="checkout-button-primary"
                                    disabled={cargando}
                                >
                                    {cargando
                                        ? 'Preparando resumen...'
                                        : 'Continuar'}
                                </button>

                            </div>

                        </form>

                    </section>
                )}

                {/* RESUMEN DE COMPRA */}
                {resumen && (

                    <section className="checkout-card">

                        <h2>Resumen de tu compra</h2>

                        <div className="checkout-product-summary">

                            <div className="checkout-product-info">

                                <h3>{resumen.tituloProducto}</h3>

                                <p>
                                    {resumen.descripcionProducto ||
                                        'Sin descripción disponible.'}
                                </p>

                                <p className="checkout-product-price">
                                    {resumen.precio.toLocaleString('es-ES', {
                                        style: 'currency',
                                        currency: 'EUR'
                                    })}
                                </p>

                            </div>

                        </div>

                        <div className="checkout-divider"></div>

                        <h3>Datos de entrega</h3>

                        <div className="checkout-delivery-summary">

                            <p>
                                <strong>Destinatario:</strong>{' '}
                                {resumen.nombreDestinatario}{' '}
                                {resumen.apellidosDestinatario}
                            </p>

                            <p>
                                <strong>Teléfono:</strong>{' '}
                                {resumen.telefonoContacto}
                            </p>

                            <p>
                                <strong>Dirección:</strong>{' '}
                                {resumen.direccion}
                            </p>

                            <p>
                                <strong>Código postal:</strong>{' '}
                                {resumen.codigoPostal}
                            </p>

                            <p>
                                <strong>Localidad:</strong>{' '}
                                {resumen.localidad}
                            </p>

                            <p>
                                <strong>Provincia:</strong>{' '}
                                {resumen.provincia}
                            </p>

                            <p>
                                <strong>País:</strong>{' '}
                                {resumen.pais}
                            </p>

                        </div>

                        <div className="checkout-divider"></div>

                        <div className="checkout-total">
                            <span>Total de la compra</span>

                            <strong>
                                {resumen.total.toLocaleString('es-ES', {
                                    style: 'currency',
                                    currency: 'EUR'
                                })}
                            </strong>
                        </div>

                        {error && (
                            <p className="checkout-error" role="alert">
                                {error}
                            </p>
                        )}

                        <div className="checkout-payment">

                            <h3>Simulación del pago</h3>

                            <p>
                                Selecciona el resultado que quieres
                                simular para probar el proceso de compra.
                            </p>

                            <button
                                type="button"
                                className="checkout-button-primary"
                                onClick={() => handleFinalizarCompra('ACEPTADO')}
                                disabled={cargando}
                            >
                                {cargando
                                    ? 'Procesando...'
                                    : 'Simular pago aceptado'}
                            </button>

                            <button
                                type="button"
                                className="checkout-button-rejected"
                                onClick={() => handleFinalizarCompra('RECHAZADO')}
                                disabled={cargando}
                            >
                                {cargando
                                    ? 'Procesando...'
                                    : 'Simular pago rechazado'}
                            </button>

                            <button
                                type="button"
                                className="checkout-button-secondary"
                                onClick={() => {
                                    setResumen(null);
                                    setError('');
                                }}
                                disabled={cargando}
                            >
                                Modificar datos de entrega
                            </button>

                            <button
                                type="button"
                                className="checkout-button-cancel"
                                onClick={handleCancelarCompra}
                                disabled={cargando}
                            >
                                Cancelar compra
                            </button>

                        </div>

                    </section>
                )}

            </section>

        </main>
    );
}

export default CheckoutPage;
