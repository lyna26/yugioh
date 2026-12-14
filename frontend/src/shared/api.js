const API_URL = import.meta.env.VITE_API_URL ?? "";

function getAuthHeaders() {
    const accessToken = localStorage.getItem("accessToken");
    const headers = { "Content-Type": "application/json" };

    if (accessToken) {
        headers.Authorization = `Bearer ${accessToken}`;
    }

    return headers;
}

async function errorMessageFrom(response) {
    if (response.status === 401) {
        return "Session expired, please log in again";
    }

    try {
        const body = await response.json();

        if (body && body.message) {
            return body.message;
        }

        if (body && Array.isArray(body.errors) && body.errors.length > 0) {
            return body.errors[0].message ?? body.errors[0];
        }
    } catch {
        // No usable JSON body
    }

    return `HTTP ${response.status}`;
}

async function request(path, options = {}) {
    const response = await fetch(`${API_URL}${path}`, {
        credentials: "include",
        headers: getAuthHeaders(),
        ...options,
    });

    if (!response.ok) {
        throw new Error(await errorMessageFrom(response));
    }

    if (response.status === 204) {
        return null;
    }

    return await response.json();
}

export async function getDecks() {
    return await request("/api/decks");
}

export async function createDeck(data) {
    return await request("/api/decks", {
        method: "POST",
        body: JSON.stringify(data),
    });
}

export async function getDeck(id) {
    return await request(`/api/decks/${id}`);
}

export async function deleteDeck(id) {
    return await request(`/api/decks/${id}`, {
        method: "DELETE",
    });
}

export async function renameDeck(id, name) {
    return await request(`/api/decks/${id}`, {
        method: "PATCH",
        body: JSON.stringify({ name }),
    });
}

export async function addCardToDeck(deckId, cardId, section) {
    const body = section ? { deckId, cardId, section } : { deckId, cardId };

    return await request("/api/deckbuilder/addCard", {
        method: "POST",
        body: JSON.stringify(body),
    });
}

export async function removeCardFromDeck(deckId, cardId) {
    return await request("/api/deckbuilder/removeCard", {
        method: "POST",
        body: JSON.stringify({ deckId, cardId }),
    });
}

export async function searchCards(cardName) {
    const params = new URLSearchParams({ cardName });
    return await request(`/api/cardSearcher?${params.toString()}`);
}
