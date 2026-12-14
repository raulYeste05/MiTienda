export interface Usuario {
  id: number;
  nombre: string;
  apellido1: string;
  apellido2: string;
  email: string;
  telefono: string;
  fotoPerfil: string | null;
  provincia: string;
  localidad: string;
  rol: string;
}