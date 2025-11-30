import * as React from "react";
import { Link, NavLink } from "react-router-dom";
import { PAGES } from "../BuzzContext";
import { Navbar, Nav } from "react-bootstrap";
import GoogleOAuth from "../google_oauth/GoogleOAuth";

/**
 * Rendering of Nav
 */
export default function BuzzNav() {
  return (
    <div className="fixed-top">
      <div className="collapse" id="navbarToggleExternalContent">
        <div className="bg-light p-4">
          <div className="btn-group-vertical">
            <Link to="/profile">
              <h5 className="text-muted h8 text-decoration-none">My Profile</h5>
            </Link>
            <GoogleOAuth displayLogout />
          </div>
        </div>
      </div>
      <nav className="navbar navbar-light bg-light">
        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#navbarToggleExternalContent"
          aria-controls="navbarToggleExternalContent"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon"></span>
        </button>
        <Navbar bg="light">
          <Nav className="mx-auto">
            {PAGES.map((route) => {
              if (route.path == "/profile") return null;
              return (
                <Nav.Link
                  key={route.path}
                  as={NavLink}
                  to={route.path}
                  activeClassName="active"
                  exact
                >
                  {route.name}
                </Nav.Link>
              );
            })}
          </Nav>
        </Navbar>
      </nav>
    </div>
  );
}
