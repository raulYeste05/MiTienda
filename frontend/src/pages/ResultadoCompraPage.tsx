
import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';

import type { CompraFinalizarResponse } from '../types/Pedido';

import '../styles/ResultadoCompraPage.css';

function ResultadoCompraPage() {
    const navigate = useNavigate();

    const [resultado, setResultado] =
        useState<CompraFinalizarResponse | null>(null);

    useEffect(() => {
        const resultadoGuardado = sessionStorage.getItem('resultadoCompra');

        if (!resultadoGuardado) {
            navigate('/productos', { replace: true });
            return;
        }

        try {
            const datos: CompraFinalizarResponse =
                JSON.parse(resultadoGuardado);

            setResultado(datos);

        } catch {
            sessionStorage.removeItem('resultadoCompra');
            navigate('/productos', { replace: true });
        }
    }, [navigate]);

    if (!resultado) {
        return null;
    }

    const estado = resultado.estado.toUpperCase();

    const compraCompletada =
        estado === 'CONFIRMADO' || estado === 'COMPLETADO';

    const compraCancelada =
        estado === 'CANCELADO' || estado === 'CANCELADA';

    const pagoRechazado =
        estado === 'RECHAZADO' || estado === 'EXPIRADO' || estado === 'EXPIRADA';

    let titulo = 'No se ha podido completar la compra';
    let descripcion = resultado.mensaje;
    let icono = '!';
    let clase = 'resultado-error';

    if (compraCompletada) {
        titulo = '¡Compra realizada correctamente!';
        descripcion = resultado.mensaje ||
            'Tu pedido se ha registrado correctamente en MiTienda.';
        icono = '✓';
        clase = 'resultado-exito';

    } else if (compraCancelada) {
        titulo = 'Compra cancelada';
        descripcion = resultado.mensaje ||
            'La operación se ha cancelado y no se ha completado el pedido.';
        icono = '×';
        clase = 'resultado-cancelado';

    } else if (pagoRechazado) {
        titulo = 'Pago no completado';
        descripcion = resultado.mensaje ||
            'El pago ha sido rechazado y no se ha completado la compra.';
        icono = '!';
        clase = 'resultado-error';
    }

    function volverAProductos() {
        sessionStorage.removeItem('resultadoCompra');
        navigate('/productos');
    }

    return (
        <main className="resultado-page">

            <section className={`resultado-card ${clase}`}>

                <div className="resultado-icono">
                    {icono}
                </div>

                <h1>{titulo}</h1>

                <p className="resultado-descripcion">
                    {descripcion}
                </p>

                <div className="resultado-detalles">

                    <div className="resultado-detalle">
                        <span>Estado</span>
                        <strong>{resultado.estado}</strong>
                    </div>

                    <div className="resultado-detalle">
                        <span>Importe</span>
                        <strong>
                            {resultado.total.toLocaleString('es-ES', {
                                style: 'currency',
                                currency: 'EUR'
                            })}
                        </strong>
                    </div>

                    {resultado.idPedido !== null && (
                        <div className="resultado-detalle">
                            <span>Número de pedido</span>
                            <strong>#{resultado.idPedido}</strong>
                        </div>
                    )}

                </div>

                <div className="resultado-acciones">

                    <button
                        type="button"
                        className="resultado-button-primary"
                        onClick={volverAProductos}
                    >
                        Volver a productos
                    </button>

                    {compraCompletada && (
                        <Link
                            to="/perfil"
                            className="resultado-button-secondary"
                            onClick={() => {
                                sessionStorage.removeItem('resultadoCompra');
                            }}
                        >
                            Ir a mi perfil
                        </Link>
                    )}

                </div>

            </section>

        </main>
    );
}

export default ResultadoCompraPage;
