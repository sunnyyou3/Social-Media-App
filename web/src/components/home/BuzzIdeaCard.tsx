import React, { useState } from "react";

type Props = {
  children: Array<any>;
};

export default function BuzzIdeaCard(props: Props) {
  return (
    <div
      className="card"
      style={{ width: "50vw", alignSelf: "center", minWidth: "475px" }}
    >
      <div className="card-body">{props.children}</div>
    </div>
  );
}
