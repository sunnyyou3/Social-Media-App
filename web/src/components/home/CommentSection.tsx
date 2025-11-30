import React, { useState } from "react";
import Comment from "./Comment";
import CreateComment from "./CreateComment";
import { getSessionKey, isLoggedIn, getUsername } from "../BuzzContext";

type Props = {
  idea: number;
};

type State = {
  hover: boolean;
  comments: Array<{
    id: number;
    idea: number;
    username: string;
    description: string;
    link: string;
  }>;
};
/**
 * Rendering of Nav
 */
export default class CommentSection extends React.Component<Props, State> {
  state = {
    hover: false,
    comments: new Array(),
  };

  retrieveComments = () => {
    // Only fetch ideas if we are logged in
    if (!isLoggedIn()) return;

    fetch(
      "xxxx/comments?" +
      new URLSearchParams({
        sessionkey: getSessionKey(),
        idea: String(this.props.idea),
      }),
      {
        method: "GET",
      }
    )
      .then((response) => response.json())
      .then((json) => {
        var tmp = [];
        for (var i = 0; i < json.mData.length; i++) {
          tmp.push(json.mData[i]);
          this.setState({ comments: tmp });
        }
      });
  };

  componentDidMount() {
    this.retrieveComments();
  }

  render() {


    return (
      <div className="card" onMouseEnter={() => this.setState({ hover: true })}>
        <div className="card-body">
          <h5 className="card-title">Comments</h5>
          <ul
            className="list-group"
            style={{ maxHeight: "150px", overflowY: "scroll" }}
          >
            {this.state.comments.map((comment, index) => {
              return (
                <Comment
                  id={comment.id}
                  idea={comment.idea}
                  username={comment.username}
                  description={comment.description}
                  attachment={comment.link}
                  isOwner={getUsername() == comment.username}
                  key={comment.id}
                />
              );
            })}
          </ul>
          {this.state.hover && (
            <CreateComment
              idea={this.props.idea}
              onAddComment={(newComment) => {
                this.setState((prevState) => {
                  prevState.comments.unshift(newComment);
                  return prevState;
                });
              }}
            />
          )}
        </div>
      </div>
    );
  }
}
