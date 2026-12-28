import { useEffect, useState } from 'react';
import { FiHeart, FiX } from 'react-icons/fi';

import { feelings } from './feelings';
import type { Feeling } from './feelings';

import './FeelingModal.css';

interface FeelingModalProps {
    selectedFeeling: Feeling | null;
    onClose: () => void;
    onConfirm: (feeling: Feeling) => Promise<void>;
}

export default function FeelingModal({ selectedFeeling, onClose, onConfirm }: FeelingModalProps) {
    const [draftFeeling, setDraftFeeling] = useState<Feeling | null>(selectedFeeling);
    const [saving, setSaving] = useState(false);

    useEffect(() => {
        const handleEscape = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                onClose();
            }
        };

        document.addEventListener('keydown', handleEscape);

        return () => {
            document.removeEventListener('keydown', handleEscape);
        };
    }, [onClose]);

    const confirmFeeling = async () => {
        if (!draftFeeling) return;

        try {
            setSaving(true);
            await onConfirm(draftFeeling);
            onClose();
        } catch {
            // O erro já é exibido pela página e o modal permanece aberto.
        } finally {
            setSaving(false);
        }
    };

    return (
        <div className="feeling-modal-overlay" onClick={onClose}>
            <div
                className="feeling-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="feeling-modal-title"
                onClick={(event) => event.stopPropagation()}
            >
                <button
                    type="button"
                    className="feeling-modal-close"
                    onClick={onClose}
                    aria-label="Fechar seleção de sentimentos"
                >
                    <FiX />
                </button>

                <div className="feeling-modal-header">
                    <span className="feeling-modal-decoration">
                        <FiHeart aria-hidden="true" />
                    </span>

                    <h2 id="feeling-modal-title">Nesse momento, como você está se sentindo?</h2>
                </div>

                <div className="feelings-grid">
                    {feelings.map((feeling) => {
                        const Icon = feeling.icon;
                        const isSelected = draftFeeling?.label === feeling.label;

                        return (
                            <button
                                type="button"
                                key={feeling.label}
                                className={`feeling-option ${isSelected ? 'selected' : ''}`}
                                onClick={() => setDraftFeeling(feeling)}
                                aria-pressed={isSelected}
                            >
                                <Icon aria-hidden="true" />
                                <span>{feeling.label}</span>
                            </button>
                        );
                    })}
                </div>

                <div className="feeling-modal-actions">
                    <button
                        type="button"
                        className="feeling-cancel-button"
                        onClick={onClose}
                        disabled={saving}
                    >
                        Cancelar
                    </button>

                    <button
                        type="button"
                        className="feeling-confirm-button"
                        onClick={confirmFeeling}
                        disabled={!draftFeeling || saving}
                    >
                        {saving ? 'Salvando...' : 'Confirmar'}
                    </button>
                </div>
            </div>
        </div>
    );
}
