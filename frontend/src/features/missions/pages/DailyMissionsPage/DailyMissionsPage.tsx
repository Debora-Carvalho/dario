import { useMemo, useState } from 'react';

import {
    FiActivity,
    FiAward,
    FiCheck,
    FiCoffee,
    FiDroplet,
    FiHeart,
    FiSkipForward,
} from 'react-icons/fi';

import {
    CATEGORY_INFO,
    getDailyMissions,
    saveDailyMissions,
    type DailyMission,
    type DailyMissionCategory,
    type DailyMissionStatus,
} from '../../data/dailyMissions';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import './DailyMissionsPage.css';

const CATEGORY_ICONS: Record<DailyMissionCategory, React.ReactNode> = {
    exercise: <FiActivity />,
    selfcare: <FiHeart />,
    nutrition: <FiCoffee />,
    hydration: <FiDroplet />,
};

const STATUS_OPTIONS: {
    value: DailyMissionStatus;
    label: string;
    icon: React.ReactNode;
}[] = [
    {
        value: 'skipped',
        label: 'Pular',
        icon: <FiSkipForward />,
    },
    {
        value: 'partial',
        label: 'Parcial',
        icon: <FiActivity />,
    },
    {
        value: 'completed',
        label: 'Concluída',
        icon: <FiCheck />,
    },
];

export default function DailyMissionsPage() {
    const [missions, setMissions] = useState<DailyMission[]>(getDailyMissions);

    const completedCount = useMemo(
        () => missions.filter((mission) => mission.status === 'completed').length,
        [missions]
    );

    const earnedXp = useMemo(
        () =>
            missions.reduce(
                (total, mission) => (mission.status === 'completed' ? total + mission.xp : total),
                0
            ),
        [missions]
    );

    const handleStatusChange = (missionId: string, status: DailyMissionStatus) => {
        const updatedMissions = missions.map((mission) =>
            mission.id === missionId ? { ...mission, status } : mission
        );

        setMissions(updatedMissions);
        saveDailyMissions(updatedMissions);
    };

    const today = new Intl.DateTimeFormat('pt-BR', {
        day: 'numeric',
        month: 'long',
    }).format(new Date());

    useDocumentTitle('Missões diárias');

    return (
        <section className="daily-missions-page">
            <header className="daily-missions-header">
                <div>
                    <h1>
                        Seus desafios para
                        <span> hoje</span>
                    </h1>
                    <p>Escolha seu ritmo e comemore cada avanço!</p>
                </div>

                <div className="daily-missions-date">
                    <span>MISSÕES DE</span>
                    <strong>{today}</strong>
                </div>
            </header>

            <section className="daily-missions-progress">
                <div className="daily-missions-progress-info">
                    <div>
                        <span className="daily-missions-progress-label">Seu progresso</span>
                        <strong>{completedCount} de 4 concluídas</strong>
                    </div>

                    <div className="daily-missions-xp">
                        <FiAward />
                        <strong>+{earnedXp} XP</strong>
                    </div>
                </div>

                <div
                    className="daily-missions-progress-track"
                    role="progressbar"
                    aria-label="Progresso das missões do dia"
                    aria-valuemin={0}
                    aria-valuemax={4}
                    aria-valuenow={completedCount}
                >
                    <span
                        style={{
                            width: `${(completedCount / 4) * 100}%`,
                        }}
                    />
                </div>
            </section>

            <div className="daily-missions-list">
                {missions.map((mission, index) => {
                    const category = CATEGORY_INFO[mission.category];
                    const isCompleted = mission.status === 'completed';

                    return (
                        <article
                            key={mission.id}
                            className={`daily-mission-card status-${mission.status}`}
                        >
                            <div className="daily-mission-image">
                                <img src={mission.image} alt={mission.imageAlt} />
                            </div>

                            <div className="daily-mission-content">
                                <div className="daily-mission-category">
                                    <span
                                        className="daily-mission-category-icon"
                                        style={{ color: category.color }}
                                    >
                                        {CATEGORY_ICONS[mission.category]}
                                    </span>
                                    <span style={{ color: category.color }}>{category.label}</span>
                                    <span className="daily-mission-number">MISSÃO {index + 1}</span>
                                </div>

                                <h2>{mission.title}</h2>
                                <p>{mission.description}</p>

                                <div className="daily-mission-footer">
                                    <span className="daily-mission-xp">+{mission.xp} XP</span>

                                    <div
                                        className="daily-mission-status-options"
                                        aria-label={`Status da missão: ${mission.title}`}
                                    >
                                        {STATUS_OPTIONS.map((option) => (
                                            <button
                                                key={option.value}
                                                type="button"
                                                className={`daily-mission-status-button ${
                                                    mission.status === option.value
                                                        ? `is-selected selected-${option.value}`
                                                        : ''
                                                }`}
                                                aria-pressed={mission.status === option.value}
                                                onClick={() =>
                                                    handleStatusChange(mission.id, option.value)
                                                }
                                            >
                                                {option.icon}
                                                <span>{option.label}</span>
                                            </button>
                                        ))}
                                    </div>
                                </div>
                            </div>

                            {isCompleted && (
                                <span className="daily-mission-completed-indicator">
                                    <FiCheck />
                                </span>
                            )}
                        </article>
                    );
                })}
            </div>
        </section>
    );
}
