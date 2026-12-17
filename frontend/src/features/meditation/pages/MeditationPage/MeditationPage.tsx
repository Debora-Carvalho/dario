import { FiCoffee, FiMoon, FiSun, FiWind } from 'react-icons/fi';

import MeditationCard from '../../components/MeditationCard/MeditationCard';
import { meditationSessions } from '../../data/meditationSessions';

import { useNavigate } from 'react-router-dom';
import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import paths from '../../../../routes/paths';

import './MeditationPage.css';

const sessionIcons = {
    'breathe-relax': <FiWind />,
    'start-the-day': <FiSun />,
    'mindful-break': <FiCoffee />,
    'moment-of-peace': <FiMoon />,
};

export default function MeditationPage() {
    const navigate = useNavigate();

    useDocumentTitle('Meditação guiada');

    function handleSessionSelect(sessionId: string) {
        void navigate(paths.meditationSession.replace(':sessionId', sessionId));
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

            <div className="meditation-sessions-grid">
                {meditationSessions.map((session) => (
                    <MeditationCard
                        key={session.id}
                        session={session}
                        icon={sessionIcons[session.id as keyof typeof sessionIcons]}
                        onSelect={() => handleSessionSelect(session.id)}
                    />
                ))}
            </div>
        </section>
    );
}
