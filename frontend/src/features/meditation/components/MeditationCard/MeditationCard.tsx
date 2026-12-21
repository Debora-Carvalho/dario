import type { ReactNode } from 'react';
import { FiArrowRight, FiClock } from 'react-icons/fi';
import type { MeditationSession } from '../../../../types/meditation.types';
import './MeditationCard.css';

interface MeditationCardProps {
    session: MeditationSession;
    icon: ReactNode;
    onSelect: () => void;
}

export default function MeditationCard({ session, icon, onSelect }: MeditationCardProps) {
    return (
        <button
            type="button"
            className="meditation-card"
            onClick={onSelect}
            aria-label={`Iniciar sessão ${session.title}, duração de ${session.durationLabel}`}
        >
            <div className="meditation-card-icon">{icon}</div>

            <div className="meditation-card-content">
                <h2>{session.title}</h2>
                <p>{session.description}</p>

                <div className="meditation-card-duration">
                    <FiClock aria-hidden="true" />
                    <span>{session.durationLabel}</span>
                </div>
            </div>

            <div className="meditation-card-action">
                <FiArrowRight aria-hidden="true" />
            </div>
        </button>
    );
}
