package charts;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import graphics.Align;
import graphics.DrawPrimitives;
import graphics.UtilAlignment;

public class Chart
{
	private String title ;
	private Color titleColor ;
    private ChartType type;
	private Point pos ;
	private Align align ;
	private int size ;
	private List<Dataset> data ;
    private boolean dynamicY;
	private int qtdStepsX ;
	private int qtdStepsY ;
    private double minX;
    private double minY;
    private double maxX;
    private double maxY;
	private boolean displayXAxisValues ;
	private boolean displayYAxisValues ;
    private Color gridColor;
	private Color axisColor ;
	private Color bgColor ;
	private List<Color> dataSetColor ;
    private List<Color> dataSetContourColor;

	private static final int STD_SIZE = 100 ;
	private static final Color STD_TITLE_COLOR = Color.black ;
	private static final Color STD_AXIS_COLOR = Color.black ;
	private static final Color STD_GRID_COLOR = new Color(200, 200, 200, 100) ;
	private static final Color STD_BG_COLOR = Color.white ;
	public static final List<Color> STD_DATA_COLORS ;
	private static final Font textFont ;
	
	static
	{
		STD_DATA_COLORS = Arrays.asList(Color.cyan, Color.green) ;
		textFont = new Font("SansSerif", Font.BOLD, 10) ;
	}
	
	public Chart(ChartType type, Point pos, Align align, String title, int size, int qtdStepsX, int qtdStepsY, Color titleColor, Color axisColor, Color bgColor, List<Dataset> data, List<Color> dataSetColor, List<Color> dataSetContourColor)
	{
        this.pos = pos;
		this.align = align;
        this.type = type;
        this.title = title;
        this.size = size;
        this.titleColor = titleColor;
		this.gridColor = STD_GRID_COLOR;
        this.axisColor = axisColor;
		this.bgColor = bgColor;
        this.data = data;
        this.dataSetColor = dataSetColor;
        this.dataSetContourColor = dataSetContourColor;
        this.minX = 0.0;
        this.minY = 0.0;
        this.maxX = 1.0;
        this.maxY = 1.0;
		this.displayXAxisValues = true ;
		this.displayYAxisValues = true ;
		this.qtdStepsX = qtdStepsX ;
		this.qtdStepsY = qtdStepsY ;
        this.dynamicY = false;
    }
	
	public Chart(ChartType type, Point pos, Align align, String title, int size, Color titleColor, Color axisColor, Color bgColor, List<Dataset> data, List<Color> dataSetColor, List<Color> dataSetContourColor)
	{
		this(type, pos, align, title, size, 10, 10, titleColor, axisColor, bgColor, data, dataSetColor, dataSetContourColor) ;
    }

	public Chart(ChartType type, Point pos, Align align, String title, int size, Color titleColor, Color axisColor, List<Dataset> data, List<Color> dataSetColor, List<Color> dataSetContourColor)
	{
        this(type, pos, align, title, size, STD_TITLE_COLOR, STD_AXIS_COLOR, STD_BG_COLOR, data, dataSetColor, dataSetContourColor) ;
    }

    public Chart(ChartType type, Point pos, Align align, String title, int size, Color titleColor, Color axisColor, List<Color> dataSetColor, List<Color> dataSetContourColor)
	{
        this(type, pos, align, title, size, titleColor, axisColor, STD_BG_COLOR, new ArrayList<Dataset>(), dataSetColor, dataSetContourColor);
    }

    public Chart(ChartType type, Point pos, Align align, String title, int size, List<Color> dataSetColor, List<Color> dataSetContourColor)
	{
        this(type, pos, align, title, size, STD_TITLE_COLOR, STD_AXIS_COLOR, dataSetColor, dataSetContourColor);
    }

    public Chart(ChartType type, Point pos, Align align, String title, int size, Color dataSetColor)
	{
        this(type, pos, align, title, size, STD_TITLE_COLOR, STD_AXIS_COLOR, Arrays.asList(dataSetColor), Arrays.asList(dataSetColor));
    }

    public Chart(ChartType type, Point pos, Align align, String title, int size)
	{
        this(type, pos, align, title, size, STD_TITLE_COLOR, STD_AXIS_COLOR, STD_DATA_COLORS, null);
    }

