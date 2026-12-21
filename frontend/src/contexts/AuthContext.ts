import { createContext } from 'react';
import type { LoginRequest } from '../types/auth.types';
import type { AtualizarPerfilRequest, CriarUsuarioRequest, Usuario } from '../types/usuario.types';

export interface AuthContextData {
    usuario: Usuario | null;
    isAuthenticated: boolean;
    loading: boolean;
    login: (dados: LoginRequest) => Promise<void>;
    cadastrar: (dados: CriarUsuarioRequest) => Promise<Usuario>;
    atualizarPerfil: (dados: AtualizarPerfilRequest) => Promise<Usuario>;
    excluirConta: () => Promise<void>;
    logout: () => void;
    atualizarUsuario: () => Promise<void>;
}

export const AuthContext = createContext<AuthContextData | undefined>(undefined);
