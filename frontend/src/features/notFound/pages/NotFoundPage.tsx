import { Link } from 'react-router-dom';
import { FiHome } from 'react-icons/fi';

import useDocumentTitle from '../../../hooks/useDocumentTitle';
import { useTheme } from '../../../hooks/useTheme';
import paths from '../../../routes/paths';

import MessyDoodleLight from '../../../assets/illustrations/light/MessyDoodle.svg';
import MessyDoodleDark from '../../../assets/illustrations/dark/MessyDoodle.svg';

import './NotFoundPage.css';

export default function NotFoundPage() {
    useDocumentTitle('Página não encontrada');

    const { theme } = useTheme();

    const illustration = theme === 'light' ? MessyDoodleLight : MessyDoodleDark;

    return (
        <main className="not-found-page">
            <section className="not-found-content">
                <div className="not-found-illustration">
                    <img
                        src={illustration}
                        alt="Ilustração representando uma página não encontrada"
                    />
                </div>

                <div className="not-found-text">
                    <span className="not-found-code">ERRO 404</span>

                    <h1>Ops! Por aqui não encontramos nada.</h1>

                    <p>
                        Parece que esta página se perdeu pelo caminho. Mas não se preocupe, você
                        pode voltar ao início e continuar sua jornada de autocuidado.
                    </p>

                    <Link to={paths.home} className="not-found-button">
                        <FiHome aria-hidden="true" />
                        <span>Voltar para o início</span>
                    </Link>
                </div>
            </section>
        </main>
    );
}
