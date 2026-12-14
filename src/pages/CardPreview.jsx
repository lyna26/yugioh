import "../assets/css/CardPreview.css";

const PLACEHOLDER_IMAGE = "https://duelingnexus.com/assets/images/cover.png";

function statsFor(card) {
    const stats = [];

    if (card.attribute) stats.push({ label: card.attribute });
    if (card.race) stats.push({ label: card.race });
    if (card.level != null) stats.push({ label: `★ ${card.level}` });
    if (card.atk != null) stats.push({ label: `ATK ${card.atk}` });
    if (card.def != null) stats.push({ label: `DEF ${card.def}` });
    if (card.linkVal != null) stats.push({ label: `LINK ${card.linkVal}` });
    if (card.scale != null) stats.push({ label: `Scale ${card.scale}` });

    if (card.banlistInfo && card.banlistInfo !== "NO_LIMITED") {
        stats.push({ label: card.banlistInfo, tone: "ban" });
    }

    return stats;
}

export default function CardPreview({ card }) {
    const imageUrl = card?.imageUrl || card?.imageUrlSmall || PLACEHOLDER_IMAGE;

    return (
        <div className="card-preview">
            <div className="card-preview-image-wrap">
                <img
                    className="card-preview-image"
                    src={imageUrl}
                    alt={card?.name ?? "No card selected"}
                />
            </div>

            {card ? (
                <>
                    <h2 className="card-preview-name">{card.name}</h2>
                    <p className="card-preview-type">{card.type}</p>

                    <div className="card-preview-stats">
                        {statsFor(card).map((stat) => (
                            <span
                                key={`${stat.label}-${stat.tone ?? "default"}`}
                                className={`card-preview-chip${
                                    stat.tone ? ` is-${stat.tone}` : ""
                                }`}
                            >
                                {stat.label}
                            </span>
                        ))}
                    </div>

                    <p className="card-preview-description">
                        {card.description}
                    </p>
                </>
            ) : (
                <p className="card-preview-hint">
                    Hover a card to display its details.
                </p>
            )}
        </div>
    );
}
