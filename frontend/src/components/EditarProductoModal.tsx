
import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react';

import type {
    ProductoRequest,
    ProductoResponse,
    ImagenProductoResponse
} from '../types/Producto';

import type { Categoria } from '../types/Categoria';

import {
    actualizarProducto,
    obtenerCategorias,
    eliminarImagenProducto,
    subirImagenesProducto,
    obtenerProducto
} from '../services/ProductoService';

import { API_URL } from '../services/api';

import "../styles/EditarProductoModal.css"

interface EditarProductoModalProps {
    producto: ProductoResponse;
    onCerrar: () => void;
    onGuardado: (productoActualizado: ProductoResponse) => void;
}

function EditarProductoModal({
    producto,
    onCerrar,
    onGuardado
}: EditarProductoModalProps) {

    // Datos del formulario
    const [titulo, setTitulo] = useState(producto.titulo);
    const [descripcion, setDescripcion] = useState(producto.descripcion);
    const [precio, setPrecio] = useState(String(producto.precio));
    const [ubicacion, setUbicacion] = useState(producto.ubicacion);
    const [idCategoria, setIdCategoria] = useState(String(producto.idCategoria));

    // Categorías disponibles
    const [categorias, setCategorias] = useState<Categoria[]>([]);

    // Fotografías actuales
    const imagenes: ImagenProductoResponse[] = producto.imagenes ?? [];

    // Fotografías que queremos eliminar
    const [imagenesEliminar, setImagenesEliminar] = useState<number[]>([]);

    // Fotografías nuevas seleccionadas
    const [imagenesNuevas, setImagenesNuevas] = useState<File[]>([]);

    const [cargandoCategorias, setCargandoCategorias] = useState(true);
    const [guardando, setGuardando] = useState(false);
    const [error, setError] = useState('');

    // Crear vistas previas de las fotografías nuevas
    const [previsualizaciones, setPrevisualizaciones] = useState<string[]>([]);

    useEffect(() => {
        const urls = imagenesNuevas.map(imagen =>
            URL.createObjectURL(imagen)
        );

        setPrevisualizaciones(urls);

        return () => {
            urls.forEach(url => URL.revokeObjectURL(url));
        };
    }, [imagenesNuevas]);

    // Cargar categorías
    useEffect(() => {
        async function cargarCategorias() {
            try {
                const datos = await obtenerCategorias();
                setCategorias(datos);
            } catch (error) {
                setError(
                    error instanceof Error
                        ? error.message
                        : 'No se pudieron cargar las categorías'
                );
            } finally {
                setCargandoCategorias(false);
            }
        }

        cargarCategorias();
    }, []);

    // Número de fotografías que seguirán existiendo
    const imagenesRestantes = imagenes.length - imagenesEliminar.length;

    // Añadir fotografías nuevas
    function seleccionarImagenes(evento: ChangeEvent<HTMLInputElement>) {
        const archivos = Array.from(evento.target.files ?? []);

        if (archivos.length === 0) return;

        setError('');

        const imagenesValidas = archivos.filter(imagen =>
            ['image/jpeg', 'image/png'].includes(imagen.type)
        );

        if (imagenesValidas.length !== archivos.length) {
            setError('Solo se permiten fotografías JPG o PNG.');
            evento.target.value = '';
            return;
        }

        const imagenesDemasiadas =
            imagenesRestantes + imagenesNuevas.length + imagenesValidas.length > 5;

        if (imagenesDemasiadas) {
            setError('Un producto puede tener como máximo 5 fotografías.');
            evento.target.value = '';
            return;
        }

        const imagenesGrandes = imagenesValidas.some(
            imagen => imagen.size > 5 * 1024 * 1024
        );

        if (imagenesGrandes) {
            setError('Cada fotografía puede ocupar como máximo 5 MB.');
            evento.target.value = '';
            return;
        }

        setImagenesNuevas(imagenesAnteriores => [
            ...imagenesAnteriores,
            ...imagenesValidas
        ]);

        evento.target.value = '';
    }

    // Quitar una fotografía actual (se eliminará al guardar)
    function marcarImagenParaEliminar(idImagen: number) {
        setImagenesEliminar(imagenesAnteriores => [
            ...imagenesAnteriores,
            idImagen
        ]);
    }

    // Quitar una fotografía nueva seleccionada
    function quitarImagenNueva(indice: number) {
        setImagenesNuevas(imagenesAnteriores =>
            imagenesAnteriores.filter((_, i) => i !== indice)
        );
    }

    // Guardar los cambios
    async function guardarCambios(evento: FormEvent<HTMLFormElement>) {
        evento.preventDefault();
        setError('');

        if (!titulo.trim()) {
            setError('El título es obligatorio.');
            return;
        }

        if (!descripcion.trim()) {
            setError('La descripción es obligatoria.');
            return;
        }

        const precioNumero = Number(precio);

        if (!Number.isFinite(precioNumero) || precioNumero < 0) {
            setError('Introduce un precio válido.');
            return;
        }

        if (!idCategoria) {
            setError('Selecciona una categoría.');
            return;
        }

        const datos: ProductoRequest = {
            titulo: titulo.trim(),
            descripcion: descripcion.trim(),
            precio: precioNumero,
            ubicacion: ubicacion.trim(),
            idCategoria: Number(idCategoria)
        };

        try {
            setGuardando(true);

            // 1. Actualizar los datos del producto
            await actualizarProducto(producto.id, datos);

            // 2. Eliminar las fotografías marcadas
            for (const idImagen of imagenesEliminar) {
                await eliminarImagenProducto(idImagen);
            }

            // 3. Subir las fotografías nuevas
            if (imagenesNuevas.length > 0) {
                await subirImagenesProducto(producto.id, imagenesNuevas);
            }

            // 4. Volver a consultar el producto actualizado
            const productoActualizado = await obtenerProducto(producto.id);

            // 5. Avisar a la página de que los cambios se han guardado
            onGuardado(productoActualizado);

        } catch (error) {
            setError(
                error instanceof Error
                    ? error.message
                    : 'No se pudieron guardar los cambios'
            );
        } finally {
            setGuardando(false);
        }
    }

    return (
        <div className="modal-fondo">

            <div className="modal-editar-producto">

                <div className="modal-editar-cabecera">
                    <h2>Editar producto</h2>

                    <button
                        type="button"
                        onClick={onCerrar}
                        disabled={guardando}
                        aria-label="Cerrar"
                    >
                        ×
                    </button>
                </div>

                <form onSubmit={guardarCambios}>

                    {/* Datos del producto */}
                    <div className="formulario-editar-producto">

                        <label htmlFor="titulo">Título</label>
                        <input
                            id="titulo"
                            type="text"
                            value={titulo}
                            onChange={evento => setTitulo(evento.target.value)}
                            required
                        />

                        <label htmlFor="descripcion">Descripción</label>
                        <textarea
                            id="descripcion"
                            value={descripcion}
                            onChange={evento => setDescripcion(evento.target.value)}
                            rows={4}
                            required
                        />

                        <label htmlFor="precio">Precio (€)</label>
                        <input
                            id="precio"
                            type="number"
                            min="0"
                            step="0.01"
                            value={precio}
                            onChange={evento => setPrecio(evento.target.value)}
                            required
                        />

                        <label htmlFor="ubicacion">Ubicación</label>
                        <input
                            id="ubicacion"
                            type="text"
                            value={ubicacion}
                            onChange={evento => setUbicacion(evento.target.value)}
                        />

                        <label htmlFor="categoria">Categoría</label>

                        <select
                            id="categoria"
                            value={idCategoria}
                            onChange={evento => setIdCategoria(evento.target.value)}
                            disabled={cargandoCategorias}
                            required
                        >
                            <option value="">
                                {cargandoCategorias
                                    ? 'Cargando categorías...'
                                    : 'Selecciona una categoría'}
                            </option>

                            {categorias.map(categoria => (
                                <option key={categoria.id} value={categoria.id}>
                                    {categoria.nombre}
                                </option>
                            ))}
                        </select>

                    </div>

                    {/* Fotografías actuales */}
                    <div className="seccion-imagenes-editar">

                        <h3>Fotografías actuales</h3>

                        <div className="imagenes-editar-grid">

                            {imagenes
                                .filter(imagen => !imagenesEliminar.includes(imagen.id))
                                .map(imagen => (
                                    <div className="imagen-editar-item" key={imagen.id}>

                                        <img
                                            src={`${API_URL}${imagen.url}`}
                                            alt="Fotografía del producto"
                                        />

                                        <button
                                            type="button"
                                            onClick={() => marcarImagenParaEliminar(imagen.id)}
                                            disabled={guardando}
                                            aria-label="Marcar fotografía para eliminar"
                                        >
                                            ×
                                        </button>

                                    </div>
                                ))}

                        </div>

                        {imagenesRestantes === 0 && (
                            <p>No quedan fotografías actuales.</p>
                        )}

                    </div>

                    {/* Fotografías nuevas */}
                    <div className="seccion-imagenes-editar">

                        <h3>Añadir fotografías</h3>

                        <p>
                            Puedes añadir hasta {5 - imagenesRestantes - imagenesNuevas.length}
                            {' '}fotografías más. Máximo 5 en total.
                        </p>

                        <input
                            type="file"
                            accept="image/png,image/jpeg"
                            multiple
                            onChange={seleccionarImagenes}
                            disabled={
                                guardando ||
                                imagenesRestantes + imagenesNuevas.length >= 5
                            }
                        />

                        <div className="imagenes-editar-grid">

                            {imagenesNuevas.map((imagen, indice) => (
                                <div className="imagen-editar-item" key={`${imagen.name}-${indice}`}>

                                    <img
                                        src={previsualizaciones[indice]}
                                        alt={imagen.name}
                                    />

                                    <button
                                        type="button"
                                        onClick={() => quitarImagenNueva(indice)}
                                        disabled={guardando}
                                        aria-label="Quitar fotografía nueva"
                                    >
                                        ×
                                    </button>

                                </div>
                            ))}

                        </div>

                    </div>

                    {error && (
                        <p className="mensaje-error">{error}</p>
                    )}

                    {/* Botones */}
                    <div className="modal-editar-acciones">

                        <button
                            type="button"
                            onClick={onCerrar}
                            disabled={guardando}
                        >
                            Cancelar
                        </button>

                        <button
                            type="submit"
                            disabled={guardando || cargandoCategorias}
                        >
                            {guardando ? 'Guardando...' : 'Guardar cambios'}
                        </button>

                    </div>

                </form>

            </div>

        </div>
    );
}

export default EditarProductoModal;
