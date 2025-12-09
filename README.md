# Sky Wars Plugin

A full-featured Sky Wars minigame plugin for Minecraft Spigot servers.

## Features

- **Multiple maps** - Support for multiple Sky Wars maps
- **Chest loot system** - Random loot generation in chests (armor, weapons, food, blocks, utilities)
- **World restoration** - Automatic world reset after each game using template worlds
- **Sign-based joining** - Click signs to join games
- **GUI management** - Admin GUI for creating games and joining games
- **Game states** - Awaiting, Active, Restoring
- **Admin setup system** - Interactive setup with special tools (StormBreaker, Magic Hoe, Destructor3000)
- **Player spawn locations** - Configurable spawn points for each map
- **Chest locations** - Set chest positions that get filled with random loot
- **Minimum players** - Games require at least 2 players to start
- **Countdown system** - 5-second countdown before game starts
- **Victory system** - Last player standing wins
- **Death system** - Death messages with killer information and title notifications
- **Void protection** - Proper handling of void deaths
- **Leave system** - Leave item in inventory to exit games
- **Movement restriction** - Players cannot move during waiting phase
- **Chest protection** - Chests cannot be opened during waiting phase
- **World time control** - Game worlds set to day time (time 0)
- **Dynamic world loading** - Automatically loads all worlds on plugin enable

## Commands

### Player Commands

- `/sw join <map_name>` - Join a specific map
- `/sw join random` - Join a random available game
- `/sw` - Show admin GUI (if you have permission)
- `/getswgames` - Open GUI to browse and join games
- `/l` - Leave your current game

**Note:** Players can also join by right-clicking on Sky Wars signs

### Admin Commands

- `/sw` - Open Sky Wars Manager GUI
  - **Create a new game** (Diamond) - Start the game creation process
  - **Destructor3000** (Wooden Axe) - Tool to delete games (break signs with this tool)
- `/getswgames` - Open GUI to view all available games
- `/l` - Leave current game

**Permissions:**
- `skywarsms.sw` - Access to Sky Wars Manager GUI
- `skywarsms.getswgames` - Access to game browser GUI
- `skywarsms.l` - Leave games
- `skywarsms.breakgamesign` - Break game join signs (requires Destructor3000 tool)

## Complete Arena Setup Guide

### Step 1: Open Sky Wars Manager

1. Run: `/sw`
2. Click on the **Diamond** item ("Create a new game")
3. Select the world you want to use as a template from the GUI

### Step 2: Set Player Spawn Locations

After selecting a world, you'll be teleported to the cloned game world (`<world_name>_sw`).

1. You'll receive a **StormBreaker** (Iron Axe) and a **Red Dye** ("Next")
2. Use the **StormBreaker** to break blocks where you want player spawn locations
   - Each broken block becomes a spawn point
   - The number of spawn locations determines the max players for the game
   - Set spawn locations for all players (e.g., 8 spawns = 8 max players)
3. When finished, right-click the **Red Dye** ("Next") in your inventory

**Tips:**
- Place spawns on safe platforms (no fall damage)
- Ensure equal spacing between spawns
- Make sure spawns are far enough apart to prevent immediate PvP
- Each spawn location should be on its own island/platform

### Step 3: Set Chest Locations

After clicking "Next", you'll receive a **Magic Hoe** and a **Green Dye** ("Done").

1. Use the **Magic Hoe** to break **chest blocks** where you want loot chests
   - Only chest blocks can be set as chest locations
   - Chests will be filled with random loot when the game starts
   - Set multiple chests around the map
2. When finished, right-click the **Green Dye** ("Done") in your inventory

**Tips:**
- Place chests on islands/platforms
- Distribute chests evenly across the map
- Place chests at center islands for mid-game loot
- Make sure chests are accessible but not too easy to reach

### Step 4: Set Join Sign

After clicking "Done", you'll be teleported back to the main world spawn.

1. Find or place a sign where you want players to join the game
2. Right-click the sign
3. The sign will be automatically formatted with:
   - Line 1: "SkyWars" (Aqua, Bold)
   - Line 2: Map name (Gold)
   - Line 3: "Awaiting" (Red)
   - Line 4: "[JOIN]" (Aqua, Bold)
4. Setup is complete! The game is now ready to use.

**Note:** The sign location is saved and players can right-click it to join the game.

## Gameplay

### How to Play

1. **Join a Game:**
   - Right-click a Sky Wars sign
   - Or use `/sw join <map_name>` to join a specific map
   - Or use `/sw join random` to join a random game
   - Or use `/getswgames` to browse games in a GUI

2. **Wait for Players:**
   - Game requires at least 2 players to start
   - Players cannot move during the waiting phase
   - Players cannot open chests during the waiting phase
   - You'll see join messages showing player count: `[X/max_players]`

