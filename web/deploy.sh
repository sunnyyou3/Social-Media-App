# deploy script for the web front-end

# This file is responsible for preprocessing all TypeScript files and
# copying all necessary files into the web deploy directory.

# Folder in backend we wish to place our front-end
TARGETFOLDER=../backend/src/main/resources
WEBFOLDERNAME=web
FILETOPRESERVE=credentials.json

# Save the credentials file to avoid deletion
cp $TARGETFOLDER/$FILETOPRESERVE .

# Delete the old backend resources folder and create a fresh one(DELETES CREDEENTIALS.JSON FILE)
rm -rf $TARGETFOLDER
mkdir $TARGETFOLDER
mkdir $TARGETFOLDER/$WEBFOLDERNAME

npm run build

# Copy compiled webpack code to backend resources folder
cp -r build/* $TARGETFOLDER/$WEBFOLDERNAME

# Restore Credentials.json file
cp ./credentials.json ../backend/src/main/resources
rm ./credentials.json

# Go to backend directory and redeploy Heroku with new front-end
cd ../backend
mvn package; mvn heroku:deploy