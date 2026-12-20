# Contributing to Aqua Loader

Thank you for your interest in contributing to **Aqua Loader**! By following these guidelines, you help keep the project clean, legal, and easy to maintain.

## Code of Conduct

- Be respectful, constructive, and patient with other contributors.
- Focus feedback on the code and technical ideas, not on individuals.

## Legal & Copyright Rules (Strict)

To keep **Aqua Loader** compliant with copyright law and Mojang/Microsoft guidelines:

- **Do NOT** commit any Minecraft game binaries (`.jar`, `.class`), assets, sounds, textures, or decompiled/obfuscated Minecraft source code.
- **Do NOT** open pull requests that redistribute proprietary libraries or copyrighted files.
- All code submitted must be your own original work or properly licensed open-source code compatible with **LGPL-2.1**.

## Development Environment

- **Java:** JDK 21+
- **Build Tool:** Gradle
- **Recommended IDE:** IntelliJ IDEA (Community Edition)

## How to Contribute

1. **Fork** the repository and create a new branch from `main` (e.g., `feature/jar-scanner` or `fix/metadata-parser`).
2. Keep your changes focused and easy to review.
3. Make sure your code compiles cleanly with Gradle before opening a Pull Request:
   ```bash
   ./gradlew build

(On Windows, use gradlew.bat build.)
4. Double-check git status before committing to ensure no local test files, run/, mods/, or compiled .class / .jar files are staged.
5. Open a Pull Request with a clear title and a short description of what you changed and why.
Reporting Issues
When opening an issue, please include:
 * Your OS and Java version (java -version).
 * Steps to reproduce the problem.
 * Relevant logs or stack traces (please avoid posting sensitive paths or personal data).
License
By contributing to Aqua Loader, you agree that your contributions will be licensed under the GNU Lesser General Public License v2.1 (LGPL-2.1). See the LICENSE file for details.
