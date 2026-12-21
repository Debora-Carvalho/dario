import WelcomeHeader from '../../components/WelcomeHeader/WelcomeHeader';
import WelcomeHero from '../../components/WelcomeHero/WelcomeHero';
import WelcomeAssistant from '../../components/WelcomeAssistant/WelcomeAssistant';
import WelcomeFeatures from '../../components/WelcomeFeatures/WelcomeFeatures';
import WelcomeBenefits from '../../components/WelcomeBenefits/WelcomeBenefits';
import WelcomeFinalCta from '../../components/WelcomeFinalCta/WelcomeFinalCta';

import Footer from '../../../../components/layout/Footer/Footer';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import './WelcomePage.css';

export default function WelcomePage() {
    useDocumentTitle('Bem-vindo');

    return (
        <main className="welcome-page">
            <div className="welcome-dark-area">
                <WelcomeHeader />
                <WelcomeHero />
            </div>

            <section className="welcome-intro section-container">
                <span className="welcome-section-tag">CONHEÇA O DARIO</span>

                <h2>
                    Cuidar de você pode ser uma jornada <span>divertida.</span>
                </h2>

                <p>
                    O DARIO é uma plataforma que utiliza a gamificação para incentivar hábitos
                    saudáveis. Por meio de missões, desafios, conteúdos educativos e acompanhamento
                    do progresso, você transforma o autocuidado em uma experiência mais leve,
                    motivadora e cheia de descobertas.
                </p>

                <div className="welcome-intro-highlight">
                    <span>01</span>
                    <p>
                        Cada pequena atitude importa. Aqui, seu esforço se transforma em progresso,
                        XP e novas conquistas.
                    </p>
                </div>
            </section>

            <WelcomeAssistant />
            <WelcomeFeatures />
            <WelcomeBenefits />
            <WelcomeFinalCta />

            <Footer />
        </main>
    );
}
