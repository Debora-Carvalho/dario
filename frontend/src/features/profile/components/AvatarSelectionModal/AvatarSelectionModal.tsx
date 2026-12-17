import { useEffect, useRef, useState } from 'react';
import { FiCheck, FiX } from 'react-icons/fi';

import Button from '../../../../components/ui/Button/Button';

import './AvatarSelectionModal.css';

export interface AvatarOption {
    id: string;
    src: string;
}

interface AvatarSelectionModalProps {
    avatars: AvatarOption[];
    currentAvatar: string;
    onClose: () => void;
    onSave: (avatar: string) => void;
}

export default function AvatarSelectionModal({
    avatars,
    currentAvatar,
    onClose,
    onSave,
}: AvatarSelectionModalProps) {
    const [selectedAvatar, setSelectedAvatar] = useState(currentAvatar);
    const modalRef = useRef<HTMLDivElement>(null);

    useEffect(() => {
        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') {
                onClose();
            }
        }

        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [onClose]);

    function handleSave() {
        onSave(selectedAvatar);
        onClose();
    }

    return (
        <div
            className="avatar-modal-overlay"
            onMouseDown={(event) => {
                if (event.target === event.currentTarget) {
                    onClose();
                }
            }}
        >
            <div
                ref={modalRef}
                className="avatar-modal"
                role="dialog"
                aria-modal="true"
                aria-labelledby="avatar-modal-title"
            >
                <div className="avatar-modal-header">
                    <div>
                        <h2 id="avatar-modal-title">Escolha seu avatar</h2>
                        <p>Selecione a imagem que deseja usar no seu perfil.</p>
                    </div>

                    <button
                        type="button"
                        className="avatar-modal-close"
                        onClick={onClose}
                        aria-label="Fechar seleção de avatar"
                    >
                        <FiX />
                    </button>
                </div>

                <div className="avatar-modal-grid">
                    {avatars.map((avatar) => {
                        const isSelected = selectedAvatar === avatar.src;

                        return (
                            <button
                                key={avatar.id}
                                type="button"
                                className={`avatar-option ${isSelected ? 'selected' : ''}`}
                                onClick={() => setSelectedAvatar(avatar.src)}
                                aria-label={`Selecionar ${avatar.id}`}
                                aria-pressed={isSelected}
                            >
                                <img src={avatar.src} alt="" />
                            </button>
                        );
                    })}
                </div>

                <div className="avatar-modal-footer">
                    <Button type="button" variant="outline" onClick={onClose}>
                        Cancelar
                    </Button>

                    <Button
                        type="button"
                        variant="primary"
                        icon={<FiCheck />}
                        onClick={handleSave}
                        disabled={!selectedAvatar}
                    >
                        Salvar
                    </Button>
                </div>
            </div>
        </div>
    );
}
