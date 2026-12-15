import React from "react";
import { Link } from "react-router-dom";
import useCurrentUser from "@/shared/useCurrentUser";
import "./Home.css";

const SECTIONS = [
    {
        to: "/duel",
        eyebrow: "Play",
        title: "Duel",
        description: "Challenge other players and test your deck.",
    },
    {
        to: "/decks",
        eyebrow: "Build",
        title: "Decks",
        description: "Create, edit and validate your decks.",
    },
];

export default function Home() {
    const username = useCurrentUser().username || "Player";

    return (
        <div className="home-page">
            <header className="home-hero">
                <p className="home-eyebrow">Dueling Nexus</p>
                <h1 className="home-title">Welcome back, {username}</h1>
                <p className="home-subtitle">
                    Choose your next move.
                </p>
            </header>

            <div className="home-sections">
                {SECTIONS.map((section) => (
                    <Link
                        key={section.to}
                        to={section.to}
                        className="home-section-card"
                    >
                        <span className="home-section-eyebrow">
                            {section.eyebrow}
                        </span>
                        <span className="home-section-title">
                            {section.title}
                        </span>
                        <span className="home-section-description">
                            {section.description}
                        </span>
                        <span className="home-section-arrow" aria-hidden="true">
                            &#8594;
                        </span>
                    </Link>
                ))}
            </div>
        </div>
    );
}
