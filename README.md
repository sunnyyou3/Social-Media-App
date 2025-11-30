# How To Use

    1. Compile front-end React into backend resource folder
        - In web folder run "sh deploy.sh"
    2. Deploy backend into a Heroku app
        - Once connected to an app via heroku-cli run "mvn package; mvn heroku:deploy" from the backend directory
    3. Using flutter, run flutter app on an android studio emulator
    4. Run admin-cli for management of database
        - In admin-cli folder run "mvn package" to compile program
        - Follow-up by running "DATABASE_URL=enter_db_url_here mvn exec:java"
            - NOTE: Current db_url:
                -postgres://xxxx

#### Contributors:

Wilmer Alexander, Ana Victoria Smith, Alexis Soulias, Shuaange Yang, Sunny You
