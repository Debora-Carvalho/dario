import { useContext } from 'react';

import { MissionsContext } from '../contexts/MissionsContext';

export default function useMissions() {
    const context = useContext(MissionsContext);

    if (!context) {
        throw new Error('useMissions deve ser utilizado dentro de um MissionsProvider.');
    }

    return context;
}