    public Chart(Point pos, Align align, String title, int size)
	{
        this(ChartType.point, pos, align, title, size, STD_TITLE_COLOR, STD_AXIS_COLOR, STD_DATA_COLORS, null);
    }

    public Chart(Point pos, Align align, int size)
	{
        this(ChartType.point, pos, align, "", size, STD_TITLE_COLOR, STD_AXIS_COLOR, STD_DATA_COLORS, null);
    }

    public Chart(Point pos, Align align)
	{
        this(ChartType.point, pos, align, "", STD_SIZE, STD_TITLE_COLOR, STD_AXIS_COLOR, STD_DATA_COLORS, null);
    }

	public void addDataset(Dataset newDataset)
	{
		if (newDataset == null) { return ;}
		
		data.add(newDataset) ;
		
		if (newDataset.getY().isEmpty()) { return ;}

		minX = Collections.min(newDataset.getX()) ;
		minY = Collections.min(newDataset.getY()) ;
		maxX = Collections.max(newDataset.getX()) ;
		maxY = Collections.max(newDataset.getY()) ;
	}
	
	public void addDatasets(List<Dataset> newDatasets)
	{
		if (newDatasets == null) { return ;}
		if (newDatasets.isEmpty()) { return ;}
		
		newDatasets.forEach(dataset -> addDataset(dataset)) ;
	}

	public void updateDataset(Dataset newDataset)
	{
		if (newDataset == null) { return ;}
		
		data.set(data.indexOf(newDataset), newDataset) ;
		
		if (!dynamicY) { return ;}

		maxY = Collections.max(newDataset.getY()) ;
	}
	
	public void updateMaxY()
	{
		if (data == null) { return ;}
		if (data.isEmpty()) { return ;}
		
		maxY = data.stream()
               .flatMap(dataset -> dataset.getY().stream())
               .max(Double::compare)
               .orElse(0.0);
	}
	
	public void displayData(Align align, DrawPrimitives DP)
	{
		if (data == null) { return ;}
		if (data.isEmpty()) { return ;}
		
		for (int i = 0 ; i <= data.size() - 1 ; i += 1)
		{
			Color color = i <= dataSetColor.size() - 1 ? dataSetColor.get(i) : Color.white ;
			displayDataset(data.get(i), color, null, DP) ;
		}
	}
	
	public void displayDatasetLine(Dataset dataset, Color color, DrawPrimitives DP)
	{
		List<Integer> xPos = new ArrayList<>() ;
		List<Integer> yPos = new ArrayList<>() ;
		Point chartBottomLeft = UtilAlignment.getPosAt(pos, align, Align.bottomLeft, new Dimension(size, size)) ;
		for (int i = 0; i <= dataset.size() - 1; i += 1)
		{
			if (2 <= dataset.getY().size())
			{
				// TODO corrigir x scaling
				xPos.add(chartBottomLeft.x + size * i / (dataset.getY().size() - 1)) ;
			}
			else
			{
				xPos.add(chartBottomLeft.x + size * i) ;
			}
			yPos.add((chartBottomLeft.y - (int) (size * dataset.getY().get(i) / maxY))) ;
		}
		DP.drawPolyLine(xPos, yPos, 2, color);
	}

	private List<Double> scaleData(List<Double> values, double min, double max, double range)
	{
		List<Double> scaledValues = new ArrayList<>();
		for (int i = 0; i <= values.size() - 1; i += 1)
		{
			scaledValues.add((values.get(i) - min) * range / (max - min));
		}
		return scaledValues;
	}

	private List<Integer> translateData(List<Double> scaledValues, int startPos, boolean flipAxis)
	{
		List<Integer> translatedValues = new ArrayList<>();
		int mult = flipAxis ? -1 : 1 ;
		for (int i = 0; i <= scaledValues.size() - 1; i += 1)
		{
			translatedValues.add(startPos + mult * (int)(double)(scaledValues.get(i))) ;
		}
		return translatedValues;
	}

	private void displayDataPoints(List<Integer> xScaled, List<Integer> yScaled, Color color, Color contourColor, DrawPrimitives DP)
	{
		int pointSize = size / 20 ;
		for (int i = 0; i <= xScaled.size() - 1; i += 1)
		{
			DP.drawCircle(new Point(xScaled.get(i), yScaled.get(i)), pointSize, color, contourColor);
		}
	}
	
