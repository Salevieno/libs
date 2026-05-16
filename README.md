# Libraries that I've created to make java development easier.

## Lib ANN
### Purpose
Using a trained neural network
### Criar o .jar:
```jar cf libANN.jar -C bin ann```

## Lib Charts
### Purpose
Drawing charts
### Criar o .jar:
```jar cf libChart.jar -C bin charts```

## Lib Graphics
### Purpose
Drawing things on a JPanel (which is inside a JFrame)
### Criar o .jar:
```jar cf libGraphics.jar -C bin graphics```

## Lib Util
### Purpose
General utilities
### Compilar com a dependência do json-simple:
```javac -d bin -cp lib/json-simple-1.1.1.jar src/utilities/*.java```
### Criar o .jar:
```jar cf libUtil.jar -C bin utilities```