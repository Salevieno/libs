package charts;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class Dataset
{
	private final List<Double> xData ;
	private final List<Double> yData ;
	
	public Dataset()
	{
		xData = new ArrayList<>() ;
		yData = new ArrayList<>() ;
	}
	
	public void addPoint(double x, double y)
	{		
		xData.add(x) ;
		yData.add(y) ;
	}
	
	public void addPoint(int x, int y) { addPoint((double) x, (double) y) ;}
	public void addPoints(List<Point> points)
	{
		if (points == null) { return ;}
		if (points.isEmpty()) { return ;}

		for (Point p : points)
		{
			addPoint(p.getX(), p.getY()) ;
		}
	}

	public void addPointUpToSize(int x, int y, int maxSize)
	{
		if (!xData.isEmpty() && maxSize <= xData.size())
		{
			xData.remove(0) ;
			yData.remove(0) ;
		}

		addPoint(x, y) ;
	}
	
	public void addYData(double y) { addPoint((double) xData.size(), y) ;}
	
	public void addYDataUpToSize(double y, int maxSize)
	{
		if (maxSize <= xData.size())
		{
			xData.remove(0) ;
			yData.remove(0) ;
		}

		addYData(y) ;
	}
	
	public void addYData(List<Double> y)
	{
		if (y == null) { return ;}
		if (y.isEmpty()) { return ;}

		for (int i = 0 ; i <= y.size() - 1 ; i += 1)
		{
			addPoint((double) i, y.get(i)) ;
		}
	}

    public int size() { return this.yData.size() ;}
	public List<Double> getX() { return xData ;}
	public List<Double> getY() { return yData ;}
	public void setX(List<Double> xData) 
	{ 
		this.xData.clear();
		this.xData.addAll(xData) ;
	}
	public void setY(List<Double> yData) 
	{ 
		this.yData.clear();
		this.yData.addAll(yData) ;
	}

	@Override
	public String toString() {
		return "Dataset [xData=" + xData + ", yData=" + yData + ", size()=" + size() + "]";
	}
}
