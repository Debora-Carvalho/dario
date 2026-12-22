import { Link } from 'react-router-dom';

import paths from '../../../../routes/paths';
import chatIcon from '../../../../assets/img/icon-dario-chat.png';

import './ChatButton.css';

export default function ChatButton() {
    return (
        <Link
            to={paths.chat}
            className="chat-button"
            aria-label="Entrar no DARIO Responde"
            title="Entrar no Chat"
        >
            <img src={chatIcon} alt="" aria-hidden="true" className="chat-button-icon" />

            <span className="chat-button-label">Entrar no Chat</span>
        </Link>
    );
}
