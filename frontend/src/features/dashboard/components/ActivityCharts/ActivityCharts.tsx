import { FiActivity } from 'react-icons/fi';

import type {
    ActivityCategory,
    ActivityCategoryTotal,
    MonthlyActivity,
} from '../../../../types/dashboard.types';

import './ActivityCharts.css';

interface ActivityChartsProps {
    monthlyActivities: MonthlyActivity[];
    categoryTotals: ActivityCategoryTotal[];
}

const categoryDetails: Record<ActivityCategory, { label: string; color: string }> = {
    AUTOCUIDADO: { label: 'Autocuidado', color: '#355b3e' },
    EXERCICIOS: { label: 'Exercícios', color: '#c07e14' },
    HIDRATACAO: { label: 'Hidratação', color: '#718a54' },
    MEDITACAO: { label: 'Meditações', color: '#859fbe' },
    ALIMENTACAO: { label: 'Alimentação', color: '#b57765' },
};

function formatMonth(value: string): string {
    const [year, month] = value.split('-').map(Number);
    return new Intl.DateTimeFormat('pt-BR', { month: 'short' })
        .format(new Date(year, month - 1, 1))
        .replace('.', '');
}

function createDonutGradient(categories: ActivityCategoryTotal[], total: number): string {
    if (total === 0) {
        return 'conic-gradient(var(--color-border) 0deg 360deg)';
    }

    let currentDegree = 0;
    const segments = categories.map(({ categoria, quantidade }) => {
        const startDegree = currentDegree;
        currentDegree += (quantidade / total) * 360;
        return `${categoryDetails[categoria].color} ${startDegree}deg ${currentDegree}deg`;
    });

    return `conic-gradient(${segments.join(', ')})`;
}

export default function ActivityCharts({ monthlyActivities, categoryTotals }: ActivityChartsProps) {
    const maxMonthlyActivities = Math.max(
        1,
        ...monthlyActivities.map((activity) => activity.quantidade)
    );
    const totalActivities = categoryTotals.reduce(
        (total, category) => total + category.quantidade,
        0
    );
    const donutGradient = createDonutGradient(categoryTotals, totalActivities);

    return (
        <section className="dashboard-charts" aria-label="Gráficos de atividades">
            <article className="dashboard-chart-card">
                <header className="dashboard-chart-heading">
                    <div>
                        <h2>Evolução das atividades</h2>
                        <p>Atividades registradas nos últimos seis meses</p>
                    </div>
                </header>

                <div
                    className="dashboard-monthly-chart"
                    role="img"
                    aria-label={`Atividades por mês: ${monthlyActivities
                        .map((activity) => `${formatMonth(activity.mes)}: ${activity.quantidade}`)
                        .join(', ')}`}
                >
                    {monthlyActivities.map((activity) => (
                        <div className="dashboard-month-column" key={activity.mes}>
                            <strong>{activity.quantidade}</strong>
                            <div className="dashboard-bar-track">
                                <span
                                    className="dashboard-bar"
                                    style={{
                                        height: `${(activity.quantidade / maxMonthlyActivities) * 100}%`,
                                    }}
                                />
                            </div>
                            <span className="dashboard-month-label">
                                {formatMonth(activity.mes)}
                            </span>
                        </div>
                    ))}
                </div>
            </article>

            <article className="dashboard-chart-card">
                <header className="dashboard-chart-heading">
                    <div>
                        <h2>Distribuição de atividades</h2>
                        <p>Atividades registradas por categoria</p>
                    </div>
                </header>

                <div className="dashboard-distribution">
                    <div
                        className="dashboard-donut"
                        role="img"
                        aria-label={`Distribuição de ${totalActivities} atividades por categoria`}
                        style={{ background: donutGradient }}
                    >
                        <div className="dashboard-donut-center">
                            <FiActivity aria-hidden="true" />
                            <strong>{totalActivities}</strong>
                            <span>atividades</span>
                        </div>
                    </div>

                    <ul className="dashboard-legend">
                        {categoryTotals.map(({ categoria, quantidade }) => (
                            <li key={categoria}>
                                <span
                                    className="dashboard-legend-dot"
                                    style={{ backgroundColor: categoryDetails[categoria].color }}
                                    aria-hidden="true"
                                />
                                <span className="dashboard-legend-label">
                                    {categoryDetails[categoria].label}
                                </span>
                                <strong>{quantidade}</strong>
                            </li>
                        ))}
                    </ul>
                </div>
            </article>
        </section>
    );
}
