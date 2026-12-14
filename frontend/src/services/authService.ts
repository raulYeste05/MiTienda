
import type { RegistroRequest } from '../types/RegistroRequest';
import type { RegistroResponse } from '../types/RegistroResponse';
import type { LoginRequest } from '../types/LoginRequest';
import type { TokenResponse } from '../types/TokenResponse';

const API_URL = 'http://localhost:8080/auth';

export async function registrarUsuario(
  datos: RegistroRequest,
  imagen: File | null
): Promise<RegistroResponse> {

  const formulario = new FormData();

  // Convertir los datos del usuario a JSON
  formulario.append(
    'datos',
    new Blob(
      [JSON.stringify(datos)],
      { type: 'application/json' }
    )
  );

  // Añadir la fotografía si existe
  if (imagen) {
    formulario.append('imagen', imagen);
  }

  const respuesta = await fetch(`${API_URL}/registro`, {
    method: 'POST',
    body: formulario,
  });

  if (!respuesta.ok) {

    const contenido = await respuesta.text();

    let mensaje = contenido || 'No se ha podido completar el registro.';

    try {

      const datosError = JSON.parse(contenido);

      mensaje =
        datosError.detail ||
        datosError.message ||
        datosError.error ||
        mensaje;

    } catch {
      // Conservamos el texto recibido.
    }

    throw new Error(mensaje);
  }

  return (await respuesta.json()) as RegistroResponse;
}


export async function loginUsuario(
  datos: LoginRequest
): Promise<TokenResponse> {
  const respuesta = await fetch(`${API_URL}/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(datos),
  });

  if (!respuesta.ok) {
    const contenido = await respuesta.text();
    let mensaje = 'No se ha podido iniciar sesión.';

    try {
      const datosError = JSON.parse(contenido);
      mensaje =
        datosError.detail ||
        datosError.message ||
        datosError.error ||
        mensaje;
    } catch {
      if (contenido) {
        mensaje = contenido;
      }
    }

    throw new Error(mensaje);
  }

  return (await respuesta.json()) as TokenResponse;
}
