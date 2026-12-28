import {
    FiActivity,
    FiDroplet,
    FiHeart,
    FiMapPin,
    FiTarget,
    FiBookOpen,
    FiCalendar,
    FiWind,
} from 'react-icons/fi';

import missoesDiarias from '../../../../assets/illustrations/light/SprintingDoodle.svg';
import atividadeFisica from '../../../../assets/illustrations/light/DogJumpDoodle.svg';
import hidratacao from '../../../../assets/illustrations/light/CoffeeDoddle.svg';
import meditacao from '../../../../assets/illustrations/light/MeditatingDoodle.svg';
import autocuidado from '../../../../assets/illustrations/light/LovingDoodle.svg';
import mapa from '../../../../assets/illustrations/light/PlantDoodle.svg';
import eventos from '../../../../assets/illustrations/light/SitReadingDoodle.svg';
import chat from '../../../../assets/illustrations/light/LayingDoodle.svg';

const features = [
    {
        title: 'Missões diárias',
        description:
            'Transforme pequenas atitudes em desafios divertidos e conquiste pontos ao longo do caminho.',
        icon: FiTarget,
        img: missoesDiarias,
    },
    {
        title: 'Atividade física',
        description:
            'Registre seus movimentos e acompanhe sua evolução, respeitando seu próprio ritmo.',
        icon: FiActivity,
        img: atividadeFisica,
    },
    {
        title: 'Hidratação',
        description:
            'Acompanhe seu consumo de água e desenvolva um hábito essencial para sua saúde.',
        icon: FiDroplet,
        img: hidratacao,
    },
    {
        title: 'Meditação',
        description:
            'Reserve um momento para respirar, desacelerar e cuidar também da sua saúde mental.',
        icon: FiWind,
        img: meditacao,
    },
    {
        title: 'Autocuidado',
        description: 'Valorize os pequenos momentos dedicados a você e ao seu bem-estar.',
        icon: FiHeart,
        img: autocuidado,
    },
    {
        title: 'Mapa de saúde',
        description:
            'Encontre serviços e pontos de interesse relacionados à saúde próximos de você.',
        icon: FiMapPin,
        img: mapa,
    },
    {
        title: 'Eventos e campanhas',
        description: 'Fique por dentro de ações, campanhas e iniciativas de saúde pública.',
        icon: FiCalendar,
        img: eventos,
    },
    {
        title: 'DARIO Responde',
        description: 'Aprenda sobre saúde e prevenção com conteúdos educativos e interativos.',
        icon: FiBookOpen,
        img: chat,
    },
];

export default function WelcomeFeatures() {
    return (
        <section className="welcome-features section-container">
            <div className="welcome-section-heading">
                <span className="welcome-section-tag">UMA JORNADA CHEIA DE POSSIBILIDADES</span>

                <h2>
                    O DARIO pode <span>te ajudar</span>
                </h2>

                <p>
                    Tudo o que você precisa para construir uma rotina mais saudável, em um só lugar.
                </p>
            </div>

            <div className="welcome-features-grid">
                {features.map((feature, index) => {
                    const FeatureIcon = feature.icon;

                    return (
                        <article
                            className="welcome-feature-card"
                            key={feature.title}
                            style={{ animationDelay: `${index * 70}ms` }}
                        >
                            <div className="welcome-feature-illustration">
                                <img src={feature.img} alt="" />
                            </div>
                            <div className="welcome-feature-icon">
                                <FeatureIcon aria-hidden="true" />
                            </div>

                            <h3>{feature.title}</h3>

                            <p>{feature.description}</p>
                        </article>
                    );
                })}
            </div>
        </section>
    );
}
