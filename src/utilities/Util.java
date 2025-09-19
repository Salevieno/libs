package utilities;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import graphics.Align;

public abstract class Util
{
	public static Point getMousePos(JPanel panel)
 	{
 		Point panelLocation = new Point(panel.getLocationOnScreen().x, panel.getLocationOnScreen().y) ;
		return new Point(MouseInfo.getPointerInfo().getLocation().x - panelLocation.x, MouseInfo.getPointerInfo().getLocation().y - panelLocation.y) ;
 	}
	
	public static int randomInt(int min, int max) { return ThreadLocalRandom.current().nextInt(min, max + 1) ;}
	
	public static boolean chance(double chance) { return Math.random() <= chance ;}
	
	public static int randomFromChanceList(List<Double> chances)
	{		
		int number = randomInt(0, 100) ;
		
		int cum = 0 ;
		for (int i = 0 ; i <= chances.size() - 1 ; i += 1)
		{
			if (cum <= number && number <= cum + 100 * chances.get(i)) { return i ;}
			cum += 100 * chances.get(i) ;
		}
		
		return chances.size() - 1 ;
	}
	
	public static boolean isNumeric(String str) { try { Double.parseDouble(str); return true; } catch (Exception e) { return false; } }
	
	public static Map<String, String[]> readTextFile(String fileName)
	{
		Map<String, String[]> fileContent = new HashMap<String, String[]>() ;
		
		try
		{	
			FileInputStream fileReader = new FileInputStream (fileName) ;
			InputStreamReader streamReader = new InputStreamReader(fileReader, StandardCharsets.UTF_8) ;
			BufferedReader bufferedReader = new BufferedReader(streamReader) ; 					
			String line = bufferedReader.readLine() ;
			String key = "" ;
			List<String> lineContent = new ArrayList<>() ;
			while (line != null)
			{
				if (line.contains("*"))
				{
					fileContent.put(key, lineContent.toArray(new String[lineContent.size()])) ;
					key = line ;
					lineContent = new ArrayList<>() ;
	            }
				lineContent.add(line) ;
				line = bufferedReader.readLine() ;
			}
			fileContent.put(key, lineContent.toArray(new String[lineContent.size()])) ;
			bufferedReader.close() ;
		}
		catch(FileNotFoundException ex) 
		{
            System.out.println("Unable to find file '" + fileName + "' (text file)") ;                
        }		
		catch(IOException ex) 
		{
            System.out.println("Error reading file '" + fileName + "' (text file)") ;                  
        }
		
		return fileContent ;
	}
	
	public static List<String[]> readcsvFile(String FileName)
	{
		BufferedReader br = null ;
        String line = "" ;
        String separator = "," ;
        List<String[]> fileContent = new ArrayList<String[]>() ;
        try 
        {
            br = new BufferedReader(new InputStreamReader(new FileInputStream(FileName), "UTF-8")) ;
            line = br.readLine() ;
            while ((line = br.readLine()) != null) 
            {
                fileContent.add(line.split(separator)) ;
            }
        } 
        catch (FileNotFoundException e) 
        {
            e.printStackTrace() ;
        }
        catch (IOException e)
        {
            e.printStackTrace() ;
        }
        finally
        {
            if (br == null) { return fileContent ;}
            
            try
            {
                br.close() ;
            }
            catch (IOException e)
            {
                e.printStackTrace() ;
            }
        }
        return fileContent ;
	}

	public static JSONObject readJsonObject(String filePath)
	{
      JSONParser parser = new JSONParser();

      try
      {
		Object object = parser.parse(new FileReader(filePath, StandardCharsets.UTF_8));
		JSONObject jsonObject = (JSONObject)object;          
		return jsonObject ;
      }
      catch (FileNotFoundException fe)
      {
		System.out.println("arquivo do save não encontrado") ;
      }
      catch (Exception e)
      {
		System.out.println("erro ao tentar carregar o save: " + e.getMessage()) ;
      }
      
      return null ;
	}

