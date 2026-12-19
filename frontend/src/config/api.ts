import axios from 'axios';
import { configureAuthInterceptor } from '../services/authInterceptor';

const baseURL = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/+$/, '');

const api = axios.create({
    baseURL,
    headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
    },
    timeout: 15000,
});

configureAuthInterceptor(api);

export default api;
