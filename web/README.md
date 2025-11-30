# Web Front-End

Using React and TypeScript to Create a Web Application

From the web page there is a create button that allows a new idea to be added.
The Like functionality:
clicking the like button will turn the button green for a moment to indicate
that it was pressed. When a post is liked, a corresponding dislike button will
be added. Clicking the dislike button will remove the like from the database
table and have the dislike button disappear as well.

### How to deploy

#### From the web directory run "sh deploy.sh", this will:

    1. Compile the React front-end
    2. Place it in the backend resources folder
    3. Redeploy the Heroku backend