	public static JSONArray readJsonArray(String filePath)
	{
		JSONParser parser = new JSONParser();
		  try
		  {
			Object object = parser.parse(new FileReader(filePath, StandardCharsets.UTF_8)) ;            
			JSONArray jsonObject = (JSONArray)object;
			return jsonObject ;
		  }
		  catch(FileNotFoundException fe)
		  {
			fe.printStackTrace();
		  }
		  catch(Exception e)
		  {
			e.printStackTrace();
		  }
		  
		  return null ;
	}
	
	public static void writeJson(JSONArray content, String fileName)
	{			
      try (FileWriter file = new FileWriter(fileName + ".json"))
      {
		file.write(content.toJSONString()); 
		file.flush(); 
      }
      catch (IOException e)
      {
		System.out.println("erro ao salvar o json");
      }	      
	}
	
	public static void writeJson(JSONObject content, String fileName)
	{			
      try (FileWriter file = new FileWriter(fileName + ".json"))
      {
		file.write(content.toJSONString()); 
		file.flush(); 
      }
      catch (IOException e)
      {
		System.out.println("erro ao salvar o json");
      }	      
	}	
	
	public static void saveImage(BufferedImage img, String path) throws FileNotFoundException, IOException
    {
		File outputfile = new File(path + ".png") ;
		ImageIO.write(img, "png", outputfile) ;
    }
	
	public static Image loadImage(String filePath)
	{
		// this is not throwing an exception because it's not loading a file, it's creating a new ImageIcon
		Image image = new ImageIcon(filePath).getImage() ;
		if (image.getWidth(null) != -1 & image.getHeight(null) != -1)
		{
			return image ;
		}
		else
		{
			System.out.println("Image not found at " + filePath);
			return null ;
		}
	}
	
	public static BufferedImage toBufferedImage(Image img)
	{
	    if (img instanceof BufferedImage)
	    {
	        return (BufferedImage) img ;
	    }

	    // Create a buffered image with transparency
	    BufferedImage bimage = new BufferedImage(img.getWidth(null), img.getHeight(null), BufferedImage.TYPE_INT_ARGB) ;

	    // Draw the image on to the buffered image
	    Graphics2D bGr = bimage.createGraphics() ;
	    bGr.drawImage(img, 0, 0, null) ;
	    bGr.dispose() ;

	    // Return the buffered image
	    return bimage ;
	}

	public static Dimension getSize(Image image)
	{
		if (image == null) { System.out.println("Warn: getSize called with null image") ; return new Dimension() ;}
		
		return new Dimension(image.getWidth(null), image.getHeight(null));
	}
	
	public static Color getPixelColor(BufferedImage Bufferedimage, Point point)
	{
		int pixel = Bufferedimage.getRGB(point.x, point.y) ; 
		int red = (pixel & 0x00ff0000) >> 16 ;
		int green = (pixel & 0x0000ff00) >> 8 ;
		int blue = pixel & 0x000000ff ;
		return new Color(red, green, blue) ;
	}
	
	public static Color getPixelColor(Image image, Point point) { return getPixelColor(toBufferedImage(image), point) ;}
	
	public static boolean isTransparent(Image image, Point point)
	{
		int pixel = toBufferedImage(image).getRGB(point.x, point.y);
		return pixel >> 24 == 0x00 ;
	}

	public static double randomMult(double amplitude)
	{
		return (double)(Math.max(0, 1 - amplitude + 2 * amplitude * Math.random())) ;
	}

	public static Point calcGrid(int numberItems, int maxNumberRows)
	{
		int nCols = Math.max((int) (Math.ceil(numberItems / (double)maxNumberRows)), 1) ;
		int nRows = numberItems / nCols + 1 ;
		
		return new Point(nRows, nCols) ;
	}
	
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

	public static Point getTopLeft(Point pos, Align alignment, Dimension size)
	{
		if (size == null) { System.out.println("Warn: getPosAt with null size!") ; return new Point() ;}
		
		Point offset =offsetForAlignment(alignment, size) ;

		return translate(pos, offset.x, offset.y) ;
	}
	