3. **Game Start:**
   - When 2+ players join, a 5-second countdown begins
   - Players see: "Game starting in 5 seconds..."
   - After countdown, game starts with title: "Game Has Started" / "Good Luck!"
   - World time is set to day (time 0)
   - Chests are filled with random loot
   - Players can now move and fight

4. **Objective:**
   - Be the last player standing
   - Eliminate all other players
   - Use loot from chests strategically
   - Build bridges between islands
   - Fight other players

5. **Death and Elimination:**
   - When you die, you see a death title:
     - "You Died!" title
     - Shows cause (killer name or "Fell into the void")
   - Elimination message is broadcast to all players
   - Death sound plays (Wither death sound)
   - You are immediately removed from the game
   - Teleported back to main world spawn

6. **Winning:**
   - Last player standing wins
   - Winner sees title: "You Won!" / "You were the last one standing"
   - Game ends and world restoration begins
   - All players are teleported back to main world

### Chest Loot System

Chests are filled with random loot when the game starts. The loot system uses a pattern:

- **Every 3rd chest** (1st, 4th, 7th, etc.):
  - 2 random armor items (Iron Helmet, Iron Chestplate, Iron Leggings, Iron Boots)
  - 1 random weapon (Iron Sword, Diamond Sword, Stone Sword)
  - 2 random bow items (Bow, Arrows x16)
  - 1 random misc item (Planks, Logs, Stone, TNT, Water Bucket, Lava Bucket)

- **Every 3rd chest + 1** (2nd, 5th, 8th, etc.):
  - 2 random food items (Cooked Beef x4, Golden Apple, Bread x3)
  - 1 random misc item

- **Every 3rd chest + 2** (3rd, 6th, 9th, etc.):
  - 1 random weapon
  - 1 random misc item

**Loot Categories:**
- **Armor:** Iron Helmet, Iron Chestplate, Iron Leggings, Iron Boots
- **Weapons:** Iron Sword, Diamond Sword, Stone Sword
- **Ranged:** Bow, Arrows (16)
- **Food:** Cooked Beef (4), Golden Apple, Bread (3)
- **Blocks:** Oak Planks (32), Oak Logs (16), Stone (16)
- **Utilities:** TNT (2), Water Bucket, Lava Bucket

### Game States

- **Awaiting** - Waiting for players to join
- **Active** - Game is in progress
- **Restoring** - World is being restored after game ends

### Leave System

- Players receive a **Red Dye** ("Leave") in slot 8 of their inventory
- Right-click the Leave item to exit the game
- If a player leaves during countdown, the countdown is cancelled if less than 2 players remain
- Leaving during an active game doesn't affect other players

## Permissions

- `skywarsms.sw` - Access to Sky Wars Manager GUI (default: op)
- `skywarsms.getswgames` - Access to game browser GUI (default: op)
- `skywarsms.l` - Leave games (default: op)
- `skywarsms.breakgamesign` - Break game join signs with Destructor3000 (default: op)

## Dependencies

- **Spigot/Paper** 1.21+

## Tips for Map Creation

### Map Design

1. **Island Spacing:**
   - Place spawn islands far enough apart to prevent immediate rushing
   - Ensure equal distance between all spawn islands for fairness
   - Create a center island for mid-game combat

2. **Spawn Placement:**
   - Put spawns on safe platforms (no fall damage)
   - Make sure spawns are on separate islands
   - Ensure spawns face a good direction (toward center or other islands)

3. **Chest Placement:**
   - Place chests on spawn islands for starting loot
   - Put chests on center island for mid-game loot
   - Distribute chests evenly across the map
   - Make chests accessible but require some effort to reach

4. **World Template:**
   - Create your map in a separate world first
   - Build all islands, structures, and place chests
   - Test the map before setting it up as a game
   - The template world will be cloned for each game instance

### Game Balance

- Ensure all spawn islands are equally sized
- Make sure all players have equal access to resources
- Balance the distance to center island
- Test chest loot distribution

### World Template

- The template world is automatically created when you select it during setup
- Template world name: `<original_world_name>` (the world you selected)
- Game world name: `<original_world_name>_sw` (cloned for each game)
- Make sure your template world is in its "clean" state before setup
- All blocks, chests, and structures should be placed in the template

## Troubleshooting

### Game not found
- Make sure you created the game using `/sw` setup process
- Check that the sign exists and is properly formatted
- Verify game exists by using `/getswgames` GUI

### Can't join game
- Check if game is full (see player count in messages)
- Make sure game is in "Awaiting" state (not "Active" or "Restoring")
- Verify you have permission to join
- Check that the sign location is correct

### Game not starting
- Game requires at least 2 players to start
- If a player leaves during countdown, it will cancel
- Check server logs for errors
- Verify game world exists and is loaded

