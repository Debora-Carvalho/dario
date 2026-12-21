import './ExerciseTimer.css';

interface ExerciseTimerProps {
    time: string;
}

export default function ExerciseTimer({ time }: ExerciseTimerProps) {
    return (
        <div className="exercise-timer" aria-live="off">
            <span className="exercise-timer-label">TEMPO RESTANTE</span>

            <span className="exercise-timer-value" role="timer">
                {time}
            </span>
        </div>
    );
}
