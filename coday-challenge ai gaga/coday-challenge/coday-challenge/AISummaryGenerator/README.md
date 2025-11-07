# AI Summary Generator for Nice Pathways

This module generates human-like travel summaries using the Hugging Face API based on route data.

## Overview

The AI Summary Generator takes route data as input and produces short, human-like travel summaries (≤ 60 words) using a Hugging Face model (facebook/bart-large-cnn). If the API is unavailable or fails, it generates intelligent fallback summaries.

## Project Structure

- `RouteData.java`: Model class for route information
- `SummaryGenerator.java`: Handles API calls to Hugging Face and fallback summaries
- `MainApp.java`: Main application for file operations and execution

## Prerequisites

- Java 11 or higher
- Maven 3.6+ (for building and running)
- Hugging Face API token (optional - fallback summaries will be used if not provided)

## How to Run

### Option 1: Using Maven (Recommended)

1. **Set your Hugging Face API token** (optional):
   
   **Windows (PowerShell):**
   ```powershell
   $env:HUGGING_FACE_API_TOKEN="hf_YourActualTokenHere"
   ```
   
   **Windows (CMD):**
   ```cmd
   set HUGGING_FACE_API_TOKEN=hf_YourActualTokenHere
   ```
   
   **Linux/Mac:**
   ```bash
   export HUGGING_FACE_API_TOKEN="hf_YourActualTokenHere"
   ```

2. **Ensure `route_output.json` is in the project root directory**

3. **Run the application:**
   ```bash
   mvn clean compile exec:java
   ```

   Or:
   ```bash
   mvn clean package
   java -cp target/classes;target/dependency/* com.nice.pathways.MainApp
   ```

### Option 2: Manual Compilation (if Maven is not available)

1. Download dependencies manually:
   - OkHttp 4.9.3
   - Gson 2.9.0
   - org.json 20220320

2. Compile and run:
   ```bash
   javac -cp "path/to/dependencies/*" src/main/java/com/nice/pathways/*.java
   java -cp "path/to/dependencies/*:src/main/java" com.nice.pathways.MainApp
   ```

## Features

- ✅ Automatic API token detection from environment variables
- ✅ Intelligent fallback summaries when API is unavailable
- ✅ Handles multiple route formats (direct and multi-stop routes)
- ✅ Proper time conversion (minutes to hours/minutes or decimal hours)
- ✅ Beautiful console output with progress indicators
- ✅ Robust error handling

## Integration

This module can be integrated with the Route Optimization Engine. The `SummaryGenerator` class can be imported and used as:

```java
SummaryGenerator generator = new SummaryGenerator(apiToken);
String summary = generator.generateSummary(routeData);
```

## Input/Output Format

### Input (route_output.json)
```json
[
  {
    "requestId": 101,
    "customerName": "Ramesh Patil",
    "source": "A",
    "destination": "C",
    "route": ["A", "B", "C"],
    "totalTime": 270,
    "totalCost": 300,
    "criteria": "time"
  },
  {
    "requestId": 102,
    "customerName": "Seema Kulkarni",
    "source": "C",
    "destination": "D",
    "route": ["C", "D"],
    "totalTime": 120,
    "totalCost": 180,
    "criteria": "cost"
  }
]
```

### Output (summary_output.json)
```json
[
  {
    "requestId": 101,
    "summary": "The fastest route from A to C passes through B, taking about 4.5 hours with a total cost of ₹300."
  },
  {
    "requestId": 102,
    "summary": "The most cost-effective route from C to D takes around 2 hours and costs ₹180."
  }
]
```

### No Route Available
If a route doesn't exist, the output will be:
```json
{
  "requestId": 103,
  "summary": "No routes available."
}
```

## Dependencies

- **OkHttp 4.9.3**: For HTTP API calls to Hugging Face
- **Gson 2.9.0**: For JSON parsing and serialization
- **org.json 20220320**: For JSON handling in API responses

## API Configuration

The application uses the Hugging Face Inference API:
- **Model**: `facebook/bart-large-cnn`
- **Endpoint**: `https://api-inference.huggingface.co/models/facebook/bart-large-cnn`
- **Token**: Set via `HUGGING_FACE_API_TOKEN` environment variable

If no token is provided, the application will use fallback summaries that are still informative and natural-sounding.

## Future Enhancements

- [ ] Multi-language support
- [ ] Real-time generation with web interface
- [ ] Offline AI summary using ONNX Runtime
- [ ] CLI menu for interactive file upload
- [ ] Swing/JavaFX GUI for user interaction
- [ ] Batch processing for large datasets