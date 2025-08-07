/*
 This script will : 
 
	- Create as many sub-folders as you need to build your sub-datasets depending of how many crops you want per sub-folder.
	**Example** : You have 90 crops in images_to_sort's folder and you want 9 crops in the first sub-folder, then 18 in the next, 27 in the next etc. Set the variable number_of_crops_per_folders to "9" and the script will compute how many folders it will need to create. In this case 10 = 90 / 9. 
	- Look at every crops in ./1.images_to_sort/
	- Copy crops in the right sub-folder : 
		- X.tif --> copied in sub_dataset/cellpose/group_X/train
		- X_masks.tif --> copied in sub_dataset/cellpose/group_X/train
		- X_comb.tif --> copied in sub_dataset/pix2pix/group_X/train

> [!WARNING]
> If you handpicked the test images from the 1.image_to_sort's folder, do not forget to remove these images from the training set. If you used the fullImageAnnotation "Test" no problem. 
 */

//Variables : CHANGE THE VARIABLES 
def number_of_crops_per_folders = 9


def path = new File(new DirectoryChooser("Choose the main directory").getDirectory())
def originalDir = new File("${path}/1.images_to_sort/")
def outputDir = new File("${path}/2.sub_datasets/")
outputDir.mkdirs()

def listId = [] as Set

// Collecting crops's id in list
originalDir.eachFile { file ->
    def parts = file.name.split('_')
    if (parts.size() < 2) return

    def imageId = parts[0]
    def imageTag = parts[1].replace(".tif", "")
    listId << imageId
}

// Randomizeing IDs in list
def listIdShuffled = listId.toList()
Collections.shuffle(listIdShuffled)
println "IDs shuffled : ${listIdShuffled}"

// Function to copy files
def copyFile = { File src, File dest ->
    if (!src.exists()) {
        println "File not found : ${src}"
    } else {
        dest.parentFile.mkdirs()
        src.withInputStream { is -> dest.withOutputStream { os -> os << is } }
    }
}

// Creating sub-folders 
def currentIndex = number_of_crops_per_folders

while (currentIndex <= listIdShuffled.size()) {
    def groupDirCellpose = new File(outputDir, "cellpose/group-${currentIndex}/train")
    def groupDirPix2pix = new File(outputDir, "pix2pix/group-${currentIndex}/train")
    groupDirCellpose.mkdirs()
    groupDirPix2pix.mkdirs()
    def imagesToCopy = listIdShuffled.subList(0, currentIndex)

    println "Creation of group-${currentIndex} with ${imagesToCopy.size()} IDs"

	// Copying files in the right sub-folder
    imagesToCopy.each { id ->
        def basePath = originalDir.path + "/"

        def file16bit = new File(basePath + "${id}.tif")
        def fileMasks = new File(basePath + "${id}_masks.tif")
        def fileComb = new File(basePath + "${id}_comb.tif")

        copyFile(file16bit, new File(groupDirCellpose, "${id}.tif"))
        copyFile(fileMasks, new File(groupDirCellpose, "${id}_masks.tif"))
        copyFile(fileComb, new File(groupDirPix2pix, "${id}_comb.tif"))
    }

    currentIndex += number_of_crops_per_folders
}
println "Done"

import ij.io.DirectoryChooser
