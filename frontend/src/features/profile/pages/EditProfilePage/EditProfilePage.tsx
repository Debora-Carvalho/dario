import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';

import {
    FiUser,
    FiMail,
    FiCalendar,
    FiMapPin,
    FiMap,
    FiChevronDown,
    FiCamera,
    FiX,
    FiCheck,
} from 'react-icons/fi';
import { FaVenus, FaMars } from 'react-icons/fa';

import Input from '../../../../components/ui/Input/Input';
import Button from '../../../../components/ui/Button/Button';
import GenderOptionCard from '../../../auth/components/GenderOptionCard/GenderOptionCard';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import useLocation from '../../../../hooks/useLocation';

import AvatarSelectionModal, {
    type AvatarOption,
} from '../../components/AvatarSelectionModal/AvatarSelectionModal';

import avatarTemplate from '../../../../assets/avatars/avatar-1.svg';

import './EditProfilePage.css';

interface ProfileForm {
    name: string;
    email: string;
    birthDate: string;
    cep: string;
    state: string;
    city: string;
}

type Gender = 'FEMALE' | 'MALE' | 'PREFER_NOT_TO_INFORM' | '';

const avatarFiles = import.meta.glob('../../../../assets/avatars/avatar-*.svg', {
    eager: true,
    import: 'default',
    query: '?url',
}) as Record<string, string>;

const avatarOptions: AvatarOption[] = Object.entries(avatarFiles)
    .map(([path, src]) => ({
        id: path.split('/').pop()?.replace('.svg', '') ?? path,
        src,
    }))
    .sort((a, b) => {
        const numberA = Number(a.id.replace('avatar-', ''));
        const numberB = Number(b.id.replace('avatar-', ''));

        return numberA - numberB;
    });

