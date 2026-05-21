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


1. Singleton Files: InventoryManager, PlayerState, and SessionManager.
    - All three uses a static getInstanceMethod() and a private instructor, ensuring there is exactly one inventory, one player state, and one session alive at any moment. SessionManager is also linked to the PlayerState so that each Session is linked to the PlayerState and the user only has to call the PlayerState in classes to also be connected to the SessionManager.



2. Observer (Listener/Callback) Files:  
    - InventoryManager.OnInventoryChangedListener, PlayerState.Listener, HudView InventoryManager maintains a list of OnInventoryChangedListener objects.         
    -	These objects calls notifyChanged() whenever the inventor mutates. HotbarManager registers itself and repaints slots automatically. PlayerState does the same for HudView, which updates XP and level text. 
    -	The benefit is decoupling: MarketActivity calls addItem() and never needs to actively control the HotbarManager or HudView. Actually, marketActivity does not even needs to know that HudView exist.



3. Strategy File: Items.java.
    -	Every enum constant overrides the abstract use(Context, UseTarget) method with its own logic. AXE.use() swings, TIME_POTION.use() extends memorization time, XP_POTION.use() applies a multiplier.
    -	The caller (PlayerInventory.useFromHotbar) is completely unaware of which item is selected — it simply calls slot.getItem().use(...) and the correct behaviour fires. Adding a new item requires no changes to calling code.


4. Facade File: InventoryManager.java 
    -	InventoryManager sits in front of both PlayerInventory (in-memory slots) and DataBaseService (network persistence).
    -	Activities call addItem(), removeItem(), or ensureLoaded() and never touch the two subsystems directly. Stacking logic, DB syncing, and change notification are all hidden behind this single class.



5. Template Method (via anonymous callbacks) File: 
    -	DataBaseService.java Interfaces like VolleyCallback, PlayerItemsCallback, and CurrencyCallback define a fixed skeleton: every network call has an onSuccess path and an onFailure path.
    -	The structure of the call (build URL, queue request, parse JSON) is fixed in DataBaseService; callers only fill in what to do with the result.

6. Command (enum dispatch) Files: 
    -	MinigameLauncher.java, MinigameType.java MinigameType stores the Class<?> of each minigame Activity. 
    -	MinigameLauncher.launch(context, type) reads that class and starts the right Activity, there are also difficulty extras for further scalability of the game. VillageActivity calls launchMinigame(MinigameType.FISHING) without any import of FishingMinigame. 


7. Null Object / safe default Files: 
    -	InventorySlot.java, BackpackActivity.java InventorySlot.isEmpty() and InventorySlot.clear() mean callers never have to write if (slot != null && slot.getItem() != null && slot.getQuantity() > 0) — they just call isEmpty(). BackpackActivity.safeGet() returns null gracefully on out-of-bounds access instead of throwing. This concentrates defensive logic in one place rather than scattering null guards across every Activity.


8. Interface injection (capability checking) Files:
    -	MemorizationPhase.java, XpBoostable.java, ResourceBoostable.java, Items.java, PotionBrewingActivity.java Item use() methods check whether the host Context implements a capability interface before applying their effect. TIME_POTION.use() calls ((MemorizationPhase) context).extendViewingTime(5000) only when the current Activity supports it, otherwise showing a "doesn't work here" toast. This means potions are portable across all minigames without any minigame knowing about the potions — a minigame opts in by implementing the interface.

    

