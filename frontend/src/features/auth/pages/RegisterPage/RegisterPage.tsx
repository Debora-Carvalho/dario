import { useState } from 'react';
import {
    FiUser,
    FiMail,
    FiLock,
    FiEye,
    FiEyeOff,
    FiArrowRight,
    FiArrowLeft,
    FiCheck,
    FiCalendar,
    FiMapPin,
    FiMap,
    FiChevronDown,
} from 'react-icons/fi';
import { FaVenus, FaMars } from 'react-icons/fa';

import Input from '../../../../components/ui/Input/Input';
import Button from '../../../../components/ui/Button/Button';
import ProgressBar from '../../../../components/ui/ProgressBar/ProgressBar';
import GenderOptionCard from '../../components/GenderOptionCard/GenderOptionCard';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import useLocation from '../../../../hooks/useLocation';
import { useTheme } from '../../../../hooks/useTheme';

import illustrationLight from '../../../../assets/illustrations/light/SwingingDoodle.svg';
import illustrationDark from '../../../../assets/illustrations/dark/SwingingDoodle.svg';
import logoDarioLight from '../../../../assets/img/logo-light.png';
import logoDarioDark from '../../../../assets/img/logo-dark.png';

import './RegisterPage.css';

interface RegisterForm {
    name: string;
    email: string;
    password: string;
    confirmPassword: string;
}

interface PersonalInfoForm {
    birthDate: string;
    cep: string;
    state: string;
    city: string;
}

type Gender = 'FEMALE' | 'MALE' | 'PREFER_NOT_TO_INFORM' | '';

type FormSubmitEvent = Parameters<NonNullable<React.ComponentProps<'form'>['onSubmit']>>[0];

