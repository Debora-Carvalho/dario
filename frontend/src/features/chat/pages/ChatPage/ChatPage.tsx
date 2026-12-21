import { useEffect, useRef } from 'react';
import {
    FiArrowLeft,
    FiCheckCircle,
    FiChevronRight,
    FiExternalLink,
    FiRefreshCw,
} from 'react-icons/fi';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';

import darioIcon from '../../../../assets/img/dario-icon.png';

import useEducationalChat from '../../../../hooks/useEducationalChat';

import ContentSelector from '../../components/ContentSelector/ContentSelector';
import ChatMessage from '../../components/ChatMessage/ChatMessage';
import ChatOptions from '../../components/ChatOptions/ChatOptions';

import './ChatPage.css';

export default function ChatPage() {
    useDocumentTitle('DARIO Responde');

    const chat = useEducationalChat();
    const messagesEndRef = useRef<HTMLDivElement | null>(null);

    useEffect(() => {
        messagesEndRef.current?.scrollIntoView({
            behavior: 'smooth',
            block: 'end',
        });
    }, [chat.mensagens, chat.processando, chat.proximaSessao]);

    const voltar = () => {
        chat.voltarParaConteudos();
    };

    return (
        <section className="dario-chat-page">
            <div className="dario-chat-container">
                <header className="dario-chat-header">
                    <div className="dario-chat-header-identity">
                        <div className="dario-chat-avatar">
                            <img src={darioIcon} alt="DARIO" />
                        </div>

                        <div className="dario-chat-header-info">
                            <h1>DARIO Responde</h1>

                            <span>
                                <span className="dario-chat-status-dot" />
                                Seu companheiro de saúde
                            </span>
                        </div>
                    </div>

                    {chat.sessao && (
                        <button
                            type="button"
                            className="dario-chat-back"
                            onClick={voltar}
                            disabled={chat.processando}
                        >
                            <FiArrowLeft aria-hidden="true" />
                            <span>Conteúdos</span>
                        </button>
                    )}
                </header>

                {!chat.sessao ? (
                    <div className="dario-chat-selection">
                        {chat.loading ? (
                            <div className="dario-chat-loading">
                                <span className="dario-chat-spinner" />
                                <p>Carregando conteúdos educativos...</p>
                            </div>
                        ) : chat.erro ? (
                            <div className="dario-chat-error">
                                <p>Não foi possível carregar os conteúdos.</p>

                                <button type="button" onClick={chat.carregarConteudos}>
                                    <FiRefreshCw aria-hidden="true" />
                                    Tentar novamente
                                </button>
                            </div>
                        ) : (
                            <ContentSelector
                                tipoSelecionado={chat.tipoSelecionado}
                                onSelectType={chat.setTipoSelecionado}
                                conteudos={chat.conteudosFiltrados}
                                onSelectContent={chat.iniciarSessao}
                                iniciando={chat.iniciando}
                            />
                        )}

                        {chat.iniciando && (
                            <div className="dario-chat-starting">
                                <span className="dario-chat-spinner" />
                                Iniciando sua conversa...
                            </div>
                        )}
                    </div>
                ) : (
                    <div className="dario-chat-conversation">
                        <div className="dario-chat-topic">
                            <span>CONVERSA EDUCATIVA</span>
                            <strong>{chat.conteudoSelecionado?.titulo}</strong>
                        </div>

                        <div className="dario-chat-messages">
                            <div className="dario-chat-welcome-message">
                                <span>Olá! Eu sou o DARIO.</span>
                                <p>
                                    Vamos aprender juntos? Acompanhe as mensagens e escolha as
                                    alternativas para continuar.
                                </p>
                            </div>

                            {chat.mensagens.map((mensagem) => (
                                <ChatMessage key={mensagem.id} mensagem={mensagem} />
                            ))}

                            {chat.processando && (
                                <div className="dario-chat-typing">
                                    <span />
                                    <span />
                                    <span />
                                </div>
                            )}

                            {chat.podeResponder && chat.sessao && (
                                <ChatOptions
                                    opcoes={chat.sessao.opcoes}
                                    onSelect={chat.responder}
                                    disabled={chat.processando}
                                />
                            )}

                            {chat.podeAvancar && (
                                <div className="dario-chat-action">
                                    <button
                                        type="button"
                                        onClick={chat.avancar}
                                        disabled={chat.processando}
                                    >
                                        Continuar
                                        <FiChevronRight aria-hidden="true" />
                                    </button>
                                </div>
                            )}

                            {chat.podeContinuar && (
                                <div className="dario-chat-action">
                                    <button
                                        type="button"
                                        onClick={chat.continuar}
                                        disabled={chat.processando}
                                    >
                                        Continuar
                                        <FiChevronRight aria-hidden="true" />
                                    </button>
                                </div>
                            )}

                            {chat.concluida && (
                                <div className="dario-chat-completion">
                                    <div className="dario-chat-completion-icon">
                                        <FiCheckCircle aria-hidden="true" />
                                    </div>

                                    <h2>Parabéns! Você concluiu a sessão.</h2>

                                    <p>
                                        Você terminou este conteúdo educativo e ampliou seus
                                        conhecimentos sobre saúde.
                                    </p>

                                    {chat.sessao.xpConcedido && (
                                        <div className="dario-chat-xp">
                                            <strong>+25 XP</strong>
                                            <span>Experiência conquistada</span>
                                        </div>
                                    )}

                                    <button
                                        type="button"
                                        className="dario-chat-finish-button"
                                        onClick={voltar}
                                    >
                                        Escolher outro conteúdo
                                        <FiChevronRight aria-hidden="true" />
                                    </button>
                                </div>
                            )}

                            <div ref={messagesEndRef} />
                        </div>

                        {chat.conteudoSelecionado?.fonte && (
                            <footer className="dario-chat-source">
                                <span>Fonte: {chat.conteudoSelecionado.fonte}</span>

                                {chat.conteudoSelecionado.urlFonte && (
                                    <a
                                        href={chat.conteudoSelecionado.urlFonte}
                                        target="_blank"
                                        rel="noopener noreferrer"
                                        aria-label="Consultar fonte do conteúdo"
                                    >
                                        Consultar
                                        <FiExternalLink aria-hidden="true" />
                                    </a>
                                )}
                            </footer>
                        )}
                    </div>
                )}
            </div>
        </section>
    );
}
