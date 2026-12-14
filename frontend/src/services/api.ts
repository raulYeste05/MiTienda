export const API_URL = 'http://localhost:8080';

export async function peticionAutenticada(
  ruta: string,
  opciones: RequestInit = {}
): Promise<Response> {
  const token = sessionStorage.getItem('token');

  const headers = new Headers(opciones.headers);

  if (
    opciones.body &&
    !(opciones.body instanceof FormData) &&
    !headers.has('Content-Type')
  ) {
    headers.set('Content-Type', 'application/json');
  }

  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  return fetch(`${API_URL}${ruta}`, {
    ...opciones,
    headers,
  });
}