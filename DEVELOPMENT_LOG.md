- To anyone looking at the source code, this is just a test for myself.


12/22/2026 - (pre planning day):
1. CURRENT FUNCTIONALITY:
-Chest consolidation button can sucessfully stack items
-button shows on chest style screens, including barrels and ender chests
-scans chests and barrels in a 25 block radius by default
-items with different names or enchantments are grouped separately
-/stackrefinery config radius changes the radius (operators only, 1-64)


2. KNOWN PROBLEMS:
-button in very annoying area
-item moving looks weird and not smooth, very unprofessional
-no easy config

Found by reading code (all 8 in game tests behaved as predicted):
-items can drop on the ground if the destination chest does not have enough room
-items waiting in the queue can be lost if the world is closed or the server stops
-button can be pressed again while items are still flying
-modded items with the same ID name from different mods get grouped together
-pressing the button can generate and pull loot from unopened structure chests
-radius setting resets when the game restarts
-chest scan runs every 2 seconds for every player, even when not used


3. PLANNED IMRPROVEMENTS:
Ranked:
1. (correctness) make item moving safe so nothing drops or gets lost, do this first
2. (correctness) fix item grouping, loot chests and repeat pressing
3. (usability) move button location to inside the chest
4. (visual) have item movement be more smooth
5. (config) have custom config class for it, saved to a file, with a config button in the mods menu


4. COMPLETED CHANGES:
Item safety:
-fixed items dropping when the destination chest is full, only what fits gets moved
-fixed items being lost when the world closes mid transfer, items now move straight from chest to chest and the flying item is visual only
-fixed unopened structure chests generating loot, they are now skipped

Correctness:
-fixed modded items with the same ID name being grouped together
-fixed the button being usable again while a transfer is still animating

Performance and usability:
-removed the scan that ran every 2 seconds, chests are only scanned when the button is pressed
-moved the button to the top right inside the chest screen
-replaced the floating movement with a faster, smooth arc
-fixed the white outline staying on the button after clicking
-made about 1.5x as many flying items appear during the animation

Locked chests:
-chests and barrels named keep, lock, locked, freeze, froze, frozen, protect or protected (any capitals) are skipped, including both halves of a double chest (not tested yet)

Configuration:
-fixed radius resetting after restart, settings are now saved to a file
-added a config screen in the mods menu (radius, barrels, animations, speed, show button)

Testing:
-first version of the fixes runs in game
-outline fix and extra flying items are not tested yet
-full chest, quit mid move and loot chest retests still need results

12/23/2026 - (blank day):
1. CURRENT FUNCTIONALITY:



2. KNOWN PROBLEMS:


3. PLANNED IMRPROVEMENTS:



4. COMPLETED CHANGES:


12/24/2026 - (blank day):
1. CURRENT FUNCTIONALITY:



2. KNOWN PROBLEMS:


3. PLANNED IMRPROVEMENTS:



4. COMPLETED CHANGES:


12/25/2026 - (blank day):
1. CURRENT FUNCTIONALITY:



2. KNOWN PROBLEMS:


3. PLANNED IMRPROVEMENTS:



4. COMPLETED CHANGES:


12/26/2026 - (blank day):
1. CURRENT FUNCTIONALITY:



2. KNOWN PROBLEMS:


3. PLANNED IMRPROVEMENTS:



4. COMPLETED CHANGES:


12/27/2026 - (blank day):
1. CURRENT FUNCTIONALITY:



2. KNOWN PROBLEMS:


3. PLANNED IMRPROVEMENTS:



4. COMPLETED CHANGES:


12/28/2026 - (blank day):
1. CURRENT FUNCTIONALITY:



2. KNOWN PROBLEMS:


3. PLANNED IMRPROVEMENTS:



4. COMPLETED CHANGES:



