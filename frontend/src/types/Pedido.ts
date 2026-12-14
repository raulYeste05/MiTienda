
export interface CompraRequest {
    nombreDestinatario: string;
    apellidosDestinatario: string;
    telefonoContacto: string;
    direccion: string;
    codigoPostal: string;
    localidad: string;
    provincia: string;
    pais: string;
}

export interface CompraResumenResponse {
    idProducto: number;
    tituloProducto: string;
    descripcionProducto: string;
    precio: number;
    nombreDestinatario: string;
    apellidosDestinatario: string;
    telefonoContacto: string;
    direccion: string;
    codigoPostal: string;
    localidad: string;
    provincia: string;
    pais: string;
    total: number;
}

export type ResultadoPago = 'ACEPTADO' | 'RECHAZADO';

export interface FinalizarCompraRequest {
    datosEntrega: CompraRequest;
    resultadoPago: ResultadoPago;
}

export interface CompraFinalizarResponse {
    idPedido: number | null;
    estado: string;
    total: number;
    mensaje: string;
}
