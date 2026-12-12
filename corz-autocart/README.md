# CorzClient + AutoCart (Minecraft 1.21.11)

This subproject builds a merged Fabric JAR from the Corz client binary and AutoCart source.

## Required binary

Put the supplied `CorzClient-Built.jar` at `corz-autocart/libs/CorzClient-Built.jar`. The 25 MB binary could not be transferred into this repository through the available GitHub text-file operation, so it still needs to be uploaded through GitHub's web interface.

## Build

After adding the JAR and the AutoCart Java sources under `src/main/java/com/example/autocart/`, open Actions and run **Build CorzClient + AutoCart**. Download the `CorzClient-AutoCart-Minecraft-1.21.11` artifact.

Target: Minecraft 1.21.11, Java 21, Fabric Loader 0.18.1, Fabric API 0.141.6+1.21.11. Build and launch testing remain unverified; keep a backup of the original client.
