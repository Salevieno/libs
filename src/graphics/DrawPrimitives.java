package graphics;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Line2D;
import java.util.List;

public class DrawPrimitives
{
	private Graphics2D graphs ;
	
	public static double stdAngle = 0.0 ;
	public static double stdAlpha = 1.0;
	public static int stdStroke = 1;
	public static Font stdFont = new Font("Comics", Font.BOLD, 13) ;
	private static final String version = "1.2.1" ;

	public String getVersion() { return version ;}
	public FontMetrics getFontMetrics(Font font) { return graphs.getFontMetrics(font) ;}
	public double getStdAngle() { return stdAngle ;}
	public double getStdAlpha() { return stdAlpha ;}
	public void setGraphics(Graphics2D graph2D) { this.graphs = graph2D ;}
	public void setStdAngle(double newAngle) { stdAngle = newAngle ;}
	public void setStdAlpha(double newAlpha) { stdAlpha = newAlpha ;}
	public void setStdFont(Font newFont) { stdFont = newFont ;}
	public void setStdStroke(int newStroke) { stdStroke = newStroke ;}
	
	public void incStdAngle(double amount) { stdAngle += amount ;}
	public void incStdAlpha(double amount) { stdAlpha += amount ;}
	
	public int textLength(String text, Font font)
	{
		FontMetrics metrics = graphs.getFontMetrics(font) ;
		return metrics.stringWidth(text) ;
	}
	
	public int textAscent(Font font)
	{
		FontMetrics metrics = graphs.getFontMetrics(font);
    	return metrics.getAscent() ;
	}

	public int textAscentAndDescent(Font font)
	{
		FontMetrics metrics = graphs.getFontMetrics(font);
    	return metrics.getAscent() + metrics.getDescent() ;
	}

	public int textHeight(Font font)
	{
		FontMetrics metrics = graphs.getFontMetrics(font);
    	return metrics.getHeight() ;
	}
	
	
	public void drawText(Point pos, Align align, double angle, String text, Font font, Color color, double alpha)
	{
		// by default starts at the left bottom
		Dimension size = new Dimension(textLength(text, font), textHeight(font)) ;
		Point offset = AlignmentCalc.offsetForAlignment(align, size) ;
		AffineTransform backup = graphs.getTransform() ;		
		
		graphs.transform(AffineTransform.getRotateInstance(-angle * Math.PI / 180, pos.x, pos.y)) ;

		graphs.setComposite(AlphaComposite.SrcOver.derive((float) alpha)) ;
		graphs.setColor(color) ;
		graphs.setFont(font) ;
		graphs.drawString(text, pos.x + offset.x, pos.y + offset.y + textAscent(font)) ;
        
		graphs.setTransform(backup) ;
	}
	public void drawText(Point pos, Align align, String text, Font font, Color color, double alpha)
	{
		drawText(pos, align, stdAngle, text, font, color, alpha) ;
	}
	public void drawText(Point pos, Align align, double angle, String text, Font font, Color color)
	{
		drawText(pos, align, angle, text, font, color, 1.0) ;
	}
	public void drawText(Point pos, Align align, String text, Font font, Color color)
	{
		drawText(pos, align, stdAngle, text, font, color, 1.0) ;
	}
	public void drawText(Point pos, Align align, String text, Color color)
	{
		drawText(pos, align, stdAngle, text, stdFont, color) ;
	}
	
	
	public void drawBufferedText(Point pos, Align align, double angle, String text, Font font, Color color, Color outlineColor, float outlineWidth, double alpha)
	{
		// Calcula tamanho e offset
		Dimension size = new Dimension(textLength(text, font), textAscent(font));
		Point offset = AlignmentCalc.offsetForAlignment(align, size);
		AffineTransform backup = graphs.getTransform();

		// Aplica rotação
		graphs.transform(AffineTransform.getRotateInstance(-angle * Math.PI / 180, pos.x, pos.y));

		// Aplica transparência
		graphs.setComposite(AlphaComposite.SrcOver.derive((float) alpha)) ;

		// Converte o texto em Shape
		FontRenderContext frc = graphs.getFontRenderContext();
		TextLayout layout = new TextLayout(text, font, frc);
		Shape outline = layout.getOutline(AffineTransform.getTranslateInstance(pos.x + offset.x, pos.y + offset.y + size.height));

		// Desenha o contorno (buffer)
		graphs.setStroke(new BasicStroke(outlineWidth));
		graphs.setColor(outlineColor);
		graphs.draw(outline);

		// Preenche o texto
		graphs.setColor(color);
		graphs.fill(outline);

		// Restaura transformações
		graphs.setTransform(backup);
	}
	public void drawBufferedText(Point pos, Align align, String text, Font font, Color color, Color outlineColor, float outlineWidth, double alpha)
	{
		drawBufferedText(pos, align, stdAngle, text, font, color, outlineColor, outlineWidth, alpha) ;
	}
	public void drawBufferedText(Point pos, Align align, double angle, String text, Font font, Color color, Color outlineColor, float outlineWidth)
	{
		drawBufferedText(pos, align, angle, text, font, color, outlineColor, outlineWidth, 1.0) ;
	}
	public void drawBufferedText(Point pos, Align align, String text, Font font, Color color, Color outlineColor, float outlineWidth)
	{
		drawBufferedText(pos, align, stdAngle, text, font, color, outlineColor, outlineWidth, 1.0) ;
	}
	public void drawLine(Point p1, Point p2, int stroke, Color color)
	{
		graphs.setColor(color) ;
		graphs.setStroke(new BasicStroke(stroke)) ;
		
		graphs.drawLine(p1.x, p1.y, p2.x, p2.y) ;
		
		graphs.setStroke(new BasicStroke(stdStroke)) ;
	}
	public void drawLine(Point p1, Point p2, Color color)
	{
		drawLine(p1, p2, stdStroke, color) ;
	}
	
