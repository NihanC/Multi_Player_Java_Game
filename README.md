Attention!! To connect to this game, you have to be connect to a KU Leuven network or a VPN. 
This is an adventure game in which player levels up and unlocks other minigames by playing different minigames. You can also send resources to your friends through the bank. The goal of this game is to reach the end minigame and defeat the mob. You can also just enjoy the minigame and don't have to reach a certain goal, there is some relaxing music in the background for you to enjoy :)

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

We used various design patterns in the app, each for different reasons:

1. Singleton — InventoryManager, PlayerState, and SessionManager each expose a static getInstance() with a private constructor, guaranteeing one shared object survives Android's Activity lifecycle so every screen reads and writes the same inventory, XP, and session data.

2. Observer — InventoryManager maintains a list of OnInventoryChangedListener callbacks and PlayerState a list of Listener objects, so when inventory or XP changes, registered screens like HotbarManager and HudView repaint automatically without the data layer knowing they exist.

3. Strategy — every constant in the Items enum overrides the abstract use(Context, UseTarget) method with its own behaviour, so PlayerInventory.useFromHotbar() can call slot.getItem().use(...) without knowing whether the selected item is an axe, a potion, or a spell.

4. Facade — InventoryManager sits in front of both PlayerInventory (in-memory slots) and DataBaseService (network persistence), so Activities call addItem() or removeItem() through one entry point without touching the two subsystems directly.

5. Template Method — DataBaseService callback interfaces (VolleyCallback, PlayerItemsCallback, CurrencyCallback) fix the skeleton of every network call (build URL → queue → parse JSON) while deferring only onSuccess and onFailure to the caller.

6. Command (enum dispatch) — MinigameType stores each minigame's Class<?> and MinigameLauncher.launch() reads it to start the correct Activity, so VillageActivity launches any minigame by name without importing a single minigame class.

7. Null Object / safe default — InventorySlot.isEmpty() and BackpackActivity.safeGet() centralise all null and bounds checks so no caller ever needs to write if (slot != null && slot.getItem() != null && slot.getQuantity() > 0).

8. Interface injection — Items.use() implementations cast the Context to MemorizationPhase, XpBoostable, or ResourceBoostable before applying their effect, so a potion only activates in Activities that declare support for it, with no coupling in either direction.
"# Multi_Player_Java_Game" 
"# Multi_Player_Java_Game" 
