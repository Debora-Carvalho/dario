import { useEffect, useRef, useState } from 'react';
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import {
    FiCalendar,
    FiBarChart2,
    FiFileText,
    FiHome,
    FiLock,
    FiMap,
    FiMessageCircle,
    FiMenu,
    FiMoon,
    FiSun,
    FiTarget,
    FiUser,
    FiX,
} from 'react-icons/fi';
import { TbHelp } from 'react-icons/tb';

import ProfileModal from '../../ui/ProfileModal/ProfileModal';
import paths from '../../../routes/paths';

import { useTheme } from '../../../hooks/useTheme';
import useAuth from '../../../hooks/useAuth';

import avatarService from '../../../services/avatarService';

import logoDarioLight from '../../../assets/img/logo-light.png';
import logoDarioDark from '../../../assets/img/logo-dark.png';
import darioLogoLight from '../../../assets/img/dario-logo-light.png';
import darioLogoDark from '../../../assets/img/dario-logo-dark.png';

import './Header.css';

const navigationItems = [
    { label: 'Início', path: paths.home, icon: FiHome, end: true },
    { label: 'Painel', path: paths.dashboard, icon: FiBarChart2 },
    { label: 'Missões', path: paths.missions, icon: FiTarget },
    { label: 'Mapa', path: paths.map, icon: FiMap },
    { label: 'Eventos', path: paths.events, icon: FiCalendar },
    { label: 'Chat', path: paths.chat, icon: FiMessageCircle },
];

const mobileInformationItems = [
    { label: 'Ajuda', path: paths.help, icon: TbHelp },
    { label: 'Termos e Condições', path: paths.terms, icon: FiFileText },
    { label: 'Política de Privacidade', path: paths.privacy, icon: FiLock },
];

export default function Header() {
    const [menuOpen, setMenuOpen] = useState(false);
    const [profileOpen, setProfileOpen] = useState(false);
    const headerRef = useRef<HTMLElement>(null);

    const { theme, toggleTheme } = useTheme();
    const { usuario, logout } = useAuth();

    const location = useLocation();
    const navigate = useNavigate();

    const avatar = avatarService.buscarAvatar(usuario?.avatarId);

    useEffect(() => {
        function handleOutsideClick(event: MouseEvent) {
            if (headerRef.current && !headerRef.current.contains(event.target as Node)) {
                setMenuOpen(false);
            }
        }

        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') {
                setMenuOpen(false);
            }
        }

        document.addEventListener('mousedown', handleOutsideClick);
        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('mousedown', handleOutsideClick);
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, []);

    const closeMenu = () => {
        setMenuOpen(false);
    };

    const handleCloseProfile = () => {
        setProfileOpen(false);
    };

    const handleEditProfile = () => {
        handleCloseProfile();
        navigate(paths.profileEdit, { state: { returnTo: location.pathname } });
    };

    const handleLogout = () => {
        logout();
        handleCloseProfile();
        navigate(paths.login, { replace: true });
    };

    return (
        <header className="app-header" ref={headerRef}>
            <div className="header-container">
                <Link
                    to={paths.home}
                    className="header-logo"
                    onClick={closeMenu}
                    aria-label="DARIO - Página inicial"
                >
                    <img
                        className="header-logo-desktop"
                        src={theme === 'light' ? logoDarioLight : logoDarioDark}
                        alt="DARIO"
                    />
                </Link>

                <button
                    type="button"
                    className="header-mobile-toggle"
                    onClick={() => {
                        setProfileOpen(false);
                        setMenuOpen((previous) => !previous);
                    }}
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

                    <div
                        className="header-mobile-information"
                        role="group"
                        aria-label="Ajuda e informações"
                    >
                        {mobileInformationItems.map(({ label, path, icon: Icon }) => (
                            <NavLink
                                key={path}
                                to={path}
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
                        to={paths.help}
                        className="header-icon-button header-help-button"
                        aria-label="Ajuda"
                        title="Ajuda"
                    >
                        <TbHelp aria-hidden="true" />
                    </Link>

                    <div className="header-profile-container">
                        <button
                            type="button"
                            className="header-avatar"
                            onClick={() => {
                                setMenuOpen(false);
                                setProfileOpen((previous) => !previous);
                            }}
                            aria-label="Abrir perfil"
                            aria-expanded={profileOpen}
                        >
                            {avatar ? (
                                <img src={avatar} alt="" aria-hidden="true" />
                            ) : (
                                <FiUser aria-hidden="true" />
                            )}
                        </button>

                        {profileOpen && (
                            <ProfileModal
                                onClose={handleCloseProfile}
                                onEditProfile={handleEditProfile}
                                onLogout={handleLogout}
                            />
                        )}
                    </div>
                </div>
            </div>
        </header>
    );
}
