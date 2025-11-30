# Backend

## Diagram of Database tables

| buzzusers                  |
| -------------------------- |
| sub⭐                      |
| email(NOT NULL, UNIQUE)    |
| name(NOT NULL)             |
| username(NOT NULL, UNIQUE) |
| pictureURL(NOT NULL)       |
| locale(NOT NULL)           |
| familyName(NOT NULL)       |
| givenName(NOT NULL)        |
| sessionkey(NOT NULL)       |

| ideas                 |
| --------------------- |
| id⭐                  |
| username              |
| description(NOT NULL) |

| likes      |
| ---------- |
| idea⭐     |
| username⭐ |

| dislikes   |
| ---------- |
| idea⭐     |
| username⭐ |

| comments           |
| ------------------ |
| id ⭐              |
| idea(NOT NULL)     |
| username(NOT NULL) |
| description        |

## Usage of Endpoints

Notes:

- Current Heroku Project name: xxx
- Current Heroku URL: xxxx
- The buzzusers table must be created before ideas because ideas need authors, who must be present in buzzusers.
- The likes table must be created last because likes depend on both an idea and a username

Sample request:

    - GET xxxx/oauth/idTokenFromGoogleOauth2
    - If successful, this will return:
        "mySessionKey"

### These endpoints manage the buzzusers table:

1. **GET** /buzzusers
   - Attempt to retrieve a list of all buzzusers
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: [
                {
                    "username": String,
                    "email": String,
                    "name": String,
                    "pictureUrl": String,
                    "locale": String,
                    "familyName": String,
                    "givenName": String
                },
                {...},
                ...
            ]
        }
   ```
2. **GET** /buzzusers/:username
   - Attempt to retrieve a specific row of buzzusers
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: {
                "username": String,
                "sub": String,
                "email": String,
                "name": String,
                "pictureUrl": String,
                "locale": String,
                "familyName": String,
                "givenName": String,
                "sessionkey": String
            }
        }
   ```
3. **DELETE** /buzzusers/:sub
   - Attempt to delete a specific row of buzzusers
   - NOTE: This will set all ideas of this user to a null author, as well as delete any likes from this user
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```
4. **PUT** /buzzusers
   - Attempt to update a row of buzzusers
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "username": String,
            "email": String,
            "name": String,
            "pictureUrl": String,
            "locale": String,
            "familyName": String,
            "givenName": String
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```

### These endpoints manage the ideas table:

1. **GET** /ideas
   - Attempt to retrieve a list of all ideas
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: [
                {
                    "id": int,
                    "username": String,
                    "description": String
                },
                {...},
                ...
            ]
        }
   ```
2. **GET** /ideas/:id
   - Attempt to retrieve a specific row of ideas
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: {
                "id": int,
                "username": String,
                "description": String
            }
        }
   ```
3. **DELETE** /ideas/:id
   - Attempt to delete a specific row of ideas
   - NOTE: This will automatically delete all likes for this idea
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```
4. **POST** /ideas
   - Attempt to create a new row in ideas
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "description": String
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: int representing the new ID of the idea
        }
   ```
5. **PUT** /ideas/:id
   - Attempt to update a row of ideas
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "description": String
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```

### These endpoints manage the likes table:

1. **GET** /likes
   - Attempt to retrieve a list of all likes
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: [
                {
                    "idea": int,
                    "username": String
                },
                {...},
                ...
            ]
        }
   ```
2. **GET** /likes/:idea
   - Attempt to retrieve a list of all likes for a given idea
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: [
                {
                    "idea": int,
                    "username": String
                },
                {...},
                ...
            ]
        }
   ```
3. **DELETE** /likes
   - Attempt to delete a specific row of likes
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "idea": int
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```
4. **POST** /likes
   - Attempt to create a new row in likes
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "idea": int
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```

### These endpoints manage the dislikes table:

1. **GET** /Dislikes
   - Attempt to retrieve a list of all dislikes
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: [
                {
                    "idea": int,
                    "username": String
                },
                {...},
                ...
            ]
        }
   ```
