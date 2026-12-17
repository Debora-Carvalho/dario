import { useContext } from 'react';

import PageTransitionContext from '../contexts/PageTransitionContext';

export default function usePageTransition() {
    const context = useContext(PageTransitionContext);

    if (!context) {
        throw new Error('usePageTransition deve ser utilizado dentro de PageTransitionProvider.');
    }

    return context;
}
