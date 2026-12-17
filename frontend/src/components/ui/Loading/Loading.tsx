import './Loading.css';

interface LoadingProps {
    message?: string;
    size?: 'small' | 'medium' | 'large';
}

export default function Loading({ message = 'Carregando...', size = 'medium' }: LoadingProps) {
    return (
        <div className={`loading-container loading-${size}`} role="status" aria-live="polite">
            <span className="loading-spinner" aria-hidden="true" />

            {message && <span className="loading-message">{message}</span>}
        </div>
    );
}
