
export function cerrarSesion(): void {

  // Eliminamos el token JWT.
  sessionStorage.removeItem('token');

  // Eliminamos el rol del usuario.
  sessionStorage.removeItem('rol');
}
