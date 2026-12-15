import React from "react";
import { Link } from "react-router-dom";
import "./Duel.css";

export default function Duel() {
    return (
        <div className="duel-page">
            <div className="duel-hero">
                <span className="duel-hero-badge">Coming soon</span>

                <h1 className="duel-hero-title">Duel</h1>

                <p className="duel-hero-text">
                    The duel arena is not ready yet. Build and validate your
                    deck in the meantime, then come back to challenge other
                    players.
                </p>

                <div className="duel-hero-actions">
                    <Link to="/decks" className="btn">
                        My decks
                    </Link>
                </div>
            </div>
        </div>
    );
}
