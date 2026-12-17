import './ProgressBar.css';

interface ProgressBarProps {
    currentStep: number;
    totalSteps?: number;
    labels?: string[];
}

export default function ProgressBar({
    currentStep,
    totalSteps = 3,
    labels = ['Dados de acesso', 'Informações pessoais', 'Identidade'],
}: ProgressBarProps) {
    return (
        <div className="progress-container" aria-label={`Etapa ${currentStep} de ${totalSteps}`}>
            <div className="progress-header">
                <span className="progress-title">
                    Etapa {currentStep} de {totalSteps}
                </span>

                <span className="progress-percentage">
                    {Math.round((currentStep / totalSteps) * 100)}%
                </span>
            </div>

            <div
                className="progress-track"
                role="progressbar"
                aria-valuenow={currentStep}
                aria-valuemin={1}
                aria-valuemax={totalSteps}
                aria-label="Progresso do cadastro"
            >
                {Array.from({ length: totalSteps }, (_, index) => {
                    const step = index + 1;
                    const completed = step < currentStep;
                    const active = step === currentStep;

                    return (
                        <div
                            key={step}
                            className={`progress-segment ${
                                completed || active ? 'progress-segment--filled' : ''
                            }`}
                        />
                    );
                })}
            </div>

            <div className="progress-labels">
                {labels.slice(0, totalSteps).map((label, index) => {
                    const step = index + 1;

                    return (
                        <span
                            key={step}
                            className={`progress-label ${
                                step === currentStep
                                    ? 'progress-label--active'
                                    : step < currentStep
                                      ? 'progress-label--completed'
                                      : ''
                            }`}
                        >
                            {label}
                        </span>
                    );
                })}
            </div>
        </div>
    );
}
