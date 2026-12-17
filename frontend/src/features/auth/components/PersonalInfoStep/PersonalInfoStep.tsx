import { useState } from 'react';
import { FiCalendar, FiMapPin, FiMap, FiChevronDown } from 'react-icons/fi';

import Input from '../../../../components/ui/Input/Input';

import './PersonalInfoStep.css';

export default function PersonalInfoStep() {
    const [birthDate, setBirthDate] = useState('');
    const [cep, setCep] = useState('');
    const [state, setState] = useState('');
    const [city, setCity] = useState('');

    return (
        <div className="personal-info-step">
            <div className="personal-info-step__fields">
                <Input
                    label="Data de nascimento"
                    name="birthDate"
                    type="date"
                    icon={<FiCalendar />}
                    value={birthDate}
                    onChange={(event) => setBirthDate(event.target.value)}
                />

                <Input
                    label="CEP"
                    name="cep"
                    type="text"
                    placeholder="00000-000"
                    icon={<FiMapPin />}
                    value={cep}
                    onChange={(event) => setCep(event.target.value)}
                    maxLength={9}
                    inputMode="numeric"
                />

                <div className="personal-info-step__select-group">
                    <label htmlFor="state">Estado (UF)</label>

                    <div className="personal-info-step__select-wrapper">
                        <FiMap className="personal-info-step__select-icon" />

                        <select
                            id="state"
                            name="state"
                            value={state}
                            onChange={(event) => {
                                setState(event.target.value);
                                setCity('');
                            }}
                        >
                            <option value="">Selecione seu estado</option>
                            <option value="SP">São Paulo</option>
                            <option value="RJ">Rio de Janeiro</option>
                            <option value="MG">Minas Gerais</option>
                            <option value="PR">Paraná</option>
                            <option value="SC">Santa Catarina</option>
                            <option value="RS">Rio Grande do Sul</option>
                        </select>

                        <FiChevronDown className="personal-info-step__select-arrow" />
                    </div>
                </div>

                <div className="personal-info-step__select-group">
                    <label htmlFor="city">Município</label>

                    <div className="personal-info-step__select-wrapper">
                        <FiMapPin className="personal-info-step__select-icon" />

                        <select
                            id="city"
                            name="city"
                            value={city}
                            onChange={(event) => setCity(event.target.value)}
                            disabled={!state}
                        >
                            <option value="">
                                {state ? 'Selecione seu município' : 'Selecione primeiro o estado'}
                            </option>
                        </select>

                        <FiChevronDown className="personal-info-step__select-arrow" />
                    </div>
                </div>
            </div>
        </div>
    );
}
