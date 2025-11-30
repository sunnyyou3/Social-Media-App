import React, { useState } from "react";
import fetchUser, { BuzzUser } from "../../models/BuzzUser";
import {
  getSessionKey,
  isLoggedIn,
  getUsername,
  getCurrentUser,
} from "../BuzzContext";

type Props = {
  id: number;
  idea: number;
  username: string;
  description: string;
  attachment: string;
  isOwner: boolean;
};

type State = {
  user: BuzzUser;
  delayHandler: ReturnType<typeof setTimeout>;
  hover: boolean;
  enteredText: string;
  description: string;
};

export default class Comment extends React.Component<Props, State> {
  state = {
    user: this.props.isOwner ? getCurrentUser() : null,
    delayHandler: null as ReturnType<typeof setTimeout>,
    hover: false,
    enteredText: this.props.description,
    description: this.props.description,
  };

  handleMouseEnter = () => {
    this.setState({
      delayHandler: setTimeout(() => {
        this.setState({ hover: true });
      }, 1000),
    });
  };

  handleMouseLeave = () => {
    clearTimeout(this.state.delayHandler);
    this.setState({ hover: false });
  };

  updateDescription = () => {
    // Only update description if we are logged in
    if (!isLoggedIn()) return;

    const text = this.state.enteredText;

    fetch(
      "xxxx/comments/" +
        this.props.id +
        "?" +
        new URLSearchParams({
          sessionkey: getSessionKey(),
        }),
      {
        method: "PUT",
        body: JSON.stringify({ description: text }),
      }
    )
      .then((response) => response.json())
      .then((json) => {
        if (json.mData == true) {
          this.setState({ description: text });
          alert("Updated comment!");
        } else {
          alert("Error editing comment :(");
        }
      });
  };

  componentDidMount() {
    if (!this.props.isOwner) {
      fetchUser(this.props.username).then((user) => {
        this.setState({ user });
      });
    }
  }

  render() {
    return (
      <div
        onMouseEnter={this.handleMouseEnter}
        onMouseLeave={this.handleMouseLeave}
      >
        <li className="list-group-item d-flex justify-content-between align-items-center">
          <div className="container">
            <div className="row">
              <div className="col-1" style={{ width: "70px" }}>
                {this.state.user && this.state.user.pictureUrl && (
                  <img
                    src={this.state.user.pictureUrl}
                    alt="Pic"
                    className="img-thumbnail"
                  />
                )}
              </div>
              {this.state.user && (
                <div className="col-sm d-flex align-items-center">
                  {this.state.user.getUsername()}
                </div>
              )}
              {(!this.props.isOwner || !this.state.hover) && (
                <div className="col-sm d-flex align-items-center">
                  {!this.props.attachment && this.state.description}
                  {this.props.attachment && (
                    <a href={this.props.attachment}>{this.state.description}</a>
                  )}
                </div>
              )}
              {this.props.isOwner && this.state.hover && (
                <div className="col-sm d-flex align-items-center">
                  <form
                    style={{ marginBottom: "0px" }}
                    onSubmit={(event) => {
                      event.preventDefault();
                      this.updateDescription();
                    }}
                  >
                    <input
                      type="text"
                      className="form-control"
                      placeholder="Enter a description!"
                      aria-label="Recipient's username"
                      aria-describedby="basic-addon2"
                      value={this.state.enteredText}
                      onChange={(event) =>
                        this.setState({ enteredText: event.target.value })
                      }
                    />
                  </form>
                  {this.props.attachment && (
                    <a href={this.props.attachment}>Attachment</a>
                  )}
                </div>
              )}
            </div>
          </div>
        </li>
      </div>
    );
  }
}
