import React, { useMemo, useState } from "react";
import { searchCards } from "@/shared/api";
import Card from "./CardSearchResult";

// Mirrors the backend CardType enum: MONSTER, SPELL, TRAP.
const CARD_TYPES = [
    { value: "ALL", label: "All cards" },
    { value: "MONSTER", label: "Monster" },
    { value: "SPELL", label: "Spell" },
    { value: "TRAP", label: "Trap" },
];

// Mirrors the backend CardAttribute enum order.
const ATTRIBUTES = ["DARK", "DIVINE", "LIGHT", "EARTH", "FIRE", "WIND", "WATER"];
const LEVELS = Array.from({ length: 12 }, (_, index) => index + 1);

// Mirrors the backend SpellType enum (quick-play values are normalized).
const SPELL_TYPES = [
    { value: "NORMAL", label: "Normal" },
    { value: "FIELD", label: "Field" },
    { value: "CONTINUOUS", label: "Continuous" },
    { value: "EQUIP", label: "Equip" },
    { value: "RITUAL", label: "Ritual" },
    { value: "QUICKPLAY", label: "Quick-Play" },
];

// Mirrors the backend TrapType enum (its CONTINOUS typo is normalized).
const TRAP_TYPES = [
    { value: "NORMAL", label: "Normal" },
    { value: "CONTINUOUS", label: "Continuous" },
    { value: "COUNTER", label: "Counter" },
];

const SORTS = [
    { value: "NAME_ASC", label: "Name (A-Z)" },
    { value: "NAME_DESC", label: "Name (Z-A)" },
    { value: "ATK_DESC", label: "ATK (descending)" },
    { value: "ATK_ASC", label: "ATK (ascending)" },
    { value: "DEF_DESC", label: "DEF (descending)" },
    { value: "DEF_ASC", label: "DEF (ascending)" },
    { value: "LEVEL_DESC", label: "Level (descending)" },
    { value: "LEVEL_ASC", label: "Level (ascending)" },
];

const normalize = (value) => (value ?? "").toLowerCase();

function matchesSubType(card, subType) {
    const race = normalize(card.race).replace(/[^a-z]/g, "");
    return race === subType.toLowerCase();
}

function matchesCardType(card, cardType) {
    const type = normalize(card.type);

    switch (cardType) {
        case "MONSTER":
            return type.includes("monster");
        case "SPELL":
            return type.includes("spell");
        case "TRAP":
            return type.includes("trap");
        default:
            return true;
    }
}

function compareCards(sort) {
    switch (sort) {
        case "NAME_DESC":
            return (a, b) => (b.name ?? "").localeCompare(a.name ?? "");
        case "ATK_DESC":
            return (a, b) => (b.atk ?? -1) - (a.atk ?? -1);
        case "ATK_ASC":
            return (a, b) => (a.atk ?? Infinity) - (b.atk ?? Infinity);
        case "DEF_DESC":
            return (a, b) => (b.def ?? -1) - (a.def ?? -1);
        case "DEF_ASC":
            return (a, b) => (a.def ?? Infinity) - (b.def ?? Infinity);
        case "LEVEL_DESC":
            return (a, b) => (b.level ?? -1) - (a.level ?? -1);
        case "LEVEL_ASC":
            return (a, b) => (a.level ?? Infinity) - (b.level ?? Infinity);
        default:
            return (a, b) => (a.name ?? "").localeCompare(b.name ?? "");
    }
}

