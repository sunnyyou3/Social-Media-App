import React, { useState } from "react";
import {
  getSessionKey,
  isLoggedIn,
  getUsername,
  FILE_TYPES,
} from "../BuzzContext";
import { FileUploader } from "react-drag-drop-files";
import { getBase64 } from "../../utils/Utils";

type Props = {
  idea: number;
  onAddComment: (newComment: {
    id: number;
    idea: number;
    username: string;
    description: string;
    link: string;
  }) => void;
};

export default function CreateComment(props: Props) {
  const [enteredText, setEnteredText] = useState("");
  const [file, setFile] = useState(null);

  const prepareComment = () => {
    // Only attempt to post idea if we are logged in
    if (!isLoggedIn()) return;

    if (enteredText == "") {
      alert("Enter a description!");
      return;
    }

    const description = enteredText;

    const uploadComment = (rawData: string) => {
      if (rawData) {
        var body = JSON.stringify({
          idea: props.idea,
          description,
          link: rawData,
          fileName: file.name,
          fileType: file.type,
        });
      } else {
        var body = JSON.stringify({
          idea: props.idea,
          description,
        });
      }
      fetch(
        "xxxx/comments?" +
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
            props.onAddComment({
              id: json.mData,
              idea: props.idea,
              username: getUsername(),
              description,
              link: json.mMessage,
            });
            setEnteredText("");
            setFile(null);
          } else {
            alert("Failed to comment!");
          }
        });
    };

    if (file) {
      getBase64(file as Blob).then((rawData: string) => {
        uploadComment(rawData);
      });
    } else {
      uploadComment(null);
    }
  };

  return (
    <form
      onSubmit={(event) => {
        event.preventDefault();
        prepareComment();
      }}
    >
      <div className="input-group mb-3">
        <input
          type="text"
          className="form-control"
          placeholder="Reply..."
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
  );
}
