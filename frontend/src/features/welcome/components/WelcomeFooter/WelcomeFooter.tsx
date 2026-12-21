import { Link } from 'react-router-dom';
import { FiArrowUpRight } from 'react-icons/fi';

import paths from '../../../../routes/paths';
import logoDario from '../../../../assets/img/logo-dark.png';

import './WelcomeFooter.css';

const legalLinks = [
    { label: 'Termos e Condições', path: paths.terms },
    { label: 'Política de Privacidade', path: paths.privacy },
];

export default function WelcomeFooter() {
    return (
        <footer className="welcome-footer">
            <div className="welcome-footer-container">
                <div className="welcome-footer-brand">
                    <Link to={paths.welcome} aria-label="DARIO - Página inicial">
                        <img src={logoDario} alt="DARIO" />
                    </Link>

                    <p>Pequenos passos para uma vida mais saudável.</p>
                </div>

                <div className="welcome-footer-actions">
                    <Link to={paths.login}>
                        Já tenho uma conta
                        <FiArrowUpRight aria-hidden="true" />
                    </Link>

                    <Link to={paths.register} className="welcome-footer-register">
                        Começar minha jornada
                        <FiArrowUpRight aria-hidden="true" />
                    </Link>
                </div>

                <div className="welcome-footer-bottom">
                    <p>© {new Date().getFullYear()} DARIO. Todos os direitos reservados.</p>

                    <nav aria-label="Links legais">
                        {legalLinks.map(({ label, path }) => (
                            <Link key={path} to={path}>
                                {label}
                            </Link>
                        ))}
                    </nav>
                </div>
            </div>
        </footer>
    );
}
