import { useEffect, useState } from "react";
import { getCurrentUser } from "./api";

const CURRENT_USER_UPDATED_EVENT = "yugioh:current-user-updated";

const USER_FIELDS = [
    "username",
    "email",
    "role",
    "avatarUrl",
    "playmateUrl",
    "sleevesUrl",
];

function readStoredUser() {
    return Object.fromEntries(
        USER_FIELDS.map((field) => [
            field,
            localStorage.getItem(field) ?? "",
        ])
    );
}

function cacheUser(current) {
    const nextUser = Object.fromEntries(
        USER_FIELDS.map((field) => [field, current?.[field] ?? ""])
    );

    USER_FIELDS.forEach((field) => {
        localStorage.setItem(field, nextUser[field]);
    });

    return nextUser;
}

/**
 * Updates the cached user and notifies every hook consumer so components like
 * the navbar reflect changes made on the profile page immediately.
 */
export function notifyCurrentUserUpdated(current) {
    const nextUser = cacheUser(current);

    window.dispatchEvent(
        new CustomEvent(CURRENT_USER_UPDATED_EVENT, { detail: nextUser })
    );

    return nextUser;
}

/**
 * Returns the signed-in user, using the values cached at login time and
 * refreshing them from the API so profile images stay up to date.
 */
export default function useCurrentUser() {
    const [user, setUser] = useState(readStoredUser);

    useEffect(() => {
        const handleUserUpdated = (event) => {
            setUser(event.detail ?? readStoredUser());
        };

        window.addEventListener(CURRENT_USER_UPDATED_EVENT, handleUserUpdated);

        return () => {
            window.removeEventListener(
                CURRENT_USER_UPDATED_EVENT,
                handleUserUpdated
            );
        };
    }, []);

    useEffect(() => {
        if (!localStorage.getItem("accessToken")) {
            return;
        }

        let cancelled = false;

        getCurrentUser()
            .then((current) => {
                if (cancelled || !current) {
                    return;
                }

                setUser(cacheUser(current));
            })
            .catch(() => {
                // Keep the fallback values if the user cannot be fetched.
            });

        return () => {
            cancelled = true;
        };
    }, []);

    return user;
}
