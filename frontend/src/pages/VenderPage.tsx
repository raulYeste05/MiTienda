import {
    useEffect,
    useState,
    type FormEvent,
    type ChangeEvent
} from 'react';

import {
    obtenerCategorias,
    crearProducto,
    subirImagenesProducto
} from '../services/ProductoService';

import type { Categoria } from '../types/Categoria';

import '../styles/VenderPage.css';

const MAX_IMAGENES = 5;
const MAX_TAMANO = 5 * 1024 * 1024;

const TIPOS_PERMITIDOS = [
    'image/jpeg',
    'image/png'
];

function VenderPage() {

    // Datos del formulario
    const [titulo, setTitulo] = useState('');
    const [descripcion, setDescripcion] = useState('');
    const [precio, setPrecio] = useState('');
    const [ubicacion, setUbicacion] = useState('');
    const [idCategoria, setIdCategoria] = useState('');

    // Fotografías seleccionadas
    const [imagenes, setImagenes] = useState<File[]>([]);
    const [previsualizaciones, setPrevisualizaciones] = useState<string[]>([]);

    // Categorías disponibles
    const [categorias, setCategorias] = useState<Categoria[]>([]);

    // Estados de la página
    const [cargando, setCargando] = useState(false);
    const [cargandoCategorias, setCargandoCategorias] = useState(true);
    const [error, setError] = useState('');
    const [mensaje, setMensaje] = useState('');

    // Cargar categorías al entrar en la página
    useEffect(() => {

        async function cargarCategorias() {

            try {
                const datos = await obtenerCategorias();
                setCategorias(datos);

            } catch (error) {
                setError(
                    error instanceof Error
                        ? error.message
                        : 'Error al cargar las categorías'
                );

            } finally {
                setCargandoCategorias(false);
            }
        }

        cargarCategorias();

    }, []);

    // Crear las vistas previas de las fotografías
    useEffect(() => {

        const urls = imagenes.map((imagen) =>
            URL.createObjectURL(imagen)
        );

        setPrevisualizaciones(urls);

        return () => {
            urls.forEach((url) => URL.revokeObjectURL(url));
        };

    }, [imagenes]);

    // Seleccionar y validar fotografías
    function handleSeleccionImagenes(
        e: ChangeEvent<HTMLInputElement>
    ) {

        setError('');
        setMensaje('');

        const archivos = Array.from(e.target.files ?? []);

        // Permitir volver a seleccionar los mismos archivos
        e.target.value = '';

        if (archivos.length > MAX_IMAGENES) {
            setError(`Solo puedes seleccionar un máximo de ${MAX_IMAGENES} fotografías.`);
            return;
        }

        for (const archivo of archivos) {

            if (!TIPOS_PERMITIDOS.includes(archivo.type)) {
                setError('Solo se permiten imágenes JPG, JPEG y PNG.');
                return;
            }

            if (archivo.size > MAX_TAMANO) {
                setError(`La imagen "${archivo.name}" supera el tamaño máximo de 5 MB.`);
                return;
            }
        }

        setImagenes(archivos);
    }

    // Eliminar una fotografía seleccionada
    function eliminarImagen(indice: number) {

        setImagenes((imagenesActuales) =>
            imagenesActuales.filter((_, i) => i !== indice)
        );
    }

    // Limpiar formulario
    function limpiarFormulario() {
        setTitulo('');
        setDescripcion('');
        setPrecio('');
        setUbicacion('');
        setIdCategoria('');
        setImagenes([]);
    }

    // Publicar producto y fotografías
    async function handleSubmit(e: FormEvent<HTMLFormElement>) {

        e.preventDefault();

        setError('');
        setMensaje('');

        if (!idCategoria) {
            setError('Debes seleccionar una categoría');
            return;
        }

        try {

            setCargando(true);

            // 1. Crear el producto
            const producto = await crearProducto({
                titulo: titulo.trim(),
                descripcion: descripcion.trim(),
                precio: Number(precio),
                ubicacion: ubicacion.trim(),
                idCategoria: Number(idCategoria)
            });

            // 2. Subir las fotografías asociadas al producto
            if (imagenes.length > 0) {

                try {

                    await subirImagenesProducto(producto.id, imagenes);

                    setMensaje('¡Producto y fotografías publicados correctamente!');

                } catch (error) {

                    setMensaje(
                        'El producto se ha publicado correctamente, pero no se pudieron subir las fotografías: ' +
                        (error instanceof Error
                            ? error.message
                            : 'Error desconocido')
                    );
                }

            } else {

                setMensaje('¡Producto publicado correctamente!');
            }

            limpiarFormulario();

        } catch (error) {

            setError(
                error instanceof Error
                    ? error.message
                    : 'Ha ocurrido un error al publicar el producto'
            );

        } finally {
            setCargando(false);
        }
    }

    return (

        <div className="vender-container">

            <div className="vender-header">
                <h1>Publicar un producto</h1>
                <p>
                    Completa los datos para poner tu producto a la venta.
                </p>
            </div>

            <form className="vender-form" onSubmit={handleSubmit}>

                <div className="form-group">
                    <label htmlFor="titulo">
                        Nombre del producto
                    </label>

                    <input
                        id="titulo"
                        type="text"
                        placeholder="Ej. iPhone 13"
                        value={titulo}
                        onChange={(e) => setTitulo(e.target.value)}
                        required
                    />
                </div>

                <div className="form-group">
                    <label htmlFor="descripcion">
                        Descripción
                    </label>

                    <textarea
                        id="descripcion"
                        placeholder="Describe tu producto..."
                        value={descripcion}
                        onChange={(e) => setDescripcion(e.target.value)}
                        rows={5}
                    />
                </div>

                <div className="form-group">
                    <label htmlFor="precio">
                        Precio (€)
                    </label>

                    <input
                        id="precio"
                        type="number"
                        placeholder="Ej. 350"
                        min="0"
                        step="0.01"
                        value={precio}
                        onChange={(e) => setPrecio(e.target.value)}
                        required
                    />
                </div>

                <div className="form-group">
                    <label htmlFor="ubicacion">
                        Ubicación
                    </label>

                    <input
                        id="ubicacion"
                        type="text"
                        placeholder="Ej. Jaén"
                        value={ubicacion}
                        onChange={(e) => setUbicacion(e.target.value)}
                    />
                </div>

                <div className="form-group">
                    <label htmlFor="categoria">
                        Categoría
                    </label>

                    <select
                        id="categoria"
                        value={idCategoria}
                        onChange={(e) => setIdCategoria(e.target.value)}
                        required
                        disabled={cargandoCategorias}
                    >
                        <option value="">
                            {cargandoCategorias
                                ? 'Cargando categorías...'
                                : 'Selecciona una categoría'}
                        </option>

                        {categorias.map((categoria) => (
                            <option
                                key={categoria.id}
                                value={categoria.id}
                            >
                                {categoria.nombre}
                            </option>
                        ))}
                    </select>
                </div>

                {/* Selección de fotografías */}
                <div className="form-group">
                    <label htmlFor="imagenes">
                        Fotografías del producto
                    </label>

                    <input
                        id="imagenes"
                        type="file"
                        accept="image/jpeg,image/png"
                        multiple
                        onChange={handleSeleccionImagenes}
                        disabled={cargando}
                    />

                    <small>
                        Puedes seleccionar hasta 5 fotografías JPG o PNG,
                        con un máximo de 5 MB cada una.
                    </small>
                </div>

                {/* Vista previa de fotografías */}
                {previsualizaciones.length > 0 && (

                    <div className="imagenes-preview">

                        {previsualizaciones.map((url, indice) => (

                            <div className="imagen-preview" key={url}>

                                <img
                                    src={url}
                                    alt={`Fotografía ${indice + 1}`}
                                />

                                <button
                                    type="button"
                                    onClick={() => eliminarImagen(indice)}
                                    disabled={cargando}
                                    aria-label={`Eliminar fotografía ${indice + 1}`}
                                >
                                    ×
                                </button>

                            </div>

                        ))}

                    </div>
                )}

                {error && (
                    <p className="mensaje-error">{error}</p>
                )}

                {mensaje && (
                    <p className="mensaje-exito">{mensaje}</p>
                )}

                <button
                    type="submit"
                    className="btn-publicar"
                    disabled={cargando || cargandoCategorias}
                >
                    {cargando ? 'Publicando producto...' : 'Publicar producto'}
                </button>

            </form>

        </div>
    );
}

export default VenderPage;
