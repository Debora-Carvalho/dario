import { useCallback, useState } from 'react';
import axios from 'axios';

import useAuth from './useAuth';

import type { CriarUsuarioRequest } from '../types/usuario.types';

interface ApiErrorResponse {
    message?: string;
    detail?: string;
    errors?: Record<string, string>;
}

export default function useRegister() {
    const { cadastrar } = useAuth();

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const registrar = useCallback(
        async (dados: CriarUsuarioRequest): Promise<boolean> => {
            setLoading(true);
            setError('');

            try {
                await cadastrar(dados);

                return true;
            } catch (err: unknown) {
                let message = 'Não foi possível realizar o cadastro. Tente novamente.';

                if (axios.isAxiosError<ApiErrorResponse>(err)) {
                    const responseData = err.response?.data;

                    if (responseData?.message) {
                        message = responseData.message;
                    } else if (responseData?.detail) {
                        message = responseData.detail;
                    } else if (responseData?.errors) {
                        message = Object.values(responseData.errors).join(' ');
                    } else if (err.response?.status === 409) {
                        message = 'Este e-mail já está cadastrado.';
                    } else if (!err.response) {
                        message = 'Não foi possível conectar ao servidor. Tente novamente.';
                    }
                } else if (err instanceof Error) {
                    message = err.message;
                }

                setError(message);

                return false;
            } finally {
                setLoading(false);
            }
        },
        [cadastrar]
    );

    const limparErro = useCallback(() => {
        setError('');
    }, []);

    return {
        registrar,
        loading,
        error,
        limparErro,
    };
}
