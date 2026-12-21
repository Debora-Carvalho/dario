import { createContext } from 'react';
import type { MapContextData } from '../types/map.types';

export const MapContext = createContext<MapContextData | undefined>(undefined);
