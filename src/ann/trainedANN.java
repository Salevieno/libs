package ann;

import java.util.ArrayList;
import java.util.List;

import org.ejml.simple.SimpleMatrix;

public class trainedANN
{
	private List<SimpleMatrix> neuronInputs ;
	private List<SimpleMatrix> neuronOutputs ;
	private final List<SimpleMatrix> weights ;
	private final List<SimpleMatrix> biases ;
	private final ActivationFunction act ;
    
    public trainedANN(double[][][] weights, double[][] biases)
    {
        this.neuronInputs = new ArrayList<>() ;
        for (double[][] layerWeights : weights)
        {
            this.neuronInputs.add(new SimpleMatrix(layerWeights[0].length, 1)) ;
        }
        this.neuronInputs.add(new SimpleMatrix(weights[weights.length - 1].length, 1)) ;
        this.neuronOutputs = new ArrayList<>() ;
        for (double[][] layerWeights : weights)
        {
            this.neuronOutputs.add(new SimpleMatrix(layerWeights[0].length, 1)) ;
        }
        this.neuronOutputs.add(new SimpleMatrix(weights[weights.length - 1].length, 1)) ;
        this.weights = new ArrayList<>() ;
        for (double[][] layerWeights : weights)
        {
            this.weights.add(new SimpleMatrix(layerWeights));
        }
        this.biases = new ArrayList<>() ;
        for (int i = 0 ; i <= biases.length - 1 ; i += 1)
        {
            this.biases.add(new SimpleMatrix(biases[i])) ;
        }
        this.act = new Sigmoid() ;
    }

	public List<Double> use(List<Double> inputs)
	{
		forwardPropagation(inputs) ;
		SimpleMatrix outputs = getOutputs() ;

		List<Double> outputList = new ArrayList<>();
		for (int i = 0; i <= outputs.getNumRows() - 1; i += 1)
		{
			outputList.add(outputs.get(i, 0)) ;
		}

		return outputList;
	}

	private void forwardPropagation(List<Double> input)
	{
		int qtdLayers = weights.size() + 1 ;
        for (int layer = 0; layer <= qtdLayers - 1; layer += 1)
		{
            if (layer == 0)
            {
                neuronInputs.set(0, new SimpleMatrix(input.size(), 1, true, input.stream().mapToDouble(Double::doubleValue).toArray())) ;
                
                for (int i = 0 ; i <= neuronInputs.get(0).getNumElements() - 1 ; i += 1)
                {
                    neuronOutputs.get(0).set(i, act.f(neuronInputs.get(0).get(i))) ;
                }
                continue ;
            }

			SimpleMatrix neuronsPrevLayer = neuronOutputs.get(layer - 1) ;
			SimpleMatrix newNeuronInputs = weights.get(layer - 1).mult(neuronsPrevLayer) ;

			newNeuronInputs = newNeuronInputs.plus(biases.get(layer - 1)) ;
			neuronInputs.set(layer - 1, newNeuronInputs.copy()) ;

			for (int i = 0 ; i <= newNeuronInputs.getNumElements() - 1 ; i += 1)
			{
				newNeuronInputs.set(i, act.f(newNeuronInputs.get(i))) ;
			}

			neuronOutputs.set(layer, newNeuronInputs) ;
		}
	}

	private SimpleMatrix getOutputs() { return neuronOutputs.getLast() ;}

    @Override
    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("trainedANN {\n");

        sb.append("  neuronInputs: ").append(neuronInputs).append(",\n");
        sb.append("  neuronOutputs: ").append(neuronOutputs).append(",\n");

        sb.append("  weights: [\n");
        for (int i = 0; i < weights.size(); i++)
        {
            sb.append("    Layer ").append(i + 1).append(": ").append(weights.get(i)).append("\n");
        }
        sb.append("  ],\n");

        sb.append("  biases: [\n");
        for (int i = 0; i < biases.size(); i++)
        {
            sb.append("    Layer ").append(i + 1).append(": ").append(biases.get(i)).append("\n");
        }
        sb.append("  ],\n");

        sb.append("  activationFunction: ").append(act).append("\n");
        sb.append("}");

        return sb.toString();
    }

}