	public void drawArc(Point center, int diameter, int stroke, int startAngle, int endAngle, Color color, Color contourColor)
	{
		graphs.setColor(color) ;
		graphs.setStroke(new BasicStroke(stroke)) ;
		if (color != null)
		{
			graphs.fillArc(center.x - diameter / 2, center.y - diameter / 2, diameter, diameter, startAngle, endAngle) ;
		}
		if (contourColor != null)
		{
			graphs.setColor(contourColor) ;
			graphs.drawArc(center.x - diameter / 2, center.y - diameter / 2, diameter, diameter, startAngle, endAngle) ;
		}
		graphs.setStroke(new BasicStroke(stdStroke)) ;
	}
	public void drawAnnularSector(Point center, double innerRadius, double outerRadius, double startAngle, double arcAngle, int stroke, Color fillColor, Color borderColor)
	{
		Arc2D outerArc = new Arc2D.Double(center.x - outerRadius, center.y - outerRadius, 2 * outerRadius, 2 * outerRadius, startAngle, arcAngle, Arc2D.PIE);
		Arc2D innerArc = new Arc2D.Double(center.x - innerRadius, center.y - innerRadius, 2 * innerRadius, 2 * innerRadius, startAngle, arcAngle, Arc2D.PIE);
		Arc2D.Double outerArcBorder = new Arc2D.Double(center.x - outerRadius, center.y - outerRadius, 2 * outerRadius, 2 * outerRadius, startAngle, arcAngle, Arc2D.OPEN) ;
		Arc2D.Double innerArcBorder = new Arc2D.Double(center.x - innerRadius, center.y - innerRadius, 2 * innerRadius, 2 * innerRadius, startAngle, arcAngle, Arc2D.OPEN) ;
		Area annularSector = new Area(outerArc);
		annularSector.subtract(new Area(innerArc));		

		graphs.setStroke(new BasicStroke(stroke));
		// Preenche o setor anular
		if (fillColor != null)
		{
			graphs.setColor(fillColor);
			graphs.fill(annularSector);
		}

		// Desenha a borda externa
		if (borderColor != null)
		{
			graphs.setColor(borderColor);
			graphs.draw(outerArcBorder);
		}

		// Desenha a borda interna
		graphs.draw(innerArcBorder);

		// Desenha as linhas dos ângulos
		double radStart = Math.toRadians(startAngle);
		double radEnd = Math.toRadians(startAngle + arcAngle);
		graphs.draw(new Line2D.Double(
			center.x + innerRadius * Math.cos(radStart), center.y - innerRadius * Math.sin(radStart),
			center.x + outerRadius * Math.cos(radStart), center.y - outerRadius * Math.sin(radStart)
		));
		graphs.draw(new Line2D.Double(
			center.x + innerRadius * Math.cos(radEnd), center.y - innerRadius * Math.sin(radEnd),
			center.x + outerRadius * Math.cos(radEnd), center.y - outerRadius * Math.sin(radEnd)
		));

		graphs.setStroke(new BasicStroke(stdStroke));
	}
	public void drawPolyLine(int[] x, int[] y, int stroke, Color color)
	{
		graphs.setColor(color) ;
		graphs.setStroke(new BasicStroke(stroke)) ;
		graphs.drawPolyline(x, y, x.length) ;
		graphs.setStroke(new BasicStroke(stdStroke)) ;
	}
	public void drawPolyLine(int[] x, int[] y, Color color)
	{
		drawPolyLine(x, y, stdStroke, color) ;
	}
	public void drawPolyLine(List<Integer> x, List<Integer> y, int stroke, Color color)
	{
		drawPolyLine(x.stream().mapToInt(Integer::intValue).toArray(), y.stream().mapToInt(Integer::intValue).toArray(), stroke, color) ;
	}
	public void drawPolyLine(List<Integer> x, List<Integer> y, Color color)
	{
		drawPolyLine(x, y, stdStroke, color) ;
	}

