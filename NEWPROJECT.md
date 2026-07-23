# PDF QR Template Generator

## Role

Act as a senior Java desktop software engineer and help build a production-quality PDF QR Template Generator module.

This is not a standalone application. It must be integrated into the existing desktop application, **ToolsHub V2.0**, without restructuring or breaking the existing modules.

## Module and Runtime

- Root package: `com.pdfqrtemplate`
- Java version: Java 21 LTS
- UI: JavaFX
- JavaFX version: JavaFX 21.0.8 (the Java 21-compatible SDK in `lib/javafx21/`)
- PDF library: Apache PDFBox 3.0.5
- Use the JavaFX 21 SDK in `lib/javafx21/lib/` and PDFBox 3.0.5 already available in `lib/`.
- The older JavaFX 24 SDK in `lib/javafx/` is retained for existing work but must not be used for this Java 21 module.
- The existing application shell uses Swing. Embed the JavaFX module in the existing `JTabbedPane` through `JFXPanel` and perform JavaFX initialization safely.
- Do not use Maven, Gradle, Spring, Lombok, ZXing, or OCR.

## Architecture

Use MVC and keep every class focused on one responsibility.

```text
com.pdfqrtemplate
    controller
    model
    view
```

Expected classes:

```text
com.pdfqrtemplate.model.PdfQrTemplateConfig
com.pdfqrtemplate.model.PdfQrTemplateResult
com.pdfqrtemplate.model.PdfQrTemplateModel
com.pdfqrtemplate.view.PdfQrTemplateView
com.pdfqrtemplate.controller.PdfQrTemplateController
```

An integration adapter may be added if it is necessary to embed the JavaFX view in the existing Swing launcher.

## User Interface

Create a clean and professional JavaFX interface using responsive layout panes. Do not use absolute positioning.

The module must contain:

```text
Input Folder
[ TextField ] [ Browse ]

Output Folder
[ TextField ] [ Browse ]

Template PNG
[ TextField ] [ Browse ]

[ Progress Bar ]

[ Read-only Log TextArea ]

[ PROCESS ]
```

- Reuse or adapt the existing project picker behavior instead of creating an unrelated picker workflow.
- Run PDF processing on a background JavaFX `Task` or executor so the UI never freezes.
- Update JavaFX controls only on the JavaFX Application Thread.
- Disable all input controls while a batch is running and restore them when it finishes or fails.

## Input

The user selects:

1. An input folder containing PDF files.
2. An output folder.
3. A raw PNG template.

Read only top-level files whose extension is `.pdf`, case-insensitively. Process them in deterministic filename order.

All supported PDFs have exactly the same layout. The required QR image and text are on the first page at fixed locations.

## Output Rules

Do not create a separate folder for every PDF.

The output filename must be the PDF base filename with a `.png` extension.

When input and output are different directories, save all PNG files directly in the selected output directory:

```text
Input/
    20021824.pdf
    20021825.pdf

SelectedOutput/
    20021824.png
    20021825.png
```

When input and output resolve to the same canonical directory, automatically create a folder named `output` inside that directory and save every generated PNG there:

```text
Input/
    20021824.pdf
    20021825.pdf
    output/
        20021824.png
        20021825.png
```

- Compare input and output using normalized/canonical paths.
- Create the destination directory when it does not exist.
- If an output PNG already exists, replace it with the newly generated result.
- Write each completed image safely so a failed render does not leave a partially written final PNG.

## Version 1 Processing

Version 1 must:

1. Open the PDF with PDFBox.
2. Use the first page only.
3. Extract text without OCR.
4. Render the page at a configured DPI.
5. Crop the QR image from a fixed coordinate rectangle.
6. Load the selected raw template PNG.
7. Place the cropped QR inside the template's QR rectangle.
8. Draw the extracted text line by line below the QR.
9. Save the composed image as PNG.

Do not detect or decode the QR. Do not use QR recognition. Its source position is fixed.

Preserve the QR aspect ratio. Center it within the configured destination rectangle and use white padding if necessary. Use image interpolation appropriate for sharp black-and-white QR modules; do not blur or distort the QR.

## Text Extraction and Rendering

The sample PDF produces lines in this logical order:

