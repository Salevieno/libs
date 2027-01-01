# Java Libraries

Four small Java libraries that make desktop (Swing) development easier: 2D drawing, charts, general utilities and running pre-trained neural networks.

![Demo window with a point, a line and a radar chart](assets/demo.png)

*The demo application included in this repository.*

## ✨ Features

| Library | Package | What it does | Needs at runtime |
| --- | --- | --- | --- |
| **libGraphics** | `graphics` | Draws text, shapes, gradients and images on a `Graphics2D`, with 9 anchor points for alignment, plus rotation and opacity for text and images | – |
| **libChart** | `charts` | Point, line and radar charts with configurable colors, grid and axes | libGraphics |
| **libUtil** | `utilities` | Helpers for files (text, CSV, JSON), images, geometry, grid layout and random values | json-simple |
| **libANN** | `ann` | Computes the output of an already trained feedforward network from its weights and biases (sigmoid activation; no training) | EJML |

## 🛠️ Requirements

- **JDK 25** or newer, with `java`, `javac` and `jar` on your `PATH` (check with `java -version`)
- **Git**

There is no Maven or Gradle setup. The third-party JARs ([EJML](https://ejml.org) 0.42 and [json-simple](https://github.com/fangyidong/json-simple) 1.1.1) are already in [lib/](lib/), so there is nothing else to install.

## 🚀 Getting started

Run every command from the repository root. They work in PowerShell and in Unix-like shells, except where noted.

**1. Clone**

```sh
git clone https://github.com/Salevieno/libs.git
cd libs
```

**2. Compile**

```sh
javac --release 25 -d bin -cp "lib/*" src/ann/*.java src/charts/*.java src/graphics/*.java src/main/*.java src/utilities/*.java
```

**3. Run the demo**

```sh
java -cp bin main.Main
```

A window opens with the three chart types. The button at the top switches between the dark and light themes.

The neural network demo prints to the console:

```sh
java -cp "bin;lib/*" main.TestANN   # Windows
java -cp "bin:lib/*" main.TestANN   # Linux / macOS
```

**Using VS Code?** Install the [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack), open the folder and pick a configuration in *Run and Debug*.

## 📦 Using the libraries in your project

After compiling, package the libraries you need:

```sh
jar --create --file dist/libGraphics.jar -C bin graphics
jar --create --file dist/libChart.jar -C bin charts
jar --create --file dist/libUtil.jar -C bin utilities
jar --create --file dist/libANN.jar -C bin ann
```

Add the JARs to your project's classpath, along with the dependencies listed under [Features](#-features). Your project must also run on Java 25 or newer.

Example: a panel that draws a line chart.

```java
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.List;

import javax.swing.JPanel;

import charts.Chart;
import charts.ChartType;
import charts.Dataset;
import graphics.Align;
import graphics.DrawPrimitives;

public class ChartPanel extends JPanel
{
    private final DrawPrimitives dp = new DrawPrimitives();
    private final Chart chart = new Chart(ChartType.line, new Point(200, 200), Align.center, "Sales", 150);

    public ChartPanel()
    {
        Dataset sales = new Dataset();
        sales.addYData(List.of(3.0, 5.0, 4.0, 8.0));
        chart.addDataset(sales);
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        dp.setGraphics((Graphics2D) g);
        chart.display(dp);
    }
}
```

## 🗂️ Project structure

```text
src/
  ann/         libANN
  charts/      libChart (uses graphics)
  graphics/    libGraphics
  utilities/   libUtil
  main/        demo application, not part of any library
lib/           third-party JARs
assets/        images used by the demo and this README
```

`bin/` (classes) and `dist/` (JARs) are generated and not versioned.

## 🤝 Contributing

1. Fork the repository and create a branch.
2. Make your change. [AGENTS.md](AGENTS.md) describes the architecture and code conventions, for people and AI agents alike.
3. Compile and run both demos. There are no automated tests yet, so check the result visually.
4. Open a pull request explaining what changed and why.

## 📌 Project status

In active development. The API may change between versions, and known limitations are listed in [AGENTS.md](AGENTS.md#known-limitations).

## 📄 License

[MIT](LICENSE). The third-party libraries in `lib/` keep their own licenses.
