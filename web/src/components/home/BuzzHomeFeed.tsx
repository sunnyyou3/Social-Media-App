import React, { useEffect, useState } from "react";
import {
  getSessionKey,
  setOnAuthChange,
  isLoggedIn,
  getUsername,
} from "../BuzzContext";
import Idea from "./Idea";
import CreateIdea from "./CreateIdea";
import BuzzProfile from "../profile/BuzzProfile";

/**
 * Rendering of Home feed(Feed of ideas from friends)
 */
export default function BuzzHomeFeed() {
  const [ideas, setIdeas] = useState<
    Array<{
      id: number;
      username: string;
      description: string;
      link: string;
    }>
  >([]);

  // Whenever we sign in or out, update the sessionKey
  // Note: sessionKey is null when signed out
  // setOnAuthChange((signedIn) => {
  //   fetchIdeas();
  // });

  const fetchIdeas = () => {
    // Only fetch ideas if we are logged in
    if (!isLoggedIn()) return;

    // Fetch updated ideas
    fetch(
      "xxxx/ideas?" +
      new URLSearchParams({
        sessionkey: getSessionKey(),
      }),
      {
        method: "GET",
      }
    )
      .then((response) => response.json())
      .then((json) => {
        if (json.mStatus == "ok" && json.mData) {
          setIdeas(json.mData);
        } else {
          alert("Failed to get ideas :(");
        }
      });
  };
  useEffect(() => {
    fetchIdeas();

  }, []);


  return (
    <div
      style={{
        display: "flex",
        flexDirection: "column",
        gap: "30px",
      }}
      className="container"
    >
      <CreateIdea
        onAddIdea={(newIdea) => {
          setIdeas((prevState) => {
            return [newIdea, ...prevState];
          });
        }}
      />
      {ideas.map((idea, index) => {
        return (
          <Idea
            id={idea.id}
            username={idea.username}
            description={idea.description}
            attachment={idea.link}
            isOwner={idea.username == getUsername()}
            key={idea.id}
          />
        );
      })}
    </div>
  );
}
