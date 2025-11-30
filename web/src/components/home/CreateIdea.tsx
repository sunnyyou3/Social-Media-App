import React, { useState } from "react";
import fetchUser from "../../models/BuzzUser";
import {
  getSessionKey,
  isLoggedIn,
  getCurrentUser,
  getUsername,
  FILE_TYPES,
} from "../BuzzContext";
import BuzzIdeaCard from "./BuzzIdeaCard";
import BuzzIdeaHeader from "./BuzzIdeaHeader";
import { FileUploader } from "react-drag-drop-files";
import { getBase64 } from "../../utils/Utils";

type Props = {
  onAddIdea: (newIdea: {
    id: number;
    username: string;
    description: string;
    link: string;
  }) => void;
};

export default function CreateIdea(props: Props) {
  const [enteredText, setEnteredText] = useState("");
  const [file, setFile] = useState(null);

  const prepareIdea = () => {
    // Only attempt to post idea if we are logged in
    if (!isLoggedIn()) return;

    if (enteredText == "") {
      alert("Enter a description!");
      return;
    }

    const description = enteredText;

    const uploadIdea = (rawData: string) => {
      if (rawData) {
        var body = JSON.stringify({
          description,
          link: rawData,
          fileName: file.name,
          fileType: file.type,
        });
      } else {
        var body = JSON.stringify({
          description,
        })
      }
      fetch(
        "xxxx/ideas?" +
        new URLSearchParams({
          sessionkey: getSessionKey(),
        }),
        {
          method: "POST",
          body: body,
        }
      )
        .then((response) => response.json())
        .then((json) => {
          if (json.mStatus == "ok") {
            props.onAddIdea({
              id: json.mData,
              username: getUsername(),
              description,
              link: json.mMessage,
            });
            setEnteredText("");
            setFile(null);
          } else {
            alert("Failed to upload idea!");
          }
        });
    };

    if (file) {
      getBase64(file as Blob).then((rawData: string) => {
        uploadIdea(rawData);
      });
    } else {
      uploadIdea(null);
    }
  };

  return (
    <>
      {!isLoggedIn() && <p className="card-text">Sign in to post an idea!</p>}
      {isLoggedIn() && (
        <BuzzIdeaCard>
          <BuzzIdeaHeader user={getCurrentUser()} />
          <form
            onSubmit={(event) => {
              event.preventDefault();
              prepareIdea();
            }}
          >
            <div className="card-text mt-4 mb-4">
              <input
                type="text"
                className="form-control"
                placeholder="What are you thinking today?"
                aria-label="Recipient's username"
                aria-describedby="basic-addon2"
                value={enteredText}
                onChange={(event) => setEnteredText(event.target.value)}
              />
              <FileUploader
                handleChange={(newFile: File) => {
                  setFile(newFile);
                }}
                multiple={false}
                name="file"
                types={FILE_TYPES}
              />
            </div>
          </form>
          <div className="input-group-append">
            <button
              className="btn btn-outline-secondary"
              type="button"
              onClick={prepareIdea}
            >
              Post
            </button>
          </div>
        </BuzzIdeaCard>
      )}
    </>
  );
}