	public void drawRect(Point pos, Align align, Dimension size, int stroke, Color color, Color contourColor, double alpha)
	{
		// Rectangle by default starts at the left top
		Point offset = AlignmentCalc.offsetForAlignment(align, size) ;
		graphs.setStroke(new BasicStroke(stroke)) ;
		graphs.setComposite(AlphaComposite.SrcOver.derive((float) alpha)) ;
		if (color != null)
		{
			graphs.setColor(color) ;
			graphs.fillRect(pos.x + offset.x, pos.y + offset.y, size.width, size.height) ;
		}
		if (contourColor != null)
		{
			graphs.setColor(contourColor) ;
			graphs.drawRect(pos.x + offset.x, pos.y + offset.y, size.width, size.height) ;
		}
		graphs.setComposite(AlphaComposite.SrcOver.derive((float) 1.0)) ;
		graphs.setStroke(new BasicStroke(stdStroke)) ;
	}
	public void drawRect(Point pos, Align align, Dimension size, int stroke, Color color, Color contourColor)
	{
		drawRect(pos, align, size, stdStroke, color, contourColor, 1.0) ;
	}
	public void drawRect(Point pos, Align align, Dimension size, Color color, Color contourColor)
	{
		drawRect(pos, align, size, stdStroke, color, contourColor) ;
	}

	public void drawGradRoundRect(Point pos, Align align, Dimension size, int stroke, int arcW, int arcH, Color botColor, Color topColor, Color contourColor, boolean contour)
	{
		// Round rectangle by default starts at the left top
		Point offset = AlignmentCalc.offsetForAlignment(align, size) ;
		int[] corner = new int[] {pos.x + offset.x, pos.y + offset.y} ;
		graphs.setStroke(new BasicStroke(stroke)) ;
		if (topColor != null & botColor != null)
		{
		    GradientPaint gradient = new GradientPaint(corner[0], corner[1], topColor, corner[0], corner[1] + size.height, botColor) ;
		    graphs.setPaint(gradient) ;
			graphs.fillRoundRect(corner[0], corner[1], size.width, size.height, arcW, arcH) ;
		}
		if (contour)
		{
			graphs.setColor(contourColor) ;
			graphs.drawRoundRect(corner[0], corner[1], size.width, size.height, arcW, arcH) ;
		}
		graphs.setStroke(new BasicStroke(stdStroke)) ;
	}
	public void drawGradRoundRect(Point pos, Align align, Dimension size, int stroke, Color botColor, Color topColor, Color contourColor, boolean contour)
	{
		drawGradRoundRect(pos, align, size, stroke, 10, 10, botColor, topColor, contourColor, contour) ;
	}
	public void drawGradRoundRect(Point pos, Align align, Dimension size, int stroke, Color botColor, Color topColor, boolean contour)
	{
		drawGradRoundRect(pos, align, size, stroke, 10, 10, botColor, topColor, Color.black, contour) ;
	}
	public void drawGradRoundRect(Point pos, Align align, Dimension size, Color botColor, Color topColor, boolean contour)
	{
		drawGradRoundRect(pos, align, size, stdStroke, botColor, topColor, contour) ;
	}
	
