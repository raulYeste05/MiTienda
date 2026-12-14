import { peticionAutenticada } from './api';
import type { Usuario } from '../types/Usuario';

// Obtener el perfil del usuario autenticado
export async function obtenerMiPerfil(): Promise<Usuario> {

    const respuesta = await peticionAutenticada('/api/usuario/me');

    if (!respuesta.ok) {
        throw new Error(`Error al obtener el perfil: ${respuesta.status}`);
    }

    const usuario: Usuario = await respuesta.json();

    return usuario;
}

// Actualizar el perfil del usuario autenticado
export async function actualizarMiPerfil(
    datos: Omit<Usuario, 'id' | 'rol' | 'email' | 'fotoPerfil'>
): Promise<Usuario> {

    const respuesta = await peticionAutenticada('/api/usuario/me', {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(datos)
    });

    if (!respuesta.ok) {
        throw new Error(`Error al actualizar el perfil: ${respuesta.status}`);
    }

    const usuario: Usuario = await respuesta.json();

    return usuario;
}
