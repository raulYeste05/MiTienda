
import { peticionAutenticada } from './api';
import type { ReservaResponse } from '../types/Reserva';

// Crear una reserva temporal
export async function crearReserva(
    idProducto: number
): Promise<ReservaResponse> {

    const respuesta = await peticionAutenticada(
        `/api/reservas/${idProducto}`,
        {
            method: 'POST'
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo reservar el producto');
    }

    return await respuesta.json();
}

// Recuperar una reserva después del login
export async function recuperarReserva(
    tokenReserva: string
): Promise<ReservaResponse> {

    const respuesta = await peticionAutenticada(
        '/api/reservas/recuperar',
        {
            method: 'POST',
            body: JSON.stringify({ tokenReserva })
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo recuperar la reserva');
    }

    return await respuesta.json();
}
