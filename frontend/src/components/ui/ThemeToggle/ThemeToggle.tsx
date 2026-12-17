import { LuMoon, LuSun } from 'react-icons/lu';

import { useTheme } from '../../../hooks/useTheme';

import './ThemeToggle.css';

export default function ThemeToggle() {
    const { theme, setTheme } = useTheme();

    return (
        <div className="theme-toggle" aria-label="Preferência de tema">
            <button
                type="button"
                aria-label="Tema claro"
                title="Tema claro"
                className={theme === 'light' ? 'active' : ''}
                onClick={() => setTheme('light')}
                aria-pressed={theme === 'light'}
            >
                <LuSun className="theme-toggle-icon" aria-hidden="true" />
            </button>

            <button
                type="button"
                aria-label="Tema escuro"
                title="Tema escuro"
                className={theme === 'dark' ? 'active' : ''}
                onClick={() => setTheme('dark')}
                aria-pressed={theme === 'dark'}
            >
                <LuMoon className="theme-toggle-icon" aria-hidden="true" />
            </button>
        </div>
    );
}
