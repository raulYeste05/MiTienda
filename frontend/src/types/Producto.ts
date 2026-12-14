export interface ProductoRequest {
    titulo: string;
    descripcion: string;
    precio: number;
    ubicacion: string;
    idCategoria: number;
}


export interface ImagenProductoResponse {
    id: number;
    url: string;
}

export interface ProductoResponse {
    id: number;
    titulo: string;
    descripcion: string;
    precio: number;
    fechaPublicacion: string;
    estado: string;
    ubicacion: string;
    idUsuario: number;
    idCategoria: number;
    imagenes: ImagenProductoResponse[];
}
