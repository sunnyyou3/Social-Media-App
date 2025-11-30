import * as React from "react";
import { HashRouter as Router, Route, Link, Switch } from 'react-router-dom';
import GoogleLogin from 'react-google-login';
import { GoogleLogout } from 'react-google-login';
import { response } from "express";



/*Class to display the user interface of the webpage
 *Currently displays the create message button
 *When message is pressed, open up EntryForm and hide button
 */
class UserInterface extends React.Component {
    //Wait to see if button has been pressed
    state = {
        waiting: true
    }

    //Event handler to see if button has been pressed
    toggle = (_e: React.MouseEvent<HTMLButtonElement>) => {
        this.setState({waiting: false})
    }
    
    //Print the user interface to the webpage depending on whether button has been pressed
    render() {
        if(this.state.waiting){
            return(
		//div = basically a container (like a box in flutter where you can make your own widget)
                <div>
                    <button
                    style={{color: "blue", position: 'absolute', right: 300, height: 50}}  onClick={this.toggle}> 
                    <span>Create Message</span> 
                    </button>
                </div>
            );
        }
        else{
            return(
		//basically this is how you call a function (start and end thing)
                <EntryForm/>
            )
        }
    }   
} 

/*Class EntryForm to display textbox for user to post a new idea
 *Posts new idea upon submission
 */
// POSTING SCREEN
class EntryForm extends React.Component<any, any> {
    /*author for the author field of the ideas json requirement
     *description for the description field of the ideas json requirement
     *waiting for submission
    */
    state = {
      id: "",
      username: "" ,
      description: "" ,
      waiting: true
    }

    //ADD IN A GET USERNAME!!!!!

    /**
     * This lambda will run any time its associated input element changes.  Its
     * job is to update the state with the value of the input element.
     */
    handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        this.setState({ [e.target.name]: e.target.value });
    }

    //does the post and hides the entryform when button has been pressed
    toggle = (_e: React.MouseEvent<HTMLButtonElement>) => {
        
        this.setState({waiting: false})
            const requestOptions = {
                headers: {
                    'Content-Type': 'application/json'
                },
                method: 'POST',
                body: JSON.stringify(this.state)
            };

            fetch("xxxx/ideas", requestOptions)
                
            .then(response => response.json())
            .then(data => {
                console.log('Success:', data);
                window.location.reload();
            })
            .catch((error) => {
            console.error('Error:', error);
            });
            
    }

    //style for the position and appearance of the form
    formStyle = {
        position: "absolute",
        top: 100,
        right: 500
    }

    /** Render the component */
    //check original tables & see what's changed
    render() {

        if(this.state.waiting){}
        else{
            return <div>
                <ul >
                    <li>{this.state.username + "posted " + this.state.description}</li> 
                </ul>
                </div>
        }
        return (
            //FIX ERROR HERE BEFORE SUBMITTING!!!
            <div /*style={formStyle}*/ data-testid="entryform">

                <p>Please enter the name of the user to post as: </p>
                <input type="text" name="username" onChange={this.handleChange} value={this.state.username} />

                <p>Please enter the description</p>
                <input type="text" name="description" onChange={this.handleChange} value={this.state.description} />
                <div><button onClick={this.toggle}>Submit</button> </div>
            </div>
            
        );
        
    }
}


/*Class GetIDeas retreives the list of ideas from the table of ideas
 *For now, it currently also retreives the likes from the likes table
 *In render, print out the ideas and a like button on the webpage
 */
 class GetIdeas extends React.Component<any, any> {
    //Create an arrary to store ideas
     constructor(props: any) {
        super(props)
        this.state = { 
            ideas: [],
            likes: [],
            dislikes: [],
            comments: []
        };
    }

    //fetch to 'GET' ideas from the database
    componentDidMount() {
        fetch("xxxx/ideas", {
            method: 'GET'
        })
          .then(response => response.json())    //Change JSON format into strings
          //.then(json => console.log(json)); 
          .then(json => this.setState({ ideas: json.mData}));  //Store ideas into the array

        //HOW TO GET THE ID FOR THE PERSON WHO'S COMMENTING
        fetch("xxxx/likes", {
            method: 'GET'
        })
            .then(response => response.json())    //Change JSON format into strings
            //.then(json => console.log(json)); 
            .then(json => this.setState({ likes: json.mData}));
        fetch("xxxx/dislikes", {
            method: 'GET'
        })
            .then(response => response.json())    //Change JSON format into strings
            //.then(json => console.log(json)); 
            .then(json => this.setState({ dislikes: json.mData}));
        fetch("xxxx/comments", {
            method: 'GET'
        })
            .then(response => response.json())    //Change JSON format into strings
            //.then(json => console.log(json)); 
            .then(json => this.setState({ comments: json.mData}));  //Store username into the array

      }



      //Print ideas
      render() {
            return (
                    <div id="showElements">
                    <h3>All Messages</h3>
                    <UserInterface/>
                        <ul>
                            {this.state.ideas &&
                            this.state.ideas.length > 0 &&
                                this.state.ideas.map( (element: any, index: any) => (
                                    <><li key={element.id} id={element.id}>{element.id + " " + element.author + " posted  " + element.description}</li>
                                        <LikedButton key={index} id={element.id} user={element.author} color="white" color2="green" like="Like" /><GetComments/></>
                                ))
                            }
                        </ul>
                    </div>
            );
        
    }
}

