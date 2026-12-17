import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';

import { FiArrowLeft, FiPause, FiPlay, FiX } from 'react-icons/fi';

import BreathingCircle from '../../components/BreathingCircle/BreathingCircle';
import MeditationTimer from '../../components/MeditationTimer/MeditationTimer';
import MeditationAudioPlayer from '../../components/MeditationAudioPlayer/MeditationAudioPlayer';

import { meditationSessions } from '../../data/meditationSessions';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import useBreathingCycle from '../../../../hooks/useBreathingCycle';
import useMeditationTimer from '../../../../hooks/useMeditationTimer';

import paths from '../../../../routes/paths';

import './MeditationSessionPage.css';

export default function MeditationSessionPage() {
    const { sessionId } = useParams();
    const navigate = useNavigate();

    const [isStarted, setIsStarted] = useState(false);
    const [isPaused, setIsPaused] = useState(false);

    const session = meditationSessions.find((item) => item.id === sessionId);

    const isInactive = !isStarted || isPaused;

    const { formattedTime, isFinished } = useMeditationTimer(
        session?.duration ?? 0,
        isPaused,
        isStarted
    );

    const { phase, instruction, phaseDuration } = useBreathingCycle(isInactive || isFinished);

    useDocumentTitle('Sessão de Meditação');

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

    function handleEndSession() {
        void navigate(paths.meditation);
    }

    if (!session) {
        return (
            <section className="meditation-session-page">
                <div className="meditation-session-error">
                    <h1>Sessão não encontrada</h1>

                    <p>Não conseguimos localizar essa sessão de meditação.</p>

                    <button type="button" onClick={() => void navigate(paths.meditation)}>
                        Voltar às sessões
                    </button>
                </div>
            </section>
        );
    }

    return (
        <section className="meditation-session-page">
            <header className="meditation-session-header">
                <button
                    type="button"
                    className="meditation-back-button"
                    onClick={handleEndSession}
                    aria-label="Voltar às sessões"
                >
                    <FiArrowLeft />
                    <span>Voltar</span>
                </button>

                <span className="meditation-session-duration">{session.durationLabel}</span>
            </header>

            <div className="meditation-session-content">
                <div className="meditation-session-heading">
                    <h1>{session.title}</h1>

                    <p>
                        {isFinished
                            ? 'Parabéns! Você concluiu sua sessão.'
                            : !isStarted
                              ? 'Encontre uma posição confortável e prepare-se para começar.'
                              : isPaused
                                ? 'Descanse. Continue quando estiver pronto.'
                                : session.instruction}
                    </p>
                </div>

                <div className="meditation-session-main">
                    <div className="meditation-session-center">
                        <MeditationTimer time={formattedTime} />

                        <BreathingCircle
                            instruction={instruction}
                            phase={phase}
                            phaseDuration={phaseDuration}
                            isPaused={isInactive || isFinished}
                            isReady={!isStarted}
                        />

                        <div className="meditation-session-controls">
                            {!isFinished && (
                                <button
                                    type="button"
                                    className="meditation-control-button primary"
                                    onClick={
                                        !isStarted
                                            ? handleStart
                                            : isPaused
                                              ? handleResume
                                              : handlePause
                                    }
                                >
                                    {!isStarted || isPaused ? <FiPlay /> : <FiPause />}

                                    <span>
                                        {!isStarted ? 'Iniciar' : isPaused ? 'Continuar' : 'Pausar'}
                                    </span>
                                </button>
                            )}

                            <button
                                type="button"
                                className="meditation-control-button secondary"
                                onClick={handleEndSession}
                            >
                                <FiX />
                                <span>{isFinished ? 'Voltar às sessões' : 'Encerrar'}</span>
                            </button>
                        </div>
                    </div>

                    <aside className="meditation-session-audio">
                        <MeditationAudioPlayer isPlaying={isStarted && !isPaused && !isFinished} />
                    </aside>
                </div>
            </div>
        </section>
    );
}
