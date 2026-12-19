# Social Network Analyzer

Users, friendships and followers: find communities, degrees of separation, the most connected users and friend suggestions.

Written in Java. All data structures and algorithms are written from scratch.

## Team

- **Member 1 (Ahmed):** graphs (DFS, BFS, components), stack, queue, directed graph, user interface
- **Member 2 (Khadeeja):** heap, sorting, friend suggestions, shortest paths, MST, file loader, slides
- **Member 3 (Saeed):** user search (BST and balanced tree), hash table, model, integration

## Features

- Overview: users, friendships, follows, top connected users
- Search users by name or ID (users with the same name are told apart by ID)
- Top connected users and sorted lists
- Friend suggestions
- Communities and user clusters
- Degrees of separation, strongest path, who can reach whom
- Graph view: zoom, drag, hover, minimap (works up to 10,000 users)

## How to run

You need JDK 25 or newer. The UI libraries are already in `lib/` (make sure they are added as libraries in your IDE).

Open `src/App.java` and run it (Run button next to `main`). It loads the `Data` folder.

To use another data folder, pass it as the program argument, for example `Tests/testdata/1000`.

## Data format

A data folder holds three CSV files:

| File              | Columns                           |
| ----------------- | --------------------------------- |
| `users.csv`       | `id,name`                         |
| `friendships.csv` | `user1,user2,interaction`         |
| `follows.csv`     | `follower,following,interactions` |

`Data/` is the small sample. `Tests/testdata/` has generated sets of 100, 1000 and 10000 users.

## Project structure

- `src/App.java` main window (desktop UI)
- `src/UI/` graph view, widgets, theme, icons
- `src/Service/` connects the UI to the features
- `src/Features/` the analyzer features (friend suggestions, paths, communities, ...)
- `src/Graphs/` graphs and algorithms (BFS, DFS, components, Dijkstra, MST)
- `src/DataStructures/` list, stack, queue, heaps, hash table, trees
- `src/Sorting/` insertion sort, merge sort
- `src/Model/` users, CSV loader
- `src/Test/` test programs, run with `java -cp bin Test.FullNetworkTest`
- `Data/` sample CSV files
- `Tests/testdata/` generated CSV files (100, 1000, 10000 users)
- `lib/` UI libraries (FlatLaf, MigLayout, modal-dialog, jsvg)

## UI note

The user interface was built with AI assistance. All data structures and algorithms are written by the team.
