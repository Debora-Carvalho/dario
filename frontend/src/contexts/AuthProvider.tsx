import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react';
import authService from '../services/authService';
import usuarioService from '../services/usuarioService';
import tokenService from '../services/tokenService';
import { AuthContext } from './AuthContext';
import type { AuthContextData } from './AuthContext';
import type { LoginRequest, LoginResponse } from '../types/auth.types';
import type { AtualizarPerfilRequest, CriarUsuarioRequest, Usuario } from '../types/usuario.types';

interface AuthProviderProps {
    children: ReactNode;
}

export function AuthProvider({ children }: AuthProviderProps) {
    const [usuario, setUsuario] = useState<Usuario | null>(null);
    const [loading, setLoading] = useState(true);

    const limparSessao = useCallback(() => {
        tokenService.clear();
        setUsuario(null);
    }, []);

    const carregarPerfil = useCallback(async () => {
        const perfil = await usuarioService.buscarMeuPerfil();
        setUsuario(perfil);
        return perfil;
    }, []);

    useEffect(() => {
        let active = true;

        async function inicializarSessao() {
            const token = tokenService.get();

            if (!token) {
                if (active) setLoading(false);
                return;
            }

            try {
                await carregarPerfil();
            } catch {
                if (active) limparSessao();
            } finally {
                if (active) setLoading(false);
            }
        }

        inicializarSessao();

        return () => {
            active = false;
        };
    }, [carregarPerfil, limparSessao]);

    const login = useCallback(
        async (dados: LoginRequest) => {
            const resposta: LoginResponse = await authService.login(dados);
            tokenService.set(resposta.accessToken);

            try {
                await carregarPerfil();
            } catch (error) {
                limparSessao();
                throw error;
            }
        },
        [carregarPerfil, limparSessao]
    );

    const cadastrar = useCallback(async (dados: CriarUsuarioRequest) => {
        return authService.cadastrar(dados);
    }, []);

    const atualizarPerfil = useCallback(async (dados: AtualizarPerfilRequest) => {
        const perfil = await usuarioService.atualizarMeuPerfil(dados);
        setUsuario(perfil);
        return perfil;
    }, []);

    const excluirConta = useCallback(async () => {
        if (!usuario) {
            throw new Error('Não foi possível identificar o usuário autenticado.');
        }

        await usuarioService.excluirMinhaConta(usuario.id);

        limparSessao();
    }, [usuario, limparSessao]);

    const logout = useCallback(() => {
        limparSessao();
    }, [limparSessao]);

    const atualizarUsuario = useCallback(async () => {
        await carregarPerfil();
    }, [carregarPerfil]);

    const value = useMemo<AuthContextData>(
        () => ({
            usuario,
            isAuthenticated: usuario !== null,
            loading,
            login,
            cadastrar,
            atualizarPerfil,
            excluirConta,
            logout,
            atualizarUsuario,
        }),
        [
            usuario,
            loading,
            login,
            cadastrar,
            atualizarPerfil,
            excluirConta,
            logout,
            atualizarUsuario,
        ]
    );

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
