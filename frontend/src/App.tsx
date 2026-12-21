import AppRoutes from './routes/AppRoutes';
import { ThemeProvider } from './contexts/ThemeProvider';
import { AuthProvider } from './contexts/AuthProvider';
import { MissionsProvider } from './contexts/MissionsProvider';
import ToastProvider from './contexts/ToastProvider';

export default function App() {
    return (
        <ThemeProvider>
            <ToastProvider>
                <AuthProvider>
                    <MissionsProvider>
                        <AppRoutes />
                    </MissionsProvider>
                </AuthProvider>
            </ToastProvider>
        </ThemeProvider>
    );
}
