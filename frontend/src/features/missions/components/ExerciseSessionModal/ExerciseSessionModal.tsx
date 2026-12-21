import { useCallback, useEffect, useRef, useState } from 'react';
import { FiPause, FiPlay, FiRefreshCw, FiX } from 'react-icons/fi';
import ExerciseTimer from '../ExerciseTimer/ExerciseTimer';
import useExerciseTimer from '../../../../hooks/useExerciseTimer';
import type { Exercise } from '../../../../types/exercise.types';
import './ExerciseSessionModal.css';

interface ExerciseSessionModalProps {
    exercise: Exercise;
    onClose: () => void;
    onComplete: (exercise: Exercise) => Promise<void>;
}

export default function ExerciseSessionModal({
    exercise,
    onClose,
    onComplete,
}: ExerciseSessionModalProps) {
    const [isStarted, setIsStarted] = useState(false);
    const [isPaused, setIsPaused] = useState(false);
    const [isRegistering, setIsRegistering] = useState(false);
    const [isCompleted, setIsCompleted] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const registrationStartedRef = useRef(false);

    const { formattedTime, isFinished, resetTimer } = useExerciseTimer(
        exercise.duration,
        isPaused,
        isStarted
    );

    const registerCompletion = useCallback(async () => {
        if (registrationStartedRef.current || isCompleted) {
            return;
        }

        registrationStartedRef.current = true;
        setIsRegistering(true);
        setError(null);

        try {
            await onComplete(exercise);
            setIsCompleted(true);
        } catch {
            setError(
                'Não foi possível registrar sua execução. Verifique sua conexão e tente novamente.'
            );
        } finally {
            setIsRegistering(false);
        }
    }, [exercise, isCompleted, onComplete]);

    useEffect(() => {
        if (isStarted && isFinished && !registrationStartedRef.current) {
            void registerCompletion();
        }
    }, [isStarted, isFinished, registerCompletion]);

    useEffect(() => {
        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape' && !isRegistering) {
                onClose();
            }
        }

        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [isRegistering, onClose]);

    function handleStart() {
        setIsStarted(true);
        setIsPaused(false);
    }

    function handlePause() {
        setIsPaused(true);
    }

    function handleResume() {
        setIsPaused(false);
    }

    function handleRetry() {
        registrationStartedRef.current = false;
        void registerCompletion();
    }

    function handleRepeat() {
        registrationStartedRef.current = false;
        setIsCompleted(false);
        setError(null);
        setIsStarted(false);
        setIsPaused(false);
        resetTimer();
    }

    function handleClose() {
        if (!isRegistering) {
            onClose();
        }
    }

    const description = isCompleted
        ? 'Parabéns! Você concluiu seu exercício e recebeu sua recompensa.'
        : error
          ? 'Seu tempo terminou, mas precisamos tentar registrar sua execução novamente.'
          : isFinished
            ? 'Seu exercício foi concluído. Estamos registrando sua execução.'
            : !isStarted
              ? 'Prepare-se e comece quando estiver pronto.'
              : isPaused
                ? 'Seu exercício está pausado. Continue quando estiver pronto.'
                : 'Continue no seu ritmo e respeite os limites do seu corpo.';

    return (
        <div
            className="exercise-session-overlay"
            onClick={(event) => {
                if (event.target === event.currentTarget) {
                    handleClose();
                }
            }}
        >
            <section
                className="exercise-session-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="exercise-session-title"
            >
                <header className="exercise-session-header">
                    <div>
                        <span>SEU MOMENTO DE MOVIMENTO</span>
                        <h2 id="exercise-session-title">{exercise.title}</h2>
                    </div>

                    <button
                        type="button"
                        className="exercise-session-close"
                        onClick={handleClose}
                        disabled={isRegistering}
                        aria-label="Fechar exercício"
                    >
                        <FiX />
                    </button>
                </header>

                <div className="exercise-session-content">
                    <div className="exercise-session-information">
                        <span>{exercise.category}</span>
                        <span>{exercise.difficulty}</span>
                        <span>{exercise.duration} minutos</span>
                    </div>

                    <p className="exercise-session-description">{exercise.description}</p>

                    {exercise.materials.length > 0 && (
                        <div className="exercise-session-materials">
                            <strong>Materiais necessários</strong>
                            <span>{exercise.materials.join(', ')}</span>
                        </div>
                    )}

                    {exercise.videoUrl && (
                        <a
                            className="exercise-session-video"
                            href={exercise.videoUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                        >
                            Assistir demonstração do exercício
                        </a>
                    )}

                    <div className="exercise-session-timer-container">
                        {isCompleted ? (
                            <div className="exercise-session-success">
                                <span className="exercise-session-success-icon">
                                    <FiRefreshCw />
                                </span>
                                <strong>Exercício concluído!</strong>
                                <span>+25 XP</span>
                            </div>
                        ) : (
                            <ExerciseTimer time={formattedTime} />
                        )}
                    </div>

                    <p className="exercise-session-status" aria-live="polite">
                        {description}
                    </p>

                    {error && (
                        <div className="exercise-session-error" role="alert">
                            {error}
                        </div>
                    )}

                    <div className="exercise-session-controls">
                        {!isFinished && (
                            <button
                                type="button"
                                className="exercise-session-button primary"
                                onClick={
                                    !isStarted ? handleStart : isPaused ? handleResume : handlePause
                                }
                            >
                                {!isStarted || isPaused ? <FiPlay /> : <FiPause />}
                                <span>
                                    {!isStarted ? 'Iniciar' : isPaused ? 'Continuar' : 'Pausar'}
                                </span>
                            </button>
                        )}

                        {isFinished && error && (
                            <button
                                type="button"
                                className="exercise-session-button primary"
                                onClick={handleRetry}
                                disabled={isRegistering}
                            >
                                <FiRefreshCw />
                                <span>{isRegistering ? 'Registrando...' : 'Tentar novamente'}</span>
                            </button>
                        )}

                        {isCompleted && (
                            <button
                                type="button"
                                className="exercise-session-button primary"
                                onClick={handleRepeat}
                            >
                                <FiRefreshCw />
                                <span>Refazer exercício</span>
                            </button>
                        )}

                        <button
                            type="button"
                            className="exercise-session-button secondary"
                            onClick={handleClose}
                            disabled={isRegistering}
                        >
                            <FiX />
                            <span>{isCompleted ? 'Finalizar' : 'Encerrar'}</span>
                        </button>
                    </div>
                </div>
            </section>
        </div>
    );
}