	public static int[] arrayWithValuesGreaterThan(int[] OriginalArray, int MinValue)
	{
		int NewArrayLength = 0 ;
		for (int i = 0 ; i <= OriginalArray.length - 1 ; ++i)
		{
			if (MinValue < OriginalArray[i])
			{
				++NewArrayLength ;
			}
		}
		int[] NewArray = new int[NewArrayLength] ;
		int cont = 0 ;
		for (int i = 0 ; i <= OriginalArray.length - 1 ; ++i)
		{
			if (MinValue < OriginalArray[i])
			{
				NewArray[cont] = OriginalArray[i] ;
				++cont ;
			}
		}
		return NewArray ;
	}

	public static Point translate(Point originalPoint, int dx, int dy)
	{
		Point newPoint = new Point(originalPoint);
		return new Point(newPoint.x + dx, newPoint.y + dy) ;
	}	
	public static Point translate(Point pos, Point delta){ return translate(new Point(pos), delta.x, delta.y) ;}
	public static Point translate(Point pos, Dimension delta){ return translate(new Point(pos), delta.width, delta.height) ;}
		
	public static List<String> fitText(String inputstring, int NumberOfChars)
	{
		List<String> newstring = new ArrayList<String>() ;
		int CharsExeeding = 0 ;		
		int i = 0 ;
		int FirstChar = 0 ;
		int LastChar = 0 ;
		do
		{
			int af = Math.min(NumberOfChars, Math.min((i + 1)*NumberOfChars, inputstring.length() - i*NumberOfChars) + CharsExeeding) ;
			FirstChar = i*NumberOfChars - CharsExeeding ;
			LastChar = FirstChar + af ;
			char[] chararray = new char[NumberOfChars] ;
			inputstring.getChars(FirstChar, LastChar, chararray, 0) ;
			if (chararray[LastChar - FirstChar - 1] != ' ' & chararray[LastChar - FirstChar - 1] != '.' & chararray[LastChar - FirstChar - 1] != '?' & chararray[LastChar - FirstChar - 1] != '!' & chararray[LastChar - FirstChar - 1] != '/' & chararray[LastChar - FirstChar - 1] != ':')
			{
				for (int j = chararray.length - 1 ; 0 <= j ; j += -1)
				{
					CharsExeeding += 1 ;
					LastChar += -1 ;
					if (chararray[j] == ' ' | chararray[j] == '.' | chararray[j] == '?' | chararray[j] == '!' | chararray[j] == '/' | chararray[j] == ':')
					{
						int af2 = Math.min(Math.max(0, FirstChar), inputstring.length()) ;
						char[] chararray2 = new char[LastChar - af2] ;
						inputstring.getChars(Math.min(Math.max(0, FirstChar), inputstring.length()), LastChar, chararray2, 0) ;
						newstring.add(String.valueOf(chararray2)) ;
						CharsExeeding += -1 ;
						j = 0 ;
					}
				}
			}
			else
			{
				chararray = new char[LastChar - FirstChar] ;
				inputstring.getChars(FirstChar, LastChar, chararray, 0) ;
				newstring.add(String.valueOf(chararray)) ;
			}
			i += 1 ;
		} while(LastChar != inputstring.length() & i != inputstring.length()) ;
		List<String> newstring2 = new ArrayList<>() ;
		for (int j = 0 ; j <= i - 1 ; j += 1)
		{
			newstring2.add(newstring.get(j)) ;
		}
		return newstring2 ;
	}
	
	public static double round(double num, int decimals)
	{
		return BigDecimal.valueOf(num).setScale(decimals, RoundingMode.HALF_EVEN).doubleValue() ;
	}

	public static boolean arrayContains(String[] Array, String value)
	{
		if (Array != null)
		{
			for (int i = 0 ; i <= Array.length - 1 ; i += 1)
			{
				if (Array[i].equals(value))
				{
					return true ;
				}
			}
		}
		return false ;
	}

