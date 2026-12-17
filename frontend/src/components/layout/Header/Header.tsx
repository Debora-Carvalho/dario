import { useState } from 'react';
import { Link, NavLink } from 'react-router-dom';
import { FiCalendar, FiHome, FiMap, FiMenu, FiMoon, FiTarget, FiUser, FiX } from 'react-icons/fi';

import { TbHelp } from 'react-icons/tb';

import logoDario from '../../../assets/logo/logo-light.png';

import './Header.css';

const navigationItems = [
    { label: 'Início', path: '/', icon: FiHome, end: true },
    { label: 'Missões', path: '/missoes', icon: FiTarget },
    { label: 'Mapa', path: '/mapa', icon: FiMap },
    { label: 'Eventos', path: '/eventos', icon: FiCalendar },
];

export default function Header() {
    const [menuOpen, setMenuOpen] = useState(false);

    const closeMenu = () => setMenuOpen(false);

    return (
        <header className="app-header">
            <div className="header-container">
                <Link
                    to="/"
                    className="header-logo"
                    onClick={closeMenu}
                    aria-label="DARIO - Página inicial"
                >
                    <img src={logoDario} alt="DARIO" />
                </Link>

                <button
                    type="button"
                    className="header-mobile-toggle"
                    onClick={() => setMenuOpen((previous) => !previous)}
                    aria-label={menuOpen ? 'Fechar menu' : 'Abrir menu'}
                    aria-expanded={menuOpen}
                    aria-controls="header-navigation"
                >
                    {menuOpen ? <FiX /> : <FiMenu />}
                </button>

                <nav
                    id="header-navigation"
                    className={`header-navigation ${menuOpen ? 'is-open' : ''}`}
                    aria-label="Navegação principal"
                >
                    <div className="header-navigation-menu">
                        {navigationItems.map(({ label, path, icon: Icon, end }) => (
                            <NavLink
                                key={path}
                                to={path}
                                end={end}
                                onClick={closeMenu}
                                className={({ isActive }) =>
                                    `header-nav-link ${isActive ? 'active' : ''}`
                                }
                            >
                                <Icon aria-hidden="true" />
                                <span>{label}</span>
                            </NavLink>
                        ))}
                    </div>
                </nav>

                <div className="header-actions">
                    <button
                        type="button"
                        className="header-icon-button header-theme-button"
                        aria-label="Alternar tema"
                        title="Alternar tema"
                    >
                        <FiMoon aria-hidden="true" />
                    </button>

                    <Link
                        to="/ajuda"
                        className="header-icon-button"
                        aria-label="Ajuda"
                        title="Ajuda"
                    >
                        <TbHelp aria-hidden="true" />
                    </Link>

                    <Link
                        to="/perfil"
                        className="header-avatar"
                        aria-label="Acessar perfil"
                        title="Meu perfil"
                    >
                        <FiUser aria-hidden="true" />
                    </Link>
                </div>
            </div>
        </header>
    );
}
