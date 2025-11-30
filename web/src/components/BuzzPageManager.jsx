import React, { useState } from "react";
import {
  BrowserRouter as Router,
  Route,
  Redirect,
} from "react-router-dom";
import { CSSTransition } from "react-transition-group";
import { PAGES, isLoggedIn, setOnAuthChange } from "./BuzzContext";
import GoogleOAuth from "./google_oauth/GoogleOAuth";

/**
 * Render the correct page given the URL
 *
 */
export default function BuzzPageManager() {
  const [loggedIn, setLoggedIn] = useState(isLoggedIn());

  // Wheneever the user signs in or out, we need to render different components
  setOnAuthChange((signedIn) => {
    setLoggedIn(signedIn);
  });

  return (
    <>
      {loggedIn &&
        PAGES.map(({ path, Component }) => (
          <Route key={path} exact path={path}>
            {({ match }) => (
              <CSSTransition
                in={match != null}
                timeout={300}
                classNames="page"
                unmountOnExit
                mountOnEnter
              >
                <div className="page">
                  <Component />
                </div>
              </CSSTransition>
            )}
          </Route>
        ))}
        <Redirect to="/home" />
      {!loggedIn && <GoogleOAuth displayLogin />}
    </>
  );
}
