import useDocumentTitle from '../../../../hooks/useDocumentTitle';
import PoliciesLayout from '../../components/PoliciesLayout/PoliciesLayout';

import './TermsPage.css';

const sections = [
    { id: 'sobre-o-dario', title: 'Sobre o DARIO' },
    { id: 'cadastro-e-conta', title: 'Cadastro e conta' },
    { id: 'uso-da-plataforma', title: 'Uso da plataforma' },
    { id: 'conteudo-do-usuario', title: 'Conteúdo dos usuários' },
    { id: 'responsabilidades', title: 'Responsabilidades' },
    { id: 'alteracoes-e-contato', title: 'Alterações e contato' },
];

export default function TermsPage() {
    useDocumentTitle('Termos e Condições de uso');

    return (
        <PoliciesLayout
            title="Termos de Uso"
            description="Conheça as condições e orientações para utilizar a plataforma DARIO."
            updatedAt="17 de dezembro de 2026"
            sections={sections}
        >
            <section id="sobre-o-dario">
                <h2>1. Sobre o DARIO</h2>
                <p>
                    O DARIO é uma plataforma digital voltada à promoção de hábitos saudáveis,
                    educação em saúde e incentivo ao autocuidado. Por meio de recursos interativos e
                    atividades gamificadas, a plataforma busca estimular pequenas atitudes que
                    contribuam para o bem-estar dos usuários.
                </p>
                <p>
                    As informações e atividades disponibilizadas possuem caráter educativo e
                    informativo. O DARIO não substitui consultas, diagnósticos, tratamentos ou
                    orientações de profissionais de saúde.
                </p>
            </section>

            <section id="cadastro-e-conta">
                <h2>2. Cadastro e conta</h2>
                <p>
                    Para utilizar funcionalidades que exigem identificação, poderá ser necessário
                    criar uma conta e fornecer informações solicitadas durante o cadastro.
                </p>
                <p>
                    O usuário deve fornecer informações verdadeiras e manter seus dados de acesso
                    protegidos, sendo responsável pelas atividades realizadas por meio de sua conta,
                    observadas as responsabilidades previstas na legislação aplicável.
                </p>
            </section>

            <section id="uso-da-plataforma">
                <h2>3. Uso da plataforma</h2>
                <p>
                    Ao utilizar o DARIO, o usuário compromete-se a utilizar os recursos de maneira
                    responsável, respeitosa e de acordo com a legislação vigente.
                </p>
                <p>Entre as funcionalidades disponíveis ou previstas estão:</p>
                <ul>
                    <li>Missões e atividades relacionadas a hábitos saudáveis;</li>
                    <li>Registro de atividades físicas e hábitos de autocuidado;</li>
                    <li>Sessões de meditação guiada;</li>
                    <li>Consulta a espaços públicos e serviços de saúde;</li>
                    <li>Criação e participação em eventos e desafios;</li>
                    <li>Compartilhamento de exercícios e outros conteúdos permitidos.</li>
                </ul>
                <p>
                    A disponibilidade de funcionalidades poderá variar conforme a versão da
                    plataforma.
                </p>
            </section>

            <section id="conteudo-do-usuario">
                <h2>4. Conteúdo dos usuários</h2>
                <p>
                    Algumas funcionalidades podem permitir que os usuários cadastrem exercícios,
                    eventos, desafios e outros conteúdos.
                </p>
                <p>
                    O usuário é responsável pelo conteúdo que publica e deve garantir que ele seja
                    lícito, respeitoso e não viole direitos de terceiros.
                </p>
                <p>
                    Conteúdos públicos poderão ser visualizados por outros usuários, conforme as
                    opções de visibilidade disponibilizadas pela plataforma. Conteúdos privados
                    devem respeitar as configurações de acesso definidas pelo usuário.
                </p>
            </section>

            <section id="responsabilidades">
                <h2>5. Responsabilidades</h2>
                <p>
                    O usuário deve considerar suas próprias condições e limitações ao realizar
                    atividades físicas ou outras práticas sugeridas pela plataforma. Em caso de
                    dúvidas ou restrições, deve buscar orientação de um profissional qualificado.
                </p>
                <p>
                    O DARIO busca disponibilizar informações úteis e recursos de apoio ao
                    autocuidado, mas não garante resultados específicos relacionados à saúde ou ao
                    bem-estar.
                </p>
            </section>

            <section id="alteracoes-e-contato">
                <h2>6. Alterações e contato</h2>
                <p>
                    Estes Termos de Uso poderão ser atualizados para refletir mudanças na
                    plataforma, em suas funcionalidades ou nas exigências legais aplicáveis.
                </p>
                <p>
                    A versão vigente deverá permanecer disponível nesta página, acompanhada da
                    respectiva data de atualização.
                </p>
                <p>
                    Em caso de dúvidas sobre estes termos, o usuário poderá utilizar os canais de
                    contato oficiais disponibilizados pelo DARIO.
                </p>
            </section>
        </PoliciesLayout>
    );
}
