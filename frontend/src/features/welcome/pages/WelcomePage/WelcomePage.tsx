import { motion } from 'framer-motion';

import WelcomeHeader from '../../components/WelcomeHeader/WelcomeHeader';
import WelcomeHero from '../../components/WelcomeHero/WelcomeHero';
import WelcomeAssistant from '../../components/WelcomeAssistant/WelcomeAssistant';
import WelcomeFeatures from '../../components/WelcomeFeatures/WelcomeFeatures';
import WelcomeBenefits from '../../components/WelcomeBenefits/WelcomeBenefits';
import WelcomeFinalCta from '../../components/WelcomeFinalCta/WelcomeFinalCta';
import WelcomeFooter from '../../components/WelcomeFooter/WelcomeFooter';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import './WelcomePage.css';

const sectionAnimation = {
    initial: { opacity: 0, y: 35 },
    whileInView: { opacity: 1, y: 0 },
    viewport: { once: true, amount: 0.15 },
    transition: { duration: 0.7, ease: 'easeOut' as const },
};

export default function WelcomePage() {
    useDocumentTitle('Comece aqui');

    return (
        <main className="welcome-page">
            <div className="welcome-dark-area">
                <WelcomeHeader />
                <WelcomeHero />
            </div>

            <motion.section
                className="welcome-intro section-container"
                {...sectionAnimation}
                id="sobre"
            >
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
            </motion.section>

            <motion.div {...sectionAnimation}>
                <WelcomeAssistant />
            </motion.div>

            <motion.div {...sectionAnimation}>
                <WelcomeFeatures />
            </motion.div>

            <motion.div {...sectionAnimation}>
                <WelcomeBenefits />
            </motion.div>

            <motion.div {...sectionAnimation}>
                <WelcomeFinalCta />
            </motion.div>

            <motion.div
                initial={{ opacity: 0 }}
                whileInView={{ opacity: 1 }}
                viewport={{ once: true }}
                transition={{ duration: 0.8 }}
            >
                <WelcomeFooter />
            </motion.div>
        </main>
    );
}