/* Dislike Code
<ul>
    {this.state.ideas &&
    this.state.ideas.length > 0 &&
        this.state.ideas.map( (element: any, index: any) => (
            <><li key={element.id} id={element.id}>{element.id + " " + element.author + " posted  " + element.description}</li>
                <DislikeButton key={index} id={element.id} user={element.author} color3="white" color4="red" dislike="Disike" /></>
        ))
    }
</ul>

fetch("xxxx/dislikes", {
    method: 'GET'
})
    .then(response => response.json())    //Change JSON format into strings
    //.then(json => console.log(json)); 
    .then(json => this.setState({ dislikes: json.mData}));*/

/*
class DislikeButton extends React.Component<any, any> {
    constructor(props: any) {
        super(props)
        this.state = { 
            ideas: this.props.list,
            idea: this.props.id,
            username: this.props.user,
            disliked: true,
        };
    }

    postDislike(){
        fetch("xxxx/dislikes", {
            method: 'POST',
            body: JSON.stringify(this.state)
        })
          .then(response => response.json())    //Change JSON format into strings
          .then(json => console.log(json)); 

    }

    deleteDislike(){
        fetch("xxxx/dislikes/" + this.props.id, {
        method: 'DELETE',
    })
      .then(response => response.json())    //Change JSON format into strings
      .then(json => console.log(json)); 
    }


   //On a dislike button click, delete the like and refresh the page
   changeDislike(){
        this.setState({disliked: !this.state.disliked});
        this.postDislike();
        setTimeout(() => { window.location.reload(); }, 100);

    }

    render(){
        let bgColor = this.state.liked ? this.props.color : this.props.color2;
        //let bgColor2 = this.state.disliked ? this.props.color3 : this.props.color4;

        if(this.state.ideas != undefined){
           return(
            <div>
                <button style={{backgroundColor: bgColor}} onClick={this.changeDislike.bind(this)}>{this.props.dislike}</button>
            </div>
           )
        }else{
            
        }
    }
}
*/

/*Class LikedButton creates the liked buttons
 *this.props.idea will eventually be the number of likes for a idea,
 *for now it will be nothing
 *props color and color2 will change the color of the liked button between color and color2
 */
class LikedButton extends React.Component<any, any> {
        constructor(props: any) {
            super(props)
            this.state = { 
                ideas: this.props.list,
                idea: this.props.id,
                username: this.props.user,
                liked: true,
                disliked: true,
            };
        }

        //Post a like function
        postLike(){
            fetch("xxxx/likes", {
            method: 'POST',
            body: JSON.stringify(this.state)
        })
          .then(response => response.json())    //Change JSON format into strings
          .then(json => console.log(json)); 

        }

        //Delete a like function
        deleteLike(){
            fetch("xxxx/likes/" + this.props.id, {
            method: 'DELETE',
        })
          .then(response => response.json())    //Change JSON format into strings
          .then(json => console.log(json)); 
        }

        postDislike(){
            fetch("xxxx/dislikes", {
                method: 'POST',
                body: JSON.stringify(this.state)
            })
              .then(response => response.json())    //Change JSON format into strings
              .then(json => console.log(json)); 
    
        }

        deleteDislike(){
            fetch("xxxx/dislikes/" + this.props.id, {
            method: 'DELETE',
        })
          .then(response => response.json())    //Change JSON format into strings
          .then(json => console.log(json)); 
        }

        //On like button click, post a like and refresh the page
        changeLike(){
                this.setState({liked: !this.state.liked});
                this.postLike();
                setTimeout(() => { window.location.reload(); }, 100);

       }

       //On a dislike button click, delete the like and refresh the page
       changeDislike(){
            this.setState({disliked: !this.state.disliked});
            this.deleteLike();
            this.postDislike();
            setTimeout(() => { window.location.reload(); }, 100);

        }

