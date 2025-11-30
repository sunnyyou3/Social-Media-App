import React, { useState } from "react";
import CommentSection from "./CommentSection";
import BuzzIdeaHeader from "./BuzzIdeaHeader";
import BuzzIdeaCard from "./BuzzIdeaCard";
import BuzzIdeaDescription from "./BuzzIdeaDescription";
import BuzzIdeaVotes from "./BuzzIdeaVotes";
import fetchUser, { BuzzUser } from "../../models/BuzzUser";
import { getSessionKey, isLoggedIn, getCurrentUser } from "../BuzzContext";

type Props = {
  id: number;
  username: string;
  description: string;
  attachment: string;
  isOwner: boolean;
};

type State = {
  user: BuzzUser;
  description: string;
};

export default class Idea extends React.Component<Props, State> {
  state = {
    user: this.props.isOwner ? getCurrentUser() : null,
    description: this.props.description,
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
      <BuzzIdeaCard>
        <BuzzIdeaHeader user={this.state.user} />
        <div className="container">
          <div className="row mt-4 mb-4">
            <BuzzIdeaDescription
              idea={this.props.id}
              isOwner={this.props.isOwner}
              description={this.state.description}
              attachment={this.props.attachment}
              onChangeDescription={(newDescription) => {
                this.setState({ description: newDescription });
              }}
            />
          </div>
          <div className="row mt-4 mb-4">
            <CommentSection idea={this.props.id} />
          </div>
          <div className="row mt-4 mb-4">
            <BuzzIdeaVotes idea={this.props.id} />
          </div>
        </div>
      </BuzzIdeaCard>
    );
  }
}
