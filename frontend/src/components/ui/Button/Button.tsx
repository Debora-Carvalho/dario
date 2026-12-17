import type { ButtonHTMLAttributes, ReactNode } from 'react';
import './Button.css';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
    children: ReactNode;
    variant?: 'primary' | 'secondary' | 'outline' | 'ghost';
    fullWidth?: boolean;
    icon?: ReactNode;
}

export default function Button({
    children,
    variant = 'primary',
    fullWidth = false,
    icon,
    className = '',
    type = 'button',
    ...props
}: ButtonProps) {
    return (
        <button
            type={type}
            className={`button button--${variant} ${fullWidth ? 'button--full' : ''} ${className}`}
            {...props}
        >
            {icon && <span className="button-icon">{icon}</span>}
            <span>{children}</span>
        </button>
    );
}
