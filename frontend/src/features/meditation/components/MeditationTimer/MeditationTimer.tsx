import './MeditationTimer.css';

interface MeditationTimerProps {
    time: string;
}

export default function MeditationTimer({ time }: MeditationTimerProps) {
    return (
        <div className="meditation-timer" aria-live="off">
            <span className="meditation-timer-label">TEMPO RESTANTE</span>

            <span className="meditation-timer-value" role="timer">
                {time}
            </span>
        </div>
    );
}
