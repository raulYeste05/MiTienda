
import { useEffect, useState } from 'react';

import MisProductoCard from '../components/MiProductoCard';
import EditarProductoModal from '../components/EditarProductoModal';

import {
    obtenerMisProductos,
    eliminarProducto
} from '../services/ProductoService';

import type { ProductoResponse } from '../types/Producto';

function MisProductosPage() {

    const [productos, setProductos] = useState<ProductoResponse[]>([]);
    const [productoEditar, setProductoEditar] = useState<ProductoResponse | null>(null);
    const [cargando, setCargando] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {

        async function cargarMisProductos() {

            try {
                const datos = await obtenerMisProductos();
                setProductos(datos);

            } catch (error) {

                setError(
                    error instanceof Error
                        ? error.message
                        : 'No se pudieron cargar tus productos'
                );

            } finally {
                setCargando(false);
            }
        }

        cargarMisProductos();

    }, []);

    // Eliminar un producto
    async function Eliminarproducto(idProducto: number) {

        const confirmar = window.confirm(
            '¿Estás seguro de que quieres eliminar este producto?'
        );

        if (!confirmar) return;

        try {

            await eliminarProducto(idProducto);

            setProductos(productosAnteriores =>
                productosAnteriores.filter(
                    producto => producto.id !== idProducto
                )
            );

        } catch (error) {

            alert(
                error instanceof Error
                    ? error.message
                    : 'No se pudo eliminar el producto'
            );
        }
    }

    // Editar un producto (lo implementaremos después)
    function Editarproducto(producto: ProductoResponse) {
        setProductoEditar(producto);
    }

    if (cargando) {
        return <p>Cargando tus productos...</p>;
    }

    if (error) {
        return <p className="mensaje-error">{error}</p>;
    }

    return (

        <main className="productos-container">

            <h1>Mis productos</h1>

            <p>
                Aquí puedes consultar y gestionar los productos que has publicado.
            </p>

            {productos.length === 0 ? (

                <p>
                    Todavía no has publicado ningún producto.
                </p>

            ) : (

                <div className="productos-grid">

                    {productos.map(producto => (

                        <MisProductoCard
                            key={producto.id}
                            producto={producto}
                            onEditar={Editarproducto}
                            onEliminar={Eliminarproducto}
                        />

                    ))}

                </div>



            )}

            {productoEditar && (
                <EditarProductoModal
                    producto={productoEditar}
                    onCerrar={() => setProductoEditar(null)}
                    onGuardado={(productoActualizado) => {

                        setProductos(productosAnteriores =>
                            productosAnteriores.map(producto =>
                                producto.id === productoActualizado.id
                                    ? productoActualizado
                                    : producto
                            )
                        );

                        setProductoEditar(null);
                    }}
                />
            )}

        </main>
    );
}

export default MisProductosPage;