export default function EditProfilePage() {
    useDocumentTitle('Editar perfil');

    const navigate = useNavigate();

    const [avatarPreview, setAvatarPreview] = useState(avatarTemplate);
    const [avatarModalOpen, setAvatarModalOpen] = useState(false);

    const [form, setForm] = useState<ProfileForm>({
        name: 'Usuário DARIO',
        email: 'usuario@dario.com',
        birthDate: '',
        cep: '',
        state: '',
        city: '',
    });

    const [gender, setGender] = useState<Gender>('');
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

    function handleChange(field: keyof ProfileForm, value: string) {
        setForm((previous) => ({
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

        handleChange('cep', formattedCep);
        clearAddress();
        clearError();
    }

    async function handleCepBlur() {
        if (form.cep.replace(/\D/g, '').length !== 8) {
            return;
        }

        const result = await searchCep(form.cep);

        if (!result) return;

        setForm((previous) => ({
            ...previous,
            state: result.uf,
            city: '',
        }));

        await loadMunicipalities(result.uf);
    }

    async function handleStateChange(uf: string) {
        setForm((previous) => ({
            ...previous,
            state: uf,
            city: '',
        }));

        await loadMunicipalities(uf);
    }

    function handleGenderChange(value: string) {
        setGender(value as Gender);
        setError('');
    }

    function handleCancel() {
        navigate(-1);
    }

    function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        if (form.name.trim().split(/\s+/).length < 2) {
            setError('Informe seu nome completo.');
            return;
        }

        if (!gender) {
            setError('Selecione uma opção de gênero para continuar.');
            return;
        }

        setError('');

        const profileData = {
            ...form,
            gender,
            avatar: avatarPreview,
        };

        console.log('Dados atualizados do perfil:', profileData);
    }

    return (
        <main className="edit-profile-page">
            <section className="edit-profile-avatar-section">
                <div className="edit-profile-avatar-content">
                    <img
                        src={avatarPreview}
                        alt="Avatar atual do usuário"
                        className="edit-profile-avatar"
                    />

                    <div className="edit-profile-avatar-info">
                        <h1>Seu perfil</h1>
                        <p>Personalize suas informações e escolha o avatar que representa você.</p>
                    </div>

                    <Button
                        type="button"
                        variant="primary"
                        icon={<FiCamera />}
                        onClick={() => setAvatarModalOpen(true)}
                    >
                        Alterar avatar
                    </Button>
                </div>
            </section>

            <section className="edit-profile-form-section">
                <div className="edit-profile-topbar">
                    <div className="edit-profile-topbar-title">
                        <h2>Editar informações</h2>
                    </div>

                    <div className="edit-profile-topbar-actions">
                        <Button
                            type="button"
                            variant="outline"
                            icon={<FiX />}
                            onClick={handleCancel}
                        >
                            Cancelar
                        </Button>

                        <Button
                            type="submit"
                            form="edit-profile-form"
                            variant="primary"
                            icon={<FiCheck />}
                        >
                            Salvar alterações
                        </Button>
                    </div>
                </div>

                <div className="edit-profile-form-scroll">
                    <div className="edit-profile-form-container">
                        <form
                            id="edit-profile-form"
                            className="edit-profile-form"
                            onSubmit={handleSubmit}
                        >
                            <Input
                                label="Nome completo"
                                name="name"
                                type="text"
                                placeholder="Digite seu nome completo"
                                icon={<FiUser />}
                                autoComplete="name"
                                value={form.name}
                                onChange={(event) => handleChange('name', event.target.value)}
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
                                onChange={(event) => handleChange('email', event.target.value)}
                                required
                            />

                            <Input
                                label="Data de nascimento"
                                name="birthDate"
                                type="date"
                                icon={<FiCalendar />}
                                value={form.birthDate}
                                onChange={(event) => handleChange('birthDate', event.target.value)}
                                required
                            />

                            <Input
                                label="CEP"
                                name="cep"
                                type="text"
                                placeholder="00000-000"
                                icon={<FiMapPin />}
                                value={form.cep}
                                onChange={(event) => handleCepChange(event.target.value)}
                                onBlur={handleCepBlur}
                                maxLength={9}
                                inputMode="numeric"
                                required
                            />

                            {loadingCep && (
                                <p className="edit-profile-feedback">Consultando CEP...</p>
                            )}

                            {locationError && (
                                <p className="edit-profile-error" role="alert">
                                    {locationError}
                                </p>
                            )}

                            <div className="edit-profile-select-group">
                                <label htmlFor="profile-state">Estado (UF)</label>

                                <div className="edit-profile-select-wrapper">
                                    <FiMap className="edit-profile-select-icon" />

                                    <select
                                        id="profile-state"
                                        name="state"
                                        value={form.state}
                                        onChange={(event) => handleStateChange(event.target.value)}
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

                                    <FiChevronDown className="edit-profile-select-arrow" />
                                </div>
                            </div>

                            <div className="edit-profile-select-group">
                                <label htmlFor="profile-city">Município</label>

                                <div className="edit-profile-select-wrapper">
                                    <FiMapPin className="edit-profile-select-icon" />

                                    <select
                                        id="profile-city"
                                        name="city"
                                        value={form.city}
                                        onChange={(event) =>
                                            handleChange('city', event.target.value)
                                        }
                                        disabled={!form.state || loadingMunicipalities}
                                        required
                                    >
                                        <option value="">
                                            {!form.state
                                                ? 'Selecione primeiro o estado'
                                                : loadingMunicipalities
                                                  ? 'Carregando municípios...'
                                                  : 'Selecione seu município'}
                                        </option>

                                        {municipalities.map((municipality) => (
                                            <option key={municipality.id} value={municipality.nome}>
                                                {municipality.nome}
                                            </option>
                                        ))}
                                    </select>

                                    <FiChevronDown className="edit-profile-select-arrow" />
                                </div>
                            </div>

                            <div className="edit-profile-gender-group">
                                <div className="edit-profile-gender-heading">
                                    <label>Gênero</label>
                                    <p>Selecione a opção com a qual você se identifica.</p>
                                </div>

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
                            </div>

                            {error && (
                                <p className="edit-profile-error" role="alert">
                                    {error}
                                </p>
                            )}
                        </form>
                    </div>
                </div>
            </section>

            {avatarModalOpen && (
                <AvatarSelectionModal
                    avatars={avatarOptions}
                    currentAvatar={avatarPreview}
                    onClose={() => setAvatarModalOpen(false)}
                    onSave={setAvatarPreview}
                />
            )}
        </main>
    );
}
