import React, { useState } from "react";
import fetchUser from "../../models/BuzzUser";
import {
    getSessionKey,
    isLoggedIn,
    getCurrentUser,
    getUsername,
    FILE_TYPES,
} from "../BuzzContext";
import BuzzDM from "./BuzzDM";
import { FileUploader } from "react-drag-drop-files";
import { getBase64 } from "../../utils/Utils";

type Props = {
    chatid: Number,
    onNewDM: (newDM: {
        // chatid: number,
        sender: string;
        message: string;
        link: string;
        //  link: string;
    }) => void;
};

export default function CreateDM(props: Props) {
    const [enteredText, setEnteredText] = useState("");
    const [file, setFile] = useState(null);

    const prepareDM = () => {
        // Only attempt to post idea if we are logged in
        if (!isLoggedIn()) return;

        if (enteredText == "") {
            alert("Type a message!");
            return;
        }

        const message = enteredText;

        const uploadDM = (rawData: string) => {
            if (rawData) {
                var body = JSON.stringify({
                    message,
                    link: rawData,
                    fileName: file.name,
                    fileType: file.type,
                });
            } else {
                var body = JSON.stringify({
                    message,
                })
            }

            fetch(

                "xxxx/directmessage/" + props.chatid + "?" +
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
                    console.log(json.mStatus);
                    if (json.mStatus == "ok") {
                        props.onNewDM({
                            // chatid: json.mData, //on successful post the json will return the message id
                            sender: "",
                            message,
                            link: json.mMessage,
                        });
                        setEnteredText("");
                        setFile(null);
                        console.log(json.mData);
                    } else {
                        alert("Failed to send message :(");
                    }
                });
        };

        if (file) {
            getBase64(file as Blob).then((rawData: string) => {
                uploadDM(rawData);
            });
        } else {
            uploadDM(null);
        }
    };

    return (
        <>
            {!isLoggedIn() && <p className="card-text">Sign in to chat!</p>}
            {isLoggedIn() && (
                <>
                    <div className="col-sm-8" >
                        <form
                            onSubmit={(event) => {
                                event.preventDefault();
                                prepareDM();
                            }}
                        >

                            <div className="card-text mt-4 mb-4">
                                <input
                                    type="text"
                                    className="form-control"
                                    placeholder="New Message?"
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
                                onClick={prepareDM}
                            >
                                Send
                            </button>
                        </div>
                    </div></>
            )
            }
        </>
    );
}
