import { FiTrendingUp, FiAward, FiSmile, FiCalendar, FiHeart, FiUsers } from 'react-icons/fi';

const benefits = [
    {
        title: 'Evolua no seu ritmo',
        description: 'Acompanhe seu progresso sem comparações e respeitando seus limites.',
        icon: FiTrendingUp,
    },
    {
        title: 'Celebre conquistas',
        description: 'Ganhe XP, desbloqueie conquistas e reconheça cada passo da sua evolução.',
        icon: FiAward,
    },
    {
        title: 'Cuide do seu bem-estar',
        description: 'Encontre atividades que incentivam o equilíbrio entre corpo e mente.',
        icon: FiHeart,
    },
    {
        title: 'Crie uma rotina',
        description: 'Transforme atitudes simples em hábitos que fazem parte do seu dia.',
        icon: FiCalendar,
    },
    {
        title: 'Aprenda brincando',
        description: 'Descubra informações sobre saúde de um jeito leve e interativo.',
        icon: FiSmile,
    },
    {
        title: 'Faça parte da mudança',
        description:
            'Tenha mais autonomia para cuidar de você e participar de uma comunidade saudável.',
        icon: FiUsers,
    },
];

export default function WelcomeBenefits() {
    return (
        <section className="welcome-benefits">
            <div className="section-container">
                <div className="welcome-section-heading">
                    <span className="welcome-section-tag">PEQUENOS PASSOS, GRANDES MUDANÇAS</span>

                    <h2>
                        Mais saúde, mais equilíbrio, <span>mais você.</span>
                    </h2>

                    <p>
                        Incluir o DARIO na sua rotina é abrir espaço para escolhas mais conscientes
                        e conquistas diárias.
                    </p>
                </div>

                <div className="welcome-benefits-grid">
                    {benefits.map((benefit, index) => {
                        const BenefitIcon = benefit.icon;

                        return (
                            <article
                                className="welcome-benefit-card"
                                key={benefit.title}
                                style={{ animationDelay: `${index * 90}ms` }}
                            >
                                <div className="welcome-benefit-icon">
                                    <BenefitIcon aria-hidden="true" />
                                </div>

                                <h3>{benefit.title}</h3>

                                <p>{benefit.description}</p>
                            </article>
                        );
                    })}
                </div>
            </div>
        </section>
    );
}
