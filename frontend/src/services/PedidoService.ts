
import { peticionAutenticada } from './api';

import type {
    CompraRequest,
    CompraResumenResponse,
    FinalizarCompraRequest,
    CompraFinalizarResponse
} from '../types/Pedido';

// Obtener el resumen de compra
export async function obtenerResumenCompra(
    tokenReserva: string,
    datos: CompraRequest
): Promise<CompraResumenResponse> {

    const respuesta = await peticionAutenticada(
        `/api/pedidos/resumen?tokenReserva=${encodeURIComponent(tokenReserva)}`,
        {
            method: 'POST',
            body: JSON.stringify(datos)
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo preparar el resumen');
    }

    return await respuesta.json();
}

// Finalizar compra con pago simulado
export async function finalizarCompra(
    tokenReserva: string,
    datos: FinalizarCompraRequest
): Promise<CompraFinalizarResponse> {

    const respuesta = await peticionAutenticada(
        `/api/pedidos/finalizar?tokenReserva=${encodeURIComponent(tokenReserva)}`,
        {
            method: 'POST',
            body: JSON.stringify(datos)
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo finalizar la compra');
    }

    return await respuesta.json();
}

// Cancelar compra
export async function cancelarCompra(
    tokenReserva: string
): Promise<CompraFinalizarResponse> {

    const respuesta = await peticionAutenticada(
        `/api/pedidos/cancelar?tokenReserva=${encodeURIComponent(tokenReserva)}`,
        {
            method: 'POST'
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo cancelar la compra');
    }

    return await respuesta.json();
}
