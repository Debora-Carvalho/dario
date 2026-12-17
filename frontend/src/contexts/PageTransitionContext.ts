import { createContext } from 'react';

export interface PageTransitionContextData {
    navigateWithTransition: (path: string) => void;
}

const PageTransitionContext = createContext<PageTransitionContextData | null>(null);

export default PageTransitionContext;
