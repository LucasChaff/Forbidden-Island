# Forbidden Island | Java & Swing

Université Paris-Saclay · Collaborative object-oriented programming project

In this academic adaptation, players recover four artifacts and coordinate their escape as tiles flood. Each session starts with a randomized heliport and artifact layout on a 3 × 3 board.

[Class diagram](DiagrammeClasses.png) · [Board model](src/Ile.java) · [Controller](src/Controleur.java) · [Swing interface](src/VueIle.java)

## How the board evolves

The board samples tiles that have not yet sunk. A dry tile floods on its first hit. A second hit sinks it unless a player drains it first. The model tracks tile state independently from Swing painting. Six roles are defined in Role.java.

## Run locally

Use a JDK 21 desktop environment. From the repository root on macOS or Linux run

```sh
mkdir -p build
javac -encoding UTF-8 -d build src/*.java tests/*.java
java -cp build ModelTest
java -cp "build:src" VueIle
```

On Windows use "build;src" for the final classpath. Keeping src on the classpath makes /images available. In IntelliJ, mark src as a source root and run VueIle.

The added headless check covers board bounds, artifact placement, the heliport and flooding transitions. Interactive gameplay requires separate manual testing. This is a student project with no official affiliation. No license to reuse third-party artwork is granted.
