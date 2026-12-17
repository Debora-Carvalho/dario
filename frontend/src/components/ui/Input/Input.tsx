import type { InputHTMLAttributes, ReactNode } from 'react';
import './Input.css';

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
    label: string;
    icon?: ReactNode;
    error?: string;
    rightElement?: ReactNode;
}

export default function Input({
    label,
    icon,
    error,
    rightElement,
    id,
    className = '',
    ...props
}: InputProps) {
    const inputId = id ?? props.name ?? label.toLowerCase().replace(/\s+/g, '-');
    const errorId = `${inputId}-error`;

    return (
        <div className="input-group">
            <label className="input-label" htmlFor={inputId}>
                {label}
            </label>

            <div className={`input-wrapper ${error ? 'input-wrapper--error' : ''}`}>
                {icon && <span className="input-icon">{icon}</span>}

                <input
                    id={inputId}
                    className={`input-field ${className}`}
                    aria-invalid={Boolean(error)}
                    aria-describedby={error ? errorId : undefined}
                    {...props}
                />
                {rightElement && <span className="input-action">{rightElement}</span>}
            </div>

            {error && (
                <span className="input-error" id={errorId} role="alert">
                    {error}
                </span>
            )}
        </div>
    );
}
