import { useEffect, useState } from 'react';

import ProductCard from '../components/ProductCard';

import { obtenerProductos } from '../services/ProductoService';

import type { ProductoResponse } from '../types/Producto';


function ProductosPage() {

    const [productos, setProductos] = useState<ProductoResponse[]>([]);
    const [cargando, setCargando] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {

        async function cargarProductos() {

            try {

                const datos = await obtenerProductos();
                setProductos(datos);

            } catch (error) {

                setError(
                    error instanceof Error
                        ? error.message
                        : 'No se pudieron cargar los productos'
                );

            } finally {
                setCargando(false);
            }
        }

        cargarProductos();

    }, []);

    if (cargando) {
        return <p>Cargando productos...</p>;
    }

    if (error) {
        return <p className="mensaje-error">{error}</p>;
    }

    return (

        <div className="productos-container">

            <h1>Todos los productos</h1>

            {productos.length === 0 ? (

                <p>Todavía no hay productos publicados.</p>

            ) : (

                <div className="productos-grid">

                    {productos.map((producto) => (

                        <ProductCard
                            key={producto.id}
                            producto={producto}
                        />

                    ))}

                </div>

            )}

        </div>
    );
}

export default ProductosPage;
