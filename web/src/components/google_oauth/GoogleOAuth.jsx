import React, { useState } from "react";
import { GoogleLogin, GoogleLogout } from "react-google-login";
import {
  isLoggedIn,
  setGoogleProfileObject,
  setSessionKey,
  setOnAuthChange,
  signOut,
} from "../BuzzContext";

/**
 * Rendering of the Google OAuth handler
 */
export default function GoogleOAuth(props) {
  // Keep track of if the user is logged in to display the correct button
  const [loggedIn, setLoggedIn] = useState(isLoggedIn());
  setOnAuthChange((signedIn) => {
    setLoggedIn(signedIn);
  });

  var handleGoogleLogin = async (response) => {
    // Save the profile object
    setGoogleProfileObject(response.profileObj);

    // Attempt to retrieve a sessionKey
    fetch("xxxx/oauth/" + response.tokenId, {
      method: "POST", // *GET, POST, PUT, DELETE, etc.
    })
      .then((response) => response.json())
      .then((data) => setSessionKey(data));
  };

  var handleGoogleLogout = async (response) => {
    // Signal to other components that we have signed out
    signOut();
  };

  return (
    <>
      {!loggedIn && props.displayLogin && (
        <GoogleLogin
          clientId="xxx"
          buttonText="Login with Google"
          onSuccess={handleGoogleLogin}
          onFailure={() => console.log("Failed to login with Google")}
          cookiePolicy={"single_host_origin"}
          isSignedIn={true}
        />
      )}
      {loggedIn && props.displayLogout && (
        <GoogleLogout
          clientId="xxx"
          buttonText="Logout"
          onLogoutSuccess={handleGoogleLogout}
        ></GoogleLogout>
      )}
    </>
  );
}
