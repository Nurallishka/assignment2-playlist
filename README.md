# Playlist

## 1. Program and class diagram

This Java program models artists, songs, and ordered playlists. An artist is immutable, and each song keeps its own play and like counts. A playlist stores up to 100 song references in an array. The same song can appear in several playlists and shares its counters across them.

![UML class diagram](docs/classes.png)

The editable diagram is in [docs/classes.drawio](docs/classes.drawio).

## 2. Compile and run

Install Java 17 or newer and run these commands from the repository root.

```sh
mkdir -p out
javac -d out src/*.java
java -cp out Main
java -cp out LabTests
```

Main output

![Main console output](docs/screenshots/main.png)

Test output

![All checks passing](docs/screenshots/tests.png)

The images are rendered from the actual console output. To regenerate them and the diagram, run the following after compiling the program.

```sh
javac -d out/tools tools/GenerateDocs.java
java -cp out/tools GenerateDocs
```

## 3. Object relationships

`getArtist()` can return the artist itself because the artist has only final fields and no setters. A caller cannot change it through its public methods. The playlist's array is mutable, so returning that array would let a caller replace its entries. `getSongs()` returns a new array containing the same song references, allowing the caller to change the array without changing the playlist.

The link between Playlist and Song is aggregation because songs can exist independently of a playlist. Removing a song from one playlist leaves the song and any references to it in other playlists intact.

## 4. Debugging and AI use

The documentation generator initially stopped before writing images when the Java graphics environment tried to initialize a display. I fixed the generator by enabling headless mode before creating the images.

OpenAI Codex was used to implement the classes, demonstration, tests, documentation, and diagram generator, and to run the checks.
