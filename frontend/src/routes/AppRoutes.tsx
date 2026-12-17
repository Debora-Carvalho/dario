import { BrowserRouter, Route, Routes } from 'react-router-dom';

import MainLayout from '../components/layout/MainLayout/MainLayout';

import RegisterPage from '../features/auth/pages/RegisterPage/RegisterPage';
import LoginPage from '../features/auth/pages/LoginPage/LoginPage';
import HomePage from '../features/home/pages/HomePage/HomePage';

import paths from './paths';

export default function AppRoutes() {
    return (
        <BrowserRouter>
            <Routes>
                <Route element={<MainLayout />}>
                    <Route path={paths.home} element={<HomePage />} />
                </Route>

                {/* páginas de autenticação*/}
                <Route path={paths.register} element={<RegisterPage />} />
                <Route path={paths.login} element={<LoginPage />} />
            </Routes>
        </BrowserRouter>
    );
}
