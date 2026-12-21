import { useEffect } from 'react';
import { FiAlertTriangle, FiX } from 'react-icons/fi';

import './ConfirmPopup.css';

interface ConfirmPopupProps {
    aberto: boolean;
    titulo: string;
    mensagem: string;
    textoCancelar?: string;
    textoConfirmar?: string;
    onCancelar: () => void;
    onConfirmar: () => void;
    loading?: boolean;
    variant?: 'default' | 'danger';
}

export default function ConfirmPopup({
    aberto,
    titulo,
    mensagem,
    textoCancelar = 'Cancelar',
    textoConfirmar = 'Confirmar',
    onCancelar,
    onConfirmar,
    loading = false,
    variant = 'default',
}: ConfirmPopupProps) {
    useEffect(() => {
        if (!aberto || loading) return;

        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') {
                onCancelar();
            }
        }

        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [aberto, loading, onCancelar]);

    if (!aberto) return null;

    return (
        <div
            className="confirm-popup-overlay"
            onMouseDown={(event) => {
                if (event.target === event.currentTarget && !loading) {
                    onCancelar();
                }
            }}
        >
            <section
                className={`confirm-popup confirm-popup--${variant}`}
                role="alertdialog"
                aria-modal="true"
                aria-labelledby="confirm-popup-title"
                aria-describedby="confirm-popup-message"
            >
                <button
                    type="button"
                    className="confirm-popup-close"
                    onClick={onCancelar}
                    disabled={loading}
                    aria-label="Fechar popup"
                >
                    <FiX aria-hidden="true" />
                </button>

                <div className="confirm-popup-icon">
                    <FiAlertTriangle aria-hidden="true" />
                </div>

                <div className="confirm-popup-content">
                    <h2 id="confirm-popup-title">{titulo}</h2>
                    <p id="confirm-popup-message">{mensagem}</p>
                </div>

                <div className="confirm-popup-actions">
                    <button
                        type="button"
                        className="confirm-popup-button confirm-popup-button--cancel"
                        onClick={onCancelar}
                        disabled={loading}
                    >
                        {textoCancelar}
                    </button>

                    <button
                        type="button"
                        className="confirm-popup-button confirm-popup-button--confirm"
                        onClick={onConfirmar}
                        disabled={loading}
                    >
                        {loading ? 'Processando...' : textoConfirmar}
                    </button>
                </div>
            </section>
        </div>
    );
}