	public static boolean arrayContains(int[] Array, int value)
	{
		if (Array != null)
		{
			for (int i = 0 ; i <= Array.length - 1 ; i += 1)
			{
				if (Array[i] == value)
				{
					return true ;
				}
			}
		}
		return false ;
	}
	
	public static Point randomPos(Point minCoord, Dimension range, Dimension step)
	{
		return new Point((int)((range.width*Math.random() + minCoord.x)/step.width)*step.width, (int)((range.height*Math.random() + minCoord.y)/step.height)*step.height) ;
	}
	
	public static double dist1D(int PosA, int PosB) { return Math.abs(PosA - PosB) ;}
	
	public static double dist(Point pos1, Point pos2) { return Math.hypot(pos2.x - pos1.x, pos2.y - pos1.y) ;}
	
	public static double calcAngle(Point center, Point pos)
    {
        if (pos.x == center.x)
        {
            if (center.y == pos.y) { return 0 ;}
            if (center.y <= pos.y) { return Math.PI / 2 ;}
            if (pos.y <= center.y) { return 3 * Math.PI / 2 ;}
        }

        double angle = Math.atan((pos.y - center.y) / (double)(pos.x - center.x)) ;
        if (pos.x <= center.x) { return angle + Math.PI ;}
        if (pos.y <= center.y) { return angle + 2 * Math.PI ;}

        return angle ;
    }
	
	public static double getVectorAngle(double[] vector)
	{
		if (vector[0] == 0)
		{
			return 0 < vector[1] ? Math.PI / 2.0 : -Math.PI / 2.0 ;
		}
		if (0 < vector[0])
		{
			return 0 < vector[1] ? Math.atan(vector[1] / vector[0]) : 2 * Math.PI - Math.atan(vector[1] / vector[0]) ;
		}
		return 0 < vector[1] ? Math.PI - Math.atan(vector[1] / vector[0]) : Math.PI + Math.atan(vector[1] / vector[0]) ;
	}
		
	public static Point getPosAt(Point pos, Align alignment, Align newAlignment, Dimension size)
	{
		Point topLeft = getTopLeft(pos, alignment, size) ;
		Point offset = offsetForAlignment(newAlignment, size) ;
		return translate(topLeft, offset.x, -offset.y) ;
	}
	
	public static double calcOffset(int n, double width, double size, double spacing)
	{
		return (width - n * size - (n - 1) * spacing) / 2 ;
	}
	
	public static int calcGridNumberColumns(int numberCells, int maxNumberRows)
	{
		return Math.max((int) (Math.ceil(numberCells / (double)maxNumberRows)), 1) ;
	}
	
	public static Point calcGridPos(Point topLeft, int cellID, int numberRows, Point spacing)
	{
		return translate(topLeft, spacing.x * (cellID / numberRows), spacing.y * (cellID % numberRows)) ;
	}
	
	/** @return center to center spacing */
	public static double spacing(double width, int n, double size, double offset)
	{		
		if (n <= 0) { return -1 ;}
		if (n == 1)
		{
			return width - 2 * offset ;
		}

		return clearSpacing(width, n, size, offset) + size ;		
	}
	
	/** @return clear spacing */
	public static double clearSpacing(double width, int n, double size, double offset)
	{		
		if (n <= 0) { return -1 ;}
		if (n == 1)
		{
			return width - 2 * offset ;
		}

		return (width - 2 * offset - n * size) / (n - 1) ;		
	}
	
	public static boolean isInside(Point objPos, Point topLeft, Dimension size)
	{
		return (topLeft.x <= objPos.x && objPos.x <= topLeft.x + size.width &&
				objPos.y <= topLeft.y + size.height && topLeft.y <= objPos.y);
	}
	
	public static boolean isWithinRadius(Point objPos, Point targetPos, double radius)
	{
		return dist(objPos, targetPos) <= radius ;
	}
}