/*
This script will : 
- Create "test" folders in every sub-folders created by the previous script.
- Copy crops in the right sub-folder : 

	- X.tif --> copied in sub_dataset/cellpose/group_X/test
	- X_masks.tif --> copied in sub_dataset/cellpose/GT_masks
	
- Create "GT_masks" folder to contain the ground truth masks and the prediction masks of each models to compare them.
- Create "cyto3" folder to contain test crops to predict with non-fintuned model cyto3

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

//list folders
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

// Creating sub-folders 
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
			def newName = id.replace(".tif", "_${dirName}.tif") 
			copyFile(new File(originalDir, id), new File(testGroup, newName))
		}
    }
}

print "Done"

import groovy.io.FileType
import ij.io.DirectoryChooser