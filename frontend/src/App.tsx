import AppRoutes from './routes/AppRoutes';
import { ThemeProvider } from './contexts/ThemeProvider';

export default function App() {
    return (
        <ThemeProvider>
            <AppRoutes />
        </ThemeProvider>
    );
}
