import { FiCheckCircle, FiClock, FiCircle } from 'react-icons/fi';

import statusComplete from '../../../../assets/img/dario-status-complete.png';
import statusPartial from '../../../../assets/img/dario-status-partial.png';
import statusNone from '../../../../assets/img/dario-status-none.png';
import iconChat from '../../../../assets/img/icon-dario-chat.png';

import './WelcomeAssistant.css';

const statuses = [
    {
        title: 'Concluído',
        description: 'Você realizou a atividade! Cada conquista conta e merece ser celebrada.',
        image: statusComplete,
        className: 'complete',
        icon: FiCheckCircle,
        label: 'Muito bem!',
    },
    {
        title: 'Em andamento',
        description: 'Você já começou. Continue no seu ritmo e avance um passo de cada vez.',
        image: statusPartial,
        className: 'partial',
        icon: FiClock,
        label: 'Continue assim!',
    },
    {
        title: 'Pendente',
        description:
            'Ainda não chegou a hora de concluir? Tudo bem! Você pode começar quando quiser.',
        image: statusNone,
        className: 'pending',
        icon: FiCircle,
        label: 'No seu tempo',
    },
];

export default function WelcomeAssistant() {
    return (
        <section className="welcome-assistant section-container">
            <div className="welcome-section-heading">
                <span className="welcome-section-tag">SEU COMPANHEIRO DE JORNADA</span>

                <h2>
                    Um assistente muito <span>simpático</span>
                </h2>

                <p>
                    Conheça o DARIO! Ele acompanha você durante sua jornada, ajuda a encontrar
                    funcionalidades e está sempre por perto no chat para te ensinar coisas novas.
                </p>
            </div>

            <div className="welcome-assistant-intro">
                <div className="welcome-assistant-icon">
                    <img src={iconChat} alt="Ícone de chat" />
                </div>

                <div>
                    <h3>Um parceiro para sua rotina</h3>
                    <p>
                        O DARIO também funciona como um semáforo de saúde: com cores simples e
                        intuitivas, você acompanha o andamento das suas atividades e identifica o
                        que já concluiu, o que está em andamento e o que ainda está esperando por
                        você.
                    </p>
                </div>
            </div>

            <div className="welcome-status-grid">
                {statuses.map((status, index) => {
                    const StatusIcon = status.icon;

                    return (
                        <article
                            className={`welcome-status-card welcome-status-${status.className}`}
                            key={status.title}
                            style={{ animationDelay: `${index * 120}ms` }}
                        >
                            <div className="welcome-status-image">
                                <img src={status.image} alt="" />
                            </div>

                            <div className="welcome-status-content">
                                <span className="welcome-status-label">
                                    <StatusIcon aria-hidden="true" />
                                    {status.label}
                                </span>

                                <h3>{status.title}</h3>

                                <p>{status.description}</p>
                            </div>
                        </article>
                    );
                })}
            </div>
        </section>
    );
}
