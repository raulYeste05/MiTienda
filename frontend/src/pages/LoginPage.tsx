
import { useState, type ChangeEvent, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';

import type { LoginRequest } from '../types/LoginRequest';

import { loginUsuario } from '../services/authService';
import { recuperarReserva } from '../services/ReservaService';

import '../styles/LoginPage.css';

function LoginPage() {
    const navigate = useNavigate();

    const [formulario, setFormulario] = useState<LoginRequest>({
        email: '',
        password: '',
    });

    const [error, setError] = useState('');
    const [cargando, setCargando] = useState(false);

    function handleChange(event: ChangeEvent<HTMLInputElement>) {
        const { name, value } = event.target;

        setFormulario((anterior) => ({
            ...anterior,
            [name]: value,
        }));
    }

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        setError('');
        setCargando(true);

        try {
            // 1. Iniciar sesión en el backend.
            const respuesta = await loginUsuario(formulario);

            // 2. Guardar el JWT y el rol del usuario.
            sessionStorage.setItem('token', respuesta.token);
            sessionStorage.setItem('rol', respuesta.rol);

            // 3. Comprobar si existe una reserva pendiente.
            const tokenReserva = sessionStorage.getItem('tokenReserva');

            if (tokenReserva) {
                // 4. Asociar la reserva al usuario autenticado.
                await recuperarReserva(tokenReserva);

                // 5. Continuar con la compra.
                navigate('/checkout');
            } else {
                // Si no hay reserva, ir al perfil.
                navigate('/perfil');
            }

        } catch (error) {
            setError(
                error instanceof Error
                    ? error.message
                    : 'No se ha podido iniciar sesión.'
            );
        } finally {
            setCargando(false);
        }
    }

    return (
        <main className="auth-page">
            <section className="auth-card">

                <h1>Iniciar sesión</h1>

                <p>Accede a tu cuenta de MiTienda.</p>

                <form onSubmit={handleSubmit}>

                    <div className="form-group">

                        <label htmlFor="email">
                            Correo electrónico
                        </label>

                        <input
                            id="email"
                            type="email"
                            name="email"
                            placeholder="tu@email.com"
                            value={formulario.email}
                            onChange={handleChange}
                            autoComplete="email"
                            required
                        />

                    </div>

                    <div className="form-group">

                        <label htmlFor="password">
                            Contraseña
                        </label>

                        <input
                            id="password"
                            type="password"
                            name="password"
                            placeholder="Introduce tu contraseña"
                            value={formulario.password}
                            onChange={handleChange}
                            autoComplete="current-password"
                            required
                        />

                    </div>

                    {error && (
                        <p role="alert" className="form-error">
                            {error}
                        </p>
                    )}

                    <button
                        type="submit"
                        className="auth-button"
                        disabled={cargando}
                    >
                        {cargando ? 'Iniciando sesión...' : 'Entrar'}
                    </button>

                </form>

            </section>
        </main>
    );
}

export default LoginPage;
