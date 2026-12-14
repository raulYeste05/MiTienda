import {
  useState,
  useRef,
  useEffect,
  type ChangeEvent,
  type FormEvent,
} from 'react';

import '../styles/RegisterPage.css';

import type { RegistroRequest } from '../types/RegistroRequest';
import { registrarUsuario } from '../services/authService';

import imagenPredeterminada from '../assets/Imagen_Registro/Sin_foto.png';

// Interfaces para GeoAPI.es
interface Provincia {
  CPRO: string;
  PRO: string;
}

interface Localidad {
  CUN?: string;
  DMUN?: string;
  DMUN50?: string;
  nombre?: string;
}

function RegisterPage() {
  // Datos del formulario
  const [formulario, setFormulario] = useState<RegistroRequest>({
    email: '',
    password: '',
    nombre: '',
    apellido1: '',
    apellido2: '',
    telefono: '',
    provincia: '',
    localidad: '',
  });

  // Estados para las listas de GeoAPI
  const [provincias, setProvincias] = useState<Provincia[]>([]);
  const [localidades, setLocalidades] = useState<Localidad[]>([]);

  // Cargar las provincias de España al montar el componente
  // Cargar las provincias de España
  useEffect(() => {
    const apiKey = import.meta.env.VITE_GEO_API_KEY;

    fetch(`https://apiv1.geoapi.es/provincias?type=JSON&key=${apiKey}`)
      .then((res) => res.json())
      .then((data) => {
        if (data && data.data) {
          setProvincias(data.data);
        }
      })
      .catch((err) => console.error('Error al cargar provincias:', err));
  }, []);

  // Cargar los municipios al cambiar de provincia
  function handleProvinciaChange(event: ChangeEvent<HTMLSelectElement>) {
    const nombreProvincia = event.target.value;

    setFormulario((anterior) => ({
      ...anterior,
      provincia: nombreProvincia,
      localidad: '',
    }));

    setLocalidades([]);

    if (!nombreProvincia) return;

    // Buscamos usando NOMBRE en mayúsculas
    const provEncontrada = provincias.find((p) => p.PRO === nombreProvincia);
    if (!provEncontrada) return;

    const apiKey = import.meta.env.VITE_GEO_API_KEY;

    // Usamos provEncontrada.CPRO para filtrar los municipios
    fetch(
      `https://apiv1.geoapi.es/municipios?CPRO=${provEncontrada.CPRO}&type=JSON&key=${apiKey}`
    )
      .then((res) => res.json())
      .then((data) => {
        if (data && data.data) {
          setLocalidades(data.data);
        }
      })
      .catch((err) => console.error('Error al cargar localidades:', err));
  }

  // Fotografía seleccionada
  const [imagen, setImagen] = useState<File | null>(null);

  // Vista previa
  const [vistaPrevia, setVistaPrevia] = useState<string>(
    imagenPredeterminada
  );

  // Estados del formulario
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');
  const [cargando, setCargando] = useState(false);

  // Estados de la cámara
  const [camaraAbierta, setCamaraAbierta] = useState(false);
  const [errorCamara, setErrorCamara] = useState('');

  // Referencias a los elementos de vídeo y canvas
  const videoRef = useRef<HTMLVideoElement>(null);
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const streamRef = useRef<MediaStream | null>(null);

  // Actualizar los datos del formulario (para inputs de texto normales)
  function handleChange(event: ChangeEvent<HTMLInputElement>) {
    const { name, value } = event.target;

    setFormulario((anterior) => ({
      ...anterior,
      [name]: value,
    }));
  }

  // Seleccionar fotografía desde el ordenador
  function handleSeleccionarImagen(
    event: ChangeEvent<HTMLInputElement>
  ) {
    const archivo = event.target.files?.[0];

    if (!archivo) return;

    if (!archivo.type.startsWith('image/')) {
      setError('Selecciona un archivo de imagen válido.');
      return;
    }

    if (archivo.size > 5 * 1024 * 1024) {
      setError('La imagen no puede superar los 5 MB.');
      return;
    }

    setError('');
    setImagen(archivo);

    const url = URL.createObjectURL(archivo);

    setVistaPrevia((anterior) => {
      if (anterior.startsWith('blob:')) {
        URL.revokeObjectURL(anterior);
      }
      return url;
    });
  }

  // Eliminar la fotografía seleccionada
  function eliminarImagen() {
    setImagen(null);

    setVistaPrevia((anterior) => {
      if (anterior.startsWith('blob:')) {
        URL.revokeObjectURL(anterior);
      }
      return imagenPredeterminada;
    });
  }

  // Abrir la cámara del ordenador
  async function abrirCamara() {
    setErrorCamara('');

    if (!navigator.mediaDevices?.getUserMedia) {
      setErrorCamara(
        'Tu navegador no permite acceder a la cámara.'
      );
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: true,
        audio: false,
      });

      streamRef.current = stream;
      setCamaraAbierta(true);
    } catch {
      setErrorCamara(
        'No se ha podido acceder a la cámara. Comprueba los permisos.'
      );
    }
  }

  // Mostrar el vídeo de la cámara
  useEffect(() => {
    if (camaraAbierta && videoRef.current && streamRef.current) {
      videoRef.current.srcObject = streamRef.current;
    }
  }, [camaraAbierta]);

  // Cerrar la cámara
  function cerrarCamara() {
    streamRef.current?.getTracks().forEach((track) => {
      track.stop();
    });

    streamRef.current = null;
    setCamaraAbierta(false);
  }

  // Hacer fotografía
  function hacerFotografia() {
    const video = videoRef.current;
    const canvas = canvasRef.current;

    if (!video || !canvas) return;

    if (video.videoWidth === 0 || video.videoHeight === 0) {
      setErrorCamara('La cámara todavía no está preparada.');
      return;
    }

    canvas.width = video.videoWidth;
    canvas.height = video.videoHeight;

    const contexto = canvas.getContext('2d');

    if (!contexto) {
      setErrorCamara('No se ha podido capturar la fotografía.');
      return;
    }

    contexto.drawImage(
      video,
      0,
      0,
      canvas.width,
      canvas.height
    );

    canvas.toBlob((blob) => {
      if (!blob) {
        setErrorCamara('No se ha podido generar la fotografía.');
        return;
      }

      const archivo = new File(
        [blob],
        'fotografia.jpg',
        { type: 'image/jpeg' }
      );

      setImagen(archivo);

      setVistaPrevia((anterior) => {
        if (anterior.startsWith('blob:')) {
          URL.revokeObjectURL(anterior);
        }
        return URL.createObjectURL(archivo);
      });

      cerrarCamara();
    }, 'image/jpeg', 0.90);
  }

  // Liberar cámara y vista previa al salir de la página
  useEffect(() => {
    return () => {
      streamRef.current?.getTracks().forEach((track) => {
        track.stop();
      });
    };
  }, []);

  // Enviar formulario
  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    setError('');
    setMensaje('');

    if (formulario.password.length < 8) {
      setError('La contraseña debe tener al menos 8 caracteres.');
      return;
    }

    if (
      !formulario.provincia.trim() ||
      !formulario.localidad.trim()
    ) {
      setError('Debes indicar una provincia y una localidad.');
      return;
    }

    setCargando(true);

    try {
      const respuesta = await registrarUsuario(
        formulario,
        imagen
      );

      setMensaje(
        `¡Cuenta creada correctamente! Bienvenido/a, ${respuesta.nombre}.`
      );

      setFormulario({
        email: '',
        password: '',
        nombre: '',
        apellido1: '',
        apellido2: '',
        telefono: '',
        provincia: '',
        localidad: '',
      });

      eliminarImagen();
    } catch (err: unknown) {
      setError(
        err instanceof Error
          ? err.message
          : 'Ha ocurrido un error al registrarte.'
      );
    } finally {
      setCargando(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <h1>Crear cuenta</h1>
        <p>Regístrate para empezar a utilizar MiTienda.</p>

        <form onSubmit={handleSubmit}>
          {/* Fotografía de perfil */}
          <div className="form-group">
            <label>Fotografía de perfil</label>

            <div className="perfil-imagen">
              <img
                src={vistaPrevia}
                alt="Vista previa de la fotografía de perfil"
                className="imagen-perfil"
              />
            </div>

            <div className="opciones-imagen">
              <label
                htmlFor="imagenPerfil"
                className="auth-button"
              >
                Subir fotografía
              </label>

              <input
                id="imagenPerfil"
                type="file"
                accept="image/*"
                onChange={handleSeleccionarImagen}
                hidden
              />

              <button
                type="button"
                className="auth-button"
                onClick={abrirCamara}
              >
                Hacer fotografía
              </button>

              {imagen && (
                <button
                  type="button"
                  className="auth-button"
                  onClick={eliminarImagen}
                >
                  Eliminar fotografía
                </button>
              )}
            </div>

            <small>
              Puedes subir una imagen o hacer una fotografía.
              Si no seleccionas ninguna, utilizaremos la imagen
              predeterminada.
            </small>
          </div>

          {/* Cámara */}
          {camaraAbierta && (
            <div className="camara-container">
              <video
                ref={videoRef}
                autoPlay
                playsInline
                className="video-camara"
              />

              <button
                type="button"
                className="auth-button"
                onClick={hacerFotografia}
              >
                Capturar fotografía
              </button>

              <button
                type="button"
                className="auth-button"
                onClick={cerrarCamara}
              >
                Cerrar cámara
              </button>
            </div>
          )}

          <canvas ref={canvasRef} hidden />

          {errorCamara && (
            <p role="alert" className="form-error">
              {errorCamara}
            </p>
          )}

          {/* Datos personales */}
          <div className="form-group">
            <label htmlFor="email">Correo electrónico *</label>
            <input
              id="email"
              name="email"
              type="email"
              value={formulario.email}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="password">Contraseña *</label>
            <input
              id="password"
              name="password"
              type="password"
              value={formulario.password}
              onChange={handleChange}
              minLength={8}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="nombre">Nombre *</label>
            <input
              id="nombre"
              name="nombre"
              value={formulario.nombre}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="apellido1">Primer apellido</label>
            <input
              id="apellido1"
              name="apellido1"
              value={formulario.apellido1}
              onChange={handleChange}
            />
          </div>

          <div className="form-group">
            <label htmlFor="apellido2">Segundo apellido</label>
            <input
              id="apellido2"
              name="apellido2"
              value={formulario.apellido2}
              onChange={handleChange}
            />
          </div>

          <div className="form-group">
            <label htmlFor="telefono">Teléfono</label>
            <input
              id="telefono"
              name="telefono"
              type="tel"
              value={formulario.telefono}
              onChange={handleChange}
            />
          </div>

          {/* Selector de Provincia */}
          <div className="form-group">
            <label htmlFor="provincia">Provincia *</label>
            <select
              id="provincia"
              name="provincia"
              value={formulario.provincia}
              onChange={handleProvinciaChange}
              required
            >
              <option value="">Selecciona una provincia</option>
              {provincias.map((prov, index) => (
                <option key={prov.CPRO || index} value={prov.PRO}>
                  {prov.PRO}
                </option>
              ))}
            </select>
          </div>

          {/* Selector de Localidad */}
          <div className="form-group">
            <label htmlFor="localidad">Localidad *</label>
            <select
              id="localidad"
              name="localidad"
              value={formulario.localidad}
              onChange={(e) =>
                setFormulario((anterior) => ({
                  ...anterior,
                  localidad: e.target.value,
                }))
              }
              disabled={!formulario.provincia || localidades.length === 0}
              required
            >
              <option value="">
                {formulario.provincia
                  ? 'Selecciona una localidad'
                  : 'Primero selecciona una provincia'}
              </option>
              {localidades.map((loc, index) => {
                // GeoAPI devuelve el nombre del municipio en 'nombre' o 'DMUN' dependiendo de la versión
                const nombreLoc = loc.DMUN50 || loc.nombre || loc.DMUN || '';
                return (
                  <option key={loc.CUN || index} value={nombreLoc}>
                    {nombreLoc}
                  </option>
                );
              })}
            </select>
          </div>

          {error && (
            <p role="alert" className="form-error">
              {error}
            </p>
          )}

          {mensaje && (
            <p role="status" className="form-success">
              {mensaje}
            </p>
          )}

          <button
            type="submit"
            className="auth-button"
            disabled={cargando}
          >
            {cargando ? 'Registrando...' : 'Registrarme'}
          </button>
        </form>
      </section>
    </main>
  );
}

export default RegisterPage;