# CustomDaily

**CustomDaily** is a Minecraft (PaperMC) plugin introducing a daily reward system alongside milestone bonuses for maintaining consecutive login streaks (*strike*). It combines a multi-screen GUI menu with persistent database storage, custom item support, Vault economy integration, and a built-in PlaceholderAPI expansion.

## Features

* **Daily Rewards Cycle:** Day-by-day reward claiming with distinct visual states for claimed, currently available, and locked days.
* **Streak System (Strike):** Milestone bonuses awarded for claiming daily rewards consecutively without missing a day.
* **Three Interactive GUI Screens:** Dedicated menus for main daily rewards, streak milestones (*Strike Menu*), and milestone reward previews (*Strike Preview*), fully protected against taking items out.
* **Flexible Menu Layouts:** Full control over slot positions, decorative border fillers, pagination arrows, and navigation buttons.
* **Custom Items Support:** In-game saving and distribution of custom items (preserving custom names, lore, and item properties) alongside standard vanilla items, Vault money, and console commands.
* **Reward Reminders:** Players with an unclaimed reward are notified on join and when a new reward day begins (`new-day-hour`). Both messages are configurable and can be disabled.
* **Configurable Sound Effects:** Customizable sounds with volume and pitch control for opening menus, clicking buttons, and claiming rewards.
* **Cached Storage & Background Auto-Save:** In-memory player data caching paired with persistent database storage and a periodic background save task (*SaveTask*).
* **PlaceholderAPI Integration:** Built-in expansion exposing player stats (current streak, claimed days, last claim date, and reward availability) for scoreboards, tablists, and chat.
* **Modern Text Formatting:** Centralized text parser supporting both legacy color codes (`&`/`§`) and Adventure MiniMessage tags (gradients, hex colors, custom resource pack fonts) across chat messages, GUI titles, item names, and lore.
* **Player & Admin Commands:** Easy menu access for players plus administrative subcommands for reloading configuration, managing custom items, and modifying player progress.

## Requirements

| | |
|---|---|
| Server | Paper (or a Paper fork) **1.21 – 26.3**, one jar for all versions |
| Java | 21 on 1.21.x servers, 25 on 26.x servers |
| Optional | Vault + an economy plugin (for `money:` rewards), PlaceholderAPI |

## Building

Requires JDK 25 (the 26.x Paper API is compiled for Java 25). The plugin itself is compiled to Java 21 bytecode.

```
mvn package
```

The jar lands in `target/`. It is built against the newest stable Paper API (`paper.version` in `pom.xml`). To make sure no API newer than 1.21 was used, compile against the oldest supported version:

```
mvn compile -Dpaper.version=1.21-R0.1-SNAPSHOT
```

## Commands

Aliases: `/kalendarz`, `/nagrody`, `/daily`.

| Command | Description | Permission |
|---|---|---|
| `/customdaily` | Opens the daily rewards menu | `customdaily.use` |
| `/customdaily reload` | Reloads all config files and closes open menus | `customdaily.admin` |
| `/customdaily reset <player>` | Resets a player's day, strike and last claim | `customdaily.admin` |
| `/customdaily setday\|addday\|removeday <player> <amount>` | Changes a player's current day | `customdaily.admin` |
| `/customdaily setstrike\|addstrike\|removestrike <player> <amount>` | Changes a player's strike | `customdaily.admin` |
| `/customdaily item save <id>` | Saves the item in your hand to `items.yml` | `customdaily.admin` |
| `/customdaily item get <id>` | Gives you a saved item | `customdaily.admin` |

## Permissions

| Permission | Default | Grants |
|---|---|---|
| `customdaily.use` | everyone | Opening the menu with `/customdaily` |
| `customdaily.claim` | everyone | Claiming daily rewards (without it, days are shown as locked) |
| `customdaily.strike` | everyone | The strike button, strike menu and strike bonus rewards |
| `customdaily.admin` | op | All admin subcommands; includes the three permissions above |

## Placeholders

Requires PlaceholderAPI.

