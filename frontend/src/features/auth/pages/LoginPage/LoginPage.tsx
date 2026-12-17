import { useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { FiArrowRight, FiEye, FiEyeOff, FiLock, FiMail } from 'react-icons/fi';

import Input from '../../../../components/ui/Input/Input';
import Button from '../../../../components/ui/Button/Button';
import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import ReadingSideDoodle from '../../../../assets/illustrations/light/ReadingSideDoodle.svg';
import logoDario from '../../../../assets/logo/logo-light.png';

import './LoginPage.css';

export default function LoginPage() {
    useDocumentTitle('Login');

    const [showPassword, setShowPassword] = useState(false);

    const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();

        // A autenticação será conectada ao backend posteriormente.
    };

    return (
        <main className="login-page">
            <div className="login-layout">
                <section className="login-form-section">
                    <div className="login-form-container">
                        <header className="login-header">
                            <img src={logoDario} alt="DARIO" className="login-brand" />

                            <h1>Que bom te ver por aqui!</h1>

                            <p>Entre na sua conta e continue cuidando de você.</p>
                        </header>

                        <form className="login-form" onSubmit={handleSubmit}>
                            <Input
                                id="email"
                                name="email"
                                label="E-mail"
                                type="email"
                                placeholder="Digite seu e-mail"
                                icon={<FiMail />}
                                autoComplete="email"
                                required
                            />

                            <Input
                                id="password"
                                name="password"
                                label="Senha"
                                type={showPassword ? 'text' : 'password'}
                                placeholder="Digite sua senha"
                                icon={<FiLock />}
                                autoComplete="current-password"
                                required
                                rightElement={
                                    <button
                                        type="button"
                                        className="login-password-toggle"
                                        onClick={() => setShowPassword((previous) => !previous)}
                                        aria-label={
                                            showPassword ? 'Ocultar senha' : 'Mostrar senha'
                                        }
                                    >
                                        {showPassword ? <FiEyeOff /> : <FiEye />}
                                    </button>
                                }
                            />

                            <Button type="submit" fullWidth icon={<FiArrowRight />}>
                                Entrar
                            </Button>
                        </form>

                        <footer className="login-footer">
                            <p>
                                Ainda não tem uma conta? <Link to="/cadastro">Cadastre-se</Link>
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
