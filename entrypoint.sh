#!/bin/sh

# Re-compile the server so that we can run a fresh copy
make package-server

# Run the compiled server code and check for arguments
java -jar Server.jar "$@"