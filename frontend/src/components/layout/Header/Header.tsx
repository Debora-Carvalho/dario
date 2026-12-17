import { useState } from 'react';
import { Link, NavLink } from 'react-router-dom';
import {
    FiCalendar,
    FiHome,
    FiMap,
    FiMenu,
    FiMoon,
    FiSun,
    FiTarget,
    FiUser,
    FiX,
} from 'react-icons/fi';

import { useNavigate } from 'react-router-dom';

import ProfileModal from '../../ui/ProfileModal/ProfileModal';
import { mockUser } from '../../../features/auth/data/mockUser';
import paths from '../../../routes/paths';

import { TbHelp } from 'react-icons/tb';

import { useTheme } from '../../../hooks/useTheme';

import logoDarioLight from '../../../assets/logo/logo-light.png';
import logoDarioDark from '../../../assets/logo/logo-dark.png';

import './Header.css';

const navigationItems = [
    { label: 'Início', path: '/', icon: FiHome, end: true },
    { label: 'Missões', path: '/missoes', icon: FiTarget },
    { label: 'Mapa', path: '/mapa', icon: FiMap },
    { label: 'Eventos', path: '/eventos', icon: FiCalendar },
];

export default function Header() {
    const [menuOpen, setMenuOpen] = useState(false);
    const { theme, toggleTheme } = useTheme();

    const closeMenu = () => setMenuOpen(false);

    const [profileOpen, setProfileOpen] = useState(false);
    const navigate = useNavigate();

    function handleLogout() {
        void navigate(paths.login);
    }

    return (
        <header className="app-header">
            <div className="header-container">
                <Link
                    to="/"
                    className="header-logo"
                    onClick={closeMenu}
                    aria-label="DARIO - Página inicial"
                >
                    <img src={theme === 'light' ? logoDarioLight : logoDarioDark} alt="DARIO" />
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
                        onClick={toggleTheme}
                        aria-label={theme === 'light' ? 'Ativar tema escuro' : 'Ativar tema claro'}
                        title={theme === 'light' ? 'Ativar tema escuro' : 'Ativar tema claro'}
                    >
                        {theme === 'light' ? (
                            <FiMoon aria-hidden="true" />
                        ) : (
                            <FiSun aria-hidden="true" />
                        )}
                    </button>

                    <Link
                        to="/ajuda"
                        className="header-icon-button"
                        aria-label="Ajuda"
                        title="Ajuda"
                    >
                        <TbHelp aria-hidden="true" />
                    </Link>

                    <div className="header-profile-container">
                        <button
                            type="button"
                            className="header-avatar"
                            onClick={() => setProfileOpen((previous) => !previous)}
                            aria-label="Abrir perfil"
                            aria-expanded={profileOpen}
                        >
                            {mockUser.photo ? (
                                <img src={mockUser.photo} alt="" />
                            ) : (
                                <FiUser aria-hidden="true" />
                            )}
                        </button>

                        {profileOpen && (
                            <ProfileModal
                                name={mockUser.name}
                                email={mockUser.email}
                                photo={mockUser.photo}
                                onClose={() => setProfileOpen(false)}
                                onEditProfile={() => {
                                    setProfileOpen(false);
                                    navigate(paths.profileEdit);
                                }}
                                onLogout={handleLogout}
                            />
                        )}
                    </div>
                </div>
            </div>
        </header>
    );
}
