
import { peticionAutenticada } from './api';

import type { Categoria } from '../types/Categoria';
import type {
    ProductoRequest,
    ProductoResponse
} from '../types/Producto';


// Crear un producto
export async function crearProducto(
    datos: ProductoRequest
): Promise<ProductoResponse> {

    const respuesta = await peticionAutenticada('/api/productos', {
        method: 'POST',
        body: JSON.stringify(datos)
    });

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo publicar el producto');
    }

    return await respuesta.json();
}


// Obtener todos los productos
export async function obtenerProductos(): Promise<ProductoResponse[]> {

    const respuesta = await peticionAutenticada('/api/productos');

    if (!respuesta.ok) {
        throw new Error('No se pudieron cargar los productos');
    }

    return await respuesta.json();
}


// Obtener un producto por su ID
export async function obtenerProducto(
    idProducto: number
): Promise<ProductoResponse> {

    const respuesta = await peticionAutenticada(
        `/api/productos/${idProducto}`
    );

    if (!respuesta.ok) {
        throw new Error('No se pudo obtener el producto');
    }

    return await respuesta.json();
}


// Actualizar un producto
export async function actualizarProducto(
    idProducto: number,
    datos: ProductoRequest
): Promise<ProductoResponse> {

    const respuesta = await peticionAutenticada(
        `/api/productos/${idProducto}`,
        {
            method: 'PUT',
            body: JSON.stringify(datos)
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo actualizar el producto');
    }

    return await respuesta.json();
}


// Eliminar un producto
export async function eliminarProducto(
    idProducto: number
): Promise<void> {

    const respuesta = await peticionAutenticada(
        `/api/productos/${idProducto}`,
        {
            method: 'DELETE'
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo eliminar el producto');
    }
}


// Obtener todas las categorías
export async function obtenerCategorias(): Promise<Categoria[]> {

    const respuesta = await peticionAutenticada('/api/categorias');

    if (!respuesta.ok) {
        throw new Error('No se pudieron cargar las categorías');
    }

    return await respuesta.json();
}


// Obtener los productos del usuario autenticado
export async function obtenerMisProductos(): Promise<ProductoResponse[]> {

    const respuesta = await peticionAutenticada(
        '/api/productos/mis-productos'
    );

    if (!respuesta.ok) {
        throw new Error('No se pudieron cargar tus productos');
    }

    return await respuesta.json();
}


// Subir fotografías de un producto
export async function subirImagenesProducto(
    idProducto: number,
    imagenes: File[]
): Promise<string[]> {

    const formData = new FormData();

    imagenes.forEach((imagen) => {
        formData.append('imagenes', imagen);
    });

    const respuesta = await peticionAutenticada(
        `/api/productos/${idProducto}/imagenes`,
        {
            method: 'POST',
            body: formData
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudieron subir las imágenes');
    }

    return await respuesta.json();
}


// Eliminar una fotografía de un producto
export async function eliminarImagenProducto(
    idImagen: number
): Promise<void> {

    const respuesta = await peticionAutenticada(
        `/api/productos/imagenes/${idImagen}`,
        {
            method: 'DELETE'
        }
    );

    if (!respuesta.ok) {
        const mensaje = await respuesta.text();
        throw new Error(mensaje || 'No se pudo eliminar la fotografía');
    }
}
