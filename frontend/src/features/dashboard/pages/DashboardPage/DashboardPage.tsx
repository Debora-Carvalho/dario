import { FiActivity, FiAward, FiCalendar, FiCheckCircle, FiTrendingUp } from 'react-icons/fi';

import useDashboard from '../../../../hooks/useDashboard';
import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import { useTheme } from '../../../../hooks/useTheme';

import rollerSkatingDoodleLight from '../../../../assets/illustrations/light/RollerSkatingDoodle.svg';
import rollerSkatingDoodleDark from '../../../../assets/illustrations/dark/RollerSkatingDoodle.svg';

import ActivityCharts from '../../components/ActivityCharts/ActivityCharts';
import FeelingResults from '../../components/FeelingResults/FeelingResults';

import './DashboardPage.css';

const numberFormatter = new Intl.NumberFormat('pt-BR');

function formatStreak(quantity: number): string {
    const formattedQuantity = numberFormatter.format(quantity);
    return `${formattedQuantity} ${quantity === 1 ? 'dia' : 'dias'}`;
}

export default function DashboardPage() {
    useDocumentTitle('Seus resultados');

    const { theme } = useTheme();
    const { dashboard, loading, error, recarregar } = useDashboard();

    const indicators = dashboard?.indicadores;
    const metrics = [
        {
            id: 'xp',
            label: 'Experiência conquistada',
            value: indicators ? numberFormatter.format(indicators.xpTotal) : '—',
            unit: 'XP acumulado',
            icon: <FiAward aria-hidden="true" />,
        },
        {
            id: 'missions',
            label: 'Missões concluídas',
            value: indicators ? numberFormatter.format(indicators.missoesConcluidas) : '—',
            unit: 'Conquistas: missões concluídas',
            icon: <FiCheckCircle aria-hidden="true" />,
        },
        {
            id: 'active-days',
            label: 'Dias ativos',
            value: indicators ? numberFormatter.format(indicators.diasAtivos) : '—',
            unit: 'Dias com atividades registradas',
            icon: <FiCalendar aria-hidden="true" />,
        },
        {
            id: 'streak',
            label: 'Sequência atual',
            value: indicators ? formatStreak(indicators.sequenciaDias) : '—',
            unit: 'Dias consecutivos ativos',
            icon: <FiTrendingUp aria-hidden="true" />,
        },
    ];

    return (
        <section className="dashboard-page">
            <header className="dashboard-heading">
                <div>
                    <span className="dashboard-eyebrow">Seu progresso</span>
                    <h1>Seus resultados</h1>
                    <p>Acompanhe suas atividades e conquistas ao longo do tempo.</p>
                </div>
            </header>

            <div className="dashboard-overview" aria-busy={loading}>
                <div className="dashboard-illustration">
                    <img
                        src={theme === 'light' ? rollerSkatingDoodleLight : rollerSkatingDoodleDark}
                        alt="Pessoa andando de patins"
                    />
                </div>

                <div className="dashboard-metrics">
                    {metrics.map((metric) => (
                        <article className="dashboard-metric-card" key={metric.id}>
                            <span className="dashboard-metric-icon">{metric.icon}</span>
                            <div className="dashboard-metric-content">
                                <span className="dashboard-metric-label">{metric.label}</span>
                                <strong className="dashboard-metric-value">{metric.value}</strong>
                                <span className="dashboard-metric-unit">{metric.unit}</span>
                            </div>
                        </article>
                    ))}
                </div>
            </div>

            {error && (
                <div className="dashboard-error" role="alert">
                    <span>{error}</span>
                    <button type="button" onClick={recarregar}>
                        Tentar novamente
                    </button>
                </div>
            )}

            {dashboard && !error ? (
                <>
                    <ActivityCharts
                        monthlyActivities={dashboard.evolucaoAtividades}
                        categoryTotals={dashboard.distribuicaoAtividades}
                    />
                    <FeelingResults />
                </>
            ) : (
                !error && (
                    <div className="dashboard-loading" role="status" aria-live="polite">
                        <FiActivity aria-hidden="true" />
                        <span>
                            {loading
                                ? 'Carregando seus indicadores...'
                                : 'Seus gráficos serão exibidos aqui.'}
                        </span>
                    </div>
                )
            )}
            {dashboard &&
                !dashboard.distribuicaoAtividades.some((category) => category.quantidade > 0) && (
                    <p className="dashboard-data-note">
                        Ainda não há atividades registradas para compor a distribuição por
                        categoria.
                    </p>
                )}
        </section>
    );
}
