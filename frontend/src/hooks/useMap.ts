import { useContext } from 'react';
import { MapContext } from '../contexts/MapContext';

export default function useMap() {
    const context = useContext(MapContext);

    if (!context) {
        throw new Error('useMap deve ser utilizado dentro de um MapProvider.');
    }

    return context;
}