	private void displayRadarPoints(List<Double> xScaled, List<Double> yScaled, Color color, Color contourColor, DrawPrimitives DP)
	{
		int pointSize = size / 20 ;
		Point chartCenter = UtilAlignment.getPosAt(pos, align, Align.center, new Dimension(size, size)) ;

		for (int i = 0; i <= xScaled.size() - 1; i += 1)
		{
			double angle = xScaled.get(i) ;
			// TODO otimizar, reutilizar métodos de scale and translate
			DP.drawCircle(new Point(chartCenter.x + (int)(yScaled.get(i) * Math.cos(angle)), chartCenter.y - (int)(yScaled.get(i) * Math.sin(angle))), pointSize, color, contourColor);
		}
	}

	public void displayDataset(Dataset dataset, Color color, Color contourColor, DrawPrimitives DP)
	{
		Point chartBottomLeft = UtilAlignment.getPosAt(pos, align, Align.bottomLeft, new Dimension(size, size)) ;
        List<Integer> xScaled = translateData(scaleData(dataset.getX(), minX, maxX, size), chartBottomLeft.x, false) ;
		List<Integer> yScaled = translateData(scaleData(dataset.getY(), minY, maxY, size), chartBottomLeft.y, true) ;
        switch (type)
		{
            case point:
				displayDataPoints(xScaled, yScaled, color, contourColor, DP);
				return ;

            case line:
				DP.drawPolyLine(xScaled, yScaled, 2, color);
                return;

			case radar:
				displayRadarPoints(scaleData(dataset.getX(), minX, maxX, 2*Math.PI - 2*Math.PI/dataset.size()), scaleData(dataset.getY(), minY, maxY, size / 2.0), color, contourColor, DP);
				return ;
        }
    }

