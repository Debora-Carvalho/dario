import { Link } from 'react-router-dom';

import useMissions from '../../../../hooks/useMissions';
import paths from '../../../../routes/paths';

import './HomeMissionSummary.css';

export default function HomeMissionSummary() {
    const { missions, loading, error } = useMissions();

    const displayedMissions = missions.slice(0, 2);

    return (
        <section className="home-mission-summary">
            <div className="home-section-heading">
                <h2>Missões de hoje</h2>
            </div>

            <div className="home-mission-summary-list">
                {loading ? (
                    <p>Carregando missões...</p>
                ) : error ? (
                    <p>Não foi possível carregar as missões.</p>
                ) : displayedMissions.length === 0 ? (
                    <p>Nenhuma missão disponível hoje.</p>
                ) : (
                    displayedMissions.map((mission) => (
                        <article className="home-mission-summary-card" key={mission.id}>
                            <img
                                className="home-mission-summary-image"
                                src={mission.image}
                                alt={mission.imageAlt}
                            />

                            <div className="home-mission-summary-content">
                                <strong>{mission.title}</strong>
                                <span>
                                    {mission.status === 'completed'
                                        ? 'Concluída'
                                        : `+${mission.xp} XP`}
                                </span>
                            </div>
                        </article>
                    ))
                )}
            </div>

            <Link to={paths.dailyMissions} className="home-mission-summary-link">
                Ver todas as missões
            </Link>
        </section>
    );
}
