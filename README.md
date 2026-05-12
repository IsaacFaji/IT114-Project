Java Multi-Client Chat Application
==================================

Description
------------
This project is a Java socket-based chat application that supports multiple clients, 
global messaging, private messaging (DMs), persistent chat history, and a Swing GUI client.

Files
-----
ChatServer.java
    Starts the server and manages users/messages.

ClientHandler.java
    Handles one connected client in its own thread.

ChatClient.java
    Chat client.

global_history.txt
    Stores the newest 50 global messages.

dm_history.txt
    Stores direct message history.


Compile
-------
Open a terminal in the project folder and run:

javac *.java


Run Server
----------
java ChatServer


Run Client
----------
java ChatClient


Commands
--------
Global message:
hello everyone (send any message)

Private message:
/msg username message

Quit:
/quit


Features
--------
- Multi-client support using threads
- Live and Unique list of Users
- Global and private messaging
- Persistent chat history
- Swing GUI
- Error handling for disconnects
- Persistent chat history
- Swing GUI
- Error handling for disconnects