        render(){
            let bgColor = this.state.liked ? this.props.color : this.props.color2;
            let bgColor2 = this.state.disliked ? this.props.color3 : this.props.color4;

            if(this.state.ideas != undefined){
               return(
                <div>
                    <button style={{backgroundColor: bgColor2}} onClick={this.changeDislike.bind(this)} >{this.props.dislike} {this.props.id}</button>
                </div>
               )
            }else{
                return (
                    <div>
                        <button style={{backgroundColor: bgColor}} onClick={this.changeLike.bind(this)}>{this.props.like}</button>
                    </div>
                )
            }
        }
}


class GetComments extends React.Component<any, any> {
    //Create an arrary to store ideas
    constructor(props: any) {
        super(props)
        this.state = { 
            id: [],
            ideaId: [],
            username: [],
            comment: []
        };
    }

    componentDidMount() {
        fetch("xxxx/comments/:id", {
            method: 'GET'
        })
          .then(response => response.json())    //Change JSON format into strings
          .then(json => this.setState({ id: json.mData}));  //Store ideas into the array

        fetch("xxxx/ideas/:id", {
            method: 'GET'
        })
            .then(response => response.json())    //Change JSON format into strings
            .then(json => this.setState({ ideaId: json.mData}));  //Store username into the array

        fetch("xxxx/buzzusers", {
            method: 'GET'
        })
            .then(response => response.json())    //Change JSON format into strings
            .then(json => this.setState({ username: json.mData}));  //Store username into the array

        fetch("xxxx/comments", {
            method: 'GET'
        })
            .then(response => response.json())    //Change JSON format into strings
            .then(json => this.setState({ comment: json.mData}));  //Store comments into the array
      }
      



      //Print comments
      render() {
            return (
                    //id are the leements that are shown
                    <div id="showElements">
                    <PostComment/>
                        <ul>
                            {this.state.comment &&
                            this.state.comment.length > 0 &&
                                this.state.comment.map( (element: any, index: any) => (
                                    <><li key={element.id} id={element.comment}>{element.id + " " + element.username + " posted  " + element.comment}</li></>
                                ))
                            }
                        </ul>

                    </div>
            );
        
    }
}


class PostComment extends React.Component {
    //Wait to see if button has been pressed
    state = {
        waiting: true
    }

    //Event handler to see if button has been pressed
    toggle = (_e: React.MouseEvent<HTMLButtonElement>) => {
        this.setState({waiting: false})
    }
    
    //Print the user interface to the webpage depending on whether button has been pressed
    render() {
        if(this.state.waiting){
            return(
                <div>
                    <button
                    style={{color: "blue", position: 'absolute', right: 600, height: 20}}  onClick={this.toggle}> 
                    <span>Add Comment</span> 
                    </button>
                </div>
            );
        }
        else{
            return(
		//basically this is how you call a function (start and end thing)
                <CommentForm/>
            )
        }
    }   
} 


class CommentForm extends React.Component<any, any> {



    //this is what you need for a post
    state = {
      username: "",
      comment: "" ,
      waiting: true
    }




    handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        this.setState({ [e.target.name]: e.target.value });
    }

    //does the post and hides the entryform when button has been pressed
    toggle = (_e: React.MouseEvent<HTMLButtonElement>) => {
        this.setState({waiting: false})
            const requestOptions = {
                headers: {
                    'Content-Type': 'application/json'
                },
                method: 'POST',
                body: JSON.stringify(this.state)    //Should add something to check if author/user exists in buzzusers
            };
            fetch("xxxx/comments", requestOptions)
                
            .then(response => response.json())
            .then(data => {
                console.log('Success:', data);
                window.location.reload();
            })
            .catch((error) => {
            console.error('Error:', error);
            });
            
    }

    //style for the position and appearance of the form
    formStyle = {
        position: "absolute",
        top: 100,
        right: 500
    }

    /** Render the component */
    render() {
        <h3>All Comments</h3>
        if(this.state.waiting){}
        else{
            return <div>
                <ul >
                    <li>{this.state.username + "commented " + this.state.comment}</li> 
                </ul>
                </div>
        }
        return (
            //FIX ERROR HERE BEFORE SUBMITTING!!!
            <div /*style={this.formStyle}*/ data-testid="commentform">

                <p>Please enter the description</p>
                <input type="text" name="comment" onChange={this.handleChange} value={this.state.comment} />
                <div><button onClick={this.toggle}>Post</button> </div>
            </div>
            
        );
        
    }
}

var sessionkey: ReadableStream<Uint8Array>;

class GoogleLoginButton extends React.Component <any, any> {

//attempted to add in the state via a global variable but this ended up the only method to not have compilation errors
//though there are still various errors

