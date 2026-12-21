import { createContext } from 'react';

export type ToastType = 'success' | 'error' | 'warning' | 'info';

export interface ToastOptions {
    title?: string;
    message: string;
    type?: ToastType;
    duration?: number;
}

export interface ToastData extends ToastOptions {
    id: number;
    type: ToastType;
}

export interface ToastContextData {
    showToast: (options: ToastOptions) => void;
    success: (message: string, title?: string) => void;
    error: (message: string, title?: string) => void;
    warning: (message: string, title?: string) => void;
    info: (message: string, title?: string) => void;
    dismiss: (id: number) => void;
}

export const ToastContext = createContext<ToastContextData | undefined>(undefined);
