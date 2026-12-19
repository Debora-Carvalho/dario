const TOKEN_KEY = 'dario_access_token';

const tokenService = {
    get(): string | null {
        return sessionStorage.getItem(TOKEN_KEY);
    },

    set(token: string): void {
        sessionStorage.setItem(TOKEN_KEY, token);
    },

    clear(): void {
        sessionStorage.removeItem(TOKEN_KEY);
    },
};

export default tokenService;
