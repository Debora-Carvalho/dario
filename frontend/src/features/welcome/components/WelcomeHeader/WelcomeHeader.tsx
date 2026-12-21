import { Link } from 'react-router-dom';
import { FiArrowRight } from 'react-icons/fi';

import paths from '../../../../routes/paths';
import logoDario from '../../../../assets/img/logo-dark.png';

export default function WelcomeHeader() {
    return (
        <header className="welcome-header">
            <div className="welcome-header-container">
                <Link
                    to={paths.welcome}
                    className="welcome-logo"
                    aria-label="DARIO - Página inicial"
                >
                    <img src={logoDario} alt="DARIO" />
                </Link>

                <nav className="welcome-header-actions">
                    <Link to={paths.register} className="welcome-header-register">
                        Cadastre-se
                    </Link>

                    <Link to={paths.login} className="welcome-header-login">
                        Entrar
                        <FiArrowRight aria-hidden="true" />
                    </Link>
                </nav>
            </div>
        </header>
    );
}
