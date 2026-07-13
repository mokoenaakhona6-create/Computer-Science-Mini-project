# Pothole and Road Damage Detection Navigator

A Java-based application that detects potholes and road damage from aerial images and calculates the safest route using graph algorithms. This project was developed as part of a Data Structures and Algorithms course to demonstrate the practical application of image processing, graph data structures, and shortest path algorithms in solving real-world road safety challenges.

---

## Overview

Poor road conditions are a significant challenge in South Africa, leading to vehicle damage, accidents, and increased maintenance costs. This application analyzes aerial road images to identify damaged areas, converts the road into a weighted graph, and computes the safest path that avoids potholes using Dijkstra's Algorithm.

The project combines image similarity detection with graph-based pathfinding to provide an intelligent navigation solution.

---

## Features

- Load aerial road images
- Detect potholes and damaged road regions
- Compare road images using image similarity analysis
- Convert road images into weighted graphs
- Assign traversal costs based on road damage severity
- Compute the safest route using Dijkstra's Algorithm
- Interactive Java Swing graphical user interface
- Display graph statistics and similarity results

---

## Technologies Used

- Java
- Java Swing
- Graph Data Structures
- Dijkstra's Algorithm
- Image Processing
- ArrayList
- HashMap
- Priority Queue (Min Heap)

---

## Data Structures Used

- **2D Pixel Array** – Stores image pixel data for analysis.
- **Weighted Graph** – Represents the road network and traversal costs.
- **Priority Queue (Min Heap)** – Optimizes Dijkstra's Algorithm.
- **HashMap** – Stores visited nodes and shortest distances.
- **ArrayList** – Stores graph vertices, neighbours, potholes, and route points.
- **Node** – Represents graph vertices and weighted connections.
- **PathState** – Stores a vertex and its current shortest distance.
- **ImageGraph** – Combines image data and graph representation.

---

## How the System Works

1. Load a reference aerial road image.
2. Load a damaged road image.
3. Perform image similarity detection.
4. Identify damaged road regions.
5. Convert the road into a weighted graph.
6. Assign edge weights based on damage severity.
7. Select start and destination points.
8. Run Dijkstra's Algorithm.
9. Display the safest route that avoids damaged areas.

---

## Algorithms

### Image Similarity Detection
The system compares two road images by analyzing pixel brightness, texture, and pothole characteristics. It generates image signatures and calculates a similarity percentage to identify damaged regions.

### Graph Construction
The road surface is divided into a grid where each cell becomes a graph node. Adjacent nodes are connected with weighted edges based on detected road damage.

### Dijkstra's Algorithm
The application uses Dijkstra's Algorithm with a priority queue to calculate the safest path between two selected points. Areas with greater road damage receive higher traversal costs, causing the algorithm to naturally avoid them whenever possible.

---

## Complexity Analysis

| Operation | Time Complexity | Space Complexity |
|----------|-----------------|------------------|
| Image Comparison | O(n²) | O(n²) |
| Graph Construction | O(n) | O(n) |
| Dijkstra's Algorithm | O((V + E) log V) | O(V) |
| Path Reconstruction | O(V) | O(V) |

---

## Dataset

The project uses the **DeepGlobe Road Extraction Dataset** from Kaggle for testing and evaluating the image similarity detection component.

Dataset:
https://www.kaggle.com/datasets/balraj98/deepglobe-road-extraction-dataset

---

## Getting Started

### Prerequisites

- Java JDK 17 or later
- IntelliJ IDEA, Eclipse, or NetBeans

### Clone the repository

```bash
git clone https://github.com/your-username/pothole-road-damage-detection-navigator.git
```

### Run the application

Compile and run the `MainApp.java` file from your preferred Java IDE.

---

## Demonstration

The application allows users to:

- Load aerial road images
- Detect potholes
- Compare road images
- Build a weighted graph
- Select start and destination points
- Generate the safest route
- Visualize the calculated path

---

## Future Improvements

- Machine learning-based pothole detection
- Real-time drone image integration
- GPS navigation support
- Google Maps/OpenStreetMap integration
- Mobile application
- Live traffic-aware routing
- Cloud-based road condition database

---

## Team

**CoreCoders**

- Akhona Mokoena
- Mihlali Mpama
- Mukonazwothe Mudau
- Divine Mapuranga

---

## License

This project was developed for academic purposes as part of a Data Structures and Algorithms course. It is intended for educational and learning purposes.

---
