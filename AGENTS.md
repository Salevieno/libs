# Agent instructions

Four small Java libraries for Swing applications, plus a demo app. Each library is one package, shipped as its own JAR and consumed by other projects that copy the JAR. See [README.md](README.md) for the user-facing overview.

## Architecture

| Package | JAR | May depend on |
| --- | --- | --- |
| `graphics` | `libGraphics.jar` | JDK only |
| `charts` | `libChart.jar` | `graphics` |
| `utilities` | `libUtil.jar` | json-simple |
| `ann` | `libANN.jar` | EJML |
| `main` | none (demo) | any of the above |

- Keep these boundaries: a new dependency between packages forces every consumer to add another JAR. This is why `Chart` has private `translate` and `round` methods similar to those in `Util`.
- Libraries must never import `main`.
- `DrawPrimitives` wraps the current `Graphics2D`. Callers set it with `setGraphics` on every `paintComponent`, then pass the instance to whatever draws (`chart.display(dp)`).
- Positions are a `Point` plus an `Align` that says which point of the object sits there. `AlignmentCalc` holds the offset calculation; `UtilAlignment` converts between anchors. Do not calculate offsets by hand.
- Angles passed to drawing methods are in degrees, counterclockwise.
- The `std*` defaults in `DrawPrimitives` are static, so they are shared by all instances.

## Build and run

JDK 25, plain `javac` and `jar`. Do not add Maven, Gradle or new dependencies unless asked. Run from the repository root, because the demo loads `assets/` by relative path.

```sh
javac --release 25 -Xlint:all -d bin -cp "lib/*" src/ann/*.java src/charts/*.java src/graphics/*.java src/main/*.java src/utilities/*.java
java -cp bin main.Main
java -cp "bin;lib/*" main.TestANN   # use ":" instead of ";" on Linux / macOS
```

Packaging commands are in the README. When adding a package, update the compile command in both files. `bin/`, `dist/` and JARs outside `lib/` are generated: never commit them.

## Verifying changes

There are no automated tests. `TestCharts` and `TestANN` are demos, not unit tests.

- Compile with `-Xlint:all` and add no new warnings.
- For `graphics` or `charts`, run `main.Main` and check the three charts in both themes.
- For `ann`, `main.TestANN` must print `Output: [0.8437705905970525]`.
- For `utilities`, exercise the changed method directly; the demo does not use it.

## Code conventions

- Opening braces on their own line; short guards and accessors on one line.
- Tabs for indentation in most files. Follow the file you are editing, and do not reformat unrelated lines.
- Many files put a space before `;`. Match the surrounding code.
- Enum constants are lowerCamelCase (`Align.topLeft`, `ChartType.line`).
- Identifiers are in English. Some comments and console messages are in Portuguese.
- Overloads delegate to the most complete version of the method, which holds the implementation.

## Adding features

- **Drawing method:** add the complete version to `DrawPrimitives`, then overloads that fill in the defaults. Restore any transform, stroke or composite you change.
- **Chart type:** add it to `ChartType`, handle it in the `switch` in `Chart.displayDataset`, check the radar special cases in grid, axis and background, and add an example to `TestCharts`.
- **Activation function:** implement `ActivationFunction`. `trainedANN` currently always uses `Sigmoid`.

## Avoiding regressions

- Every public member is API for other projects, even if nothing here uses it. Do not rename, remove or change the signature of one unless asked. This includes `trainedANN`, despite its lowercase name.
- `DrawPrimitives` and `Util` have a `version` constant. Update it when their behavior or API changes.

## Known limitations

These are existing behaviors that consumers may rely on. Do not fix them as a side effect of other work.

- `DrawPrimitives.drawImage(image, pos, scale, flipH, flipV, align, alpha)` ignores both flip arguments; the overload that also takes an angle respects them.
- `DrawPrimitives.drawRect` without `alpha` ignores its `stroke` argument.
- `drawText` and `drawBufferedText` leave their opacity set on the `Graphics2D`.
- `Chart.addDataset` sets the axis limits from the last dataset added, not from all of them.
- `Chart.displayData` ignores the contour colors, and the `displayXAxisValues` and `displayYAxisValues` flags have no effect.
- `Util.readcsvFile` skips the first line (header) and does not support quoted commas.
- `Chart` rounds axis labels to whole numbers, so the middle label of an axis from 3 to 8 reads `6.0` instead of `5.5`.
