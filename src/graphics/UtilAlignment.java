package graphics;

import java.awt.Dimension;
import java.awt.Point;

public class UtilAlignment
{
	public static Point getPosAt(Point pos, Align alignment, Align newAlignment, Dimension size)
	{
		Point topLeft = getTopLeft(pos, alignment, size) ;
		Point offset = offsetForAlignment(newAlignment, size) ;
        return new Point(topLeft.x - offset.x, topLeft.y - offset.y) ;
	}

	public static Point getTopLeft(Point pos, Align alignment, Dimension size)
	{
		if (size == null) { System.out.println("Warn: getPosAt with null size!") ; return new Point() ;}
		
		Point offset = offsetForAlignment(alignment, size) ;

        return new Point(pos.x + offset.x, pos.y + offset.y) ;
	}

	public static Point offsetForAlignment(Align alignment, Dimension size)
	{
		return AlignmentCalc.offsetForAlignment(alignment, size) ;
	}
}