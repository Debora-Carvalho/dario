import { useMemo } from 'react';

import {
    FiActivity,
    FiAward,
    FiCheck,
    FiCoffee,
    FiDroplet,
    FiHeart,
    FiRotateCcw,
    FiSkipForward,
} from 'react-icons/fi';

import { CATEGORY_INFO } from '../../data/dailyMissions';

import type { MissionCategory, MissionStatus } from '../../../../types/missions.types';

import useMissions from '../../../../hooks/useMissions';
import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import './DailyMissionsPage.css';

const CATEGORY_ICONS: Record<MissionCategory, React.ReactNode> = {
    exercise: <FiActivity />,
    selfcare: <FiHeart />,
    nutrition: <FiCoffee />,
    hydration: <FiDroplet />,
};

const STATUS_OPTIONS: {
    value: MissionStatus;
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
    {
        value: 'pending',
        label: 'Desfazer',
        icon: <FiRotateCcw />,
    },
];

export default function DailyMissionsPage() {
    const {
        missions,
        loading,
        updatingMissionId,
        error,
        completedCount,
        earnedXp,
        refreshMissions,
        updateMissionStatus,
    } = useMissions();

    const progressPercentage = useMemo(
        () => (missions.length > 0 ? (completedCount / missions.length) * 100 : 0),
        [completedCount, missions.length]
    );

    const handleStatusChange = async (missionId: number, status: MissionStatus) => {
        try {
            await updateMissionStatus(missionId, status);
        } catch {
            return;
        }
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
                        <strong>
                            {completedCount} de {missions.length || 4} concluídas
                        </strong>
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
                    aria-valuemax={missions.length || 4}
                    aria-valuenow={completedCount}
                >
                    <span
                        style={{
                            width: `${progressPercentage}%`,
                        }}
                    />
                </div>
            </section>

            {loading ? (
                <p>Carregando suas missões...</p>
            ) : error ? (
                <div role="alert">
                    <p>{error}</p>
                    <button type="button" onClick={refreshMissions}>
                        Tentar novamente
                    </button>
                </div>
            ) : missions.length === 0 ? (
                <p>Nenhuma missão foi encontrada para hoje.</p>
            ) : (
                <div className="daily-missions-list">
                    {missions.map((mission, index) => {
                        const category = CATEGORY_INFO[mission.category];
                        const isCompleted = mission.status === 'completed';
                        const isUpdating = updatingMissionId === mission.id;

                        const availableOptions = isCompleted
                            ? STATUS_OPTIONS.filter((option) => option.value === 'pending')
                            : STATUS_OPTIONS.filter((option) => option.value !== 'pending');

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

                                        <span style={{ color: category.color }}>
                                            {category.label}
                                        </span>

                                        <span className="daily-mission-number">
                                            MISSÃO {index + 1}
                                        </span>
                                    </div>

                                    <h2>{mission.title}</h2>
                                    <p>{mission.description}</p>

                                    <div className="daily-mission-footer">
                                        <span className="daily-mission-xp">+{mission.xp} XP</span>

                                        <div
                                            className="daily-mission-status-options"
                                            aria-label={`Status da missão: ${mission.title}`}
                                        >
                                            {availableOptions.map((option) => (
                                                <button
                                                    key={option.value}
                                                    type="button"
                                                    className={`daily-mission-status-button ${
                                                        mission.status === option.value
                                                            ? `is-selected selected-${option.value}`
                                                            : ''
                                                    }`}
                                                    aria-pressed={mission.status === option.value}
                                                    disabled={isUpdating}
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
            )}
        </section>
    );
}
