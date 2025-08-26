# WTC ROBOT WORLDS
## PROJECT MEMBERS
```
 - Themba Xaba - thxaba022@student.wethinkcode.co.za
 - Climentine Kubheka - clkubhe022@student.wethinkcode.co.za
 - Avhashoni Makana - avmakan022@student.wethinkcode.co.za
 - Lehlogonolo Mawasha - lemawas022@student.wethinkcode.co.za
```
### PROJECT DESCRIPTION
> **Robot Worlds** is a program that allows multiple pc's to connect on one server and challenge each other with their own robots.
- My team was given an existing codebase of Robot Worlds and was tasked to create a command line based program which has the *Server* side and the *Client* side , the server is the online host whereby multiple clients can connect to, these clients that are connecting will be the  actual robots themselves.
- The client will have a range of options of the command they can use such as forward, back, turn<direction>, state, fire, look etc.
- The Robot has a gun which has limited bullets, it has shields that if they're depleted the robot dies and the client is kicked out of the server.
- The server side has a configurable world where the clients will be and the world also has obstacles.



## TECHNOLOGY USED


### For testing

>> Junit version 5.6.3
>> Junit platform launcher version 1.6.3
>> Junit jupiter params version 5.7.0
>> mockito junit jupiter version 3.6.28

### communication protocol

>> json version 20220320
>> jackson

---
## Application installations
#### Programming Languages
> install Java 17
#### Database
> sqlite3 - sqlite-jdbc version 3.42.0.0
#### Build system
> Maven 3
#### To Compile the project
> Run mvn compile
---
### API
> *Json Simple API*
---
### TOOLS
#### Version Control
> *Git*
#### IDE
> *Visual Studio*
> *Text Editor*
> *IntelliJ*
#### Testing
> Java *Unit testing* framework was used to test the program

## PREREQUISITES
### Operating System
> Any Linux distro
- Recommendations
    - Ubuntu
    - Pop_os
    - Linux Mint

## MINIMUM REQUIREMENTS
> Linux distro operating system
> RAM: 4GB
> PROCESSOR:Intel i3 or equivalent of intel i3
> Internet connection
## HOW TO USE THE APPLICATION
#### Step 1
> Clone or download this project to whichever directory of your choosing
#### Step 2
> Open terminal and go the project folder
#### Step 3 (for the server)
> Run the following command(s):
```
java -jar Server.jar

```
> The "*" represents the version and type of relase of the jar file
#### Step 4 (for the clients)
> Run the following commands(s):
```
java -jar Client.jar
```
#### Step 5 (Optional)
> Install postman extension
#### for the server
> Run main within api folder
#### for the client
````
 - Copy the http url from terminal
 - Go to postman and creat a REST API
 - past the url/robot/name and chose the API method
 - Go to the body then raw to create a JSON
 - Add the commands with arguments e.g Launch
````
### Tests that can be run and their purpose
> **Acceptance Test** 
- ***Launch***
  - **validLaunchShouldSucceed:** This test checks if a valid launch request for a robot ("HAL") succeeds. It verifies that the response has a status code of 200 and contains the state of the robot with its initial position.
  -  **invalidLaunchShouldFail:** This test verifies that an invalid launch request fails. It sends a misspelled command ("luanch") for launching the robot and expects a response with a status code of 400 (Bad Request) and a message indicating "Unsupported command".
  -  **noSpaceForAnotherRobot:** checks if the world can accommodate only a certain number of robots. It launches a robot named "HAL" and attempts to launch another robot ("R2D2"), expecting a response with a status code of 409 (Conflict) and a message indicating "No more space in this world".
  -  **robotWithSameName:** This test ensures that attempting to launch two robots with the same name fails. It launches a robot named "HAL" and attempts to launch another robot with the same name, expecting a response with a status code of 409 and a message indicating "Too many of you in this world".
  - **canLaunchAnotherRobot:**  another robot ("R2D2") can be launched successfully after launching the initial robot ("HAL"). It expects both launch requests to have a status code of 200.
  -  **worldWithoutObstaclesIsFull:** This test simulates a world without obstacles and checks if it becomes full after launching a certain number of robots. It launches multiple robots and attempts to launch another one, expecting a response with a status code of 409 and a message indicating "No more space in this world".
  - **launchRobotInWorldWithObstacles:** test the behavior of launching robots in a world with obstacles. It launches multiple robots and attempts to launch another one, expecting a response with a status code of 409 and a message indicating "No more space in this world".
- **Forward test**:

  After setting up the world and launching the robot, the test sends a POST request to a specific endpoint . This request is sent with a JSON payload specifying a command to move
  - It checks that the HTTP status code of the response is 200 (OK).
  - It confirms that the content type of the response is "application/json".
  - It checks the message in the response to ensure that "Hal" is at the north edge of the world.
  - It verifies that the position information returned is [0,0], indicating that "Hal" is at the coordinates [0,0] when moving forward.