	public void drawRoundRect(Point pos, Align align, Dimension size, int stroke, Color fillColor, Color contourColor, boolean contour, int arcWidth, int arcHeight)
	{
		// Round rectangle by default starts at the left top
		Point offset = AlignmentCalc.offsetForAlignment(align, size) ;
		int[] corner = new int[] {pos.x + offset.x, pos.y + offset.y} ;
		graphs.setStroke(new BasicStroke(stroke)) ;
		if (fillColor != null)
		{
		    GradientPaint gradient = new GradientPaint(corner[0], corner[1], fillColor, corner[0], corner[1] + size.height, fillColor) ;
		    graphs.setPaint(gradient) ;
			graphs.fillRoundRect(corner[0], corner[1], size.width, size.height, arcWidth, arcHeight) ;
		}
		if (contour)
		{
			graphs.setColor(contourColor) ;
			graphs.drawRoundRect(corner[0], corner[1], size.width, size.height, arcWidth, arcHeight) ;
		}
		graphs.setStroke(new BasicStroke(stdStroke)) ;
	}
	public void drawRoundRect(Point pos, Align align, Dimension size, int stroke, Color fillColor, Color contourColor, boolean contour)
	{
		drawRoundRect(pos, align, size, stroke, fillColor, contourColor, contour, 10, 10) ;
	}
	public void drawRoundRect(Point pos, Align align, Dimension size, int stroke, Color fillColor, boolean contour)
	{
		drawRoundRect(pos, align, size, stroke, fillColor, Color.black, contour, 10, 10) ;
	}
	public void drawRoundRect(Point pos, Align align, Dimension size, Color fillColor, boolean contour)
	{
		drawRoundRect(pos, align, size, stdStroke, fillColor, Color.black, contour, 10, 10) ;
	}
	
	public void drawCircle(Point center, int diameter, int stroke, Color color, Color contourColor)
	{
		graphs.setColor(color) ;
		graphs.setStroke(new BasicStroke(stroke)) ;
		if (color != null)
		{
			graphs.fillOval(center.x - diameter/2, center.y - diameter/2, diameter, diameter) ;
		}
		if (contourColor != null)
		{
			graphs.setColor(contourColor) ;
			graphs.drawOval(center.x - diameter/2, center.y - diameter/2, diameter, diameter) ;
		}
		graphs.setStroke(new BasicStroke(stdStroke)) ;
	}
	public void drawCircle(Point center, int diameter, Color color, Color contourColor)
	{
		drawCircle(center, diameter, stdStroke, color, contourColor) ;
	}
	public void drawCircle(Point center, int diameter, Color color)
	{
		drawCircle(center, diameter, stdStroke, color, null) ;
	}
	
	public void drawPolygon(int[] x, int[] y, Point rotationPoint, double angle, int stroke, Color color)
	{
		graphs.setColor(color) ;
		graphs.setStroke(new BasicStroke(stroke)) ;
		AffineTransform backup = graphs.getTransform() ;
		graphs.transform(AffineTransform.getRotateInstance(-angle * Math.PI / 180, rotationPoint.x, rotationPoint.y)) ;
		graphs.fillPolygon(x, y, x.length) ;
		graphs.setTransform(backup) ;
		graphs.setStroke(new BasicStroke(stdStroke)) ;
	}
	public void drawPolygon(int[] x, int[] y, int stroke, Color color)
	{
		drawPolygon(x, y, new Point(), 0, stroke, color) ;
	}
	public void drawPolygon(int[] x, int[] y, Color color)
	{
		drawPolygon(x, y, stdStroke, color) ;
	}
	public void drawPolygon(List<Integer> x, List<Integer> y, Color color)
	{
		drawPolygon(x.stream().mapToInt(Integer::intValue).toArray(), y.stream().mapToInt(Integer::intValue).toArray(), stdStroke, color) ;
	}

