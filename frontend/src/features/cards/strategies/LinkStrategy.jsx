export default class LinkStrategy {
  render(card) {
    return (
      <>
        <div>
          {card.attribute}/{card.race} [{card.linkMarkers ?? ""}]
        </div>
        <div>{card.atk}/LINK-{card.linkVal}</div>
      </>
    );
  }
}
