# FriendlyContracts: GUI changes

This repository is **not the full plugin source**. The 1.6.0 jar contains only compiled
classes, so this holds the fix, the script that applies it, and the plugin's YAML files.

## Changes
- Menu text restyled; typing prompts use Paper dialogs.
- Contract Board: bottom glass border restored (top and sides unchanged).
- Main menu and New Contract (solo and public): empty middle slots filled.

## Build (JDK 21)
    javac -d out $(find stubs src -name "*.java")
    python3 patch.py FriendlyContracts-1_6_0.jar out FriendlyContracts-fixed.jar

`stubs/` stands in for Paper and the plugin classes at compile time only. It is not added to the jar.