	public void drawImage(Image image, Point pos, Align align)	
	{
		drawImage(image, pos, stdAngle, Scale.unit, false, false, align, 1) ;
	}
	public void drawImage(Image image, Point pos, Align align, double angle, double alpha)	
	{
		drawImage(image, pos, angle, Scale.unit, false, false, align, alpha) ;
	}
	public void drawImage(Image image, Point pos, Align align, double alpha)
	{
		drawImage(image, pos, stdAngle, Scale.unit, false, false, align, alpha) ;
	}
	public void drawImage(Image image, Point pos, Scale scale, Align align)
	{
		drawImage(image, pos, stdAngle, scale, false, false, align, 1) ;
	}
	public void drawImage(Image image, Point pos, double angle, Scale scale, Align align)
	{
		drawImage(image, pos, angle, scale, false, false, align, 1) ;
	}
	public void drawImage(Image image, Point pos, Scale scale, Align align, double alpha)
	{
		drawImage(image, pos, stdAngle, scale, false, false, align, alpha) ;
	}
	public void drawImage(Image image, Point pos, double angle, Scale scale, Align align, double alpha)
	{
		drawImage(image, pos, angle, scale, false, false, align, alpha) ;
	}
	public void drawImage(Image image, Point pos, Scale scale, boolean flipH, boolean flipV, Align align, double alpha)
	{
		drawImage(image, pos, stdAngle, scale, false, false, align, alpha) ;
	}
	public void drawImage(Image image, Point pos, double angle, Scale scale, boolean flipH, boolean flipV, Align align, double alpha)
	{       
		if (image == null) { System.out.println("Tentando desenhar imagem nula na pos " + pos) ; return ; }
		
		Dimension size = new Dimension((int)(scale.x * image.getWidth(null)), (int)(scale.y * image.getHeight(null))) ;
		size = new Dimension ((!flipH ? 1 : -1) * size.width, (!flipV ? 1 : -1) * size.height) ;
		Point offset = AlignmentCalc.offsetForAlignment(align, size) ;
		AffineTransform backup = graphs.getTransform() ;
		graphs.transform(AffineTransform.getRotateInstance(-angle * Math.PI / 180, pos.x, pos.y)) ;
		graphs.setComposite(AlphaComposite.SrcOver.derive((float) alpha)) ;
		
		graphs.drawImage(image, pos.x + offset.x, pos.y + offset.y, size.width, size.height, null) ;
		
		graphs.setComposite(AlphaComposite.SrcOver.derive((float) 1.0)) ;
        graphs.setTransform(backup) ;
	}

	public void drawSubImage(Image image, int screenWidth, Point pos, Align align)
	{
		drawSubImage(image, screenWidth, pos, stdAngle, Scale.unit, false, false, align, 1) ;
	}
	public void drawSubImage(Image image, int screenWidth, Point pos, Scale scale, Align align)
	{
		drawSubImage(image, screenWidth, pos, stdAngle, scale, false, false, align, 1) ;
	}
	public void drawSubImage(Image image, int screenWidth, Point pos, double angle, Scale scale, Align align)
	{
		drawSubImage(image, screenWidth, pos, angle, scale, false, false, align, 1) ;
	}
	public void drawSubImage(Image image, int screenWidth, Point pos, Scale scale, boolean flipH, boolean flipV, Align align, double alpha)
	{
		drawSubImage(image, screenWidth, pos, stdAngle, scale, flipH, flipV, align, alpha) ;
	}
	public void drawSubImage(Image image, int screenWidth, Point pos, double angle, Scale scale, boolean flipH, boolean flipV, Align align, double alpha)
	{
		if (image == null) { System.out.println("Tentando desenhar imagem nula na pos " + pos) ; return ; }
		
		Dimension size = new Dimension((int)(scale.x * image.getWidth(null)), (int)(scale.y * image.getHeight(null))) ;
		size = new Dimension ((!flipH ? 1 : -1) * size.width, (!flipV ? 1 : -1) * size.height) ;
		Point offset = AlignmentCalc.offsetForAlignment(align, size) ;
		AffineTransform backup = graphs.getTransform() ;
		graphs.transform(AffineTransform.getRotateInstance(-angle * Math.PI / 180, pos.x, pos.y)) ;
		graphs.setComposite(AlphaComposite.SrcOver.derive((float) alpha)) ;
		
		int visibleWidth = Math.min(size.width, screenWidth - (pos.x + offset.x));
		if (0 < visibleWidth)
		{
			graphs.drawImage(image, pos.x + offset.x, pos.y + offset.y, pos.x + offset.x + visibleWidth, pos.y + offset.y + size.height,
							0, 0, visibleWidth, size.height, null);
		}
		
		graphs.setComposite(AlphaComposite.SrcOver.derive((float) 1.0)) ;
        graphs.setTransform(backup) ;
	}
}
