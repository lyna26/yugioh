export default class MonsterStrategy {
  render(card) {
    return (
      <>
        <div>{card.attribute}/{card.race} ★ {card.level}</div>
        <div>{card.atk}/{card.def}</div>
      </>
    );
  }
}