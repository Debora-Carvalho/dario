import { FiWind } from 'react-icons/fi';
import { useNavigate } from 'react-router-dom';

import MeditationCard from '../../components/MeditationCard/MeditationCard';
import useMeditations from '../../../../hooks/useMeditations';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import paths from '../../../../routes/paths';

import './MeditationPage.css';

export default function MeditationPage() {
    const navigate = useNavigate();
    const { meditations, loading, error, recarregar } = useMeditations();

    useDocumentTitle('Meditação guiada');

    function handleSessionSelect(sessionId: number) {
        void navigate(paths.meditationSession.replace(':sessionId', String(sessionId)));
    }

    return (
        <section className="meditation-page">
            <header className="meditation-page-header">
                <h1>Meditação guiada</h1>
                <p>
                    Reserve alguns minutos para respirar, relaxar e se reconectar com o momento
                    presente.
                </p>
            </header>

            <div className="meditation-page-intro">
                <h2>Qual momento você precisa hoje?</h2>
                <p>Escolha uma sessão e aproveite esse tempo para cuidar de si.</p>
            </div>

            {loading && (
                <div className="meditation-page-feedback">
                    <p>Carregando sessões de meditação...</p>
                </div>
            )}

            {!loading && error && (
                <div className="meditation-page-feedback">
                    <p>{error}</p>
                    <button type="button" onClick={() => void recarregar()}>
                        Tentar novamente
                    </button>
                </div>
            )}

            {!loading && !error && meditations.length === 0 && (
                <div className="meditation-page-feedback">
                    <p>Nenhuma sessão de meditação está disponível no momento.</p>
                </div>
            )}

            {!loading && !error && meditations.length > 0 && (
                <div className="meditation-sessions-grid">
                    {meditations.map((session) => (
                        <MeditationCard
                            key={session.id}
                            session={session}
                            icon={<FiWind />}
                            onSelect={() => handleSessionSelect(session.id)}
                        />
                    ))}
                </div>
            )}
        </section>
    );
}
