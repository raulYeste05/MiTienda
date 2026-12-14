
import { Navigate, Outlet } from 'react-router-dom';

function RutaProtegida() {

  const token = sessionStorage.getItem('token');

  // Si no existe el token, redirigimos al login.
  if (!token) {
    return <Navigate to="/login" replace />;
  }

  // Si existe el token, mostramos la página solicitada.
  return <Outlet />;
}

export default RutaProtegida;
