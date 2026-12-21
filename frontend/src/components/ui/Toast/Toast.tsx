import { FiCheckCircle, FiAlertCircle, FiAlertTriangle, FiInfo, FiX } from 'react-icons/fi';

import type { ToastData } from '../../../contexts/ToastContext';

import './Toast.css';

interface ToastProps {
    toast: ToastData;
    onClose: (id: number) => void;
}

const toastIcons = {
    success: FiCheckCircle,
    error: FiAlertCircle,
    warning: FiAlertTriangle,
    info: FiInfo,
};

export default function Toast({ toast, onClose }: ToastProps) {
    const Icon = toastIcons[toast.type];

    return (
        <div
            className={`toast toast--${toast.type}`}
            role={toast.type === 'error' ? 'alert' : 'status'}
            aria-live={toast.type === 'error' ? 'assertive' : 'polite'}
        >
            <div className="toast-icon">
                <Icon aria-hidden="true" />
            </div>

            <div className="toast-content">
                {toast.title && <strong className="toast-title">{toast.title}</strong>}

                <p className="toast-message">{toast.message}</p>
            </div>

            <button
                type="button"
                className="toast-close"
                aria-label="Fechar notificação"
                onClick={() => onClose(toast.id)}
            >
                <FiX aria-hidden="true" />
            </button>
        </div>
    );
}
