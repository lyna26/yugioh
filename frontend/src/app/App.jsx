import React from "react";
import { Routes, Route } from "react-router-dom";
import Login from "@/features/auth/Login.jsx";
import MainMenu from "@/features/home/Index.jsx";
import Register from "@/features/auth/Register.jsx";
import DeckCollections from "@/features/decks/DeckCollections.jsx";
import Home from "@/features/home/Home.jsx";
import DeckBuilder from "@/features/decks/DeckBuilder.jsx";
import Profile from "@/features/auth/Profile.jsx";

export default function App() {
	return (
		<Routes>
			<Route path="/" element={<MainMenu />} />
			<Route path="/login" element={<Login />} />
			<Route path="/register" element={<Register />} />
			<Route path="/decks" element={<DeckCollections />} />
			<Route path="/home" element={<Home />} />
			<Route path="/deckbuilder/:id" element={<DeckBuilder />} />
			<Route path="/profile" element={<Profile />} />
			<Route path="/profile/:id" element={<Profile />} />
		</Routes>
	);
}
