import { useEffect, useState, type FormEvent } from 'react';
import { useLocation as useRouteLocation, useNavigate } from 'react-router-dom';
import axios from 'axios';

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
    FiTrash2,
} from 'react-icons/fi';
import { FaVenus, FaMars } from 'react-icons/fa';

import Input from '../../../../components/ui/Input/Input';
import Button from '../../../../components/ui/Button/Button';
import ConfirmPopup from '../../../../components/ui/ConfirmPopup/ConfirmPopup';
import GenderOptionCard from '../../../auth/components/GenderOptionCard/GenderOptionCard';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import useLocation from '../../../../hooks/useLocation';
import useAuth from '../../../../hooks/useAuth';
import useToast from '../../../../hooks/useToast';
import paths from '../../../../routes/paths';

import AvatarSelectionModal, {
    type AvatarOption,
} from '../../components/AvatarSelectionModal/AvatarSelectionModal';

import avatarTemplate from '../../../../assets/avatars/avatar_1.svg';

import type { AtualizarPerfilRequest, Genero } from '../../../../types/usuario.types';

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

const avatarFiles = import.meta.glob('../../../../assets/avatars/avatar_*.svg', {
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
        const numberA = Number(a.id.replace('avatar_', ''));
        const numberB = Number(b.id.replace('avatar_', ''));

        return numberA - numberB;
    });

function converterGeneroParaFormulario(genero: string | null): Gender {
    switch (genero) {
        case 'Feminino':
        case 'FEMALE':
            return 'FEMALE';

        case 'Masculino':
        case 'MALE':
            return 'MALE';

        case 'Não informar':
        case 'Nao informar':
        case 'PREFER_NOT_TO_INFORM':
            return 'PREFER_NOT_TO_INFORM';

        default:
            return '';
    }
}

function converterGeneroParaBackend(genero: Gender): Genero | null {
    switch (genero) {
        case 'FEMALE':
            return 'Feminino';

        case 'MALE':
            return 'Masculino';

        case 'PREFER_NOT_TO_INFORM':
            return 'Não informar';

        default:
            return null;
    }
}

function obterMensagemErro(error: unknown): string {
    if (axios.isAxiosError(error)) {
        const data = error.response?.data;

        if (typeof data === 'string') {
            return data;
        }

        if (data && typeof data === 'object') {
            const responseData = data as {
                detail?: string;
                message?: string;
                title?: string;
            };

            return (
                responseData.detail ??
                responseData.message ??
                responseData.title ??
                'Não foi possível atualizar seu perfil.'
            );
        }

        if (!error.response) {
            return 'Não foi possível conectar ao servidor. Tente novamente.';
        }
    }

    return 'Ocorreu um erro ao atualizar seu perfil. Tente novamente.';
}

function obterMensagemErroExclusao(error: unknown): string {
    if (axios.isAxiosError(error)) {
        const data = error.response?.data;

        if (typeof data === 'string') {
            return data;
        }

        if (data && typeof data === 'object') {
            const responseData = data as {
                detail?: string;
                message?: string;
                title?: string;
            };

            return (
                responseData.detail ??
                responseData.message ??
                responseData.title ??
                'Não foi possível excluir sua conta.'
            );
        }

        if (!error.response) {
            return 'Não foi possível conectar ao servidor. Tente novamente.';
        }
    }

    return 'Ocorreu um erro ao excluir sua conta. Tente novamente.';
}

function obterCaminhoDeRetorno(state: unknown): string {
    if (typeof state !== 'object' || state === null || !('returnTo' in state)) {
        return paths.home;
    }

    const returnTo = state.returnTo;

    return typeof returnTo === 'string' &&
        returnTo.startsWith('/') &&
        !returnTo.startsWith('//') &&
        returnTo !== paths.profileEdit
        ? returnTo
        : paths.home;
}

