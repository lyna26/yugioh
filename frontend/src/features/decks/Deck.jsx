import { useState } from "react";

const SECTION_ORDER = ["MAIN", "EXTRA", "SIDE"];
const MAX_COPIES_PER_CARD = 3;

const SECTION_TYPES = {
    MAIN: ["MONSTER", "RITUAL", "SPELL", "TRAP"],
    EXTRA: ["FUSION", "SYNCHRO", "XYZ", "LINK"],
    SIDE: ["MONSTER", "RITUAL", "SPELL", "TRAP"],
};

const TYPE_META = {
    MONSTER: { icon: "monster", label: "Monsters" },
    SPELL: { icon: "spell", label: "Spells" },
    TRAP: { icon: "trap", label: "Traps" },
    RITUAL: { icon: "ritual", label: "Ritual" },
    FUSION: { icon: "fusion", label: "Fusion" },
    SYNCHRO: { icon: "synchro", label: "Synchro" },
    XYZ: { icon: "xyz", label: "Xyz" },
    LINK: { icon: "link", label: "Link" },
};

function cardType(card) {
    return (card?.type ?? "").toLowerCase();
}

function isRitualMonster(card) {
    const type = cardType(card);
    return type.includes("monster") && type.includes("ritual");
}

function matchesType(card, key) {
    const type = cardType(card);

    switch (key) {
        case "MONSTER":
            return type.includes("monster") && !isRitualMonster(card);
        case "SPELL":
            return type.includes("spell");
        case "TRAP":
            return type.includes("trap");
        case "RITUAL":
            return isRitualMonster(card);
        case "FUSION":
            return type.includes("fusion");
        case "SYNCHRO":
            return type.includes("synchro");
        case "XYZ":
            return type.includes("xyz");
        case "LINK":
            return type.includes("link");
        default:
            return false;
    }
}

function groupCards(cards) {
    const groups = [];
    const indexById = new Map();

    (cards ?? []).forEach((card) => {
        const key = card?.id ?? null;

        if (key != null && indexById.has(key)) {
            groups[indexById.get(key)].count += 1;
            return;
        }

        if (key != null) {
            indexById.set(key, groups.length);
        }

        groups.push({ card, count: 1 });
    });

    return groups;
}

// Mirrors the backend DeckSectionType limits (MAIN 60, EXTRA 15, SIDE 15).
// Used as a fallback when the deck payload does not expose maxCard.
const SECTION_LIMITS = {
    MAIN: 60,
    EXTRA: 15,
    SIDE: 15,
};

function sectionMax(section) {
    if (section && section.maxCard != null) {
        return section.maxCard;
    }

    return SECTION_LIMITS[section?.type] ?? Number.POSITIVE_INFINITY;
}

