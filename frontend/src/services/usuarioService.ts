import api from '../config/api';
import type { Usuario } from '../types/usuario.types';

const usuarioService = {
    async buscarMeuPerfil(): Promise<Usuario> {
        const response = await api.get<Usuario>('/api/usuarios/me');

        return response.data;
    },
};

export default usuarioService;
