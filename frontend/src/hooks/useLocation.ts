import { useCallback, useEffect, useRef, useState } from 'react';

import {
    getAddressByCep,
    getStates,
    getMunicipalities,
    type State,
    type Municipality,
    type ViaCepResponse,
} from '../services/locationService';

interface UseLocationReturn {
    states: State[];
    municipalities: Municipality[];
    address: ViaCepResponse | null;
    loadingStates: boolean;
    loadingMunicipalities: boolean;
    loadingCep: boolean;
    error: string;
    loadMunicipalities: (uf: string) => Promise<void>;
    searchCep: (cep: string) => Promise<ViaCepResponse | null>;
    clearAddress: () => void;
    clearError: () => void;
}

export default function useLocation(): UseLocationReturn {
    const [states, setStates] = useState<State[]>([]);
    const [municipalities, setMunicipalities] = useState<Municipality[]>([]);
    const [address, setAddress] = useState<ViaCepResponse | null>(null);

    const [loadingStates, setLoadingStates] = useState(false);
    const [loadingMunicipalities, setLoadingMunicipalities] = useState(false);
    const [loadingCep, setLoadingCep] = useState(false);

    const [error, setError] = useState('');

    const municipalityRequest = useRef(0);
    const cepRequest = useRef(0);

    useEffect(() => {
        let active = true;

        async function fetchStates() {
            setLoadingStates(true);

            try {
                const data = await getStates();

                if (active) {
                    setStates(data);
                }
            } catch {
                if (active) {
                    setError('Não foi possível carregar os estados.');
                }
            } finally {
                if (active) {
                    setLoadingStates(false);
                }
            }
        }

        fetchStates();

        return () => {
            active = false;
        };
    }, []);

    const loadMunicipalities = useCallback(async (uf: string) => {
        const requestId = ++municipalityRequest.current;

        setMunicipalities([]);
        setLoadingMunicipalities(Boolean(uf));
        setError('');

        if (!uf) {
            setLoadingMunicipalities(false);
            return;
        }

        try {
            const data = await getMunicipalities(uf);

            if (requestId === municipalityRequest.current) {
                setMunicipalities(data);
            }
        } catch {
            if (requestId === municipalityRequest.current) {
                setError('Não foi possível carregar os municípios.');
            }
        } finally {
            if (requestId === municipalityRequest.current) {
                setLoadingMunicipalities(false);
            }
        }
    }, []);

    const searchCep = useCallback(async (cep: string) => {
        const cleanCep = cep.replace(/\D/g, '');
        const requestId = ++cepRequest.current;

        setAddress(null);
        setError('');

        if (cleanCep.length !== 8) {
            return null;
        }

        setLoadingCep(true);

        try {
            const data = await getAddressByCep(cleanCep);

            if (requestId !== cepRequest.current) {
                return null;
            }

            setAddress(data);
            return data;
        } catch (err) {
            if (requestId === cepRequest.current) {
                setError(err instanceof Error ? err.message : 'Não foi possível consultar o CEP.');
            }

            return null;
        } finally {
            if (requestId === cepRequest.current) {
                setLoadingCep(false);
            }
        }
    }, []);

    const clearAddress = useCallback(() => {
        cepRequest.current++;
        setAddress(null);
        setLoadingCep(false);
    }, []);

    const clearError = useCallback(() => {
        setError('');
    }, []);

    return {
        states,
        municipalities,
        address,
        loadingStates,
        loadingMunicipalities,
        loadingCep,
        error,
        loadMunicipalities,
        searchCep,
        clearAddress,
        clearError,
    };
}
