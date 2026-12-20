<p align="center">
  <img src="assets/logo.png" alt="Aqua Loader Logo" width="220" />
</p>

# Aqua Loader

Lightweight, open-source modloader for Minecraft: Java Edition built in Java.

**Topics:** `minecraft` · `minecraft-modloader` · `modloader` · `java` · `java-21` · `gradle` · `open-source` · `lgpl-2-1`

## Overview

**Aqua Loader** is a minimal modloading layer designed to discover, validate, and initialize mods without redistributing Mojang game files. Development and testing are focused on desktop (PC) workflows using Gradle.

## Status

Early-stage prototype (`0.1.0-alpha`):
- Basic JAR discovery and metadata parsing (`aqua.mod.json`)
- Isolated classloading and entrypoint initialization
- Runtime hooking and bytecode transformation planned (e.g., ASM / Mixin)

## Requirements

- **Java:** JDK 21+
- **Build tool:** Gradle
- **Game:** A legitimate copy of Minecraft: Java Edition (never bundled or redistributed)

## Mod Metadata (`aqua.mod.json`)

Every mod built for **Aqua Loader** must include an `aqua.mod.json` file in the root of its JAR so the loader can discover and initialize it:

```json
{
  "id": "examplemod",
  "name": "Example Mod",
  "version": "1.0.0",
  "description": "A simple mod running on Aqua Loader.",
  "authors": ["YourName"],
  "entrypoint": "com.example.examplemod.ExampleMod"
}
```

## Repository Layout

```text
aqua-loader/
├── assets/
│   └── logo.png
├── LICENSE
└── README.md
```

## Contributing

Contributions, issues, and feature requests are welcome. Please keep pull requests focused and avoid committing copyrighted game binaries or decompiled Minecraft source code.

## Disclaimer

**Aqua Loader is not an official Minecraft product.** It is not approved by, affiliated with, associated with, authorized by, endorsed by, or in any way officially connected with **Mojang AB** or **Microsoft Corporation**.

Minecraft is a trademark of Mojang AB / Microsoft Corporation. This repository does not contain or redistribute any copyrighted Minecraft game files, binaries, assets, or decompiled source code.

## License

This project is licensed under the **GNU Lesser General Public License v2.1 (LGPL-2.1)**. See the [LICENSE](LICENSE) file for details.
