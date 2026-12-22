import { Link } from 'react-router-dom';

import logoDario from '../../../assets/img/logo-dark.png';
import paths from '../../../routes/paths';

import './Footer.css';

const footerLinks = [
    { label: 'Início', path: paths.home },
    { label: 'Painel', path: paths.dashboard },
    { label: 'Missões', path: paths.missions },
    { label: 'Mapa', path: paths.map },
    { label: 'Eventos', path: paths.events },
    { label: 'DARIO Responde', path: paths.chat },
    { label: 'Termos e Condições de uso', path: paths.terms },
    { label: 'Política de Privacidade', path: paths.privacy },
];

export default function Footer() {
    return (
        <footer className="app-footer">
            <div className="footer-container">
                <div className="footer-brand">
                    <Link to={paths.home} aria-label="DARIO - Página inicial">
                        <img src={logoDario} alt="DARIO" />
                    </Link>
                </div>

                <nav className="footer-navigation" aria-label="Navegação do rodapé">
                    {footerLinks.map(({ label, path }) => (
                        <Link key={path} to={path}>
                            {label}
                        </Link>
                    ))}
                </nav>

                <div className="footer-copyright">
                    <p>© {new Date().getFullYear()} DARIO.</p>
                    <p>Todos os direitos reservados.</p>
                </div>
            </div>
        </footer>
    );
}
