import React, { useState } from "react";
import { BuzzUser } from "../../models/BuzzUser";

type Props = {
  user: BuzzUser;
};

export default function BuzzIdeaHeader(props: Props) {
  return (
    <>
      <div className="container">
        <div className="row">
          <div className="col-2">
            {props.user && props.user.pictureUrl && (
              <img
                src={props.user.pictureUrl}
                alt="Pic"
                className="img-thumbnail"
              />
            )}
          </div>
          <div className="col-sm d-flex align-items-center">
            {props.user && (
              <h5 className="card-title">{props.user.getUsername()}</h5>
            )}
            {!props.user && <h5 className="card-title">anonymous</h5>}
          </div>
        </div>
      </div>
    </>
  );
}
