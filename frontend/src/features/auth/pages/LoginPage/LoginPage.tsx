import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import axios from 'axios';

import { FiArrowRight, FiEye, FiEyeOff, FiLock, FiMail } from 'react-icons/fi';

import Input from '../../../../components/ui/Input/Input';
import Button from '../../../../components/ui/Button/Button';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import useAuth from '../../../../hooks/useAuth';
import { useTheme } from '../../../../hooks/useTheme';
import paths from '../../../../routes/paths';

import ReadingSideDoodle from '../../../../assets/illustrations/light/ReadingSideDoodle.svg';
import logoDarioLight from '../../../../assets/img/logo-light.png';
import logoDarioDark from '../../../../assets/img/logo-dark.png';

import './LoginPage.css';

export default function LoginPage() {
    useDocumentTitle('Login');

    const { theme } = useTheme();
    const navigate = useNavigate();
    const { login } = useAuth();

    const [showPassword, setShowPassword] = useState(false);
    const [email, setEmail] = useState('');
    const [senha, setSenha] = useState('');
    const [error, setError] = useState('');
    const [isSubmitting, setIsSubmitting] = useState(false);

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();

        setError('');
        setIsSubmitting(true);

        try {
            await login({
                email: email.trim(),
                senha,
            });

            navigate(paths.home, { replace: true });
        } catch (error) {
            if (axios.isAxiosError(error)) {
                if (error.response?.status === 401) {
                    setError('E-mail ou senha incorretos.');
                } else if (error.response?.status === 400) {
                    setError('Verifique os dados informados e tente novamente.');
                } else if (!error.response) {
                    setError('Não foi possível conectar ao servidor. Tente novamente.');
                } else {
                    setError('Ocorreu um erro ao realizar o login. Tente novamente.');
                }
            } else {
                setError('Não foi possível realizar o login. Tente novamente.');
            }
        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <main className="login-page">
            <div className="login-layout">
                <section className="login-form-section">
                    <div className="login-form-container">
                        <header className="login-header">
                            <img
                                src={theme === 'light' ? logoDarioLight : logoDarioDark}
                                alt="DARIO"
                                className="login-brand"
                            />

                            <h1>Que bom te ver por aqui!</h1>

                            <p>Entre na sua conta e continue cuidando de você.</p>
                        </header>

                        <form
                            className="login-form"
                            onSubmit={handleSubmit}
                            aria-busy={isSubmitting}
                        >
                            <Input
                                id="email"
                                name="email"
                                label="E-mail"
                                type="email"
                                placeholder="Digite seu e-mail"
                                icon={<FiMail />}
                                autoComplete="email"
                                value={email}
                                onChange={(event) => setEmail(event.target.value)}
                                required
                                disabled={isSubmitting}
                            />

                            <Input
                                id="password"
                                name="password"
                                label="Senha"
                                type={showPassword ? 'text' : 'password'}
                                placeholder="Digite sua senha"
                                icon={<FiLock />}
                                autoComplete="current-password"
                                value={senha}
                                onChange={(event) => setSenha(event.target.value)}
                                required
                                disabled={isSubmitting}
                                rightElement={
                                    <button
                                        type="button"
                                        className="login-password-toggle"
                                        onClick={() => setShowPassword((previous) => !previous)}
                                        aria-label={
                                            showPassword ? 'Ocultar senha' : 'Mostrar senha'
                                        }
                                        disabled={isSubmitting}
                                    >
                                        {showPassword ? <FiEyeOff /> : <FiEye />}
                                    </button>
                                }
                            />

                            {error && (
                                <div className="login-error" role="alert">
                                    {error}
                                </div>
                            )}

                            <Button
                                type="submit"
                                fullWidth
                                icon={<FiArrowRight />}
                                disabled={isSubmitting}
                            >
                                {isSubmitting ? 'Entrando...' : 'Entrar'}
                            </Button>
                        </form>

                        <footer className="login-footer">
                            <p>
                                Ainda não tem uma conta?{' '}
                                <Link to={paths.register}>Cadastre-se</Link>
                            </p>
                        </footer>
                    </div>
                </section>

                <aside className="login-illustration">
                    <img src={ReadingSideDoodle} alt="Ilustração de uma pessoa lendo um livro" />

                    <div className="login-illustration-text">
                        <h2>Pequenos passos fazem a diferença</h2>
                    </div>
                </aside>
            </div>
        </main>
    );
}