    responseGoogle=async (response:any)=>{
        //console log for debugging
        console.log(response);
        console.log('username: ' + response.profileObj.email)
        console.log('sub: ' + response.tokenId);
        console.log('email: ' + response.profileObj.email);
        console.log('name: ' + response.profileObj.name);
        console.log('pictureUrl: ' + response.profileObj.imageUrl);
        console.log('familyName: ' + response.profileObj.familyName);
        console.log('givenName: ' + response.profileObj.givenName);
        const token = response.tokenId;

        this.state = {
            username: response.profileObj.email,
            sub: response.googleId,
            email: response.profileObj.email,
            name: response.profileObj.name,
            imageUrl: response.profileObj.imageUrl,
            locale: "en",
            familyName: response.profileObj.familyName,
            givenName: response.profileObj.givenName,
            sessionKey: sessionkey
        }

        var wait = await(fetch("xxxx/oauth/" + token, {
        method: 'POST',
        body: JSON.stringify(this.state.sub)}));
        sessionkey = wait.body;

    }

    /*attempted to get the session key through the response of sending the token (sub)
    * while setting sessionkey as a global variable so it can be used elsewhere to get the username
    * at the moment it is not reading it but shows no errors
    */
    
    //posting all of the information into buzzusers table
    postProfile(){
        fetch("xxxx/buzzusers", {
        method: 'POST',
        body: JSON.stringify(this.state)});
    }

    render(){
        <script src="https://apis.google.com/platform.js" async defer></script>
        return(
            <div>
            <GoogleLogin
                clientId="320550436518-50uvolo5c2pl6p2clsr6ddn9f6aioc3n.apps.googleusercontent.com"
                buttonText="Login with Google"
                onSuccess={this.responseGoogle}
                onFailure={this.responseGoogle}
                cookiePolicy={'single_host_origin'}
                isSignedIn={true}
            />
            <img src="https://lh3.googleusercontent.com/a/AATXAJzP8OgR99lvWEVv6xc47EdGFigb3DQkDlGu8kbn=s96-c"
            style={{position:'absolute', right:50, top:20, width:50, height:50}}
            ></img>
            </div>
        );       
    }
    /* code in place of placeholder--placeholder above to demonstrate what the webiste is meant to look like
    <div>
        <img src={this.state.imageUrl}></img>
        Name: {this.state.name}
        Email: {this.state.email}
    </div>
    */
    
}



/*old ID: 737380987300-0msm5uo874jcl8db0uhttrmgq583cgek.apps.googleusercontent.com
*new ID: 320550436518-50uvolo5c2pl6p2clsr6ddn9f6aioc3n.apps.googleusercontent.com
*document.getElementById('googleButton');*/
class GoogleLogoutButton extends React.Component <any, any> {

    logout = ()=> {
        window.sessionStorage.removeItem("access_token");
         window.sessionStorage.removeItem("name");
         this.setState((state:any) => ({
             isLogined: false,
             token: ''
         }),
         );
     }

    render(){
        <script src="https://apis.google.com/platform.js" async defer></script>
        return(
        <div>
            <GoogleLogout
                clientId="320550436518-50uvolo5c2pl6p2clsr6ddn9f6aioc3n.apps.googleusercontent.com"
                buttonText="Logout"
                onLogoutSuccess={this.logout}
            ></GoogleLogout>
        </div>
        );
    }
}


/*  This came from GetIdeas & I don't want to get rid of it just yet
<ul
    style={{position: 'absolute', top: 36, left: 150}}
    >{this.state.likes &&
        this.state.likes.length > 0 &&
            this.state.likes.map( (element: any, index: any) => (
                <><li className = "list"></li><LikedButton className = "delete"
                key={index} id = {element.idea} user = {element.username} list = {this.state.likes[index]} dislike = "Dislike" color3 = "pink" color4 = "white"/>                                    </>    //Button needs a key, maybe the ideas from the likes table
            ))
        }
    </ul>
*/


/*class App is the master class that can be exported to other files
 *Calls GetIdeas
 */
 export class App extends React.Component {

    //Footer style
    footerStyle = {
        position: 'absolute',
        bottom: 0
    }
    

    //connect GetComments & GetIdeas
    render() {
        return (
            <Router>
                <h1>The Buzz</h1>
                <div>
                    <GoogleLoginButton/>
                    <GoogleLogoutButton/>
                    <nav>
                        <Link to="/">All Messages</Link>
                    </nav>
                    <Switch>
                        <Route exact path="/" component={GetIdeas} />
                    </Switch>
                </div>
                
                <div id="footer" /*style={this.footerStyle}*/ >
                        xxxx Team xxxx Phase 2 Spring 2022
                    </div>
            </Router>
        );
        //<Route exact path="/myposts" component={GetComments} />

    }
}