import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import PoliciesLayout from '../../components/PoliciesLayout/PoliciesLayout';

import './PrivacyPage.css';

const sections = [
    { id: 'introducao', title: 'Introdução' },
    { id: 'dados-coletados', title: 'Dados tratados' },
    { id: 'finalidade', title: 'Finalidade do tratamento' },
    { id: 'armazenamento', title: 'Armazenamento e segurança' },
    { id: 'compartilhamento', title: 'Compartilhamento de dados' },
    { id: 'direitos', title: 'Direitos dos usuários' },
    { id: 'alteracoes-contato', title: 'Alterações e contato' },
];

export default function PrivacyPage() {
    useDocumentTitle('Política de Privacidade');

    return (
        <PoliciesLayout
            title="Política de Privacidade"
            description="Entenda como os dados pessoais são tratados e quais cuidados orientam a privacidade no DARIO."
            updatedAt="17 de dezembro de 2026"
            sections={sections}
        >
            <section id="introducao">
                <h2>1. Introdução</h2>
                <p>
                    A privacidade dos usuários é importante para o DARIO. Esta Política de
                    Privacidade tem como objetivo explicar como os dados pessoais podem ser tratados
                    durante a utilização da plataforma.
                </p>
                <p>
                    O tratamento de dados deverá observar a legislação aplicável, especialmente a
                    Lei Geral de Proteção de Dados Pessoais (Lei nº 13.709/2018 — LGPD).
                </p>
            </section>

            <section id="dados-coletados">
                <h2>2. Dados tratados</h2>
                <p>
                    Conforme as funcionalidades utilizadas e a implementação da plataforma, poderão
                    ser tratados dados como:
                </p>
                <ul>
                    <li>Dados de identificação e cadastro, como nome e e-mail;</li>
                    <li>Informações de perfil e preferências de utilização;</li>
                    <li>Registros de missões, desafios e atividades realizadas;</li>
                    <li>Registros de hábitos, como consumo de água e atividades físicas;</li>
                    <li>Registros de utilização de funcionalidades de autocuidado e meditação;</li>
                    <li>Informações técnicas necessárias ao funcionamento da plataforma.</li>
                </ul>
                <p>
                    A coleta deverá ser limitada aos dados necessários para as finalidades
                    informadas ao usuário.
                </p>
            </section>

            <section id="finalidade">
                <h2>3. Finalidade do tratamento</h2>
                <p>Os dados pessoais poderão ser utilizados para:</p>
                <ul>
                    <li>Permitir o cadastro, autenticação e gerenciamento da conta;</li>
                    <li>Disponibilizar as funcionalidades da plataforma;</li>
                    <li>Registrar o progresso em missões e desafios;</li>
                    <li>Apresentar indicadores individuais de hábitos e atividades;</li>
                    <li>Produzir indicadores coletivos de utilização, de forma agregada;</li>
                    <li>Melhorar a experiência, a segurança e o funcionamento do DARIO.</li>
                </ul>
                <p>
                    Cada finalidade deverá possuir uma hipótese legal adequada, conforme a LGPD, e
                    ser informada de maneira clara ao usuário.
                </p>
            </section>

            <section id="armazenamento">
                <h2>4. Armazenamento e segurança</h2>
                <p>
                    O DARIO deverá adotar medidas técnicas e administrativas adequadas para proteger
                    os dados pessoais contra acessos não autorizados, perda, alteração ou qualquer
                    forma de tratamento inadequado ou ilícito.
                </p>
                <p>
                    Os dados deverão ser armazenados pelo período necessário para cumprir as
                    finalidades do tratamento ou atender às obrigações legais aplicáveis.
                </p>
            </section>

            <section id="compartilhamento">
                <h2>5. Compartilhamento de dados</h2>
                <p>
                    Os dados pessoais não devem ser disponibilizados publicamente sem uma
                    justificativa legal adequada. Quando necessário, poderão ser compartilhados com
                    prestadores de serviços envolvidos na operação da plataforma, respeitando as
                    finalidades informadas e as medidas de proteção aplicáveis.
                </p>
                <p>
                    Indicadores coletivos do DARIO deverão ser apresentados de forma agregada,
                    evitando a identificação individual dos usuários.
                </p>
            </section>

            <section id="direitos">
                <h2>6. Direitos dos usuários</h2>
                <p>
                    Nos termos da LGPD, os titulares de dados pessoais possuem direitos que podem
                    incluir:
                </p>
                <ul>
                    <li>Confirmação da existência de tratamento de dados;</li>
                    <li>Acesso aos dados pessoais tratados;</li>
                    <li>Correção de dados incompletos, inexatos ou desatualizados;</li>
                    <li>Solicitação de anonimização, bloqueio ou eliminação, quando aplicável;</li>
                    <li>Informações sobre compartilhamento de dados;</li>
                    <li>Revogação do consentimento, quando essa for a hipótese legal utilizada.</li>
                </ul>
                <p>
                    O exercício desses direitos deverá ocorrer pelos canais de atendimento que forem
                    disponibilizados pelo responsável pelo tratamento.
                </p>
            </section>

            <section id="alteracoes-contato">
                <h2>7. Alterações e contato</h2>
                <p>
                    Esta Política de Privacidade poderá ser atualizada em razão de mudanças nas
                    funcionalidades, nas práticas de tratamento de dados ou na legislação aplicável.
                </p>
                <p>
                    A versão vigente estará disponível nesta página, com indicação da data de sua
                    última atualização.
                </p>
                <p>
                    Para exercer direitos relacionados aos dados pessoais ou esclarecer dúvidas, o
                    usuário deverá utilizar os canais oficiais de contato do DARIO.
                </p>
            </section>
        </PoliciesLayout>
    );
}
