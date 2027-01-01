package main;

import java.util.Arrays;
import java.util.List;

import ann.trainedANN;

public abstract class TestANN
{
    private static final trainedANN ann ;

    static
    {
        double[][][] weights = {
            {
                {0.2, 0.4},
                {0.6, 0.8}
            },
            {
                {0.5, 0.9}
            }
        } ;

        double[][] biases = {
            {0.1, 0.3},
            {0.7}
        } ;

        ann = new trainedANN(weights, biases) ;
    }

    public static void main(String[] args)
    {
        run() ;
    }

    public static void run()
    {
        System.out.println("TestANN running...");
        List<Double> input = Arrays.asList(1.0, 0.0) ;
        List<Double> output = ann.use(input) ;
        System.out.println("Input: " + input) ;
        System.out.println("Output: " + output) ;
    }
}
