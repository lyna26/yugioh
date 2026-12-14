import MonsterStrategy from "./MonsterStrategy";
import LinkStrategy from "./LinkStrategy";
import PendulumStrategy from "./PendulumStrategy";
import SpellStrategy from "./SpellStrategy";
import TrapStrategy from "./TrapStrategy";
import DefaultStrategy from "./DefaultStrategy";

export function getStrategy(type) {
    if (!type) return new DefaultStrategy();

    const normalizedType = type.toLowerCase();

    if (normalizedType.includes("link")) {
        return new LinkStrategy();
    }

    if (normalizedType.includes("spell")) {
        return new SpellStrategy();
    }

    if (normalizedType.includes("trap")) {
        return new TrapStrategy();
    }

    if (normalizedType.includes("pendulum")) {
        return new PendulumStrategy();
    }

    if (normalizedType.includes("monster")) {
        return new MonsterStrategy();
    }

    return new DefaultStrategy();
}
