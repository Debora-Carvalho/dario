import AppRoutes from './routes/AppRoutes';
import { ThemeProvider } from './contexts/ThemeProvider';
import { AuthProvider } from './contexts/AuthProvider';
import { MissionsProvider } from './contexts/MissionsProvider';
import MapProvider from './contexts/MapProvider';
import ToastProvider from './contexts/ToastProvider';
import VLibrasWidget from './components/ui/VLibrasWidget/VLibrasWidget';

export default function App() {
    return (
        <ThemeProvider>
            <ToastProvider>
                <AuthProvider>
                    <MissionsProvider>
                        <MapProvider>
                            <AppRoutes />
                            <VLibrasWidget />
                        </MapProvider>
                    </MissionsProvider>
                </AuthProvider>
            </ToastProvider>
        </ThemeProvider>
    );
}
