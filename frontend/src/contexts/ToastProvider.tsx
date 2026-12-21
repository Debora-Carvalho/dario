import { useCallback, useEffect, useRef, useState, type ReactNode } from 'react';

import Toast from '../components/ui/Toast/Toast';

import {
    ToastContext,
    type ToastContextData,
    type ToastData,
    type ToastOptions,
    type ToastType,
} from '../contexts/ToastContext';

interface ToastProviderProps {
    children: ReactNode;
}

export default function ToastProvider({ children }: ToastProviderProps) {
    const [toasts, setToasts] = useState<ToastData[]>([]);
    const nextId = useRef(0);
    const timers = useRef<Map<number, ReturnType<typeof setTimeout>>>(new Map());

    const dismiss = useCallback((id: number) => {
        const timer = timers.current.get(id);

        if (timer) {
            clearTimeout(timer);
            timers.current.delete(id);
        }

        setToasts((previous) => previous.filter((toast) => toast.id !== id));
    }, []);

    const showToast = useCallback(
        (options: ToastOptions) => {
            const id = ++nextId.current;
            const type: ToastType = options.type ?? 'info';

            const toast: ToastData = {
                ...options,
                id,
                type,
                duration: options.duration ?? 4000,
            };

            setToasts((previous) => [...previous, toast]);

            if (toast.duration && toast.duration > 0) {
                const timer = setTimeout(() => {
                    dismiss(id);
                }, toast.duration);

                timers.current.set(id, timer);
            }
        },
        [dismiss]
    );

    const success = useCallback(
        (message: string, title = 'Sucesso') => {
            showToast({ type: 'success', title, message });
        },
        [showToast]
    );

    const error = useCallback(
        (message: string, title = 'Ops! Algo deu errado') => {
            showToast({ type: 'error', title, message });
        },
        [showToast]
    );

    const warning = useCallback(
        (message: string, title = 'Atenção') => {
            showToast({ type: 'warning', title, message });
        },
        [showToast]
    );

    const info = useCallback(
        (message: string, title = 'Informação') => {
            showToast({ type: 'info', title, message });
        },
        [showToast]
    );

    useEffect(() => {
        return () => {
            timers.current.forEach((timer) => clearTimeout(timer));
            timers.current.clear();
        };
    }, []);

    const value: ToastContextData = {
        showToast,
        success,
        error,
        warning,
        info,
        dismiss,
    };

    return (
        <ToastContext.Provider value={value}>
            {children}

            <div className="toast-container">
                {toasts.map((toast) => (
                    <Toast key={toast.id} toast={toast} onClose={dismiss} />
                ))}
            </div>
        </ToastContext.Provider>
    );
}
