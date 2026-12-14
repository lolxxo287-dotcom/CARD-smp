# CARDsmp

A Paper plugin that adds collectible "cards" to your SMP.

## Cards
| Card  | Effect |
|-------|--------|
| Totem | Right-click to remove the helmets of nearby players (configurable radius). Card is consumed. |

## Commands
`/card give <card> [player]` (permission `cardsmp.give`, default: op)

## Building the .jar with GitHub
1. Create a GitHub repo and push this project.
2. Go to the **Actions** tab, the "Build CARDsmp" workflow runs automatically on every push.
3. Open the finished run and download the **CARDsmp** artifact (the .jar is inside).
4. Optional: push a tag like `v1.0.0` and the jar is attached to a GitHub Release.

Put the jar in your server's `plugins/` folder (Paper 1.21+, Java 21).

## Building locally
`mvn package` -> `target/CARDsmp-1.0.0.jar`

## Adding more cards
Add an id to `CARD_IDS` in `CardManager`, give it a name in `createCard`, and handle it in `CardListener`.
