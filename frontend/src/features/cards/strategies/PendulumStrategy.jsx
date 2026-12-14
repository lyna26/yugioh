export default class PendulumStrategy {
  render(card) {
    return (
      <>
        <div>{card.attribute}/{card.race} ★ {card.level} {card.scale ?? "-"}/</div>
        <div>{card.atk}/{card.def}</div>
      </>
    );
  }
}
