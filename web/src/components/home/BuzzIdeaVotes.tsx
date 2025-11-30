import React, { useState } from "react";
import Like from "./Like";
import Dislike from "./Dislike";
import { getSessionKey, isLoggedIn, getUsername } from "../BuzzContext";

type Props = {
  idea: number;
};

type State = {
  currentUserLike: number;
  currentUserDislike: number;
  likes: Array<Like>;
  dislikes: Array<Dislike>;
};

export default class BuzzIdeaVotes extends React.Component<Props, State> {
  state = {
    currentUserLike: -1,
    currentUserDislike: -1,
    likes: new Array(),
    dislikes: new Array(),
  };
  retrieveLikes = () => {
    // Only fetch ideas if we are logged in
    if (!isLoggedIn()) return;

    fetch(
      "xxxx/likes/" +
        String(this.props.idea) +
        "?" +
        new URLSearchParams({
          sessionkey: getSessionKey(),
        }),
      {
        method: "GET",
      }
    )
      .then((response) => response.json())
      .then((json) => {
        var tmp = [];
        var currentUser = getUsername();
        var currentUserLiked = -1;

        for (var i = 0; i < json.mData.length; i++) {
          const like = json.mData[i];

          if (currentUser == like.username) {
            currentUserLiked = i;
          }

          tmp.push(new Like(like.idea, like.username));
        }
        this.setState({
          likes: tmp,
          currentUserLike: currentUserLiked,
        });
      });
  };

  retrieveDislikes = () => {
    // Only fetch ideas if we are logged in
    if (!isLoggedIn()) return;
    fetch(
      "xxxx/Dislikes/" +
        String(this.props.idea) +
        "?" +
        new URLSearchParams({
          sessionkey: getSessionKey(),
        }),
      {
        method: "GET",
      }
    )
      .then((response) => response.json())
      .then((json) => {
        var tmp = [];
        var currentUser = getUsername();
        var currentUserDisliked = -1;

        for (var i = 0; i < json.mData.length; i++) {
          const dislike = json.mData[i];

          if (currentUser == dislike.username) {
            currentUserDisliked = i;
          }

          tmp.push(new Dislike(dislike.idea, dislike.username));
        }
        this.setState({
          dislikes: tmp,
          currentUserDislike: currentUserDisliked,
        });
      });
  };

  likeIdea = () => {
    // Only fetch ideas if we are logged in
    if (!isLoggedIn()) return;

    fetch(
      "xxxx/likes?" +
        new URLSearchParams({
          sessionkey: getSessionKey(),
        }),
      {
        method: this.state.currentUserLike >= 0 ? "DELETE" : "POST",
        body: JSON.stringify({ idea: this.props.idea }),
      }
    )
      .then((response) => response.json())
      .then((json) => {
        if (json.mStatus == "ok") {
          this.setState((prevState) => {
            if (prevState.currentUserLike >= 0) {
              prevState.likes.splice(prevState.currentUserLike, 1);
              return {
                likes: prevState.likes,
                currentUserLike: -1,
              };
            } else {
              if (prevState.currentUserDislike >= 0) {
                this.dislikeIdea();
              }
              prevState.likes.push(new Like(this.props.idea, getUsername()));
              return {
                likes: prevState.likes,
                currentUserLike: prevState.likes.length - 1,
              };
            }
          });
        }
      });
  };

  dislikeIdea = () => {
    // Only fetch ideas if we are logged in
    if (!isLoggedIn()) return;

    fetch(
      "xxxx/Dislikes?" +
        new URLSearchParams({
          sessionkey: getSessionKey(),
        }),
      {
        method: this.state.currentUserDislike >= 0 ? "DELETE" : "POST",
        body: JSON.stringify({ idea: this.props.idea }),
      }
    )
      .then((response) => response.json())
      .then((json) => {
        if (json.mStatus == "ok") {
          this.setState((prevState) => {
            if (prevState.currentUserDislike >= 0) {
              prevState.dislikes.splice(prevState.currentUserDislike, 1);
              return {
                dislikes: prevState.dislikes,
                currentUserDislike: -1,
              };
            } else {
              if (prevState.currentUserLike >= 0) {
                this.likeIdea();
              }
              prevState.dislikes.push(
                new Dislike(this.props.idea, getUsername())
              );
              return {
                dislikes: prevState.dislikes,
                currentUserDislike: prevState.dislikes.length - 1,
              };
            }
          });
        }
      });
  };

  componentDidMount() {
    this.retrieveLikes();
    this.retrieveDislikes();
  }

  render() {
    return (
      <>
        <button
          type="button"
          className={
            this.state.currentUserLike >= 0
              ? "btn btn-success"
              : "btn btn-outline-success"
          }
          onClick={() => {
            this.likeIdea();
          }}
        >
          {this.state.likes.length + " like(s)"}
        </button>
        <button
          type="button"
          className={
            this.state.currentUserDislike >= 0
              ? "btn btn-danger"
              : "btn btn-outline-danger"
          }
          onClick={() => {
            this.dislikeIdea();
          }}
        >
          {this.state.dislikes.length + " dislike(s)"}
        </button>
      </>
    );
  }
}
