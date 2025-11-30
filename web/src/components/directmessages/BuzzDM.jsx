import React, { useEffect, useState } from "react";
import ReactDOM from 'react-dom';
import Container from 'react-bootstrap/Container';
import Row from 'react-bootstrap/Row';
import Col from 'react-bootstrap/Col';
import {
    getSessionKey,
    setOnAuthChange,
    isLoggedIn,
    getUsername,
} from "../BuzzContext";
import CreateDM from "./CreateDM";
import CreateChat from "./CreateChat";
import DM from "./DM";

// type Props = {
//     children: Array<any>;
// };

/**
 * Rendering of page to view direct messages from friends
 */
export default function BuzzDM(props) {
    // const [enteredText, setEnteredText] = useState("");
    const [chat, setChat] = useState([]);
    // const [color, setColor] = useState("card-body bg-primary"); //can pass anything into states
    // const [DM, setDMs] = useState([]);
    //TypeError: Invalid attempt to destructure non-iterable instance. In order to be iterable, non-array objects must have a [Symbol.iterator]() method.
    //solve by making {chat, setChat} --> but then setChat isn't a function

    // const [] chat, setChat ] = useState <
    //     Array < {
    //     chatID: Number,
    //     username: String,
    //     chatName: String,
    // } > ([]);


    const fetchDMS = () => { //get an array of chatIDs

        // Only fetch DMS if we are logged in
        if (!isLoggedIn()) return;

        // Fetch updated list of DM chats
        fetch(
            "xxxx/dmuser?" +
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
                    setChat(json.mData);
                } else {
                    alert("Failed to get your DMs :(");
                }
            });


    };

    useEffect(() => {
        fetchDMS();

        console.log("in the use");
    }, []);



    const [activeChat, setActiveChat] = useState(null);
    // var chats = [{
    //     chatId: 2,
    //     chatName: "alexis",
    // },
    // {
    //     chatId: 3,
    //     chatName: "wilmer",
    // },
    // {
    //     chatId: 4,
    //     chatName: "xxxx",
    // },
    // {
    //     chatId: 6,
    //     chatName: "dave",
    // }];



    return (<>
        <div className="row">
            <div className="col-sm-4">
                <h4> CHATS </h4>
                <>
                    <CreateChat onNewChat={(newChat) => {
                        setChat((prevState) => {
                            return [newChat, ...prevState];
                        });
                    }} />
                    <div style={{ maxHeight: "300px", overflowY: "scroll" }}>{chat.map((chatObject, index) => {
                        return <div key={chatObject.chatid} >
                            <div className={"card w-auto h-auto bg-info text-white"} onClick={() => {
                                setActiveChat(chatObject) //on click setting activeChat to hold the object contained in chatObject which is the chatid and chatname

                            }}>
                                <div className={chatObject == activeChat ? "card-body bg-success" : "card-body bg-secondary"} >
                                    < h5 id="root" className="card-title text-center text-white" >
                                        {chatObject.chatname}
                                    </h5>
                                </div>
                            </div>
                        </div>;
                    })}</div>
                </>
            </div>
            <div className="col-sm-8">
                <>
                    <h4> MESSAGES </h4>
                    {activeChat != null && <DM chatid={activeChat.chatid} chatname={activeChat.chatname}> </DM>}
                    {/* <div className="card-text mt-4 mb-4">
                        <input
                            type="text"
                            className="form-control"
                            placeholder="New Message?"
                            aria-label="Recipient's username"
                            aria-describedby="basic-addon2"
                            value={enteredText}
                            onChange={(event) => setEnteredText(event.target.value)}
                        />
                    </div> */}

                </>
            </div>
        </div>
        {/* <div className="row">
            <div className="col-sm-4">
                <>{chat.map((chatObject, index) => {
                    return <>
                        <div className="card w-auto bg-info text-white">
                            <div className={index % 2 == 0 ? "card-body bg-primary" : "card-body bg-secondary"} >
                                <h5 id="root" className="card-title text-center text-white" onClick={() => {
                                    setActiveChat(chatObject) //on click setting activeChat to hold the object contained in chatObject which is the chatid and chatname
                                }}>
                                    {chatObject.chatname}
                                </h5>
                            </div>
                        </div></>;
                })}</>
            </div>
            <div className="col-sm-8">
                {activeChat != null && <DM chatid={activeChat.chatid} chatname={activeChat.chatname}> </DM>}
            </div >
        </div > */}
    </>
    );



    //fetch

    // function Clock() {
    //     const randomColor = "#" + Math.floor(Math.random() * 16777215).toString(16);
    //     return (
    //         <div>
    //             <h1 style={{ backgroundColor: randomColor }}>Hello, world!</h1>
    //         </div>
    //     );
    // }

    // ReactDOM.unstable_createRoot(document.getElementById('root')).render(<Clock />);

    // return (<>
    //     <div className="row">
    //         <div className="col-sm-4">
    //             <h4> CHATS </h4>
    //             <h7> click a name to bring up chat</h7>
    //         </div>
    //         <div className="col-sm-8">
    //             <h4> MESSAGES </h4>
    //             <div className="card-text mt-4 mb-4">
    //                 <input
    //                     type="text"
    //                     className="form-control"
    //                     placeholder="New Message"
    //                     aria-label="Recipient's username"
    //                     aria-describedby="basic-addon2"
    //                     value={enteredText}
    //                     onChange={(event) => setEnteredText(event.target.value)}
    //                 />
    //             </div>

    //         </div>

    //     </div>
    //     <div className="row">
    //         <div className="col-sm-4">
    //             <>{Object.keys(messages).map((name, index) => {
    //                 return <>
    //                     <div className="card w-auto bg-info text-white">
    //                         <div className="card-body bg-info">
    //                             <h5 className="card-title text-center" onClick={() => setPage(name)}>
    //                                 {name}
    //                             </h5>
    //                         </div>
    //                     </div></>;
    //             })}</>
    //         </div>
    //         <div className="col-sm-8">
    //             <> {page != null && messages[page].map((message, index) => { //if the page is not null, then display the messages
    //                 return <> <div className="card w-1 bg-light text-black" >
    //                     <div className="card-body bg-light">
    //                         <h6 className="card-title">
    //                             {message.sender}
    //                         </h6>
    //                         <p>{message.message}</p>
    //                     </div>
    //                 </div> </>;
    //             })}</>
    //         </div >
    //     </div >
    // </>
    // );


    //VERSION WITH CARDS

    // return (
    //     <div className="row">
    //         <div className="col-sm-6">
    //             <>{Object.keys(messages).map((name, index) => {
    //                 return <> <div className="card bg-info text-white"
    //                     style={{ width: "10vw", alignSelf: "left", minWidth: "475px" }}>
    //                     <div className="card-body">
    //                         <h5 className="card-title"
    //                             onClick={() => setPage(name)}>{name}
    //                         </h5>
    //                     </div>
    //                 </div> </>;
    //             })}</>
    //         </div>
    //         <div className="col-sm-6">
    //             <> {page != null && messages[page].map((message, index) => { //if the page is not null, then display the messages
    //                 return <> <div className="card bg-light text-black"
    //                     style={{ width: "45vw", alignSelf: "right", minWidth: "475px" }} >
    //                     <div className="card-body">
    //                         <h4>{message.sender}</h4>
    //                         <p>{message.message}</p>
    //                     </div>
    //                 </div> </>;
    //             })}</>
    //         </div >
    //     </div>

    // );



    //BEST BEST VERSION
    // return (
    //     <Container>
    //         <span className="border">
    //             <Row>
    //                 <Col>
    //                     <>{Object.keys(messages).map((name, index) => {
    //                         return <> <div className="card"
    //                             style={{ width: "50vw", alignSelf: "center", minWidth: "475px" }}
    //                             onClick={() => setPage(name)}>{name}</div>
    //                             <div className="card-body">
    //                                 'Click to open chat'
    //                             </div></>;
    //                     })}</>

    //                 </Col>
    //                 <Col>
    //                     {page != null && messages[page].map((message, index) => { //if the page is not null, then display the messages
    //                         return (<>
    //                             <h4>{message.sender}</h4>
    //                             <p>{message.message}</p></>);
    //                     })}
    //                 </Col>
    //             </Row>
    //         </span >
    //     </Container >
    // );



}
