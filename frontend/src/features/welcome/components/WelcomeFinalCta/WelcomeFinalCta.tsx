import { Link } from 'react-router-dom';
import { FiArrowRight } from 'react-icons/fi';

import paths from '../../../../routes/paths';

export default function WelcomeFinalCta() {
    return (
        <section className="welcome-final-cta">
            <div className="welcome-final-cta-content">
                <span>SEU PRÓXIMO PASSO COMEÇA AGORA</span>

                <h2>
                    Não precisa mudar tudo hoje.
                    <br />
                    <strong>Comece por você.</strong>
                </h2>

                <p>
                    Uma vida mais saudável é construída todos os dias. O DARIO está aqui para
                    acompanhar você nessa jornada de autocuidado e mudança de hábitos. Crie uma
                    conta, é rápido!
                </p>

                <div className="welcome-final-actions">
                    <Link to={paths.register} className="welcome-button welcome-button-primary">
                        Quero começar
                        <FiArrowRight aria-hidden="true" />
                    </Link>

                    <Link to={paths.login} className="welcome-button welcome-button-outline">
                        Já tenho uma conta
                        <FiArrowRight aria-hidden="true" />
                    </Link>
                </div>
            </div>
        </section>
    );
}
