Administrative Interface
GET/buzzusers { mStatus: "ok", mData: [ { "sub": String, "email": String, "name": String "username": String "pictureURL": String "locale": String "familyName": String "givenName": String "sessionKey": String }, {...}, ... ] }

Connected to the three tables in the database: BuzzUsers, Ideas, Likes, Dislikes, Comments, DMUsers, Messages.

Things Admin Can Do
drop any table
create any table
add an idea
add a user
add messages
add a dmuser
display all ideas
display all users
display all likes
display all comments
display all messages
display all dmusers
delete an idea
delete a user
delete a like
delete a comment
delete a message
delete a dmuser
get specific user
get specific idea
get specific comment
get specific message
get specific dmuser
update user
update idea
update comment
