import { getSessionKey, isLoggedIn } from "../components/BuzzContext";

export default function fetchUser(username: string): Promise<BuzzUser> {
  if (!isLoggedIn()) {
    return;
  }

  return fetch(
    "xxxx/buzzusers/" +
      username +
      "?" +
      new URLSearchParams({
        sessionkey: getSessionKey(),
      }),
    {
      method: "GET",
    }
  )
    .then((response) => response.json())
    .then((json) => {
      var userProfile = new BuzzUser();

      userProfile.email = json.mData.email;
      userProfile.name = json.mData.name;
      userProfile.pictureUrl = json.mData.pictureUrl;
      userProfile.locale = json.mData.locale;
      userProfile.familyName = json.mData.familyName;
      userProfile.givenName = json.mData.givenName;
      userProfile.username = json.mData.email;

      return userProfile;
    });
}

export function userFromGoogleObject(googleObj: any) {
  var user = new BuzzUser();

  user.email = googleObj.email;
  user.name = googleObj.name;
  user.pictureUrl = googleObj.imageUrl;
  user.locale = googleObj.locale;
  user.familyName = googleObj.familyName;
  user.givenName = googleObj.givenName;
  user.username = googleObj.email;

  return user;
}

export class BuzzUser {
  username: string;
  email: string;
  name: string;
  pictureUrl: string;
  locale: string;
  familyName: string;
  givenName: string;

  getUsername = () => {
    return this.username;
  };
}
