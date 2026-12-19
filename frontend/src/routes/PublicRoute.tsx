import { Navigate, Outlet } from 'react-router-dom';

import useAuth from '../hooks/useAuth';
import paths from './paths';

export default function PublicRoute() {
    const { isAuthenticated, loading } = useAuth();

    if (loading) {
        return null;
    }

    if (isAuthenticated) {
        return <Navigate to={paths.dashboard} replace />;
    }

    return <Outlet />;
}
