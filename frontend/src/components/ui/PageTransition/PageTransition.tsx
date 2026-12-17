import MascotEyes from '../Mascot/MascotEyes';
import './PageTransition.css';

interface PageTransitionProps {
    isActive: boolean;
    onTransitionEnd?: () => void;
}

export default function PageTransition({ isActive, onTransitionEnd }: PageTransitionProps) {
    return (
        <div
            className={`page-transition ${isActive ? 'is-active' : ''}`}
            aria-hidden="true"
            onTransitionEnd={onTransitionEnd}
        >
            <div className="page-transition-center">
                <MascotEyes className="page-transition-eyes" />
            </div>
        </div>
    );
}
