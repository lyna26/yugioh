import React, { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import CardPreview from "@/features/cards/CardPreview";
import CardSearcher from "@/features/cards/CardSearcher";
import Deck from "./Deck";
import { addCardToDeck, getDeck, removeCardFromDeck, shuffleDeck, sortDeck, clearDeck, saveDeck } from "@/shared/api";
import "./DeckBuilder.css";

export default function DeckBuilder() {
    const { id } = useParams();
    const navigate = useNavigate();

    const [deck, setDeck] = useState(null);
    const [selectedCard, setSelectedCard] = useState(null);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);
    const [saveState, setSaveState] = useState("idle");
    const saveResetRef = useRef(null);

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

    useEffect(() => () => clearTimeout(saveResetRef.current), []);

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

    const handleShuffleDeck = async (deckId) => {
        try {
            setError(null);
            setDeck(await shuffleDeck(deckId));
        } catch (err) {
            setError(err.message || "Error while shuffling the deck");
        }
    };

    const handleSortDeck = async (deckId) => {
        try {
            setError(null);
            setDeck(await sortDeck(deckId));
        } catch (err) {
            setError(err.message || "Error while sorting the deck");
        }
    };

    const handleClearDeck = async (deckId) => {
        try {
            setError(null);
            setDeck(await clearDeck(deckId));
        } catch (err) {
            setError(err.message || "Error while clearing the deck");
        }
    };

    const handleSaveDeck = async (deckId) => {
        clearTimeout(saveResetRef.current);
        setSaveState("saving");

        try {
            setError(null);
            setDeck(await saveDeck(deckId));
            setSaveState("saved");
            saveResetRef.current = setTimeout(() => setSaveState("idle"), 2000);
        } catch (err) {
            setError(err.message || "Error while saving the deck");
            setSaveState("idle");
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

                    <div className="editor-topbar-actions">
                        <button
                            type="button"
                            className="editor-action-btn"
                            title="Shuffle all cards in the deck sections"
                            onClick={() => handleShuffleDeck(deck.id)}
                        >
                            Shuffle
                        </button>

                        <button
                            type="button"
                            className="editor-action-btn"
                            title="Sort the cards of each deck section by name"
                            onClick={() => handleSortDeck(deck.id)}
                        >
                            Sort
                        </button>

                        <button
                            type="button"
                            className={`editor-action-btn editor-save-btn is-${saveState}`}
                            title="Save the deck"
                            onClick={() => handleSaveDeck(deck.id)}
                            disabled={saveState === "saving"}
                        >
                            {saveState === "saving"
                                ? "Saving…"
                                : saveState === "saved"
                                  ? "Saved"
                                  : "Save"}
                        </button>

                        <button
                            type="button"
                            className="editor-action-btn"
                            title="Empty all deck sections"
                            onClick={() => handleClearDeck(deck.id)}
                        >
                            Clear
                        </button>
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
