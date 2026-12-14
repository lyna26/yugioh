import "../assets/css/Card.css";
import { getStrategy } from "./strategies/StrategyFactory";

export default function CardSearchResult({ card, onDrag, onAdd, count = 0 }) {
    const strategy = getStrategy(card.type);

    return (
        <div
            className="search-card"
            draggable={true}
            title="Drag the card into the deck or double-click to add it"
            onDoubleClick={() => onAdd && onAdd(card.id)}
            onDragStart={(e) => {
                e.dataTransfer.setData("card", JSON.stringify(card));
                e.dataTransfer.effectAllowed = "copy";
                if (onDrag) onDrag(card);
            }}
        >
            <img
                src={card.imageUrlSmall ?? card.imageUrl}
                alt={`Card: ${card.name}`}
                className="search-card-thumb"
                loading="lazy"
            />

            <div className="search-card-info">
                <span className="search-card-name">{card.name}</span>
                <span className="search-card-type">{card.type}</span>
                <div className="search-card-strategy">
                    {strategy.render(card)}
                </div>
            </div>

            {count > 0 && (
                <span
                    className="search-card-count"
                    title={`${count} ${count === 1 ? "copy" : "copies"} already in the deck`}
                >
                    ×{count}
                </span>
            )}

            <span className="search-card-drag" aria-hidden="true">
                ⋮⋮
            </span>
        </div>
    );
}
