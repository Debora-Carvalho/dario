import { FiArrowRight } from 'react-icons/fi';

import type { OpcaoEtapa } from '../../../../types/chat.types';

import './ChatOptions.css';

interface ChatOptionsProps {
    opcoes: OpcaoEtapa[];
    onSelect: (opcaoId: number) => void;
    disabled?: boolean;
}

export default function ChatOptions({ opcoes, onSelect, disabled = false }: ChatOptionsProps) {
    return (
        <div className="chat-options">
            <span className="chat-options-label">Escolha uma alternativa:</span>

            <div className="chat-options-list">
                {opcoes.map((opcao, index) => (
                    <button
                        key={opcao.id}
                        type="button"
                        className="chat-option-button"
                        disabled={disabled}
                        onClick={() => onSelect(opcao.id)}
                    >
                        <span className="chat-option-number">{index + 1}</span>

                        <span className="chat-option-text">{opcao.texto}</span>

                        <FiArrowRight className="chat-option-arrow" aria-hidden="true" />
                    </button>
                ))}
            </div>
        </div>
    );
}