export default function RegisterPage() {
    useDocumentTitle('Criar conta');

    const { theme } = useTheme();

    const [currentStep, setCurrentStep] = useState(1);

    const [form, setForm] = useState<RegisterForm>({
        name: '',
        email: '',
        password: '',
        confirmPassword: '',
    });

    const [personalInfo, setPersonalInfo] = useState<PersonalInfoForm>({
        birthDate: '',
        cep: '',
        state: '',
        city: '',
    });

    const [gender, setGender] = useState<Gender>('');

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);
    const [error, setError] = useState('');

    const {
        states,
        municipalities,
        loadingStates,
        loadingMunicipalities,
        loadingCep,
        error: locationError,
        loadMunicipalities,
        searchCep,
        clearAddress,
        clearError,
    } = useLocation();

    function handleChange(field: keyof RegisterForm, value: string) {
        setForm((previous) => ({
            ...previous,
            [field]: value,
        }));

        setError('');
    }

    function handlePersonalInfoChange(field: keyof PersonalInfoForm, value: string) {
        setPersonalInfo((previous) => ({
            ...previous,
            [field]: value,
            ...(field === 'state' ? { city: '' } : {}),
        }));

        setError('');
    }

    function handleCepChange(value: string) {
        const formattedCep = value
            .replace(/\D/g, '')
            .slice(0, 8)
            .replace(/^(\d{5})(\d)/, '$1-$2');

        handlePersonalInfoChange('cep', formattedCep);

        clearAddress();
        clearError();
    }

    async function handleCepBlur() {
        if (personalInfo.cep.replace(/\D/g, '').length !== 8) {
            return;
        }

        const result = await searchCep(personalInfo.cep);

        if (!result) return;

        setPersonalInfo((previous) => ({
            ...previous,
            state: result.uf,
            city: '',
        }));

        await loadMunicipalities(result.uf);
    }

    async function handleStateChange(uf: string) {
        setPersonalInfo((previous) => ({
            ...previous,
            state: uf,
            city: '',
        }));

        await loadMunicipalities(uf);
    }

    function handleSubmit(event: FormSubmitEvent) {
        event.preventDefault();

        if (currentStep === 1) {
            if (form.name.trim().split(/\s+/).length < 2) {
                setError('Informe seu nome completo.');
                return;
            }

            if (form.password.length < 8) {
                setError('A senha deve ter pelo menos 8 caracteres.');
                return;
            }

            if (form.password !== form.confirmPassword) {
                setError('As senhas não coincidem.');
                return;
            }

            setError('');
            setCurrentStep(2);
            return;
        }

        if (currentStep === 2) {
            setError('');
            setCurrentStep(3);
            return;
        }

        if (!gender) {
            setError('Selecione uma das opções para continuar.');
            return;
        }

        setError('');

        const registrationData = {
            ...form,
            ...personalInfo,
            gender,
        };

        console.log('Dados do cadastro:', registrationData);
    }

    function handlePreviousStep() {
        setError('');
        setCurrentStep((previous) => Math.max(1, previous - 1));
    }

    function handleGenderChange(value: string) {
        setGender(value as Gender);
        setError('');
    }

    return (
        <main className="register-page">
            <div className="register-layout">
                <section className="register-illustration">
                    <div className="register-brand">
                        <img src={theme === 'light' ? logoDarioLight : logoDarioDark} alt="DARIO" />
                    </div>

                    <div className="register-illustration-content">
                        <img
                            src={theme === 'light' ? illustrationLight : illustrationDark}
                            alt="Ilustração de pessoas em uma atividade de autocuidado"
                        />

                        <div className="register-message">
                            <h2>Seu bem-estar começa com pequenas atitudes</h2>
                        </div>
                    </div>
                </section>

                <section className="register-form-section">
                    <div className="register-form-container">
                        <div className="register-top">
                            <img
                                src={theme === 'light' ? logoDarioLight : logoDarioDark}
                                alt="DARIO"
                                className="register-brand-mobile"
                            />

                            <p>
                                Já tem uma conta? <a href="/login">Entrar</a>
                            </p>
                        </div>

                        <ProgressBar currentStep={currentStep} totalSteps={3} />

                        <div className="register-heading">
                            <h1>
                                {currentStep === 1
                                    ? 'Vamos começar?'
                                    : currentStep === 2
                                      ? 'Conte-nos mais sobre você'
                                      : 'Como você se identifica?'}
                            </h1>

                            <p>
                                {currentStep === 1
                                    ? 'Crie sua conta para dar o primeiro passo em direção a uma rotina mais saudável.'
                                    : currentStep === 2
                                      ? 'Essas informações serão utilizadas para personalizar sua experiência.'
                                      : 'Selecione a opção de gênero com a qual você se identifica.'}
                            </p>
                        </div>

                        <form onSubmit={handleSubmit} className="register-form">
                            {currentStep === 1 ? (
                                <>
                                    <Input
                                        label="Nome completo"
                                        name="name"
                                        type="text"
                                        placeholder="Digite seu nome completo"
                                        icon={<FiUser />}
                                        autoComplete="name"
                                        value={form.name}
                                        onChange={(event) =>
                                            handleChange('name', event.target.value)
                                        }
                                        required
                                    />

                                    <Input
                                        label="E-mail"
                                        name="email"
                                        type="email"
                                        placeholder="seuemail@exemplo.com"
                                        icon={<FiMail />}
                                        autoComplete="email"
                                        value={form.email}
                                        onChange={(event) =>
                                            handleChange('email', event.target.value)
                                        }
                                        required
                                    />

                                    <Input
                                        label="Senha"
                                        name="password"
                                        type={showPassword ? 'text' : 'password'}
                                        placeholder="Crie uma senha"
                                        icon={<FiLock />}
                                        autoComplete="new-password"
                                        value={form.password}
                                        onChange={(event) =>
                                            handleChange('password', event.target.value)
                                        }
                                        rightElement={
                                            <button
                                                type="button"
                                                aria-label={
                                                    showPassword ? 'Ocultar senha' : 'Mostrar senha'
                                                }
                                                aria-pressed={showPassword}
                                                onClick={() => setShowPassword(!showPassword)}
                                            >
                                                {showPassword ? <FiEyeOff /> : <FiEye />}
                                            </button>
                                        }
                                        required
                                    />

                                    <Input
                                        label="Confirmar senha"
                                        name="confirmPassword"
                                        type={showConfirmPassword ? 'text' : 'password'}
                                        placeholder="Digite sua senha novamente"
                                        icon={<FiLock />}
                                        autoComplete="new-password"
                                        value={form.confirmPassword}
                                        onChange={(event) =>
                                            handleChange('confirmPassword', event.target.value)
                                        }
                                        rightElement={
                                            <button
                                                type="button"
                                                aria-label={
                                                    showConfirmPassword
                                                        ? 'Ocultar confirmação de senha'
                                                        : 'Mostrar confirmação de senha'
                                                }
                                                aria-pressed={showConfirmPassword}
                                                onClick={() =>
                                                    setShowConfirmPassword(!showConfirmPassword)
                                                }
                                            >
                                                {showConfirmPassword ? <FiEyeOff /> : <FiEye />}
                                            </button>
                                        }
                                        required
                                    />
                                </>
                            ) : currentStep === 2 ? (
                                <>
                                    <Input
                                        label="Data de nascimento"
                                        name="birthDate"
                                        type="date"
                                        icon={<FiCalendar />}
                                        value={personalInfo.birthDate}
                                        onChange={(event) =>
                                            handlePersonalInfoChange(
                                                'birthDate',
                                                event.target.value
                                            )
                                        }
                                        required
                                    />

                                    <Input
                                        label="CEP"
                                        name="cep"
                                        type="text"
                                        placeholder="00000-000"
                                        icon={<FiMapPin />}
                                        value={personalInfo.cep}
                                        onChange={(event) => handleCepChange(event.target.value)}
                                        onBlur={handleCepBlur}
                                        maxLength={9}
                                        inputMode="numeric"
                                        required
                                    />

                                    {loadingCep && (
                                        <p className="register-feedback">Consultando CEP...</p>
                                    )}

                                    {locationError && (
                                        <p className="register-error" role="alert">
                                            {locationError}
                                        </p>
                                    )}

                                    <div className="register-select-group">
                                        <label htmlFor="state">Estado (UF)</label>

                                        <div className="register-select-wrapper">
                                            <FiMap className="register-select-icon" />

                                            <select
                                                id="state"
                                                name="state"
                                                value={personalInfo.state}
                                                onChange={(event) =>
                                                    handleStateChange(event.target.value)
                                                }
                                                disabled={loadingStates}
                                                required
                                            >
                                                <option value="">
                                                    {loadingStates
                                                        ? 'Carregando estados...'
                                                        : 'Selecione seu estado'}
                                                </option>

                                                {states.map((state) => (
                                                    <option key={state.id} value={state.sigla}>
                                                        {state.nome} ({state.sigla})
                                                    </option>
                                                ))}
                                            </select>

                                            <FiChevronDown className="register-select-arrow" />
                                        </div>
                                    </div>

                                    <div className="register-select-group">
                                        <label htmlFor="city">Município</label>

                                        <div className="register-select-wrapper">
                                            <FiMapPin className="register-select-icon" />

                                            <select
                                                id="city"
                                                name="city"
                                                value={personalInfo.city}
                                                onChange={(event) =>
                                                    handlePersonalInfoChange(
                                                        'city',
                                                        event.target.value
                                                    )
                                                }
                                                disabled={
                                                    !personalInfo.state || loadingMunicipalities
                                                }
                                                required
                                            >
                                                <option value="">
                                                    {!personalInfo.state
                                                        ? 'Selecione primeiro o estado'
                                                        : loadingMunicipalities
                                                          ? 'Carregando municípios...'
                                                          : 'Selecione seu município'}
                                                </option>

                                                {municipalities.map((municipality) => (
                                                    <option
                                                        key={municipality.id}
                                                        value={municipality.nome}
                                                    >
                                                        {municipality.nome}
                                                    </option>
                                                ))}
                                            </select>

                                            <FiChevronDown className="register-select-arrow" />
                                        </div>
                                    </div>
                                </>
                            ) : (
                                <div className="gender-options">
                                    <GenderOptionCard
                                        label="Feminino"
                                        value="FEMALE"
                                        icon={FaVenus}
                                        selected={gender === 'FEMALE'}
                                        onClick={handleGenderChange}
                                    />

                                    <GenderOptionCard
                                        label="Masculino"
                                        value="MALE"
                                        icon={FaMars}
                                        selected={gender === 'MALE'}
                                        onClick={handleGenderChange}
                                    />

                                    <GenderOptionCard
                                        label="Não informar"
                                        value="PREFER_NOT_TO_INFORM"
                                        icon={FiUser}
                                        selected={gender === 'PREFER_NOT_TO_INFORM'}
                                        onClick={handleGenderChange}
                                    />
                                </div>
                            )}

                            {error && (
                                <p className="register-error" role="alert">
                                    {error}
                                </p>
                            )}

                            <div className="register-actions">
                                {currentStep > 1 && (
                                    <Button
                                        type="button"
                                        variant="outline"
                                        onClick={handlePreviousStep}
                                        icon={<FiArrowLeft />}
                                    >
                                        Voltar
                                    </Button>
                                )}

                                <Button
                                    type="submit"
                                    variant="primary"
                                    fullWidth={currentStep === 1}
                                    icon={currentStep === 3 ? <FiCheck /> : <FiArrowRight />}
                                >
                                    {currentStep === 3 ? 'Finalizar cadastro' : 'Continuar'}
                                </Button>
                            </div>
                        </form>

                        <p className="register-terms">
                            Ao continuar, você declara que leu nossa{' '}
                            <a href="/politica-privacidade">Política de Privacidade</a>.
                        </p>
                    </div>
                </section>
            </div>
        </main>
    );
}
