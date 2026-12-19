import type { AxiosInstance } from 'axios';
import axios from 'axios';
import tokenService from '../services/tokenService';

export function configureAuthInterceptor(api: AxiosInstance): void {
    api.interceptors.request.use((config) => {
        const token = tokenService.get();

        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config;
    });

    api.interceptors.response.use(
        (response) => response,
        (error) => {
            if (axios.isAxiosError(error) && error.response?.status === 401) {
                tokenService.clear();
            }

            return Promise.reject(error);
        }
    );
}
