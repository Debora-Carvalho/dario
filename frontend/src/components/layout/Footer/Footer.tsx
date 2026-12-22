import { Link } from 'react-router-dom';

import logoDario from '../../../assets/img/logo-dark.png';
import paths from '../../../routes/paths';

import './Footer.css';

const footerLinks = [
    { label: 'Início', path: '/inicio' },
    { label: 'Painel', path: paths.dashboard },
    { label: 'Missões', path: '/missoes' },
    { label: 'Mapa', path: '/mapa' },
    { label: 'Eventos', path: '/eventos' },
    { label: 'Termos e Condições de uso', path: '/termos-condicoes' },
    { label: 'Política de Privacidade', path: '/politica-privacidade' },
];

export default function Footer() {
    return (
        <footer className="app-footer">
            <div className="footer-container">
                <div className="footer-brand">
                    <Link to="/inicio" aria-label="DARIO - Página inicial">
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
