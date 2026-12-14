
import ProductCard from './ProductCard';
import type { ProductoResponse } from '../types/Producto';

import "../styles/MisProductoPage.css"

interface MisProductoCardProps {
    producto: ProductoResponse;
    onEditar: (producto: ProductoResponse) => void;
    onEliminar: (id: number) => void;
}

function MisProductoCard({
    producto,
    onEditar,
    onEliminar
}: MisProductoCardProps) {

    return (
        <div className="mis-producto-card">

            {/* Tarjeta con la información y fotografías */}
            <ProductCard producto={producto} />

            {/* Botones de gestión */}
            <div className="mis-producto-acciones">

                <button
                    type="button"
                    className="btn-editar-producto"
                    onClick={() => onEditar(producto)}
                >
                    Editar producto
                </button>

                <button
                    type="button"
                    className="btn-eliminar-producto"
                    onClick={() => onEliminar(producto.id)}
                >
                    Eliminar producto
                </button>

            </div>

        </div>
    );
}

export default MisProductoCard;
