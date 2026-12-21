import { useState } from 'react';
import {
    FiActivity,
    FiClock,
    FiChevronDown,
    FiChevronUp,
    FiTool,
    FiEdit2,
    FiExternalLink,
    FiTrash2,
    FiUser,
    FiWind,
    FiZap,
    FiMove,
    FiPlay,
} from 'react-icons/fi';

import type {
    Exercise,
    ExerciseCategory,
    ExerciseDifficulty,
} from '../../../../types/exercise.types';

import './ExerciseCard.css';

interface ExerciseCardProps {
    exercise: Exercise;
    onStart: (exercise: Exercise) => void;
    onWatchVideo: (exercise: Exercise) => void;
    onEdit?: (exercise: Exercise) => void;
    onDelete?: (exercise: Exercise) => void;
}

const difficultyClass: Record<ExerciseDifficulty, string> = {
    Iniciante: 'beginner',
    Intermediário: 'intermediate',
    Avançado: 'advanced',
};

const categoryIcons: Record<ExerciseCategory, React.ReactNode> = {
    Alongamento: <FiWind aria-hidden="true" />,
    Fortalecimento: <FiTool aria-hidden="true" />,
    Cardio: <FiZap aria-hidden="true" />,
    Mobilidade: <FiMove aria-hidden="true" />,
};

export default function ExerciseCard({
    exercise,
    onStart,
    onWatchVideo,
    onEdit,
    onDelete,
}: ExerciseCardProps) {
    const [expanded, setExpanded] = useState(false);
    const isUserCreated = exercise.createdBy !== null;

    return (
        <article className={`exercise-card ${expanded ? 'expanded' : ''}`}>
            <div className="exercise-card-header">
                <div className="exercise-card-main">
                    <div className="exercise-card-title">
                        <span className={`exercise-category ${exercise.category.toLowerCase()}`}>
                            {categoryIcons[exercise.category]}
                            {exercise.category}
                        </span>

                        <h2>{exercise.title}</h2>
                    </div>

                    <div className="exercise-card-summary">
                        <span>
                            <FiClock aria-hidden="true" />
                            {exercise.duration} min
                        </span>

                        <span>
                            <FiActivity aria-hidden="true" />
                            {exercise.bodyRegions.join(', ')}
                        </span>

                        <span
                            className={`exercise-difficulty ${difficultyClass[exercise.difficulty]}`}
                        >
                            {exercise.difficulty}
                        </span>
                    </div>
                </div>

                <div className="exercise-card-header-actions">
                    <button
                        type="button"
                        className="exercise-start-button"
                        onClick={() => onStart(exercise)}
                    >
                        <FiPlay aria-hidden="true" />
                        Iniciar
                    </button>

                    <button
                        type="button"
                        className="exercise-expand-button"
                        onClick={() => setExpanded((previous) => !previous)}
                        aria-expanded={expanded}
                        aria-label={expanded ? 'Recolher exercício' : 'Expandir exercício'}
                    >
                        {expanded ? <FiChevronUp /> : <FiChevronDown />}
                    </button>
                </div>
            </div>

            {expanded && (
                <div className="exercise-card-details">
                    <p className="exercise-description">{exercise.description}</p>

                    <div className="exercise-information">
                        <div className="exercise-information-item">
                            <FiClock aria-hidden="true" />
                            <div>
                                <span>Duração média</span>
                                <strong>{exercise.duration} minutos</strong>
                            </div>
                        </div>

                        <div className="exercise-information-item">
                            <FiActivity aria-hidden="true" />
                            <div>
                                <span>Dificuldade</span>
                                <strong>{exercise.difficulty}</strong>
                            </div>
                        </div>

                        <div className="exercise-information-item">
                            <FiTool aria-hidden="true" />
                            <div>
                                <span>Materiais</span>
                                <strong>
                                    {exercise.materials.length > 0
                                        ? exercise.materials.join(', ')
                                        : 'Nenhum material necessário'}
                                </strong>
                            </div>
                        </div>

                        <div className="exercise-information-item">
                            <FiUser aria-hidden="true" />
                            <div>
                                <span>Partes do corpo</span>
                                <strong>{exercise.bodyRegions.join(', ')}</strong>
                            </div>
                        </div>
                    </div>

                    <div className="exercise-card-actions">
                        {exercise.videoUrl && (
                            <button
                                type="button"
                                className="exercise-video-button"
                                onClick={() => onWatchVideo(exercise)}
                            >
                                Assistir demonstração
                                <FiExternalLink aria-hidden="true" />
                            </button>
                        )}

                        {isUserCreated && (
                            <div className="exercise-owner-actions">
                                {onEdit && (
                                    <button
                                        type="button"
                                        className="exercise-edit-button"
                                        onClick={() => onEdit(exercise)}
                                        aria-label={`Editar ${exercise.title}`}
                                    >
                                        <FiEdit2 aria-hidden="true" />
                                        Editar
                                    </button>
                                )}

                                {onDelete && (
                                    <button
                                        type="button"
                                        className="exercise-delete-button"
                                        onClick={() => onDelete(exercise)}
                                        aria-label={`Excluir ${exercise.title}`}
                                    >
                                        <FiTrash2 aria-hidden="true" />
                                        Excluir
                                    </button>
                                )}
                            </div>
                        )}
                    </div>
                </div>
            )}
        </article>
    );
}
