# ToolsHubV2.0

A Java-based utility application built with JavaFX.

## Project structure

- `src/` — source code
- `lib/` — JavaFX runtime and libraries
- `icons/` — icon assets

## Run

From the project root, the simplest command on Windows is:

```powershell
.\tools\run.bat
```

This compiles every Java source file with the required JavaFX and PDFBox
dependencies, then launches `app.Launcher`. Do not compile `Launcher.java` by
itself from `src\app`; its imports require the rest of the project and JavaFX.

1. Use Java 21 LTS.
2. Use the JavaFX 21 SDK in `lib/javafx21/lib/` (the older JavaFX 24 SDK in
   `lib/javafx/` requires a newer JDK).
3. Include `lib/pdfbox-app-3.0.5.jar` on the classpath.
4. Compile with the JavaFX module path, for example:

   ```powershell
   $fx = "lib/javafx21/lib"
   javac --release 21 --module-path $fx `
     --add-modules javafx.controls,javafx.fxml,javafx.swing `
     -cp "lib/pdfbox-app-3.0.5.jar" `
     -d out/classes (Get-ChildItem src -Recurse -Filter *.java)
   ```

5. Launch `app.Launcher` with the same JavaFX module path and native library
   path.

## VS Code

Open the repository root (the folder containing `src`, `lib`, and `.vscode`),
not `src/app` as a separate workspace. Install the Extension Pack for Java,
then use either:

- **Run and Debug → Launch ToolsHub V2.0**, or
- **Terminal → Run Task → Run ToolsHub V2.0**.

If VS Code was already open while these files changed, run **Developer: Reload
Window** once, then select **Launch ToolsHub V2.0** from Run and Debug.

The checked-in `.vscode` settings compile the whole `src` tree, reference
JavaFX 21 and PDFBox, and provide the required module/native-library options.
Do not run `javac Launcher.java` from `src/app`; that compiles only one file
and produces the missing-package errors shown by VS Code.

## Notes

- Add build tool support (Maven/Gradle) if you want easier dependency management.
- This repository currently ignores IDE files, build output, and OS artifacts.
