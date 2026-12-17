import './MissionsPage.css';

import sprintingDoodle from '../../../../assets/illustrations/light/SprintingDoodle.svg';
import doogieDoodle from '../../../../assets/illustrations/light/DoogieDoodle.svg';
import meditatingDoodle from '../../../../assets/illustrations/light/MeditatingDoodle.svg';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import MissionCategoryCard from '../../components/MissionCategoryCard/MissionCategoryCard';
import paths from '../../../../routes/paths';

const missionCategories = [
    {
        id: 'daily',
        title: 'Missões do dia',
        description: 'Pequenas atitudes e desafios para cuidar da sua saúde todos os dias.',
        image: sprintingDoodle,
        imageAlt: 'Ilustração de uma pessoa correndo',
        action: 'Descubra suas missões',
        to: paths.dailyMissions,
    },
    {
        id: 'exercise',
        title: 'Exercícios em casa',
        description: 'Movimente seu corpo com atividades simples que você pode fazer em casa.',
        image: doogieDoodle,
        imageAlt: 'Ilustração de uma pessoa e um cachorro',
        action: 'Vamos nos movimentar',
        to: paths.homeExercises,
    },
    {
        id: 'meditation',
        title: 'Meditação guiada',
        description: 'Reserve um momento para respirar, relaxar e cuidar da sua mente.',
        image: meditatingDoodle,
        imageAlt: 'Ilustração de uma pessoa meditando',
        action: 'Encontre seu momento',
        to: paths.meditation,
    },
];

export default function MissionsPage() {
    useDocumentTitle('Missões');

    return (
        <section className="missions-page">
            <header className="missions-header">
                <h1>
                    Vamos cuidar de <span>você?</span>
                </h1>

                <p>
                    Escolha uma atividade e dê mais um passo em direção a uma vida saudável. Cada
                    pequena atitude conta!
                </p>
            </header>

            <div className="missions-grid">
                {missionCategories.map((category) => (
                    <MissionCategoryCard key={category.id} {...category} />
                ))}
            </div>
        </section>
    );
}
