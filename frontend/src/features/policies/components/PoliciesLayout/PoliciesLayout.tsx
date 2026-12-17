import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';
import { FiArrowLeft, FiArrowUpRight } from 'react-icons/fi';

import paths from '../../../../routes/paths';
import darioIcon from '../../../../assets/logo/dario-icon.png';
import Footer from '../../../../components/layout/Footer/Footer';

import './PoliciesLayout.css';

interface PolicySection {
    id: string;
    title: string;
}

interface PoliciesLayoutProps {
    title: string;
    description: string;
    updatedAt: string;
    sections: PolicySection[];
    children: ReactNode;
}

export default function PoliciesLayout({
    title,
    description,
    updatedAt,
    sections,
    children,
}: PoliciesLayoutProps) {
    return (
        <main className="policies-page">
            <div className="policies-container">
                <header className="policies-header">
                    <Link to={paths.home} className="policies-back-link">
                        <FiArrowLeft aria-hidden="true" />
                        Voltar ao início
                    </Link>
                </header>

                <div className="policies-intro">
                    <div className="policies-intro-content">
                        <h1>{title}</h1>
                        <p className="policies-description">{description}</p>
                        <span className="policies-updated">Última atualização: {updatedAt}</span>
                    </div>

                    <img src={darioIcon} alt="" className="policies-mascot" aria-hidden="true" />
                </div>

                <div className="policies-content">
                    <aside className="policies-sidebar">
                        <span className="policies-sidebar-title">Nesta página</span>

                        <nav aria-label="Seções do documento">
                            {sections.map((section, index) => (
                                <a
                                    key={section.id}
                                    href={`#${section.id}`}
                                    className="policies-sidebar-link"
                                >
                                    <span>{String(index + 1).padStart(2, '0')}</span>
                                    {section.title}
                                    <FiArrowUpRight aria-hidden="true" />
                                </a>
                            ))}
                        </nav>
                    </aside>

                    <article className="policies-document">{children}</article>
                </div>

                <div className="policies-footer-container">
                    <Footer />
                </div>
            </div>
        </main>
    );
}
