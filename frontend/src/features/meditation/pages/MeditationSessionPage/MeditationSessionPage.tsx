import { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';

import { FiArrowLeft, FiPause, FiPlay, FiX } from 'react-icons/fi';

import BreathingCircle from '../../components/BreathingCircle/BreathingCircle';
import MeditationTimer from '../../components/MeditationTimer/MeditationTimer';
import MeditationAudioPlayer from '../../components/MeditationAudioPlayer/MeditationAudioPlayer';

import useMeditations from '../../../../hooks/useMeditations';
import { invalidateDashboardCache } from '../../../../hooks/useDashboard';
import usuarioMeditacaoService from '../../../../services/usuarioMeditacaoService';
import type { MeditationSession } from '../../../../types/meditation.types';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import useBreathingCycle from '../../../../hooks/useBreathingCycle';
import useMeditationTimer from '../../../../hooks/useMeditationTimer';
import useAuth from '../../../../hooks/useAuth';
import useToast from '../../../../hooks/useToast';

import paths from '../../../../routes/paths';

import './MeditationSessionPage.css';

export default function MeditationSessionPage() {
    const { sessionId } = useParams();
    const navigate = useNavigate();
    const { meditations, loading, error, recarregar } = useMeditations();

    useDocumentTitle('Sessão de Meditação');

    const session = meditations.find((item) => item.id === Number(sessionId));

    if (loading) {
        return (
            <section className="meditation-session-page">
                <div className="meditation-session-error">
                    <p>Carregando sessão de meditação...</p>
                </div>
            </section>
        );
    }

    if (error) {
        return (
            <section className="meditation-session-page">
                <div className="meditation-session-error">
                    <h1>Não foi possível carregar a sessão</h1>
                    <p>{error}</p>
                    <button type="button" onClick={() => void recarregar()}>
                        Tentar novamente
                    </button>
                </div>
            </section>
        );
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

    return <MeditationSessionContent key={session.id} session={session} />;
}

interface MeditationSessionContentProps {
    session: MeditationSession;
}

function MeditationSessionContent({ session }: MeditationSessionContentProps) {
    const navigate = useNavigate();
    const { usuario } = useAuth();
    const { success, error: showError } = useToast();

    const [isStarted, setIsStarted] = useState(false);
    const [isPaused, setIsPaused] = useState(false);
    const [isRegistering, setIsRegistering] = useState(false);
    const [registrationFailed, setRegistrationFailed] = useState(false);

    const completionAttempted = useRef(false);

    const isInactive = !isStarted || isPaused;

    const { formattedTime, isFinished } = useMeditationTimer(session.duration, isPaused, isStarted);

    const { phase, instruction, phaseDuration } = useBreathingCycle(isInactive || isFinished);

    const registrarConclusao = useCallback(async () => {
        if (!isFinished || completionAttempted.current) {
            return;
        }

        if (!usuario) {
            setRegistrationFailed(true);
            showError('Não foi possível identificar o usuário para registrar a meditação.');
            return;
        }

        completionAttempted.current = true;
        setIsRegistering(true);
        setRegistrationFailed(false);

        try {
            await usuarioMeditacaoService.registrar(usuario.id, session.id);
            invalidateDashboardCache(usuario.id);

            success('Você concluiu sua sessão e recebeu 20 XP!', 'Meditação concluída');
        } catch {
            completionAttempted.current = false;
            setRegistrationFailed(true);

            showError('Não foi possível registrar sua sessão. Tente novamente.');
        } finally {
            setIsRegistering(false);
        }
    }, [isFinished, usuario, session.id, success, showError]);

    useEffect(() => {
        if (!isFinished) {
            return;
        }

        let active = true;

        async function iniciarRegistro() {
            await Promise.resolve();

            if (active) {
                await registrarConclusao();
            }
        }

        void iniciarRegistro();

        return () => {
            active = false;
        };
    }, [isFinished, registrarConclusao]);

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
                            ? registrationFailed
                                ? 'Sua sessão terminou, mas não conseguimos registrar sua conclusão.'
                                : isRegistering
                                  ? 'Estamos registrando sua sessão...'
                                  : 'Parabéns! Você concluiu sua sessão.'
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

                            {isFinished && registrationFailed && (
                                <button
                                    type="button"
                                    className="meditation-control-button primary"
                                    onClick={() => void registrarConclusao()}
                                    disabled={isRegistering}
                                >
                                    <span>
                                        {isRegistering ? 'Registrando...' : 'Tentar novamente'}
                                    </span>
                                </button>
                            )}

                            <button
                                type="button"
                                className="meditation-control-button secondary"
                                onClick={handleEndSession}
                                disabled={isRegistering}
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
