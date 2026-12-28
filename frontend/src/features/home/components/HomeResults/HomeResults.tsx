import { FiAward, FiCheckCircle, FiTrendingUp } from 'react-icons/fi';

import { useTheme } from '../../../../hooks/useTheme';
import useHomeSummary from '../../../../hooks/useHomeSummary';

import rollerSkatingDoodleLight from '../../../../assets/illustrations/light/RollerSkatingDoodle.svg';
import rollerSkatingDoodleDark from '../../../../assets/illustrations/dark/RollerSkatingDoodle.svg';

import './HomeResults.css';

function formatStreak(quantity: number): string {
    const formattedQuantity = new Intl.NumberFormat('pt-BR').format(quantity);
    return `${formattedQuantity} ${quantity === 1 ? 'dia' : 'dias'}`;
}

export default function HomeResults() {
    const { theme } = useTheme();
    const { summary, loading, error, recarregar } = useHomeSummary();

    const results = [
        {
            id: 'xp',
            label: 'XP total',
            value: summary ? new Intl.NumberFormat('pt-BR').format(summary.xpTotal) : '—',
            icon: <FiAward />,
        },
        {
            id: 'missions',
            label: 'Missões concluídas',
            value: summary ? new Intl.NumberFormat('pt-BR').format(summary.missoesConcluidas) : '—',
            icon: <FiCheckCircle />,
        },
        {
            id: 'streak',
            label: 'Sequência de dias',
            value: summary ? formatStreak(summary.sequenciaDias) : '—',
            icon: <FiTrendingUp />,
        },
    ];

    return (
        <section className="home-results">
            <div className="home-results-content">
                <div className="home-results-illustration">
                    <img
                        src={theme === 'light' ? rollerSkatingDoodleLight : rollerSkatingDoodleDark}
                        alt="Pessoa andando de patins"
                    />
                </div>

                <div className="home-results-cards" aria-busy={loading}>
                    {results.map((result) => (
                        <article className="home-result-card" key={result.id}>
                            <span className="home-result-icon">{result.icon}</span>

                            <strong className="home-result-value">{result.value}</strong>

                            <span className="home-result-label">{result.label}</span>
                        </article>
                    ))}
                </div>
            </div>

            {error && (
                <div className="home-results-error" role="alert">
                    <span>{error}</span>
                    <button type="button" onClick={recarregar}>
                        Tentar novamente
                    </button>
                </div>
            )}
        </section>
    );
}
