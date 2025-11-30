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
    onNewChat: (newChat: {
        chatid: Number,
        username: string;
        chatname: string;
    }) => void;
};

export default function CreateChat(props: Props) {
    const [enteredUser, setTextforUser] = useState("");
    const [enteredChatName, setTextforChatName] = useState("");
    const [file, setFile] = useState(null);

    const prepareChat = () => {
        // Only attempt to post idea if we are logged in
        if (!isLoggedIn()) return;

        if (enteredUser == "" || enteredChatName == "") {
            alert("Enter a user and/or a chat name!");
            return;
        }

        const username = enteredUser;
        const chatname = enteredChatName;

        const startChat = () => {

            var body = JSON.stringify({
                username,
                chatname
            })

            fetch(
                "xxxx/dmuser?" +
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
                        if (json.mData == -1) {
                            alert("Invalid user try again");
                            return;
                        }
                        props.onNewChat({
                            chatid: json.mData,
                            username,
                            chatname
                        });
                        setTextforUser("");
                        setTextforChatName("");
                        setFile(null);
                    } else {
                        alert("Failed to create chat :(");
                    }
                });
        };

        startChat();
    };



    return (
        <>
            {!isLoggedIn() && <p className="card-text">Sign in to chat!</p>}
            {isLoggedIn() && (
                <>
                    <form
                        onSubmit={(event) => {
                            event.preventDefault();
                            prepareChat();
                        }}
                    >
                        <div className="row">
                            <div className="col-sm-6">
                                <div className="card-text mt-4 mb-4">
                                    <input
                                        type="text"
                                        className="form-control"
                                        placeholder="Username to Chat"
                                        aria-describedby="basic-addon2"
                                        value={enteredUser}
                                        onChange={(event) => setTextforUser(event.target.value)}
                                    />
                                </div>
                            </div>
                            <div className="col-sm-6">
                                <div className="card-text mt-4 mb-4">
                                    <input
                                        type="text"
                                        className="form-control"
                                        placeholder="Create Chat Name"
                                        aria-describedby="basic-addon2"
                                        value={enteredChatName}
                                        onChange={(event) => setTextforChatName(event.target.value)}
                                    />
                                </div>
                            </div>
                        </div>
                    </form>
                    <div className="input-group-append">
                        <button
                            className="btn btn-outline-secondary"
                            type="button"
                            onClick={prepareChat}
                        >
                            Create Chat!
                        </button>
                    </div></>
            )}
        </>
    );
}
