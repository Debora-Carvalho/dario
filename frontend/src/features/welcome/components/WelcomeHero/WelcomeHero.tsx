import { Link } from 'react-router-dom';
import { FiArrowRight } from 'react-icons/fi';
import { motion } from 'framer-motion';

import paths from '../../../../routes/paths';
import darioWelcome from '../../../../assets/img/icon-dario-welcome.png';

import './WelcomeHero.css';

export default function WelcomeHero() {
    return (
        <section className="welcome-hero" id="inicio">
            <motion.div
                className="welcome-hero-content"
                initial={{ opacity: 0, x: -45 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ duration: 0.8, ease: 'easeOut' }}
            >
                <h1>
                    Sua vida saudável
                    <br />
                    começa <span>aqui.</span>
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
            </motion.div>

            <motion.div
                className="welcome-hero-mascot"
                initial={{ opacity: 0, x: 70, scale: 0.92 }}
                animate={{ opacity: 1, x: 0, scale: 1 }}
                transition={{
                    duration: 1,
                    delay: 0.2,
                    ease: 'easeOut',
                }}
                aria-hidden="true"
            >
                <img src={darioWelcome} alt="" />
            </motion.div>
        </section>
    );
}
