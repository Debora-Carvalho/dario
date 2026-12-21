import { Link } from 'react-router-dom';
import { FiArrowRight } from 'react-icons/fi';

import paths from '../../../../routes/paths';
import darioWelcome from '../../../../assets/img/icon-dario-welcome.png';

export default function WelcomeHero() {
    return (
        <section className="welcome-hero">
            <div className="welcome-hero-content">
                <span className="welcome-eyebrow">UM NOVO JEITO DE CUIDAR DE VOCÊ</span>

                <h1>
                    Sua vida saudável
                    <br />
                    cresce <span>aqui.</span>
                </h1>

                <p>
                    Pequenos passos, hábitos melhores e uma rotina mais saudável. O DARIO transforma
                    seu autocuidado em uma jornada leve, divertida e cheia de conquistas.
                </p>

                <div className="welcome-hero-actions">
                    <Link to={paths.register} className="welcome-button welcome-button-primary">
                        Cadastre-se
                        <FiArrowRight aria-hidden="true" />
                    </Link>

                    <Link to={paths.login} className="welcome-button welcome-button-outline">
                        Entrar com sua conta
                        <FiArrowRight aria-hidden="true" />
                    </Link>
                </div>

                <div className="welcome-hero-note">
                    <span className="welcome-hero-note-dot" />
                    Seu bem-estar começa com um pequeno passo.
                </div>
            </div>

            <div className="welcome-hero-illustration">
                <div className="welcome-hero-orbit welcome-hero-orbit-one" />
                <div className="welcome-hero-orbit welcome-hero-orbit-two" />

                <img src={darioWelcome} alt="Mascote DARIO dando boas-vindas" />

                <span className="welcome-floating-label">Vamos nessa?</span>
            </div>

            <div className="welcome-scroll-indicator">
                <span />
                Descubra o DARIO
            </div>
        </section>
    );
}
