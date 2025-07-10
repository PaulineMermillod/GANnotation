image_size = 512;
nuke_size = 30;
nuke_delta = 13;
n_image = 9;
density_array = newArray(20, 35, 50);

//Output dir 
def savePath = new DirectoryChooser("Choose the output directory").getDirectory()
println savePath

def kartoffelGenerator(savePath) {
	/*This function will create an image with random oval shapes to mimic a mask generated from annotations*/
	
IJ.run("Set Measurements...", "area mean min redirect=None decimal=3")
	
	// Parameters
double density_step = n_image / density_array.size()
int density_index = 1
	
	// Function to get length with randomness
def getLength = { int baseSize, int delta ->
	int sign = (Math.random() > 0.5) ? 1 : -1
	return baseSize + sign * delta * Math.random()
	}
	
for (int c = 0; c < n_image; c++) {
	int n
	if (c < density_step * density_index) {
		n = density_array[density_index - 1]
	    if (c == (int)(density_step * density_index) - 1) density_index++
	}
	
	// Create an empty image (TODO test in 16-bit on the cluster)
	IJ.setForegroundColor(255, 255, 255)
	ImagePlus imgA = IJ.createImage("Untitled", "8-bit black", image_size, image_size, 1)
	imgA.show()
	// Duplicate the image
	ImagePlus imgB = new Duplicator().run(imgA)
	imgB.show()
	int i = 0
	while (i < n) {
		double x = Math.random() * image_size
	    double y = Math.random() * image_size
	
	    double w = getLength(nuke_size, nuke_delta)
	    double h = getLength((int)w, nuke_delta)
	
	    // Specify oval ROI centered at (x,y) with width w and height h
	    IJ.run(imgA, "Specify...", "width=${w} height=${h} x=${x} y=${y} oval centered")
	
	    // Rotate the selection by a random angle
	    double angle = Math.random() * 360
	    IJ.run(imgA, "Rotate...", "angle=${angle}")
	
	    // Get statistics of the selection
	    ImageStatistics stats = imgA.getStatistics(Measurements.AREA | Measurements.MEAN | Measurements.MIN_MAX | Measurements.STD_DEV)
	
		// check if surface of shape is at least 20 pixels 
		if (stats.area >= 20 && stats.max != 255) {
		    IJ.run(imgA, "Fill", "slice")
		    i++
		}
	}
	
	// Combine the two stacks (images)
	IJ.run("Combine...", "stack1=DUP_Untitled stack2=Untitled");
		
	// save the image
	dir = new File(savePath)
	dir.mkdirs()
	IJ.saveAs("Tiff", "${savePath}/${c}.tif")

   	imgA.close()
   	imgB.close()
}

import ij.*
import ij.gui.Roi
import ij.process.ImageProcessor
import ij.process.ImageStatistics
import ij.IJ
import ij.ImagePlus
import ij.io.DirectoryChooser
import ij.plugin.Duplicator
import ij.plugin.filter.Analyzer
import ij.measure.Measurements
import ij.plugin.ImageCalculator