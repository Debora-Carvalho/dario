import { Link } from 'react-router-dom';

import sprintingDoodle from '../../../../assets/illustrations/light/SprintingDoodle.svg';
import readingDoodle from '../../../../assets/illustrations/light/ReadingSideDoodle.svg';

import paths from '../../../../routes/paths';

import './HomeMissionSummary.css';

const missions = [
    {
        id: 'exercise',
        title: 'Movimente seu corpo',
        xp: 40,
        illustration: sprintingDoodle,
        alt: 'Ilustração de uma pessoa se exercitando',
    },
    {
        id: 'selfcare',
        title: 'Faça uma pausa para respirar',
        xp: 30,
        illustration: readingDoodle,
        alt: 'Ilustração de uma pessoa lendo',
    },
];

export default function HomeMissionSummary() {
    return (
        <section className="home-mission-summary">
            <div className="home-section-heading">
                <h2>Missões de hoje</h2>
            </div>

            <div className="home-mission-summary-list">
                {missions.map((mission) => (
                    <article className="home-mission-summary-card" key={mission.id}>
                        <img
                            className="home-mission-summary-image"
                            src={mission.illustration}
                            alt={mission.alt}
                        />

                        <div className="home-mission-summary-content">
                            <strong>{mission.title}</strong>
                            <span>+{mission.xp} XP</span>
                        </div>
                    </article>
                ))}
            </div>

            <Link to={paths.dailyMissions} className="home-mission-summary-link">
                Ver todas as missões
            </Link>
        </section>
    );
}
