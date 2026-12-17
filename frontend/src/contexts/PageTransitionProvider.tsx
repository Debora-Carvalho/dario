import { useCallback, useEffect, useRef, useState, type ReactNode } from 'react';

import { useLocation, useNavigate } from 'react-router-dom';

import PageTransition from '../components/ui/PageTransition/PageTransition';
import paths from '../routes/paths';
import PageTransitionContext from './PageTransitionContext';

interface PageTransitionProviderProps {
    children: ReactNode;
}

export default function PageTransitionProvider({ children }: PageTransitionProviderProps) {
    const [isActive, setIsActive] = useState(false);

    const navigate = useNavigate();
    const location = useLocation();

    const isTransitioning = useRef(true);
    const navigationTimeout = useRef<ReturnType<typeof setTimeout> | null>(null);
    const revealTimeout = useRef<ReturnType<typeof setTimeout> | null>(null);

    useEffect(() => {
        const startTimeout = setTimeout(() => {
            setIsActive(true);
        }, 0);

        const finishTimeout = setTimeout(() => {
            setIsActive(false);
            isTransitioning.current = false;
        }, 950);

        return () => {
            clearTimeout(startTimeout);
            clearTimeout(finishTimeout);
        };
    }, []);

    useEffect(() => {
        return () => {
            if (navigationTimeout.current) {
                clearTimeout(navigationTimeout.current);
            }

            if (revealTimeout.current) {
                clearTimeout(revealTimeout.current);
            }
        };
    }, []);

    const navigateWithTransition = useCallback(
        (path: string) => {
            if (path === location.pathname) return;

            if (location.pathname !== paths.home) {
                navigate(path);
                return;
            }

            if (isTransitioning.current) return;

            isTransitioning.current = true;
            setIsActive(true);

            navigationTimeout.current = setTimeout(() => {
                navigate(path);

                revealTimeout.current = setTimeout(() => {
                    setIsActive(false);
                    isTransitioning.current = false;
                }, 100);
            }, 850);
        },
        [location.pathname, navigate]
    );

    return (
        <PageTransitionContext.Provider value={{ navigateWithTransition }}>
            {children}
            <PageTransition isActive={isActive} />
        </PageTransitionContext.Provider>
    );
}