export default function CardSearcher({ onHoverCard, onAddCard, deckCounts }) {
    const [cardName, setCardName] = useState("");
    const [cards, setCards] = useState([]);
    const [error, setError] = useState(null);
    const [searched, setSearched] = useState(false);
    const [isLoading, setIsLoading] = useState(false);

    const [cardType, setCardType] = useState("ALL");
    const [attribute, setAttribute] = useState("ALL");
    const [level, setLevel] = useState("ALL");
    const [minAtk, setMinAtk] = useState("");
    const [minDef, setMinDef] = useState("");
    const [spellType, setSpellType] = useState("ALL");
    const [trapType, setTrapType] = useState("ALL");
    const [sort, setSort] = useState("NAME_ASC");

    const isMonsterFilter = cardType === "MONSTER";
    const isSpellFilter = cardType === "SPELL";
    const isTrapFilter = cardType === "TRAP";

    const filtersActive =
        cardType !== "ALL" ||
        (isMonsterFilter &&
            (attribute !== "ALL" ||
                level !== "ALL" ||
                minAtk !== "" ||
                minDef !== "")) ||
        (isSpellFilter && spellType !== "ALL") ||
        (isTrapFilter && trapType !== "ALL");

    const filteredCards = useMemo(() => {
        return cards
            .filter((card) => matchesCardType(card, cardType))
            .filter(
                (card) =>
                    attribute === "ALL" ||
                    normalize(card.attribute) === attribute.toLowerCase()
            )
            .filter(
                (card) =>
                    level === "ALL" || Number(card.level) === Number(level)
            )
            .filter((card) => {
                if (!isMonsterFilter) {
                    return true;
                }

                if (
                    minAtk !== "" &&
                    Number(card.atk ?? 0) < Number(minAtk)
                ) {
                    return false;
                }

                if (
                    minDef !== "" &&
                    Number(card.def ?? 0) < Number(minDef)
                ) {
                    return false;
                }

                return true;
            })
            .filter(
                (card) =>
                    !isSpellFilter ||
                    spellType === "ALL" ||
                    matchesSubType(card, spellType)
            )
            .filter(
                (card) =>
                    !isTrapFilter ||
                    trapType === "ALL" ||
                    matchesSubType(card, trapType)
            )
            .sort(compareCards(sort));
    }, [
        cards,
        cardType,
        attribute,
        level,
        isMonsterFilter,
        isSpellFilter,
        isTrapFilter,
        minAtk,
        minDef,
        spellType,
        trapType,
        sort,
    ]);

    const handleCardTypeChange = (value) => {
        setCardType(value);

        if (value !== "MONSTER") {
            setAttribute("ALL");
            setLevel("ALL");
            setMinAtk("");
            setMinDef("");
        }

        if (value !== "SPELL") {
            setSpellType("ALL");
        }

        if (value !== "TRAP") {
            setTrapType("ALL");
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        const query = cardName.trim();

        if (!query) {
            setCards([]);
            setSearched(false);
            return;
        }

        try {
            setIsLoading(true);
            setError(null);

            setCards(await searchCards(query));
            setSearched(true);
        } catch (err) {
            setError(err.message || "Unknown error");
            setCards([]);
            setSearched(true);
        } finally {
            setIsLoading(false);
        }
    };

    const resetFilters = () => {
        setCardType("ALL");
        setAttribute("ALL");
        setLevel("ALL");
        setMinAtk("");
        setMinDef("");
        setSpellType("ALL");
        setTrapType("ALL");
    };

    const hover = (card) => {
        if (onHoverCard) {
            onHoverCard(card);
        }
    };

    return (
        <div className="card-searcher">
            <div className="card-searcher-header">
                <h2 className="card-searcher-title">Search</h2>
                <p className="card-searcher-subtitle">
                    Drag a card into the deck, or double-click to add it
                    automatically.
                </p>
            </div>

            <form className="card-searcher-form" onSubmit={handleSubmit}>
                <input
                    type="text"
                    placeholder="Card name..."
                    value={cardName}
                    onChange={(e) => setCardName(e.target.value)}
                    aria-label="Search for a card"
                />
                <button type="submit" className="btn" disabled={isLoading}>
                    {isLoading ? "..." : "Search"}
                </button>
            </form>

            <div className="card-searcher-filters">
                <select
                    value={cardType}
                    onChange={(e) => handleCardTypeChange(e.target.value)}
                    aria-label="Filter by card type"
                >
                    {CARD_TYPES.map((option) => (
                        <option key={option.value} value={option.value}>
                            {option.label}
                        </option>
                    ))}
                </select>

                {isSpellFilter && (
                    <select
                        className="card-searcher-subtype"
                        value={spellType}
                        onChange={(e) => setSpellType(e.target.value)}
                        aria-label="Filter by spell type"
                    >
                        <option value="ALL">All spell types</option>
                        {SPELL_TYPES.map((option) => (
                            <option key={option.value} value={option.value}>
                                {option.label}
                            </option>
                        ))}
                    </select>
                )}

                {isTrapFilter && (
                    <select
                        className="card-searcher-subtype"
                        value={trapType}
                        onChange={(e) => setTrapType(e.target.value)}
                        aria-label="Filter by trap type"
                    >
                        <option value="ALL">All trap types</option>
                        {TRAP_TYPES.map((option) => (
                            <option key={option.value} value={option.value}>
                                {option.label}
                            </option>
                        ))}
                    </select>
                )}

                {isMonsterFilter && (
                    <div className="card-searcher-stat-filters">
                        <input
                            type="number"
                            min="0"
                            placeholder="ATK min"
                            value={minAtk}
                            onChange={(e) => setMinAtk(e.target.value)}
                            aria-label="Minimum ATK"
                        />
                        <input
                            type="number"
                            min="0"
                            placeholder="DEF min"
                            value={minDef}
                            onChange={(e) => setMinDef(e.target.value)}
                            aria-label="Minimum DEF"
                        />
                    </div>
                )}

                {isMonsterFilter && (
                    <>
                        <select
                            value={attribute}
                            onChange={(e) => setAttribute(e.target.value)}
                            aria-label="Filter by attribute"
                        >
                            <option value="ALL">All attributes</option>
                            {ATTRIBUTES.map((value) => (
                                <option key={value} value={value}>
                                    {value.charAt(0) +
                                        value.slice(1).toLowerCase()}
                                </option>
                            ))}
                        </select>

                        <select
                            value={level}
                            onChange={(e) => setLevel(e.target.value)}
                            aria-label="Filter by level"
                        >
                            <option value="ALL">All levels</option>
                            {LEVELS.map((value) => (
                                <option key={value} value={value}>
                                    Level {value}
                                </option>
                            ))}
                        </select>
                    </>
                )}

                <select
                    value={sort}
                    onChange={(e) => setSort(e.target.value)}
                    aria-label="Sort results"
                >
                    {SORTS.map((option) => (
                        <option key={option.value} value={option.value}>
                            {option.label}
                        </option>
                    ))}
                </select>

                {filtersActive && (
                    <button
                        type="button"
                        className="card-searcher-reset"
                        onClick={resetFilters}
                    >
                        Reset filters
                    </button>
                )}
            </div>

            <div className="card-searcher-results-header">
                <span>
                    {searched
                        ? `${filteredCards.length} result(s)`
                        : "Enter a card name"}
                </span>
                {searched && cards.length !== filteredCards.length && (
                    <span className="card-searcher-filter-count">
                        {cards.length} found
                    </span>
                )}
            </div>

            <div className="card-searcher-results">
                {filteredCards.length > 0 ? (
                    filteredCards.map((cardItem) => (
                        <div
                            key={cardItem.id}
                            className="card-searcher-result"
                            onMouseEnter={() => hover(cardItem)}
                            onMouseLeave={() => hover(null)}
                        >
                            <Card
                                card={cardItem}
                                onAdd={onAddCard}
                                count={deckCounts?.get(cardItem.id) ?? 0}
                            />
                        </div>
                    ))
                ) : (
                    !isLoading &&
                    searched &&
                    !error && (
                        <p className="card-searcher-empty">
                            {cards.length > 0
                                ? "No card matches the filters."
                                : `No results for "${cardName}".`}
                        </p>
                    )
                )}

                {isLoading && (
                    <p className="card-searcher-empty">Searching...</p>
                )}

                {error && (
                    <p className="card-searcher-empty is-error">{error}</p>
                )}
            </div>
        </div>
    );
}
