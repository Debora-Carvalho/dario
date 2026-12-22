import { BrowserRouter, Route, Routes } from 'react-router-dom';

import MainLayout from '../components/layout/MainLayout/MainLayout';

import RegisterPage from '../features/auth/pages/RegisterPage/RegisterPage';
import LoginPage from '../features/auth/pages/LoginPage/LoginPage';

import EditProfilePage from '../features/profile/pages/EditProfilePage/EditProfilePage';

import WelcomePage from '../features/welcome/pages/WelcomePage/WelcomePage';
import HomePage from '../features/home/pages/HomePage/HomePage';
import DashboardPage from '../features/dashboard/pages/DashboardPage/DashboardPage';

import MissionsPage from '../features/missions/pages/MissionsPage/MissionsPage';
import DailyMissionsPage from '../features/missions/pages/DailyMissionsPage/DailyMissionsPage';
import HomeExercisesPage from '../features/missions/pages/HomeExercisesPage/HomeExercisesPage';

import MeditationPage from '../features/meditation/pages/MeditationPage/MeditationPage';
import MeditationSessionPage from '../features/meditation/pages/MeditationSessionPage/MeditationSessionPage';

import MapPage from '../features/map/pages/MapPage/MapPage';
import EventsPage from '../features/events/pages/EventsPage/EventsPage';

import ChatPage from '../features/chat/pages/ChatPage/ChatPage';

import HelpPage from '../features/policies/pages/HelpPage/HelpPage';
import TermsPage from '../features/policies/pages/TermsPage/TermsPage';
import PrivacyPage from '../features/policies/pages/PrivacyPage/PrivacyPage';
import NotFoundPage from '../features/notFound/pages/NotFoundPage';

import PageTransitionProvider from '../contexts/PageTransitionProvider';

import ProtectedRoute from './ProtectedRoute';
import PublicRoute from './PublicRoute';
import paths from './paths';

export default function AppRoutes() {
    return (
        <BrowserRouter>
            <PageTransitionProvider>
                <Routes>
                    <Route path={paths.welcome} element={<WelcomePage />} />

                    <Route element={<PublicRoute />}>
                        <Route path={paths.login} element={<LoginPage />} />
                        <Route path={paths.register} element={<RegisterPage />} />
                    </Route>

                    <Route path={paths.help} element={<HelpPage />} />
                    <Route path={paths.terms} element={<TermsPage />} />
                    <Route path={paths.privacy} element={<PrivacyPage />} />

                    <Route element={<ProtectedRoute />}>
                        <Route element={<MainLayout />}>
                            <Route path={paths.home} element={<HomePage />} />
                            <Route path={paths.dashboard} element={<DashboardPage />} />
                            <Route path={paths.missions} element={<MissionsPage />} />
                            <Route path={paths.dailyMissions} element={<DailyMissionsPage />} />
                            <Route path={paths.homeExercises} element={<HomeExercisesPage />} />
                            <Route path={paths.meditation} element={<MeditationPage />} />
                            <Route
                                path={paths.meditationSession}
                                element={<MeditationSessionPage />}
                            />
                            <Route path={paths.map} element={<MapPage />} />
                            <Route path={paths.events} element={<EventsPage />} />
                            <Route path={paths.chat} element={<ChatPage />} />
                        </Route>

                        <Route path={paths.profileEdit} element={<EditProfilePage />} />
                    </Route>

                    <Route path="*" element={<NotFoundPage />} />
                </Routes>
            </PageTransitionProvider>
        </BrowserRouter>
    );
}
