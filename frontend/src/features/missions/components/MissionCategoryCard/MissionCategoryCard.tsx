import { Link } from 'react-router-dom';

import { FiArrowUpRight } from 'react-icons/fi';

import './MissionCategoryCard.css';

interface MissionCategoryCardProps {
    title: string;
    description: string;
    image: string;
    imageAlt: string;
    action: string;
    to: string;
}

export default function MissionCategoryCard({
    title,
    description,
    image,
    imageAlt,
    action,
    to,
}: MissionCategoryCardProps) {
    return (
        <Link to={to} className="mission-category-card">
            <div className="mission-category-card-image">
                <img src={image} alt={imageAlt} />
            </div>

            <div className="mission-category-card-content">
                <h2>{title}</h2>

                <p>{description}</p>

                <span className="mission-category-card-action">
                    {action}
                    <FiArrowUpRight aria-hidden="true" />
                </span>
            </div>
        </Link>
    );
}
