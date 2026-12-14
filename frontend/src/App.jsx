import React from "react";
import { Routes, Route } from "react-router-dom";
import Login from "./pages/Login.jsx";
import MainMenu from "./pages/Index.jsx";
import Register from "./pages/Register.jsx";
import DeckCollections from "./pages/DeckCollections.jsx";
import Home from "./pages/Home.jsx";
import DeckBuilder from "./pages/DeckBuilder.jsx";
import Profile from "./pages/Profile.jsx";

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
