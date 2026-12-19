# Guimancy

Guimancy is a client-side inventory sorting and transfer utility for Minecraft 26.3 with NeoForge 26.3.
It runs on the client and uses ordinary container clicks, so the server does not need Guimancy installed.

## Sorting

The player inventory and supported container screens have separate sorting button columns. Available modes are alphabetical, categorical, durability, stack size, enchantment, and rarity. Each mode also has a configurable keyboard shortcut under **Options → Controls → Guimancy Sorting**.

Sorting direction starts ascending whenever a different target or sorting mode is selected. Repeating the same mode on the same target alternates direction. Changing between player and container sorting resets the next action to ascending.

The hotbar is excluded from sorting by default. Each sorting mode can be hidden independently in the client config. To avoid conflicts with text fields such as the recipe-book search box, prefer function keys or modifier combinations for sorting shortcuts rather than single letters.

## Transfer shortcuts

- **Shift + drag:** transfer items as the cursor passes over slots. Can be disabled in the client config.
- **Shift + double-click:** transfer matching items from the clicked slot's inventory. Can be disabled in the client config.
- **Space + left-click:** deposit the selected player inventory range into supported storage, or withdraw container contents when clicking a container slot. The Space modifier can be rebound in Controls. Furnaces support withdrawal, not deposit.
- **Matching-item buttons:** transfer items that match something already present in the other inventory.
- **F8:** hide or show Guimancy's screen buttons for the current game session. Space + click is also suppressed while the buttons are hidden.

The client config contains separate hotbar options for sorting, deposit/withdraw, Shift+drag, Shift+double-click, and matching-item transfers. It also contains independent toggles for the armor HUD and saturation outline.

## Plugin menu safeguard

The `ignoredContainerTitles` config list accepts title fragments. Any container screen whose title contains one of those fragments (case-insensitive) is ignored by Guimancy's buttons, sorting shortcuts, and transfer gestures. Add titles such as `Shop`, `Kits`, or `Warps` when a server uses chest menus for plugin interfaces.

## Category sorting

Categorical sorting respects item-level overrides, item-tag rules, namespace rules, category priorities, enabled/disabled categories, and custom categories. It retains NeoForge convention tags and also uses vanilla item tags/components and vanilla item registry IDs when classifying on servers without NeoForge convention tags.

## Development

Use JDK 25. Build with:

```powershell
.\gradlew.bat build
```

Run the client development environment with:

```powershell
.\gradlew.bat runClient
```

The project includes JUnit tests for swap planning, category-rule parsing, and the original reset-on-button-change sorting-direction behavior.
