# Quick Start Guide - Running Without Maven

Since Maven is not installed, here's the quickest way to run the project:

## Option 1: Use the PowerShell Script (Easiest)

1. Open PowerShell in the `AISummaryGenerator` directory
2. Run:
   ```powershell
   .\setup-and-run.ps1
   ```

This script will:
- ✅ Download all required dependencies automatically
- ✅ Compile the Java files
- ✅ Run the application

**Note:** If you get an execution policy error, run:
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

## Option 2: Manual Steps

### Step 1: Download Dependencies

Download these JAR files to a `lib` folder:

1. **OkHttp 4.9.3**: https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/4.9.3/okhttp-4.9.3.jar
2. **Gson 2.9.0**: https://repo1.maven.org/maven2/com/google/code/gson/gson/2.9.0/gson-2.9.0.jar
3. **JSON 20220320**: https://repo1.maven.org/maven2/org/json/json/20220320/json-20220320.jar
4. **OkIO 3.0.0** (dependency): https://repo1.maven.org/maven2/com/squareup/okio/okio/3.0.0/okio-3.0.0.jar
5. **Kotlin stdlib 1.6.20** (dependency): https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/1.6.20/kotlin-stdlib-1.6.20.jar

### Step 2: Compile

```powershell
# Create target/classes directory
mkdir target\classes -Force

# Compile
javac -cp "lib\*" -d target\classes src\main\java\com\nice\pathways\*.java
```

### Step 3: Run

```powershell
java -cp "lib\*;target\classes" com.nice.pathways.MainApp
```

## Option 3: Use an IDE (Recommended for Development)

1. **IntelliJ IDEA** or **Eclipse**:
   - Open the `AISummaryGenerator` folder
   - Import as Maven project
   - IDE will download dependencies automatically
   - Right-click `MainApp.java` → Run

2. **VS Code**:
   - Install "Extension Pack for Java"
   - Open `AISummaryGenerator` folder
   - It should detect Maven and offer to download dependencies
   - Run `MainApp.java`

## Troubleshooting

### "Execution Policy" Error
Run in PowerShell as Administrator:
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

### "Java not found"
- Install Java 11+ from: https://www.oracle.com/java/technologies/downloads/
- Make sure `java` and `javac` are in your PATH

### "Maven not found"
- That's fine! Use Option 1 or 2 above
- Or install Maven: https://maven.apache.org/download.cgi

## Expected Output

You should see:
```
🚀 Starting AI Summary Generator for Nice Pathways...
⚠️  Warning: Using placeholder API token...
📖 Read 3 route entries from route_output.json
🤖 Generating summaries...
  ✓ Generated summary for request ID: 101
  ✓ Generated summary for request ID: 102
  ✓ Generated summary for request ID: 103
✅ Generated 3 summaries
💾 Summaries written to summary_output.json
...
✨ Summaries generated successfully!
```

