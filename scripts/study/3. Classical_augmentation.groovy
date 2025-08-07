/*
This script will :
	* Open every folders created by the previous script ("group-9", "group-18" etc) 
	* Perform 1 inversion and 3 rotations for each crop (the original and the inverted) and save 7 new crops from 1 crop
	* Compute the total number of crops in the folder after augmented every crops 
	* Reduce the dataset size to 90 crops (or a given number) if too many crops generated --> crops to be deleted are randomly choosen
	* Augment the dataset size to 90 crops if not enough crops generated --> make 45° rotations

 */


def path = new DirectoryChooser("Choose the ./cellpose/ directory").getDirectory()
def cellposeDirectory = new File(path)

// Parcours des sous-dossiers group-*
cellposeDirectory.eachFile(FileType.DIRECTORIES) { dir ->
    if (dir.name.startsWith("group")) {
    	println "Starting ${dir}"
        def groupPath = new File(dir, "train")
        groupPath.eachFile(FileType.FILES) { img ->
        	count = 0
            if (!img.name.contains("masks") && img.name.endsWith(".tif")) {
                
                def imgA = IJ.openImage(img.getAbsolutePath())
                def imgBFile = new File(groupPath, img.name.replace(".tif", "_masks.tif"))
                
                if (!imgBFile.exists()) {
                    println "No mask for ${img.name}"
                    return
                }
                
                def imgB = IJ.openImage(imgBFile.getAbsolutePath())

                // ROTATIONS
                [90, 180, 270].each { angle ->
                    def rotA = imgA.duplicate()
                    def rotB = imgB.duplicate()
                    
                    IJ.run(rotA, "Rotate...", "angle=${angle} grid=1 interpolation=None") //interpolation must be set on "None" to avoid pixel averaging on the edge of ROIs
                    IJ.run(rotB, "Rotate...", "angle=${angle} grid=1 interpolation=None")
                    
                    def newNameA = img.name.replace(".tif", "_rot${angle}.tif")
                    def newNameB = img.name.replace(".tif", "_rot${angle}_masks.tif")
                    
                    IJ.saveAs(rotA, "Tiff", new File(groupPath, newNameA).getAbsolutePath())
                    IJ.saveAs(rotB, "Tiff", new File(groupPath, newNameB).getAbsolutePath())
                }
                
                // FLIP 
                def flipA = imgA.duplicate()
                def flipB = imgB.duplicate()
                
                IJ.run(flipA, "Flip Horizontally", "")
                IJ.run(flipB, "Flip Horizontally", "")
                
                def flipNameA = img.name.replace(".tif", "_flip.tif")
                def flipNameB = img.name.replace(".tif", "_flip_masks.tif")
                
                IJ.saveAs(flipA, "Tiff", new File(groupPath, flipNameA).getAbsolutePath())
                IJ.saveAs(flipB, "Tiff", new File(groupPath, flipNameB).getAbsolutePath())
                
                // FLIP + RE-ROTATIONS 
                [90, 180, 270].each { angle ->
                    def reRotA = flipA.duplicate()
                    def reRotB = flipB.duplicate()
                    
                    IJ.run(reRotA, "Rotate...", "angle=${angle} grid=1 interpolation=None")
                    IJ.run(reRotB, "Rotate...", "angle=${angle} grid=1 interpolation=None")
                    
                    def newNameReA = img.name.replace(".tif", "_flip_rot${angle}.tif")
                    def newNameReB = img.name.replace(".tif", "_flip_rot${angle}_masks.tif")
                    
                    IJ.saveAs(reRotA, "Tiff", new File(groupPath, newNameReA).getAbsolutePath())
                    IJ.saveAs(reRotB, "Tiff", new File(groupPath, newNameReB).getAbsolutePath())
                }
                
                println "Done for ${img.name}"
                count = count + 1
            } 
        } 
    
		// Random reduction if too many crops
		def images = groupPath.listFiles().findAll { it.name.endsWith(".tif") && !it.name.contains("_masks") }
		if (images.size() > 90) {
		    println "Too much crops : ${images.size()} --> Random reduction"
			images.shuffle()
			def toDelete = images.take(images.size() - 90)
		    toDelete.each { imgFile ->
		        def maskFile = new File(groupPath, imgFile.name.replace(".tif", "_masks.tif"))
		        imgFile.delete()
		        if (maskFile.exists()) maskFile.delete()
		        println "${imgFile.name} deleted + its masks"
		    }
		
		// Augmentation if not enough crops - 45° flip
		images = groupPath.listFiles().findAll { it.name.endsWith(".tif") && !it.name.contains("_masks") }
        if (images.size() < 90) {
            println "Not enough crops : ${images.size()} --> 45° flips"

            def index = 1
            while (images.size() < 90) {
                def randomImgFile = images[new Random().nextInt(images.size())]
                def imgName = randomImgFile.name
                def maskName = imgName.replace(".tif", "_masks.tif")

                def imgPath = randomImgFile.getAbsolutePath()
                def maskPath = new File(groupPath, maskName).getAbsolutePath()

                def impA = IJ.openImage(imgPath)
                def impB = IJ.openImage(maskPath)

                if (impA == null || impB == null) {
                    println "Not able to able to open ${imgName} or the masks."
                    continue
                }

                def rot45A = impA.duplicate()
                def rot45B = impB.duplicate()

                IJ.run(rot45A, "Rotate...", "angle=45 grid=1 interpolation=None")
                IJ.run(rot45B, "Rotate...", "angle=45 grid=1 interpolation=None")

                def newNameA = imgName.replace(".tif", "_rot45_${index}.tif")
                def newNameB = imgName.replace(".tif", "_rot45_${index}_masks.tif")

                IJ.saveAs(rot45A, "Tiff", new File(groupPath, newNameA).getAbsolutePath())
                IJ.saveAs(rot45B, "Tiff", new File(groupPath, newNameB).getAbsolutePath())

                images << new File(groupPath, newNameA) // On ajoute à la liste pour suivre le compteur
                index++
            }

        }

    }
}
println "Done"

import ij.*
import ij.IJ
import ij.ImagePlus
import ij.process.ImageProcessor
import groovy.io.FileType
import ij.io.DirectoryChooser