export default function EditProfilePage() {
    useDocumentTitle('Editar perfil');

    const navigate = useNavigate();
    const routeLocation = useRouteLocation();
    const caminhoDeRetorno = obterCaminhoDeRetorno(routeLocation.state);

    const { usuario, atualizarPerfil, excluirConta, loading: authLoading } = useAuth();

    const { success, error: showError } = useToast();

    const [avatarPreviewOverride, setAvatarPreviewOverride] = useState<string | null>(null);
    const [avatarModalOpen, setAvatarModalOpen] = useState(false);

    const [form, setForm] = useState<ProfileForm | null>(null);

    const [genderOverride, setGenderOverride] = useState<Gender | null>(null);
    const [error, setError] = useState('');
    const [isSaving, setIsSaving] = useState(false);

    const [deletePopupOpen, setDeletePopupOpen] = useState(false);
    const [isDeleting, setIsDeleting] = useState(false);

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

    const [coordinates, setCoordinates] = useState<{
        latitude: number | null;
        longitude: number | null;
    } | null>(null);

    const currentForm: ProfileForm = form ?? {
        name: usuario?.nome ?? '',
        email: usuario?.email ?? '',
        birthDate: usuario?.dataNascimento ?? '',
        cep: usuario?.cep ?? '',
        state: usuario?.estado ?? '',
        city: usuario?.cidade ?? '',
    };

    const gender = genderOverride ?? converterGeneroParaFormulario(usuario?.genero ?? null);

    const avatarPreview =
        avatarPreviewOverride ??
        avatarOptions.find((avatar) => avatar.id === usuario?.avatarId)?.src ??
        avatarTemplate;

    useEffect(() => {
        if (usuario?.estado) {
            void loadMunicipalities(usuario.estado);
        }
    }, [usuario?.estado, loadMunicipalities]);

    function handleChange(field: keyof ProfileForm, value: string) {
        setForm((previous) => ({
            ...(previous ?? currentForm),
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

        setCoordinates({
            latitude: null,
            longitude: null,
        });

        clearAddress();
        clearError();
    }

    async function handleCepBlur() {
        if (currentForm.cep.replace(/\D/g, '').length !== 8) {
            return;
        }

        const result = await searchCep(currentForm.cep);

        if (!result) return;

        setCoordinates({
            latitude: result.latitude ?? null,
            longitude: result.longitude ?? null,
        });

        setForm((previous) => ({
            ...(previous ?? currentForm),
            state: result.uf,
            city: '',
        }));

        await loadMunicipalities(result.uf);
    }
    async function handleStateChange(uf: string) {
        handleChange('state', uf);
        await loadMunicipalities(uf);
    }

    function handleGenderChange(value: string) {
        setGenderOverride(value as Gender);
        setError('');
    }

    function handleCancel() {
        navigate(caminhoDeRetorno);
    }

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        if (isSaving || isDeleting) return;

        if (!usuario) {
            setError('Não foi possível identificar o usuário autenticado.');
            return;
        }

        if (currentForm.name.trim().split(/\s+/).length < 2) {
            setError('Informe seu nome completo.');
            return;
        }

        if (!gender) {
            setError('Selecione uma opção de gênero para continuar.');
            return;
        }

        if (!currentForm.state || !currentForm.city) {
            setError('Informe seu estado e município.');
            return;
        }

        const selectedAvatar = avatarOptions.find((avatar) => avatar.src === avatarPreview);

        if (!selectedAvatar) {
            setError('Não foi possível identificar o avatar selecionado.');
            return;
        }

        const dados: AtualizarPerfilRequest = {
            nome: currentForm.name.trim(),
            email: currentForm.email.trim(),
            dataNascimento: currentForm.birthDate,
            cep: currentForm.cep || null,
            estado: currentForm.state || null,
            cidade: currentForm.city || null,
            latitude: coordinates ? coordinates.latitude : usuario.latitude,
            longitude: coordinates ? coordinates.longitude : usuario.longitude,
            genero: converterGeneroParaBackend(gender),
            avatarId: selectedAvatar.id,
        };

        setIsSaving(true);
        setError('');

        try {
            await atualizarPerfil(dados);

            success('Suas informações foram atualizadas com sucesso!', 'Perfil atualizado');

            navigate(caminhoDeRetorno);
        } catch (err) {
            showError(obterMensagemErro(err), 'Erro ao atualizar perfil');
        } finally {
            setIsSaving(false);
        }
    }

    async function handleDeleteAccount() {
        if (isDeleting || isSaving || !usuario) return;

        setIsDeleting(true);

        try {
            await excluirConta();

            success('Sua conta foi excluída permanentemente.', 'Conta excluída');

            navigate(paths.welcome);
        } catch (err) {
            showError(obterMensagemErroExclusao(err), 'Erro ao excluir conta');
        } finally {
            setIsDeleting(false);
        }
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
                        disabled={authLoading || !usuario || isDeleting}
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
                            disabled={isSaving || isDeleting}
                        >
                            Cancelar
                        </Button>

                        <Button
                            type="submit"
                            form="edit-profile-form"
                            variant="primary"
                            icon={<FiCheck />}
                            disabled={isSaving || isDeleting || authLoading || !usuario}
                        >
                            {isSaving ? 'Salvando...' : 'Salvar alterações'}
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
                                value={currentForm.name}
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
                                value={currentForm.email}
                                onChange={(event) => handleChange('email', event.target.value)}
                                required
                            />

                            <Input
                                label="Data de nascimento"
                                name="birthDate"
                                type="date"
                                icon={<FiCalendar />}
                                value={currentForm.birthDate}
                                onChange={(event) => handleChange('birthDate', event.target.value)}
                                required
                            />

                            <Input
                                label="CEP"
                                name="cep"
                                type="text"
                                placeholder="00000-000"
                                icon={<FiMapPin />}
                                value={currentForm.cep}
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
                                        value={currentForm.state}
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
                                        value={currentForm.city}
                                        onChange={(event) =>
                                            handleChange('city', event.target.value)
                                        }
                                        disabled={!currentForm.state || loadingMunicipalities}
                                        required
                                    >
                                        <option value="">
                                            {!currentForm.state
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

                        <div className="edit-profile-delete-section">
                            <button
                                type="button"
                                className="edit-profile-delete-button"
                                onClick={() => setDeletePopupOpen(true)}
                                disabled={isSaving || isDeleting || authLoading || !usuario}
                            >
                                <FiTrash2 aria-hidden="true" />
                                <span>Excluir minha conta</span>
                            </button>
                        </div>
                    </div>
                </div>
            </section>

            {avatarModalOpen && (
                <AvatarSelectionModal
                    avatars={avatarOptions}
                    currentAvatar={avatarPreview}
                    onClose={() => setAvatarModalOpen(false)}
                    onSave={(avatar) => {
                        setAvatarPreviewOverride(avatar);
                        setAvatarModalOpen(false);
                    }}
                />
            )}

            <ConfirmPopup
                aberto={deletePopupOpen}
                titulo="Excluir sua conta?"
                mensagem="Tem certeza de que deseja excluir sua conta? Essa ação é permanente e você perderá o acesso ao DARIO."
                textoCancelar="Manter minha conta"
                textoConfirmar="Excluir conta"
                onCancelar={() => setDeletePopupOpen(false)}
                onConfirmar={handleDeleteAccount}
                loading={isDeleting}
                variant="danger"
            />
        </main>
    );
}
