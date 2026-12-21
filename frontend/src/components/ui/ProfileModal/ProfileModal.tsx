import { useEffect, useRef } from 'react';
import { FiEdit2, FiLogOut, FiUser, FiX } from 'react-icons/fi';

import useAuth from '../../../hooks/useAuth';
import useToast from '../../../hooks/useToast';
import avatarService from '../../../services/avatarService';

import './ProfileModal.css';

interface ProfileModalProps {
    onClose: () => void;
    onEditProfile: () => void;
    onLogout: () => void;
}

export default function ProfileModal({ onClose, onEditProfile, onLogout }: ProfileModalProps) {
    const modalRef = useRef<HTMLElement>(null);
    const { usuario } = useAuth();
    const { success } = useToast();

    const name = usuario?.nome ?? 'Usuário';
    const email = usuario?.email ?? '';
    const photo = avatarService.buscarAvatar(usuario?.avatarId);

    useEffect(() => {
        function handleOutsideClick(event: MouseEvent) {
            if (modalRef.current && !modalRef.current.contains(event.target as Node)) {
                onClose();
            }
        }

        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === 'Escape') {
                onClose();
            }
        }

        document.addEventListener('mousedown', handleOutsideClick);
        document.addEventListener('keydown', handleKeyDown);

        return () => {
            document.removeEventListener('mousedown', handleOutsideClick);
            document.removeEventListener('keydown', handleKeyDown);
        };
    }, [onClose]);

    function handleLogout() {
        success('Você saiu da sua conta com sucesso!', 'Logout realizado');
        onLogout();
    }

    return (
        <section
            ref={modalRef}
            className="profile-modal"
            role="dialog"
            aria-label="Menu do perfil"
            aria-modal="true"
        >
            <div className="profile-modal-header">
                <div className="profile-modal-user">
                    <div className="profile-modal-avatar">
                        {photo ? (
                            <img src={photo} alt={`Foto de perfil de ${name}`} />
                        ) : (
                            <FiUser aria-hidden="true" />
                        )}
                    </div>

                    <div className="profile-modal-user-info">
                        <h2>{name}</h2>
                        <p>{email}</p>
                    </div>
                </div>

                <button
                    type="button"
                    className="profile-modal-close"
                    onClick={onClose}
                    aria-label="Fechar menu"
                >
                    <FiX aria-hidden="true" />
                </button>
            </div>

            <div className="profile-modal-actions">
                <button type="button" className="profile-modal-action" onClick={onEditProfile}>
                    <FiEdit2 aria-hidden="true" />
                    <span>Editar perfil</span>
                </button>

                <button
                    type="button"
                    className="profile-modal-action logout"
                    onClick={handleLogout}
                >
                    <FiLogOut aria-hidden="true" />
                    <span>Sair da conta</span>
                </button>
            </div>
        </section>
    );
}
