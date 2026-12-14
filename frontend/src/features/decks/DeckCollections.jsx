import React, { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import DeckCollection from "./DeckCollection";
import { createDeck, getDecks } from "@/shared/api";

export default function DeckCollections() {
    const navigate = useNavigate();

    const [deckCollections, setDeckCollections] = useState([]);
    const [newDeckName, setNewDeckName] = useState("");
    const [error, setError] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [isCreating, setIsCreating] = useState(false);

    const fetchDeckCollections = useCallback(async () => {
        try {
            setError(null);
            setDeckCollections(await getDecks());
        } catch (err) {
            setError(err.message || "Unable to fetch decks");
        } finally {
            setIsLoading(false);
        }
    }, []);

    useEffect(() => {
        fetchDeckCollections();
    }, [fetchDeckCollections]);

    const createDeckCollection = async () => {
        const name = newDeckName.trim();

        if (!name) {
            return;
        }

        try {
            setIsCreating(true);
            setError(null);

            const newDeck = await createDeck({ name });

            setNewDeckName("");

            if (newDeck?.id != null) {
                navigate(`/deckbuilder/${newDeck.id}`);
            } else {
                await fetchDeckCollections();
            }
        } catch (err) {
            setError(err.message || "Unable to create the deck");
        } finally {
            setIsCreating(false);
        }
    };

    return (
        <div className="applicationContainer">
            <div className="text-center">
                <h1>DECKS</h1>
            </div>

            <div>
                <div className="buttons flex gap-2 mb-4">
                    <input
                        type="text"
                        value={newDeckName}
                        placeholder="New deck name"
                        onChange={(e) => setNewDeckName(e.target.value)}
                    />

                    <button
                        onClick={createDeckCollection}
                        className="btn"
                        disabled={!newDeckName.trim() || isCreating}
                    >
                        {isCreating ? "CREATING..." : "CREATE DECK"}
                    </button>
                </div>

                {error && <p className="deck-error">{error}</p>}

                <div className="deck-container">
                    {isLoading ? (
                        <p>Loading decks...</p>
                    ) : (
                        <ul className="deck-list">
                            {deckCollections.map((deckCollection) => (
                                <DeckCollection
                                    key={deckCollection.id}
                                    deckCollection={deckCollection}
                                    onDeckChange={fetchDeckCollections}
                                />
                            ))}
                        </ul>
                    )}
                </div>
            </div>
        </div>
    );
}