### Chests not filling with loot
- Make sure the game has started (wait for countdown)
- Check that chest locations were set correctly during setup
- Verify chests exist at the set locations
- Check server logs for chest filling errors

### World not restoring
- World restoration happens automatically 5 seconds after game ends
- Check that template world exists (`<world_name>`)
- Verify world name matches template name
- Check server logs for restoration errors
- World is deleted and cloned from template after each game
- Restoration happens in background (60 ticks delay)

### Can't break sign
- You need the **Destructor3000** tool (Wooden Axe) to break game signs
- Get it from `/sw` GUI → Click "Destructor3000"
- You also need `skywarsms.breakgamesign` permission
- Signs are protected from normal breaking

### Players can move during waiting
- This shouldn't happen - check server logs
- Verify game state is "Awaiting"
- Check EventManager is properly registered
- Make sure no other plugins are interfering

### Chests can be opened during waiting
- Chests should be locked during "Awaiting" state
- Check server logs for event cancellation errors
- Verify EventManager is handling chest interactions
- Make sure no other plugins are overriding this

## Database

The plugin uses SQLite database located at:
`plugins/skywarsms/skywars.db`

**Tables:**
- `games_sw` - Game configurations
  - `map_name` - Name of the game map
  - `template_name` - Name of the template world
  - `mode` - Game mode (currently "insane")
  - `max_players` - Maximum players (based on spawn locations)
  - `player_spawn_coords` - Serialized spawn locations
  - `join_block_coord` - Sign location for joining
  - `game_status` - Current game state
  - `chest_positions` - Serialized chest locations

## Complete Example Map Setup

Here's a complete step-by-step example:

```
1. /sw
   → Opens Sky Wars Manager GUI

2. Click "Create a new game" (Diamond)
   → Opens world selection GUI

3. Click on "my_skywars_map" world
   → Clones world to "my_skywars_map_sw"
   → Teleports you to cloned world
   → Gives you StormBreaker and Red Dye

4. Break blocks at 8 spawn locations (one per island)
   → Each broken block becomes a spawn point
   → You'll see "Spawn Location set!" messages

5. Right-click Red Dye ("Next")
   → Gives you Magic Hoe and Green Dye
   → Switches to chest location mode

6. Break chest blocks at various locations
   → Set chests on spawn islands and center island
   → You'll see "Chest Location set!" messages

7. Right-click Green Dye ("Done")
   → Teleports you back to main world spawn
   → Prompts you to click a sign

8. Right-click a sign
   → Sign is formatted automatically
   → Game is created and saved to database
   → Setup complete!

9. Players can now join by right-clicking the sign or using /sw join my_skywars_map_sw
```

## Game Flow

1. **Players join** → Wait on spawn islands (cannot move)
2. **2+ players joined** → 5-second countdown starts
3. **Game starts** → "Game Has Started" title, chests filled with loot
4. **Players fight** → Eliminate other players, use loot strategically
5. **Player dies** → Death title, elimination message, removed from game
6. **Last player wins** → Victory title, game ends
7. **World restoration** → World deleted and cloned from template
8. **Game ready** → State changes back to "Awaiting" for next game

## Admin Tools

### StormBreaker (Iron Axe)
- Used to set player spawn locations
- Break blocks where you want players to spawn
- Cannot be dropped

### Magic Hoe (Iron Hoe)
- Used to set chest locations
- Break chest blocks where you want loot chests
- Only works on chest blocks
- Cannot be dropped

### Destructor3000 (Wooden Axe)
- Used to delete games
- Break game join signs with this tool to remove games
- Get it from `/sw` GUI
- Cannot be dropped

### Setup Items (Red/Green Dye)
- **Red Dye ("Next")** - Progress from spawn setup to chest setup
- **Green Dye ("Done")** - Finish chest setup and proceed to sign selection
- **Red Dye ("Leave")** - Leave current game (given to players)
- Cannot be dropped

## Support

For issues or questions:
1. Check server logs for error messages
2. Verify all setup steps were completed
3. Make sure template world exists
4. Check that game world is properly cloned
5. Verify database file exists and is accessible

## Version History

### Version 1.1 (Latest)
- Multiple maps support
- Chest loot system with random item generation
- World restoration system (template-based cloning)
- Sign-based joining system
- GUI management system
- Admin setup tools (StormBreaker, Magic Hoe, Destructor3000)
- Game states (Awaiting, Active, Restoring)
- Minimum player requirement (2 players)
- Countdown system (5 seconds)
- Death system with titles and elimination messages
- Void damage handling
- Leave system with inventory item
- Movement and chest restrictions during waiting phase
- Dynamic world loading on plugin enable
- SQLite database storage
- Join sign auto-formatting
