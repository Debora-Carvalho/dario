import { useState } from 'react';
import { FiChevronDown } from 'react-icons/fi';

import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import PoliciesLayout from '../../components/PoliciesLayout/PoliciesLayout';

import { helpTopics } from '../../data/helpData';

import './HelpPage.css';

export default function HelpPage() {
    useDocumentTitle('Central de Ajuda');

    const [openQuestion, setOpenQuestion] = useState<string | null>(null);

    const sections = helpTopics.map((topic) => ({
        id: topic.id,
        title: topic.title,
    }));

    function toggleQuestion(questionId: string) {
        setOpenQuestion((previous) => (previous === questionId ? null : questionId));
    }

    return (
        <PoliciesLayout
            title="Central de Ajuda"
            description="Encontre respostas para suas dúvidas e descubra como aproveitar melhor os recursos do DARIO."
            updatedAt="17 de dezembro de 2026"
            sections={sections}
        >
            <div className="help-document">
                {helpTopics.map((topic, index) => (
                    <section key={topic.id} id={topic.id} className="help-topic">
                        <div className="help-topic-header">
                            <span className="help-topic-number">
                                {String(index + 1).padStart(2, '0')}
                            </span>

                            <div>
                                <h2>{topic.title}</h2>
                                <p>{topic.description}</p>
                            </div>
                        </div>

                        <div className="help-questions-grid">
                            {topic.questions.map((question) => {
                                const isOpen = openQuestion === question.id;

                                return (
                                    <article
                                        key={question.id}
                                        className={`help-question-card ${isOpen ? 'is-open' : ''}`}
                                    >
                                        <button
                                            type="button"
                                            className="help-question-trigger"
                                            onClick={() => toggleQuestion(question.id)}
                                            aria-expanded={isOpen}
                                            aria-controls={`answer-${question.id}`}
                                        >
                                            <span>{question.question}</span>

                                            <span className="help-question-icon">
                                                <FiChevronDown aria-hidden="true" />
                                            </span>
                                        </button>

                                        {isOpen && (
                                            <div
                                                id={`answer-${question.id}`}
                                                className="help-question-answer"
                                            >
                                                <p>{question.answer}</p>
                                            </div>
                                        )}
                                    </article>
                                );
                            })}
                        </div>
                    </section>
                ))}
            </div>
        </PoliciesLayout>
    );
}
