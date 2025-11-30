import * as React from "react";
import BuzzHomeFeed from "./home/BuzzHomeFeed";
import BuzzGlobalFeed from "./global/BuzzGlobalFeed";
import BuzzNotifications from "./notifications/BuzzNotifications";
import BuzzDM from "./directmessages/BuzzDM";
import BuzzProfile from "./profile/BuzzProfile";
import { userFromGoogleObject, BuzzUser } from "../models/BuzzUser";

/**
 * Class containing  objects needed in several classes
 */
export const PAGES = [
  { path: "/home", name: "Home", Component: BuzzHomeFeed },
  { path: "/global", name: "Global", Component: BuzzGlobalFeed },
  {
    path: "/notifications",
    name: "Notifications",
    Component: BuzzNotifications,
  },
  {
    path: "/directmessages",
    name: "Direct Messages",
    Component: BuzzDM,
  },
  {
    path: "/profile",
    name: "Profile",
    Component: BuzzProfile,
  },
];

export const FILE_TYPES = ["JPG", "PNG", "GIF", "PDF"];

var googleProfileObject: any;
var sessionKey: string;
var loggedIn: boolean = false;
var profile: any;
var currentUser: BuzzUser;

// Functions to run when the status of user auth changes
var onAuthChange: Array<(signedIn: boolean) => void> = [];

/**
 * Functions to interact with Context
 */
export const setGoogleProfileObject = (profileObj: any) => {
  googleProfileObject = profileObj;
  currentUser = userFromGoogleObject(profileObj);
};

export const getGoogleProfileObject = () => {
  return googleProfileObject;
};

export const setSessionKey = (key: string) => {
  sessionKey = key;
  loggedIn = true;

  handleAuthChange(true);

  // TODO: Fetch the current user's profile. Will probably need to add a route to backend
};

export const getCurrentUser = () => {
  return currentUser;
};

export const getUsername = () => {
  return currentUser.email;
};

export const signOut = () => {
  googleProfileObject = null;
  sessionKey = null;
  loggedIn = false;

  handleAuthChange(false);
};

function handleAuthChange(signedIn: boolean) {
  // When user auth changes, run all functions we promised to run
  for (var i = 0; i < onAuthChange.length; i++) {
    onAuthChange[i](signedIn);
  }
}

export const setOnAuthChange = (func: (signedIn: boolean) => void) => {
  onAuthChange.push(func);
};

export const isLoggedIn = (): boolean => {
  return loggedIn;
};

export const getSessionKey = (): string => {
  return sessionKey;
};
