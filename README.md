Login credentials you can use to log in:

    - username: test1 
    - password: 1234

    - username: test2
    - password: 4321
    
When creating an account, username needs to be a string (varchar(50)) and password should be a 4 digit number. Don't worry, for added security, the password is later stored as a hash in the database ;). Users test1 and test2 are newly created accounts for testing. Usernames are not case sensitive.

When playing our game, there are a few things to note:

Use the app in light mode, otherwise texts will not be as visible due to insufficient contrast with the background.
Also, the app is run in landscape mode! So be sure to turn your device or set the emulator to landscape.

To create this app, we used android version Panda 2. Apart from the standard gradle libraries, no external libraries were used.
