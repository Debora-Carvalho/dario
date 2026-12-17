import './Mascot.css';

interface MascotEyesProps {
    className?: string;
}

export default function MascotEyes({ className = '' }: MascotEyesProps) {
    return (
        <div className={`mascot-eyes ${className}`}>
            <div className="mascot-eye">
                <div className="mascot-pupil">
                    <span className="mascot-eye-highlight" />
                </div>
            </div>

            <div className="mascot-eye">
                <div className="mascot-pupil">
                    <span className="mascot-eye-highlight" />
                </div>
            </div>
        </div>
    );
}
