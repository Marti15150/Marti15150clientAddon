# Marti15150 Launcher

Fabric client mod for the Marti15150 client.

## Features

- **Account linking** – original LinkScreen that appears when not linked
- **Local custom skin** – loads `marti15150-client/skins/skin.png` + `skin.json`
- **Custom Christmas panorama** – built-in title screen background (`panorama_0` … `panorama_5`)
- **Simplified Title Screen** – only 4 buttons (Singleplayer, Multiplayer, Options, Quit)
- **Custom logo** – the white house + figure logo drawn on the title screen

- **New main menu and pause menu** – the **S** button switches between the new and the old menus

## How it works

### Panorama
The 6 panorama images are embedded in the mod:

```
assets/minecraft/textures/gui/title/background/panorama_0.png
...
panorama_5.png
```

Minecraft automatically uses them for the rotating title background.

### Title Screen
A mixin on `TitleScreen` removes the default widgets and re-adds only:

- Singleplayer
- Multiplayer
- Options
- Quit

The custom logo (`marti_logo.png`) is drawn on top every frame.

### Linking & Skin
Unchanged from the original mod.

## Building

```bash
./gradlew build
```

The output jar will be in `build/libs/`.

## License

All Rights Reserved. See `LICENSE`.
