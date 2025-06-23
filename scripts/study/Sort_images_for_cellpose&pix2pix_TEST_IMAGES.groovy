/*
This script is sorting TEST images from a directory "test_images" to sub-directories created with the original script "Sort_images_for_cellpose&pix2pix".
Images in the original directory have been pre-processessed with dataset_from_omero's script and have tags such as : 
	- "_16bit.tif" --> copied in dataset/sub_dataset/cellpose/group_X_test
	- "_masks.tif" --> copied in result/masks_GT
	- "_comb.tif" --> not copied
	- "_RGB.tif" --> not copied
	- "_NB.tif" --> not copied
	
The script will copied the _16bit.tif images X time for predictions, and _masks.tif 1 time in masks_GT for MiC process
The script will change the name of test images to facilitate data analysis after the predicitions.

/!\ Add custom tags in the name of test images to facilitate data analysis in this script.

 */


def path = "/home/biop/local/repo_GAN/gan-for-annotations/"
def originalDir = new File("${path}datasets/0.test_images/")
def directoriesDir = new File("${path}datasets/2.sub_datasets/cellpose/")
def resultsDir = new File("${path}results/")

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
def predGroup = new File(resultsDir, "masks_GT")
predGroup.mkdirs() // out of for loop because unique

for (dirName in listOfDirectories) {
    def testGroup = new File(directoriesDir, "${dirName}_test")
    testGroup.mkdirs()

    println "Création du groupe ${dirName}_test"

	// Copying files in the right directory
    listId.each { id ->
		if (id.endsWith("16bit.tif")) {
			def newName = id.replace("_16bit.tif", "_${dirName}_wo.tif") //change name of the image to facilitate data analysis
			copyFile(new File(originalDir, id), new File(testGroup, newName))
		}else if (id.endsWith("masks.tif")) {
			copyFile(new File(originalDir, id), new File(predGroup, id))
		}
    }
}

print "Done"

import groovy.io.FileType