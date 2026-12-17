export interface User {
    id: number;
    name: string;
    email: string;
    photo: string | null;
}

export const mockUser: User = {
    id: 1,
    name: 'Usuário DARIO',
    email: 'usuario@dario.com',
    photo: null,
};
