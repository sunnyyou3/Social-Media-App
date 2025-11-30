import * as React from "react";
import { HashRouter as Router, Route, Link, Switch } from "react-router-dom";
import BuzzNav from "./nav/BuzzNav";
import BuzzPageManager from "./BuzzPageManager";
import BuzzFooter from "./footer/BuzzFooter";
import "../styles/index.css";
import BuzzDM from "./directmessages/BuzzDM";

/**
 * Top level rendering of The Buzz
 */
//router changes url without refreshing
export default class BuzzContainer extends React.Component {
  render() {
    return (
      <Router>
        <BuzzNav />
        <BuzzPageManager />
        <BuzzFooter />
      </Router>
    );
  }
}