	public void displayRectangularGrid(Point chartPos, Align align, Point finalPos, int qtdStepsX, int qtdStepsY, Color gridColor, DrawPrimitives DP)
	{
		int stroke = 1;
		Point chartOrigin = UtilAlignment.getPosAt(pos, align, Align.bottomLeft, new Dimension(size, size)) ;
		Dimension gridSize = new Dimension(finalPos.x - chartPos.x, chartPos.y - finalPos.y);

		// horizontal lines
		for (int i = 0; i <= qtdStepsY; i += 1)
		{
			Color color = gridColor ;
			if (i % 5 == 0)
			{
				color = new Color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), 255) ;
				displayYAxisData(chartOrigin, (minY + i * (maxY - minY) / qtdStepsY), align, DP);
			}
			Point hPoint1 = new Point(chartOrigin.x, chartOrigin.y - i * gridSize.height / qtdStepsY);
			Point hPoint2 = new Point(chartOrigin.x + gridSize.width, chartOrigin.y - i * gridSize.height / qtdStepsY);
			DP.drawLine(hPoint1, hPoint2, stroke, color);
		}

		// vertical lines
		for (int i = 0; i <= qtdStepsX; i += 1)
		{
			Color color = gridColor ;
			if (i % 5 == 0)
			{
				color = new Color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), 255) ;
				displayXAxisData(chartOrigin, (minX + i * (maxX - minX) / qtdStepsX), align, DP);
			}
			Point vPoint1 = new Point(chartOrigin.x + i * gridSize.width / qtdStepsX, chartOrigin.y);
			Point vPoint2 = new Point(chartOrigin.x + i * gridSize.width / qtdStepsX, chartOrigin.y - gridSize.height);
			DP.drawLine(vPoint1, vPoint2, stroke, color);
		}
	}

	public void displayCircularGrid(Point chartPos, int qtdStepsY, Color gridColor, DrawPrimitives DP)
	{
		int stroke = 1;
		int radiusStep = size / qtdStepsY ;
		Point chartCenter = UtilAlignment.getPosAt(pos, align, Align.center, new Dimension(size, size)) ;
		for (int i = 0; i <= qtdStepsY - 1; i += 1)
		{
			Color color = gridColor ;
			if ((i + 1) % 2 == 0)
			{
				color = new Color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue(), 255) ;
			}
			DP.drawCircle(chartCenter, (i + 1) * radiusStep, stroke, null, color) ;
		}
		displayRadialYAxisData(chartCenter, maxY, align, DP);
	}

	public void displayGrid(Point chartPos, Align align, Point finalPos, int qtdStepsX, int qtdStepsY, Color gridColor, DrawPrimitives DP)
	{
		if (type == ChartType.radar)
		{
			displayCircularGrid(chartPos, qtdStepsY, gridColor, DP) ;
			return ;
		}

		displayRectangularGrid(chartPos, align, finalPos, qtdStepsX, qtdStepsY, gridColor, DP) ;
	}

	private void displayBackground(Align align, ChartType type, DrawPrimitives DP)
	{
		int padding = 50 ;
		Point chartCenter = UtilAlignment.getPosAt(pos, align, Align.center, new Dimension(size, size)) ;

		if (type == ChartType.radar)
		{
			padding = 20 ;
			DP.drawCircle(chartCenter, size + padding, bgColor, null) ;
			return ;
		}

		DP.drawRoundRect(chartCenter, Align.center, new Dimension(size + padding, size + padding), bgColor, false) ;
	}

	private void displayTitle(Align align, DrawPrimitives DP)
	{
		int paddingX = 10 ;
		int paddingY = 10 ;
		Point chartCenter = UtilAlignment.getPosAt(pos, align, Align.center, new Dimension(size, size)) ;
		Point textCenter = new Point (chartCenter.x + 2, (int) (chartCenter.y - size / 2 - 18)) ;
		Color color = new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), 200) ;
		DP.drawRoundRect(textCenter, Align.center, new Dimension(size + paddingX, textFont.getSize() + paddingY), color, false) ;
		DP.drawText(textCenter, Align.center, 0, title, textFont, titleColor);
	}

	private void displayRadialYAxisData(Point chartOrigin, double value, Align align, DrawPrimitives DP)
	{
		Point valuePos = translate(chartOrigin, -2, (int) (-value * (size / 2.0) / maxY)) ;
		DP.drawText(valuePos, Align.centerRight, 0, String.valueOf(round(value, 0)), textFont, Color.black);
	}

	private void displayYAxisData(Point chartOrigin, double value, Align align, DrawPrimitives DP)
	{
		Point valuePos = translate(chartOrigin, -2, (int) (-(value - minY) * size / (maxY - minY))) ;
		DP.drawText(valuePos, Align.centerRight, 0, String.valueOf(round(value, 0)), textFont, Color.black);
	}

	private void displayXAxisData(Point chartOrigin, double value, Align align, DrawPrimitives DP)
	{
		Point valuePos = translate(chartOrigin, (int) ((value - minX) * size / (maxX - minX)), 2) ;
		DP.drawText(valuePos, Align.topCenter, 0, String.valueOf(round(value, 0)), textFont, Color.black);
	}

	private void displayAxis(Align align, DrawPrimitives DP)
	{
		int stroke = 1 + size / 100 ;
		int arrowSize = 4 + 2 * stroke;
		Point chartOrigin = UtilAlignment.getPosAt(pos, align, Align.bottomLeft, new Dimension(size, size)) ;
		Point xArrowPos = new Point (chartOrigin.x + size, chartOrigin.y) ;
		Point yArrowPos = new Point (chartOrigin.x, chartOrigin.y - size) ;

		if (type == ChartType.radar)
		{
			Point chartCenter = UtilAlignment.getPosAt(pos, align, Align.center, new Dimension(size, size)) ;
			yArrowPos = new Point (chartCenter.x, chartCenter.y - size / 2) ;
			DP.drawLine(chartCenter, yArrowPos, stroke, axisColor);
			drawArrow(yArrowPos, arrowSize, 90, false, 0.4 * arrowSize, axisColor, DP);

			return ;
		}

		DP.drawLine(chartOrigin, yArrowPos, stroke, axisColor);
		DP.drawLine(chartOrigin, xArrowPos, stroke, axisColor);
		drawArrow(yArrowPos, arrowSize, 90, false, 0.4 * arrowSize, axisColor, DP);
		drawArrow(xArrowPos, arrowSize, 0, false, 0.4 * arrowSize, axisColor, DP);
	}

	public void drawArrow(Point baseCenter, int size, double angle, boolean fill, double tipSize, Color color, DrawPrimitives DP)
	{
		double tipAngle = Math.PI * 50 / 180.0 ;
		double h = size * Math.cos(tipAngle / 2.0) ;
		double b = size * Math.sin(tipAngle / 2.0) ;
		Point p1 = translate(baseCenter, 0, (int)-b) ;
		Point p2 = translate(baseCenter, (int)h, 0) ;
		Point p3 = translate(baseCenter, 0, (int)b) ;
		DP.drawPolygon(new int[] { p1.x, p2.x, p3.x }, new int[] { p1.y, p2.y, p3.y }, baseCenter, angle, 1, color);
	}

	private static Point translate(Point originalPoint, int dx, int dy)
	{
		Point newPoint = new Point(originalPoint);
		newPoint.translate(dx, dy);
		return newPoint ;
	}

	private static double round(double num, int decimals)
	{
		return BigDecimal.valueOf(num).setScale(decimals, RoundingMode.HALF_EVEN).doubleValue() ;
	}
	
	public void display(DrawPrimitives DP)
	{
		if (hasBackground())
		{
			displayBackground(align, type, DP) ;
		}
		if (hasGrid())
		{
			displayGrid(pos, align, new Point (pos.x + size, pos.y - size), qtdStepsX, qtdStepsY, gridColor, DP);
		}
		displayTitle(align, DP) ;
		displayAxis(align, DP) ;
		displayData(align, DP) ;
	}

	public boolean hasBackground() { return bgColor != null ;}
	public boolean hasGrid() { return gridColor != null ;}
	
	public Point getPos() { return this.pos ;}
    public String getTitle() { return this.title ;}
    public int getSize() { return this.size ;}
    public Color getTitleColor() { return this.titleColor ;}
    public Color getGridColor() { return this.gridColor ;}
    public Color getAxisColor() { return this.axisColor ;}
    public ChartType getType() { return this.type ;}
	public double getMinX() { return this.minX ;}
	public double getMinY() { return this.minY ;}
    public double getMaxX() { return this.maxX ;}
    public double getMaxY() { return this.maxY ;}
	public int getQtdStepsX() { return this.qtdStepsX ;}
	public int getQtdStepsY() { return this.qtdStepsY ;}
	public boolean isDisplayXAxisValues() { return displayXAxisValues; }
	public boolean isDisplayYAxisValues() { return displayYAxisValues; }
	public boolean isDynamicY() { return this.dynamicY ;}
	public Color getBgColor() { return this.bgColor ;}
    public List<Dataset> getData() { return this.data ;}
    public double getMaxYEver() { return this.maxY ;}
    public List<Color> getDataSetColor() { return this.dataSetColor ;}
    public List<Color> getDataSetContourColor() { return this.dataSetContourColor ;}
    public static Font getTextfont() { return textFont ;}
    public void setPos(Point pos) { this.pos = pos ;}
    public void setTitle(String title) { this.title = title ;}
    public void setSize(int size) { this.size = size ;}
    public void setTitleColor(Color titleColor) { this.titleColor = titleColor ;}
    public void setGridColor(Color gridColor) { this.gridColor = gridColor ;}
    public void setAxisColor(Color axisColor) { this.axisColor = axisColor ;}
    public void setDynamicY(boolean dynamicY) { this.dynamicY = dynamicY ;}
	public void setMinX(double minX) { this.minX = minX ;}
	public void setMinY(double minY) { this.minY = minY ;}
    public void setMaxX(double maxX) { this.maxX = maxX ;}
    public void setMaxY(double maxY) { this.maxY = maxY ;}
	public void setDisplayXAxisValues(boolean displayXAxisValues) { this.displayXAxisValues = displayXAxisValues ;}
	public void setDisplayYAxisValues(boolean displayYAxisValues) { this.displayYAxisValues = displayYAxisValues ;}
	public void setQtdStepsX(int qtdStepsX) { this.qtdStepsX = qtdStepsX ;}
	public void setQtdStepsY(int qtdStepsY) { this.qtdStepsY = qtdStepsY ;}
	public void setBgColor(Color bgColor) { this.bgColor = bgColor ;}
    public void setData(List<Dataset> data) { this.data = data ;}
    public void setDataSetColor(List<Color> dataSetColor) { this.dataSetColor = dataSetColor ;}
    public void setDataSetContourColor(List<Color> dataSetContourColor) { this.dataSetContourColor = dataSetContourColor ;}
}