| Placeholder | Value |
|---|---|
| `%customdaily_player%` | Player name |
| `%customdaily_strike%` | Current strike |
| `%customdaily_day%` | Next day to claim |
| `%customdaily_lastreward%` | Date of the last claim (`date-format` from `config.yml`) |
| `%customdaily_available%` | Whether a reward can be claimed today (PlaceholderAPI's true/false text) |

## Configuration

Settings are split across dedicated files so you can customize the interface layout independently from reward pools and general plugin options:

| File | Role | Scope of Settings |
|---|---|---|
| **`config.yml`** | Core plugin configuration | Chat prefix, daily reset hour, cycle reset behavior after the final day, date formatting, and all plugin/command messages. |
| **`rewards.yml`** | Reward & streak definitions | Sequential daily rewards, streak (*strike*) milestones, per-day icon overrides, and extra preview items. |
| **`gui.yml`** | Menu layout & appearance | Window titles and row counts, borders and fillers, pagination and navigation buttons, day state icons, sound effects, and reward formatting. |

Without modifying the source code, you can customize:

* Separate materials, display names, glow effects, and multi-line lore for available, claimed, and locked reward days.
* Menu sizes, border fillers, player profile icons, pagination arrows, and buttons for navigating between the main menu, Strike menu, and reward previews.
* Reward bundles combining vanilla items, saved *Custom Items* (`items.yml`), Vault currency, and console commands executed upon claiming.
* Minecraft or custom resource pack sound effects (with volume and pitch) for menu openings, successful claims, and locked slots.
* Daily reset timing, behavior after reaching the end of the reward calendar, `<lastreward>` date formatting, and every chat message, including the join and new-day reward reminders.

---

### `config.yml`

Generated automatically on startup with general plugin settings and customizable messages.

```yaml
prefix: "&6&lCustomDaily &8| "

# Hour (0-23) when a new reward day begins.
new-day-hour: 0

# true - after claiming the last day on the list, the player starts back at day 1 the next day.
# false - after claiming the last day, no more daily rewards can be claimed.
reset-after-last-day: true

# Date format used for the <lastreward> placeholder.
date-format: "dd.MM.yyyy"

# Value of <lastreward> when the player has not claimed any rewards yet.
never-claimed: "never"

messages:
  only-player: "<prefix>&cOnly players can use this command."
  no-permission: "<prefix>&cYou do not have permission."
  data-loading: "<prefix>&cYour data is still loading, please try again in a moment."
  not-available: "<prefix>&cYou cannot claim this reward right now."
  claimed: "<prefix>&aClaimed reward for day &e<day>&a!"
  strike-reward: "<prefix>&6Strike &e<strike>&6! You received bonus rewards."

  # Sent on join when a reward can be claimed. Empty "" = disabled.
  reward-waiting: "<prefix>&aYour daily reward is waiting! Type &e/daily&a to claim it."

  # Sent to online players at new-day-hour when a reward can be claimed. Empty "" = disabled.
  new-day: "<prefix>&aA new day has begun! Your reward is waiting: &e/daily"
  usage: "<prefix>&eCommands:<newline>&7/customdaily reload<newline>&7/customdaily reset [player]<newline>&7/customdaily setday|addday|removeday [player] [amount]<newline>&7/customdaily setstrike|addstrike|removestrike [player] [amount]<newline>&7/customdaily item save|get [id]"
  reloaded: "<prefix>&aConfiguration reloaded."
  reload-failed: "<prefix>&cFailed to reload configuration, check the console for details. Previous configuration remains active."
  player-not-found: "<prefix>&cPlayer &e<player> &cis not online or their data is still loading."
  wrong-number: "<prefix>&cAmount must be a number of 0 or greater."
  reset: "<prefix>&aReset statistics for player &e<player>&a."
  stats-changed: "<prefix>&aPlayer &e<player>&a: day &e<day>&a, strike &e<strike>&a."
  item:
    wrong-id: "<prefix>&cID may only contain letters, numbers, _ and -."
    empty-hand: "<prefix>&cHold an item in your hand first."
    taken-id: "<prefix>&cAn item with ID &e<id> &calready exists."
    saved: "<prefix>&aSaved item &e<id>&a."
    save-failed: "<prefix>&cFailed to save items.yml, check the console for details."
    missing: "<prefix>&cNo item found with ID &e<id>&c."
    given: "<prefix>&aReceived item &e<id>&a."
```

### `rewards.yml`

Defines the sequential daily reward calendar and consecutive login streak milestones.

```yaml
# ============================================================
#  CustomDaily - rewards
# ============================================================
#
# Each reward is written as a single line:
#   item:DIAMOND:1                  - vanilla Minecraft item and amount
#   customItem:WizardSword:3        - item saved via /customdaily item save <id>
#                                     (amount can be omitted to give the originally saved stack size)
#   money:1000                      - currency reward, requires Vault and an economy plugin
#   command:eco give <player> 500   - console command, <player> = player's nickname

# Daily rewards. Each list item represents one day, in sequential order.
# "appearance" (optional) overrides the default day look from gui.yml; only modified fields are needed.
days:
  - rewards:
      - "item:BREAD:16"
      - "money:100"
  - rewards:
      - "item:COOKED_BEEF:16"
      - "money:150"
  - rewards:
      - "item:IRON_INGOT:16"
      - "money:200"
  - rewards:
      - "item:GOLD_INGOT:16"
      - "money:250"
  - rewards:
      - "item:EXPERIENCE_BOTTLE:32"
      - "money:300"
  - rewards:
      - "item:DIAMOND:3"
      - "money:400"
  - rewards:
      - "item:DIAMOND:8"
      - "item:GOLDEN_APPLE:4"
      - "money:1000"
    appearance:
      unavailable:
        material: ENDER_CHEST
        name: "&5Day <day> &8- Grand Reward"
      available:
        material: ENDER_CHEST
        name: "&d&lDay <day> &5- Grand Reward!"

strike:
  # false - disables streaks: hides the button in the menu and stops granting streak rewards
  enabled: true
  # Key is the required streak length (consecutive days) at which the player receives the bonus.
  # Default entry appearance comes from gui.yml (strike-menu.entry) and can be overridden here.
  # "additional" - extra display-only items shown in the preview menu (e.g. to represent a command reward).
  rewards:
    '3':
      material: COAL
      name: "&7&l3-Day Strike"
      rewards:
        - "item:COOKED_BEEF:32"
        - "money:300"
    '5':
      material: IRON_INGOT
      name: "&f&l5-Day Strike"
      rewards:
        - "item:IRON_BLOCK:4"
        - "money:500"
    '7':
      material: GOLD_INGOT
      name: "&e&l7-Day Strike"
      rewards:
        - "item:GOLDEN_APPLE:4"
        - "money:1000"
    '10':
      material: EMERALD
      name: "&a&l10-Day Strike"
      rewards:
        - "item:EMERALD:16"
        - "money:1500"
    '14':
      material: DIAMOND
      name: "&b&l14-Day Strike"
      rewards:
        - "item:DIAMOND:16"
        - "money:2500"
    '21':
      material: NETHERITE_SCRAP
      name: "&c&l21-Day Strike"
      rewards:
        - "item:NETHERITE_SCRAP:4"
        - "money:5000"
    '30':
      material: NETHER_STAR
      name: "&d&l30-Day Strike"
      lore:
        - "&7Rewards:"
        - "<rewards>"
        - "&8 • &dServer-wide announcement"
        - ""
        - "&e» Click to preview"
      rewards:
        - "item:NETHERITE_INGOT:1"
        - "money:10000"
        - "command:say <player> maintained a 30-day strike!"
      additional:
        - material: BELL
          amount: 1
          name: "&dServer-wide Announcement"
          lore:
            - "&7The entire server will see your streak."
```

### `gui.yml`

Controls the visual layout, items, placeholders, and sounds across all three plugin menus.

```yaml
# ============================================================
#  CustomDaily - menu appearance
# ============================================================
#
# Colors: legacy & or § codes (e.g. &a, &l) and MiniMessage tags (e.g. <gradient:gold:yellow>text</gradient>, <#ff8800>).
#
# Special characters work everywhere, including titles: ★ ❤ ✔ » etc.
# Resource pack characters (e.g. custom menu backgrounds) must be placed in double quotes: "".
# Custom fonts can be enabled with <font:your_server:name>...</font>.
#
# Placeholders available in titles, names, lore, and amounts:
#   <player>     - player's nickname
#   <strike>     - player's current streak (consecutive days claimed)
#   <day>        - current reward day to claim (on day items: that specific day's number)
#   <lastreward> - date of the last claimed reward
#   <required>   - streak length required for the milestone (strike menu and preview)
#   <rewards>    - formatted list of rewards, place it on its own lore line
#
# Menu item properties:
#   material   - Minecraft material, PHEAD = player's head
#   amount     - number or placeholder, e.g. "<day>"
#   name       - item display name
#   lore       - list of lore lines
#   glow       - true = enchantment glow without visible enchantments
#   row        - menu row, 1 = top row
#   slot       - column in the row, from 0 (left) to 8 (right)
#   sound      - click sound (on day items: state sound; "available" plays upon successful claim)
#
# Sound properties (item "sound" or menu "open-sound"):
#   name       - Minecraft sound (e.g. ui.button.click) or resource pack sound (e.g. your_server:click),
#                full list: https://minecraft.wiki/w/Sounds.json, empty "" = silent
#   volume     - 1.0 = normal volume
#   pitch      - from 0.5 (low) to 2.0 (high)
# The open sound plays when opening the menu, not when flipping pages.
#
# Rewards fill available slots sequentially. When they exceed one page, a next-page button appears.
# Page buttons only occupy their slot when needed. If there is no previous or next page,
# that slot is used for rewards (unless it is part of the border).

main-menu:
  title: "&8Daily Rewards"
  rows: 3
  open-sound: {name: block.chest.open, volume: 0.5, pitch: 1.2}
  # true - rewards are placed only in the center, edges are filled with the filler item (requires 3+ rows)
  border: true
  # Empty slots filler. material: AIR leaves slots empty.
  filler:
    material: BLACK_STAINED_GLASS_PANE
    name: " "
  previous-page:
    row: 3
    slot: 0
    material: ARROW
    name: "&e« Previous Page"
    sound: {name: ui.button.click, volume: 0.5, pitch: 1.0}
  next-page:
    row: 3
    slot: 8
    material: ARROW
    name: "&eNext Page »"
    sound: {name: ui.button.click, volume: 0.5, pitch: 1.0}
  player-icon:
    enabled: true
    row: 1
    slot: 4
    material: PHEAD
    name: "&e&l<player>"
    sound: {name: entity.experience_orb.pickup, volume: 0.5, pitch: 1.5}
    lore:
      - "&7Strike: &6<strike>"
      - "&7Day: &f<day>"
      - "&7Last claimed: &f<lastreward>"
  # Visible only when strike rewards are enabled in rewards.yml
  strike-button:
    row: 3
    slot: 4
    material: BLAZE_POWDER
    name: "&6&lStrike Rewards"
    glow: true
    lore:
      - "&7Your strike: &6<strike>"
      - ""
      - "&7Claim rewards day after day"
      - "&7to earn extra milestone bonuses."
      - ""
      - "&e» Click to view"
  # Default appearance of days in all three states. Any day in rewards.yml can override this.
  days:
    unavailable:
      material: GRAY_DYE
      amount: "<day>"
      name: "&7Day <day>"
      sound: {name: block.note_block.bass, volume: 1.0, pitch: 0.5}
      lore:
        - "&7Rewards:"
        - "<rewards>"
        - ""
        - "&cNot available yet"
    available:
      material: CHEST
      amount: "<day>"
      name: "&a&lDay <day>"
      glow: true
      sound: {name: entity.player.levelup, volume: 0.7, pitch: 1.2}
      lore:
        - "&7Rewards:"
        - "<rewards>"
        - ""
        - "&a» Click to claim!"
    claimed:
      material: LIME_DYE
      amount: "<day>"
      name: "&2Day <day>"
      sound: {name: entity.villager.no, volume: 0.6, pitch: 1.0}
      lore:
        - "&7Rewards:"
        - "<rewards>"
        - ""
        - "&2✔ Claimed"

strike-menu:
  title: "&8Strike Rewards"
  rows: 3
  open-sound: {name: item.book.page_turn, volume: 1.0, pitch: 1.0}
  border: true
  filler:
    material: BLACK_STAINED_GLASS_PANE
    name: " "
  previous-page:
    row: 3
    slot: 0
    material: ARROW
    name: "&e« Previous Page"
    sound: {name: ui.button.click, volume: 0.5, pitch: 1.0}
  next-page:
    row: 3
    slot: 8
    material: ARROW
    name: "&eNext Page »"
    sound: {name: ui.button.click, volume: 0.5, pitch: 1.0}
  back:
    row: 3
    slot: 4
    material: DARK_OAK_DOOR
    name: "&cBack"
  # Shared appearance for streak milestones from rewards.yml. Each milestone can override this.
  entry:
    material: PAPER
    name: "&6<required>-Day Strike"
    lore:
      - "&7Rewards:"
      - "<rewards>"
      - ""
      - "&e» Click to preview"

preview-menu:
  title: "&8<required>-Day Strike - Preview"
  rows: 3
  open-sound: {name: item.book.page_turn, volume: 1.0, pitch: 1.3}
  border: true
  filler:
    material: BLACK_STAINED_GLASS_PANE
    name: " "
  previous-page:
    row: 3
    slot: 0
    material: ARROW
    name: "&e« Previous Page"
    sound: {name: ui.button.click, volume: 0.5, pitch: 1.0}
  next-page:
    row: 3
    slot: 8
    material: ARROW
    name: "&eNext Page »"
    sound: {name: ui.button.click, volume: 0.5, pitch: 1.0}
  back:
    row: 3
    slot: 4
    material: DARK_OAK_DOOR
    name: "&cBack"

# How rewards are formatted inside the <rewards> placeholder.
#   <amount> - item count or money amount, <name> - item name, <command> - command
#   Empty string "" hides that reward type from the list.
reward-display:
  item: "&8 • &f<amount>x &7<name>"
  customItem: "&8 • &f<amount>x <name>"
  money: "&8 • &6$<amount>"
  command: ""

# How money rewards appear inside the strike preview menu. <amount> - money amount.
money-preview:
  material: GOLD_INGOT
  name: "&6&l$<amount>"
  lore:
    - "&7Added directly to your balance"
```