2. **GET** /Dislikes/:idea
   - Attempt to retrieve a list of all dislikes for a given idea
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: [
                {
                    "idea": int,
                    "username": String
                },
                {...},
                ...
            ]
        }
   ```
3. **DELETE** /Dislikes
   - Attempt to delete a specific row of dislikes
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "idea": int
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```
4. **POST** /Dislikes
   - Attempt to create a new row in dislikes
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "idea": int
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```

### These endpoints manage the comments table:

1. **GET** /comments
   - Attempt to retrieve a list of all comments
   - Expects query parameters:
   ```
    {
        sessionkey: string
        idea?: number OPTIONAL TO GET COMMENTS OF SPECIFIC IDEA
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: [
                {
                    "id": int,
                    "idea": int,
                    "username": String,
                    "description": String
                },
                {...},
                ...
            ]
        }
   ```
2. **GET** /comments/:id
   - Attempt to retrieve a specific comment
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: [
                {
                    "id": int,
                    "idea": int,
                    "username": String,
                    "description": String
                },
                {...},
                ...
            ]
        }
   ```
3. **DELETE** /comments/:id
   - Attempt to delete a specific row of comments
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```
4. **POST** /comments
   - Attempt to create a new row in comments
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "idea": int,
            "description": String
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```
5. **PUT** /comments/:id
   - Attempt to update a row of comments
   - Expects query parameters:
   ```
    {
        sessionkey: string
    }
   ```
   - Expected request JSON body:
   ```json
        {
            "description": String
        }
   ```
   - Response format:
   ```json
        {
            mStatus: "ok",
            mData: true or false based on success
        }
   ```
   
### These endpoints manage the messages table:
1. GET /directmessage 
    - Attempt to retrieve a list of all directmessage that user is in
    - Response format:
```     
     {
         mStatus: "ok",
         mData: [
             {
                 "chatid": int,
                 "sender": String,
                 "message": String,
                 "timeStamp": String
             },
             {...},
             ...
         ]
     }
```    
2. GET /directmessage/:chatid 
    - Attempt to retrieve a list of all directmessage for a given chatid
    - Response format:
```     
     {
         mStatus: "ok",
         mData: [
             {
                 "sender": String
                 "message": String
                 "link": String
             },
             {...},
             ...
         ]
     }
```

3. DELETE /directmessage/:chatid 
    - Attempt to delete a specific row of directmessage - Expected request JSON body:
    - Response format:
```    
     {
         "mStatus": "ok",
         "mData": true or false based on success
     }
```

4. POST /directmessage/:chatid 
    - Attempt to create a new row in directmessage- Expected request JSON body:
```   
     {
         "message": String,
         "filename": String,
         "filetype": String,
         "file": String
     }
```
    - Response format:
    
```     
     {
         mStatus: "ok",
         mData: true or false based on success
     }
```
5. PUT/directmessage/:chatid 
    - Attempt to create a new row in directmessage- Expected request JSON body:
```     
    {
         "chatid": int,	
         "sender": String
         "message": String		← the new message
         "original": String	← the original message
     }
```
    - Response format:
```  {
         mStatus: "ok",
         mData: true or false based on success
     }
```
### These endpoints manage the dmuser table:
1. GET /dmuser  
    - Attempt to retrieve a list of all directmessage that user is in
    - Response format:
```     
    {
         mStatus: "ok",
         mData: [
             {
                 "chatid": int,
                 "username": String
                 "chatname": String
             },
             {...},
             ...
         ]
     }
```
2. GET /dmuser/:chatid 
    - Attempt to retrieve a list of all disdirectmessage for a given chatid
    - Response format:
```    
     {
         mStatus: "ok",
         mData: [
             {
                 "chatid": int,
                 "username": String
                 "chatname": String
             },
             {...},
             ...
         ]
     }
```

3. DELETE /dmuser/:chatid 
    - Attempt to delete a specific row of directmessage - Expected request JSON body:
    - Response format:
```     
     {
         mStatus: "ok",
         mData: true or false based on success
     }
```
4. POST /dmuser 
    - Attempt to create a new row in directmessage
    - Expected request JSON body:
```     
     {
         "chatid": 0,	
         "username": String
         "message": String
     }
```
    - Response format:
```     
     {
         mStatus: "ok",
         mData: true or false based on success
     }
```

5. PUT/dmuser/:chatid 
    - Attempt to create a new row in directmessage
    - Expected request JSON body:
```    
    {
         "chatid": int,	
         "sender": String
         "message": String		← the new message
         "original": String	← the original message
     }
```
    - Response format:
```     
     {
         mStatus: "ok",
         mData: true or false based on success
     }
```
