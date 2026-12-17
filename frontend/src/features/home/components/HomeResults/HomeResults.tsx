import { FiAward, FiCheckCircle, FiTrendingUp } from 'react-icons/fi';

import { useTheme } from '../../../../hooks/useTheme';

import rollerSkatingDoodleLight from '../../../../assets/illustrations/light/RollerSkatingDoodle.svg';
import rollerSkatingDoodleDark from '../../../../assets/illustrations/dark/RollerSkatingDoodle.svg';

import './HomeResults.css';

const results = [
    {
        id: 'xp',
        label: 'XP total',
        value: '120',
        icon: <FiAward />,
    },
    {
        id: 'missions',
        label: 'Missões concluídas',
        value: '12',
        icon: <FiCheckCircle />,
    },
    {
        id: 'streak',
        label: 'Sequência de dias',
        value: '5',
        icon: <FiTrendingUp />,
    },
];

export default function HomeResults() {
    const { theme } = useTheme();

    return (
        <section className="home-results">
            <div className="home-results-content">
                <div className="home-results-illustration">
                    <img
                        src={theme === 'light' ? rollerSkatingDoodleLight : rollerSkatingDoodleDark}
                        alt="Pessoa andando de patins"
                    />
                </div>

                <div className="home-results-cards">
                    {results.map((result) => (
                        <article className="home-result-card" key={result.id}>
                            <span className="home-result-icon">{result.icon}</span>

                            <strong className="home-result-value">{result.value}</strong>

                            <span className="home-result-label">{result.label}</span>
                        </article>
                    ))}
                </div>
            </div>
        </section>
    );
}
