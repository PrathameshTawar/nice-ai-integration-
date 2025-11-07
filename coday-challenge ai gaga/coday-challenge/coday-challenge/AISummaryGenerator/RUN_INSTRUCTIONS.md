# How to Run the AI Summary Generator

## Quick Start (Without Maven)

Since Maven is not installed, here are alternative ways to run the project:

### Option 1: Install Maven (Recommended)

1. Download Maven from: https://maven.apache.org/download.cgi
2. Extract and add to PATH
3. Run:
   ```bash
   mvn clean compile exec:java
   ```

### Option 2: Use an IDE (Eclipse, IntelliJ IDEA, VS Code)

1. **Import the project** as a Maven project
2. The IDE will automatically download dependencies
3. Run `MainApp.java` directly from the IDE

### Option 3: Manual Compilation (Advanced)

1. **Download dependencies manually:**
   - Download JAR files:
     - `okhttp-4.9.3.jar`
     - `gson-2.9.0.jar`
     - `json-20220320.jar`
   
   Place them in a `lib` folder.

2. **Compile:**
   ```bash
   javac -cp "lib/*" -d target/classes src/main/java/com/nice/pathways/*.java
   ```

3. **Run:**
   ```bash
   java -cp "lib/*;target/classes" com.nice.pathways.MainApp
   ```

## Testing Without Internet/API

The application will automatically use **fallback summaries** if:
- No API token is set
- API call fails
- No internet connection

This means you can test it right away without any API setup!

## Expected Behavior

When you run the application:

1. ✅ It reads `route_output.json` from the project root
2. ✅ Generates summaries (API or fallback)
3. ✅ Writes results to `summary_output.json`
4. ✅ Displays output in console

## Sample Output

```
🚀 Starting AI Summary Generator for Nice Pathways...
⚠️  Warning: Using placeholder API token. For actual API calls, set HUGGING_FACE_API_TOKEN environment variable.
   The application will use fallback summaries if API calls fail.

📖 Read 3 route entries from route_output.json

🤖 Generating summaries...
  ✓ Generated summary for request ID: 101
  ✓ Generated summary for request ID: 102
  ✓ Generated summary for request ID: 103
✅ Generated 3 summaries
💾 Summaries written to summary_output.json

📋 Summary Output:
[
  {
    "requestId": 101,
    "summary": "The fastest route from A to C passes through B, taking about 4.5 hours with a total cost of ₹300."
  },
  {
    "requestId": 102,
    "summary": "The most cost-effective route from X to Z passes through Y, taking about 3.0 hours with a total cost of ₹450."
  },
  {
    "requestId": 103,
    "summary": "The most direct route from P to R passes through Q, taking around 2 minutes with a total cost of ₹200."
  }
]

✨ Summaries generated successfully!
```

## Notes

- The fallback summaries are intelligent and natural-sounding
- They include all required information: source, destination, time, cost, and criteria
- The application handles errors gracefully

