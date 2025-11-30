import React, { useState } from "react";
import fetchUser, { BuzzUser } from "../../models/BuzzUser";
import { getSessionKey, isLoggedIn, getCurrentUser } from "../BuzzContext";
import CreateDM from "./CreateDM";


type Props = { //creating structure of chat table 
    chatid: number;
    chatname: String;
};

type State = {
    messages: Array<{ sender: String, message: String, link: string }>;
};

export default class DM extends React.Component<Props, State> {
    state = {
        messages: new Array(),
    };

    fetched = false;

    fetchMessages = () => {

        // Only fetch DMS if we are logged in
        if (!isLoggedIn()) return;

        if (this.fetched) {
            this.fetched = false;
            return
        }
        // Fetch updated list of DM chats
        fetch(
            "xxxx/directmessage/" + this.props.chatid + "?" +
            new URLSearchParams({
                sessionkey: getSessionKey(),
            }),
            {
                method: "GET",
            }
        )
            .then((response) => response.json())
            .then((json) => {
                if (json.mStatus == "ok" && json.mData) {
                    // var tmp = [];
                    // for (var i = 0; i < json.mData.length; i++) {
                    // }
                    this.fetched = true; //when we come back it'll be true
                    this.setState({ messages: json.mData });
                } else {
                    alert("Failed to get your messages for this chat :(");
                }
            });
        //newState ... prevState
    };
    // const[DM, setDM] = useState([]);

    componentDidMount() {
        this.fetchMessages();
    }

    componentDidUpdate() {
        console.log("udpating ");
        this.fetchMessages();
    }

    // DON'T WANT TO USE STATE.USER WANT TO USE USER THAT ISN'T ME 
    render() {

        // this.fetchMessages();


        //set state and fetch
        return (
            <div >
                <CreateDM
                    chatid={this.props.chatid}
                    onNewDM={(newDM) => {
                        this.setState((prevState) => {
                            prevState.messages.unshift(newDM); //add to the end
                            return prevState;
                        });
                    }} />
                <div style={{ maxHeight: "300px", overflowY: "scroll" }}>
                    {this.state.messages.map((message, index) => { //if the page is not null, then display the messages
                        return <div key={Math.random()} > <div className="card w-1 bg-light text-black" >
                            <div className="card-body bg-light">
                                <h6 className="card-title">
                                    {message.sender}
                                </h6>
                                <p>{message.message}</p>
                                {message.link != null && < a href={message.link}>
                                    {" "}
                                    Attachment
                                </a>}

                            </div>
                        </div> </div>;
                    })}
                </div>
                {this.state.messages.length == 0 && <p>{"no messages in this chat"}</p>}
            </div>
        );
    }


}