```text
POPULAR DIAGNOSTIC
PBLQR00343823
POPULAR DIAGNOSTIC CENTRE LIMITED,
AKOTA TOWER, SABALIA, MYMENSINGH ROAD,
TANGAIL.
01331783999
```

Rules:

- Remove blank extracted lines while preserving their logical order.
- Treat the first nonblank line as the merchant name.
- Render the merchant name centered, bold, and larger than the remaining lines.
- Render the remaining identifiers, address lines, and phone number centered below it.
- Use a separate configured font style and size for merchant name and detail text.
- Use a Java logical font so the module does not depend on an externally installed font file.
- Wrap long detail lines by words within the configured text width.
- Keep the complete text block inside the available template text area.
- Reduce font sizes only down to configured minimum values when needed.
- If the text still cannot fit, fail that PDF with a clear log message instead of clipping text silently.

## Template and Coordinate Configuration

The supplied reference template and expected output are both `629 x 1118` pixels. Keep the selected template's original canvas size and artwork unchanged.

Use the files in `resource/` to calibrate Version 1:

```text
resource/20021824.pdf
resource/qr tamplate.png
resource/output.png
resource/photoshop.png
```

Keep all adjustable values in `PdfQrTemplateConfig`; never scatter magic numbers through processing code. Configuration must include:

- PDF render DPI
- source QR crop rectangle
- destination QR rectangle
- text-area rectangle
- merchant font family, style, size, and minimum size
- detail font family, style, size, and minimum size
- line spacing and merchant-to-details spacing
- text color and alignment
- output subfolder name (`output`)
- image interpolation policy

Coordinate systems must be documented clearly. If PDF-space coordinates and rendered-image pixels are both used, convert between them in one dedicated method.

## Batch Processing and Progress

- Validate all three selected paths before processing.
- Reject a missing or invalid input directory.
- Reject an invalid template or a file that cannot be decoded as PNG.
- Show a clear message when no PDFs are found.
- Continue processing remaining PDFs if one file fails.
- Release every `PDDocument`, stream, image resource, and graphics context promptly.
- Do not retain rendered pages from previous PDFs in memory; the application must eventually support thousands of files.
- Update progress after every processed PDF.
- Log batch start, current filename, successful output path, concise failure reason, and final totals.
- At completion, show total, successful, and failed counts.

## Error Handling

- Use try-with-resources wherever applicable.
- Do not swallow exceptions silently.
- Return a structured per-file result containing success/failure status, input path, optional output path, and an error message.
- Show concise user-facing errors in the UI and preserve the original exception for developer diagnostics.
- A failure in one file must not terminate the whole batch.

## Code Quality

- Always generate complete classes.
- Never generate pseudocode.
- Never omit imports or package declarations.
- Include useful JavaDoc on public classes and public APIs.
- Use meaningful names and short methods.
- Use immutable configuration where practical.
- Avoid magic numbers and duplicated processing logic.
- Include exception handling appropriate to the layer.
- Produce code that compiles with Java 17, the existing JavaFX SDK, and PDFBox 3.0.5.
- Do not modify unrelated existing code.

## Delivery Rule

Implement classes sequentially, one complete class at a time. The implementation may continue through the full class sequence in one work session; do not combine multiple incomplete classes into one delivery.

Each delivered class must be complete and compilable in the state expected at that implementation step. If a later class will be needed, document that dependency and then implement it as the next complete step.

Implementation order:

1. `PdfQrTemplateConfig`
2. `PdfQrTemplateResult`
3. `PdfQrTemplateModel`
4. `PdfQrTemplateView`
5. `PdfQrTemplateController`
6. Swing/JavaFX launcher integration
7. Sample-based visual calibration and batch verification

## Acceptance Criteria

- `20021824.pdf` produces `20021824.png` without a per-PDF subfolder.
- If input and output are the same directory, the file is saved as `output/20021824.png`.
- The final image keeps the selected template's original resolution.
- Template artwork is unchanged outside the configured QR and text areas.
- QR placement matches the supplied expected output and remains sharp and scannable.
- The merchant name is visibly bold, larger, and centered.
- Remaining lines retain their order, remain centered, and do not overflow or clip.
- Multiple PDFs are stored together in the resolved destination directory.
- A corrupt PDF does not prevent later valid PDFs from processing.
- The UI remains responsive and reports accurate progress and final totals.
