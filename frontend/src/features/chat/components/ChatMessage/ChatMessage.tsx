import { FiCheckCircle, FiXCircle } from 'react-icons/fi';

import type { MensagemChat } from '../../../../types/chat.types';

import './ChatMessage.css';

interface ChatMessageProps {
    mensagem: MensagemChat;
}

export default function ChatMessage({ mensagem }: ChatMessageProps) {
    if (mensagem.tipo === 'USUARIO') {
        return (
            <div className="chat-message chat-message-user">
                <div className="chat-message-bubble">
                    <p>{mensagem.texto}</p>
                </div>
            </div>
        );
    }

    if (mensagem.tipo === 'FEEDBACK') {
        return (
            <div className="chat-message chat-message-feedback">
                <div
                    className={`chat-feedback-bubble ${
                        mensagem.correta ? 'is-correct' : 'is-incorrect'
                    }`}
                >
                    <div className="chat-feedback-title">
                        {mensagem.correta ? (
                            <FiCheckCircle aria-hidden="true" />
                        ) : (
                            <FiXCircle aria-hidden="true" />
                        )}

                        <strong>{mensagem.correta ? 'Muito bem!' : 'Vamos aprender!'}</strong>
                    </div>

                    <p>{mensagem.texto}</p>
                </div>
            </div>
        );
    }

    return (
        <div className="chat-message chat-message-dario">
            <div className="chat-message-bubble">
                <p>{mensagem.texto}</p>
            </div>
        </div>
    );
}
