import ij.*
import ij.process.*
import ij.measure.*
import ij.plugin.*
import ij.plugin.filter.*
import ij.io.*
import ij.gui.*
import java.io.File

// === PARAMS ===
def image_size = 256
def nuke_size = 20 //tips : 30 if image_size = 512
def nuke_delta = 13
def n_image = 81
def density_array = [15, 20, 35, 50]

// === Functions ===
def getLength = { int baseSize, int delta ->
    int sign = (Math.random() > 0.5) ? 1 : -1
    return baseSize + (int)(sign * delta * Math.random())
}

// === OUTPUT DIRECTORY ===
def dir = new DirectoryChooser("Choose the output directory").getDirectory()
def savePath = new File(dir, "test")
savePath.mkdirs()

// === DENSITY LOGIC ===
double density_step = (double)n_image / density_array.size()
int density_index = 0

for (int c = 0; c < n_image; c++) {
    // Update density if needed
    if (c >= (int)(density_step * (density_index + 1)) && density_index < density_array.size() - 1) {
        density_index++
    }
    int n = density_array[density_index]

    println "Creating image ${c+1}/${n_image} with approx ${n} ellipses"

    // Create blank images
    ImagePlus imgA = IJ.createImage("imgA", "8-bit black", image_size, image_size, 1)
    ImagePlus imgB = IJ.createImage("imgB", "8-bit black", image_size, image_size, 1)

    // Draw ellipses on imgA
    int i = 0
    while (i < n) {
        double x = Math.random() * image_size
        double y = Math.random() * image_size
        double w = getLength(nuke_size, nuke_delta)
        double h = getLength((int)w, nuke_delta)

        imgA.setRoi(new OvalRoi(x - w/2, y - h/2, w, h))
        double angle = Math.random() * 360
        IJ.run(imgA, "Rotate...", "angle=${angle}")
        ImageStatistics stats = imgA.getStatistics(Measurements.AREA | Measurements.MIN_MAX)

        if (stats.area >= 20 && stats.max != 255) {
            IJ.run(imgA, "Fill", "slice")
            i++
        }
    }

    // === CREATE COMBINED IMAGE ===
    ImagePlus combined = IJ.createImage("combined", "8-bit black", image_size*2, image_size, 1)
    ImageProcessor cp = combined.getProcessor()

    // Copy imgB to left (0,0)
    cp.insert(imgB.getProcessor(), 0, 0)
    // Copy imgA to right (512,0)
    cp.insert(imgA.getProcessor(), image_size, 0)

    combined.updateAndDraw()

    // === SAVE ===
    IJ.saveAs(combined, "Tiff", "${savePath}/${c}.tif")

    // Cleanup
    imgA.close()
    imgB.close()
    combined.close()
}

println "Done!"