- ***Look Test***
  - emptyWorld: it verifies that the robot can successfully look around the world in an empty environment. It ensures that the response from the server is valid, with a status code of 200 (OK) and the correct content type.
  - seeAndObstacle: This test checks if the robot can detect an obstacle in the world. It sets up a world with a 2x2 size and an obstacle at coordinate [0,1]. The test launches the robot and sends a look request, expecting a response with a status code of 200 and an object of type "OBSTACLE" at a distance of 1 step.
  - seeRobotsAndObstacles: This test examines if the robot can detect both robots and obstacles in its vicinity. It launches multiple robots into the world, then asks the first robot to look around. The test expects a response with status code 200 and objects of type "ROBOT" and "OBSTACLE" at a distance of 1 step.
  - ObjectInView: This test verifies that the robot can detect objects within its field of view. It sets up a world with a configurable size and visibility (size 1x1), launches the robot, and sends a look request. The test expects a response with a status code of 200 and objects at a distance of 1 step.
  - RobotInView: Similar to the previous test, this one checks if the robot can detect other robots within its field of view. It launches the robot, sends a look request, and expects a response with a status code of 200 and objects other than robots at a distance of 1 step.
> **HTTP API protocol**
- ***Request Test***
  - **testCreateValidRequest:**  verifies the creation of a valid request by the Request.create method. It checks if the generated JSON string matches the expected format for various scenarios:
    - Creating a request with no arguments.
    - Creating a request with additional arguments.
    - Creating a request with a misspelled command.
  - **testFromJSON:** This test checks if the Request.fromJSON method correctly parses a JSON string into a Request object. It ensures that the parsed request matches the expected request created using the Request.create method.
  -  **testGetRobot:** Verifies if the getRobot method correctly retrieves the robot name from a Request object.
  - **testGetCommand:** Checks if the getCommand method correctly retrieves the command from a Request object.
  - **testGetArguments:** Ensures that the getArguments method correctly retrieves the arguments list from a Request object.
  - **testToString:** Validates if the toString method of the Request class generates the expected JSON string representation of the request object.
- ***Response Test***
  - **testGetResult:** This test verifies that the getResult method correctly retrieves the result type from a Response object. It checks if the result is correctly set to OK or ERROR based on the builder configuration.
  - **testFromJSON:** This test checks if the fromJSON method of the Response class correctly parses a JSON string into a Response object. It ensures that the parsed result type and data match the expected values.
  - **testGetData:** Verifies that the getData method correctly retrieves the data map from a Response object. It checks if the data map contains the expected key-value pairs.
  - **testGetState:** Validates if the getState method correctly retrieves the state map from a Response object. It checks if the state map contains the expected key-value pairs, particularly focusing on the position.
## USAGE OF THE PROGRAM (Server)
```
java -jar robotworlds-*-jar-with-dependencies.jar

```

> You can specify the configurations next to the above line by using the flags
> Available flags:
- *-s* or *--size* specify the size of the world
- *-o* or *--obstacle* specify the obstacle where you want to place x,y where x and y are numbers
- *-m* or *--mine* specify the mine where you want to place x,y where x and y are numbers
- *-p* or *--pts* specify the pit where you want to place x,y where x and y are numbers
- *-v* or *--visibility* maximum distance a robot can look
- *d* or *--database* database to save worlds
- *-m* or *--mine* bottom left coordinate a mine
- *-pts* or *--pits* bottom left coordinate a pit

### Commands to Use
> *dump* - displays a representation of the world’s state showing robots, obstacles, pits and anything else in the world that you programmed.
> *robots* - lists all robots in the world including the robot’s name and state
> *quit* - disconnects all robots and ends the world.
> *save* - to save the current world's configuration
> *restore* - restore the world's configuration save on the database

## USAGE OF THE PROGRAM (Client)
> To be part of the world you have to connect the up and running server whether locally or via internet connection, launch your robot
> Types of available robots
- Shooter - which has a gun and shields, depending on the server configuration
- Civilian - which is a normal robot with no gun and no protection, dies instantly
- Miner - carries mines and plants them, other robots when they step on it they lose life

> The world is surrounded by the obstacles, pits, mines and other robots
- pits - If a robot enters a bottomless pit, it dies.
- obstacles - block the path of robots.
- mines - objects if you step on them you lose some of your protection

> This is a survival of the fittest program and in order to survive you can use the following commands:
- *launch type_robot shots shields* - launch your robot into the world and specify the type of robot and also how many shots and shiesl you want to have
- *forward nr* - your robot moves nr steps towards the direction it is facing
- *back nr* - - your robot moves nr steps towards the opposite direction it is facing
- *left* or *right* - change the direction
- *quit* - leave the robotworlds
- *look* - The robot can look around for the maximum distance specified by the world. Use the command look to look around in all four directions

## ACKNOLEDGEMENT LINKS
- [Java Socket Programming](https://youtu.be/gLfuZrrfKes)
- [Stack Over Flow](https://stackoverflow.com/)
- [W3SCHOOLS](https://www.w3schools.com/)
