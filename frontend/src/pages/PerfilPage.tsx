import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react';

import {
    obtenerMiPerfil,
    actualizarMiPerfil
} from '../services/UsuarioService';

import type { Usuario } from '../types/Usuario';

import imagenPredeterminada from '../assets/Imagen_Registro/Sin_foto.png';

import '../styles/PerfilPage.css';

// Interfaces para GeoAPI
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

// Datos que se podrán modificar
interface DatosFormulario {
    nombre: string;
    apellido1: string;
    apellido2: string;
    telefono: string;
    provincia: string;
    localidad: string;
}

function PerfilPage() {

    // Datos del usuario
    const [usuario, setUsuario] = useState<Usuario | null>(null);

    // Estados de carga y errores
    const [cargando, setCargando] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    // Estado para controlar la edición
    const [editando, setEditando] = useState<boolean>(false);
    const [guardando, setGuardando] = useState<boolean>(false);
    const [mensaje, setMensaje] = useState<string | null>(null);

    // Datos del formulario
    const [datosFormulario, setDatosFormulario] = useState<DatosFormulario>({
        nombre: '',
        apellido1: '',
        apellido2: '',
        telefono: '',
        provincia: '',
        localidad: ''
    });

    // Estados de GeoAPI
    const [provincias, setProvincias] = useState<Provincia[]>([]);
    const [localidades, setLocalidades] = useState<Localidad[]>([]);
    const [cargandoLocalidades, setCargandoLocalidades] = useState<boolean>(false);

    const API_URL = 'http://localhost:8080';

    // Cargar el perfil del usuario
    useEffect(() => {

        async function cargarPerfil() {
            try {
                const datos = await obtenerMiPerfil();
                setUsuario(datos);

            } catch (err) {
                console.error('Error al cargar el perfil:', err);
                setError('No se ha podido cargar tu perfil.');

            } finally {
                setCargando(false);
            }
        }

        cargarPerfil();

    }, []);

    // Cargar las provincias desde GeoAPI
    useEffect(() => {

        async function cargarProvincias() {
            try {
                const apiKey = import.meta.env.VITE_GEO_API_KEY;

                const respuesta = await fetch(
                    `https://apiv1.geoapi.es/provincias?type=JSON&key=${apiKey}`
                );

                if (!respuesta.ok) {
                    throw new Error('Error al cargar las provincias');
                }

                const data = await respuesta.json();

                if (data && data.data) {
                    setProvincias(data.data);
                }

            } catch (err) {
                console.error('Error al cargar provincias:', err);
            }
        }

        cargarProvincias();

    }, []);

    // Cargar localidades de una provincia
    async function cargarLocalidades(
        nombreProvincia: string,
        localidadSeleccionada: string = ''
    ) {

        setCargandoLocalidades(true);
        setLocalidades([]);

        try {

            const provinciaEncontrada = provincias.find(
                (prov) => prov.PRO === nombreProvincia
            );

            if (!provinciaEncontrada) {
                return;
            }

            const apiKey = import.meta.env.VITE_GEO_API_KEY;

            const respuesta = await fetch(
                `https://apiv1.geoapi.es/municipios?CPRO=${provinciaEncontrada.CPRO}&type=JSON&key=${apiKey}`
            );

            if (!respuesta.ok) {
                throw new Error('Error al cargar las localidades');
            }

            const data = await respuesta.json();

            if (data && data.data) {

                setLocalidades(data.data);

                setDatosFormulario((anterior) => ({
                    ...anterior,
                    localidad: localidadSeleccionada
                }));
            }

        } catch (err) {
            console.error('Error al cargar localidades:', err);

        } finally {
            setCargandoLocalidades(false);
        }
    }

    // Entrar en modo edición
    async function editarPerfil() {

        if (!usuario) return;

        setDatosFormulario({
            nombre: usuario.nombre || '',
            apellido1: usuario.apellido1 || '',
            apellido2: usuario.apellido2 || '',
            telefono: usuario.telefono || '',
            provincia: usuario.provincia || '',
            localidad: usuario.localidad || ''
        });

        setMensaje(null);

        await cargarLocalidades(
            usuario.provincia,
            usuario.localidad
        );

        setEditando(true);
    }

    // Modificar los campos de texto
    function manejarCambio(e: ChangeEvent<HTMLInputElement>) {

        const { name, value } = e.target;

        setDatosFormulario((anterior) => ({
            ...anterior,
            [name]: value
        }));
    }

    // Modificar provincia y cargar sus localidades
    async function manejarCambioProvincia(
        e: ChangeEvent<HTMLSelectElement>
    ) {

        const nombreProvincia = e.target.value;

        setDatosFormulario((anterior) => ({
            ...anterior,
            provincia: nombreProvincia,
            localidad: ''
        }));

        setLocalidades([]);

        if (!nombreProvincia) return;

        await cargarLocalidades(nombreProvincia);
    }

    // Cancelar edición
    function cancelarEdicion() {

        setEditando(false);
        setMensaje(null);

        if (usuario) {
            setDatosFormulario({
                nombre: usuario.nombre || '',
                apellido1: usuario.apellido1 || '',
                apellido2: usuario.apellido2 || '',
                telefono: usuario.telefono || '',
                provincia: usuario.provincia || '',
                localidad: usuario.localidad || ''
            });
        }
    }

    // Guardar los cambios del perfil
    async function guardarCambios(e: FormEvent<HTMLFormElement>) {

        e.preventDefault();

        setGuardando(true);
        setMensaje(null);

        try {

            const usuarioActualizado = await actualizarMiPerfil(datosFormulario);

            setUsuario(usuarioActualizado);
            setEditando(false);

            setMensaje('Perfil actualizado correctamente.');

        } catch (err) {

            console.error('Error al actualizar el perfil:', err);

            setMensaje('No se han podido guardar los cambios.');

        } finally {

            setGuardando(false);
        }
    }

    // Mostrar mientras carga el perfil
    if (cargando) {
        return <p className="perfil-cargando">Cargando perfil...</p>;
    }

    // Mostrar errores
    if (error) {
        return <p className="perfil-error">{error}</p>;
    }

    if (!usuario) {
        return <p className="perfil-error">No se ha encontrado el usuario.</p>;
    }

    // Imagen de perfil
    const imagenPerfil = usuario.fotoPerfil
        ? `${API_URL}${usuario.fotoPerfil}`
        : imagenPredeterminada;

    return (

        <main className="perfil-page">

            <section className="perfil-card">

                <h1>Mi perfil</h1>

                {/* Cabecera del perfil */}
                <div className="perfil-header">

                    <img
                        src={imagenPerfil}
                        alt="Foto de perfil"
                        className="perfil-avatar"
                    />

                    <div>
                        <h2>
                            {usuario.nombre} {usuario.apellido1}
                        </h2>

                        <p className="perfil-rol">
                            {usuario.rol}
                        </p>
                    </div>

                </div>

                {/* Mensajes */}
                {mensaje && (
                    <p className="perfil-mensaje">
                        {mensaje}
                    </p>
                )}

                {/* MODO EDICIÓN */}
                {editando ? (

                    <form
                        className="perfil-formulario"
                        onSubmit={guardarCambios}
                    >

                        <div className="perfil-campo">
                            <label htmlFor="nombre">Nombre</label>

                            <input
                                type="text"
                                id="nombre"
                                name="nombre"
                                value={datosFormulario.nombre}
                                onChange={manejarCambio}
                                required
                            />
                        </div>

                        <div className="perfil-campo">
                            <label htmlFor="apellido1">Primer apellido</label>

                            <input
                                type="text"
                                id="apellido1"
                                name="apellido1"
                                value={datosFormulario.apellido1}
                                onChange={manejarCambio}
                            />
                        </div>

                        <div className="perfil-campo">
                            <label htmlFor="apellido2">Segundo apellido</label>

                            <input
                                type="text"
                                id="apellido2"
                                name="apellido2"
                                value={datosFormulario.apellido2}
                                onChange={manejarCambio}
                            />
                        </div>

                        <div className="perfil-campo">
                            <label htmlFor="telefono">Teléfono</label>

                            <input
                                type="tel"
                                id="telefono"
                                name="telefono"
                                value={datosFormulario.telefono}
                                onChange={manejarCambio}
                            />
                        </div>

                        {/* Provincia */}
                        <div className="perfil-campo">
                            <label htmlFor="provincia">Provincia</label>

                            <select
                                id="provincia"
                                name="provincia"
                                value={datosFormulario.provincia}
                                onChange={manejarCambioProvincia}
                                required
                            >
                                <option value="">
                                    Selecciona una provincia
                                </option>

                                {provincias.map((prov, index) => (
                                    <option
                                        key={prov.CPRO || index}
                                        value={prov.PRO}
                                    >
                                        {prov.PRO}
                                    </option>
                                ))}
                            </select>
                        </div>

                        {/* Localidad */}
                        <div className="perfil-campo">
                            <label htmlFor="localidad">Localidad</label>

                            <select
                                id="localidad"
                                name="localidad"
                                value={datosFormulario.localidad}
                                onChange={(e) =>
                                    setDatosFormulario((anterior) => ({
                                        ...anterior,
                                        localidad: e.target.value
                                    }))
                                }
                                disabled={
                                    !datosFormulario.provincia ||
                                    cargandoLocalidades ||
                                    localidades.length === 0
                                }
                                required
                            >
                                <option value="">
                                    {cargandoLocalidades
                                        ? 'Cargando localidades...'
                                        : 'Selecciona una localidad'}
                                </option>

                                {localidades.map((loc, index) => {

                                    const nombreLoc =
                                        loc.DMUN50 ||
                                        loc.nombre ||
                                        loc.DMUN ||
                                        '';

                                    return (
                                        <option
                                            key={loc.CUN || index}
                                            value={nombreLoc}
                                        >
                                            {nombreLoc}
                                        </option>
                                    );
                                })}

                            </select>
                        </div>

                        {/* Email: solo lectura */}
                        <div className="perfil-campo">
                            <label htmlFor="email">Correo electrónico</label>

                            <input
                                type="email"
                                id="email"
                                value={usuario.email}
                                disabled
                            />
                        </div>

                        {/* Botones */}
                        <div className="perfil-acciones">

                            <button
                                type="submit"
                                className="btn-guardar-perfil"
                                disabled={guardando}
                            >
                                {guardando
                                    ? 'Guardando...'
                                    : 'Guardar cambios'}
                            </button>

                            <button
                                type="button"
                                className="btn-cancelar-perfil"
                                onClick={cancelarEdicion}
                                disabled={guardando}
                            >
                                Cancelar
                            </button>

                        </div>

                    </form>

                ) : (

                    /* MODO VISUALIZACIÓN */
                    <div className="perfil-info">

                        <div className="perfil-item">
                            <p>
                                <strong>Nombre:</strong> {usuario.nombre}
                            </p>
                        </div>

                        <div className="perfil-item">
                            <p>
                                <strong>Primer apellido:</strong> {usuario.apellido1 || '-'}
                            </p>
                        </div>

                        <div className="perfil-item">
                            <p>
                                <strong>Segundo apellido:</strong> {usuario.apellido2 || '-'}
                            </p>
                        </div>

                        <div className="perfil-item">
                            <p>
                                <strong>Correo electrónico:</strong> {usuario.email}
                            </p>
                        </div>

                        <div className="perfil-item">
                            <p>
                                <strong>Teléfono:</strong> {usuario.telefono || '-'}
                            </p>
                        </div>

                        <div className="perfil-item">
                            <p>
                                <strong>Provincia:</strong> {usuario.provincia || '-'}
                            </p>
                        </div>

                        <div className="perfil-item">
                            <p>
                                <strong>Localidad:</strong> {usuario.localidad || '-'}
                            </p>
                        </div>

                        <button
                            type="button"
                            className="btn-editar-perfil"
                            onClick={editarPerfil}
                            disabled={provincias.length === 0}
                        >
                            Editar perfil
                        </button>

                    </div>
                )}

            </section>

        </main>
    );
}

export default PerfilPage;