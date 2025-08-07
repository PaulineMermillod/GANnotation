/*
This script is sorting TEST images from a directory "test_images" to sub-directories created with the original script "Sort_images_for_cellpose&pix2pix".
Images in the original directory have been pre-processessed with dataset_from_omero's script and have tags such as : 
	- "_16bit.tif" --> copied in dataset/sub_dataset/cellpose/test
	- "_masks.tif" --> copied in dataset/sub_dataset/cellpose/masks_GT
	- "_comb.tif" --> not copied
	- "_RGB.tif" --> not copied
	- "_NB.tif" --> not copied
	
The script will copied the _16bit.tif images X time for predictions, and _masks.tif 1 time in masks_GT for MiC process
The script will change the name of test images to facilitate data analysis after the predicitions.

/!\ Add custom tags in the name of test images to facilitate data analysis in this script.

TODO le script crée un dossier test dans le dossier GT_masks

 */

def path = new File(new DirectoryChooser("Choose the 'group' directory").getDirectory())
def originalDir = new File("${path}/1.test_images/")
def directoriesDir = new File("${path}/2.sub_datasets/cellpose")

def listId = [] as Set

// Collecting test image's id in list
originalDir.eachFile { file ->
        listId << file.name
}        

println listId

//list directories
def listOfDirectories = []

if (directoriesDir.isDirectory()) {
    directoriesDir.eachFile(FileType.DIRECTORIES) { dir ->
        listOfDirectories << dir.name
    }
}
println listOfDirectories


// Function to copy files
def copyFile = { File src, File dest ->
    if (!src.exists()) {
        println "Fichier non trouvé : ${src}"
    } else {
        dest.parentFile.mkdirs()
        src.withInputStream { is -> dest.withOutputStream { os -> os << is } }
    }
}

// Creating directories 
def predGroup = new File(directoriesDir, "GT_masks")
predGroup.mkdirs() // out of for loop because unique
println "Création du groupe GT_masks"

listId.each { id ->
    if (id.endsWith("masks.tif")) {
		def predName = id.replace("_masks.tif", "_GT_masks.tif")
        copyFile(new File(originalDir, id), new File(predGroup, predName))
    }
}

def refGroup = new File(directoriesDir, "cyto3")
refGroup.mkdirs() // out of for loop because unique
println "Création du groupe cyto3"

listId.each { id ->
    if (!id.endsWith("masks.tif")) {
		def refName = id.replace(".tif", "_cyto3.tif")
        copyFile(new File(originalDir, id), new File(refGroup, refName))
    }
}

for (dirName in listOfDirectories) {
    def testGroup = new File(directoriesDir, "${dirName}/test")
    testGroup.mkdirs()

    println "Création du groupe test dans ${dirName}"

	// Copying files in the right directory
    listId.each { id ->
		if (!id.endsWith("masks.tif")) {
			def newName = id.replace(".tif", "_${dirName}.tif") //change name of the image to facilitate data analysis
			copyFile(new File(originalDir, id), new File(testGroup, newName))
		}
    }
}

print "Done"

import groovy.io.FileType
import ij.io.DirectoryChooser