export default function Deck({ deck, onHoverCard, onAddCard, onRemoveCard }) {
    const [dragSection, setDragSection] = useState(null);

    if (!deck) {
        return null;
    }

    const sections = [...(deck.sections ?? [])].sort(
        (a, b) => SECTION_ORDER.indexOf(a.type) - SECTION_ORDER.indexOf(b.type)
    );

    const handleDrop = (e, sectionType) => {
        e.preventDefault();
        e.stopPropagation();
        setDragSection(null);

        let card;
        try {
            card = JSON.parse(e.dataTransfer.getData("card"));
        } catch {
            return;
        }

        if (!card || card.id == null) {
            return;
        }

        const targetSection = sections.find((s) => s.type === sectionType);

        // A full section cannot receive another card.
        if (!targetSection || (targetSection.cards?.length ?? 0) >= sectionMax(targetSection)) {
            return;
        }

        if (onAddCard) {
            onAddCard(deck.id, card.id, sectionType);
        }
    };

    const handleDragLeave = (e, sectionType) => {
        if (!e.currentTarget.contains(e.relatedTarget)) {
            setDragSection((current) =>
                current === sectionType ? null : current
            );
        }
    };

    const handleRightClick = (e, card) => {
        e.preventDefault();

        if (onRemoveCard && card && card.id != null) {
            onRemoveCard(deck.id, card.id);
        }
    };

    return (
        <div className="deck">
            {sections.map((section, sectionIndex) => {
                const cards = section.cards ?? [];
                const groups = groupCards(cards);
                const count = cards.length;
                const max = sectionMax(section);
                const isFull = count >= max;
                const types = SECTION_TYPES[section.type] ?? [
                    "MONSTER",
                    "SPELL",
                    "TRAP",
                ];

                const typeCounts = types.reduce((counts, key) => {
                    counts[key] = cards.filter((card) =>
                        matchesType(card, key)
                    ).length;
                    return counts;
                }, {});

                return (
                    <section
                        key={section.type ?? sectionIndex}
                        className={`deck-section deck-section-${(
                            section.type ?? ""
                        ).toLowerCase()}${isFull ? " is-full" : ""}${
                            dragSection === section.type ? " is-dragover" : ""
                        }`}
                        title={
                            isFull
                                ? `Section ${section.type} is full (max ${max})`
                                : `Drop a card into ${section.type}`
                        }
                        onDragOver={(e) => {
                            if (isFull) {
                                return;
                            }
                            e.preventDefault();
                            setDragSection(section.type);
                        }}
                        onDragLeave={(e) => handleDragLeave(e, section.type)}
                        onDrop={(e) => handleDrop(e, section.type)}
                    >
                        <header className="deck-section-header">
                            <span className="deck-section-title">
                                <span className="deck-section-name">
                                    {section.type}
                                </span>
                                <span className="deck-section-total">
                                    [{count}/{max}]
                                </span>
                            </span>

                            <div className="deck-section-types">
                                {types
                                    .filter((key) => (typeCounts[key] ?? 0) > 0)
                                    .map((key) => {
                                        const meta = TYPE_META[key];

                                        return (
                                            <span
                                                key={key}
                                                className="deck-type-count"
                                                title={`${meta.label} : ${
                                                    typeCounts[key] ?? 0
                                                }`}
                                            >
                                                <span
                                                    className={`deck-type-icon deck-type-icon-${meta.icon}`}
                                                    aria-hidden="true"
                                                />
                                                <span>
                                                    [{typeCounts[key] ?? 0}]
                                                </span>
                                            </span>
                                        );
                                    })}
                            </div>
                        </header>

                        <div className="deck-card-grid">
                            {groups.length > 0 ? (
                                groups.map(({ card, count: copies }, index) => (
                                    <div
                                        key={`${section.type}-${
                                            card?.id ?? "invalid"
                                        }-${index}`}
                                        className="deck-card-tile"
                                        title={
                                            card
                                                ? `${card.name} — right-click to remove one copy`
                                                : "Invalid card"
                                        }
                                        onMouseEnter={() =>
                                            card && onHoverCard && onHoverCard(card)
                                        }
                                        onMouseLeave={() =>
                                            card && onHoverCard && onHoverCard(null)
                                        }
                                        onClick={() =>
                                            card && onHoverCard && onHoverCard(card)
                                        }
                                        onContextMenu={(e) =>
                                            handleRightClick(e, card)
                                        }
                                    >
                                        {card ? (
                                            <>
                                                <img
                                                    className="deck-card-image"
                                                    src={
                                                        card.imageUrlSmall ??
                                                        card.imageUrl
                                                    }
                                                    alt={card.name}
                                                    loading="lazy"
                                                />
                                                <span
                                                    className={`deck-card-copies ${
                                                        copies <=
                                                        MAX_COPIES_PER_CARD
                                                            ? "is-valid"
                                                            : "is-invalid"
                                                    }`}
                                                >
                                                    ×{copies}
                                                </span>
                                            </>
                                        ) : (
                                            <span className="deck-card-invalid">
                                                ?
                                            </span>
                                        )}
                                    </div>
                                ))
                            ) : isFull ? (
                                <p className="deck-empty">
                                    Section full (max {max})
                                </p>
                            ) : (
                                <p className="deck-empty">
                                    Drop a card here
                                </p>
                            )}
                        </div>
                    </section>
                );
            })}
        </div>
    );
}
