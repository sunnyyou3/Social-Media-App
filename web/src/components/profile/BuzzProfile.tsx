import { userInfo } from "os";
import React, { useState } from "react";
import { BuzzUser } from "../../models/BuzzUser";
import { getCurrentUser, getSessionKey, isLoggedIn, getUsername } from "../BuzzContext";

/**
 * Page to allow buzzuser to edit their own profile
 */



export default class BuzzProfile extends React.Component {
  render() {

    // this.fetchMessages();

    var user = getCurrentUser();
    //set state and fetch
    return (
      <div className="row">
        <div className="col-sm-2">
          {user && user.pictureUrl && (
            <img
              src={user.pictureUrl}
              alt="Pic"
              className="img-thumbnail"
            />
          )}
        </div>
        <div className="col-sm-10">
          {user && (
            <>
              <div>
                <h5 className="card-title"> {user.name}</h5>
              </div>
            </>
          )
          }
          {
            user && (
              <div>
                <h6> {user.username} </h6>
              </div>
            )
          }
          <div>
            <a href="https://twitter.com/dave_jha"> best site on earth</a>
          </div>
          {!user && <h5 className="card-title">not signed in</h5>}
        </div>
      </div >
    );
  }
}
