import React, { useState } from "react";
import { getSessionKey, isLoggedIn, getCurrentUser } from "../BuzzContext";

type Props = {
  idea: number;
  description: string;
  attachment: string;
  isOwner: boolean;
  onChangeDescription: (newDescription: string) => void;
};

export default function BuzzIdeaDescription(props: Props) {
  // TODO: Perhaps don't define some of this stuff if not owner
  const [hover, setHover] = useState(false);
  const [enteredText, setEnteredText] = useState(props.description);
  const [delayHandler, setDelayHandler] = useState(null);

  const handleMouseEnter = () => { 
    setDelayHandler(
      setTimeout(() => {
        setHover(true);
      }, 1000)
    );
  };

  const handleMouseLeave = () => {
    clearTimeout(delayHandler);
    setHover(false);
  };

  const updateDescription = () => {
    // Only update description if we are logged in
    if (!isLoggedIn()) return;

    const description = enteredText;

    fetch(
      "xxxx/ideas/" +
        props.idea +
        "?" +
        new URLSearchParams({
          sessionkey: getSessionKey(),
        }),
      {
        method: "PUT",
        body: JSON.stringify({ description }),
      }
    )
      .then((response) => response.json())
      .then((json) => {
        if (json.mData == true) {
          props.onChangeDescription(description);
          alert("Updated Idea!");
        } else {
          alert("Error editing idea :(");
        }
      });
  };

  return (
    <div onMouseEnter={handleMouseEnter} onMouseLeave={handleMouseLeave}>
      {(!props.isOwner || !hover) && (
        <p className="card-text">{props.description}</p>
      )}
      {props.isOwner && hover && (
        <form
          onSubmit={(event) => {
            event.preventDefault();
            updateDescription();
          }}
        >
          <div className="input-group mb-3">
            <input
              type="text"
              className="form-control"
              placeholder="Enter a description!"
              aria-label="Recipient's username"
              aria-describedby="basic-addon2"
              value={enteredText}
              onChange={(event) => setEnteredText(event.target.value)}
            />
          </div>
        </form>
      )}
      {props.attachment && <a href={props.attachment}>Attachment</a>}
    </div>
  );
}
