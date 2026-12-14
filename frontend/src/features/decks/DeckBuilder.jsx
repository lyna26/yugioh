import React, { useCallback, useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import CardPreview from "@/features/cards/CardPreview";
import CardSearcher from "@/features/cards/CardSearcher";
import Deck from "./Deck";
import { addCardToDeck, getDeck, removeCardFromDeck } from "@/shared/api";
import "./DeckBuilder.css";

export default function DeckBuilder() {
    const { id } = useParams();
    const navigate = useNavigate();

    const [deck, setDeck] = useState(null);
    const [selectedCard, setSelectedCard] = useState(null);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);

    const fetchDeck = useCallback(async () => {
        try {
            setError(null);
            setDeck(await getDeck(id));
        } catch (err) {
            setError(err.message || "Unable to load the deck");
            setDeck(null);
        } finally {
            setLoading(false);
        }
    }, [id]);

    useEffect(() => {
        fetchDeck();
    }, [fetchDeck]);

    const handleAddCardToDeck = async (deckId, cardId, section) => {
        try {
            setError(null);
            setDeck(await addCardToDeck(deckId, cardId, section));
        } catch (err) {
            setError(err.message || "Error while adding the card");
        }
    };

    const handleRemoveCardToDeck = async (deckId, cardId) => {
        try {
            setError(null);
            setDeck(await removeCardFromDeck(deckId, cardId));
        } catch (err) {
            setError(err.message || "Error while removing the card");
        }
    };

    const deckCountsByCard = useMemo(() => {
        const result = new Map();

        (deck?.sections ?? []).forEach((section) => {
            (section.cards ?? []).forEach((card) => {
                if (card?.id == null) {
                    return;
                }

                result.set(card.id, (result.get(card.id) ?? 0) + 1);
            });
        });

        return result;
    }, [deck]);

    const violations = deck?.violations ?? [];
    const isValid = violations.length === 0;

    if (loading) {
        return (
            <div className="deck-editor deck-editor-loading">
                <div className="editor-loader">Loading deck...</div>
            </div>
        );
    }

    if (!deck) {
        return (
            <div className="deck-editor deck-editor-loading">
                <div className="editor-loader">
                    <p>{error || "Deck introuvable"}</p>
                    <button className="btn" onClick={() => navigate("/decks")}>
                        Back to decks
                    </button>
                </div>
            </div>
        );
    }

    return (
        <div className="deck-editor">
            <header className="editor-topbar">
                <div className="editor-topbar-left">
                    <button
                        type="button"
                        className="editor-back"
                        title="Back to decks"
                        onClick={() => navigate("/decks")}
                    >
                        &#8592;
                    </button>

                    <div className="editor-title">
                        <h1 className="editor-title-name">{deck.name}</h1>
                    </div>
                </div>
            </header>

            <div
                className={`editor-status ${isValid ? "is-valid" : "is-warning"}`}
            >
                <span className="editor-status-badge">
                    {isValid ? "Valid deck" : `${violations.length} issue(s)`}
                </span>

                {!isValid && (
                    <ul className="editor-status-list">
                        {violations.map((violation, index) => (
                            <li key={`${violation.code}-${index}`}>
                                {violation.message}
                            </li>
                        ))}
                    </ul>
                )}
            </div>

            <div className="editor-body">
                <aside className="editor-preview">
                    <CardPreview card={selectedCard} />
                </aside>

                <main className="editor-deck">
                    <Deck
                        deck={deck}
                        onHoverCard={setSelectedCard}
                        onAddCard={handleAddCardToDeck}
                        onRemoveCard={handleRemoveCardToDeck}
                    />
                </main>

                <aside className="editor-search">
                    <CardSearcher
                        onHoverCard={setSelectedCard}
                        onAddCard={(cardId) =>
                            handleAddCardToDeck(deck.id, cardId)
                        }
                        deckCounts={deckCountsByCard}
                    />
                </aside>
            </div>

            {error && <div className="editor-toast">{error}</div>}
        </div>
    );
}
