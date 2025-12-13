package graphics;

import java.awt.Dimension;
import java.awt.Point;

public class AlignmentCalc
{    
	public static Point offsetForAlignment(Align alignment, Dimension size)
	{
		if (size == null) { System.out.println("Warn: offsetForAlignment called with null size!") ; return new Point() ;}

		return switch (alignment)
		{
			case topLeft -> new Point(0, 0) ;
			case topCenter -> new Point(-size.width / 2, 0) ;
			case topRight -> new Point(-size.width, 0) ;
			case centerLeft -> new Point(0, -size.height / 2) ;
			case center -> new Point(-size.width / 2, -size.height / 2) ;
			case centerRight -> new Point(-size.width, -size.height / 2) ;
			case bottomLeft -> new Point(0, -size.height) ;
			case bottomCenter -> new Point(-size.width / 2, -size.height) ;
			case bottomRight -> new Point(-size.width, -size.height) ;
		};
	}
}
