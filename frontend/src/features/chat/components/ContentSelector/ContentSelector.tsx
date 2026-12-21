import { FiBookOpen, FiChevronRight, FiShield } from 'react-icons/fi';

import type { ConteudoEducativo, TipoConteudoEducativo } from '../../../../types/chat.types';

import './ContentSelector.css';

interface ContentSelectorProps {
    tipoSelecionado: TipoConteudoEducativo | null;
    onSelectType: (tipo: TipoConteudoEducativo) => void;
    conteudos: ConteudoEducativo[];
    onSelectContent: (conteudo: ConteudoEducativo) => void;
    iniciando: boolean;
}

export default function ContentSelector({
    tipoSelecionado,
    onSelectType,
    conteudos,
    onSelectContent,
    iniciando,
}: ContentSelectorProps) {
    return (
        <section className="content-selector">
            <div className="content-selector-intro">
                <span className="content-selector-eyebrow">APRENDA COM O DARIO</span>

                <h2>Sobre o que vamos conversar hoje?</h2>

                <p>
                    Escolha um tema e descubra informações importantes para cuidar melhor da sua
                    saúde.
                </p>
            </div>

            <div className="content-category-grid">
                <button
                    type="button"
                    className={`content-category-card ${
                        tipoSelecionado === 'MITOS_E_VERDADES' ? 'selected' : ''
                    }`}
                    onClick={() => onSelectType('MITOS_E_VERDADES')}
                >
                    <span className="content-category-icon">
                        <FiBookOpen aria-hidden="true" />
                    </span>

                    <span className="content-category-info">
                        <strong>Mitos e Verdades</strong>
                        <small>Descubra o que é fato e o que é mito.</small>
                    </span>

                    <FiChevronRight className="content-category-arrow" />
                </button>

                <button
                    type="button"
                    className={`content-category-card ${
                        tipoSelecionado === 'PREVENCAO' ? 'selected' : ''
                    }`}
                    onClick={() => onSelectType('PREVENCAO')}
                >
                    <span className="content-category-icon">
                        <FiShield aria-hidden="true" />
                    </span>

                    <span className="content-category-info">
                        <strong>Prevenção e Saúde</strong>
                        <small>Aprenda hábitos para cuidar de você.</small>
                    </span>

                    <FiChevronRight className="content-category-arrow" />
                </button>
            </div>

            {tipoSelecionado && (
                <div className="content-list-section">
                    <div className="content-list-heading">
                        <h3>
                            {tipoSelecionado === 'MITOS_E_VERDADES'
                                ? 'Mitos e Verdades'
                                : 'Prevenção e Saúde'}
                        </h3>

                        <span>{conteudos.length} conteúdos</span>
                    </div>

                    {conteudos.length === 0 ? (
                        <div className="content-empty">
                            <p>Nenhum conteúdo disponível nesta categoria no momento.</p>
                        </div>
                    ) : (
                        <div className="content-list">
                            {conteudos.map((conteudo) => (
                                <button
                                    key={conteudo.id}
                                    type="button"
                                    className="content-item"
                                    disabled={iniciando}
                                    onClick={() => onSelectContent(conteudo)}
                                >
                                    <span className="content-item-info">
                                        <strong>{conteudo.titulo}</strong>

                                        {conteudo.descricao && <small>{conteudo.descricao}</small>}
                                    </span>

                                    <FiChevronRight aria-hidden="true" />
                                </button>
                            ))}
                        </div>
                    )}
                </div>
            )}
        </section>
    );
}
