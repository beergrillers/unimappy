
# UniMappy

A Java desktop application for exploring a geographic network and calculating routes across an interactive map of Italy. The project was developed as a university exercise in object-oriented design and desktop application architecture.

## Overview

UniMappy represents cities, points of interest and transport connections as a navigable graph. Its JavaFX interface lets users explore the map, compare route options and inspect distance, travel time, toll and ferry information.

Route calculation is implemented with Dijkstra's algorithm and supports three practical strategies:

- Shortest route
- Fastest route
- Toll-avoiding route

## Features

- Interactive map with route overlays and contextual details
- Network of cities, motorways, state roads, expressways and ferries
- Hotels, restaurants and fuel stations as configurable points of interest
- Creation and editing of locations and connections
- JSON-backed map data
- Light, dark and system themes
- Filters for roads and points of interest

## Technical approach

The application follows an MVC-oriented structure:

```text
domain/       Geographic and transport models
controller/   JavaFX screen logic
service/      Location and connection updates
util/         Routing, map rendering, themes and data loading
view/         View navigation and dispatch
```

The project uses:

- Java 21
- JavaFX 21 with FXML
- Maven
- Jackson for JSON processing
- JUnit 5

## Run locally

### Prerequisites

- JDK 21 or later
- Maven

Clone the repository and start the JavaFX application:

```bash
git clone https://github.com/beergrillers/unimappy.git
cd unimappy/change.it
mvn clean javafx:run
```

## Tests

Run the existing Maven tests from `change.it`:

```bash
mvn test
```

## Repository structure

```text
change.it/       Maven application and source code
UML/             UML project documentation
documentation/   Original project documentation
```

The UML model is available in [UMLUNIMAPPY.pdf](UML/UMLUNIMAPPY.pdf).

## Project context

UniMappy was created as a university project centred on object-oriented programming, graph-based route planning and the development of a desktop interface with JavaFX.
