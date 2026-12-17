import { Link } from 'react-router-dom';

import logoDario from '../../../assets/logo/logo-dark.png';

import './Footer.css';

const footerLinks = [
    { label: 'Início', path: '/' },
    { label: 'Missões', path: '/missoes' },
    { label: 'Mapa', path: '/mapa' },
    { label: 'Eventos', path: '/eventos' },
];

export default function Footer() {
    return (
        <footer className="app-footer">
            <div className="footer-container">
                <div className="footer-brand">
                    <Link to="/" aria-label="DARIO - Página inicial">
                        <img src={logoDario} alt="DARIO" />
                    </Link>

                    <p>Pequenos passos, grandes mudanças.</p>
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
