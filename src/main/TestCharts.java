package main;

import java.awt.Color;
import java.awt.Point;
import java.util.List;

import charts.Chart;
import charts.ChartType;
import charts.Dataset;
import graphics.Align;

public abstract class TestCharts
{
    private static final Chart pointChart ;
    private static final Chart lineChart ;
    private static final Chart radarChart ;

    private static final Dataset pointDataset ;
    private static final Dataset lineDataset ;
    private static final Dataset radarDataset ;

    static
    {
        pointDataset = new Dataset() ;
        pointDataset.addPoints(List.of(new Point(10, 20), new Point(30, 40), new Point(50, 60), new Point(70, 80))) ;
        pointChart = new Chart(ChartType.point, new Point(100, 400), Align.center, "Example point chart", 100, Color.blue) ;
        pointChart.setBgColor(Color.white);
        pointChart.setGridColor(new Color(100, 100, 100, 100)) ;
        pointChart.addDataset(pointDataset) ;

        lineDataset = new Dataset() ;
        lineDataset.addPoints(List.of(new Point(10, 20), new Point(30, 40), new Point(50, 60), new Point(70, 80))) ;
        lineChart = new Chart(ChartType.line, new Point(300, 350), Align.topLeft, "Example line chart", 100, Color.blue) ;
        lineChart.setBgColor(Color.white);
        lineChart.setGridColor(new Color(100, 100, 100, 100)) ;
        lineChart.addDataset(lineDataset) ;

        radarDataset = new Dataset() ;
        radarDataset.addPoints(List.of(new Point(10, 20), new Point(30, 40), new Point(50, 60), new Point(70, 80))) ;
        radarChart = new Chart(ChartType.radar, new Point(600, 400), Align.bottomCenter, "Example radar chart", 200, Color.blue) ;
        radarChart.setBgColor(Color.white);
        radarChart.setGridColor(new Color(100, 100, 100, 100)) ;
        radarChart.setQtdStepsY(6);
        radarChart.addDataset(radarDataset) ;
    }

    public static void display()
    {
        pointChart.display(MainPanel.getDP());
        lineChart.display(MainPanel.getDP());
        radarChart.display(MainPanel.getDP());
    }
}